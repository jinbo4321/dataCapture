package com.ciomp.dataCapture.utils;

import java.awt.Component;
import java.awt.Window;

import javax.swing.ButtonGroup;
import javax.swing.ButtonModel;
import javax.swing.JMenuItem;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import com.ciomp.dataCapture.ui.MyJMenu;

public class LookAndFeelUtil {
	private String lookAndFeel = UIManager.getLookAndFeel().getClass().getName();

	private String[][] styles = new String[][] { 
		{ "com.sun.java.swing.plaf.windows.WindowsLookAndFeel", "Windows风格" },
		{ "com.sun.java.swing.plaf.windows.WindowsClassicLookAndFeel", "经典Windows风格" },
		{ "javax.swing.plaf.nimbus.NimbusLookAndFeel", "Nimbus风格" },
		{ "com.sun.java.swing.plaf.motif.MotifLookAndFeel", "CDE/Motif" },
		{ "javax.swing.plaf.metal.MetalLookAndFeel", "Metal" },
		{ "UIManager.getCrossPlatformLookAndFeelClassName()", "跨平台风格" }, // 可跨平台的默认风格
		{ "UIManager.getSystemLookAndFeelClassName()", "当前系统风格" } // 当前系统的风格
	};

	public MyJMenu createLookAndFeelMenu() {
		MyJMenu menu = new MyJMenu("界面风格");
		ButtonGroup lafGroup = new ButtonGroup();
		for (String[] style : styles) {
			menu.add(createLookAndFeelItem(style[1], style[0], lafGroup));
		}
		return menu;
	}

	private JMenuItem createLookAndFeelItem(String lafName, String lafClassName, ButtonGroup lafGroup) {
		JRadioButtonMenuItem lafItem = new JRadioButtonMenuItem(lafName, lafClassName.equals(lookAndFeel));
		lafItem.setActionCommand(lafClassName);
		lafItem.setMnemonic(lafName.codePointAt(0));
		lafItem.setHideActionText(true);
		lafItem.addActionListener(e -> {
			ButtonModel m = lafGroup.getSelection();
			try {
				setLookAndFeel(m.getActionCommand());
			} catch (ClassNotFoundException | InstantiationException | IllegalAccessException
					| UnsupportedLookAndFeelException ex) {
				UIManager.getLookAndFeel().provideErrorFeedback((Component) e.getSource());
			}
		});
		lafGroup.add(lafItem);
		return lafItem;
	}

	private void setLookAndFeel(String lookAndFeel) throws ClassNotFoundException, InstantiationException,
			IllegalAccessException, UnsupportedLookAndFeelException {
		String oldLookAndFeel = this.lookAndFeel;
		if (!oldLookAndFeel.equals(lookAndFeel)) {
			UIManager.setLookAndFeel(lookAndFeel);
			this.lookAndFeel = lookAndFeel;
			updateLookAndFeel();
			// firePropertyChange("lookAndFeel", oldLookAndFeel, lookAndFeel);
		}
	}

	private void updateLookAndFeel() {
		for (Window window : Window.getWindows()) {
			SwingUtilities.updateComponentTreeUI(window);
		}
	}
}
