package com.ciomp.dataCapture.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JProgressBar;

import com.ciomp.dataCapture.service.CaptureServicePcap4j;

/**
 * 生成连接信息输入的对话框 让用户输入连接服务器的IP和端口
 */
public class ESPFileLoadProgress extends JDialog {
	private static final long serialVersionUID = 1L;
	String userInputIpDataSize;
	String tip;
	JProgressBar fileSplitProgress;

	public ESPFileLoadProgress(JFrame frame, CaptureServicePcap4j captureService) {
		super(frame, true);
		setUndecorated(true);
//		setAlwaysOnTop(true);
		setType(Type.UTILITY);
		try {
			jbInit();
		} catch (Exception e) {
			e.printStackTrace();
		}
		// 设置运行位置，使对话框居中
//		this.setLocationRelativeTo(frame);
		this.setLocation(frame.getLocation().x + frame.getWidth()/2 - this.getWidth()/2, frame.getLocation().y + frame.getHeight()/4);	
		this.setResizable(false);
	}

	private void jbInit() throws Exception {
		this.setSize(new Dimension(200, 25)); // 设置宽度高度
		this.setTitle("正在加载···");

		Container contentPane = getContentPane();
		contentPane.setLayout(new BorderLayout());
		
		fileSplitProgress = new JProgressBar(1, 2);
		fileSplitProgress.setFont(new Font("楷体", Font.BOLD, 12));
		fileSplitProgress.setStringPainted(true);
		fileSplitProgress.setPreferredSize(new Dimension(270, 30));
		fileSplitProgress.setString("文件写入中···"); // 设置显示文字
		fileSplitProgress.setBackground(Color.white); // 设置背景色
		fileSplitProgress.setIndeterminate(true);
		contentPane.add(fileSplitProgress, BorderLayout.CENTER);
	}
}
