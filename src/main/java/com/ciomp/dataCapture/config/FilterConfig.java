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

import org.jnetpcap.Pcap;
import org.jnetpcap.PcapBpfProgram;

import com.ciomp.dataCapture.service.CaptureServicePcap4j;

public class FilterConfig {
	private JComboBox<String> comboBox;
	private CaptureServicePcap4j captureService;
	private JTextField editor;
	private final boolean ERROR = false;
	private final boolean CORRECT = true;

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
			initializeFilterComboBox(filePath, comboBox);
		}
	}

	/*
	 * 初始化过滤器历史记录选择框
	 */
	public void initializeFilterComboBox(String path, JComboBox<String> box) throws IOException {
		Map<String, List<String>> comboBoxHistoryIni = new GetIniInfo().readIni(path);
		List<String> boxHistory = comboBoxHistoryIni.get("filterHistory");
		try {
			Iterator<String> it = boxHistory.iterator();
			while (it.hasNext()) {
				box.addItem(it.next());
			}
		} catch (NullPointerException e) {
			e.printStackTrace();
		}
		
		box.getEditor().setItem(String.valueOf(""));

		box.getEditor().getEditorComponent().addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				String editorStr = (String) box.getEditor().getItem();
				editor = (JTextField) box.getEditor().getEditorComponent();
				if(!editorStr.equals("")) {
					if (e.getKeyCode() == KeyEvent.VK_ENTER) {
						// 利用jnetpcap类库工具检验过滤器是否正确
						PcapBpfProgram filter = new PcapBpfProgram();
						System.out.println(Pcap.compileNoPcap(Pcap.DEFAULT_SNAPLEN, 1, filter, editorStr, 1, 0));
						if (Pcap.compileNoPcap(Pcap.DEFAULT_SNAPLEN, 1, filter, editorStr, 1, 0) != -1) {
	//						editor.setBorder(BorderFactory.createCompoundBorder(editor.getBorder(), getPaddingBorder(CORRECT)));
							editor.setBackground(new Color(200, 255, 200));
							// 判断输入数据是否已存在历史
							if (!useArraysBinarySearch(box, editorStr)) {
								box.addItem(editorStr);
							}
							System.out.println();
							captureService.setFilterExpression(editorStr);
						} else {
	//						editor.setBorder(BorderFactory.createCompoundBorder(editor.getBorder(), getPaddingBorder(ERROR)));
							editor.setBackground(new Color(232, 100, 100));
//							box.getEditor().setItem(editorStr);
						}
					} else {
						editor.setBackground(new Color(255, 255, 255));
					}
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
		int a = Arrays.binarySearch(boxInfo, targetValue);
		if (a > 0)
			return true;
		else
			return false;
	}

	public Border getPaddingBorder(boolean flag) {
		return flag ? BorderFactory.createMatteBorder(0, 50, 0, 0, new Color(1f, .8f, .8f, .5f))
				: BorderFactory.createEmptyBorder(0, 50, 0, 0);
	}
}
