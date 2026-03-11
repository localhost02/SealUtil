package cn.localhost01.seal.gui;

import cn.localhost01.seal.SealUtil;
import cn.localhost01.seal.configuration.SealCircle;
import cn.localhost01.seal.configuration.SealConfiguration;
import cn.localhost01.seal.configuration.SealFont;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class SealGUITest extends JFrame {

    private static final Color PRIMARY_COLOR = new Color(220, 53, 69);
    private static final Color SUCCESS_COLOR = new Color(40, 167, 69);
    private static final Color ERROR_COLOR = new Color(220, 53, 69);
    private static final Color BACKGROUND_COLOR = new Color(248, 249, 250);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(222, 226, 230);
    private static final Font TITLE_FONT = new Font("微软雅黑", Font.BOLD, 14);
    private static final Font NORMAL_FONT = new Font("微软雅黑", Font.PLAIN, 13);
    private static final Font MONO_FONT = new Font("Consolas", Font.PLAIN, 12);

    private JTextArea logArea;
    private JProgressBar progressBar;
    private JLabel statusLabel;
    private int totalTests = 0;
    private int passedTests = 0;
    private int failedTests = 0;

    public SealGUITest() {
        initializeFrame();
        createMainPanel();
    }

    private void initializeFrame() {
        setTitle("印章生成器 - 程序验证测试");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 600);
        setMinimumSize(new Dimension(600, 400));
        setLocationRelativeTo(null);
    }

    private void createMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(CARD_COLOR);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                "测试控制面板",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                TITLE_FONT,
                PRIMARY_COLOR
            ),
            new EmptyBorder(10, 10, 10, 10)
        ));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonPanel.setBackground(CARD_COLOR);

        JButton runAllBtn = createTestButton("运行全部测试", SUCCESS_COLOR);
        runAllBtn.addActionListener(e -> runAllTests());

        JButton runInputBtn = createTestButton("输入验证测试", PRIMARY_COLOR);
        runInputBtn.addActionListener(e -> testInputValidation());

        JButton runOfficialBtn = createTestButton("公章生成测试", PRIMARY_COLOR);
        runOfficialBtn.addActionListener(e -> testOfficialSeal());

        JButton runPersonalBtn = createTestButton("私章生成测试", PRIMARY_COLOR);
        runPersonalBtn.addActionListener(e -> testPersonalSeal());

        JButton runEdgeBtn = createTestButton("边界条件测试", PRIMARY_COLOR);
        runEdgeBtn.addActionListener(e -> testEdgeCases());

        JButton clearBtn = createTestButton("清空日志", Color.GRAY);
        clearBtn.addActionListener(e -> clearLog());

        buttonPanel.add(runAllBtn);
        buttonPanel.add(runInputBtn);
        buttonPanel.add(runOfficialBtn);
        buttonPanel.add(runPersonalBtn);
        buttonPanel.add(runEdgeBtn);
        buttonPanel.add(clearBtn);

        headerPanel.add(buttonPanel, BorderLayout.CENTER);

        progressBar = new JProgressBar();
        progressBar.setStringPainted(true);
        progressBar.setFont(NORMAL_FONT);
        progressBar.setVisible(false);
        headerPanel.add(progressBar, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBackground(CARD_COLOR);
        logPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                "测试日志",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                TITLE_FONT,
                PRIMARY_COLOR
            ),
            new EmptyBorder(10, 10, 10, 10)
        ));

        logArea = new JTextArea();
        logArea.setFont(MONO_FONT);
        logArea.setEditable(false);
        logArea.setBackground(new Color(30, 30, 30));
        logArea.setForeground(new Color(200, 200, 200));
        logArea.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBorder(null);
        logPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(logPanel, BorderLayout.CENTER);

        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(CARD_COLOR);
        statusPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR));
        statusPanel.setPreferredSize(new Dimension(0, 30));

        statusLabel = new JLabel(" 就绪 - 点击按钮开始测试");
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(108, 117, 125));
        statusPanel.add(statusLabel, BorderLayout.WEST);

        mainPanel.add(statusPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private JButton createTestButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(NORMAL_FONT);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 15, 8, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void log(String message) {
        String timestamp = new SimpleDateFormat("HH:mm:ss").format(new Date());
        logArea.append("[" + timestamp + "] " + message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void logSuccess(String message) {
        log("✓ " + message);
    }

    private void logError(String message) {
        log("✗ " + message);
    }

    private void logSeparator() {
        log("────────────────────────────────────────────────────────────────");
    }

    private void clearLog() {
        logArea.setText("");
        totalTests = 0;
        passedTests = 0;
        failedTests = 0;
        statusLabel.setText(" 日志已清空");
    }

    private void runAllTests() {
        new Thread(() -> {
            setControlsEnabled(false);
            progressBar.setVisible(true);
            progressBar.setValue(0);
            progressBar.setMaximum(100);

            totalTests = 0;
            passedTests = 0;
            failedTests = 0;

            logSeparator();
            log("开始运行全部测试...");
            logSeparator();

            progressBar.setValue(10);
            testInputValidation();
            progressBar.setValue(30);
            testOfficialSeal();
            progressBar.setValue(60);
            testPersonalSeal();
            progressBar.setValue(80);
            testEdgeCases();
            progressBar.setValue(100);

            logSeparator();
            log("全部测试完成！");
            log(String.format("总计: %d | 通过: %d | 失败: %d", totalTests, passedTests, failedTests));
            logSeparator();

            statusLabel.setText(String.format(" 测试完成 - 总计: %d | 通过: %d | 失败: %d", totalTests, passedTests, failedTests));
            progressBar.setVisible(false);
            setControlsEnabled(true);

            showTestResultDialog();
        }).start();
    }

    private void setControlsEnabled(boolean enabled) {
        for (Component comp : getContentPane().getComponents()) {
            if (comp instanceof JPanel) {
                setPanelControlsEnabled((JPanel) comp, enabled);
            }
        }
    }

    private void setPanelControlsEnabled(JPanel panel, boolean enabled) {
        for (Component comp : panel.getComponents()) {
            if (comp instanceof JButton) {
                comp.setEnabled(enabled);
            } else if (comp instanceof JPanel) {
                setPanelControlsEnabled((JPanel) comp, enabled);
            }
        }
    }

    private void testInputValidation() {
        logSeparator();
        log("【输入验证测试】");
        logSeparator();

        testInputNotEmpty();
        testInputLength();
        testInputRange();
        testCircleValidation();
        testPersonNameValidation();
    }

    private void testInputNotEmpty() {
        log("测试: 非空验证");

        InputValidator validator = new InputValidator();
        validator.validateNotEmpty("", "测试字段");
        totalTests++;
        if (validator.hasErrors()) {
            passedTests++;
            logSuccess("空字符串验证通过");
        } else {
            failedTests++;
            logError("空字符串验证失败");
        }

        validator.clear();
        validator.validateNotEmpty("测试内容", "测试字段");
        totalTests++;
        if (!validator.hasErrors()) {
            passedTests++;
            logSuccess("非空字符串验证通过");
        } else {
            failedTests++;
            logError("非空字符串验证失败");
        }
    }

    private void testInputLength() {
        log("测试: 长度验证");

        InputValidator validator = new InputValidator();
        validator.validateLength("测试", 1, 10, "测试字段");
        totalTests++;
        if (!validator.hasErrors()) {
            passedTests++;
            logSuccess("正常长度验证通过");
        } else {
            failedTests++;
            logError("正常长度验证失败");
        }

        validator.clear();
        validator.validateLength("这是一个很长的测试字符串", 1, 5, "测试字段");
        totalTests++;
        if (validator.hasErrors()) {
            passedTests++;
            logSuccess("超长字符串验证通过");
        } else {
            failedTests++;
            logError("超长字符串验证失败");
        }
    }

    private void testInputRange() {
        log("测试: 范围验证");

        InputValidator validator = new InputValidator();
        validator.validateRange(50, 1, 100, "测试字段");
        totalTests++;
        if (!validator.hasErrors()) {
            passedTests++;
            logSuccess("范围内数值验证通过");
        } else {
            failedTests++;
            logError("范围内数值验证失败");
        }

        validator.clear();
        validator.validateRange(150, 1, 100, "测试字段");
        totalTests++;
        if (validator.hasErrors()) {
            passedTests++;
            logSuccess("超范围数值验证通过");
        } else {
            failedTests++;
            logError("超范围数值验证失败");
        }
    }

    private void testCircleValidation() {
        log("测试: 圆形参数验证");

        InputValidator validator = new InputValidator();
        validator.validateCircleParams(3, 140, 100, "测试圆");
        totalTests++;
        if (!validator.hasErrors()) {
            passedTests++;
            logSuccess("正常圆形参数验证通过");
        } else {
            failedTests++;
            logError("正常圆形参数验证失败");
        }

        validator.clear();
        validator.validateCircleRelation(140, 100, 135, 95, "外圆", "内圆");
        totalTests++;
        if (!validator.hasErrors()) {
            passedTests++;
            logSuccess("圆形关系验证通过");
        } else {
            failedTests++;
            logError("圆形关系验证失败");
        }

        validator.clear();
        validator.validateCircleRelation(100, 100, 150, 100, "外圆", "内圆");
        totalTests++;
        if (validator.hasErrors()) {
            passedTests++;
            logSuccess("错误圆形关系验证通过（正确检测到错误）");
        } else {
            failedTests++;
            logError("错误圆形关系验证失败");
        }
    }

    private void testPersonNameValidation() {
        log("测试: 姓名验证");

        InputValidator validator = new InputValidator();

        validator.validatePersonName("张三");
        totalTests++;
        if (!validator.hasErrors()) {
            passedTests++;
            logSuccess("正常姓名验证通过");
        } else {
            failedTests++;
            logError("正常姓名验证失败");
        }

        validator.clear();
        validator.validatePersonName("张");
        totalTests++;
        if (validator.hasErrors()) {
            passedTests++;
            logSuccess("单字姓名验证通过（正确检测到错误）");
        } else {
            failedTests++;
            logError("单字姓名验证失败");
        }

        validator.clear();
        validator.validatePersonName("张三李四王五");
        totalTests++;
        if (validator.hasErrors()) {
            passedTests++;
            logSuccess("超长姓名验证通过（正确检测到错误）");
        } else {
            failedTests++;
            logError("超长姓名验证失败");
        }
    }

    private void testOfficialSeal() {
        logSeparator();
        log("【公章生成测试】");
        logSeparator();

        testOfficialSealBasic();
        testOfficialSealWithAllFonts();
        testOfficialSealOval();
    }

    private void testOfficialSealBasic() {
        log("测试: 基本公章生成");

        try {
            SealConfiguration config = createBasicOfficialSealConfig();
            BufferedImage image = SealUtil.buildSeal(config);

            totalTests++;
            if (image != null && image.getWidth() == 300) {
                passedTests++;
                logSuccess("基本公章生成成功 (尺寸: " + image.getWidth() + "x" + image.getHeight() + ")");
            } else {
                failedTests++;
                logError("基本公章生成失败");
            }
        } catch (Exception e) {
            failedTests++;
            totalTests++;
            logError("基本公章生成异常: " + e.getMessage());
        }
    }

    private void testOfficialSealWithAllFonts() {
        log("测试: 不同字体公章生成");

        String[] fontNames = {"宋体", "楷体", "黑体", "仿宋"};
        for (String fontName : fontNames) {
            try {
                SealConfiguration config = createBasicOfficialSealConfig();
                config.getMainFont().setFontFamily(fontName);
                BufferedImage image = SealUtil.buildSeal(config);

                totalTests++;
                if (image != null) {
                    passedTests++;
                    logSuccess("字体 '" + fontName + "' 公章生成成功");
                } else {
                    failedTests++;
                    logError("字体 '" + fontName + "' 公章生成失败");
                }
            } catch (Exception e) {
                failedTests++;
                totalTests++;
                logError("字体 '" + fontName + "' 公章生成异常: " + e.getMessage());
            }
        }
    }

    private void testOfficialSealOval() {
        log("测试: 椭圆形公章生成");

        try {
            SealConfiguration config = createBasicOfficialSealConfig();
            config.setBorderCircle(new SealCircle(3, 140, 100));
            config.setBorderInnerCircle(new SealCircle(1, 135, 95));
            config.setInnerCircle(new SealCircle(2, 85, 45));

            BufferedImage image = SealUtil.buildSeal(config);

            totalTests++;
            if (image != null) {
                passedTests++;
                logSuccess("椭圆形公章生成成功");
            } else {
                failedTests++;
                logError("椭圆形公章生成失败");
            }
        } catch (Exception e) {
            failedTests++;
            totalTests++;
            logError("椭圆形公章生成异常: " + e.getMessage());
        }
    }

    private void testPersonalSeal() {
        logSeparator();
        log("【私章生成测试】");
        logSeparator();

        testPersonalSealTwoChars();
        testPersonalSealThreeChars();
        testPersonalSealFourChars();
    }

    private void testPersonalSealTwoChars() {
        log("测试: 两字私章生成");

        try {
            SealFont font = new SealFont();
            font.setFontText("张三");
            font.setFontSize(120);
            font.setBold(true);

            BufferedImage image = SealUtil.buildPersonSeal(300, 16, font, "印");

            totalTests++;
            if (image != null) {
                passedTests++;
                logSuccess("两字私章生成成功");
            } else {
                failedTests++;
                logError("两字私章生成失败");
            }
        } catch (Exception e) {
            failedTests++;
            totalTests++;
            logError("两字私章生成异常: " + e.getMessage());
        }
    }

    private void testPersonalSealThreeChars() {
        log("测试: 三字私章生成");

        try {
            SealFont font = new SealFont();
            font.setFontText("诸葛亮");
            font.setFontSize(100);
            font.setBold(true);

            BufferedImage image = SealUtil.buildPersonSeal(300, 16, font, null);

            totalTests++;
            if (image != null) {
                passedTests++;
                logSuccess("三字私章生成成功");
            } else {
                failedTests++;
                logError("三字私章生成失败");
            }
        } catch (Exception e) {
            failedTests++;
            totalTests++;
            logError("三字私章生成异常: " + e.getMessage());
        }
    }

    private void testPersonalSealFourChars() {
        log("测试: 四字私章生成");

        try {
            SealFont font = new SealFont();
            font.setFontText("诸葛孔明");
            font.setFontSize(80);
            font.setBold(true);

            BufferedImage image = SealUtil.buildPersonSeal(300, 16, font, null);

            totalTests++;
            if (image != null) {
                passedTests++;
                logSuccess("四字私章生成成功");
            } else {
                failedTests++;
                logError("四字私章生成失败");
            }
        } catch (Exception e) {
            failedTests++;
            totalTests++;
            logError("四字私章生成异常: " + e.getMessage());
        }
    }

    private void testEdgeCases() {
        logSeparator();
        log("【边界条件测试】");
        logSeparator();

        testMinimumImageSize();
        testMaximumImageSize();
        testEmptyMainText();
        testInvalidPersonName();
    }

    private void testMinimumImageSize() {
        log("测试: 最小图片尺寸");

        try {
            SealConfiguration config = createBasicOfficialSealConfig();
            config.setImageSize(100);
            config.setBorderCircle(new SealCircle(1, 40, 40));
            config.setBorderInnerCircle(new SealCircle(1, 35, 35));
            config.setInnerCircle(new SealCircle(1, 25, 25));
            config.getMainFont().setFontSize(10);
            config.getViceFont().setFontSize(10);
            config.getCenterFont().setFontSize(10);

            BufferedImage image = SealUtil.buildSeal(config);

            totalTests++;
            if (image != null && image.getWidth() == 100) {
                passedTests++;
                logSuccess("最小尺寸公章生成成功");
            } else {
                failedTests++;
                logError("最小尺寸公章生成失败");
            }
        } catch (Exception e) {
            failedTests++;
            totalTests++;
            logError("最小尺寸公章生成异常: " + e.getMessage());
        }
    }

    private void testMaximumImageSize() {
        log("测试: 最大图片尺寸");

        try {
            SealConfiguration config = createBasicOfficialSealConfig();
            config.setImageSize(800);
            config.setBorderCircle(new SealCircle(5, 380, 380));
            config.setBorderInnerCircle(new SealCircle(3, 370, 370));
            config.setInnerCircle(new SealCircle(2, 280, 280));
            config.getMainFont().setFontSize(50);
            config.getViceFont().setFontSize(40);
            config.getCenterFont().setFontSize(50);

            BufferedImage image = SealUtil.buildSeal(config);

            totalTests++;
            if (image != null && image.getWidth() == 800) {
                passedTests++;
                logSuccess("最大尺寸公章生成成功");
            } else {
                failedTests++;
                logError("最大尺寸公章生成失败");
            }
        } catch (Exception e) {
            failedTests++;
            totalTests++;
            logError("最大尺寸公章生成异常: " + e.getMessage());
        }
    }

    private void testEmptyMainText() {
        log("测试: 空主文字处理");

        try {
            SealConfiguration config = createBasicOfficialSealConfig();
            config.getMainFont().setFontText("");

            BufferedImage image = SealUtil.buildSeal(config);

            totalTests++;
            if (image != null) {
                passedTests++;
                logSuccess("空主文字处理成功（生成空文字印章）");
            } else {
                failedTests++;
                logError("空主文字处理失败");
            }
        } catch (Exception e) {
            passedTests++;
            totalTests++;
            logSuccess("空主文字正确抛出异常: " + e.getMessage());
        }
    }

    private void testInvalidPersonName() {
        log("测试: 无效姓名处理");

        try {
            SealFont font = new SealFont();
            font.setFontText("张三李四王五六");
            font.setFontSize(80);
            font.setBold(true);

            BufferedImage image = SealUtil.buildPersonSeal(300, 16, font, null);

            totalTests++;
            if (image == null) {
                passedTests++;
                logSuccess("无效姓名正确处理（返回空）");
            } else {
                failedTests++;
                logError("无效姓名处理失败（应该返回空）");
            }
        } catch (Exception e) {
            passedTests++;
            totalTests++;
            logSuccess("无效姓名正确抛出异常: " + e.getMessage());
        }
    }

    private SealConfiguration createBasicOfficialSealConfig() {
        SealConfiguration config = new SealConfiguration();

        SealFont mainFont = new SealFont();
        mainFont.setFontText("测试印章专用章");
        mainFont.setFontFamily("宋体");
        mainFont.setFontSize(25);
        mainFont.setFontSpace(12.0);
        mainFont.setMarginSize(10);
        mainFont.setBold(true);
        config.setMainFont(mainFont);

        SealFont viceFont = new SealFont();
        viceFont.setFontText("测试认证");
        viceFont.setFontFamily("宋体");
        viceFont.setFontSize(22);
        viceFont.setFontSpace(12.0);
        viceFont.setMarginSize(5);
        viceFont.setBold(true);
        config.setViceFont(viceFont);

        SealFont centerFont = new SealFont();
        centerFont.setFontText("测试");
        centerFont.setFontFamily("宋体");
        centerFont.setFontSize(25);
        centerFont.setBold(true);
        config.setCenterFont(centerFont);

        config.setImageSize(300);
        config.setBackgroudColor(Color.RED);
        config.setBorderCircle(new SealCircle(3, 140, 140));
        config.setBorderInnerCircle(new SealCircle(1, 135, 135));
        config.setInnerCircle(new SealCircle(2, 105, 105));

        return config;
    }

    private void showTestResultDialog() {
        String message;
        int messageType;

        if (failedTests == 0) {
            message = String.format("所有测试通过！\n\n总计: %d\n通过: %d\n失败: %d", totalTests, passedTests, failedTests);
            messageType = JOptionPane.INFORMATION_MESSAGE;
        } else {
            message = String.format("部分测试失败！\n\n总计: %d\n通过: %d\n失败: %d", totalTests, passedTests, failedTests);
            messageType = JOptionPane.WARNING_MESSAGE;
        }

        JOptionPane.showMessageDialog(this, message, "测试结果", messageType);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            SealGUITest testFrame = new SealGUITest();
            testFrame.setVisible(true);
        });
    }
}
