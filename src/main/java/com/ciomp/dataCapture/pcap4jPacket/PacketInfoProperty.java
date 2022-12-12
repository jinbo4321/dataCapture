package com.ciomp.dataCapture.pcap4jPacket;

import java.awt.Color;

import com.ciomp.dataCapture.config.DisplayColors;

public class PacketInfoProperty implements ModelAccessor{
	String name;
    private long no; // 程序中自增
    private String time; // 程序中自增
    private String src; // 自适应，无ip时使用mac
    private String dst;
    private String protocol;
    private int length;
    private String info;
    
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
    
    @Override
    public long getNo() {
        return no;
    }

    public void setNo(long no) {
        this.no = no;
    }
    
    @Override
    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }
    
    @Override
    public String getSrc() {
        return src;
    }

    public void setSrc(String src) {
        this.src = src;
    }
    
    @Override
    public String getDst() {
        return dst;
    }

    public void setDst(String dst) {
        this.dst = dst;
    }
    
    @Override
    public String getProtocol() {
        return protocol;
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }
    
    @Override
    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }
    
    @Override
    public String getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }
    
    @Override
    public DisplayColors getColors() {
        return new DisplayColors(colorSet);
    }

	@Override
	public String toHexDump() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String toTextFormatterDump() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String toXmlFormatterDump() {
		// TODO Auto-generated method stub
		return null;
	}

}
