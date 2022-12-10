package com.ciomp.dataCapture.service;

import java.io.EOFException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeoutException;

import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import org.pcap4j.core.BpfProgram;
import org.pcap4j.core.BpfProgram.BpfCompileMode;
import org.pcap4j.core.NotOpenException;
import org.pcap4j.core.PacketListener;
import org.pcap4j.core.PcapDumper;
import org.pcap4j.core.PcapHandle;
import org.pcap4j.core.PcapNativeException;
import org.pcap4j.core.PcapNetworkInterface.PromiscuousMode;
import org.pcap4j.core.PcapPacket;
import org.pcap4j.core.Pcaps;

import com.ciomp.dataCapture.capture.DisplayColors;
import com.ciomp.dataCapture.packet.PacketInfoProperty;
import com.ciomp.dataCapture.packet.PacketProperty;
import com.ciomp.dataCapture.ui.MainFrame;
import com.ciomp.dataCapture.utils.PacketHandle;

public class CaptureServicePcap4j {
    private final DefaultTableModel model;
    private final LinkedList<PacketProperty> bufList;
    private final List<PacketProperty> showList;  // 提取器
    public ArrayList<PacketProperty> packetPropertyArrayList = new ArrayList<>();
    JTable packetTable;
    private PcapHandle handle;
    private PcapDumper dumper;  // 用于存储到默认缓冲区
    
    private boolean validFilterExpression;
    private String filterExpression;
    
    int num = 0;
    
    private final PacketListener listener = new PacketListener() {
		@Override
		public void gotPacket(PcapPacket packet) {	// handle  loop获取到的packet
			PacketProperty packetProperty = PacketHandle.Pipeline(packet);
			PacketInfoProperty packetInfoProperty = packetProperty.getInfo();
            packetInfoProperty.setNo(num);
			updateValue(packetProperty);
	        bufListAdd(packetProperty);
	        if (validFilterExpression){
	            filterAdd(packetProperty);
	        }
		}
	};

    public CaptureServicePcap4j(DefaultTableModel model) {
        this.model = model;
        bufList = new LinkedList<>();
        showList = new ArrayList<>();
        packetTable = MainFrame.packetTable; // 然后调用updateValue  和  PacketProperty call()
    }

    public void dumpToFile(String path){
//        if (!path.endsWith(".txt")) path = path+".txt";
//        PcapDumper pcapDumper;
//		try {
//			pcapDumper = handle.dumpOpen(path);
//	        if (pcapDumper == null){
//	            throw new RuntimeException(pcap.getErr());
//	        } 
//	        else
//	            for (ExtractorPcap4j extractor : bufList) {
//	    			pcapDumper.dump(extractor.getPacket());
//	            }
//	        pcapDumper.close();
//		} catch (PcapNativeException | NotOpenException e1) {
//			e1.printStackTrace();
//		}
    }

    public void loadFromFile(String path) throws PcapNativeException, InterruptedException, NotOpenException{
        PcapHandle staticPcap = Pcaps.openOffline(path);	// 打开离线文件
        clearHistory();
        checkFilter();
        staticPcap.loop(-1, listener);
        staticPcap.close();
    }

