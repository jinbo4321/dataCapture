package com.ciomp.dataCapture.service;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import javax.swing.table.DefaultTableModel;

import org.jnetpcap.Pcap;
import org.jnetpcap.PcapBpfProgram;
import org.jnetpcap.PcapDumper;
import org.jnetpcap.packet.PcapPacketHandler;
import org.jnetpcap.winpcap.WinPcap;

import com.ciomp.dataCapture.capture.DisplayColors;
import com.ciomp.dataCapture.capture.ExtractorJnetpcap;
import com.ciomp.dataCapture.capture.ExtractorsJnetpcap;

public class CaptureServiceJnetpcap {
    private final DefaultTableModel model;
    private final PcapBpfProgram filter;
    private Pcap pcap;
    private final LinkedList<ExtractorJnetpcap> bufList;
    private final List<ExtractorJnetpcap> showList;


    private String filterExpression = "";
    private boolean validFilterExpression;
    
    private final PcapPacketHandler<Object> handler = (packet, user) -> {
    	ExtractorJnetpcap extractor = ExtractorsJnetpcap.createExtractor(packet);
        bufListAdd(extractor);
        if (validFilterExpression){
            filterAdd(extractor);	// showList.add(extractor);
        }
    };

    public CaptureServiceJnetpcap(DefaultTableModel model) {
        this.model = model;
        bufList = new LinkedList<>(); // 涵盖全部信息的缓存数据
        showList = new ArrayList<>(); // 从bufList中提取出来的model信息
//        filter = new PcapBpfProgram();
        filter = null;
    }

    /**
     * 将抓包信息转储到文件
     * */
    public void dumpToFile(String path){
        if (!path.endsWith(".txt")) path = path+".txt";
        PcapDumper pcapDumper = pcap.dumpOpen(path);
        if (pcapDumper == null){
            throw new RuntimeException(pcap.getErr());
        }
        for (ExtractorJnetpcap extractor : bufList) {
            pcapDumper.dump(extractor.getPacket());
        }
        pcapDumper.close();
    }

    /**
     * 从离线文件中加载数据
     * */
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
    	System.out.println(devName);
        StringBuilder errBuf = new StringBuilder();
        pcap = Pcap.openLive("", Pcap.DEFAULT_SNAPLEN, Pcap.DEFAULT_PROMISC, 60*1000, errBuf); // openLive openOffLine
        checkFilter(); // 判断过滤条件，并初始化validFilterExpression
        try {
            Thread thread = new Thread(() -> pcap.loop(Pcap.LOOP_INFINITE, handler, model));
            thread.start();
        } catch(OutOfMemoryError om) {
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
            for (ExtractorJnetpcap extractor : bufList) {
                filterAdd(extractor);
            }
        }
        return true;
    }

    private void filterAdd(ExtractorJnetpcap extractor) {
        int s = WinPcap.offlineFilter(filter, extractor.getPacket().getCaptureHeader(), extractor.getPacket());
        if (s != 0){
            showList.add(extractor);	// showList从buf中提取部分内容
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

    synchronized private void bufListAdd(ExtractorJnetpcap extractor) {
        bufList.add(extractor);
    }

    public void stopCapture(){
    	try {
	        pcap.breakloop();
	        pcap.close(); // no close
    	} catch(NullPointerException e) {
    		e.printStackTrace();
    	}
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
        bufList.clear();	// 清空临时缓存
        showList.clear();
        model.setRowCount(0);
    }

    public DisplayColors getColors(int row) {
        return showList.get(row).getColors();
    }
}
