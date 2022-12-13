package com.ciomp.dataCapture.jnetpcapExtractor.Protocols.wan;

import org.jnetpcap.packet.PcapPacket;
import org.jnetpcap.protocol.wan.PPP;

import com.ciomp.dataCapture.jnetpcapExtractor.ExtractorJnetpcap;

public class PppExtractor extends ExtractorJnetpcap {
    private final PPP ppp;
    public PppExtractor(PcapPacket packet) {
        super(packet);
        ppp = packet.getHeader(new PPP());
    }

    @Override
    public String getSource() {
        return null;
    }

    @Override
    public String getDestination() {
        return null;
    }

    @Override
    public String getProtocol() {
        return ppp.getName();
    }

    @Override
    public String getInfo() {
        return ppp.getName();
    }
}
