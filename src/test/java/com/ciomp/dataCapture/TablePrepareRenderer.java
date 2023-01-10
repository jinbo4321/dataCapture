package com.ciomp.dataCapture;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class TablePrepareRenderer extends JFrame {
	private static final long serialVersionUID = 1L;
	private final JTable table;
	public TablePrepareRenderer() {
		Object[] columnNames = { "Type", "Company", "Shares", "Price", "Boolean" };
		Object[][] data = {
				{ "Buy", "IBM", 1000, 80.50, false },
				{ "Sell", "MicroSoft", 2000, 6.25, true },
				{ "Sell", "Apple", 3000, 7.35, true },
				{ "Buy", "Norte", 4000, 20.00, false }
		};

		DefaultTableModel model = new DefaultTableModel(data, columnNames) {
			private static final long serialVersionUID = 1L;
			@Override
			public Class<?> getColumnClass(int column) {
				return getValueAt(0, column).getClass();
			}
		};
		table = new JTable(model) /*
									 * {
									 * 
									 * private static final long serialVersionUID = 1L;
									 * 
									 * private Border outside = new MatteBorder(1, 0, 1, 0, Color.red);
									 * 
									 * private Border inside = new EmptyBorder(0, 1, 0, 1);
									 * 
									 * private Border highlight = new CompoundBorder(outside, inside);
									 * 
									 * @Override
									 * 
									 * public Component prepareRenderer(TableCellRenderer renderer, int row, int
									 * column) {
									 * 
									 * Component comp = super.prepareRenderer(renderer, row, column);
									 * 
									 * JComponent jc = (JComponent) comp;
									 * 
									 * Map attributes = (table.getFont()).getAttributes();
									 * 
									 * //attributes.put(TextAttribute.WEIGHT, TextAttribute.WEIGHT_BOLD);
									 * 
									 * attributes.put(TextAttribute.STRIKETHROUGH, TextAttribute.STRIKETHROUGH_ON);
									 * 
									 * if (!isRowSelected(row)) {
									 * 
									 * comp.setForeground(Color.black);
									 * 
									 * comp.setBackground(row % 2 == 0 ? Color.white : Color.orange);
									 * 
									 * int modelRow = convertRowIndexToModel(row);
									 * 
									 * String type = (String) getModel().getValueAt(modelRow, 0);
									 * 
									 * if (type.equals("Sell")) {
									 * 
									 * comp.setFont(new Font(attributes));
									 * 
									 * comp.setForeground(Color.red);
									 * 
									 * } else {
									 * 
									 * comp.setFont(table.getFont());
									 * 
									 * }
									 * 
									 * } else {
									 * 
									 * comp.setFont(table.getFont());
									 * 
									 * }
									 * 
									 * jc.setBorder(BorderFactory.createCompoundBorder(jc.getBorder(),
									 * BorderFactory.createEmptyBorder(0, 0, 0, 5)));
									 * 
									 * return comp;
									 * 
									 * }
									 * 
									 * }
									 */;
		table.setRowHeight(25);
		table.setPreferredScrollableViewportSize(table.getPreferredSize());
		JScrollPane scrollPane = new JScrollPane(table);
		getContentPane().add(scrollPane);
		JButton increase = new JButton("+");
		increase.addActionListener(e -> {
			Font font = table.getFont();
			font = font.deriveFont((float) (font.getSize2D() * 1.10));
			table.setFont(font);
		});
		getContentPane().add(increase, BorderLayout.EAST);
		JButton decrease = new JButton("-");
		decrease.addActionListener(e -> {
			Font font = table.getFont();
			font = font.deriveFont((float) (font.getSize2D() * .90));
			table.setFont(font);
		});
		getContentPane().add(decrease, BorderLayout.WEST);
	}

	public static void main(String[] args) {

		try {
//			UIManager.setLookAndFeel(
//					"com.sun.java.swing.plaf.windows.WindowsLookAndFeel");	// Windows风格
		
//			String lookAndFeel = "com.sun.java.swing.plaf.windows.WindowsClassicLookAndFeel";	// Windows Classic风格
//			UIManager.setLookAndFeel(lookAndFeel);

//			String lookAndFeel = UIManager.getCrossPlatformLookAndFeelClassName();	// 可跨平台的默认风格
//			UIManager.setLookAndFeel(lookAndFeel);
			
			String lookAndFeel = UIManager.getSystemLookAndFeelClassName();	// 当前系统的风格
			UIManager.setLookAndFeel(lookAndFeel);
			SwingUtilities.invokeLater(() -> {
				TablePrepareRenderer frame = new TablePrepareRenderer();
				frame.setDefaultCloseOperation(EXIT_ON_CLOSE);
				frame.pack();
				frame.setLocationRelativeTo(null);
				frame.setVisible(true);
			});

		} catch (ClassNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (InstantiationException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IllegalAccessException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (UnsupportedLookAndFeelException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}