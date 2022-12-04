package com.ciomp.dataCapture.service;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import javax.swing.table.DefaultTableModel;

import org.jnetpcap.Pcap;
import org.jnetpcap.PcapBpfProgram;
//import org.jnetpcap.PcapDumper;
import org.jnetpcap.packet.PcapPacketHandler;
import org.jnetpcap.winpcap.WinPcap;
import org.pcap4j.core.*;
import org.pcap4j.core.BpfProgram.BpfCompileMode;
import org.pcap4j.core.NotOpenException;
import org.pcap4j.core.PacketListener;
import org.pcap4j.core.PcapHandle;
import org.pcap4j.core.PcapNativeException;
import org.pcap4j.core.PcapNetworkInterface.PromiscuousMode;
import org.pcap4j.packet.Packet;

import com.ciomp.dataCapture.capture.DisplayColors;
import com.ciomp.dataCapture.capture.Extractor;
import com.ciomp.dataCapture.capture.Extractors;

public class CaptureServicePcap4j {
    private final DefaultTableModel model;
    private final PcapBpfProgram filter;
    private Pcap pcap;
    private PcapHandle handle;
    private final LinkedList<Extractor> bufList;
    private final List<Extractor> showList;  // 提取器

    private String filterExpression = "";
    private boolean validFilterExpression;

    private final PacketListener listener = new PacketListener() {
		@Override
		public void gotPacket(Packet packet) {
	        Extractor extractor = Extractors.createExtractor(packet);
	        bufListAdd(extractor);
	        if (validFilterExpression){
	            filterAdd(extractor);
	        }
		}
	};


    public CaptureServicePcap4j(DefaultTableModel model) {
        this.model = model;
        bufList = new LinkedList<>();
        showList = new ArrayList<>();
//        filter = new PcapBpfProgram();
        filter = null;
    }

    public void dumpToFile(String path){
        if (!path.endsWith(".txt")) path = path+".txt";
        PcapDumper pcapDumper = handle.dumpOpen(path);
        if (pcapDumper == null){
            throw new RuntimeException(pcap.getErr());
        }
        for (Extractor extractor : bufList) {
            pcapDumper.dump(extractor.getPacket());
        }
        pcapDumper.close();
    }

    public void loadFromFile(String path){
        StringBuilder errBuf = new StringBuilder();
        Pcap staticPcap = Pcap.openOffline(path, errBuf);	// 打开离线文件
        if (staticPcap == null){
            throw new RuntimeException(errBuf.toString());
        }
        clearHistory();
        checkFilter();
        staticPcap.loop(Pcap.LOOP_INFINITE, handler, model);
        staticPcap.close();
    }

    public void startCapture(String devName){
        StringBuilder errBuf = new StringBuilder();
        checkFilter();
        pcap = Pcap.openLive(devName, Pcap.DEFAULT_SNAPLEN, Pcap.DEFAULT_PROMISC, 60*1000, errBuf);
        int snaplen = 0;  // 64 * 1024，snaplen表示从一个包中截取的字节数，0表示包不截断，抓完整的数据包，默认的话 tcpdump 只显示部分数据包，默认68字节
    	int timeout = 50;
        PcapHandle.Builder phb = new PcapHandle.Builder(devName)
        									   .snaplen(snaplen)
        									   .promiscuousMode(PromiscuousMode.PROMISCUOUS)
        									   .timeoutMillis(timeout)
        									   .bufferSize(1 * 1024 * 1024);

		try {
			handle = phb.build();
			String filter = "";// 过滤条件
			PacketListener listener = new PacketListener() {
				@Override
				public void gotPacket(Packet packet) {
				}
			};
            System.out.println("handle:"+handle);
			handle.setFilter(filter, BpfCompileMode.OPTIMIZE);
			handle.loop(-1, listener);
			// 开启循环抓包线程
            Thread thread = new Thread(() -> pcap.loop(Pcap.LOOP_INFINITE, handler, model));
            thread.start();
		} catch (PcapNativeException e) {
			e.printStackTrace();
		} catch (InterruptedException e) {
			// handle中断异常抛出
		} catch (NotOpenException e) {
			// handle中断异常抛出
		} catch(OutOfMemoryError e) {
	        	// 抛出内存溢出异常
        }

    }

    private void checkFilter() {
        validFilterExpression = Pcap.compileNoPcap(Pcap.DEFAULT_SNAPLEN, 1, filter, filterExpression, 1, 0) != -1;
    }

    public boolean setNewFilterExpression(String exp){
        filterExpression = exp;
        checkFilter();
        if (!validFilterExpression) return false;
        synchronized (this){
            showList.clear();
            model.setRowCount(0);
            for (Extractor extractor : bufList) {
                filterAdd(extractor);
            }
        }
        return true;
    }

    private void filterAdd(Extractor extractor) {
        int s = WinPcap.offlineFilter(filter, extractor.getPacket().getCaptureHeader(), extractor.getPacket());
        if (s != 0){
            showList.add(extractor);
            model.addRow(new Object[]{
                    extractor.getNo(),
                    extractor.getTimeStamp().toString(),
                    extractor.getSource(),
                    extractor.getDestination(),
                    extractor.getProtocol(),
                    extractor.getLength(),
                    extractor.getInfo()
            });
        }
    }

    synchronized private void bufListAdd(Extractor extractor) {
        bufList.add(extractor);
    }

    public void stopCapture(){
        pcap.breakloop();
        pcap.close(); // no close
    }

    public String getPacketDetail(int index, String style){
        if (style.equals("Xml"))
            return showList.get(index).toXmlFormatterDump();
        return showList.get(index).toTextFormatterDump();
    }
    public String getPacketHex(int index){
        return showList.get(index).toHexDump();
    }

    public void clearHistory() {
        bufList.clear();
        showList.clear();
        model.setRowCount(0);
    }

    public DisplayColors getColors(int row) {
        return showList.get(row).getColors();
    }
}
