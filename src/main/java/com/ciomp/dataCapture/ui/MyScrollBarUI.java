package com.ciomp.dataCapture.ui;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicScrollBarUI;
 
 public class MyScrollBarUI extends BasicScrollBarUI {
 
     // 手柄宽度
     private static final int thumbWidth = 15;
     private static final int arcWidth = 0;
     private static final int arcHeight = 0;

     //手柄透明度
     private static final float opaque = 0.8f;
     // 手柄边框颜色

     // 手柄颜色
     private static final Color thumbColorFrom = new Color(22, 35, 73);
     private static final Color thumbColorTo = new Color(20, 215, 70);
 
     // 滑道颜色
     private static final Color backColorFrom = new Color(255, 255, 255);
     private static final Color backColorTo = new Color(255, 255, 255);
     
     public MyScrollBarUI() {
     }
 
     /**
      * 设置滚动条的宽度
      */
     @Override
     public Dimension getPreferredSize(JComponent c) {
         // TODO Auto-generated method stub
         c.setPreferredSize(new Dimension(thumbWidth, thumbWidth));
         return super.getPreferredSize(c);
     }
     // 重绘滑块的滑动区域背景
     @Override
     public void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
         Graphics2D g2 = (Graphics2D) g;
         GradientPaint gp = null;
         //判断滚动条是垂直的 还是水平的
         if (this.scrollbar.getOrientation() == JScrollBar.VERTICAL) {
            //设置画笔
            // 颜色渐变
            gp = new GradientPaint(0, 0, backColorFrom, 0, trackBounds.height, backColorTo);
        }
        if (this.scrollbar.getOrientation() == JScrollBar.HORIZONTAL) {
            gp = new GradientPaint(0, 0, backColorFrom, trackBounds.width, 0, backColorTo);
        }
        g2.setPaint(gp);
        //填充Track
        g2.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        //绘制Track的边框
        /* 		g2.setColor(new Color(175, 155, 95));
         		g2.drawRect(trackBounds.x, trackBounds.y, trackBounds.width - 1,
                trackBounds.height - 1);
                */
        if (trackHighlight == BasicScrollBarUI.DECREASE_HIGHLIGHT)
            this.paintDecreaseHighlight(g);
        if (trackHighlight == BasicScrollBarUI.INCREASE_HIGHLIGHT)
            this.paintIncreaseHighlight(g);
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
        // 把绘制区的x，y点坐标定义为坐标系的原点
        g.translate(thumbBounds.x, thumbBounds.y);
        // 设置把手颜色
//        g.setColor(thumbColor);
        // 画一个圆角矩形
        g.drawRoundRect(0, 0, thumbBounds.width - 1, thumbBounds.height - 1, arcWidth, arcHeight);
        // 消除锯齿
        Graphics2D g2 = (Graphics2D) g;
        RenderingHints rh = new RenderingHints(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.addRenderingHints(rh);
        // 半透明
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opaque));
        // 设置填充颜色，这里设置了渐变，由下往上
        g2.setPaint(new GradientPaint(c.getWidth() / 2, 1, thumbColorFrom, c.getWidth() / 2, c.getHeight(),
                thumbColorTo));
        // 填充圆角矩形
        g2.fillRoundRect(0, 0, thumbBounds.width - 1, thumbBounds.height - 1, arcWidth, arcHeight);
    }
    /**
     * 创建滚动条上方的按钮
     */
    @Override
    protected JButton createIncreaseButton(int orientation) {
    	// BasicArrowButton(int direction, Color background, Color shadow, Color darkShadow, Color highlight)
        JButton button = new BasicArrowButton(
        		orientation,
        		Color.white,
        		null,
        		Color.black,
        		null);
        button.setBorder(null);
        return button;
    }

    /**
     * 创建滚动条下方的按钮
     */
    @Override
    protected JButton createDecreaseButton(int orientation) {
    	// BasicArrowButton(int direction, Color background, Color shadow, Color darkShadow, Color highlight)
        JButton button = new BasicArrowButton(
        		orientation,
        		Color.white,
        		null,
        		Color.black,
        		null);
        button.setBorder(null);
        return button;
    }

    public static void main(String[] args) {

        JFrame jf = new JFrame("测试窗口");
        jf.setSize(1500, 800);
        jf.setLocationRelativeTo(null);
        jf.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JPanel jp = new JPanel();
        GridLayout gridLayout = new GridLayout(0, 4, 0, 0);
        jp.setLayout(gridLayout);
        for (int index = 0; index < 1000; index++) {
            jp.add(new JButton("asssssssssssssssssssssssssssssssssssss"));
        }
        JScrollPane scrollPane = new JScrollPane();
        //        scrollPane.getVerticalScrollBar().setUI(new DemoScrollBarUI());
        scrollPane.getVerticalScrollBar().setUI(new MyScrollBarUI());

        //                scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        //        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setViewportView(jp);
        jf.add(scrollPane);
        jf.setVisible(true);

    }
}