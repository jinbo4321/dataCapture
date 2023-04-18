package com.ciomp.dataCapture.utils;

import java.awt.Color;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.ZoneId;
import java.util.LinkedList;

import org.pcap4j.core.PcapPacket;
import org.pcap4j.packet.ArpPacket;
import org.pcap4j.packet.EthernetPacket;
import org.pcap4j.packet.IpV4Packet;
import org.pcap4j.packet.IpV6Packet;
import org.pcap4j.packet.Packet;
import org.pcap4j.packet.TcpPacket;
import org.pcap4j.packet.UdpPacket;

import com.ciomp.dataCapture.config.DisplayColors;
import com.ciomp.dataCapture.pcap4jExtractor.protocols.ArpPPacket;
import com.ciomp.dataCapture.pcap4jExtractor.protocols.EthernetPPacket;
import com.ciomp.dataCapture.pcap4jExtractor.protocols.Ipv4PPacket;
import com.ciomp.dataCapture.pcap4jExtractor.protocols.Ipv6PPacket;
import com.ciomp.dataCapture.pcap4jExtractor.protocols.TcpPPacket;
import com.ciomp.dataCapture.pcap4jExtractor.protocols.UdpPPacket;
import com.ciomp.dataCapture.pcap4jExtractor.PPacket;
import com.ciomp.dataCapture.pcap4jExtractor.PacketDataProperty;
import com.ciomp.dataCapture.pcap4jExtractor.PacketHeaderProperty;
import com.ciomp.dataCapture.pcap4jExtractor.PacketInfoProperty;
import com.ciomp.dataCapture.pcap4jExtractor.PacketProperty;

public class PacketHandle {
	
	/**
		// 加密算法 定义编号
	 	#define ENC_DES_CBC             1
		#define ENC_IDEA_CBC            2
		#define ENC_BLOWFISH_CBC        3
		#define ENC_RC5_R16_B64_CBC     4
		#define ENC_3DES_CBC            5
		#define ENC_CAST_CBC            6
		#define ENC_AES_CBC             7
		#define ENC_CAMELLIA_CBC        8
		#define ENC_SM4_CBC_DEPRECATED  127
		#define ENC_SM1_CBC             128
		#define ENC_SM4_CBC             129
		static const value_string ike_attr_enc_algo[] = {
		  { 0,                          "RESERVED" },
		  { ENC_DES_CBC,                "DES-CBC" },
		  { ENC_IDEA_CBC,               "IDEA-CBC" },
		  { ENC_BLOWFISH_CBC,           "BLOWFISH-CBC" },
		  { ENC_RC5_R16_B64_CBC,        "RC5-R16-B64-CBC" },
		  { ENC_3DES_CBC,               "3DES-CBC" },
		  { ENC_CAST_CBC,               "CAST-CBC" },
		  { ENC_AES_CBC,                "AES-CBC" },
		  { ENC_CAMELLIA_CBC,           "CAMELLIA-CBC" },
		  { ENC_SM4_CBC_DEPRECATED,     "SM4-CBC (DEPRECATED)" },
		  { ENC_SM1_CBC,                "SM1-CBC" },
		  { ENC_SM4_CBC,                "SM4-CBC" },
		  { 0,  NULL },
		};
		
		// hash 定义编号
		#define HMAC_MD5        1
		#define HMAC_SHA        2
		#define HMAC_TIGER      3
		#define HMAC_SHA2_256   4
		#define HMAC_SHA2_384   5
		#define HMAC_SHA2_512   6
		#define HMAC_SM3        20
		static const value_string ike_attr_hash_algo[] = {
		  { 0,                  "RESERVED" },
		  { HMAC_MD5,           "MD5" },
		  { HMAC_SHA,           "SHA" },
		  { HMAC_TIGER,         "TIGER" },
		  { HMAC_SHA2_256,      "SHA2-256" },
		  { HMAC_SHA2_384,      "SHA2-384" },
		  { HMAC_SHA2_512,      "SHA2-512" },
		  { HMAC_SM3,           "SM3" },
		  { 0,  NULL },
		};
	 * */

