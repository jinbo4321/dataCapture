package com.ciomp.dataCapture.jnetpcapExtractor;

import java.sql.Timestamp;

import com.ciomp.dataCapture.config.DisplayColors;

public interface ModelAccessor {
    long getNo();
    Timestamp getTimeStamp();
    String getSource();
    String getDestination();
    String getProtocol();
    int getLength();
    String getInfo();
    String toHexDump();
    String toTextFormatterDump();
    String toXmlFormatterDump();

    DisplayColors getColors();
}
