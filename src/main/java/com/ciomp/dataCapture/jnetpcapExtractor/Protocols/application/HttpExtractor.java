package com.ciomp.dataCapture.jnetpcapExtractor.Protocols.application;

import java.awt.Color;

import org.jnetpcap.packet.PcapPacket;
import org.jnetpcap.packet.format.FormatUtils;
import org.jnetpcap.protocol.network.Ip4;
import org.jnetpcap.protocol.tcpip.Http;

import com.ciomp.dataCapture.config.DisplayColors;
import com.ciomp.dataCapture.jnetpcapExtractor.ExtractorJnetpcap;

public class HttpExtractor extends ExtractorJnetpcap {
    private final Http http;
    private final Ip4 ip4;
    private static final DisplayColors colors = new DisplayColors(
            new Color(0xb7e8d2),
            new Color(0xe4ffc7),
            new Color(0xcdf3cd)
            );

    public HttpExtractor(PcapPacket packet) {
        super(packet);
        http = packet.getHeader(new Http());
        ip4 = packet.getHeader(new Ip4());
    }

    @Override
    public String getSource() {
//        return FormatUtils.ip(ip4.source());
    	try {
    		return FormatUtils.ip(ip4.source());
    	}
    	catch(NullPointerException ne) {
    		return null;
    	}
    }

    @Override
    public String getDestination() {
//        return FormatUtils.ip(ip4.destination());
    	try {
    		return FormatUtils.ip(ip4.destination());
    	}
    	catch(NullPointerException ne) {
    		return null;
    	}
    }

    @Override
    public String getProtocol() {
        return http.getName();
    }

    @Override
    public String getInfo() {
        return http.contentType();
    }

    @Override
    public DisplayColors getColors() {
        return colors;
    }
}
