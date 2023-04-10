package com.ciomp.dataCapture.config;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.net.URL;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.swing.JComboBox;

public class FilterConfig {
	static JComboBox<String> comboBox;
	public FilterConfig(JComboBox<String>  comboBox) {
		FilterConfig.comboBox = comboBox;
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
	    	}
	    });
    }
}
