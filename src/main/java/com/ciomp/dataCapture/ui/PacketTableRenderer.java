package com.ciomp.dataCapture.ui;

import java.awt.Component;

import javax.swing.JTable;

import com.ciomp.dataCapture.service.CaptureServiceJnetpcap;
import com.ciomp.dataCapture.service.CaptureServicePcap4j;

public class PacketTableRenderer extends HoverTableRenderer {
    private static final long serialVersionUID = 1L;

    private boolean colored;
//    private CaptureServiceJnetpcap service;
//    public PacketTableRenderer(CaptureServiceJnetpcap service){
//        this.service = service;
//        this.colored = false;
//    }

    private CaptureServicePcap4j service;
    public PacketTableRenderer(CaptureServicePcap4j service){
        this.service = service;
        this.colored = false;
    }

    public void setColored(boolean colored) {
        this.colored = colored;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        if (colored){
            setColor(isSelected, row, service.getColors(row));
        }else {
            setColor(isSelected, row, defaultColors);
        }
        setValue(value);
        return this;
    }
}
