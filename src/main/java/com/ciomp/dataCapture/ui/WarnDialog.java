package com.ciomp.dataCapture.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Point;
import java.awt.SystemColor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Objects;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import java.awt.Component;
import javax.swing.Box;
import javax.swing.Icon;

public class WarnDialog extends JDialog {
	private static final long serialVersionUID = 1L;
	JFrame frame;
	JPanel titlePanel = new JPanel();
	JPanel buttonPanel = new JPanel();
	int status;

	JLabel title;
	
	private final JButton save = new JButton();
	private final JButton ignore = new JButton();
	private final JButton cancel = new JButton();
	private final Component horizontalStrut = Box.createHorizontalStrut(20);
	private final Component horizontalStrut_1 = Box.createHorizontalStrut(20);

	public WarnDialog(JFrame frame, String titleStr, String tip, int status) {
		super(frame, true);
		this.status = status;
		setTitle(titleStr);
		setForeground(new Color(0, 0, 0));
		setType(Type.UTILITY);
		setAlwaysOnTop(true);
		setIconImage(new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/unSaved.png"))).getImage());
		setFont(new Font("Georgia", Font.BOLD, 14));
		getContentPane().setBackground(new Color(235, 237, 239));
		setBackground(SystemColor.info);
		getContentPane().setPreferredSize(new Dimension(100, 800));
		this.frame = frame;
		title = new JLabel(tip);
		title.setBounds(65, 13, 234, 40);
		title.setVerticalTextPosition(SwingConstants.TOP);
		title.setVerticalAlignment(SwingConstants.TOP);
		title.setBackground(UIManager.getColor("ToolBar.dockingForeground"));
		title.setForeground(new Color(47, 79, 79));
		title.setFont(new Font("楷体", Font.BOLD, 16));
		title.setHorizontalTextPosition(SwingConstants.CENTER);
		title.setHorizontalAlignment(SwingConstants.CENTER);
		title.setPreferredSize(new Dimension(180, 25));
		try {
			jbInit();
		} catch (Exception e) {
			e.printStackTrace();
		}
		// 设置运行位置，使对话框居中
		this.setResizable(false);
	}

	private void jbInit() throws Exception {
		this.setSize(new Dimension(339, 144));

		Point point;// 记录父窗体在屏幕的坐标
		point = frame.getLocation();// 获得主窗体在屏幕的坐标
		this.setLocation(point.x + frame.getWidth() / 2 - this.getWidth() / 2,
				point.y + frame.getHeight() / 2 - this.getHeight() / 2);
		titlePanel.setOpaque(false);
		titlePanel.setPreferredSize(new Dimension(100, 60));
		titlePanel.setFont(new Font("宋体", Font.PLAIN, 8));

		titlePanel.setBackground(SystemColor.text);
		;
		titlePanel.setLayout(null);
		titlePanel.add(title);
		
		buttonPanel.setOpaque(false);
		buttonPanel.setBackground(SystemColor.text);

		
		JLabel lblNewLabel = new JLabel("New label");
		lblNewLabel.setBounds(10, 13, 45, 45);
		Icon icon = new ImageIcon(new ImageIcon(this.getClass().getResource("/resources/warn.png")).getImage().getScaledInstance(lblNewLabel.getWidth(), lblNewLabel.getHeight(), Image.SCALE_DEFAULT));
		lblNewLabel.setIcon(icon);
		titlePanel.add(lblNewLabel);

		save.setFont(new Font("楷体", Font.PLAIN, 12));
		save.setText("保存");
		buttonPanel.add(save);
		
		buttonPanel.add(horizontalStrut_1);
		
		ignore.setText("不保存");
		ignore.setFont(new Font("楷体", Font.PLAIN, 12));
		buttonPanel.add(ignore);
		
		buttonPanel.add(horizontalStrut);
		
		cancel.setText("取消");
		cancel.setFont(new Font("楷体", Font.PLAIN, 12));
		buttonPanel.add(cancel);
		// 事件处理
		save.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				status = 1;
				dispose();
			}
		});
		ignore.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				status = 2;
				dispose();
			}
		});
		cancel.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
		
		
		Container contentPane = getContentPane();
		contentPane.setLayout(new BorderLayout());
		contentPane.add(titlePanel, BorderLayout.NORTH);
		contentPane.add(buttonPanel, BorderLayout.SOUTH);
	}
}