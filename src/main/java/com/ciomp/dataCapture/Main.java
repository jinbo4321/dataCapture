package com.ciomp.dataCapture;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JWindow;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;

import com.ciomp.dataCapture.ui.MainFrame;


public class Main extends JWindow{
	private static final long serialVersionUID = 1L;
	public Main() {

		super();
//		setAlwaysOnTop(true);
		this.setBackground(new Color(0,0,0,0));
		this.getContentPane().setLayout(new BorderLayout(0, 0));
		
		JPanel panel = new JPanel();
		panel.setPreferredSize(new Dimension(600, 400));
		getContentPane().add(panel, BorderLayout.NORTH);
		panel.setLayout(null);
		
		JLabel lblNewLabel_1 = new JLabel();
		lblNewLabel_1.setBounds(25, 75, 225, 225);
		Icon icon = new ImageIcon(new ImageIcon(this.getClass().getResource("/resources/icons/earth_net.gif")).getImage().getScaledInstance(lblNewLabel_1.getWidth(), lblNewLabel_1.getHeight(), Image.SCALE_DEFAULT));
		lblNewLabel_1.setIcon(icon);
		panel.add(lblNewLabel_1);
		
		JPanel panel_1 = new JPanel();
		panel_1.setBackground(new Color(0,29,38));
		panel_1.setBounds(355, 0, 245, 400);
		panel.add(panel_1);
		panel_1.setLayout(null);
		
		JLabel lblIpseccapture = new JLabel("IpsecCapture");
		lblIpseccapture.setHorizontalAlignment(SwingConstants.CENTER);
		lblIpseccapture.setBounds(10, 32, 225, 28);
		lblIpseccapture.setFont(new Font("Elephant", Font.PLAIN, 24));
		lblIpseccapture.setForeground(Color.CYAN);
		panel_1.add(lblIpseccapture);
		
		JTextArea txtrAnEffectiveTool = new JTextArea();
		txtrAnEffectiveTool.setBackground(new Color(0,0,0,0));
		txtrAnEffectiveTool.setFont(new Font("Franklin Gothic Heavy", Font.PLAIN, 16));
		txtrAnEffectiveTool.setForeground(Color.CYAN);
		txtrAnEffectiveTool.setText("An effective tool for capturing\r\nand  analyzing  Ipsec  packets");
		txtrAnEffectiveTool.setBounds(10, 109, 235, 55);
		txtrAnEffectiveTool.setBorder(null);
		panel_1.add(txtrAnEffectiveTool);
		
		JTextArea txtrCiompSoftware = new JTextArea();
		txtrCiompSoftware.setText("@2022-2022 Ciomp software center\r\nAll rights reserved");
		txtrCiompSoftware.setBackground(new Color(0,0,0,0));
		txtrCiompSoftware.setForeground(Color.CYAN);
		txtrCiompSoftware.setFont(new Font("Bookman Old Style", Font.PLAIN, 12));
		txtrCiompSoftware.setEditable(false);
		txtrCiompSoftware.setBounds(20, 161, 225, 40);
		txtrCiompSoftware.setBorder(null);
		panel_1.add(txtrCiompSoftware);
		
		JTextArea txtrWhileHappinessMay = new JTextArea();
		txtrWhileHappinessMay.setBackground(new Color(0,0,0,0));
		txtrWhileHappinessMay.setText("While happiness  may be more compl-\r\nex  for us,  the solution  is the same as \r\never. Happiness isn’t about what happ-\r\nens to us--- it’s about how we perceive \r\nwhat  happens to  us.  It’s the knack of \r\nfinding  a positive  for  every  negative, \r\nand  viewing  a setback as  a challenge. \r\nIt’s not wishing for what we don’t have, \r\nbut enjoying what we do possess.");
		txtrWhileHappinessMay.setForeground(Color.CYAN);
		txtrWhileHappinessMay.setFont(new Font("Bookman Old Style", Font.PLAIN, 10));
		txtrWhileHappinessMay.setEditable(false);
		txtrWhileHappinessMay.setBounds(20, 250, 202, 124);
		txtrWhileHappinessMay.setBorder(null);
		panel_1.add(txtrWhileHappinessMay);
		
		JLabel lblNewLabel_2 = new JLabel("正在初始化...");
		lblNewLabel_2.setFont(new Font("华文中宋", Font.PLAIN, 12));
		lblNewLabel_2.setForeground(Color.CYAN);
		lblNewLabel_2.setBounds(20, 211, 215, 29);
		lblNewLabel_2.setBorder(null);
		panel_1.add(lblNewLabel_2);
		JLabel lblNewLabel = new JLabel(new ImageIcon(new ImageIcon(this.getClass().getResource("/resources/icons/bkg.png")).getImage().getScaledInstance(600, 400, Image.SCALE_DEFAULT)));
		lblNewLabel.setBounds(0, 0, 600, 400);
		panel.add(lblNewLabel);
		
		pack(); // 窗口适应组件尺寸
		setLocationRelativeTo(null); 	
		setVisible(true); // 显示窗口
		
		MainFrame mainFrame = new MainFrame(); // 开启主程序框架
		
		int interval = 500;
		try {
			Thread.sleep(interval);
			lblNewLabel_2.setText("正在读取首选项...");
			Thread.sleep(interval);
			lblNewLabel_2.setText("正在扫描工具...");
			Thread.sleep(interval);
			lblNewLabel_2.setText("正在初始化...");
			Thread.sleep(interval);
			lblNewLabel_2.setText("正在初始化捕捉组件...");
			Thread.sleep(interval);
			lblNewLabel_2.setText("正在初始化面板...");
		} catch (InterruptedException e) {
			e.printStackTrace();
		} // 线程休眠

		mainFrame.setFrameVisible();
		dispose(); // 释放开始窗口
	}
	
	public static void main(String[]  args) {
		try {
//			String lookAndFeel = "com.sun.java.swing.plaf.windows.WindowsLookAndFeel";	// Windows风格
//			String lookAndFeel = "com.sun.java.swing.plaf.windows.WindowsClassicLookAndFeel";	// Windows Classic风格
//			String lookAndFeel = UIManager.getCrossPlatformLookAndFeelClassName();	// 可跨平台的默认风格
			String lookAndFeel = UIManager.getSystemLookAndFeelClassName();	// 当前系统的风格
			UIManager.setLookAndFeel(lookAndFeel);

		} catch (ClassNotFoundException e) {
			e.printStackTrace();	// TODO Auto-generated catch block
		} 
		  catch (InstantiationException e) {
			e.printStackTrace();	// TODO Auto-generated catch block
		} 
		  catch (IllegalAccessException e) {
			e.printStackTrace();	// TODO Auto-generated catch block
		} catch (UnsupportedLookAndFeelException e) {
			e.printStackTrace();	// TODO Auto-generated catch block
		}
		
		/**
		// Nimbus 使用 Java 2D 矢量图形来绘制用户界面 (UI)，而不是静态位图，因此可以在任何分辨率下清晰地呈现 UI。
		try {
			UIManager.setLookAndFeel( new NimbusLookAndFeel() );
		} catch (UnsupportedLookAndFeelException e) {
			e.printStackTrace();	// TODO Auto-generated catch block
		}
		*/
		
		new Main();
	}
}