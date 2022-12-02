package com.ciomp.dataCapture.packetCaptureTest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.swing.JTable;

import org.jfree.data.xy.XYSeries;
import org.pcap4j.core.BpfProgram.BpfCompileMode;
import org.pcap4j.core.NotOpenException;
import org.pcap4j.core.PacketListener;
import org.pcap4j.core.PcapHandle;
import org.pcap4j.core.PcapNativeException;
import org.pcap4j.core.PcapNetworkInterface;
import org.pcap4j.core.PcapNetworkInterface.PromiscuousMode;
import org.pcap4j.core.Pcaps;
import org.pcap4j.packet.Packet;

public class Pcap4jTest {
	static List<PcapNetworkInterface> alldev;
	private int[] packetCounter;
    private List<Pcaps> activePcap;
    private List<XYSeries> packetsSeries;
    private int seriesLenCnt = 0;
    private ScheduledExecutorService plotService;

	public static void main(String[] args) {
		
		
		
//		InetAddress addr;
//		try {
//			addr = InetAddress.getByName("10.0.19.195");// 本机ip
//			PcapNetworkInterface nif = Pcaps.getDevByAddress(addr);
//			System.out.println(nif.getName());
//
//			int snaplen = 64 * 1024;
//			int timeout = 50;
//			PcapHandle.Builder phb = new PcapHandle.Builder(nif.getName()).snaplen(snaplen)
//					.promiscuousMode(PromiscuousMode.PROMISCUOUS).timeoutMillis(timeout).bufferSize(1 * 1024 * 1024);
//			PcapHandle handle = phb.build();
//			String filter = "udp";// 过滤条件
//			handle.setFilter(filter, BpfCompileMode.OPTIMIZE);
//			PacketListener listener = new PacketListener() {
//				public void gotPacket(Packet packet) {
//					System.out.println(packet);
//					System.out.println("-----------------------------------------");
//				}
//			};
//			handle.loop(-1, listener);
//		} catch (Exception e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}
		
		Pcap4jTest test = new Pcap4jTest();
		test.setPlotService();
		
	}
	
	public Pcap4jTest() {
		refreshDevices();
	}
	
	public void refreshDevices() {
		// 获取网卡列表
		try {
			alldev = Pcaps.findAllDevs();
			System.out.println(alldev);
		} catch (PcapNativeException e1) {
			e1.printStackTrace();
		}
		
		// 初始化数据包计数函数
        packetCounter = new int[alldev.size()];
        activePcap = new ArrayList<>(alldev.size());
        packetsSeries = new ArrayList<>(alldev.size());
        for (int i = 0; i < alldev.size(); i++) {
            packetsSeries.add(new XYSeries("dev"+i));
        }
        // 设置计数service
        ExecutorService packetCntService = Executors.newCachedThreadPool();
        for (int i = 0; i < alldev.size(); i++) {
        	int snaplen = 64 * 1024;
        	int timeout = 50;
            PcapNetworkInterface pcapIf = alldev.get(i);
            
            PcapHandle.Builder phb = new PcapHandle.Builder(pcapIf.getName())
            									   .snaplen(snaplen)
            									   .promiscuousMode(PromiscuousMode.PROMISCUOUS)
            									   .timeoutMillis(timeout)
            									   .bufferSize(1 * 1024 * 1024);
//            PcapPacketHandler<Integer> handler = (packet, user) -> packetCounter[user] ++;

            int pcapId = i;
			packetCntService.submit(() -> {
				try {
					PcapHandle handle;
					String filter = "";// 过滤条件
					PacketListener listener = new PacketListener() {
						public void gotPacket(Packet packet) {
	            			packetCounter[pcapId] ++;
							System.out.println(packetCounter[pcapId]);
							System.out.println(packet);
							System.out.println("-----------------loop------------------------");
						}
					};
					handle = phb.build();
					handle.setFilter(filter, BpfCompileMode.OPTIMIZE);
					handle.loop(-1, listener);
				} catch (PcapNativeException | InterruptedException | NotOpenException e) {
					e.printStackTrace();
				}
			});
        }
	}

    public void setPlotService(){
        plotService = Executors.newSingleThreadScheduledExecutor();
        plotService.scheduleAtFixedRate(() -> {
            int x = seriesLenCnt++;
            for (int i = 0; i < alldev.size(); i++) {
				System.out.println("-----------------plot------------------------");
				System.out.println(packetCounter[i]);
                packetsSeries.get(i).add(x, packetCounter[i]);
                packetCounter[i] = 0;
            }
        }, 1000, 1000, TimeUnit.MILLISECONDS);
    }

}
