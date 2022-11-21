package com.ciomp.dataCapture.capture;

import java.awt.*;

public class DisplayColors {
    private Color selectColor = null;
    private Color unselectColor = null;
    private Color hoverColor = null;
    
    private Color[] colorSet = null;

    public Color getSelectColor() {
        return selectColor;
    }

    public Color getUnselectColor() {
        return unselectColor;
    }

    public Color getHoverColor() {
        return hoverColor;
    }

    public Color[] getColorSet() {
        return colorSet;
    }

    public DisplayColors(Color selectColor, Color unselectColor, Color hoverColor) {
        this.selectColor = selectColor;
        this.unselectColor = unselectColor;
        this.hoverColor = hoverColor;
    }

    public DisplayColors(Color[] colorSet) {
		this.colorSet = colorSet;
    }
}
