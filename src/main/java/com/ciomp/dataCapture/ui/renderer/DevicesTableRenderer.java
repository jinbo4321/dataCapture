package com.ciomp.dataCapture.ui.renderer;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.chart.ui.RectangleInsets;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class DevicesTableRenderer extends HoverTableRenderer{

    private static final long serialVersionUID = 1L;
	List<ChartPanel> cells;

    public void setData(List<XYSeries> seriesList) {
        cells = new ArrayList<>(seriesList.size());
        for (XYSeries series : seriesList) {
            XYSeriesCollection data = new XYSeriesCollection(series);
            JFreeChart chart = ChartFactory.createXYLineChart("", "", "", data);
            chart.removeLegend(); // 删除图表中的第一个图例
            chart.setBorderStroke(null);
//            chart.setPadding(new RectangleInsets(0, 0, 0, 0)); // top, left,  bottom, right 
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
            plot.setAxisOffset(new RectangleInsets(5, -25, 10, -25));	// 坐标轴到数据区的间距 top, left, bottom, right

            ChartPanel panel = new ChartPanel(chart);
            cells.add(panel);
        }
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        if (column == 0){
            return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        } else if(column == 1) {
        	return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        }
        try {
            JFreeChart chart = cells.get(row).getChart();
            // 设置鼠标选中、悬浮事件
            if (isSelected) {
                chart.setBackgroundPaint(defaultColors.getSelectColor());
            } else {
                if (this.row == row){
                    chart.setBackgroundPaint(defaultColors.getHoverColor());
                }else {
                    chart.setBackgroundPaint(defaultColors.getUnselectColor());
                }
            }
            return cells.get(row);
        } catch (Exception e) {
            return super.getTableCellRendererComponent(table, "Inactivity connection", isSelected, hasFocus, row, column);
        }
    }
}
