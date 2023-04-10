package com.ciomp.dataCapture.config;

public class SettingProperty {
    //  配置路径
    public static String captureConfig = "res/config/capture.json";
    public static String sendConfig = "res/config/send.json";
    public static String filterConfig = "/resources/config/filter.json";

    //  临时文件夹
    public static String tempPcapFolder = "res/temp";

    //  数据包模板文件
    public static String packetTemplatePath = "res/packet/template.pcap";

    //  历史记录文件
    public static String capturePcapFileHistory = "res/history/capturePcap.json";
    public static String sendPcapFileHistory = "res/history/sendPcap.json";
    public static String filterHistory = "/resources/config/Config.ini";

    //  最大记录数
    public static int maxFilterHistory = 20;
    public static int maxPcapFileHistory = 40;

    //  图标文件夹
    public static String captureIconFolder = "/icon/capture";
    public static String filterIconFolder = "/icon/filter";
    public static String sendIconFolder = "/icon/send";

    //  分析界面 html 及对应 api 路径
    public static String analysisWelcomePath = "res/web/app/analysisWelcome.html";

    public static String nifStatTableChartJson = "res/web/api/nifStatTableChart.json";
    public static String nifStatTableChartPath = "res/web/app/nifStatTableChart.html";

    public static String ioLineChartJson = "res/web/api/ioLineChart.json";
    public static String ioLineChartPath = "res/web/app/ioLineChart.html";

    public static String protocolPieChartJson = "res/web/api/protocolPieChart.json";
    public static String protocolPieChartPath = "res/web/app/protocolPieChart.html";

    public static String ipv4StatBarChartJson = "res/web/api/ipv4StatBarChart.json";
    public static String ipv4StatBarChartPath = "res/web/app/ipv4StatBarChart.html";

    public static String ipv6StatBarChartJson = "res/web/api/ipv6StatBarChart.json";
    public static String ipv6StatBarChartPath = "res/web/app/ipv6StatBarChart.html";

    public static String s2oSankeyChartJson = "res/web/api/s2oSankeyChart.json";
    public static String s2oSankeyChartPath = "res/web/app/s2oSankeyChart.html";

    public static String s2sSankeyChartJson = "res/web/api/s2sSankeyChart.json";
    public static String s2sSankeyChartPath = "res/web/app/s2sSankeyChart.html";

    public static String o2sSankeyChartJson = "res/web/api/o2sSankeyChart.json";
    public static String o2sSankeyChartPath = "res/web/app/o2sSankeyChart.html";


    public static String networkChartJson = "res/web/api/networkChart.json";
    public static String networkChartPath = "res/web/app/networkChart.html";
}
