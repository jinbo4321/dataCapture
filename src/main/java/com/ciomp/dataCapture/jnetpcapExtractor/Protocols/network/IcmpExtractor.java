package com.ciomp.dataCapture.jnetpcapExtractor.Protocols.network;

import org.jnetpcap.packet.PcapPacket;
import org.jnetpcap.packet.format.FormatUtils;
import org.jnetpcap.protocol.network.Icmp;
import org.jnetpcap.protocol.network.Ip4;

import com.ciomp.dataCapture.jnetpcapExtractor.ExtractorJnetpcap;

public class IcmpExtractor extends ExtractorJnetpcap {
    private final Icmp icmp;
    private final Ip4 ip4;
    public IcmpExtractor(PcapPacket packet) {
        super(packet);
        icmp = packet.getHeader(new Icmp());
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
        return icmp.getName();
    }

    @Override
    public String getInfo() {
        return "ICMP";
    }
}
