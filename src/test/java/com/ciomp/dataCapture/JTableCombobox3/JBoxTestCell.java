package com.ciomp.dataCapture.JTableCombobox3;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.util.EventObject;
import javax.swing.AbstractCellEditor;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.TableCellEditor;

/**
 * 自定义celleditor实现 指定单元格设置下拉框，其他单元格设置文本框
 *
 * 利用自定义的CellEditor实现第四列第二行为下拉框，本列其余行为文本框
 * 
 * 利用默认的DefaultCellEditor设置第五列整列为下拉框
 * 
 * 但是需要注意，需要给table添加一个设置：
 * 
 * table.putClientProperty("terminateEditOnFocusLost", true); 这个设置有两大作用：
 * 
 * 1，当从当前的jtable移到其他地方，也就是其他控件的时候，当前编辑的数据就会固定了，也就是使之不处于编辑状态，从而让其他控件可以访问这些输入，也就是立刻失焦。
 * 
 * 2，删除行时，如果单元格中有下拉框等渲染的组件，不加这个设置时，会出现删除完当前行后，点击其他行的下拉框异常的问题。（这个问题是在实操中发现的，加了设置后也完美解决了）。
 *
 *
 */
public class JBoxTestCell extends AbstractCellEditor implements TableCellEditor {
	private static final long serialVersionUID = 1L;
	int row;
	@SuppressWarnings("unused")
	private JTable table;
	private JPanel p1;
	private JComboBox<String>  jbox;
	@SuppressWarnings("unused")
	private Object val = null;
	private JTextField jt_0 = new JTextField();
	private JTextField jt_2 = new JTextField();

	public JBoxTestCell() {
		p1 = new JPanel(new BorderLayout());

		p1.setPreferredSize(new Dimension(300, 30));
		String[] interest1 = { "rap", "手指舞", "理发", "冲天炮" };
		jbox = new JComboBox<String> (interest1);
		jbox.setPreferredSize(new Dimension(200, 25));
		jbox.setSelectedIndex(0);
		p1.add(jbox, BorderLayout.CENTER);
	}

	@Override
	public boolean isCellEditable(EventObject anEvent) {
		return true;
	}

	public void showSave() {
		jbox.setVisible(true);
	}

	public Object getCellEditorValue() {
		if (row == 1) {
			String v1 = jbox.getSelectedItem().toString();
			return v1;
		}
		String result = "";
		switch (this.row) {
		case 0:
			result = jt_0.getText().trim();
			break;
		case 2:
			result = jt_2.getText().trim();
			break;
		}
		return result;
	}

	public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
		this.table = table;
		this.row = row;
		val = value;
		JTextField result = new JTextField();
		switch (this.row) {
		case 0:
			result = jt_0;
			break;
		case 1:
			return this.jbox;
		case 2:
			result = jt_2;
			break;
		}
		return result;
	}
}