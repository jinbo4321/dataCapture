package com.ciomp.dataCapture.pcap4jExtractor;

import java.util.LinkedList;

public class PacketHeaderProperty implements Property{
	String name;
	LinkedList<PPacket> header  = new LinkedList<>();

    public LinkedList<PPacket> getHeader() {
        return header;
    }

    public void setHeader(LinkedList<PPacket> header) {
        this.header = header;
    }

    @Override
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
