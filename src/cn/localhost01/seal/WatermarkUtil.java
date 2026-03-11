package cn.localhost01.seal;

import cn.localhost01.seal.configuration.WatermarkConfiguration;
import cn.localhost01.seal.configuration.WatermarkPosition;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.*;

public abstract class WatermarkUtil {

    public static byte[] buildBytes(BufferedImage image) throws IOException {
        try (ByteArrayOutputStream outStream = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", outStream);
            return outStream.toByteArray();
        }
    }

    public static void storeBytes(byte[] buf, String fullPath) throws IOException {
        File file = new File(fullPath);
        File dir = file.getParentFile();
        if (dir != null && !dir.exists()) {
            dir.mkdirs();
        }
        try (FileOutputStream fos = new FileOutputStream(file);
             BufferedOutputStream bos = new BufferedOutputStream(fos)) {
            bos.write(buf);
        }
    }

    public static BufferedImage addWatermarkToImage(BufferedImage targetImage, WatermarkConfiguration config) {
        if (targetImage == null || config == null) {
            return targetImage;
        }

        int width = targetImage.getWidth();
        int height = targetImage.getHeight();

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = result.createGraphics();

        g2d.drawImage(targetImage, 0, 0, null);

        applyWatermark(g2d, width, height, config);

        g2d.dispose();
        return result;
    }

    public static void addWatermarkToImageAndStore(BufferedImage targetImage, WatermarkConfiguration config, String outputPath) throws IOException {
        BufferedImage result = addWatermarkToImage(targetImage, config);
        storeBytes(buildBytes(result), outputPath);
    }

    public static BufferedImage createWatermarkCanvas(int width, int height, WatermarkConfiguration config) {
        if (config == null) {
            config = new WatermarkConfiguration();
        }

        BufferedImage canvas = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = canvas.createGraphics();

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC, 0));
        g2d.fillRect(0, 0, width, height);
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC, 1));

        applyWatermark(g2d, width, height, config);

        g2d.dispose();
        return canvas;
    }

    public static void createWatermarkCanvasAndStore(int width, int height, WatermarkConfiguration config, String outputPath) throws IOException {
        BufferedImage result = createWatermarkCanvas(width, height, config);
        storeBytes(buildBytes(result), outputPath);
    }

    private static void applyWatermark(Graphics2D g2d, int width, int height, WatermarkConfiguration config) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        AlphaComposite alphaComposite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, config.getOpacity());
        g2d.setComposite(alphaComposite);

        int fontStyle = config.isBold() ? Font.BOLD : Font.PLAIN;
        Font font = new Font(config.getFontFamily(), fontStyle, config.getFontSize());
        g2d.setFont(font);
        g2d.setColor(config.getColor());

        FontMetrics metrics = g2d.getFontMetrics();
        Rectangle2D textBounds = metrics.getStringBounds(config.getText(), g2d);
        int textWidth = (int) textBounds.getWidth();
        int textHeight = (int) textBounds.getHeight();

        if (config.getPosition() == WatermarkPosition.TILED) {
            drawTiledWatermark(g2d, width, height, config, textWidth, textHeight);
        } else {
            drawSinglePositionWatermark(g2d, width, height, config, textWidth, textHeight);
        }
    }

    private static void drawTiledWatermark(Graphics2D g2d, int width, int height,
                                           WatermarkConfiguration config, int textWidth, int textHeight) {
        int hSpacing = config.getHorizontalSpacing();
        int vSpacing = config.getVerticalSpacing();
        double rotation = Math.toRadians(config.getRotation());

        int effectiveWidth = textWidth + hSpacing;
        int effectiveHeight = textHeight + vSpacing;

        int cols = (width / effectiveWidth) + 2;
        int rows = (height / effectiveHeight) + 2;

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int x = col * effectiveWidth;
                int y = row * effectiveHeight + textHeight;

                if (rotation != 0) {
                    g2d.rotate(rotation, x + textWidth / 2.0, y - textHeight / 2.0);
                }

                g2d.drawString(config.getText(), x, y);

                if (rotation != 0) {
                    g2d.rotate(-rotation, x + textWidth / 2.0, y - textHeight / 2.0);
                }
            }
        }
    }

    private static void drawSinglePositionWatermark(Graphics2D g2d, int width, int height,
                                                    WatermarkConfiguration config, int textWidth, int textHeight) {
        int x = 0, y = 0;
        double rotation = Math.toRadians(config.getRotation());

        switch (config.getPosition()) {
            case TOP_LEFT:
                x = 10;
                y = textHeight + 10;
                break;
            case TOP_RIGHT:
                x = width - textWidth - 10;
                y = textHeight + 10;
                break;
            case BOTTOM_LEFT:
                x = 10;
                y = height - 10;
                break;
            case BOTTOM_RIGHT:
                x = width - textWidth - 10;
                y = height - 10;
                break;
            case CENTER:
                x = (width - textWidth) / 2;
                y = (height + textHeight) / 2;
                break;
        }

        if (rotation != 0) {
            g2d.rotate(rotation, x + textWidth / 2.0, y - textHeight / 2.0);
        }

        g2d.drawString(config.getText(), x, y);

        if (rotation != 0) {
            g2d.rotate(-rotation, x + textWidth / 2.0, y - textHeight / 2.0);
        }
    }

    public static BufferedImage loadImage(String path) throws IOException {
        return ImageIO.read(new File(path));
    }
}
