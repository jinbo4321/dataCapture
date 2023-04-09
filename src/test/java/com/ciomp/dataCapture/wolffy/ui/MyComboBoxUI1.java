package com.ciomp.dataCapture.wolffy.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxEditor;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

/**
 * Created by Felix on 2019/05/30.
 */
public class MyComboBoxUI1 extends BasicComboBoxUI {

//    private ImageIcon DOWN_ICON = new ImageIcon(getClass().getClassLoader().getResource("down.png"));

    private static Color DEFAULT_COLOR = new Color(150, 207, 254);

    @Override
    public void installUI(JComponent c) {
        super.installUI(c);

        JComboBox<?> comboBox = (JComboBox<?>) c;
        comboBox.setFocusable(true);
        comboBox.setOpaque(false);
        
        comboBox.getEditor().getEditorComponent().setSize(100, 100);

        comboBox.setRenderer(new MyListCellRenderer());
        
        comboBox.setEditor(new BasicComboBoxEditor() {
            @Override
            protected JTextField createEditorComponent() {
              return new HintTextField("test", 12);
            }
          });
    }
    
    @Override
    public void configureArrowButton()
    {
//    	arrowButton = new BasicArrowButton(BasicArrowButton.SOUTH,
//                                    UIManager.getColor("ComboBox.buttonBackground"),
//                                    UIManager.getColor("ComboBox.buttonShadow"),
//                                    UIManager.getColor("ComboBox.buttonDarkShadow"),
//                                    UIManager.getColor("ComboBox.buttonHighlight"));
        if ( arrowButton != null )
        {
         arrowButton.setEnabled( comboBox.isEnabled() );
         arrowButton.setFocusable(comboBox.isFocusable());
         arrowButton.setRequestFocusEnabled(false);
           
            //替换原下拉按钮鼠标事件
            //arrowButton.addMouseListener( popup.getMouseListener() );
            //arrowButton.addMouseMotionListener( popup.getMouseMotionListener() );
            arrowButton.addActionListener(new ActionListener()
            {

                 //修改事件为选择目录
                 public void actionPerformed(final ActionEvent e)
                {
                       JFileChooser chooser = new JFileChooser();
                       chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
     
                      //chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
                     //chooser.addChoosableFileFilter(new FileNameExtensionFilter("JPEG Image Files", "jpg"));
     
                      int returnVal = chooser.showOpenDialog(null);
                      if(returnVal == JFileChooser.APPROVE_OPTION)
                     {

                          comboBox.removeAllItems();
                          comboBox.addItem(chooser.getSelectedFile().getAbsolutePath());
                     }
                }
            });
            arrowButton.setSize(10,10);
            arrowButton.resetKeyboardActions();
            arrowButton.putClientProperty("doNotCancelPopup", new StringBuffer("HidePopupKey"));
            arrowButton.setInheritsPopupMenu(true);
        }
    }

    @Override
    protected JButton createArrowButton() { 
        JComboBox<String> combo = new JComboBox<>(new String[]{ "One", "Two", "Three" });
        JButton arrowBtn = getButtonSubComponent(combo);
        arrowBtn.setSize(100, 100);
        
        // 也可以使用BasicComboBoxUI里的arrowButton对象
        JButton arrow = new JButton() {
			private static final long serialVersionUID = 1L;
			@Override
            public int getWidth() {
                return 20;	// 自定义arrowButton宽度
            }
        };
        
        // 设置自己定义的UI
        arrow.setSize(20, 20);
        arrow.setUI(new MyButtonUI());
        // 设置图标
//        arrow.setIcon(DOWN_ICON);
        // 设置无法获得焦点
        arrow.setFocusable(false);
        // 设置边距，调整图标位置
        arrow.setMargin(new Insets(0, 5, 0, 0));
        
        return arrow;
    }

    @Override
    public void paint(Graphics g, JComponent c) {

        // 也可以使用BasicComboBoxUI里的combobox对象
        JComboBox<?> comboBox = (JComboBox<?>) c;

        hasFocus = comboBox.hasFocus();
//        comboBox.setEditable(true);

        Rectangle r = rectangleForCurrentValue();

        // JComboBox的textfield的绘制,并不是靠Renderer来控制
        // 它会通过paintCurrentValueBackground来绘制背景
        // 然后通过paintCurrentValue去绘制显示的值
        Graphics2D g2d = (Graphics2D) g;
//        g2d.drawRect(0, 0, comboBox.getWidth() - 5, comboBox.getHeight() - 5);
        if (!comboBox.isEditable()) {
            paintCurrentValueBackground(g2d, r, hasFocus);
            paintCurrentValue(g2d, r, hasFocus);
        } else {
            paintCurrentValueBackground(g2d, r, hasFocus);
        }

        // 获取焦点时，用不同颜色来区分
        if (comboBox.hasFocus()) {
            g2d.setColor(DEFAULT_COLOR);
        } else {
            g2d.setColor(Color.GRAY);
        }

        // 边框透明度
        //g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));

        // 绘制边框，后两个参数控制圆角
        // 边框也有占位，所以宽高都需要减去2，否则会导致边框不全
        g2d.drawRoundRect(0, 0, comboBox.getWidth() - 2, comboBox.getHeight() - 2, 10, 10);
    }

    @Override
    protected ComboPopup createPopup() {
        BasicComboPopup popup = (BasicComboPopup) super.createPopup();
        // 获取到popup，为其设置边框，和combobox的颜色保持同步
        popup.setBorder(BorderFactory.createLineBorder(DEFAULT_COLOR));
        return popup;
    }
    static class HintTextField extends JTextField
	{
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
					int x = Math.abs(getWidth() - metrics.charsWidth(myHint, 0, myHint.length)) / 2;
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
    
    private static JButton getButtonSubComponent(Container container) {
        if (container instanceof JButton) {
          return (JButton) container;
        } else {
          Component[] components = container.getComponents();
          for (Component component : components) {
            if (component instanceof Container) {
              return getButtonSubComponent((Container) component);
            }
          }
        }
        return null;
      }
}
