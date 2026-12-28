'use strict';
function log(_m) {}

var CFG = { aimNeck: 0.07, tracking: 1, sensiHigh: 1, antiDelay: 1, flickingPro: 1, dragPrecision: 1 };
recv('kcx.cfg', function onCfg(msg) {
    if (msg && msg.payload) CFG = Object.assign(CFG, msg.payload);
});

(function bypass() {
    ['open', 'openat', 'open64', 'openat64'].forEach(n => {
        const p = Module.findExportByName(null, n);
        if (!p) return;
        Interceptor.attach(p, {
            onEnter(args) {
                try {
                    const path = args[1].readCString();
                    if (path && (
                        path.indexOf('/proc/self/maps') !== -1 ||
                        path.indexOf('/proc/self/task') !== -1 ||
                        path.indexOf('frida') !== -1 ||
                        path.indexOf('gum-js-loop') !== -1 ||
                        path.indexOf('gmain') !== -1 ||
                        path.indexOf('linjector') !== -1 ||
                        path.indexOf('re.frida.server') !== -1
                    )) this.blocked = true;
                } catch (e) {}
            },
            onLeave(ret) { if (this.blocked) ret.replace(ptr('-1')); }
        });
    });

    ['stat', 'lstat', '__statfs', 'statfs'].forEach(n => {
        const p = Module.findExportByName(null, n);
        if (!p) return;
        Interceptor.attach(p, {
            onEnter(args) {
                try {
                    const path = args[0].readCString();
                    if (path && (path.indexOf('/proc/self/maps') !== -1 || path.indexOf('frida') !== -1)) this.blocked = true;
                } catch (e) {}
            },
            onLeave(ret) { if (this.blocked) ret.replace(ptr('-1')); }
        });
    });

    const ptraceP = Module.findExportByName(null, 'ptrace');
    if (ptraceP) Interceptor.replace(ptraceP, new NativeCallback(
        function (_req, _pid, _addr, _data) { return 0; },
        'long', ['long', 'long', 'pointer', 'pointer']));

    const propGet = Module.findExportByName(null, '__system_property_get');
    if (propGet) Interceptor.attach(propGet, {
        onEnter(args) {
            try {
                const k = args[0].readCString();
                this.block = k === 'ro.debuggable' || k === 'ro.secure' ||
                             k === 'service.adb.root' || k === 'ro.build.tags';
                this.key = k; this.val = args[1];
            } catch (e) {}
        },
        onLeave(ret) {
            if (this.block && this.val) {
                if (this.key === 'ro.debuggable') this.val.writeUtf8String('0');
                if (this.key === 'ro.secure') this.val.writeUtf8String('1');
                if (this.key === 'ro.build.tags') this.val.writeUtf8String('release-keys');
            }
        }
    });

    const pthread = Module.findExportByName(null, 'pthread_create');
    if (pthread) Interceptor.attach(pthread, {
        onEnter(args) {
            try {
                const namePtr = args[0].add(Process.pointerSize).readPointer();
                const name = namePtr.readCString();
                if (name && name.indexOf('gum-js') !== -1) namePtr.writeUtf8String('kworker');
            } catch (e) {}
        }
    });

    const logP = Module.findExportByName(null, '__android_log_print');
    if (logP) Interceptor.attach(logP, {
        onEnter(args) {
            try {
                const msg = args[2].readCString();
                if (msg && (msg.indexOf('frida') !== -1 || msg.indexOf('gum') !== -1 || msg.indexOf('KCX') !== -1))
                    this.block = true;
            } catch (e) {}
        },
        onLeave(ret) { if (this.block) ret.replace(ptr(0)); }
    });

    const strstrP = Module.findExportByName(null, 'strstr');
    if (strstrP) Interceptor.attach(strstrP, {
        onEnter(args) {
            try {
                const n = args[1].readCString();
                if (n && (n.indexOf('frida') !== -1 || n.indexOf('gum') !== -1 || n.indexOf('xposed') !== -1))
                    this.block = true;
            } catch (e) {}
        },
        onLeave(ret) { if (this.block) ret.replace(ptr(0)); }
    });

    log('bypass installed');
})();

