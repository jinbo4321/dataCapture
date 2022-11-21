package com.ciomp.dataCapture.ui;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

import javax.swing.ImageIcon;
import javax.swing.JButton;
 
 
public class MyRoundRectButton extends JButton {
	    //判断类的serialVersionUID来验证版本一致性的
	    private static final long serialVersionUID = 39082560987930759L; 
	    
	    /*public static final Color BUTTON_COLOR1 = new Color(125, 161, 237);  
	    public static final Color BUTTON_COLOR2 = new Color(91, 118, 173);  */
	    //按下按钮时字体的默认颜色
	    private Color hoveredColor = new Color(135, 135, 135, 208);
	    private Color pressedColor = new Color(80, 80, 80, 208);
	    private Color releasedColor = new Color(0,0,0,0); 
	    //默认字体
	    private Font font = new Font("system", Font.PLAIN, 12);
	    //判断是否按下
	    private boolean hover;  
	    private float clickTran = 0.6F, exitTran = 1F;
	    //修改按下后透明度
	    public void setClickTran(float tran) {
	    	clickTran = tran;
	    }
	  //修改按下前透明度
	    public void setExitTran(float tran) {
	    	exitTran = tran;
	    }
		//悬浮是时按钮颜色
		public void setHoveredColor(Color hoveredColor) {
			this.hoveredColor = hoveredColor;
		}
		//按下后按钮颜色
		public void setPressedColor(Color pressedColor) {
			this.pressedColor = pressedColor;
		}
		//松开后按钮颜色
		public void setReleasedColor(Color releasedColor) {
			this.releasedColor = releasedColor;
		}
		
		public MyRoundRectButton(ImageIcon icon) {
	    	setIcon(icon);
	        Init();
	    }
	    public MyRoundRectButton(String name) {
	    	setText(name);
	    	Init();
	    }
	    public MyRoundRectButton(String name, ImageIcon icon) {
	    	setIcon(icon);
	    	setText(name);
	    	Init();
	    }
	    
	    public void Init() {
	    	setFont(font);  
            setForeground(releasedColor);
	        setBorderPainted(false);  
//	        setForeground(BUTTON_FOREGROUND_COLOR1);  
	        setOpaque(false);
	        setFocusPainted(false);  
	        setContentAreaFilled(false);  
	        
	        addMouseListener(new MouseAdapter() {  
	            @Override  
	            public void mouseEntered(MouseEvent e) {  //鼠标移动到上面时
	                setForeground(hoveredColor);
//	                setBackground(Color.pink);
	                hover = true;  
	                repaint();  
	            }  
	  
	            @Override  
	            public void mouseExited(MouseEvent e) {  //鼠标移开时
	                setForeground(releasedColor);  
//	                setBackground(Color.yellow);
	                hover = false;  
	                repaint();  
	            }  
	            @Override
	            public void mousePressed(MouseEvent e) {
	                setForeground(pressedColor);
//	                setBackground(Color.yellow);
	                hover = true;  
	                repaint();  
	            }
	            @Override
	            public void mouseReleased(MouseEvent e) {
	                setForeground(releasedColor);
//	                setBackground(Color.yellow);
	                hover = true;  
	                repaint();  
	            }
	        });  
	    }
	    
	    @Override  
	    protected void paintComponent(Graphics g) {  
	        Graphics2D g2d = (Graphics2D) g.create();  
	        int h = getHeight();  
	        int w = getWidth();  
	        float tran = clickTran;  
	        if (!hover) {  
//	            tran = 0.3F;  
//	        	tran = 0.6F;  
	        	tran = exitTran;
	        }  
	  
	        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,  
	                RenderingHints.VALUE_ANTIALIAS_ON);  

	        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,  
	                tran));  
	        RoundRectangle2D.Float r2d = new RoundRectangle2D.Float(0, 0, w - 1,  
	                h - 1, 5, 5);  
	        g2d.clip(r2d.getBounds2D());  

//	        g2d.fillRect(0, 0, w, h);  // 按坐标填充
	        g2d.fill(r2d);  // 按区域填充
//	        g2d.drawRoundRect(0, 0, w-2, h-2, 20, 20);  
	        g2d.dispose();  
	        super.paintComponent(g);  
	    }  
	    
}