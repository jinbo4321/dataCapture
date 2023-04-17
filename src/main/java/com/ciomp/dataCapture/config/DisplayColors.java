package com.ciomp.dataCapture.config;

import java.awt.*;

public class DisplayColors {
    private Color selectColor;
    private Color unselectColor;
    private Color hoverColor;
    
    private Color[] colorSet;

    public DisplayColors(Color selectColor, Color unselectColor, Color hoverColor) {
        this.selectColor = selectColor;
        this.unselectColor = unselectColor;
        this.hoverColor = hoverColor;
    }

    public DisplayColors(Color[] colorSet) { 
    	this.colorSet = colorSet; 
    	}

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
}
