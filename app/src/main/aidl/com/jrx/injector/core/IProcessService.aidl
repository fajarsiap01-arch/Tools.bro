package com.jrx.injector.core;

interface IProcessService {
    int getPid(String packageName);
    boolean killProcess(int pid);
    boolean hidePackage(String packageName);
    boolean unhidePackage(String packageName);
    String runShell(String command);
}