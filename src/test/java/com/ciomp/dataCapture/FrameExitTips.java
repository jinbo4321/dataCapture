package com.ciomp.dataCapture;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * 当点击JFrame窗口的关闭按钮时，触发窗口监听事件
 * 弹框询问是否真的需要关闭程序
 */
public class FrameExitTips extends JFrame {
	private static final long serialVersionUID = 1L;
	JPanel jPanel;
    static final String TITLE = "提示";
    static final String CONTENT = "确定要关闭JFrame窗口吗？";

    public FrameExitTips() {
        jPanel = new JPanel();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                new CustomDialog(TITLE, CONTENT).setVisible(true);
            }
        });
        JButton jButton = new JButton("点我或关闭按钮看看效果");
        jButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new CustomDialog(TITLE, CONTENT).setVisible(true);
            }
        });
        jPanel.add(jButton,BorderLayout.CENTER);
        add(jPanel);
        setTitle("JFrame窗口");
        setSize(500, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setVisible(true);
    }

    public static void main(String[] args) {
        new FrameExitTips();
    }

}
