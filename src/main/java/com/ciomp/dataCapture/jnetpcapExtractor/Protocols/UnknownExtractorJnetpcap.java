package com.ciomp.dataCapture.jnetpcapExtractor.Protocols;

import org.jnetpcap.packet.PcapPacket;

import com.ciomp.dataCapture.jnetpcapExtractor.ExtractorJnetpcap;

public class UnknownExtractorJnetpcap extends ExtractorJnetpcap {
    public UnknownExtractorJnetpcap(PcapPacket packet) {
        super(packet);
    }

    @Override
    public String getSource() {
        return "Unknown";
    }

    @Override
    public String getDestination() {
        return "Unknown";
    }

    @Override
    public String getProtocol() {
        return "Unknown";
    }

    @Override
    public String getInfo() {
        return "Unknown";
    }
}
