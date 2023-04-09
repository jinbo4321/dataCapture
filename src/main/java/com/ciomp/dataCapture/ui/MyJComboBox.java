package com.ciomp.dataCapture.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxUI;

public class MyJComboBox extends JComboBox<JLabel> {
	private static final long serialVersionUID = 1L;
	boolean enter = false;
	boolean down = true;

	JButton arrobutton = null;
	ImageIcon left_image = null;
	ImageIcon down_image = null;

	My_basicbox_UI basicbox_UI = null;

	public MyJComboBox(String[] items) {

		setOpaque(false);
		JLabel jLabel = null;

		for (int i = 0; i < items.length; i++) {
			jLabel = new JLabel(items[i]);
			jLabel.setOpaque(false);
			addItem(jLabel);
		}

		addItemListener(new ItemListener() {
			@Override
			public void itemStateChanged(ItemEvent e) {
				if (e.getStateChange() == ItemEvent.SELECTED) {
//					arrobutton.setIcon(left_image);
				}
			}
		});
		setRenderer(new My_listcell_render());
		setUI(new My_basicbox_UI());
	}

	private class My_listcell_render implements ListCellRenderer<Object> {

		Color listcellBackground = null;
		Color listcellFont = null;

		public My_listcell_render() {

			listcellBackground = new Color(143, 210, 255);
			listcellFont = new Color(0, 0, 0);
		}

		@Override
		public Component getListCellRendererComponent(JList<? extends Object> list, Object value, int index,
				boolean isSelected, boolean cellHasFocus) {

			JLabel jl = (JLabel) value;
			jl.setFont(new Font("微软雅黑", Font.PLAIN, 12));

			jl.setHorizontalAlignment(SwingConstants.CENTER);
			jl.setVerticalAlignment(SwingConstants.CENTER);

			if (isSelected) {
				jl.setOpaque(true);
				jl.setBackground(listcellBackground);
				jl.setForeground(listcellFont);

			} else {
				jl.setOpaque(false);
			}
			return jl;
		}
	}

	private class My_basicbox_UI extends BasicComboBoxUI {
		Color basicboxBackground = null;
		Color basicboxFont = null;
		Font font = null;
		JLabel jl = null;
		String s = null;

		public My_basicbox_UI() {
			basicboxBackground = new Color(222, 222, 222);
			basicboxFont = new Color(0, 0, 0);
			font = new Font("微软雅黑", Font.PLAIN, 12);
		}

		@Override
		public void paint(Graphics g, JComponent c) {
			hasFocus = comboBox.hasFocus();
			Graphics2D g2 = (Graphics2D) g;
			Rectangle bounds = rectangleForCurrentValue();
//			Rectangle bounds = new Rectangle(5, 5, 5, 5);

			paintCurrentValueBackground(g2, bounds, hasFocus);
			paintCurrentValue(g2, bounds, hasFocus);
		}

		@Override
		public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
			Graphics2D g2 = (Graphics2D) g;
			g2.setColor(basicboxFont);
			g2.setFont(font);
			jl = (JLabel) comboBox.getSelectedItem();
			s = jl.getText();
//			System.out.println(s);
			if (s.length() > 2) {
				g2.drawString(s, 40, 17);
			} else if (s.length() == 2) {
				g2.drawString(s, 40, 17);
			} else if (s.length() == 1) {
				g2.drawString(s, 40, 17);
			}
		}

		@Override
		public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
			Graphics2D g2 = (Graphics2D) g;
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			g2.setColor(basicboxBackground);
			g2.fillRoundRect(0, 0, bounds.width, bounds.height, 2, 2);
		}

		@Override
		protected JButton createArrowButton() {
			JButton arrowbutton = new BasicArrowButton(
														BasicArrowButton.SOUTH, 
														new Color(222, 222, 222),
														null,
														Color.BLACK, 
														null);
			arrowbutton.setBorder(null);
			return arrowbutton;
		}
	}
}