	public static PacketProperty Pipeline(PcapPacket packet) {
		PacketProperty packetProperty = new PacketProperty();
		PacketInfoProperty packetInfoProperty = new PacketInfoProperty();
		PacketHeaderProperty packetHeaderProperty = new PacketHeaderProperty();
		PacketDataProperty packetDataProperty = new PacketDataProperty();

		packetInfoProperty.setLength(packet.getOriginalLength());
		packetInfoProperty.setTime(packet.getTimestamp().atZone(ZoneId.of("Asia/Shanghai")).toString());

		packetDataProperty.setTxt(TypeHandle.BytesToTxt(packet.getRawData()));
		packetDataProperty.setHex(TypeHandle.BytesToHex(packet.getRawData()));
		if (packet.contains(EthernetPacket.class)) {
			EthernetPPacket ethernetPPacket = new EthernetPPacket();
			ethernetPPacket.Parse(packet);
			packetInfoProperty.setSrc(ethernetPPacket.getSrcAddr());
			packetInfoProperty.setDst(ethernetPPacket.getDstAddr());
			packetInfoProperty.setProtocol("Ethernet");
			packetInfoProperty.setInfo(ethernetPPacket.description());
			
			packetProperty.displayColors = new DisplayColors(
		            new Color(0xFC5D41),
		            new Color(0xFF8570),
		            new Color(0xFD6E55)
				);

			packetHeaderProperty.getHeader().add(ethernetPPacket);

			if (packet.contains(ArpPacket.class)) {
				ArpPPacket arpPPacket = new ArpPPacket();
				arpPPacket.Parse(packet);
				packetInfoProperty.setProtocol("ARP");
				packetInfoProperty.setInfo(arpPPacket.description());

				packetProperty.displayColors = new DisplayColors(
			            new Color(0xD5CCB7),
			            new Color(0xFAF0D7),
			            new Color(0xEAF6FF)
					);
				
				packetHeaderProperty.getHeader().add(arpPPacket);

			} else if (packet.contains(IpV4Packet.class)) {
				Ipv4PPacket ipv4PPacket = new Ipv4PPacket();
				ipv4PPacket.Parse(packet);
				packetInfoProperty.setSrc(ipv4PPacket.getSrcAddr());
				packetInfoProperty.setDst(ipv4PPacket.getDstAddr());
				packetInfoProperty.setProtocol("IPv4");
				packetInfoProperty.setInfo(ipv4PPacket.description());

				packetHeaderProperty.getHeader().add(ipv4PPacket);

				if (packet.contains(UdpPacket.class)) {
					UdpPPacket udpPPacket = new UdpPPacket();
					udpPPacket.Parse(packet);
					packetInfoProperty.setSrc(packetInfoProperty.getSrc() + ":" + udpPPacket.getSrcPort());
					packetInfoProperty.setDst(packetInfoProperty.getDst() + ":" + udpPPacket.getDstPort());
					packetInfoProperty.setProtocol("UDP");
					packetInfoProperty.setInfo(udpPPacket.description());

					packetProperty.displayColors = new DisplayColors(
			                new Color(0x29AC92),	// selected color
			                new Color(0x6BE5CF),	// unselected color
			                new Color(0x34DBB9)		// hovered color
						);
					
					packetHeaderProperty.getHeader().add(udpPPacket);
					String[] hex = packetDataProperty.getHex();
					if(hex[59].equals("10") && hex[34].equals("01") && hex[35].equals("f4") && hex[36].equals("01") && hex[37].equals("f4")) {
						packetInfoProperty.setProtocol("ISAKMP");
						packetProperty.displayColors = new DisplayColors(
				                new Color(0x70A4FF),	// selected color
				                new Color(0x70E0FF),	// unselected color
				                new Color(0x70C1FF)		// hovered color
							);
					}
				} else if (packet.contains(TcpPacket.class)) {
					TcpPPacket tcpPPacket = new TcpPPacket();
					tcpPPacket.Parse(packet);
					packetInfoProperty.setSrc(packetInfoProperty.getSrc() + ":" + tcpPPacket.getSrcPort());
					packetInfoProperty.setDst(packetInfoProperty.getDst() + ":" + tcpPPacket.getDstPort());
					packetInfoProperty.setProtocol("TCP");
					packetInfoProperty.setInfo(tcpPPacket.description());

					packetProperty.displayColors = new DisplayColors(
				            new Color(0x39B62B),
				            new Color(0x8DFF7F),
				            new Color(0x5DDE4E)
						);

					packetHeaderProperty.getHeader().add(tcpPPacket);

				} // todo 添加更多协议支持，icmpv4
			} else if (packet.contains(IpV6Packet.class)) {
				Ipv6PPacket ipv6PPacket = new Ipv6PPacket();
				ipv6PPacket.Parse(packet);
				packetInfoProperty.setSrc(ipv6PPacket.getSrcAddr());
				packetInfoProperty.setDst(ipv6PPacket.getDstAddr());
				packetInfoProperty.setProtocol("IPv6");
				packetInfoProperty.setInfo(ipv6PPacket.description());

				packetHeaderProperty.getHeader().add(ipv6PPacket);

				// todo 添加更多协议支持，icmpv6
			}
		}

		packetProperty.setInfo(packetInfoProperty);
		packetProperty.setHeader(packetHeaderProperty);
		packetProperty.setData(packetDataProperty);
		return packetProperty;
	}

