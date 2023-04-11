package com.ciomp.dataCapture;

import java.awt.*;
import java.net.URL;
import java.util.Vector;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboPopup;

public class ComboTest {

    private Vector<String> listSomeString = new Vector<String>();
    private JComboBox<String> editableComboBox = new JComboBox<String>(listSomeString);
    private JComboBox<String> nonEditableComboBox = new JComboBox<String>(listSomeString);
    private JFrame frame;
    public final static Color COLOR_BORDER = new Color(122, 138, 153);

    public ComboTest() {
        listSomeString.add("row 1");
        listSomeString.add("row 2");
        listSomeString.add("row 3");
        listSomeString.add("row 4");

        editableComboBox.setEditable(true);
        editableComboBox.setBorder(BorderFactory.createEmptyBorder());
        editableComboBox.setBackground(Color.white);
        Object child = editableComboBox.getAccessibleContext().getAccessibleChild(0);
        BasicComboPopup popup = (BasicComboPopup) child;
        JList<?> list = popup.getList();
        list.setBackground(Color.white);
        list.setSelectionBackground(Color.red);
        JTextField tf = ((JTextField) editableComboBox.getEditor().getEditorComponent());
        tf.setBorder(BorderFactory.createMatteBorder(1, 1, 1, 0, COLOR_BORDER));

        nonEditableComboBox.setEditable(false);
        nonEditableComboBox.setBorder(BorderFactory.createEmptyBorder());
        nonEditableComboBox.setBackground(Color.white);
        Object childNonEditable = nonEditableComboBox.getAccessibleContext().getAccessibleChild(0);
        BasicComboPopup popupNonEditable = (BasicComboPopup) childNonEditable;
        JList<?> listNonEditable = popupNonEditable.getList();
        listNonEditable.setBackground(Color.white);
        listNonEditable.setSelectionBackground(Color.red);
        
        for (int i = 0; i < nonEditableComboBox.getComponentCount(); i++) 
        {
            if (nonEditableComboBox.getComponent(i) instanceof JComponent) {
                ((JComponent) nonEditableComboBox.getComponent(i)).setBorder(new EmptyBorder(1, 1,1,1));
            }
        if (nonEditableComboBox.getComponent(i) instanceof AbstractButton) {
                ((AbstractButton) nonEditableComboBox.getComponent(i)).setBorderPainted(true);
            }
        }

        frame = new JFrame();
        frame.setLayout(new GridLayout(0, 1, 10, 10));
        frame.add(editableComboBox);
        frame.add(nonEditableComboBox);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocation(100, 100);
        frame.pack();
        frame.setVisible(true);
    }

    public static void main(String[] args) {
    	URL pathURL1 = ComboTest.class.getResource("/resources/temp/tmp.pcapng");
    	URL pathURL2 = ComboTest.class.getResource("/");
    	URL pathURL3 = ComboTest.class.getResource("/resources/config/Config.ini");
		System.out.println(pathURL1);
		System.out.println(pathURL2);
		System.out.println(pathURL3);

        SwingUtilities.invokeLater(new Runnable() {

            @Override
            public void run() {
                ComboTest ct = new ComboTest();
            }
        });
    }
}