package com.ciomp.dataCapture.pcapTest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.jnetpcap.Pcap;
import org.jnetpcap.PcapIf;
import org.jnetpcap.packet.PcapPacketHandler;

public class PcapTest {
    private static int[] packetCounter; 
	public static void main(String[] args) {
		List<PcapIf> devs = new ArrayList<>();
        StringBuilder errBuf = new StringBuilder();	// 可变的字符序列，用在字符串缓冲区被单个线程使用的时候
        if (Pcap.findAllDevs(devs, errBuf) != Pcap.OK){ // Pcap.findAllDevs遍历网卡的函数
            throw new RuntimeException(errBuf.toString());
        }
        System.out.println(devs.size());
        

        packetCounter = new int[devs.size()];
        // set counters service，pcap_if是winpcap这个抓包框架中自带的函数库中的主要函数之一，用来描述一个网络设备结构
        ExecutorService packetCntService = Executors.newCachedThreadPool();
        for (int i = 0; i < devs.size(); i++) {
            PcapIf pcapIf = devs.get(i);
            Pcap pcap = Pcap.openLive(pcapIf.getName(), Pcap.DEFAULT_SNAPLEN, Pcap.DEFAULT_PROMISC, 60 * 1000, new StringBuilder());

            PcapPacketHandler<Integer> handler = (packet, user) -> packetCounter[user] ++;

            int pcapId = i;
            packetCntService.submit(() -> pcap.loop(Pcap.LOOP_INFINITE, handler, pcapId));	// 线程 锁
        }
        
        while(true) {
            for (int i = 0; i < devs.size(); i++) {
                System.out.println(i+":"+packetCounter[i]);
                packetCounter[i] = 0;
            }
        }
        
	}
}
