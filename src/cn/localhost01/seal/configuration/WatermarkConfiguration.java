package cn.localhost01.seal.configuration;

import java.awt.*;

public class WatermarkConfiguration {
    private String text = "水印";
    private float opacity = 0.3f;
    private int horizontalSpacing = 200;
    private int verticalSpacing = 150;
    private String fontFamily = "宋体";
    private int fontSize = 30;
    private Color color = Color.GRAY;
    private Boolean isBold = false;
    private Double rotation = -30.0;
    private WatermarkPosition position = WatermarkPosition.TILED;

    public WatermarkConfiguration() {
    }

    public WatermarkConfiguration(String text) {
        this.text = text;
    }

    public WatermarkConfiguration setText(String text) {
        this.text = text;
        return this;
    }

    public WatermarkConfiguration setOpacity(float opacity) {
        if (opacity < 0) opacity = 0;
        if (opacity > 1) opacity = 1;
        this.opacity = opacity;
        return this;
    }

    public WatermarkConfiguration setHorizontalSpacing(int horizontalSpacing) {
        this.horizontalSpacing = Math.max(1, horizontalSpacing);
        return this;
    }

    public WatermarkConfiguration setVerticalSpacing(int verticalSpacing) {
        this.verticalSpacing = Math.max(1, verticalSpacing);
        return this;
    }

    public WatermarkConfiguration setFontFamily(String fontFamily) {
        this.fontFamily = fontFamily;
        return this;
    }

    public WatermarkConfiguration setFontSize(int fontSize) {
        this.fontSize = Math.max(1, fontSize);
        return this;
    }

    public WatermarkConfiguration setColor(Color color) {
        this.color = color;
        return this;
    }

    public WatermarkConfiguration setBold(Boolean bold) {
        isBold = bold;
        return this;
    }

    public WatermarkConfiguration setRotation(Double rotation) {
        this.rotation = rotation;
        return this;
    }

    public WatermarkConfiguration setPosition(WatermarkPosition position) {
        this.position = position;
        return this;
    }

    public String getText() {
        return text;
    }

    public float getOpacity() {
        return opacity;
    }

    public int getHorizontalSpacing() {
        return horizontalSpacing;
    }

    public int getVerticalSpacing() {
        return verticalSpacing;
    }

    public String getFontFamily() {
        return fontFamily;
    }

    public int getFontSize() {
        return fontSize;
    }

    public Color getColor() {
        return color;
    }

    public Boolean isBold() {
        return isBold;
    }

    public Double getRotation() {
        return rotation;
    }

    public WatermarkPosition getPosition() {
        return position;
    }
}
