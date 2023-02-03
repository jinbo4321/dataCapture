package com.ciomp.dataCapture.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.ImageIcon;
import javax.swing.JMenuItem;
import javax.swing.plaf.basic.BasicMenuItemUI;
import javax.swing.plaf.basic.BasicMenuUI;

public class MyJMenuItem extends JMenuItem{
    //判断类的serialVersionUID来验证版本一致性的
    private static final long serialVersionUID = 39082560987930759L; 
    
    //默认字体
    private Font font = new Font("微软雅黑", Font.PLAIN, 12);
    int width = 145;
    int height = 30;
    public MyJMenuItem(ImageIcon icon, String name) {
    	setIcon(icon);
    	setText(name);
    	Init();
    }
    public MyJMenuItem(ImageIcon icon, String name, int width, int height) {
    	setIcon(icon);
    	this.width = width;
    	this.height = height;
    	setText(name);
    	Init();
    }
    
    public void Init() {
    	setFont(font);  
    	setBackground(new Color(230, 230, 230));
    	setPreferredSize(new Dimension(width, height)); // 默认(145, 30)
		setUI(new MenuItemUI(new Color(143, 201, 247))); // 设置鼠标移入时菜单背景，定义了新类来实现
    }
    
   	// 重写Item背景颜色类
   	class MenuItemUI extends BasicMenuItemUI {
   		public MenuItemUI(Color backgroundColor) {
   			super.selectionBackground = backgroundColor;
   		}
   	}
    
	// 重写Menu背景颜色类
	class MenuUI extends BasicMenuUI {
		public MenuUI(Color backgroundColor) {
			super.selectionBackground = backgroundColor;
		}
	}
}
