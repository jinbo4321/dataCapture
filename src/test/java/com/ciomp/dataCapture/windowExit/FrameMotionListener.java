package com.ciomp.dataCapture.windowExit;

import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;

import javax.swing.JFrame;

//import com.ccxc.indexfuture.frame.MainMenu;

/** * 添加主frame的鼠标拖揣移动事件 * @author wangyx * */
public class FrameMotionListener implements MouseMotionListener {
    private JFrame frame;
    private Integer oldX;
    private Integer oldY;

    public FrameMotionListener(Integer oldX, Integer oldY) {
        // 获取主frame
        frame = MainMenu.getMainFrame();
        // 拖动前的鼠标位置
        this.oldX = oldX;
        this.oldY = oldY;
    }

//拖动事件
    @Override
    public void mouseDragged(MouseEvent e) {
        int newX = e.getX();
        int newY = e.getY();
        // 后去frame的原位置是
        Point p = frame.getLocation();
        // 更新frame位置
        p.setLocation(p.getX() + newX - oldX, p.getY() + newY - oldY);
        frame.setLocation(p);
        System.out.println(123);
    }

    @Override
    public void mouseMoved(MouseEvent e) {
    }

}
