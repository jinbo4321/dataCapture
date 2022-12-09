package com.ciomp.dataCapture.service;

import java.io.EOFException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.TimeoutException;

import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import org.jnetpcap.Pcap;
import org.jnetpcap.PcapBpfProgram;
import org.jnetpcap.winpcap.WinPcap;
import org.pcap4j.core.BpfProgram.BpfCompileMode;
import org.pcap4j.core.BpfProgram;
import org.pcap4j.core.NotOpenException;
import org.pcap4j.core.PacketListener;
import org.pcap4j.core.PcapDumper;
import org.pcap4j.core.PcapHandle;
import org.pcap4j.core.PcapNativeException;
import org.pcap4j.core.PcapNetworkInterface.PromiscuousMode;
import org.pcap4j.core.PcapPacket;
import org.pcap4j.core.Pcaps;
import org.pcap4j.packet.Packet;

import com.ciomp.dataCapture.capture.DisplayColors;
import com.ciomp.dataCapture.capture.ExtractorPcap4j;
import com.ciomp.dataCapture.capture.ExtractorsPcap4j;
import com.ciomp.dataCapture.packet.PacketInfoProperty;
import com.ciomp.dataCapture.packet.PacketProperty;
import com.ciomp.dataCapture.ui.MainFrame;
import com.ciomp.dataCapture.utils.PacketHandle;

public class CaptureServicePcap4j {
    private final DefaultTableModel model;
    private final PcapBpfProgram filter;
    private Pcap pcap;
    private PcapHandle handle;
    private final LinkedList<PacketInfoProperty> bufList;
    private final List<PacketInfoProperty> showList;  // 提取器
    public ArrayList<PacketProperty> packetPropertyArrayList = new ArrayList<>();
    JTable packetTable;
    public PcapDumper dumper;  // 用于存储到默认缓冲区
    
    private String filterExpression = "";
    private boolean validFilterExpression;
    
    private final PacketListener listener = new PacketListener() {
		@Override
		public void gotPacket(PcapPacket packet) {	// handle  loop获取到的packet
			ExtractorPcap4j extractor = ExtractorsPcap4j.createExtractor(packet);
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
        packetTable = MainFrame.packetTable; // 然后调用updateValue  和  PacketProperty call()
    }

    public void dumpToFile(String path){
        if (!path.endsWith(".txt")) path = path+".txt";
        PcapDumper pcapDumper;
		try {
			pcapDumper = handle.dumpOpen(path);
	        if (pcapDumper == null){
	            throw new RuntimeException(pcap.getErr());
	        } 
	        else
	            for (ExtractorPcap4j extractor : bufList) {
	    			pcapDumper.dump(extractor.getPacket());
	            }
	        pcapDumper.close();
		} catch (PcapNativeException | NotOpenException e1) {
			e1.printStackTrace();
		}
    }

    public void loadFromFile(String path) throws PcapNativeException, InterruptedException, NotOpenException{
        PcapHandle staticPcap = Pcaps.openOffline(path);	// 打开离线文件
        clearHistory();
        checkFilter();
        staticPcap.loop(-1, listener);
        staticPcap.close();
    }

    public void startCapture(String devName) throws PcapNativeException, NotOpenException{
    	int snaplen = 0;  // 64 * 1024，snaplen表示从一个包中截取的字节数，0表示包不截断，抓完整的数据包，默认的话 tcpdump 只显示部分数据包，默认68字节
        boolean loop = true;
        loop = true;
        int timeout = 50;
        PcapHandle.Builder phb = new PcapHandle
						        		.Builder(devName)
						        		.snaplen(snaplen)
						        		.promiscuousMode(PromiscuousMode.PROMISCUOUS)
						        		.timeoutMillis(timeout)
						        		.bufferSize(1 * 1024 * 1024);
        handle = phb.build();
        
        int num = 0;
        while (loop) {
            try {
                BpfProgram bpfProgram = handle.compileFilter(MainFrame.captureFilterField.getText(), BpfProgram.BpfCompileMode.OPTIMIZE, (Inet4Address) InetAddress.getByName("255.255.255.255"));
                PcapPacket packet = handle.getNextPacketEx();
                dumper.dump(packet);
                num++;
                if (bpfProgram.applyFilter(packet)) {
                    // 对符合过滤器的包进行处理
                    PacketProperty packetProperty = PacketHandle.Pipeline(packet);
                    PacketInfoProperty packetInfoProperty = packetProperty.getInfo();
                    packetInfoProperty.setNo(num);
                    this.updateValue(packetProperty);
                }
            } catch (EOFException | PcapNativeException | TimeoutException | UnknownHostException ignored) {
            } catch (NotOpenException e) {
                break;
            }
        }
        
        /**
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
		handle = phb.build();
		String filter = "";// 过滤条件
		handle.setFilter(filter, BpfCompileMode.OPTIMIZE);
		// 开启循环抓包线程
        Thread thread = new Thread(() -> {
			try {
				handle.loop(-1, listener);
			} catch (PcapNativeException | InterruptedException | NotOpenException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		});
        thread.start();
          
         
         */
    }
    
    protected void updateValue(PacketProperty packetProperty) { //packetTable更新数据
        if (packetProperty!=null) {
            packetPropertyArrayList.add(packetProperty);
            PacketInfoProperty t = packetProperty.getInfo();  //返回PacketInfoProperty 对象
            System.out.println(t);
            filterAdd(packetProperty.getInfo());	// PacketTable赋值，PacketInfoProperty为列表字段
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
            for (PacketInfoProperty packetInfoProperty : bufList) {
                filterAdd(packetInfoProperty);
            }
        }
        return true;
    }

    private void filterAdd(PacketInfoProperty packetInfoProperty) {
        showList.add(packetInfoProperty);
        model.addRow(new Object[]{
        		packetInfoProperty.getNo(),
        		packetInfoProperty.getTime().toString(),
        		packetInfoProperty.getSrc(),
        		packetInfoProperty.getDst(),
        		packetInfoProperty.getProtocol(),
        		packetInfoProperty.getLength(),
        		packetInfoProperty.getInfo()
        });
    }

    synchronized private void bufListAdd(PacketInfoProperty packetInfoProperty) {
        bufList.add(packetInfoProperty);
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