(function aimRuntimeWalk() {
    const il2cpp = Process.findModuleByName('libil2cpp.so');
    if (!il2cpp) { log('libil2cpp not loaded'); return; }

    const api = {};
    [
        'il2cpp_domain_get', 'il2cpp_domain_assembly_open',
        'il2cpp_image_get_class_count', 'il2cpp_image_get_class',
        'il2cpp_class_get_name', 'il2cpp_class_get_namespace',
        'il2cpp_class_get_fields', 'il2cpp_field_get_name', 'il2cpp_field_get_offset',
        'il2cpp_class_get_methods', 'il2cpp_method_get_name'
    ].forEach(s => api[s] = Module.findExportByName(null, s));

    if (!api.il2cpp_domain_get || !api.il2cpp_domain_assembly_open ||
        !api.il2cpp_image_get_class_count) { log('il2cpp api missing'); return; }

    const domain = new NativeFunction(api.il2cpp_domain_get, 'pointer', [])();
    const asm = new NativeFunction(api.il2cpp_domain_assembly_open, 'pointer', ['pointer', 'pointer'])(
        domain, Memory.allocUtf8String('Assembly-CSharp.dll'));
    if (!asm || asm.isNull()) { log('Assembly-CSharp missing'); return; }
    const image = Memory.readPointer(asm.add(Process.pointerSize));
    if (!image || image.isNull()) { log('image missing'); return; }

    const count = new NativeFunction(api.il2cpp_image_get_class_count, 'int', ['pointer'])(image);
    log('classes in image: ' + count);

    const getClass = new NativeFunction(api.il2cpp_image_get_class, 'pointer', ['pointer', 'int']);
    const getClassName = new NativeFunction(api.il2cpp_class_get_name, 'pointer', ['pointer']);
    const getNs = new NativeFunction(api.il2cpp_class_get_namespace, 'pointer', ['pointer']);
    const getFields = new NativeFunction(api.il2cpp_class_get_fields, 'pointer', ['pointer', 'pointer']);
    const fieldName = new NativeFunction(api.il2cpp_field_get_name, 'pointer', ['pointer']);
    const fieldOffset = new NativeFunction(api.il2cpp_field_get_offset, 'int', ['pointer']);
    const getMethods = new NativeFunction(api.il2cpp_class_get_methods, 'pointer', ['pointer', 'pointer']);
    const methodName = new NativeFunction(api.il2cpp_method_get_name, 'pointer', ['pointer']);

    const reClass = /(Aim|Head|Neck|Target|Fov)/i;
    const reField = /(y|height|neck|head|offset|pos)/i;
    const reMethod = /(get_.*(Aim|Pos|Target|Head|Neck)|GetAim|GetTarget|GetHead)/i;

    let matched = 0;
    for (let i = 0; i < count; i++) {
        const k = getClass(image, i);
        if (!k || k.isNull()) continue;
        const cn = getClassName(k).readCString() || '';
        const ns = getNs(k).readCString() || '';
        if (!reClass.test(cn)) continue;

        let iter = Memory.alloc(Process.pointerSize);
        const fIter = getFields(k, iter);
        if (fIter && !fIter.isNull()) {
            let f = fIter;
            while (f && !f.isNull()) {
                const fn = fieldName(f).readCString() || '';
                if (reField.test(fn)) {
                    const off = fieldOffset(f);
                    log('FIELD MATCH ' + ns + '.' + cn + '.' + fn + ' off=0x' + off.toString(16));
                    matched++;
                }
                f = getFields(k, iter);
            }
        }

        let mIter = Memory.alloc(Process.pointerSize);
        const mFirst = getMethods(k, mIter);
        if (mFirst && !mFirst.isNull()) {
            let m = mFirst;
            while (m && !m.isNull()) {
                const mn = methodName(m).readCString() || '';
                if (reMethod.test(mn)) {
                    log('METHOD MATCH ' + ns + '.' + cn + '.' + mn);
                    try {
                        Interceptor.attach(m, {
                            onLeave(ret) {
                                try { ret.add(4).writeFloat(CFG.aimNeck); } catch (e) {}
                            }
                        });
                    } catch (e) {}
                }
                m = getMethods(k, mIter);
            }
        }
    }
    log('aim walk matched=' + matched + ' — kalau 0, dump dump.cs & cek regex');
})();

log('KCX final payload loaded');