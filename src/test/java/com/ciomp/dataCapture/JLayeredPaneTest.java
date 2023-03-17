package com.ciomp.dataCapture;

import java.awt.Color;

import java.awt.Point;

import javax.swing.JButton;

import javax.swing.JFrame;

import javax.swing.JLayeredPane;

public class JLayeredPaneTest extends JFrame {
	private static final long serialVersionUID = 1L;

	private JButton[] button;

	private JLayeredPane layeredpane;

	public JLayeredPaneTest() {

		Integer[] layerConstants = {

				Integer.valueOf(-100),
				JLayeredPane.DEFAULT_LAYER, // Z_order的Layer数值为0
				JLayeredPane.PALETTE_LAYER, // Z_order的Layer数值为100
				JLayeredPane.MODAL_LAYER, // Z_order的Layer数值为200
				JLayeredPane.POPUP_LAYER, // Z_order的Layer数值为300
				JLayeredPane.DRAG_LAYER, // Z_order的Layer数值为400
				Integer.valueOf(500)
		};

		Color[] colors = { Color.red, Color.blue, Color.magenta, Color.cyan,
				Color.yellow, Color.green, Color.pink
		};

		Point position = new Point(20, 20);
		button = new JButton[layerConstants.length];
		layeredpane = getLayeredPane();// 获得窗口的Layered Pane
		for (int i = 0; i < button.length; i++) {
			button[i] = createButton("第" + (i + 1) + "层", colors[i], position);
			position.x = position.x + 20;
			position.y = position.y + 20;
			// 将组件(JLabel)放入Layered Pane中并给予深度(Z-order layer)的数值。
			layeredpane.add(button[i], layerConstants[i]);
//			layeredpane.moveToBack(button[0]);
//			layeredpane.moveToFront(button[0]);
//			layeredpane.moveToFront(button[0]);
		}
	}

	public JButton createButton(String content, Color color, Point position) {
		JButton button = new JButton(content);
		button.setVerticalAlignment(JButton.TOP);
		button.setBackground(color);
// 		button.setForeground(Color.black);
		button.setOpaque(true);// 设置不透明度，默认为true，true时表示不透明
		button.setBounds(position.x, position.y, 100, 100);
		return button;
	}
	
	public static void main(String[] args) {
		new JLayeredPaneTest().setVisible(true);;
	}
}