package com.ciomp.dataCapture.packetCaptureTest;

import org.jnetpcap.Pcap;
import org.jnetpcap.packet.PcapPacketHandler;

public class PcapReaderTest {
    public static void main(String[] args){
        StringBuilder errBuf = new StringBuilder();
        Pcap staticPcap = Pcap.openOffline("D:/test/ipsec.pcap", errBuf);
        if (staticPcap == null){
            throw new RuntimeException(errBuf.toString());
        }
        
        final PcapPacketHandler<Object> handler = (packet, user) -> {
        	System.out.println(packet);
        	System.out.println(packet);
        };
        staticPcap.loop(Pcap.LOOP_INFINITE, handler, null);
        staticPcap.close();
    }
}
