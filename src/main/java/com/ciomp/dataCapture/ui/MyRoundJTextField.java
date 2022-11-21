package com.ciomp.dataCapture.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JTextField;
 
public class MyRoundJTextField extends JTextField{
	private static final long serialVersionUID = 1L;
	
	private int arcWidth;
	private int arcHeight;
	private int r = 0;
	private int g = 0;
	private int b = 0;
	
    public MyRoundJTextField(int arcWidth, int arcHeight, int r, int g, int b) {
//        super(size);
        setOpaque(false); // As suggested by @AVD in comment.
        this.arcWidth = arcWidth;
        this.arcHeight = arcHeight;
        this.r = r;
        this.g = g;
        this.b = b;
        
    }
    
    @Override
    public void setBounds(int x, int y, int width, int height) {
    	// TODO Auto-generated method stub
    	super.setBounds(x, y, width, height);
    }
    
    protected void paintComponent(Graphics graphic) {
         graphic.setColor(getBackground());
         graphic.fillRoundRect(0, 0, getWidth()-2, getHeight()-2, arcWidth, arcHeight);
         super.paintComponent(graphic);
    }
    protected void paintBorder(Graphics graphic) {
    	Graphics2D g2d = (Graphics2D) graphic;
    	//圆角抗锯齿
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
				RenderingHints.VALUE_ANTIALIAS_ON);
		g2d.setColor(new Color(r, g, b));
        
		g2d.drawRoundRect(0, 0, getWidth()-2, getHeight()-2, arcWidth, arcHeight);
    } 
}
