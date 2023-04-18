package com.ciomp.dataCapture;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;

public class LockPane extends JDialog {
	private static final long serialVersionUID = 1L;

	public LockPane(JFrame parentFrame, JPanel componentToShow, Dimension paneSize) {
        super(parentFrame, true);
        setType(Type.POPUP);  // removing this seems to fix the issue. but why?
        setUndecorated(true); // removing this seems to make the issue less likely to occur but does not fix it completely
        setSize(paneSize);    // removing this seems to make the issue less likely to occur but does not fix it completely
        setPreferredSize(paneSize);
        setMaximumSize(paneSize);   // removing this seems to make the issue less likely to occur but does not fix it completely
        setLayout(new GridLayout(1, 1));
        add(componentToShow);
        setAlwaysOnTop(true);
        pack();
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Lockpane Demo");
        frame.setLayout(new BorderLayout());
        JButton button = new JButton("click me to demonstrate the problem");
        button.setPreferredSize(new Dimension(400, 400));
        frame.add(button);
        frame.pack();
        button.addActionListener(e -> {
            JButton closeButton = new JButton("Close me");
            JPanel componentToShow = new JPanel(new BorderLayout());
            componentToShow.setSize(new Dimension(200, 200));
            LockPane lockPane = new LockPane(frame, componentToShow, new Dimension(200, 200));
            componentToShow.add(closeButton, BorderLayout.CENTER);
            lockPane.add(componentToShow);
            closeButton.addActionListener(e1 -> {
                System.out.println("lock pane button was clicked");
                lockPane.setVisible(false);
            });
            lockPane.setVisible(true);
        });
        frame.setVisible(true);
    }
}
