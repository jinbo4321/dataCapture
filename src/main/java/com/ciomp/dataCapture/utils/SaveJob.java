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

public class SaveJob implements Runnable {
    String dumperPath;
    String savePath;
    String filterExpression;
    PcapHandle handle;
    PcapDumper saveDumper;

    public SaveJob(PcapHandle handle, String dumperPath, String savePath, String filterExpression) {
    	this.handle = handle;
    	this.dumperPath = dumperPath;
        this.savePath = savePath;
        this.filterExpression = filterExpression;
        try {
			saveDumper = handle.dumpOpen(savePath);
		} catch (PcapNativeException | NotOpenException e) {
			e.printStackTrace();
		}
    }


    @Override
    public void run() {

        while (true) {
            try {
            	System.out.println(filterExpression.equals(null));
            	System.out.println(filterExpression.equals(""));
            	System.out.println(filterExpression=="");
                BpfProgram bpfProgram = handle.compileFilter(filterExpression, BpfProgram.BpfCompileMode.OPTIMIZE, (Inet4Address) InetAddress.getByName("255.255.255.255"));
                PcapPacket packet = handle.getNextPacketEx();
                if (bpfProgram.applyFilter(packet)) {
                    // 对符合过滤器的包进行处理
                	saveDumper.dump(packet);
                }
            } catch (EOFException e) {	// 文件末尾后flush将缓存写入内存并关闭dumper，然后break跳出while循环
    				try {
    					saveDumper.flush();
    					saveDumper.close();
					} catch (PcapNativeException | NotOpenException e1) {
					}
    				break;
            } catch (TimeoutException | PcapNativeException | NotOpenException | UnknownHostException ignored) {
            }
        }
    }
}
