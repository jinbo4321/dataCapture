package com.ciomp.dataCapture.packet;

public class PacketInfoProperty{
	Object name;
    private Object no; // 程序中自增
    private Object time; // 程序中自增
    private Object src; // 自适应，无ip时使用mac
    private Object dst;
    private Object protocol;
    private Object length;
    private Object info;

    public Object getName() {
        return name;
    }

    public void setName(Object name) {
        this.name = name;
    }

    public Object getNo() {
        return no;
    }

    public void setNo(Object no) {
        this.no = no;
    }

    public Object getTime() {
        return time;
    }

    public void setTime(Object time) {
        this.time = time;
    }

    public Object getSrc() {
        return src;
    }

    public void setSrc(Object src) {
        this.src = src;
    }

    public Object getDst() {
        return dst;
    }

    public void setDst(Object dst) {
        this.dst = dst;
    }

    public Object getProtocol() {
        return protocol;
    }

    public void setProtocol(Object protocol) {
        this.protocol = protocol;
    }

    public Object getLength() {
        return length;
    }

    public void setLength(Object length) {
        this.length = length;
    }

    public Object getInfo() {
        return info;
    }

    public void setInfo(Object info) {
        this.info = info;
    }
}
