package com.jrx.injector.core;

interface IFileService {
    void writePref(String path, String key, String value);
    String readPref(String path, String key);
    boolean fileExists(String path);
    void deleteFile(String path);
}