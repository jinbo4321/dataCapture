package com.ciomp.dataCapture.capture.Protocols;

import com.ciomp.dataCapture.capture.ExtractorPcap4j;

import org.pcap4j.packet.Packet;

public class UnknownExtractorPcap4j extends ExtractorPcap4j {
    public UnknownExtractorPcap4j(Packet packet) {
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
