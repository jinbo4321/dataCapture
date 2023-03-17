package com.ciomp.dataCapture.windowExit;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.InputStream;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/* * 最顶部的标题和按钮panel,自适应窗口拖拽宽度 */
@SuppressWarnings("serial")
public class TopBarPanel extends JPanel {
    JButton minBtn = null;
    JButton maxBtn = null;
    JButton closeBtn = null;
    private Integer oldX;
    private Integer oldY;
    FrameMotionListener frameListener;
    // 主frame
    JFrame frame;

    /** * Create the application */
    public TopBarPanel(JButton minbtn, JButton maxbtn, JButton closebtn) {
        super();
        try {
            // 初始化最小化、最大化、关闭按钮
            this.minBtn = minbtn;
            this.maxBtn = maxbtn;
            this.closeBtn = closebtn;
             jbInit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

//重绘事件
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Dimension dimension = this.getParent().getSize(); // 获得屏幕大小
        // 获取原窗口的宽高
        int w = this.getWidth();
        int h = this.getHeight();
        // 获取改变的宽度差
        double width = dimension.getWidth() - w;
        // 设置窗口和屏幕宽度相同
        dimension.setSize(dimension.getWidth(), h);
        this.setSize(dimension);

        // 更改按钮位置
        int childNum = this.getComponentCount();
        for (int i = 0; i < childNum; i++) {
            JComponent child = (JComponent) this.getComponent(i); // 获取右侧的按钮
            if (child instanceof JButton) {
                Point p = child.getLocation(); // 修改按钮横向位置
                p.setLocation(p.getX() + width, p.getY());
                child.setLocation(p); // child.revalidate();
            }
        }
        this.revalidate();
    }

    // 初始化面板的属性
    private void jbInit() throws Exception {
        System.currentTimeMillis();
        this.setBounds(0, 0, 1000, 22);
        this.setBackground(Color.BLACK);

        this.add(minBtn);
        this.add(minBtn);
        this.add(minBtn);

        this.setLayout(null);
        // 读取背景图片（自行选择一张颜色图片即可，除了白色，此处不提供）
        InputStream in = getClass().getResourceAsStream("read.png");
        if (in == null) {
            System.err.println("Image not found.");
            return;
        }
        byte[] buffer = new byte[in.available()];
        in.read(buffer);
        Image m_image = Toolkit.getDefaultToolkit().createImage(buffer); // 加图片
        JLabel img = new JLabel(new ImageIcon(m_image)); // 加背景
        JLabel jb = new JLabel("中诚信金融信息服务平台"); // 图片位置
        img.setBounds(1, 1, 33, 20); // 标题位置
        jb.setBounds(35, 0, 300, 20);
        jb.setForeground(Color.white);

        // img.setOpaque(false);

        this.add(img);
        this.add(jb);

        // 按钮位置
        minBtn.setBounds(923, 1, 22, 20);
        this.add(minBtn);
        maxBtn.setBounds(948, 1, 22, 20);
        maxBtn.setText("");
        this.add(maxBtn);
        closeBtn.setBounds(973, 1, 22, 20);
        this.add(closeBtn);

        frame = MainMenu.getMainFrame();

        // 注册主frame拖揣事件
        addFrameMotionEvent();
        // 注册最大化、最小化、和关闭按钮事件
        buttonEvent();
        // 注册双击本面板 事件
        myDbClickedEvent();

    }

    // 窗口追随鼠标按住移动事件
    private void addFrameMotionEvent() {
        final JPanel this_Panel = this; // 添加鼠标点击事件
        this.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                // 获取鼠标位置
                oldX = e.getX();
                oldY = e.getY(); // 添加鼠标拖动事件
                frameListener = new FrameMotionListener(oldX, oldY);
                this_Panel.addMouseMotionListener(frameListener);
            }

        });

        this.addMouseListener(new MouseAdapter() {
            // 删除鼠标拖动事件
            public void mouseReleased(MouseEvent e) {
                this_Panel.removeMouseMotionListener(frameListener);
            }

        });
    }

    private void buttonEvent() {
        // 最小化按钮事件
        minBtn.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                System.out.println(10);
                // 最小化操作
                frame.setState(Frame.ICONIFIED);
            }
        });

        // 最大化按钮事件
        maxBtn.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                System.out.println(11);
                changeFrameState();
            }
        });

        // 关闭按钮事件
        closeBtn.addMouseListener(new MouseAdapter() {

            public void mouseClicked(MouseEvent e) {
                // 关闭操作
                System.out.println(12);
                System.exit(0);
            }
        });
    }

    // 双击面板更改窗口状态事件
    private void myDbClickedEvent() {
        this.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                System.out.println(123456);
                if (e.getClickCount() == 2) {
                    changeFrameState();
                }
            }
        });
    }

    // 修改frame显示状态
    private void changeFrameState() {
        if (frame.getExtendedState() == Frame.MAXIMIZED_BOTH) {
            // 恢复操作
            frame.setExtendedState(Frame.NORMAL);
        } else {
            // 最大化操作
            frame.setExtendedState(Frame.MAXIMIZED_BOTH);
        }
    }
}