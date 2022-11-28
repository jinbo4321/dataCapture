package com.ciomp.dataCapture.pcapTest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.jnetpcap.Pcap;
import org.jnetpcap.PcapIf;
import org.jnetpcap.packet.PcapPacketHandler;

public class JnetPcapTest {
    private static int[] packetCounter; 
    private static ScheduledExecutorService plotService;
    private static boolean isValidDev ; // 判断是否是有效的Pcap
    private static int listenFlagCount = 0;
    private static int listenSumCount;
    private static List<PcapIf> devs = new ArrayList<>();
    private static List<Pcap> activePcap;

	public static void main(String[] args) {
        StringBuilder errBuf = new StringBuilder();	// 可变的字符序列，用在字符串缓冲区被单个线程使用的时候
        if (Pcap.findAllDevs(devs, errBuf) != Pcap.OK){ // Pcap.findAllDevs遍历网卡的函数
            throw new RuntimeException(errBuf.toString());
        }
        System.out.println(devs.size());
        
        plotService = Executors.newSingleThreadScheduledExecutor(); 
        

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
        
        listenPacketCount();
	}
        
    public static void listenPacketCount() {
        plotService.scheduleAtFixedRate(() -> {
            for (int i = 0; i < devs.size(); i++) {
                System.out.println(i+":"+packetCounter[i]);
                listenSumCount = listenSumCount + packetCounter[i];
                packetCounter[i] = 0;
            }
            
            listenFlagCount ++;
            System.out.println(listenFlagCount);
            System.out.println(isValidDev);
            refreshDevices();	// 清空统计信息 -> 停止activePcap（包含设备pcap信息），中断plotService；
            
            System.out.println("listenSumCount:"+listenSumCount);
            System.out.println("listenFlagCount:"+listenFlagCount);
            
        }, 10, 10, TimeUnit.MILLISECONDS);
    }
    
    public static void refreshDevices(){
        // 清空上一次统计信息
        clearPacketCnt();

        // 获取新的设备信息，并存放在devs中
        devs = new ArrayList<>();
        StringBuilder errBuf = new StringBuilder();	// 可变的字符序列，用在字符串缓冲区被单个线程使用的时候
        if (Pcap.findAllDevs(devs, errBuf) != Pcap.OK){ // Pcap.findAllDevs遍历网卡的函数
            throw new RuntimeException(errBuf.toString());
        }

        // 初始化数据包 packet 统计信息
        activePcap = new ArrayList<>(devs.size());
        // set counters service，pcap_if是winpcap这个抓包框架中自带的函数库中的主要函数之一，用来描述一个网络设备结构
        ExecutorService packetCntService = Executors.newCachedThreadPool();
        for (int i = 0; i < devs.size(); i++) {
            PcapIf pcapIf = devs.get(i);
            Pcap pcap = Pcap.openLive(pcapIf.getName(), Pcap.DEFAULT_SNAPLEN, Pcap.DEFAULT_PROMISC, 60 * 1000, new StringBuilder());

            PcapPacketHandler<Integer> handler = (packet, user) -> packetCounter[user] ++;

            int pcapId = i;
            packetCntService.submit(() -> pcap.loop(Pcap.LOOP_INFINITE, handler, pcapId));	// 线程 锁
            activePcap.add(pcap);	// 将pcap信息添加到activePcap中，添加的是堆栈地址，而非新内容赋值； activePcap 在 clearPacketCnt 中可遍历中断循环breakloop
        }
    }
    
    public static void clearPacketCnt(){
    	// 判断Pcap是否活跃
        if (activePcap != null){
            for (Pcap pcap : activePcap) {
            	if (pcap != null){
	                pcap.breakloop();
	                pcap.close();
            	}
            }
        }
        activePcap = null;
        if (plotService != null){
            plotService.shutdownNow();
        }
        plotService = null;
    }
}
