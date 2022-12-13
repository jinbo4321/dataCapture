package com.ciomp.dataCapture.pcap4Extractor;

import java.awt.Color;

import com.ciomp.dataCapture.config.DisplayColors;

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
    

    public DisplayColors getColors() {
        return new DisplayColors(
                new Color(0xB2BFE7),
                Color.white,
                new Color(0xDBE0EF)
        );
    }
}
