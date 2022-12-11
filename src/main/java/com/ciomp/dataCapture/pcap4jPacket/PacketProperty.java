package com.ciomp.dataCapture.pcap4jPacket;

public class PacketProperty implements Property {
	String name;
	PacketInfoProperty info;
	PacketHeaderProperty header;
    PacketDataProperty data;

    @Override
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setInfo(PacketInfoProperty info) {
        this.info = info;
    }

    public PacketInfoProperty getInfo() {
        return info;
    }

    public void setHeader(PacketHeaderProperty header) {
        this.header = header;
    }

    public PacketHeaderProperty getHeader() {
        return header;
    }

    public void setData(PacketDataProperty data) {
        this.data = data;
    }

    public PacketDataProperty getData() {
        return data;
    }
}
