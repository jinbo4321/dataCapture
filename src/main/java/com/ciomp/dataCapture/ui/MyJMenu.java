package com.ciomp.dataCapture.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JPopupMenu;
import javax.swing.plaf.basic.BasicMenuUI;


public class MyJMenu extends JMenu{
    //判断类的serialVersionUID来验证版本一致性的
    private static final long serialVersionUID = 39082560987930759L; 
    
    //默认字体
    private Font font = new Font("微软雅黑", Font.PLAIN, 12);
    Color iniBackground = new Color(250, 250, 250);
    Color iniForeground = new Color(0, 0, 0);
    
	public MyJMenu(ImageIcon icon) {
    	setIcon(icon);
        Init();
    }
    public MyJMenu(String name) {
    	setText(name);
    	Init();
    }
    
    public void Init() {
        JPopupMenu jp = getPopupMenu();
//        jp.setBorderPainted(false);	// JPopupMenu设为无边框
//        jp.setBorder(BorderFactory.createRaisedBevelBorder());
        jp.setBorder(BorderFactory.createCompoundBorder(
                ShadowBorder.newBuilder().shadowSize(2).topLeft().build(),
                BorderFactory.createLineBorder(new Color(238,238,238))));
        jp.setBackground(iniBackground);
        jp.setForeground(iniForeground);
        setComponentPopupMenu(jp);
        
    	setFont(font);  
        setBorder(null);
        setOpaque(true);
		setUI(new MenuUI(new Color(143, 201, 247)));// 设置鼠标移入时菜单背景，定义了新类来实现
        // 设置JMenu鼠标悬浮背景色
        setOpaque(true);
        addMouseListener(new MouseAdapter() {
        	@Override
        	public void mouseEntered(MouseEvent e) {
        		setBackground(new Color(211, 231, 246));
        	}
        	@Override
        	public void mouseExited(MouseEvent e) {
        		setBackground(iniBackground);
        	}
        });
    }
    
	// 重写Menu背景颜色类
	class MenuUI extends BasicMenuUI {
		public MenuUI(Color backgroundColor) {
			super.selectionBackground = backgroundColor;
		}
	}
}