	public static PacketProperty Parse(Packet packet, PacketProperty packetProperty) {

		PacketInfoProperty packetInfoProperty = (PacketInfoProperty) packetProperty.getInfo();
		PacketHeaderProperty packetHeaderProperty = (PacketHeaderProperty) packetProperty.getHeader();
		PacketDataProperty packetDataProperty = (PacketDataProperty) packetProperty.getData().clone();

		packetHeaderProperty.getHeader().clear();

		packetInfoProperty.setLength(packet.length());

		packetDataProperty.setTxt(TypeHandle.BytesToTxt(packet.getRawData()));
		packetDataProperty.setHex(TypeHandle.BytesToHex(packet.getRawData()));

		if (packet.contains(EthernetPacket.class)) {
			EthernetPPacket ethernetPPacket = new EthernetPPacket();
			ethernetPPacket.Parse(packet);
			packetInfoProperty.setSrc(ethernetPPacket.getSrcAddr());
			packetInfoProperty.setDst(ethernetPPacket.getDstAddr());
			packetInfoProperty.setProtocol("Ethernet");
			packetInfoProperty.setInfo(ethernetPPacket.description());

			packetHeaderProperty.getHeader().add(ethernetPPacket);

			if (packet.contains(ArpPacket.class)) {
				ArpPPacket arpPPacket = new ArpPPacket();
				arpPPacket.Parse(packet);
				packetInfoProperty.setProtocol("ARP");
				packetInfoProperty.setInfo(arpPPacket.description());

				packetHeaderProperty.getHeader().add(arpPPacket);

			} else if (packet.contains(IpV4Packet.class)) {
				Ipv4PPacket ipv4PPacket = new Ipv4PPacket();
				ipv4PPacket.Parse(packet);
				packetInfoProperty.setSrc(ipv4PPacket.getSrcAddr());
				packetInfoProperty.setDst(ipv4PPacket.getDstAddr());
				packetInfoProperty.setProtocol("IPv4");
				packetInfoProperty.setInfo(ipv4PPacket.description());

				packetHeaderProperty.getHeader().add(ipv4PPacket);

				if (packet.contains(UdpPacket.class)) {
					UdpPPacket udpPPacket = new UdpPPacket();
					udpPPacket.Parse(packet);
					packetInfoProperty.setSrc(packetInfoProperty.getSrc() + ":" + udpPPacket.getSrcPort());
					packetInfoProperty.setDst(packetInfoProperty.getDst() + ":" + udpPPacket.getDstPort());
					packetInfoProperty.setProtocol("UDP");
					packetInfoProperty.setInfo(udpPPacket.description());

					packetHeaderProperty.getHeader().add(udpPPacket);

//                    if (this.packet.contains(DnsPacket.class)) {
//                        DnsPPacket dnsPPacket = new DnsPPacket();
//                        this.ArrayHandle(dnsPPacket);
//                    }  // todo dns 实现
				} else if (packet.contains(TcpPacket.class)) {
					TcpPPacket tcpPPacket = new TcpPPacket();
					tcpPPacket.Parse(packet);
					packetInfoProperty.setSrc(packetInfoProperty.getSrc() + ":" + tcpPPacket.getSrcPort());
					packetInfoProperty.setDst(packetInfoProperty.getDst() + ":" + tcpPPacket.getDstPort());
					packetInfoProperty.setProtocol("TCP");
					packetInfoProperty.setInfo(tcpPPacket.description());

					packetHeaderProperty.getHeader().add(tcpPPacket);

				} // todo 添加更多协议支持，icmpv4
			} else if (packet.contains(IpV6Packet.class)) {
				Ipv6PPacket ipv6PPacket = new Ipv6PPacket();
				ipv6PPacket.Parse(packet);
				packetInfoProperty.setSrc(ipv6PPacket.getSrcAddr());
				packetInfoProperty.setDst(ipv6PPacket.getDstAddr());
				packetInfoProperty.setProtocol("IPv6");
				packetInfoProperty.setInfo(ipv6PPacket.description());

				packetHeaderProperty.getHeader().add(ipv6PPacket);

				// TODO: 添加更多协议支持，icmpv6
			}
		}

		packetProperty.setInfo(packetInfoProperty);
		packetProperty.setHeader(packetHeaderProperty);
		packetProperty.setData(packetDataProperty);

		return packetProperty;
	}

