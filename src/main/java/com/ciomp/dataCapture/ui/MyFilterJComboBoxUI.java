package com.ciomp.dataCapture.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicComboBoxEditor;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

public class MyFilterJComboBoxUI extends BasicComboBoxUI {
    private static Color DEFAULT_COLOR = new Color(150, 207, 254);
    @Override
    public void installUI(JComponent c) {
        super.installUI(c);

        JComboBox<?> comboBox = (JComboBox<?>) c;
        comboBox.setOpaque(false);
        comboBox.setRenderer(new MyFilterListCellRenderer());
        comboBox.setEditor(new BasicComboBoxEditor() {
            @Override
            protected JTextField createEditorComponent() {
              return new HintTextField("--请输入过滤条件--", 1);
            }
          });
    }

    @Override
    public void paint(Graphics g, JComponent c) {

        // 也可以使用BasicComboBoxUI里的combobox对象
        JComboBox<?> comboBox = (JComboBox<?>) c;
        hasFocus = false;
        Rectangle r = rectangleForCurrentValue();

        // JComboBox的textfield的绘制,并不是靠Renderer来控制
        // 它会通过paintCurrentValueBackground来绘制背景
        // 然后通过paintCurrentValue去绘制显示的值
        Graphics2D g2d = (Graphics2D) g;
        if (!comboBox.isEditable()) {
            paintCurrentValueBackground(g2d, r, hasFocus);
            paintCurrentValue(g2d, r, hasFocus);
        } else {
            paintCurrentValueBackground(g2d, r, hasFocus);
        }

        // 获取焦点时，用不同颜色来区分
        if (comboBox.hasFocus()) {
            g2d.setColor(new Color(0, 0, 0));
        } else {
            g2d.setColor(new Color(100, 100, 100));
        }
        // 边框透明度
        //g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));

        // 绘制边框，后两个参数控制圆角
        // 边框也有占位，所以宽高都需要减去2，否则会导致边框不全
        g2d.drawRoundRect(0, 0, comboBox.getWidth() - 2, comboBox.getHeight() - 2, 5, 5);
    }

    @Override
    protected ComboPopup createPopup() {
        BasicComboPopup popup = (BasicComboPopup) super.createPopup();
        // 获取到popup，为其设置边框，和combobox的颜色保持同步
        popup.setBorder(BorderFactory.createLineBorder(DEFAULT_COLOR));
        return popup;
    }

    static class HintTextField extends JTextField {
		private static final long serialVersionUID = 1L;
		private final char[] myHint;

		public HintTextField(final String hint)
		{
			this(hint, 0);
		}

		public HintTextField(final String hint, final int columns)
		{
			super(hint, columns);
			myHint = hint.toCharArray();
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			super.paintComponent(g);
			final boolean isFocused = isFocusOwner();
			if(!isFocused && getText().isEmpty())
			{
				final Color oldColor = g.getColor();
				final Font oldFont = g.getFont();
				try
				{
					g.setColor(Color.GRAY);
					//g.setFont(oldFont.deriveFont(Font.ITALIC));
					final FontMetrics metrics = g.getFontMetrics();
					int x = 20;
//					int x = Math.abs(getWidth() - metrics.charsWidth(myHint, 0, myHint.length)) / 2;
					int y = Math.abs(getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
					g.drawChars(myHint, 0, myHint.length, x, y);
				}
				finally
				{
					g.setColor(oldColor);
					g.setFont(oldFont);
				}
			}
		}
		
		@Override
	    protected void paintBorder(Graphics graphic) {
	    	Graphics2D g2d = (Graphics2D) graphic;
	    	//圆角抗锯齿
			g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
					RenderingHints.VALUE_ANTIALIAS_ON);
			g2d.setColor(new Color(100, 100, 100));
			g2d.drawRoundRect(0, 0, getWidth()-2, getHeight()-2, 8, 8);
	    } 
	}
}
