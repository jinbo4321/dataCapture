package com.ciomp.dataCapture.config;

import java.awt.Color;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.net.URL;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.border.Border;

import com.ciomp.dataCapture.service.CaptureServicePcap4j;

public class FilterConfig {
	private JComboBox<String> comboBox;
	private CaptureServicePcap4j captureService;
	private JTextField editor;

	public FilterConfig(JComboBox<String> comboBox, CaptureServicePcap4j captureService) {
		this.comboBox = comboBox;
		this.captureService = captureService;
		try {
			initialize();
		} catch (IOException e1) {
			e1.printStackTrace();
		}
	}

	public void initialize() throws IOException {
		URL pathURL = GetIniInfo.class.getResource("/resources/config/Config.ini");
		String filePath = pathURL.getFile();
		if (filePath.startsWith("/")) {
			filePath = filePath.substring(1, filePath.length());
			initFilterComboBox(filePath);
		}
	}

	/*
	 * 初始化过滤器历史记录选择框
	 */
	public void initFilterComboBox(String path) throws IOException {
		Map<String, List<String>> comboBoxHistoryIni = new GetIniInfo().readIni(path);
		List<String> boxHistory = comboBoxHistoryIni.get("filterHistory");
		try {
			Iterator<String> it = boxHistory.iterator();
			while (it.hasNext()) {
				comboBox.addItem(it.next());
			}
		} catch (NullPointerException e) {
			e.printStackTrace();
		}

		comboBox.getEditor().setItem(String.valueOf(""));
		comboBox.getEditor().getEditorComponent().addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				String editorStr = (String) comboBox.getEditor().getItem();
				editor = (JTextField) comboBox.getEditor().getEditorComponent();

				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					captureService.checkFilter(editorStr);
					if (captureService.validFilterExpression) {
						
						editor.setBackground(new Color(200, 255, 200));
						// 判断输入数据是否已存在历史
						if (!useArraysBinarySearch(comboBox, editorStr)) {
							comboBox.addItem(editorStr);
						}
						comboBox.getEditor().setItem(editorStr);
						// 如果captureService当前过滤器与新过滤器不同，则更新当前
						if(!(captureService.filterExpression == editorStr)) {
							captureService.filterExpression = editorStr;
							captureService.beforeDoOfflineCap();
						}
					} else {
						editor.setBackground(new Color(255, 175, 175));
					}
				} else {
					editor.setBackground(new Color(255, 255, 255));
				}
			}
		});
	}

	public boolean useArraysBinarySearch(JComboBox<String> box, String targetValue) {
		String[] boxInfo;
		int length = box.getItemCount();
		boxInfo = new String[length];
		for (int i = 0; i < length; i++) {
			boxInfo[i] = box.getItemAt(i);
		}
		return (Arrays.asList(boxInfo).contains(targetValue));
	}

	public Border getPaddingBorder(boolean flag) {
		return flag ? BorderFactory.createMatteBorder(0, 50, 0, 0, new Color(1f, .8f, .8f, .5f))
				: BorderFactory.createEmptyBorder(0, 50, 0, 0);
	}
}
