package com.ciomp.dataCapture.pcap4jExtractor;

import java.util.HashMap;
import java.util.List;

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
    List<String[]> getInfoList();
}
