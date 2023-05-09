package com.ciomp.dataCapture.utils;

import java.awt.Color;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import org.pcap4j.core.PcapPacket;
import org.pcap4j.packet.ArpPacket;
import org.pcap4j.packet.EthernetPacket;
import org.pcap4j.packet.IpV4Packet;
import org.pcap4j.packet.IpV6Packet;
import org.pcap4j.packet.Packet;
import org.pcap4j.packet.TcpPacket;
import org.pcap4j.packet.UdpPacket;

import com.ciomp.dataCapture.config.DisplayColors;
import com.ciomp.dataCapture.pcap4jExtractor.PPacket;
import com.ciomp.dataCapture.pcap4jExtractor.PacketDataProperty;
import com.ciomp.dataCapture.pcap4jExtractor.PacketHeaderProperty;
import com.ciomp.dataCapture.pcap4jExtractor.PacketInfoProperty;
import com.ciomp.dataCapture.pcap4jExtractor.PacketProperty;
import com.ciomp.dataCapture.pcap4jExtractor.protocols.ArpPPacket;
import com.ciomp.dataCapture.pcap4jExtractor.protocols.EthernetPPacket;
import com.ciomp.dataCapture.pcap4jExtractor.protocols.Ipv4PPacket;
import com.ciomp.dataCapture.pcap4jExtractor.protocols.Ipv6PPacket;
import com.ciomp.dataCapture.pcap4jExtractor.protocols.TcpPPacket;
import com.ciomp.dataCapture.pcap4jExtractor.protocols.UdpPPacket;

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
		#define SANGFOR_DES             111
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
		            new Color(0xFD6E55));

			packetHeaderProperty.getHeader().add(ethernetPPacket);
			
			String[] hex = packetDataProperty.getHex();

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
				
				if(getSubArr2Str(hex, 23, 1).equals("32")) {
					packetInfoProperty.setProtocol("ESP");	// ESP包
				}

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
					try {	// 忽略并抛出异常ArrayIndexOutOfBoundsException
						if (hex[59].equals("10") && hex[34].equals("01") && hex[35].equals("f4") && hex[36].equals("01")
								&& hex[37].equals("f4")) {
							packetInfoProperty.setProtocol("ISAKMP");
							packetProperty.displayColors = new DisplayColors(
									new Color(0x70A4FF), // selected color
									new Color(0x70E0FF), // unselected color
									new Color(0x70C1FF) // hovered color
							);
							List<String[]> infoList = new ArrayList<>();
							infoList.add(new String[] { "Initiator Cookie", getSubArr2Str(hex, 42, 8) });
							infoList.add(new String[] { "Responder Cookie", getSubArr2Str(hex, 50, 8) });
							if (getSubArr2Str(hex, 58, 1).equals("01")) {
								infoList.add(new String[] { "Next payload ID", "1" });
								infoList.add(new String[] { "Next payload Info", "Security Association(1)" });
							} else if (getSubArr2Str(hex, 58, 1).equals("08")) {
								infoList.add(new String[] { "Next payload01 ID", "8" });
								infoList.add(new String[] { "Next payload01 Info", "Hash(1)" });
							}
							infoList.add(new String[] { "Major Version", hex[59].substring(0, 1) }); // 主要版本
							infoList.add(new String[] { "Minor Version", hex[59].substring(1, 2) }); // 次要版本
							infoList.add(new String[] { "Exchange Type", getSubArr2Str(hex, 60, 1) }); // 次要版本
							/**
							 * Exchange Type ― 表示所用的交换类型。这表示消息和载荷遵循所用的交换顺序。 交换类型 值 NONE 0 Base 1 Identity
							 * Protection 2 Authentication Only 3 Aggressive 4 Informational 5 ISAKMP Future
							 * Use 6 - 31 DOI Specific Use 32 - 239 Private Use 240 - 255
							 */
							infoList.add(new String[] { "Flags", getSubArr2Str(hex, 61, 1) }); // Flags ― 为 ISAKMP
																								// 交换设置的各种选项。
							infoList.add(new String[] { "Message ID", getSubArr2Str(hex, 62, 4) }); // Flags ― 为 ISAKMP
																									// 交换设置的各种选项。
							infoList.add(new String[] { "Length", getSubArr2Str(hex, 66, 4) }); // 十六进制
							if (getSubArr2Str(hex, 58, 1).equals("01")) {
								infoList.add(new String[] { "Payload01", "Security Association(1)" });
								infoList.add(new String[] { "Next payload02 ID", getSubArr2Str(hex, 70, 1) });
								infoList.add(new String[] { "payload01 length", getSubArr2Str(hex, 72, 2) });
								infoList.add(new String[] { "payload01 domain of interpretation",
										getSubArr2Str(hex, 74, 4) });
								infoList.add(new String[] { "payload01 situation", getSubArr2Str(hex, 78, 4) });
								infoList.add(new String[] { "payload01", " Proposal" });
								infoList.add(new String[] { "payload01 - Next Payload", getSubArr2Str(hex, 82, 1) });
								infoList.add(
										new String[] { "payload01 - payload reserved", getSubArr2Str(hex, 83, 1) });
								infoList.add(new String[] { "payload01 - payload length", getSubArr2Str(hex, 84, 2) });
								infoList.add(new String[] { "payload01 - payload Proposal number",
										getSubArr2Str(hex, 86, 1) });
								infoList.add(
										new String[] { "payload01 - payload Protical ID", getSubArr2Str(hex, 87, 1) });
								infoList.add(
										new String[] { "payload01 - payload SPI Size", getSubArr2Str(hex, 88, 1) });
								infoList.add(new String[] { "payload01 - payload Proposal transforms",
										getSubArr2Str(hex, 89, 1) });
								infoList.add(new String[] { "payload01 - payload - payload", "Transforms" });
								infoList.add(new String[] { "payload01 - payload - Next Payload",
										getSubArr2Str(hex, 90, 1) });
								infoList.add(new String[] { "payload01 - payload - payload reserved01",
										getSubArr2Str(hex, 91, 1) });
								infoList.add(new String[] { "payload01 - payload - payload length",
										getSubArr2Str(hex, 92, 2) }); // 十六进制
								infoList.add(new String[] { "payload01 - payload - payload Transform Num",
										getSubArr2Str(hex, 94, 1) });
								infoList.add(new String[] { "payload01 - payload - payload Transform ID",
										getSubArr2Str(hex, 95, 1) });
								infoList.add(new String[] { "payload01 - payload - payload reserved02",
										getSubArr2Str(hex, 96, 2) });
								infoList.add(new String[] { "payload01 - payload - payload IKE Attribute life-type",
										getSubArr2Str(hex, 98, 4) }); // life type
								infoList.add(new String[] { "payload01 - payload - payload IKE Attribute life-duration",
										getSubArr2Str(hex, 106, 4) }); // life duration
								
								// 加密算法
								/**
								 * // 加密算法 定义编号 
								 * #define ENC_DES_CBC 1 
								 * #define ENC_IDEA_CBC 2 
								 * #define ENC_BLOWFISH_CBC 3 
								 * #define ENC_RC5_R16_B64_CBC 4 
								 * #define ENC_3DES_CBC 5
								 * #define ENC_CAST_CBC 6 
								 * #define ENC_AES_CBC 7 
								 * #define ENC_CAMELLIA_CBC 8
								 * #define SANGFOR_DES 111
								 * #define ENC_SM4_CBC_DEPRECATED 127 
								 * #define ENC_SM1_CBC 128 
								 * #define ENC_SM4_CBC 129 
								 */
								String encrypType = getSubArr2Str(hex, 110, 4);
								String encrypName = "";
								if (encrypType.equals("80010001")) {
									encrypName = "DES-CBC";
								} else if (encrypType.equals("80010002")) {
									encrypName = "IDEA-CBC";
								} else if (encrypType.equals("80010003")) {
									encrypName = "BLOWFISH-CBC";
								} else if (encrypType.equals("80010004")) {
									encrypName = "RC5-R16-B64-CBC";
								} else if (encrypType.equals("80010005")) {
									encrypName = "3DES-CBC";
								} else if (encrypType.equals("80010006")) {
									encrypName = "CAST-CBC";
								} else if (encrypType.equals("80010007")) {
									encrypName = "AES-CBC";
								} else if (encrypType.equals("80010008")) {
									encrypName = "CAMELLIA-CBC";
								} else if (encrypType.equals("8001006f")) {
									encrypName = "SANGFOR_DES";
								} else if (encrypType.equals("8001007f")) {
									encrypName = "SM4-CBC (DEPRECATED)";
								} else if (encrypType.equals("80010080")) {
									encrypName = "SM1-CBC";
								} else if (encrypType.equals("80010081")) {
									encrypName = "SM4-CBC";
								} 
								infoList.add(new String[] {
										"payload01 - payload - payload IKE Attribute Encryption-Algorithm",
										encrypName });
								
								// 哈希算法
								/**
								 * // hash 定义编号 
								 * #define HMAC_MD5 1 
								 * #define HMAC_SHA 2 
								 * #define HMAC_TIGER 3
								 * #define HMAC_SHA2_256 4 
								 * #define HMAC_SHA2_384 5 
								 * #define HMAC_SHA2_512 6
								 * #define HMAC_SM3 20
								 * 
								 */
								String hashType = getSubArr2Str(hex, 114, 4);
								String hashName = "";

								if(hashType.contains("800e")) {	// ipsec中AES包在 Encryption-Algorithm 和 DES-CBCHash-Algorithm 之间多出 Key-Length
									hashType = getSubArr2Str(hex, 118, 4);
								}
								if (hashType.equals("80020001")) {
									hashName = "MD5";
								} else if (hashType.equals("80020002")) {
									hashName = "SHA";
								} else if (hashType.equals("80020003")) {
									hashName = "TIGER";
								} else if (hashType.equals("80020004")) {
									hashName = "SHA2_256";
								} else if (hashType.equals("80020005")) {
									hashName = "SHA2_384";
								} else if (hashType.equals("80020006")) {
									hashName = "SHA2_512";
								} else if (hashType.equals("80020014")) {
									hashName = "SM3";
								}
								infoList.add(new String[] {"payload01 - payload - payload IKE Attribute Hash-Algorithm", hashName });
							}
							packetInfoProperty.setInfoList(infoList);
						}
					} catch (ArrayIndexOutOfBoundsException ignore) {}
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
	
	public static String getSubArr2Str(String[] strs, int offset, int count ) {
		String str = "";
		try {
			for(int i=offset; i<offset+count; i++) {
				str = str + strs[i];
			}
		}
		catch (IndexOutOfBoundsException e) {
			e.printStackTrace();
		}
		return str;
	}
}
