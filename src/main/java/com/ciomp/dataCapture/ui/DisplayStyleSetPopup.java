package com.ciomp.dataCapture.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.SystemColor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowFocusListener;

import javax.swing.ButtonGroup;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import java.awt.GridLayout;
import javax.swing.SwingConstants;
import java.awt.Font;
import java.awt.Component;

/**
 * packet 展示风格设置弹窗
 * */
public class DisplayStyleSetPopup extends JFrame implements ActionListener {
	private static final long serialVersionUID = 1L;

	private JRadioButton textRadioButton;
	private JRadioButton xmlRadioButton;
	int formatStatus;
	
	public DisplayStyleSetPopup(int formatStatus) {
		super();
		setUndecorated(true);
		this.setBackground(new Color(0,0,0,0));
		this.getContentPane().setLayout(new BorderLayout(0, 0));
		
		this.formatStatus = formatStatus;
		
		JPanel panel = new JPanel();
		panel.setOpaque(false);
		panel.setBackground(SystemColor.activeCaption);
		panel.setPreferredSize(new Dimension(80, 70));
		getContentPane().add(panel);
		panel.setLayout(new BorderLayout(0, 0));
		
		JPanel panel_1_center = new JPanel();
		panel_1_center.setBackground(SystemColor.activeCaption);
		panel.add(panel_1_center, BorderLayout.CENTER);
		panel_1_center.setPreferredSize(new Dimension(160, 60));
		panel_1_center.setBackground(new Color(240, 240, 240));
		panel_1_center.setLayout(new GridLayout(2, 1, 0, 0));
		
		textRadioButton = new JRadioButton("Text");
		textRadioButton.setAlignmentX(Component.CENTER_ALIGNMENT);
		textRadioButton.setFont(new Font("新宋体", Font.PLAIN, 12));
		textRadioButton.setOpaque(false);
		textRadioButton.setHorizontalAlignment(SwingConstants.LEFT);
		textRadioButton.setBorder(null);
		panel_1_center.add(textRadioButton);
		
		xmlRadioButton = new JRadioButton("Xml");
		xmlRadioButton.setHorizontalAlignment(SwingConstants.LEFT);
		xmlRadioButton.setPreferredSize(new Dimension(49, 23));
		xmlRadioButton.setFont(new Font("新宋体", Font.PLAIN, 12));
		xmlRadioButton.setOpaque(false);
		xmlRadioButton.setBorder(null);
		panel_1_center.add(xmlRadioButton);

        ButtonGroup group = new ButtonGroup();
        group.add(textRadioButton);
        group.add(xmlRadioButton);

        if(formatStatus==0) {
    		textRadioButton.setSelected(true);
			textRadioButton.setFont(new Font("新宋体", Font.BOLD, 12));
        }
        else {
    		xmlRadioButton.setSelected(true);
			xmlRadioButton.setFont(new Font("新宋体", Font.BOLD, 12));
        }
        
        textRadioButton.addActionListener(this);
        xmlRadioButton.addActionListener(this);
		
		JPanel panel_3_south = new JPanel();
		panel_3_south.setPreferredSize(new Dimension(3, 3));
		panel_3_south.setOpaque(false);
		panel.add(panel_3_south, BorderLayout.SOUTH);
		panel_3_south.setLayout(new BorderLayout(0, 0));
		
		JPanel panel_1_1_east = new JPanel();
		panel_1_1_east.setBackground(SystemColor.controlShadow);
		panel_1_1_east.setPreferredSize(new Dimension(panel.getPreferredSize().width-5, 60));
		panel_3_south.add(panel_1_1_east, BorderLayout.EAST);
		
		JPanel panel_5_east = new JPanel();
		panel_5_east.setPreferredSize(new Dimension(3, 5));
		panel_5_east.setOpaque(false);
		panel.add(panel_5_east, BorderLayout.EAST);
		panel_5_east.setLayout(new BorderLayout(0, 0));
		
		JPanel panel_1_5_south = new JPanel();
		panel_1_5_south.setBackground(SystemColor.controlShadow);
		panel_1_5_south.setPreferredSize(new Dimension(6, panel.getPreferredSize().height-5));
		panel_5_east.add(panel_1_5_south, BorderLayout.SOUTH);
		pack(); // 窗口适应组件尺寸
		setLocationRelativeTo(null);
		addWindowFocusListener(new MyWindowFocusListener());
	}
	/**
	 * 监听JFrame，为了达到JWindow效果需要setUndecorated(true);
	 * */
	private class MyWindowFocusListener implements WindowFocusListener {
		public void windowGainedFocus(WindowEvent e) {// 窗口获得焦点时被触发
		}
		public void windowLostFocus(WindowEvent e) {// 窗口失去焦点时被触发
			dispose();
		}
	}

	public static void main(String[] args) {
		
		DisplayStyleSetPopup s = new DisplayStyleSetPopup(0);
		s.setVisible(true);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		Object obj = e.getSource();
		if (obj == textRadioButton) {
			formatStatus = 0;
//			System.out.println(formatStatus);
			dispose();
		}
		if (obj == xmlRadioButton) {
			formatStatus = 1;
//			System.out.println(formatStatus);
			dispose();
		}
	}
}
