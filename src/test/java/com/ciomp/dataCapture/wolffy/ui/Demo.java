package com.ciomp.dataCapture.wolffy.ui;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;

/**
 * Created by Felix on 2019/05/30.
 */
public class Demo extends JFrame {
	private static final long serialVersionUID = 1L;

	private JPanel jPanel;

    private JComboBox<String> jComboBox;

    public Demo() {
        initGUI();
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
	private void initGUI() {
        setSize(700, 500);
        //setUndecorated(true);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        jPanel = new JPanel();
        jPanel.setLayout(null);
        jPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        getContentPane().add(jPanel, BorderLayout.CENTER);

        String[] texts = {"张三", "李四", "王五", "赵六", "田七"};
        jComboBox = new JComboBox<String>(texts);
        jComboBox.setUI(new MyComboBoxUI());
        jComboBox.setEditable(true);
        jComboBox.setBounds(100, 70, 100, 20);	// x,y,width,height
        jPanel.add(jComboBox);
        
        JComboBox<?> comboBox = new JComboBox(new Object[]{});
        comboBox.setEditable(true);
        comboBox.setUI(new MyComboBoxUI1());
        comboBox.setBounds(100, 117, 100, 20);
        jPanel.add(comboBox);
    }

    public static void main(String[] args) {
        Demo demo = new Demo();
        demo.setVisible(true);
        //demo.pack();
    }
}