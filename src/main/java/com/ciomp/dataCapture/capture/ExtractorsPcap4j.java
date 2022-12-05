package com.ciomp.dataCapture.capture;

import com.ciomp.dataCapture.capture.Protocols.UnknownExtractor;
import com.ciomp.dataCapture.capture.Protocols.application.HttpExtractor;
import com.ciomp.dataCapture.capture.Protocols.lan.EthernetExtractor;
import com.ciomp.dataCapture.capture.Protocols.network.ArpExtractor;
import com.ciomp.dataCapture.capture.Protocols.network.IcmpExtractor;
import com.ciomp.dataCapture.capture.Protocols.network.Ip4Extractor;
import com.ciomp.dataCapture.capture.Protocols.network.Ip6Extractor;
import com.ciomp.dataCapture.capture.Protocols.tcpip.TCPExtractor;
import com.ciomp.dataCapture.capture.Protocols.tcpip.UdpExtractor;
import com.ciomp.dataCapture.capture.Protocols.wan.PppExtractor;
import org.jnetpcap.protocol.JProtocol;
import org.jnetpcap.protocol.lan.Ethernet;
import org.jnetpcap.protocol.network.Icmp;
import org.jnetpcap.protocol.network.Ip4;
import org.jnetpcap.protocol.network.Ip6;
import org.jnetpcap.protocol.tcpip.Http;
import org.jnetpcap.protocol.tcpip.Tcp;
import org.jnetpcap.protocol.tcpip.Udp;
import org.jnetpcap.protocol.wan.PPP;
import org.pcap4j.packet.Packet;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

public class ExtractorsPcap4j {
    private static final int[] protocolsHeaderId = {
    		Http.ID, 
    		Tcp.ID, 
    		Udp.ID, 
    		Ip4.ID, 
    		Ip6.ID, 
    		JProtocol.ARP_ID, 
    		Icmp.ID, 
    		PPP.ID, 
    		Ethernet.ID
    };
    private static final List<Class<? extends Extractor>> protocolsExtractor = new ArrayList<Class<? extends Extractor>>(){
    	private static final long serialVersionUID = 1L;
		{
	        add(HttpExtractor.class);
	        add(TCPExtractor.class); add(UdpExtractor.class);
	        add(Ip4Extractor.class); add(Ip6Extractor.class); add(ArpExtractor.class); add(IcmpExtractor.class);
	        add(PppExtractor.class);
	        add(EthernetExtractor.class);
	    }};

    public static Extractor createExtractor(Packet packet){
        for (int i = 0; i < protocolsHeaderId.length; i++) {
            if (packet.getHeader().equals(protocolsHeaderId[i])){
                Class<? extends Extractor> extractorClass = protocolsExtractor.get(i);
                try {
                    Constructor<? extends Extractor> constructor = extractorClass.getConstructor(Packet.class);
                    return constructor.newInstance(packet);
                } catch (NoSuchMethodException | InstantiationException | IllegalAccessException |
                         InvocationTargetException e) {
                    throw new RuntimeException(e);
                }
            }
        }
//      return new UnknownExtractor(packet);
      return null;
    }
}
