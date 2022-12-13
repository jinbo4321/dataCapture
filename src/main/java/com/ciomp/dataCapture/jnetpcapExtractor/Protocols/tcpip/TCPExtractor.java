package com.ciomp.dataCapture.jnetpcapExtractor.Protocols.tcpip;

import java.awt.Color;

import org.jnetpcap.packet.PcapPacket;
import org.jnetpcap.packet.format.FormatUtils;
import org.jnetpcap.protocol.network.Ip4;
import org.jnetpcap.protocol.tcpip.Tcp;

import com.ciomp.dataCapture.config.DisplayColors;
import com.ciomp.dataCapture.jnetpcapExtractor.ExtractorJnetpcap;

public class TCPExtractor extends ExtractorJnetpcap {
    private final Tcp tcp;
    private final Ip4 ip4;
    private final String[] flags = {"CWR", "ECE", "URG", "ACK", "PSH", "RST", "SYN", "FIN"};
    public TCPExtractor(PcapPacket packet) {
        super(packet);
        tcp = packet.getHeader(new Tcp());
        ip4 = packet.getHeader(new Ip4());
    }

    @Override
    public String getSource() {
    	/**
    	 * 抛出空指针异常
    	 * */
    	try {
    		return FormatUtils.ip(ip4.source());
    	}
    	catch(NullPointerException ne) {
    		return null;
    	}
    }

    @Override
    public String getDestination() {
		  /**
		          * 抛出空指针异常
		   * */
    	try {
    		return FormatUtils.ip(ip4.destination());
    	}
    	catch(NullPointerException ne) {
    		return null;
    	}
    }

    @Override
    public String getProtocol() {
        return tcp.getName();
    }

    @Override
    public DisplayColors getColors() {
        if (tcp.flags_SYN() || tcp.flags_FIN()){
            return new DisplayColors(
                    new Color(0x909eaa),
                    new Color(0x809cb3),
                    new Color(0x809cb3)
            );
        }
        if (tcp.flags_RST()){
            return new DisplayColors(
                    new Color(0xa40000),
                    new Color(0x831c33),
                    new Color(0x930e1a)
            );
        }
        return new DisplayColors(
                new Color(0xb9d4ff),
                new Color(0xe7e6ff),
                new Color(0xcfddff)
        );
    }

    @Override
    public String getInfo() {
        StringBuilder flagStr = new StringBuilder();
        int fMask = tcp.flags();
        for (int i = 0; i < 8; i++) {
            if ((fMask & (1 << 7-i)) != 0){
                if (flagStr.length() != 0) flagStr.append(", ");
                flagStr.append(flags[i]);
            }
        }
        return String.format("%d -> %d [%s] Seq=%d %s Win=%d Len=%d",
                tcp.source(), tcp.destination(), flagStr, tcp.seq() ,
                (tcp.flags_ACK()?" Ack="+tcp.ack():""), tcp.window(), tcp.getPayloadLength());
    }
}
