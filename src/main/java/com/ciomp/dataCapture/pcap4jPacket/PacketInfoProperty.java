package com.ciomp.dataCapture.pcap4jPacket;

import java.awt.Color;

import com.ciomp.dataCapture.config.DisplayColors;

public class PacketInfoProperty {
	String name;
    private long no; // 程序中自增
    private String time; // 程序中自增
    private String src; // 自适应，无ip时使用mac
    private String dst;
    private String protocol;
    private int length;
    private String info;
    
    // table行颜色
    private final Color[] colorSet = {
    	    new Color(78, 243, 57),
    	    new Color(24, 195, 243),
    	    new Color(246, 238, 61),
    	    new Color(110, 110, 250),
    	    new Color(253, 133, 133),
    	    new Color(146, 190, 246) };

    public Object getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Object getNo() {
        return no;
    }

    public void setNo(long no) {
        this.no = no;
    }

    public Object getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public Object getSrc() {
        return src;
    }

    public void setSrc(String src) {
        this.src = src;
    }

    public Object getDst() {
        return dst;
    }

    public void setDst(String dst) {
        this.dst = dst;
    }

    public Object getProtocol() {
        return protocol;
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    public Object getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public Object getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }

    public DisplayColors getColors() {
//        return new DisplayColors(
//                new Color(0xcce8ff),
//                Color.white,
//                new Color(0xe5f3ff)
//        );
        return new DisplayColors(colorSet);
    }
}
