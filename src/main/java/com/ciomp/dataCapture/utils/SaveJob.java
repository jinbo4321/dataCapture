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

public class SaveJob implements Runnable {
    String dumperPath;
    String savePath;
    String filterExpression;
    PcapHandle handle;
    PcapDumper saveDumper;

    public SaveJob(String dumperPath, String savePath, String filterExpression) {
    	this.dumperPath = dumperPath;
        this.savePath = savePath;
        try {
			handle = Pcaps.openOffline(dumperPath);
			saveDumper = handle.dumpOpen(savePath);
		} catch (PcapNativeException | NotOpenException e) {
			e.printStackTrace();
		}
    }


    @Override
    public void run() {

        while (true) {
            try {
                BpfProgram bpfProgram = handle.compileFilter(filterExpression, BpfProgram.BpfCompileMode.OPTIMIZE, (Inet4Address) InetAddress.getByName("255.255.255.255"));
                PcapPacket packet = handle.getNextPacketEx();
                if (bpfProgram.applyFilter(packet)) {
                    // 对符合过滤器的包进行处理
                	saveDumper.dump(packet);
                }
            } catch (EOFException e) {
    			if (saveDumper != null) {
    				try {
    					saveDumper.flush();
    					saveDumper.close();
					} catch (PcapNativeException | NotOpenException e1) {
						e1.printStackTrace();
					}
    			}
                break;
            } catch (TimeoutException | PcapNativeException | NotOpenException | UnknownHostException ignored) {
            } finally {
            }
        }
    }
}
