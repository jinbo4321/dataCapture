package com.ciomp.dataCapture.windowExit;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLayeredPane;
import javax.swing.JRootPane;  
  
public class MainMenu {  
    static JFrame mainFrame;  
    
    public static JFrame getMainFrame() {
        return mainFrame;
    }

    public void setMainFrame(JFrame mainFrame) {
        MainMenu.mainFrame = mainFrame;
    }

    public MainMenu() {  
        mainFrame = new JFrame("JFrameDemo Title");		// 创建一个JFrame  
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);	// 设置关闭动作  
        mainFrame.setSize(300, 300);	// 设置窗口大小  
        mainFrame.setLocationRelativeTo(null);	// 使窗口显示在屏幕中央  
        mainFrame.setUndecorated(true);	// 去掉窗口的装饰 
        mainFrame.getRootPane().setWindowDecorationStyle(JRootPane.FRAME);	// 采用指定的窗口装饰风格 
       
        JLayeredPane jpanel2 = (JLayeredPane) mainFrame.getRootPane().getComponents()[1];      
        JComponent bar = (JComponent) jpanel2.getComponent(1);	// 获取MetalTitlePane，只能强转为上一级    
        System.out.println(jpanel2.getComponent(1));
        //	我为了采用这三个按钮的样式,所以沿袭了系统的。 也可以不获取,在新的jpanel中自己定义。    
        JButton minBtn = (JButton) bar.getComponent(1);		// 最小化按钮    
        JButton maxBtn = (JButton) bar.getComponent(2);		// 最大化按钮    
        JButton closeBtn = (JButton) bar.getComponent(3);	// 关闭按钮
        
        jpanel2.remove(1);//删除MetalTitlePane

        //新的顶部 jpanel，取代了MetalTitlePane的位置。

         TopBarPanel topJpanel = new TopBarPanel(minBtn, maxBtn, closeBtn);

         jpanel2.add(topJpanel, 1);
//         mainFrame.add(bar);
         
         mainFrame.setVisible(true); 
    }  
    public static void main(String[] args) {
        new MainMenu();
    }
}