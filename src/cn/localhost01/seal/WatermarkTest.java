package cn.localhost01.seal;

import cn.localhost01.seal.configuration.WatermarkConfiguration;
import cn.localhost01.seal.configuration.WatermarkPosition;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class WatermarkTest {

    private static final String TEST_OUTPUT_DIR = "test_output/";

    private static void assertFileExists(String filePath) {
        File file = new File(filePath);
        assert file.exists() : "文件不存在: " + filePath;
        assert file.length() > 0 : "文件为空: " + filePath;
    }

    private static void assertImageDimensions(BufferedImage image, int expectedWidth, int expectedHeight) {
        assert image != null : "图像不能为空";
        assert image.getWidth() == expectedWidth : "宽度不匹配: 期望 " + expectedWidth + ", 实际 " + image.getWidth();
        assert image.getHeight() == expectedHeight : "高度不匹配: 期望 " + expectedHeight + ", 实际 " + image.getHeight();
    }

    private static void assertImageHasContent(BufferedImage image) throws IOException {
        boolean hasNonTransparentPixel = false;
        int width = image.getWidth();
        int height = image.getHeight();
        int step = Math.max(1, Math.min(width, height) / 50);
        for (int x = 0; x < width; x += step) {
            for (int y = 0; y < height; y += step) {
                int pixel = image.getRGB(x, y);
                if ((pixel >> 24) != 0x00) {
                    hasNonTransparentPixel = true;
                    break;
                }
            }
            if (hasNonTransparentPixel) break;
        }
        assert hasNonTransparentPixel : "图像没有可见内容";
    }

    private static void assertWatermarkApplied(BufferedImage original, BufferedImage watermarked) {
        assert watermarked != null : "水印图像不能为空";
        assert original.getWidth() == watermarked.getWidth() : "水印后宽度改变";
        assert original.getHeight() == watermarked.getHeight() : "水印后高度改变";
        boolean hasDifference = false;
        int checkCount = 0;
        for (int x = 0; x < original.getWidth() && checkCount < 1000; x += 10) {
            for (int y = 0; y < original.getHeight() && checkCount < 1000; y += 10) {
                if (original.getRGB(x, y) != watermarked.getRGB(x, y)) {
                    hasDifference = true;
                    break;
                }
                checkCount++;
            }
            if (hasDifference) break;
        }
        assert hasDifference : "水印未应用到图像";
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== 水印功能单元测试开始 ===");

        File testDir = new File(TEST_OUTPUT_DIR);
        if (!testDir.exists()) {
            testDir.mkdirs();
        }

        testDefaultWatermark();
        testOpacitySettings();
        testDensitySettings();
        testFontSettings();
        testPositionSettings();
        testPersistence();
        testAddWatermarkToExistingImage();

        System.out.println("=== 水印功能单元测试完成 ===");
        System.out.println("测试输出目录: " + new File(TEST_OUTPUT_DIR).getAbsolutePath());
    }

    private static void testDefaultWatermark() throws IOException {
        System.out.print("测试默认水印配置... ");
        WatermarkConfiguration config = new WatermarkConfiguration();
        
        assert "水印".equals(config.getText()) : "默认文本不正确";
        assert config.getOpacity() == 0.3f : "默认透明度不正确";
        assert config.getHorizontalSpacing() == 200 : "默认水平间距不正确";
        assert config.getPosition() == WatermarkPosition.TILED : "默认位置不正确";
        
        BufferedImage result = WatermarkUtil.createWatermarkCanvas(800, 600, config);
        assertImageDimensions(result, 800, 600);
        assertImageHasContent(result);
        
        String filePath = TEST_OUTPUT_DIR + "1_default_watermark.png";
        WatermarkUtil.storeBytes(WatermarkUtil.buildBytes(result), filePath);
        assertFileExists(filePath);
        
        System.out.println("通过");
    }

    private static void testOpacitySettings() throws IOException {
        System.out.print("测试透明度设置... ");

        WatermarkConfiguration config1 = new WatermarkConfiguration("透明度测试")
                .setOpacity(0.1f);
        assert config1.getOpacity() == 0.1f : "透明度0.1设置失败";
        BufferedImage result1 = WatermarkUtil.createWatermarkCanvas(400, 300, config1);
        assertImageDimensions(result1, 400, 300);
        String file1 = TEST_OUTPUT_DIR + "2_opacity_0.1.png";
        WatermarkUtil.storeBytes(WatermarkUtil.buildBytes(result1), file1);
        assertFileExists(file1);

        WatermarkConfiguration config2 = new WatermarkConfiguration("透明度测试")
                .setOpacity(0.5f);
        assert config2.getOpacity() == 0.5f : "透明度0.5设置失败";
        BufferedImage result2 = WatermarkUtil.createWatermarkCanvas(400, 300, config2);
        assertImageDimensions(result2, 400, 300);
        String file2 = TEST_OUTPUT_DIR + "2_opacity_0.5.png";
        WatermarkUtil.storeBytes(WatermarkUtil.buildBytes(result2), file2);
        assertFileExists(file2);

        WatermarkConfiguration config3 = new WatermarkConfiguration("透明度测试")
                .setOpacity(1.0f);
        assert config3.getOpacity() == 1.0f : "透明度1.0设置失败";
        BufferedImage result3 = WatermarkUtil.createWatermarkCanvas(400, 300, config3);
        assertImageDimensions(result3, 400, 300);
        String file3 = TEST_OUTPUT_DIR + "2_opacity_1.0.png";
        WatermarkUtil.storeBytes(WatermarkUtil.buildBytes(result3), file3);
        assertFileExists(file3);

        WatermarkConfiguration configInvalidLow = new WatermarkConfiguration().setOpacity(-0.5f);
        assert configInvalidLow.getOpacity() == 0.0f : "透明度边界最小值验证失败";
        
        WatermarkConfiguration configInvalidHigh = new WatermarkConfiguration().setOpacity(2.0f);
        assert configInvalidHigh.getOpacity() == 1.0f : "透明度边界最大值验证失败";

        System.out.println("通过");
    }

    private static void testDensitySettings() throws IOException {
        System.out.print("测试密度(间距)设置... ");

        WatermarkConfiguration config1 = new WatermarkConfiguration("高密度")
                .setHorizontalSpacing(100)
                .setVerticalSpacing(80);
        assert config1.getHorizontalSpacing() == 100 : "水平间距100设置失败";
        assert config1.getVerticalSpacing() == 80 : "垂直间距80设置失败";
        BufferedImage result1 = WatermarkUtil.createWatermarkCanvas(800, 600, config1);
        assertImageDimensions(result1, 800, 600);
        assertImageHasContent(result1);
        String file1 = TEST_OUTPUT_DIR + "3_high_density.png";
        WatermarkUtil.storeBytes(WatermarkUtil.buildBytes(result1), file1);
        assertFileExists(file1);

        WatermarkConfiguration config2 = new WatermarkConfiguration("低密度")
                .setHorizontalSpacing(300)
                .setVerticalSpacing(200);
        assert config2.getHorizontalSpacing() == 300 : "水平间距300设置失败";
        assert config2.getVerticalSpacing() == 200 : "垂直间距200设置失败";
        BufferedImage result2 = WatermarkUtil.createWatermarkCanvas(800, 600, config2);
        assertImageDimensions(result2, 800, 600);
        assertImageHasContent(result2);
        String file2 = TEST_OUTPUT_DIR + "3_low_density.png";
        WatermarkUtil.storeBytes(WatermarkUtil.buildBytes(result2), file2);
        assertFileExists(file2);

        WatermarkConfiguration configInvalid = new WatermarkConfiguration()
                .setHorizontalSpacing(-10)
                .setVerticalSpacing(0);
        assert configInvalid.getHorizontalSpacing() == 1 : "水平间距边界验证失败";
        assert configInvalid.getVerticalSpacing() == 1 : "垂直间距边界验证失败";

        System.out.println("通过");
    }

    private static void testFontSettings() throws IOException {
        System.out.print("测试字体样式设置... ");

        WatermarkConfiguration config1 = new WatermarkConfiguration("楷体水印")
                .setFontFamily("楷体")
                .setFontSize(40)
                .setColor(Color.BLUE)
                .setBold(true);
        assert "楷体".equals(config1.getFontFamily()) : "字体设置失败";
        assert config1.getFontSize() == 40 : "字号40设置失败";
        assert Color.BLUE.equals(config1.getColor()) : "颜色设置失败";
        assert config1.isBold() == true : "加粗设置失败";
        BufferedImage result1 = WatermarkUtil.createWatermarkCanvas(800, 600, config1);
        assertImageDimensions(result1, 800, 600);
        assertImageHasContent(result1);
        String file1 = TEST_OUTPUT_DIR + "4_font_kaiti_blue_bold.png";
        WatermarkUtil.storeBytes(WatermarkUtil.buildBytes(result1), file1);
        assertFileExists(file1);

        WatermarkConfiguration config2 = new WatermarkConfiguration("黑体红字")
                .setFontFamily("黑体")
                .setFontSize(25)
                .setColor(Color.RED);
        assert "黑体".equals(config2.getFontFamily()) : "字体设置失败";
        assert config2.getFontSize() == 25 : "字号25设置失败";
        assert Color.RED.equals(config2.getColor()) : "颜色设置失败";
        BufferedImage result2 = WatermarkUtil.createWatermarkCanvas(800, 600, config2);
        assertImageDimensions(result2, 800, 600);
        assertImageHasContent(result2);
        String file2 = TEST_OUTPUT_DIR + "4_font_heiti_red.png";
        WatermarkUtil.storeBytes(WatermarkUtil.buildBytes(result2), file2);
        assertFileExists(file2);

        WatermarkConfiguration configInvalidSize = new WatermarkConfiguration().setFontSize(-5);
        assert configInvalidSize.getFontSize() == 1 : "字号边界验证失败";

        System.out.println("通过");
    }

    private static void testPositionSettings() throws IOException {
        System.out.print("测试位置设置... ");

        assert WatermarkPosition.values().length == 6 : "位置枚举数量不正确";
        
        for (WatermarkPosition position : WatermarkPosition.values()) {
            WatermarkConfiguration config = new WatermarkConfiguration(position.name())
                    .setPosition(position)
                    .setOpacity(0.8f)
                    .setFontSize(30)
                    .setRotation(0.0);
            assert config.getPosition() == position : "位置设置失败: " + position;
            BufferedImage result = WatermarkUtil.createWatermarkCanvas(400, 300, config);
            assertImageDimensions(result, 400, 300);
            assertImageHasContent(result);
            String filePath = TEST_OUTPUT_DIR + "5_position_" + position.name().toLowerCase() + ".png";
            WatermarkUtil.storeBytes(WatermarkUtil.buildBytes(result), filePath);
            assertFileExists(filePath);
        }

        System.out.println("通过");
    }

    private static void testPersistence() throws IOException {
        System.out.print("测试持久化功能... ");

        WatermarkConfiguration original = new WatermarkConfiguration("持久化测试")
                .setOpacity(0.4f)
                .setHorizontalSpacing(150)
                .setVerticalSpacing(120)
                .setFontFamily("黑体")
                .setFontSize(35)
                .setColor(Color.MAGENTA)
                .setBold(true)
                .setRotation(-15.0)
                .setPosition(WatermarkPosition.CENTER);

        String testConfigPath = TEST_OUTPUT_DIR + "test_watermark_config.properties";
        WatermarkPersistence.saveConfiguration(original, testConfigPath);

        WatermarkConfiguration loaded = WatermarkPersistence.loadConfiguration(testConfigPath);

        assert original.getText().equals(loaded.getText()) : "文本不匹配";
        assert original.getOpacity() == loaded.getOpacity() : "透明度不匹配";
        assert original.getHorizontalSpacing() == loaded.getHorizontalSpacing() : "水平间距不匹配";
        assert original.getVerticalSpacing() == loaded.getVerticalSpacing() : "垂直间距不匹配";
        assert original.getFontFamily().equals(loaded.getFontFamily()) : "字体不匹配";
        assert original.getFontSize() == loaded.getFontSize() : "字号不匹配";
        assert original.getColor().equals(loaded.getColor()) : "颜色不匹配";
        assert original.isBold().equals(loaded.isBold()) : "加粗不匹配";
        assert original.getRotation().equals(loaded.getRotation()) : "旋转不匹配";
        assert original.getPosition() == loaded.getPosition() : "位置不匹配";

        System.out.println("通过");
    }

    private static void testAddWatermarkToExistingImage() throws Exception {
        System.out.print("测试给已有图片添加水印... ");

        BufferedImage testOriginal = new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = testOriginal.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, 200, 200);
        g.dispose();
        
        WatermarkConfiguration config = new WatermarkConfiguration("测试水印")
                .setOpacity(0.5f)
                .setColor(Color.BLACK);
        BufferedImage result = WatermarkUtil.addWatermarkToImage(testOriginal, config);
        assertImageDimensions(result, 200, 200);
        assertWatermarkApplied(testOriginal, result);
        
        BufferedImage nullResult1 = WatermarkUtil.addWatermarkToImage(null, config);
        assert nullResult1 == null : "空图像应返回null";
        
        BufferedImage nullResult2 = WatermarkUtil.addWatermarkToImage(testOriginal, null);
        assert nullResult2 == testOriginal : "空配置应返回原图";

        String[] sampleImages = {
                "img/公章0.png",
                "img/私章0.png"
        };

        for (String imgPath : sampleImages) {
            File imgFile = new File(imgPath);
            if (imgFile.exists()) {
                BufferedImage originalImage = WatermarkUtil.loadImage(imgPath);
                assert originalImage != null : "无法加载测试图像: " + imgPath;
                BufferedImage watermarked = WatermarkUtil.addWatermarkToImage(originalImage, config);
                assert watermarked != null : "水印添加失败";
                assertImageDimensions(watermarked, originalImage.getWidth(), originalImage.getHeight());
                String fileName = new File(imgPath).getName();
                String outputPath = TEST_OUTPUT_DIR + "6_watermarked_" + fileName;
                WatermarkUtil.storeBytes(WatermarkUtil.buildBytes(watermarked), outputPath);
                assertFileExists(outputPath);
            }
        }

        System.out.println("通过");
    }
}
