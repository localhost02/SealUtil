package cn.localhost01.seal;

import cn.localhost01.seal.configuration.WatermarkConfiguration;
import cn.localhost01.seal.configuration.WatermarkPosition;

import java.awt.*;
import java.io.*;
import java.util.Properties;

public class WatermarkPersistence {
    private static final String CONFIG_FILE = "watermark_config.properties";
    private static final String KEY_TEXT = "watermark.text";
    private static final String KEY_OPACITY = "watermark.opacity";
    private static final String KEY_HORIZONTAL_SPACING = "watermark.horizontalSpacing";
    private static final String KEY_VERTICAL_SPACING = "watermark.verticalSpacing";
    private static final String KEY_FONT_FAMILY = "watermark.fontFamily";
    private static final String KEY_FONT_SIZE = "watermark.fontSize";
    private static final String KEY_COLOR_RED = "watermark.color.red";
    private static final String KEY_COLOR_GREEN = "watermark.color.green";
    private static final String KEY_COLOR_BLUE = "watermark.color.blue";
    private static final String KEY_IS_BOLD = "watermark.isBold";
    private static final String KEY_ROTATION = "watermark.rotation";
    private static final String KEY_POSITION = "watermark.position";

    public static void saveConfiguration(WatermarkConfiguration config) throws IOException {
        saveConfiguration(config, CONFIG_FILE);
    }

    public static void saveConfiguration(WatermarkConfiguration config, String filePath) throws IOException {
        Properties props = new Properties();
        props.setProperty(KEY_TEXT, config.getText());
        props.setProperty(KEY_OPACITY, String.valueOf(config.getOpacity()));
        props.setProperty(KEY_HORIZONTAL_SPACING, String.valueOf(config.getHorizontalSpacing()));
        props.setProperty(KEY_VERTICAL_SPACING, String.valueOf(config.getVerticalSpacing()));
        props.setProperty(KEY_FONT_FAMILY, config.getFontFamily());
        props.setProperty(KEY_FONT_SIZE, String.valueOf(config.getFontSize()));
        props.setProperty(KEY_COLOR_RED, String.valueOf(config.getColor().getRed()));
        props.setProperty(KEY_COLOR_GREEN, String.valueOf(config.getColor().getGreen()));
        props.setProperty(KEY_COLOR_BLUE, String.valueOf(config.getColor().getBlue()));
        props.setProperty(KEY_IS_BOLD, String.valueOf(config.isBold()));
        props.setProperty(KEY_ROTATION, String.valueOf(config.getRotation()));
        props.setProperty(KEY_POSITION, config.getPosition().name());

        try (OutputStream out = new FileOutputStream(filePath)) {
            props.store(out, "Watermark Configuration");
        }
    }

    public static WatermarkConfiguration loadConfiguration() throws IOException {
        return loadConfiguration(CONFIG_FILE);
    }

    public static WatermarkConfiguration loadConfiguration(String filePath) throws IOException {
        File configFile = new File(filePath);
        if (!configFile.exists()) {
            return new WatermarkConfiguration();
        }

        Properties props = new Properties();
        try (InputStream in = new FileInputStream(filePath)) {
            props.load(in);
        }

        WatermarkConfiguration config = new WatermarkConfiguration();

        config.setText(props.getProperty(KEY_TEXT, "水印"));

        try {
            float opacity = Float.parseFloat(props.getProperty(KEY_OPACITY, "0.3"));
            config.setOpacity(opacity);
        } catch (NumberFormatException ignored) {}

        try {
            int hSpacing = Integer.parseInt(props.getProperty(KEY_HORIZONTAL_SPACING, "200"));
            config.setHorizontalSpacing(hSpacing);
        } catch (NumberFormatException ignored) {}

        try {
            int vSpacing = Integer.parseInt(props.getProperty(KEY_VERTICAL_SPACING, "150"));
            config.setVerticalSpacing(vSpacing);
        } catch (NumberFormatException ignored) {}

        config.setFontFamily(props.getProperty(KEY_FONT_FAMILY, "宋体"));

        try {
            int fontSize = Integer.parseInt(props.getProperty(KEY_FONT_SIZE, "30"));
            config.setFontSize(fontSize);
        } catch (NumberFormatException ignored) {}

        try {
            int r = Integer.parseInt(props.getProperty(KEY_COLOR_RED, "128"));
            int g = Integer.parseInt(props.getProperty(KEY_COLOR_GREEN, "128"));
            int b = Integer.parseInt(props.getProperty(KEY_COLOR_BLUE, "128"));
            config.setColor(new Color(r, g, b));
        } catch (NumberFormatException ignored) {}

        config.setBold(Boolean.parseBoolean(props.getProperty(KEY_IS_BOLD, "false")));

        try {
            double rotation = Double.parseDouble(props.getProperty(KEY_ROTATION, "-30.0"));
            config.setRotation(rotation);
        } catch (NumberFormatException ignored) {}

        try {
            String positionStr = props.getProperty(KEY_POSITION, "TILED");
            config.setPosition(WatermarkPosition.valueOf(positionStr));
        } catch (IllegalArgumentException ignored) {}

        return config;
    }
}
