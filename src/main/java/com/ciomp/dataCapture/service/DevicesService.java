package com.ciomp.dataCapture.service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.swing.JTable;

import org.jfree.data.xy.XYSeries;
import org.jnetpcap.Pcap;
import org.jnetpcap.PcapIf;
import org.jnetpcap.packet.PcapPacketHandler;

import com.ciomp.dataCapture.ui.MainFrame;

public class DevicesService {

    private List<PcapIf> devs;

    private int selectDevIndex;
    private int[] packetCounter;
    private List<Pcap> activePcap;

    private List<XYSeries> packetsSeries;

    private int seriesLenCnt = 0;
    private int listenFlagCount = 0;
    private int listenSumCount;
    private ScheduledExecutorService plotService;
    
    private boolean isValidDev ; // 判断是否是有效的Pcap
    
    public DevicesService() {
        refreshDevices();
    }

    public List<XYSeries> getPacketsSeries() {
        return packetsSeries;
    }

    public void setSeriesLength(int length){
        for (XYSeries series : packetsSeries) {
            series.setMaximumItemCount(length);
        }
    }

    public void setSelectDevIndex(int selectDevIndex) {
        this.selectDevIndex = selectDevIndex;
    }

    public String getSelectDev(){
        return devs.get(selectDevIndex).getName();
    }

    public String getSelectDevName(){
        return devs.get(selectDevIndex).getDescription();
    }

    public void clearPacketCnt(){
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

    public void refreshDevices(){
        // 清空上一次统计信息
        clearPacketCnt();

        // 获取新的设备信息，并存放在devs中
        devs = new ArrayList<>();
        StringBuilder errBuf = new StringBuilder();	// 可变的字符序列，用在字符串缓冲区被单个线程使用的时候
        if (Pcap.findAllDevs(devs, errBuf) != Pcap.OK){ // Pcap.findAllDevs遍历网卡的函数
            throw new RuntimeException(errBuf.toString());
        }

        // 初始化数据包 packet 统计信息
        packetCounter = new int[devs.size()];
        activePcap = new ArrayList<>(devs.size());
        packetsSeries = new ArrayList<>(devs.size());
        for (int i = 0; i < devs.size(); i++) {
            packetsSeries.add(new XYSeries("dev"+i));
        }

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
    
    /**
     *  Executors提供的线程池ScheduledExecutorService中有两个方法，scheduleAtFixedRate 和 scheduleWithFixedDelay 。它们都可以延时且定期执行任务，但延时的时间是有差别的，下面介绍：
		scheduleAtFixedRate ，中文意思为 以固定比率执行，参数有 Runnable command, long initialDelay,long period,TimeUnit unit   第1次执行的时间是initialDelay(unit)，第2次执行的时间是initialDelay+period(unit),第3次执行的时间是initialDelay+period*2(unit),依次类推。。。也就是，在任务开始后，period时间后，便会执行下一次任务。如果period时间到了，但上一次还没执行完毕，则等待，直到上一次的任务执行完毕，然后马上执行本次任务。
		scheduleWithFixedDelay ，中文意思为 以固定的延迟来执行，参数有 Runnable command, long initialDelay,long delay,TimeUnit unit ，该方法第1次执行也是在initialDelay(unit)后，但第2次执行是在第1次执行完毕后算起的delay时间后再执行。
		因此，这两个方法的不同点是，scheduleAtFixedRate 是从任务开始时算起，scheduleWithFixedDelay 是从任务结束时算起。
     * */

    public void setPlotService(JTable table){
        plotService = Executors.newSingleThreadScheduledExecutor(); // 使用多线程（newSingleThreadScheduledExecutor）创建一个定时任务
        isValidDev = false;
        // scheduleAtFixedRate 
        // command 要执行的任务
        // initialDelay 延迟第一次执行的时间
        // period 连续执行之间的一段时间
        // unit initialDelay和period参数的时间单位
        plotService.scheduleAtFixedRate(() -> {
            int x = seriesLenCnt++;
            for (int i = 0; i < devs.size(); i++) {
                packetsSeries.get(i).add(x, packetCounter[i]);  // add(x轴数据，y轴数据)
                System.out.println(i+":"+packetCounter[i]);
                listenSumCount = listenSumCount + packetCounter[i];
                packetCounter[i] = 0;
            }
            
            listenFlagCount ++;
            System.out.println(listenFlagCount);
            System.out.println(isValidDev);
            
            if(!isValidDev) {
	            if(listenFlagCount%10 == 0) {
	            	try {
						Thread.sleep(5000);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
	            	if(listenSumCount == 0) {
		                System.out.println("listenSumCount:"+listenSumCount);
		                System.out.println("listenFlagCount:"+listenFlagCount);
		                MainFrame.devicesService.refreshDevices();	// 清空统计信息 -> 停止activePcap（包含设备pcap信息），中断plotService；
//		            	MainFrame.devicesService.setPlotService(table);
//		            	mainFrame.initialDevicesTable(); // 包含 setChartPanel setPlotService
		            	MainFrame.setChartPanel(); // 包含 setPlotService
		            	table.repaint();
//		            	throw new RuntimeException(); //抛出异常即可跳出 Timer
	            	} else {
	            		isValidDev = true;
	            	}
	            }
            } else {
            	table.repaint();
            }
        	
        }, 1000, 1000, TimeUnit.MILLISECONDS);
    }


    public String[] getDevicesDescription(){
        String[] desc = new String[devs.size()];
        for (int i = 0; i < devs.size(); i++) {
            desc[i] = devs.get(i).getDescription();
        }
        return desc;
    }
}
