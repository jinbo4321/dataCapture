package com.ciomp.dataCapture;

import javax.swing.*;
import java.awt.*;

public class SplashPage extends JWindow{
	private static final long serialVersionUID = 1L;
	public SplashPage() {

		super();
		this.setBackground(new Color(0,0,0,0));
		this.getContentPane().setLayout(new BorderLayout(0, 0));
		
		JProgressBar progress = new JProgressBar(1, 100);
		progress.setPreferredSize(new Dimension(160, 20));
		progress.setStringPainted(true); // 描绘文字
		progress.setString("加载程序中,请稍候......"); // 设置显示文字
		progress.setBackground(Color.white); // 设置背景色
		getContentPane().add(progress, BorderLayout.SOUTH);
		
		JPanel panel = new JPanel();
		panel.setPreferredSize(new Dimension(600, 400));
		getContentPane().add(panel, BorderLayout.NORTH);
		panel.setLayout(null);
		
		JLabel lblNewLabel_1 = new JLabel();
		lblNewLabel_1.setBounds(25, 75, 225, 225);
		Icon icon = new ImageIcon(new ImageIcon("D:/test/earth_net.gif").getImage().getScaledInstance(lblNewLabel_1.getWidth(), lblNewLabel_1.getHeight(), Image.SCALE_DEFAULT));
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
		txtrAnEffectiveTool.setEditable(false);
		txtrAnEffectiveTool.setFont(new Font("Franklin Gothic Heavy", Font.PLAIN, 16));
		txtrAnEffectiveTool.setForeground(Color.CYAN);
		txtrAnEffectiveTool.setOpaque(false);
		txtrAnEffectiveTool.setText("An effective tool for capturing\r\nand  analyzing  Ipsec  packets");
		txtrAnEffectiveTool.setBounds(10, 109, 235, 55);
		panel_1.add(txtrAnEffectiveTool);
		
		JTextArea txtrCiompSoftware = new JTextArea();
		txtrCiompSoftware.setText("@2022-2022 Ciomp software center\r\nAll rights reserved");
		txtrCiompSoftware.setOpaque(false);
		txtrCiompSoftware.setForeground(Color.CYAN);
		txtrCiompSoftware.setFont(new Font("Bookman Old Style", Font.PLAIN, 12));
		txtrCiompSoftware.setEditable(false);
		txtrCiompSoftware.setBounds(20, 161, 225, 40);
		panel_1.add(txtrCiompSoftware);
		
		JTextArea txtrWhileHappinessMay = new JTextArea();
		txtrWhileHappinessMay.setText("While happiness  may be more compl-\r\nex  for us,  the solution  is the same as \r\never. Happiness isn’t about what happ-\r\nens to us--- it’s about how we perceive \r\nwhat  happens to  us.  It’s the knack of \r\nfinding  a positive  for  every  negative, \r\nand  viewing  a setback as  a challenge. \r\nIt’s not wishing for what we don’t have, \r\nbut enjoying what we do possess.");
		txtrWhileHappinessMay.setOpaque(false);
		txtrWhileHappinessMay.setForeground(Color.CYAN);
		txtrWhileHappinessMay.setFont(new Font("Bookman Old Style", Font.PLAIN, 10));
		txtrWhileHappinessMay.setEditable(false);
		txtrWhileHappinessMay.setBounds(20, 250, 202, 124);
		panel_1.add(txtrWhileHappinessMay);
		
		JLabel lblNewLabel_2 = new JLabel("New label");
		lblNewLabel_2.setBounds(45, 211, 162, 29);
		panel_1.add(lblNewLabel_2);
		
		JLabel lblNewLabel = new JLabel(new ImageIcon(new ImageIcon("D:/test/bkg.png").getImage().getScaledInstance(600, 400, Image.SCALE_DEFAULT)));
		lblNewLabel.setBounds(0, 0, 600, 400);
		panel.add(lblNewLabel);
		
		pack(); // 窗口适应组件尺寸
		setLocationRelativeTo(null); 	
		setVisible(true); // 显示窗口
		

//		try {
//			for (int i = 0; i < 100; i++) {
//				Thread.sleep(50); // 线程休眠
//				progress.setValue(progress.getValue() + 1); // 设置进度条值
//			}
//		} catch (Exception ex) {
//			ex.printStackTrace();
//		}
//		dispose(); // 释放窗口
//		new MainForm(); // 开启主程序框架
	}
	
	public static void main(String[]  args) {
		new SplashPage();
	}
}