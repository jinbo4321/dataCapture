package com.ciomp.dataCapture.config;

import java.io.File;
import java.net.URL;

public class SettingProperty {
    //  配置路径
    public static String captureConfig = "res/config/capture.json";
    public static String sendConfig = "res/config/send.json";
    public static String filterConfig = "/resources/config/filter.json";
    public static String dumperFilePath;

    //  resources 文件夹
    URL pathURL = GetIniInfo.class.getResource("/");
    String rootPath = pathURL.getFile();
    public SettingProperty() {
    	if (rootPath.startsWith("/")) {
    		rootPath = rootPath.substring(1, rootPath.length());
    	}
		dumperFilePath = rootPath + "resources/temp/tmp.pcapng";
    }
}
