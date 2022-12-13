package com.ciomp.dataCapture.pcap4Extractor;

public interface ModelAccessor {
    long getNo();
    String getTime();
    String getSrc();
    String getDst();
    String getProtocol();
    int getLength();
    String getInfo();
    String toHexDump();
    String toTextFormatterDump();
    String toXmlFormatterDump();
}
