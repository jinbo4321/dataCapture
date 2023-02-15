package com.ciomp.dataCapture.jfreeTest;

import javax.swing.table.AbstractTableModel;

class MyTable extends AbstractTableModel {
	private static final long serialVersionUID = 1L;
	Object[][] p1 = { { "阿呆", "1234", Integer.valueOf(66), Integer.valueOf(50), Integer.valueOf(116), false, false } };
	String[] n1 = { "姓名", "学号", "语文", "数学", "总分", "及格", "作弊" };

	Object[][] p2 = { { "阿呆", "1234", Integer.valueOf(50), false, false, "01234" }, { "阿瓜", "1235", Integer.valueOf(75), true, false, "05678" } };
	String[] n2 = { "姓名", "学号", "数学", "及格", "作弊", "电话" };
	
	Object[][] p3 = {{null, null}};
	String[] n3 = { "列1", "列2" };
	int model = 1;

	public MyTable(int i) {
		model = i;
	}
	@Override
	public int getRowCount() {
		if (model == 1)
			return p1.length;
		else if (model == 2)
			return p2.length;
		else 
			return p3.length;
	}
	@Override
	public int getColumnCount() {
		if (model == 1)
			return n1.length;
		else if (model == 2)
			return n2.length;
		else 
			return n3.length;
	}
	@Override
	public String getColumnName(int col) {
		if (model == 1)
			return n1[col];
		else if (model == 2)
			return n2[col];
		else
			return n3[col];
	}
	public Object getValueAt(int row, int col) {
		if (model == 1)
			return p1[row][col];
		else if (model == 2)
			return p2[row][col];
		else 
			return p3[row][col];
	}
	public Class<?> getColumnClass(int c) {
		return getValueAt(0, c).getClass();
	}
}