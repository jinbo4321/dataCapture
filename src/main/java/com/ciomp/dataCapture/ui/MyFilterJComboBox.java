package com.ciomp.dataCapture.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxUI;

public class MyFilterJComboBox extends JComboBox<Object>{
	private static final long serialVersionUID = 1L;
	
	private int arcWidth;
	private int arcHeight;
	private int r = 0;
	private int g = 0;
	private int b = 0;
	
    public MyFilterJComboBox(int arcWidth, int arcHeight, int r, int g, int b) {
//        super(size);
        setOpaque(false); // As suggested by @AVD in comment.
        this.arcWidth = arcWidth;
        this.arcHeight = arcHeight;
        this.r = r;
        this.g = g;
        this.b = b;
        setUI(new My_basicbox_UI());
    }
    
    @Override
    public void setBounds(int x, int y, int width, int height) {
    	// TODO Auto-generated method stub
    	super.setBounds(x, y, width, height);
    }
    @Override
    protected void paintComponent(Graphics graphic) {
         graphic.setColor(new Color(50, 50, 50));
         graphic.fillRoundRect(0, 0, getWidth()-2, getHeight()-2, arcWidth, arcHeight);
         super.paintComponent(graphic);
    }
    @Override
    protected void paintBorder(Graphics graphic) {
    	Graphics2D g2d = (Graphics2D) graphic;
    	//圆角抗锯齿
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2d.setColor(new Color(50, 50, 50));
		g2d.drawRoundRect(5, 5, getWidth()-2, getHeight()-2, 6, 6);
    } 
    
    private class My_basicbox_UI extends BasicComboBoxUI {
		@Override
		public void paint(Graphics g, JComponent c) {
			hasFocus = comboBox.hasFocus();
			Graphics2D g2 = (Graphics2D) g;
			Rectangle bounds = rectangleForCurrentValue();

			paintCurrentValueBackground(g2, bounds, hasFocus);
			paintCurrentValue(g2, bounds, hasFocus);
		}
		
		@Override
		protected JButton createArrowButton() {
			JButton arrowbutton = new BasicArrowButton(
														BasicArrowButton.SOUTH, 
														new Color(222, 222, 222),
														null,
														Color.BLACK, 
														null);
			arrowbutton.setBorder(null);
			return arrowbutton;
		}
	}
}
