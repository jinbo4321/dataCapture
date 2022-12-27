package com.ciomp.dataCapture.pcap4jExtractor;

public class PacketDataProperty implements Property, Cloneable {
	String name;
    char[] txt;
    String[] hex;

    public String[] getHex() {
        return hex;
    }

    public String[] hexProperty() {
        return hex;
    }

    public void setHex(String[] hex) {
        this.hex = hex;
    }

    public char[] getTxt() {
        return txt;
    }

    public char[] txtProperty() {
        return txt;
    }

    public void setTxt(char[] txt) {
        this.txt = txt;
    }

    @Override
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public Property clone() {
        try {
            return (PacketDataProperty) super.clone();
        } catch (CloneNotSupportedException e) {
            e.printStackTrace();
        }
        return null;
    }
}
