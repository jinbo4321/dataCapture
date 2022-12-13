package com.ciomp.dataCapture.jnetpcapExtractor;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

import org.jnetpcap.packet.PcapPacket;
import org.jnetpcap.protocol.JProtocol;
import org.jnetpcap.protocol.lan.Ethernet;
import org.jnetpcap.protocol.network.Icmp;
import org.jnetpcap.protocol.network.Ip4;
import org.jnetpcap.protocol.network.Ip6;
import org.jnetpcap.protocol.tcpip.Http;
import org.jnetpcap.protocol.tcpip.Tcp;
import org.jnetpcap.protocol.tcpip.Udp;
import org.jnetpcap.protocol.wan.PPP;

import com.ciomp.dataCapture.jnetpcapExtractor.Protocols.UnknownExtractorJnetpcap;
import com.ciomp.dataCapture.jnetpcapExtractor.Protocols.application.HttpExtractor;
import com.ciomp.dataCapture.jnetpcapExtractor.Protocols.lan.EthernetExtractor;
import com.ciomp.dataCapture.jnetpcapExtractor.Protocols.network.ArpExtractor;
import com.ciomp.dataCapture.jnetpcapExtractor.Protocols.network.IcmpExtractor;
import com.ciomp.dataCapture.jnetpcapExtractor.Protocols.network.Ip4Extractor;
import com.ciomp.dataCapture.jnetpcapExtractor.Protocols.network.Ip6Extractor;
import com.ciomp.dataCapture.jnetpcapExtractor.Protocols.tcpip.TCPExtractor;
import com.ciomp.dataCapture.jnetpcapExtractor.Protocols.tcpip.UdpExtractor;
import com.ciomp.dataCapture.jnetpcapExtractor.Protocols.wan.PppExtractor;

public class ExtractorsJnetpcap {
    private static final int[] protocolsHeaderId = {
            Http.ID,
            Tcp.ID, Udp.ID,
            Ip4.ID, Ip6.ID, JProtocol.ARP_ID, Icmp.ID,
            PPP.ID,
            Ethernet.ID
    };
    private static final List<Class<? extends ExtractorJnetpcap>> protocolsExtractor = new ArrayList<Class<? extends ExtractorJnetpcap>>(){
    	private static final long serialVersionUID = 1L;
		{
	        add(HttpExtractor.class);
	        add(TCPExtractor.class); 
	        add(UdpExtractor.class);
	        add(Ip4Extractor.class); 
	        add(Ip6Extractor.class); 
	        add(ArpExtractor.class); 
	        add(IcmpExtractor.class);
	        add(PppExtractor.class);
	        add(EthernetExtractor.class);
	    }};

    public static ExtractorJnetpcap createExtractor(PcapPacket packet){
    	System.out.println(packet);	// TODO: 删除
        for (int i = 0; i < protocolsHeaderId.length; i++) {
            if (packet.hasHeader(protocolsHeaderId[i])){
                Class<? extends ExtractorJnetpcap> extractorClass = protocolsExtractor.get(i);
                try {
                    Constructor<? extends ExtractorJnetpcap> constructor = extractorClass.getConstructor(PcapPacket.class);
                    return constructor.newInstance(packet);
                } catch (NoSuchMethodException | InstantiationException | IllegalAccessException |
                         InvocationTargetException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return new UnknownExtractorJnetpcap(packet);
    }
}