	public static Packet Restore(PacketProperty packetProperty) throws UnknownHostException {
		// TODO: 2020/5/3 还原属性对象

		// 1 按序遍历出协议名称和 ppacket 对象， 2 执行craft
		PacketHeaderProperty packetHeaderProperty = packetProperty.getHeader();

		LinkedList<PPacket> header = packetHeaderProperty.getHeader();

		EthernetPPacket ethernetPPacket = null;
		ArpPPacket arpPPacket = null;
		Ipv4PPacket ipv4PPacket = null;
		Ipv6PPacket ipv6PPacket = null;
		UdpPPacket udpPPacket = null;
		TcpPPacket tcpPPacket = null;

		ethernetPPacket = (EthernetPPacket) header.get(0);

		String type = "";
		switch (header.get(1).name()) {
		case "ARP":
			arpPPacket = (ArpPPacket) header.get(1);
			type = "ARP";
			break;
		case "IPv4":
			ipv4PPacket = (Ipv4PPacket) header.get(1);
			type = "IPv4";
			break;
		case "IPv6":
			ipv6PPacket = (Ipv6PPacket) header.get(1);
			type = "IPv6";
			break;
		}

		if (header.size() == 3) {
			switch (header.get(2).name()) {
			case "UDP":
				udpPPacket = (UdpPPacket) header.get(2);
				type = "UDP";
				break;
			case "TCP":
				tcpPPacket = (TcpPPacket) header.get(2);
				type = "TCP";
				break;
			}
		}

		switch (type) {
		case "":
			break;
		case "ARP":
			arpPPacket.CraftBuilder();
			ethernetPPacket.CraftBuilder(arpPPacket.builder());
			break;
		case "IPv4":
			ipv4PPacket.CraftBuilder();
			ethernetPPacket.CraftBuilder(ipv4PPacket.builder());
			break;
		case "IPv6":
			ipv6PPacket.CraftBuilder();
			ethernetPPacket.CraftBuilder(ipv6PPacket.builder());
			break;
		case "UDP":
			assert ipv4PPacket != null;
			// 这里易错
			UdpPacket.Builder udpBuilder = (UdpPacket.Builder) udpPPacket.builder(); // 只有这种特殊情况才提取出 builder
			udpBuilder.srcAddr(InetAddress.getByName(ipv4PPacket.getSrcAddr()))
					.dstAddr(InetAddress.getByName(ipv4PPacket.getDstAddr())); // 这里其实没有影响
			udpPPacket.CraftBuilder();
			ipv4PPacket.CraftBuilder(udpPPacket.builder());
			ethernetPPacket.CraftBuilder(ipv4PPacket.builder());
			break;
		case "TCP":
			assert ipv4PPacket != null;
			TcpPacket.Builder tcpBuilder = (TcpPacket.Builder) tcpPPacket.builder(); // 只有这种特殊情况才提取出 builder
			tcpBuilder.srcAddr(InetAddress.getByName(ipv4PPacket.getSrcAddr()))
					.dstAddr(InetAddress.getByName(ipv4PPacket.getDstAddr())); // 这里其实没有影响
			tcpPPacket.CraftBuilder();
			ipv4PPacket.CraftBuilder(tcpPPacket.builder());
			ethernetPPacket.CraftBuilder(ipv4PPacket.builder());
			break;

		}

		return ethernetPPacket.CraftPacket();
	}

	@SuppressWarnings("unused")
	public static boolean SameSubNet(String ipAddr1, String ipAddr2, String subnetMask) {
		String[] mask = subnetMask.split("\\.");
		String[] ip1 = ipAddr1.split("\\.");
		String[] ip2 = ipAddr2.split("\\.");

		for (int i = 0; i < mask.length; i++) {
			if (Integer.parseInt(mask[i]) < 0 || Integer.parseInt(mask[i]) > 255 || Integer.parseInt(ip1[i]) < 0
					|| Integer.parseInt(ip1[i]) > 255 || Integer.parseInt(ip2[i]) < 0
					|| Integer.parseInt(ip2[i]) > 255) {
				return true;
			} else
				return (Integer.parseInt(mask[i]) & Integer.parseInt(ip1[i])) == (Integer.parseInt(mask[i])
						& Integer.parseInt(ip2[i]));
		}

		return true;
	}

	public static String ShortIpv6Addr(String ipv6) {
		// 计算短ipv6地址

		return null;
	}
}
