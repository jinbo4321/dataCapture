package com.ciomp.dataCapture.packetCaptureTest;

import org.jnetpcap.Pcap; //导入方法依赖的package包/类
import org.jnetpcap.PcapBpfProgram;
import org.jnetpcap.packet.JPacketHandler;

public class JNetpcapLoadFile {
    private final static JPacketHandler<Pcap> handler = (packet, user) -> {
        System.out.println(packet);
    };
    
	/**
	 * Open offline.
	 * 
	 * @param file
	 *          the file
	 * @param handler
	 *          the handler
	 * @param filter
	 *          the filter
	 */
	public static void openOffline(String file, JPacketHandler<Pcap> handler, String filter) {
	    StringBuilder errbuf = new StringBuilder();

	    Pcap pcap;

	    if ((pcap = Pcap.openOffline(file, errbuf)) == null) {
	        System.out.println(errbuf.toString());
	    }

	    if (filter != null) {
	        PcapBpfProgram program = new PcapBpfProgram();
	        if (pcap.compile(program, filter, 0, 0) != Pcap.OK) {
	            System.err.printf("pcap filter err: %s\n", pcap.getErr());
	        }

	        pcap.setFilter(program);
	    }

	    pcap.loop(Pcap.LOOP_INFINITE, handler, pcap);

	    pcap.close();
	}
	
	public static void main(String[] args) {
		openOffline("D:\\test\\dataCap.pcapng", handler, " ");
	}
}
