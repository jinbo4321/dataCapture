package com.ciomp.dataCapture.packetCaptureTest;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.jnetpcap.Pcap;
import org.jnetpcap.PcapBpfProgram;
import org.jnetpcap.PcapIf;
import org.jnetpcap.packet.PcapPacket;
import org.jnetpcap.packet.PcapPacketHandler;
import org.jnetpcap.protocol.tcpip.Http;
import org.jnetpcap.protocol.tcpip.Tcp;

public class TestJNetCap {

	@SuppressWarnings("deprecation")
	public static void main(String[] args) {
		StringBuilder errbuf = new StringBuilder();
		 
		List<PcapIf> alldevs = new ArrayList<PcapIf>();
 
		int r = Pcap.findAllDevs(alldevs, errbuf);
		if (r == Pcap.NOT_OK || alldevs.isEmpty()) {
			System.err.printf("Can't read list of devices, error is %s", errbuf.toString());
			return;
		}
		
		System.out.println("Network devices found:");
 
		int i = 0;
		for (PcapIf device : alldevs) {
			System.out.printf("#%d: %s [%s]\n", i++, device.getName(), device.getDescription());
		}
 
		PcapIf device = alldevs.get(0);
		
		int snaplen = 64 * 1024;
		int flags = Pcap.MODE_PROMISCUOUS;
		int timeout = 10 * 1000;
		
		Pcap pcap = Pcap.openLive(device.getName(), snaplen, flags, timeout, errbuf);
		if (pcap == null) {
			System.err.printf("Error while opening device for capture: " + errbuf.toString());
			return;
		}
		PcapBpfProgram filter = new PcapBpfProgram();
		String expression = "tcp";
		int res = pcap.compile(filter, expression, 1, 0);
		pcap.setFilter(filter);
		 if (res != 0) {
			 System.out.println("Filter error:" + pcap.getErr());
		 }
		 String ss = new Date().toString();
		 PcapPacketHandler<String> jpacketHandler = new PcapPacketHandler<String>() {

			public void nextPacket(PcapPacket packet, String user) { 
				// TODO Auto-generated method stub
				if(packet.hasHeader(Http.ID)){
					Http http = new Http();
	                packet.getHeader(http);
	                // 打印请求头
	                System.out.println(http);
	                // 打印请求体
	                System.out.println(new String(http.getPayload()));
				}
				if(packet.hasHeader(Tcp.ID)){
					Tcp tcp = new Tcp();
					packet.getHeader(tcp);
					//System.out.println("destination:"+udp.destination());
					//System.out.println("ss:"+udp.d);
				}
				System.out.printf("Received at %s caplen=%-4d len=%-4d %s\n",
						new Date(packet.getCaptureHeader().timestampInMillis()), packet.getCaptureHeader().caplen(), // 抓取到的长度
						packet.getCaptureHeader().wirelen(), // 数据原始长度
						user // User supplied object
				);
				System.out.println(packet.toString());
				System.out.println("------------------------------------------------");
			}
		 };
       pcap.loop(Pcap.LOOP_INFINATE, jpacketHandler, ss);
       pcap.close();
    }
}
