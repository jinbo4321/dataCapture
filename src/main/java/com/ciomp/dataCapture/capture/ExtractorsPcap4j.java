package com.ciomp.dataCapture.capture;

import org.pcap4j.core.PcapPacket;

import com.ciomp.dataCapture.capture.Protocols.UnknownExtractorPcap4j;
import com.ciomp.dataCapture.packet.PacketProperty;
import com.ciomp.dataCapture.utils.PacketHandle;

public class ExtractorsPcap4j {
    public static ExtractorPcap4j createExtractor(PcapPacket packet){
    	PacketProperty packetProperty = PacketHandle.Pipeline(packet);
    }
}
