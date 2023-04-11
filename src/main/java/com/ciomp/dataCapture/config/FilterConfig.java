package com.ciomp.dataCapture.config;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.net.URL;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.swing.JComboBox;

import com.ciomp.dataCapture.service.CaptureServicePcap4j;

public class FilterConfig {
	static JComboBox<String> comboBox;
	static CaptureServicePcap4j captureService;
	
	public FilterConfig(JComboBox<String>  comboBox, CaptureServicePcap4j captureService) {
		FilterConfig.comboBox = comboBox;
		FilterConfig.captureService = captureService;
	}
	public void initialize() throws IOException {
		URL pathURL = GetIniInfo.class.getResource("/resources/config/Config.ini");
		String filePath = pathURL.getFile();
		if(filePath.startsWith("/")) {
			filePath = filePath.substring(1, filePath.length());
			initializeFilterComboBox(filePath, comboBox);
		}
	}
    /*
    初始化过滤器历史记录选择框
     */
    public static void initializeFilterComboBox(String path, JComboBox<String> box) throws IOException {
    	String s;
    	if(box.getSelectedItem() == null) {
    		s = "";
    	}
    	else {
    		s = box.getSelectedItem().toString();
    	}
        box.setSelectedItem(s);
    	
    	Map<String, List<String>> comboBoxHistoryIni = new GetIniInfo().readIni(path);
    	List<String> boxHistory = comboBoxHistoryIni.get("filterHistory");
    	try {
	    	Iterator<String> it = boxHistory.iterator();
	    	while(it.hasNext()) {
	    		box.addItem(it.next());
	    	}
    	} catch(NullPointerException e) {
    		e.printStackTrace();
    	}
    
    	box.getEditor().getEditorComponent().addKeyListener(new KeyAdapter(){
	    	@Override
	    	public void keyPressed(KeyEvent e) {
	    		if(e.getKeyCode() == KeyEvent.VK_ENTER){ 
	    			String s = (String)box.getEditor().getItem();
	    			System.out.println(s);
	    		}
	    		for(int i=0; i<box.getItemCount(); i++) {
	    			if((box.getSelectedItem().toString()).equals(box.getItemAt(i))) {
	    				return;
	    			}
	    			else
	    				box.addItem(box.getSelectedItem().toString());
	    		}
                // 添加历史记录
                if (box.getSelectedItem()==null || box.getSelectedItem().toString()=="")
                    return;
                if (captureService.setNewFilterExpression(box.getSelectedItem().toString())) {
                    box.putClientProperty("JComponent.outline", "");
                }
                else
                	box.putClientProperty("JComponent.outline", "error");
	    	}
	    });
    }
}
