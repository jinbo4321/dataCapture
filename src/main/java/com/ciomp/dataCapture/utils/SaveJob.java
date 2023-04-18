package com.ciomp.dataCapture.utils;

import java.io.EOFException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.concurrent.TimeoutException;

import org.pcap4j.core.BpfProgram;
import org.pcap4j.core.NotOpenException;
import org.pcap4j.core.PcapDumper;
import org.pcap4j.core.PcapHandle;
import org.pcap4j.core.PcapNativeException;
import org.pcap4j.core.PcapPacket;
import org.pcap4j.core.Pcaps;

public class SaveJob {
    String dumperPath;
    String savePath;
    String filterExpression;
    PcapDumper saveDumper;
    
    public SaveJob(String dumperPath, String savePath,  String filterExpression) {
    	this.dumperPath = dumperPath;
        this.savePath = savePath;
        this.filterExpression = filterExpression;
        startSave();
    }

    public void startSave(){
		try {
			PcapHandle offlineHandle = Pcaps.openOffline(dumperPath);;
			saveDumper = offlineHandle.dumpOpen(savePath);
	        while (true) {
	            try {
	                BpfProgram bpfProgram = offlineHandle.compileFilter(filterExpression, BpfProgram.BpfCompileMode.OPTIMIZE, (Inet4Address) InetAddress.getByName("255.255.255.255"));
	                PcapPacket packet = offlineHandle.getNextPacketEx();
	                if (bpfProgram.applyFilter(packet)) {
	                    // 对符合过滤器的包进行处理
	                	saveDumper.dump(packet);
	                }
	            } catch (EOFException e) {	// 文件末尾后flush将缓存写入内存并关闭dumper，然后break跳出while循环
	    				try {
	    					saveDumper.flush();
	    					saveDumper.close();
						} catch (PcapNativeException | NotOpenException e1) {}
	    				break;
	            } catch (TimeoutException | PcapNativeException | NotOpenException | UnknownHostException ignored) {
	            }
	        }
		} catch (PcapNativeException | NotOpenException e2) {
			e2.printStackTrace();
		}
    }
}
