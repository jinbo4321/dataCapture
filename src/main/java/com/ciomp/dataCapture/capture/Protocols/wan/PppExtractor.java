package com.ciomp.dataCapture.capture.Protocols.wan;

import com.ciomp.dataCapture.capture.ExtractorJnetpcap;
import org.jnetpcap.packet.PcapPacket;
import org.jnetpcap.protocol.wan.PPP;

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
