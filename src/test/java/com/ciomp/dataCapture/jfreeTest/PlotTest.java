package com.ciomp.dataCapture.jfreeTest;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

public class PlotTest implements ActionListener {
	JButton b1;
	JButton b2;
	private JTable table1;
	private JTable table2;
	public PlotTest() {
		JFrame f = new JFrame("DataModel");
		f.setPreferredSize(new Dimension(600, 400));
		b1 = new JButton("button1");
		b1.addActionListener(this);
		b2 = new JButton("button2");
		b2.addActionListener(this);
		JPanel panel = new JPanel();
		FlowLayout flowLayout = (FlowLayout) panel.getLayout();
		panel.add(b1);
		panel.add(b2);
		table1 = new JTable(new MyTable(2));
		table1.setPreferredScrollableViewportSize(new Dimension(550, 30));
		JScrollPane s = new JScrollPane(table1);
		s.setPreferredSize(new Dimension(569, 100));

		f.getContentPane().add(panel, BorderLayout.NORTH);
		f.getContentPane().add(s, BorderLayout.CENTER);
		
		JScrollPane s_1 = new JScrollPane((Component) null);
		s_1.setPreferredSize(new Dimension(2, 200));
		f.getContentPane().add(s_1, BorderLayout.SOUTH);
		
		table2 = new JTable(new MyTable(3));
		table2.setPreferredScrollableViewportSize(new Dimension(550, 30));
		s_1.setViewportView(table2);
		f.pack();
		f.setVisible(true);
		f.addWindowListener(new WindowAdapter() {
			public void windowClosing(WindowEvent e) {
				System.exit(0);
			}
		});
	}

	public void actionPerformed(ActionEvent e) {
		Object obj = e.getSource();
		System.out.println(obj == b1);
		System.out.println(obj == b2);
		if (obj == b1) {
			table1.setModel(new MyTable(1));
		}
		if (obj == b2) {
			table1.setModel(new MyTable(2));
		}
		table1.revalidate();
	}

	public static void main(String[] args) {
		new PlotTest();
	}
}
