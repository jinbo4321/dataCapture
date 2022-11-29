package com.ciomp.dataCapture.packetCaptureTest;

import java.net.InetAddress;
import java.util.List;

import org.pcap4j.core.BpfProgram.BpfCompileMode;
import org.pcap4j.core.PacketListener;
import org.pcap4j.core.PcapHandle;
import org.pcap4j.core.PcapNativeException;
import org.pcap4j.core.PcapNetworkInterface;
import org.pcap4j.core.PcapNetworkInterface.PromiscuousMode;
import org.pcap4j.core.Pcaps;
import org.pcap4j.packet.Packet;

public class Pcap4jTest {

	public static void main(String[] args) {
		// 获取网卡列表
		try {
			List<PcapNetworkInterface> alldev = Pcaps.findAllDevs();
			System.out.println(alldev);
		} catch (PcapNativeException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		
		InetAddress addr;
		try {
			addr = InetAddress.getByName("10.0.19.195");// 本机ip
			PcapNetworkInterface nif = Pcaps.getDevByAddress(addr);
			System.out.println(nif.getName());

			int snaplen = 64 * 1024;
			int timeout = 50;
			PcapHandle.Builder phb = new PcapHandle.Builder(nif.getName()).snaplen(snaplen)
					.promiscuousMode(PromiscuousMode.PROMISCUOUS).timeoutMillis(timeout).bufferSize(1 * 1024 * 1024);
			PcapHandle handle = phb.build();
			String filter = "udp";// 过滤条件
			handle.setFilter(filter, BpfCompileMode.OPTIMIZE);
			PacketListener listener = new PacketListener() {
				public void gotPacket(Packet packet) {
					System.out.println(packet);
					System.out.println("-----------------------------------------");
				}
			};
			handle.loop(-1, listener);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}
