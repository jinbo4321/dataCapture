package com.ciomp.dataCapture.capture.Protocols;

import com.ciomp.dataCapture.capture.ExtractorJnetpcap;
import org.jnetpcap.packet.PcapPacket;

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
