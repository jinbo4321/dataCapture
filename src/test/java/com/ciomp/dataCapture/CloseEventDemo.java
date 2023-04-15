package com.ciomp.dataCapture;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import com.ciomp.dataCapture.ui.SaveWarnDialog;

public class CloseEventDemo extends JFrame  implements ActionListener {
	private static final long serialVersionUID = 1L;
	JFrame frame;
	JPanel paContent;
	public static void main(String[] args) {
		new CloseEventDemo();
	}

	public CloseEventDemo() {
		frame = new JFrame();
		// 创建一个面板
		paContent = new JPanel(new FlowLayout(FlowLayout.CENTER));
		paContent.setPreferredSize(new Dimension(400, 100));
		// 在面板中创建一个按钮用于关闭窗体
		JButton btn = new JButton("关闭");
		btn.setPreferredSize(new Dimension(100, 25));
		btn.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				closeFrame();
			}

		});
		// 向面板中加载按钮
		paContent.add(btn);
		
		initUI();
	}
	
	public void initUI(){
		// 设置面板
		frame.setTitle("Close Event Demo");
		frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		frame.setContentPane(paContent);
		frame.pack();
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
		frame.addWindowListener(new WindowAdapter() {
			public void windowClosing(WindowEvent e) {
				System.out.println("触发windowClosing事件");
//				closeFrame();
				SaveWarnDialog warn = new SaveWarnDialog(frame, "未保存数据",
    					"<html><body>" + "您是否要保存已捕获的数据？" + "<br>" + "若不保存，已经捕获的分组将丢失！" + "<body></html>",
    					"保存",
    					"直接退出，不保存");
            	warn.setVisible(true);
    			switch (warn.capStatus) { // 1 保存 2 继续不保存 0 初始状态
    			case "1":
    				disposeWindow();
    				break;
    			case "2":
    				disposeWindow();
    				break;
    			}
    			warn.capStatus = "0"; // 恢复初始化状态
			}

			public void windowClosed(WindowEvent e) {
				System.out.println("触发windowClosed事件");
			}
		});
	}

	// 关闭窗体
	private void closeFrame() {
		System.out.println("调用窗体关闭功能");
		int result = JOptionPane.showConfirmDialog(null, "是否要退出？", "退出确认", JOptionPane.YES_NO_OPTION,
				JOptionPane.QUESTION_MESSAGE);
		if (result == JOptionPane.YES_OPTION)
			frame.dispose();
	}
	public void disposeWindow() {
		frame.dispose();
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		// TODO Auto-generated method stub
		
	}
}