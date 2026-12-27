package com.jrx.injector.core;

interface ISystemService {
    long getTotalRam();
    long getFreeRam();
    float getCpuTemp();
    int getBatteryLevel();
    boolean setAppOp(String packageName, String op, int mode);
}