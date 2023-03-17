package com.ciomp.dataCapture.JTableCombobox3;

import java.awt.Dimension;
import java.util.Vector;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.table.TableColumnModel;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 测试类 实现第四列第二行为下拉框，其余行为文本框 第五列一列为下拉框
 */
public class Test {

	public static void main(String[] args) {
		JFrame frame = new JFrame();
		frame.setBounds(100, 100, 500, 400);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.getContentPane().setLayout(null);
		JPanel panel = new JPanel();
		panel.setLayout(null);
		panel.setBounds(0, 0, 484, 361);
		frame.getContentPane().add(panel);
		frame.setVisible(true);

		String[][] str = { { "小贾", "13", "160", "帽子", "" }, { "阿P", "16", "165", "rap", "" },
				{ "小李", "19", "158", "做头发", "" } };
		String[] title = { "姓名", "年龄", "身高", "爱好1", "爱好2" };
		JTable table = new JTable(str, title);// 测试表格
		table.putClientProperty("terminateEditOnFocusLost", true);
		table.setFont(new Font("微软雅黑", Font.PLAIN, 12));

		JScrollPane scrollPane_1 = new JScrollPane(table);// 滚动组件
		scrollPane_1.setBounds(0, 0, 484, 361);
		scrollPane_1.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
		panel.add(scrollPane_1);

		JBoxTestCell jc = new JBoxTestCell();// 第四列第二行为下拉框，其余行为文本框
		TableColumnModel tcm = table.getColumnModel();
		tcm.getColumn(3).setCellEditor(jc);

		JButton btn = new JButton("删除");
		btn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int row = table.getSelectedRow();
//				dtm.removeRow(row);
			}
		});
		panel.add(btn);

		String[] str2 = { "rap", "手指舞", "理发", "冲天炮" };
		JComboBox jbox = new JComboBox(str2);
		jbox.setSelectedIndex(0);
		TableColumnModel col = table.getColumnModel();
		col.getColumn(4).setCellEditor(new DefaultCellEditor(jbox));// 设置第5列一列为下拉框
	}
}