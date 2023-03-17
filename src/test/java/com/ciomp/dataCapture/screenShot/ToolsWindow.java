package com.ciomp.dataCapture.screenShot;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;

public class ToolsWindow extends JWindow {
	private static final long serialVersionUID = 1L;
	private ScreenShotWindow parent;

	public ToolsWindow(ScreenShotWindow parent, int x, int y) {
		this.parent = parent;
		this.init();
		this.setLocation(x, y);
		this.pack();
		this.setVisible(true);
	}

	private void init() {

		getContentPane().setLayout(new BorderLayout());
		JToolBar toolBar = new JToolBar("Java 截图");
		toolBar.setFloatable(false);
		toolBar.setOpaque(false);

		// 保存按钮
		JButton saveButton = new JButton("save");
		saveButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
					parent.saveImage();
				} catch (IOException e1) {
					e1.printStackTrace();
				}
			}
		});
		toolBar.add(saveButton);

		// 关闭按钮
		JButton closeButton = new JButton("cancel");
		closeButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				System.exit(0);
			}
		});
		toolBar.add(closeButton);

		getContentPane().add(toolBar, BorderLayout.NORTH);
	}

}