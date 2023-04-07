package com.ciomp.dataCapture.packetCaptureTest.frame;
 
import jpcap.JpcapCaptor;
import jpcap.packet.IPPacket;
import jpcap.packet.Packet;
import jpcap.packet.UDPPacket;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Vector;
 
public class JpCapPacket {
    private JpcapCaptor jpcap;
 
    public JpCapPacket(JpcapCaptor jpcap) {
        this.jpcap = jpcap;
    }
 
    void capture() throws InterruptedException {
        int i = 0;
        while (true) {
            synchronized (JpCapMain.getThread()) {
                if (JpCapMain.isPause()) {
                    JpCapMain.getThread().wait();
                }
            }
            Packet packet = jpcap.getPacket();
            if (packet instanceof IPPacket && ((IPPacket) packet).version == 4) {
                i++;
                IPPacket ip = (IPPacket) packet;//强转
 
//                System.out.println("版本：IPv4");
//                System.out.println("优先权：" + ip.priority);
//                System.out.println("区分服务：最大的吞吐量： " + ip.t_flag);
//                System.out.println("区分服务：最高的可靠性：" + ip.r_flag);
//                System.out.println("长度：" + ip.length);
//                System.out.println("标识：" + ip.ident);
//                System.out.println("DF:Don't Fragment: " + ip.dont_frag);
//                System.out.println("NF:Nore Fragment: " + ip.more_frag);
//                System.out.println("片偏移：" + ip.offset);
//                System.out.println("生存时间：" + ip.hop_limit);
                

                if (packet instanceof UDPPacket && ((UDPPacket)packet).dst_port == 500) {
                    // 检查数据包是否包含 ISAKMP 协议
                    byte[] data = packet.data;
                    if (data[0] == 0x01 && data[1] == 0x00) {
                        // 解析 SA Payload
                        ArrayList<Integer> transforms = new ArrayList<Integer>();
                        int saPayloadLength = ((data[4] & 0xff) << 8) | (data[5] & 0xff);
                        int payloadType = (data[8] & 0xff);
                        if (payloadType == 33) { // SA Payload
                            int transformLength = ((data[12] & 0xff) << 8) | (data[13] & 0xff);
                            int transformType = (data[14] & 0xff);
                            int transformID = ((data[16] & 0xff) << 8) | (data[17] & 0xff);
                            transforms.add(transformType);
                            // 解析 Transform Attributes
                            int attributeLength = ((data[20] & 0xff) << 8) | (data[21] & 0xff);
                            int attributeType = (data[22] & 0xff);
                            if (attributeType == 2) { // Encryption Algorithm
                                int algorithmID = ((data[24] & 0xff) << 8) | (data[25] & 0xff);
                                System.out.println("Encryption algorithm: " + algorithmID);
                            } else if (attributeType == 3) { // Hash Algorithm
                                int algorithmID = ((data[24] & 0xff) << 8) | (data[25] & 0xff);
                                System.out.println("Hash algorithm: " + algorithmID);
                            }
                        }
                    }
                }
 
                String protocol = "";
                switch (Integer.valueOf(ip.protocol)) {
                    case 1:
                        protocol = "ICMP";
                        break;
                    case 2:
                        protocol = "IGMP";
                        break;
                    case 6:
                        protocol = "TCP";
                        break;
                    case 8:
                        protocol = "EGP";
                        break;
                    case 9:
                        protocol = "IGP";
                        break;
                    case 17:
                        protocol = "UDP";
                        break;
                    case 41:
                        protocol = "IPv6";
                        break;
                    case 89:
                        protocol = "OSPF";
                        break;
                    default:
                        break;
                }
                System.out.println("protocol:" + protocol);
                System.out.println("source IP:" + ip.src_ip.getHostAddress());
                System.out.println("dest IP:" + ip.dst_ip.getHostAddress());
                System.out.println("source host name:" + ip.src_ip);
                System.out.println("dest host name:" + ip.dst_ip);
                System.out.println("----------------------------------------------");
                String filterInput = JpCapFrame.getFilterField().getText();
                if (filterInput.equals(ip.src_ip.getHostAddress()) ||
                        filterInput.equals(ip.dst_ip.getHostAddress()) ||
                        filterInput.equals(protocol) ||
                        filterInput.equals("")) {
                    Vector<String> dataVector = new Vector<String>();
                    Timestamp timestamp = new Timestamp((packet.sec * 1000) + (packet.usec / 1000));

                    dataVector.addElement(i + "");
                    //dataVector.addElement(new SimpleDateFormat("yyyy年MM月dd日HH时mm分ss").format(new Date()));
                    dataVector.addElement(timestamp.toString());//数据包时间
                    dataVector.addElement(ip.src_ip.getHostAddress());
                    dataVector.addElement(ip.dst_ip.getHostAddress());
                    dataVector.addElement(protocol);
                    dataVector.addElement(packet.data.length + "");

                    String strtmp = "";
                    for (int j = 0; j < packet.data.length; j++) {
                        strtmp += Byte.toString(packet.data[j]);
                    }
                    dataVector.addElement(strtmp); //数据内容

                    JpCapFrame.getModel().addRow(dataVector);
                }
            }
        }
    }
}