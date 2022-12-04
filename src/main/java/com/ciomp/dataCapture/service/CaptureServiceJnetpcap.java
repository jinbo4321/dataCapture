package com.ciomp.dataCapture.service;

import com.ciomp.dataCapture.capture.DisplayColors;
import com.ciomp.dataCapture.capture.Extractor;
import com.ciomp.dataCapture.capture.Extractors;
import org.jnetpcap.Pcap;
import org.jnetpcap.PcapBpfProgram;
import org.jnetpcap.PcapDumper;
import org.jnetpcap.packet.PcapPacketHandler;
import org.jnetpcap.winpcap.WinPcap;

import javax.swing.table.DefaultTableModel;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class CaptureServiceJnetpcap {
    private final DefaultTableModel model;
    private final PcapBpfProgram filter;
    private Pcap pcap;
    private final LinkedList<Extractor> bufList;
    private final List<Extractor> showList;  // 提取器


    private String filterExpression = "";
    private boolean validFilterExpression;

    private final PcapPacketHandler<Object> handler = (packet, user) -> {
        Extractor extractor = Extractors.createExtractor(packet);
        bufListAdd(extractor);
        if (validFilterExpression){
            filterAdd(extractor);
        }
    };


    public CaptureServiceJnetpcap(DefaultTableModel model) {
        this.model = model;
        bufList = new LinkedList<>();
        showList = new ArrayList<>();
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
        pcap = Pcap.openLive(devName, Pcap.DEFAULT_SNAPLEN, Pcap.DEFAULT_PROMISC, 60*1000, errBuf);
        checkFilter();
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
