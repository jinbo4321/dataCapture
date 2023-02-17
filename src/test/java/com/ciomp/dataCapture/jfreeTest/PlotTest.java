package com.ciomp.dataCapture.jfreeTest;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

import javax.swing.GroupLayout;
import javax.swing.GroupLayout.Alignment;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.LayoutStyle.ComponentPlacement;
import javax.swing.table.DefaultTableModel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.chart.ui.RectangleInsets;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

public class PlotTest implements ActionListener {
	JButton b1;
	JButton b2;
	private JTable table1;
	private static JTable table2;
	private static DevicesTableRenderer devicesTableRenderer = new DevicesTableRenderer();
	static DevicesServicePcap4j devicesService;
	private JPanel panel_1;
	JPanel panel_2;
	static List<XYSeries> packetsSeries;
	public PlotTest() {
		initializeUI();
        setChartPanel();
		initialPanelChart();
		initialDevicesTable();
	}
	private void initializeUI() {
		JFrame f = new JFrame("DataModel");
		f.setPreferredSize(new Dimension(600, 600));
		b1 = new JButton("button1");
		b1.setBounds(214, 5, 75, 23);
		b1.addActionListener(this);
		b2 = new JButton("button2");
		b2.setBounds(294, 5, 75, 23);
		b2.addActionListener(this);
		JPanel panel = new JPanel();
		panel.setPreferredSize(new Dimension(10, 30));
		panel.setLayout(null);
		panel.add(b1);
		panel.add(b2);
		table1 = new JTable(new MyTable(2));
		JScrollPane s = new JScrollPane(table1);
		s.setPreferredSize(new Dimension(569, 100));
		f.getContentPane().add(panel, BorderLayout.NORTH);
		panel_1 = new JPanel();
		f.getContentPane().add(panel_1, BorderLayout.CENTER);
		
		JScrollPane s_1 = new JScrollPane((Component) null);
		table2 = new JTable();
		table2.setOpaque(false);
		table2.setPreferredScrollableViewportSize(new Dimension(550, 30));
		table2.setRowHeight(30);
		s_1.setViewportView(table2);
		
		panel_2 = new JPanel();
		GroupLayout gl_panel_1 = new GroupLayout(panel_1);
		gl_panel_1.setHorizontalGroup(
			gl_panel_1.createParallelGroup(Alignment.TRAILING)
				.addGroup(gl_panel_1.createSequentialGroup()
					.addGroup(gl_panel_1.createParallelGroup(Alignment.TRAILING)
						.addComponent(s_1, GroupLayout.DEFAULT_SIZE, 584, Short.MAX_VALUE)
						.addComponent(s, GroupLayout.DEFAULT_SIZE, 584, Short.MAX_VALUE))
					.addGap(0))
				.addGroup(Alignment.LEADING, gl_panel_1.createSequentialGroup()
					.addGap(278)
					.addComponent(panel_2, GroupLayout.DEFAULT_SIZE, 316, Short.MAX_VALUE)
					.addGap(10))
		);
		gl_panel_1.setVerticalGroup(
			gl_panel_1.createParallelGroup(Alignment.LEADING)
				.addGroup(gl_panel_1.createSequentialGroup()
					.addComponent(s, GroupLayout.PREFERRED_SIZE, 73, GroupLayout.PREFERRED_SIZE)
					.addPreferredGap(ComponentPlacement.RELATED)
					.addComponent(s_1, GroupLayout.PREFERRED_SIZE, 187, GroupLayout.PREFERRED_SIZE)
					.addPreferredGap(ComponentPlacement.RELATED)
					.addComponent(panel_2, GroupLayout.DEFAULT_SIZE, 48, Short.MAX_VALUE)
					.addGap(211))
		);
		panel_1.setLayout(gl_panel_1);
		
		f.pack();
		f.setVisible(true);
		f.addWindowListener(new WindowAdapter() {
			public void windowClosing(WindowEvent e) {
				System.exit(0);
			}
		});
	}
	
	private void initialDevicesTable() {
		DefaultTableModel devicesTableModel = new DefaultTableModel(getDevicesData(), new Object[]{"网络设备","设备名称", "数据流"}) {
			private static final long serialVersionUID = 1L;
			@Override
            public boolean isCellEditable(int row, int column) {
                return false;	// 表格默认不可编辑
            }
        };
        table2.setModel(devicesTableModel);
        table2.setDefaultRenderer(Object.class, devicesTableRenderer); // 默认单元格渲染器
	}
	
	private void initialPanelChart() {
		XYSeries xySeries = packetsSeries.get(3);
		XYSeriesCollection data = new XYSeriesCollection(xySeries);
        JFreeChart chart = ChartFactory.createXYLineChart("", "", "", data);
        chart.removeLegend(); // 删除图表中的第一个图例
        chart.setBorderStroke(null);
        chart.setPadding(new RectangleInsets(0, 0, 0, 0)); // top, left,  bottom, right 
        chart.getXYPlot().getRenderer().setSeriesStroke(0, new BasicStroke(1.5F)); // 设置折线大小
        XYPlot plot = (XYPlot) chart.getPlot();
        // set line color
        XYItemRenderer renderer = plot.getRenderer();
        renderer.setSeriesPaint(0, Color.BLACK);
        // remove outline
        plot.setOutlineVisible(false);
        // remove axis
        plot.getDomainAxis().setVisible(false);
        plot.getRangeAxis().setVisible(false);
        // remove grid line
        plot.setDomainGridlinesVisible(false);
        plot.setRangeGridlinesVisible(false);
        // set background
        plot.setBackgroundAlpha(0f);
        // set offset
        plot.setAxisOffset(new RectangleInsets(5, -25, 20, -25));	// 坐标轴到数据区的间距 top, left, bottom, right

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(250, 40));
        panel_2.add(chartPanel);
	}

	public void actionPerformed(ActionEvent e) {
		Object obj = e.getSource();
		if (obj == b1) {
			table1.setModel(new MyTable(1));
		}
		if (obj == b2) {
			table1.setModel(new MyTable(2));
		}
		table1.revalidate();
	}
	
    /**
     * 获取网络设备数据
     * */
    private Object[][] getDevicesData(){
        String[][] devicesName = devicesService.getDevicesDescription();
        Object[][] data = new Object[devicesName.length][2];
        for (int i = 0; i < devicesName.length; i++) {
            data[i] = new Object[]{devicesName[i][0], devicesName[i][1]};
        }
        return data;
    }
    /**
     * 设置devices的plot格式
     * */
    public static void setChartPanel() {
		devicesService = new DevicesServicePcap4j(); 
        devicesService.setSeriesLength(120);	// setMaximumItemCount() 设置将保留在系列中的最大项目数。
        devicesService.setPlotService(table2);
        packetsSeries = devicesService.getPacketsSeries();  // 返回List<XYSeries>类型数据
        devicesTableRenderer.setData(packetsSeries);
    }

	public static void main(String[] args) {
		new PlotTest();
	}
}
