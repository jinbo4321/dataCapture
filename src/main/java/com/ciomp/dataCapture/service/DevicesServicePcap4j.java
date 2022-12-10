package com.ciomp.dataCapture.service;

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
import org.pcap4j.core.PcapPacket;
import org.pcap4j.core.Pcaps;

/**
 * Pcap4J 同 jnetpcap 都是对winpcap函数调用的Java封装，测试中Pcap4j表现较好
 * */
public class DevicesServicePcap4j {
	static List<PcapNetworkInterface> alldev;
    private int selectDevIndex;
	private int[] packetCounter;
    private List<PcapHandle> activePcapHandle;
    private List<XYSeries> packetsSeries;
    private int seriesLenCnt = 0;
    private ScheduledExecutorService plotService;

//    // TODO: 测试
//	public static void main(String[] args) {
//		DevicesServicePcap4j test = new DevicesServicePcap4j();
//		test.setPlotService(null);
//	}
	
	public DevicesServicePcap4j() {
		refreshDevices();
	}
	
	public void refreshDevices() {
		// 刷新时先关闭和清空
        clearPacketCnt();
        
		// 获取网卡列表
		try {
			alldev = Pcaps.findAllDevs();
//			System.out.println(alldev);
		} catch (PcapNativeException e1) {
			e1.printStackTrace();
		}
		
		// 初始化数据包计数函数
        packetCounter = new int[alldev.size()];
        activePcapHandle = new ArrayList<>(alldev.size());
        packetsSeries = new ArrayList<>(alldev.size());
        for (int i = 0; i < alldev.size(); i++) {
            packetsSeries.add(new XYSeries("dev"+i));
        }
        // 设置计数service
        ExecutorService packetCntService = Executors.newCachedThreadPool();
        for (int i = 0; i < alldev.size(); i++) {
        	int snaplen = 512;  // 64 * 1024，snaplen表示从一个包中截取的字节数，0表示包不截断，抓完整的数据包，默认的话 tcpdump 只显示部分数据包，默认68字节
        	int timeout = 50;
            PcapNetworkInterface pcapIf = alldev.get(i); // Pcap网络接口
            PcapHandle.Builder phb = new PcapHandle.Builder(pcapIf.getName())
            									   .snaplen(snaplen)
            									   .promiscuousMode(PromiscuousMode.PROMISCUOUS)
            									   .timeoutMillis(timeout)
            									   .bufferSize(1 * 1024 * 1024);
            int pcapId = i; // pcap列表index
			packetCntService.submit(() -> {
				try {
					PcapHandle handle = phb.build();
					String filter = "";// 过滤条件
					PacketListener listener = new PacketListener() {
						@Override
						public void gotPacket(PcapPacket packet) {
							// 用于监听抓取到的数据包，并计数
	            			packetCounter[pcapId] ++;
							System.out.println(packetCounter[pcapId]);
							System.out.println(packet);
							System.out.println("---------------line num---------------"+Thread.currentThread().getStackTrace()[1].getLineNumber());
						}
					};
		            activePcapHandle.add(handle);
		            System.out.println("handle:"+handle);
		            System.out.println("activePcapHandle:"+activePcapHandle);
					handle.setFilter(filter, BpfCompileMode.OPTIMIZE);
					handle.loop(-1, listener);
				} catch (PcapNativeException e) {
					e.printStackTrace();
				} catch (InterruptedException e) {
					// handle中断异常抛出
				} catch (NotOpenException e) {
					// handle中断异常抛出
				}
			});
        }
	}

    public void setPlotService(JTable table){
        plotService = Executors.newSingleThreadScheduledExecutor();
        plotService.scheduleAtFixedRate(() -> {
            int x = seriesLenCnt++;
            for (int i = 0; i < alldev.size(); i++) {
				System.out.println("---------------line num---------------"+Thread.currentThread().getStackTrace()[1].getLineNumber());
				System.out.println(packetCounter[i]);
                packetsSeries.get(i).add(x, packetCounter[i]);
                packetCounter[i] = 0;
            }
            table.repaint();
        }, 0, 1000, TimeUnit.MILLISECONDS);	// command参数是任务实例，initialDelay参数是初始化延迟时间，period参数是间隔时间，unit参数是时间单元
    }

    public void clearPacketCnt(){
        if (activePcapHandle != null){
            for (PcapHandle pcapHandle : activePcapHandle) {
            	if (pcapHandle != null){
            		try {
						pcapHandle.breakLoop();
					} catch (NotOpenException e) {
						e.printStackTrace();
					}
            		pcapHandle.close();
            	}
            }
        }
        activePcapHandle = null;
        if (plotService != null){
            plotService.shutdownNow();
        }
        plotService = null;
    }


    public String[] getDevicesDescription(){
        String[] desc = new String[alldev.size()];
        for (int i = 0; i < alldev.size(); i++) {
//			System.out.println(packetCounter[i]);
            desc[i] = alldev.get(i).getDescription();
        }
        return desc;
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
//        System.out.println("select: " + selectDevIndex);
        this.selectDevIndex = selectDevIndex;
    }

    public String getSelectDev(){
        return alldev.get(selectDevIndex).getName();
    }

    public String getSelectDevName(){
        return alldev.get(selectDevIndex).getDescription();
    }
}
