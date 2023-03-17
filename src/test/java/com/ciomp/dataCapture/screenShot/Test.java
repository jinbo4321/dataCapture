package com.ciomp.dataCapture.screenShot;

import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class Test {
    public static void main(String[] args) {
		try {
			String lookAndFeel = "com.sun.java.swing.plaf.windows.WindowsLookAndFeel";	// Windows风格
//			String lookAndFeel = "com.sun.java.swing.plaf.windows.WindowsClassicLookAndFeel";	// Windows Classic风格
//			String lookAndFeel = UIManager.getCrossPlatformLookAndFeelClassName();	// 可跨平台的默认风格
//			String lookAndFeel = UIManager.getSystemLookAndFeelClassName();	// 当前系统的风格
			UIManager.setLookAndFeel(lookAndFeel);
		} catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException e) {
			e.printStackTrace();	// TODO Auto-generated catch block
		}
        try {
            //自定义区域截图
            ScreenShotWindow ssw=new ScreenShotWindow();
            ssw.setVisible(true);
            //指定区域截图
//            ScreenShotWindow ssw=new ScreenShotWindow("123");
 
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}