    public void startCapture(String devName) throws PcapNativeException, NotOpenException{
    	/**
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
                BpfProgram bpfProgram = null;
				try {
					bpfProgram = handle.compileFilter(MainFrame.captureFilterField.getText(), BpfProgram.BpfCompileMode.OPTIMIZE, (Inet4Address) InetAddress.getByName("255.255.255.255"));
				} catch (UnknownHostException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				} catch (PcapNativeException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
                PcapPacket packet = null;
				try {
					packet = handle.getNextPacketEx();
				} catch (EOFException | PcapNativeException | TimeoutException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
                dumper.dump(packet);
                num++;
                if (bpfProgram.applyFilter(packet)) {
                    // 对符合过滤器的包进行处理
                    PacketProperty packetProperty = PacketHandle.Pipeline(packet);
                    PacketInfoProperty packetInfoProperty = packetProperty.getInfo();
                    packetInfoProperty.setNo(num);
                    this.updateValue(packetProperty);
                }
            } catch (NotOpenException e) {
                break;
            }
        }
        */
        
    	
    	/**
        checkFilter();
        int snaplen = 0;  // 64 * 1024，snaplen表示从一个包中截取的字节数，0表示包不截断，抓完整的数据包，默认的话 tcpdump 只显示部分数据包，默认68字节
    	int timeout = 50;
        PcapHandle.Builder phb = new PcapHandle.Builder(devName)
        									   .snaplen(snaplen)
        									   .promiscuousMode(PromiscuousMode.PROMISCUOUS)
        									   .timeoutMillis(timeout)
        									   .bufferSize(1 * 1024 * 1024);
		handle = phb.build();
		System.out.println(MainFrame.captureFilterField.getText());
		handle.setFilter(MainFrame.captureFilterField.getText(), BpfCompileMode.OPTIMIZE);//MainFrame.captureFilterField.getText() 过滤条件
		// 开启循环抓包线程
        Thread thread = new Thread(() -> {
			try {
				handle.loop(-1, listener);
			} catch (PcapNativeException | InterruptedException | NotOpenException e) {
				// 抛出中断异常，不做处理
			}
		});
        thread.start();
        */
    	

    	ExecutorService executorService = Executors.newCachedThreadPool();
    	int snaplen = 512;  // 64 * 1024，snaplen表示从一个包中截取的字节数，0表示包不截断，抓完整的数据包，默认的话 tcpdump 只显示部分数据包，默认68字节
    	int timeout = 500;
        PcapHandle.Builder phb = new PcapHandle.Builder(devName)
        									   .snaplen(snaplen)
        									   .promiscuousMode(PromiscuousMode.PROMISCUOUS)
        									   .timeoutMillis(timeout)
        									   .bufferSize(1 * 1024 * 1024);
		handle = phb.build();
//		handle.compileFilter(devName, null, null); // 检测过滤器
        executorService.submit(() -> {
			try {
				String filter = "";// 过滤条件
				PacketListener listener = new PacketListener() {
					@Override
					public void gotPacket(PcapPacket packet) {	// handle  loop获取到的packet						
						PacketProperty packetProperty = PacketHandle.Pipeline(packet);
						PacketInfoProperty packetInfoProperty = packetProperty.getInfo();
			            packetInfoProperty.setNo(num);
						updateValue(packetProperty);
				        bufListAdd(packetProperty);
				        System.out.println(packetProperty);
				        if (validFilterExpression){
				            filterAdd(packetProperty);
				        }
					}
				};
				handle.setFilter(filter, BpfCompileMode.OPTIMIZE);
				System.out.println("---------------line num---------------"+Thread.currentThread().getStackTrace()[1].getLineNumber());
				handle.loop(-1, listener);
			} catch (PcapNativeException | InterruptedException | NotOpenException e) {
				e.printStackTrace();
			}
		});
    }

    private void checkFilter() {
//        validFilterExpression = Pcap.compileNoPcap(Pcap.DEFAULT_SNAPLEN, 1, filter, filterExpression, 1, 0) != -1;
    	System.out.println(filterExpression);
    }

    protected void updateValue(PacketProperty packetProperty) { //packetTable更新数据
        if (packetProperty!=null) {
            packetPropertyArrayList.add(packetProperty);
            PacketInfoProperty t = packetProperty.getInfo();  //返回PacketInfoProperty 对象
            System.out.println(t);
            filterAdd(packetProperty);	// PacketTable赋值，PacketInfoProperty为列表字段
        }

    }

    public boolean setNewFilterExpression(String exp){
        filterExpression = exp;
        checkFilter();
        if (!validFilterExpression) return false;
        synchronized (this){
            showList.clear();
            model.setRowCount(0);
            for (PacketProperty packetProperty : bufList) {
                filterAdd(packetProperty);
            }
        }
        return true;
    }

    private void filterAdd(PacketProperty packetProperty) {
        showList.add(packetProperty);
        model.addRow(new Object[]{
        		packetProperty.getInfo().getNo(),
        		packetProperty.getInfo().getTime().toString(),
        		packetProperty.getInfo().getSrc(),
        		packetProperty.getInfo().getDst(),
        		packetProperty.getInfo().getProtocol(),
        		packetProperty.getInfo().getLength(),
        		packetProperty.getInfo().getInfo()
        });
    }

    synchronized private void bufListAdd(PacketProperty packetProperty) {
        bufList.add(packetProperty);
    }

    public void stopCapture(){
		try {
			handle.breakLoop();
			handle.close();
			if(dumper!=null) {
			    dumper.flush();
			    dumper.close();
			}
		} catch (NotOpenException | PcapNativeException e) {
			e.printStackTrace();
		}
    }

    public String getPacketDetail(int index, String style){
//        if (style.equals("Xml"))
//            return showList.get(index).toXmlFormatterDump();
//        return showList.get(index).toTextFormatterDump();
    	return null;
    }
    public String getPacketHex(int index){
//        return showList.get(index).toHexDump();
    	return null;
    }

    public void clearHistory() {
        bufList.clear();
        showList.clear();
        model.setRowCount(0);
    }

    public DisplayColors getColors(int row) {
        return showList.get(row).getInfo().getColors();
    }
}
