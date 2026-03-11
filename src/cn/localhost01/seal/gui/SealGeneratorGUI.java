package cn.localhost01.seal.gui;

import cn.localhost01.seal.SealUtil;
import cn.localhost01.seal.configuration.SealCircle;
import cn.localhost01.seal.configuration.SealConfiguration;
import cn.localhost01.seal.configuration.SealFont;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class SealGeneratorGUI extends JFrame {

    private static final Color PRIMARY_COLOR = new Color(220, 53, 69);
    private static final Color BACKGROUND_COLOR = new Color(248, 249, 250);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(222, 226, 230);
    private static final Font TITLE_FONT = new Font("微软雅黑", Font.BOLD, 14);
    private static final Font NORMAL_FONT = new Font("微软雅黑", Font.PLAIN, 13);

    private JTabbedPane tabbedPane;
    private JLabel previewLabel;
    private JLabel statusLabel;
    private BufferedImage currentSealImage;

    private JTextField mainFontText;
    private JComboBox<String> mainFontFamily;
    private JSpinner mainFontSize;
    private JSpinner mainFontSpace;
    private JSpinner mainMarginSize;
    private JCheckBox mainFontBold;

    private JTextField viceFontText;
    private JComboBox<String> viceFontFamily;
    private JSpinner viceFontSize;
    private JSpinner viceFontSpace;
    private JSpinner viceMarginSize;
    private JCheckBox viceFontBold;

    private JTextField centerFontText;
    private JComboBox<String> centerFontFamily;
    private JSpinner centerFontSize;
    private JCheckBox centerFontBold;

    private JSpinner imageSize;
    private JButton colorButton;
    private Color selectedColor = Color.RED;

    private JSpinner borderLineSize;
    private JSpinner borderWidth;
    private JSpinner borderHeight;
    private JSpinner innerLineSize;
    private JSpinner innerWidth;
    private JSpinner innerHeight;
    private JSpinner borderInnerLineSize;
    private JSpinner borderInnerWidth;
    private JSpinner borderInnerHeight;

    private JTextField personNameText;
    private JComboBox<String> personFontFamily;
    private JSpinner personFontSize;
    private JCheckBox personFontBold;
    private JTextField addStringText;
    private JSpinner personImageSize;
    private JSpinner personLineSize;

    public SealGeneratorGUI() {
        initializeFrame();
        createMenuBar();
        createMainPanel();
        setupEventListeners();
    }

    private void initializeFrame() {
        setTitle("印章生成器 - Seal Generator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setMinimumSize(new Dimension(1000, 700));
        setLocationRelativeTo(null);
        setIconImage(createIconImage());
    }

    private BufferedImage createIconImage() {
        BufferedImage icon = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = icon.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(PRIMARY_COLOR);
        g2d.fillOval(2, 2, 28, 28);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("宋体", Font.BOLD, 14));
        g2d.drawString("印", 8, 22);
        g2d.dispose();
        return icon;
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(CARD_COLOR);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));

        JMenu fileMenu = new JMenu("文件");
        fileMenu.setFont(NORMAL_FONT);
        JMenuItem newItem = new JMenuItem("新建配置");
        newItem.setFont(NORMAL_FONT);
        newItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        newItem.addActionListener(e -> resetConfiguration());
        
        JMenuItem saveItem = new JMenuItem("保存图片");
        saveItem.setFont(NORMAL_FONT);
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        saveItem.addActionListener(e -> saveSealImage());
        
        JMenuItem exitItem = new JMenuItem("退出");
        exitItem.setFont(NORMAL_FONT);
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(newItem);
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu testMenu = new JMenu("测试");
        testMenu.setFont(NORMAL_FONT);
        JMenuItem runTestItem = new JMenuItem("运行程序验证测试");
        runTestItem.setFont(NORMAL_FONT);
        runTestItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_T, InputEvent.CTRL_DOWN_MASK));
        runTestItem.addActionListener(e -> openTestWindow());
        testMenu.add(runTestItem);

        JMenu helpMenu = new JMenu("帮助");
        helpMenu.setFont(NORMAL_FONT);
        JMenuItem aboutItem = new JMenuItem("关于");
        aboutItem.setFont(NORMAL_FONT);
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(testMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
    }

    private void openTestWindow() {
        SealGUITest testFrame = new SealGUITest();
        testFrame.setVisible(true);
    }

    private void createMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(BACKGROUND_COLOR);

        JPanel toolbarPanel = createToolbar();
        mainPanel.add(toolbarPanel, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(450);
        splitPane.setDividerSize(8);
        splitPane.setBackground(BACKGROUND_COLOR);
        splitPane.setBorder(null);

        JPanel configPanel = createConfigPanel();
        JScrollPane configScroll = new JScrollPane(configPanel);
        configScroll.setBorder(null);
        configScroll.getVerticalScrollBar().setUnitIncrement(16);
        configScroll.setBackground(BACKGROUND_COLOR);
        splitPane.setLeftComponent(configScroll);

        JPanel previewPanel = createPreviewPanel();
        splitPane.setRightComponent(previewPanel);

        mainPanel.add(splitPane, BorderLayout.CENTER);

        JPanel statusPanel = createStatusPanel();
        mainPanel.add(statusPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        toolbar.setBackground(CARD_COLOR);
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));

        JButton generateBtn = createToolbarButton("生成印章", "生成并预览印章");
        generateBtn.addActionListener(e -> generateSeal());

        JButton saveBtn = createToolbarButton("保存图片", "保存印章为PNG图片");
        saveBtn.addActionListener(e -> saveSealImage());

        JButton resetBtn = createToolbarButton("重置配置", "重置所有配置为默认值");
        resetBtn.addActionListener(e -> resetConfiguration());

        toolbar.add(generateBtn);
        toolbar.add(Box.createHorizontalStrut(5));
        toolbar.add(saveBtn);
        toolbar.add(Box.createHorizontalStrut(5));
        toolbar.add(resetBtn);

        return toolbar;
    }

    private JButton createToolbarButton(String text, String tooltip) {
        JButton button = new JButton(text);
        button.setFont(NORMAL_FONT);
        button.setToolTipText(tooltip);
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 20, 8, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(PRIMARY_COLOR.darker());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(PRIMARY_COLOR);
            }
        });
        
        return button;
    }

    private JPanel createConfigPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(TITLE_FONT);
        tabbedPane.setBackground(CARD_COLOR);
        tabbedPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1, true));

        JPanel officialSealPanel = createOfficialSealPanel();
        tabbedPane.addTab("公章配置", officialSealPanel);

        JPanel personalSealPanel = createPersonalSealPanel();
        tabbedPane.addTab("私章配置", personalSealPanel);

        panel.add(tabbedPane);
        return panel;
    }

    private JPanel createOfficialSealPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        panel.add(createMainFontPanel());
        panel.add(Box.createVerticalStrut(10));
        panel.add(createViceFontPanel());
        panel.add(Box.createVerticalStrut(10));
        panel.add(createCenterFontPanel());
        panel.add(Box.createVerticalStrut(10));
        panel.add(createCirclePanel());
        panel.add(Box.createVerticalStrut(10));
        panel.add(createStylePanel());

        return panel;
    }

    private JPanel createSectionPanel(String title) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                title,
                TitledBorder.LEFT,
                TitledBorder.TOP,
                TITLE_FONT,
                PRIMARY_COLOR
            ),
            new EmptyBorder(10, 10, 10, 10)
        ));
        return panel;
    }

    private JPanel createMainFontPanel() {
        JPanel panel = createSectionPanel("主文字设置（弧形上方）");
        
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(CARD_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        content.add(createLabel("文字内容:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        mainFontText = new JTextField("欢乐无敌制图网淘宝店专用章", 25);
        mainFontText.setFont(NORMAL_FONT);
        content.add(mainFontText, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        content.add(createLabel("字体:"), gbc);
        gbc.gridx = 1;
        mainFontFamily = createFontComboBox();
        content.add(mainFontFamily, gbc);

        gbc.gridx = 2;
        content.add(createLabel("大小:"), gbc);
        gbc.gridx = 3;
        mainFontSize = new JSpinner(new SpinnerNumberModel(25, 10, 60, 1));
        mainFontSize.setFont(NORMAL_FONT);
        content.add(mainFontSize, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        content.add(createLabel("字距:"), gbc);
        gbc.gridx = 1;
        mainFontSpace = new JSpinner(new SpinnerNumberModel(12.0, 0.0, 50.0, 1.0));
        mainFontSpace.setFont(NORMAL_FONT);
        content.add(mainFontSpace, gbc);

        gbc.gridx = 2;
        content.add(createLabel("边距:"), gbc);
        gbc.gridx = 3;
        mainMarginSize = new JSpinner(new SpinnerNumberModel(10, 0, 50, 1));
        mainMarginSize.setFont(NORMAL_FONT);
        content.add(mainMarginSize, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        mainFontBold = new JCheckBox("加粗", true);
        mainFontBold.setFont(NORMAL_FONT);
        mainFontBold.setBackground(CARD_COLOR);
        content.add(mainFontBold, gbc);

        panel.add(content);
        return panel;
    }

    private JPanel createViceFontPanel() {
        JPanel panel = createSectionPanel("副文字设置（弧形下方）");
        
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(CARD_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        content.add(createLabel("文字内容:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        viceFontText = new JTextField("正版认证", 25);
        viceFontText.setFont(NORMAL_FONT);
        content.add(viceFontText, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        content.add(createLabel("字体:"), gbc);
        gbc.gridx = 1;
        viceFontFamily = createFontComboBox();
        content.add(viceFontFamily, gbc);

        gbc.gridx = 2;
        content.add(createLabel("大小:"), gbc);
        gbc.gridx = 3;
        viceFontSize = new JSpinner(new SpinnerNumberModel(22, 10, 60, 1));
        viceFontSize.setFont(NORMAL_FONT);
        content.add(viceFontSize, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        content.add(createLabel("字距:"), gbc);
        gbc.gridx = 1;
        viceFontSpace = new JSpinner(new SpinnerNumberModel(12.0, 0.0, 50.0, 1.0));
        viceFontSpace.setFont(NORMAL_FONT);
        content.add(viceFontSpace, gbc);

        gbc.gridx = 2;
        content.add(createLabel("边距:"), gbc);
        gbc.gridx = 3;
        viceMarginSize = new JSpinner(new SpinnerNumberModel(5, 0, 50, 1));
        viceMarginSize.setFont(NORMAL_FONT);
        content.add(viceMarginSize, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        viceFontBold = new JCheckBox("加粗", true);
        viceFontBold.setFont(NORMAL_FONT);
        viceFontBold.setBackground(CARD_COLOR);
        content.add(viceFontBold, gbc);

        panel.add(content);
        return panel;
    }

    private JPanel createCenterFontPanel() {
        JPanel panel = createSectionPanel("中心文字设置");
        
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(CARD_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        content.add(createLabel("文字内容:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        centerFontText = new JTextField("发货专用", 25);
        centerFontText.setFont(NORMAL_FONT);
        content.add(centerFontText, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        content.add(createLabel("字体:"), gbc);
        gbc.gridx = 1;
        centerFontFamily = createFontComboBox();
        content.add(centerFontFamily, gbc);

        gbc.gridx = 2;
        content.add(createLabel("大小:"), gbc);
        gbc.gridx = 3;
        centerFontSize = new JSpinner(new SpinnerNumberModel(25, 10, 100, 1));
        centerFontSize.setFont(NORMAL_FONT);
        content.add(centerFontSize, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        centerFontBold = new JCheckBox("加粗", true);
        centerFontBold.setFont(NORMAL_FONT);
        centerFontBold.setBackground(CARD_COLOR);
        content.add(centerFontBold, gbc);

        panel.add(content);
        return panel;
    }

    private JPanel createCirclePanel() {
        JPanel panel = createSectionPanel("边框设置");
        
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(CARD_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        content.add(createLabel("外边框线宽:"), gbc);
        gbc.gridx = 1;
        borderLineSize = new JSpinner(new SpinnerNumberModel(3, 1, 20, 1));
        borderLineSize.setFont(NORMAL_FONT);
        content.add(borderLineSize, gbc);

        gbc.gridx = 2;
        content.add(createLabel("宽度:"), gbc);
        gbc.gridx = 3;
        borderWidth = new JSpinner(new SpinnerNumberModel(140, 50, 200, 1));
        borderWidth.setFont(NORMAL_FONT);
        content.add(borderWidth, gbc);

        gbc.gridx = 4;
        content.add(createLabel("高度:"), gbc);
        gbc.gridx = 5;
        borderHeight = new JSpinner(new SpinnerNumberModel(100, 50, 200, 1));
        borderHeight.setFont(NORMAL_FONT);
        content.add(borderHeight, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        content.add(createLabel("内边框线宽:"), gbc);
        gbc.gridx = 1;
        borderInnerLineSize = new JSpinner(new SpinnerNumberModel(1, 0, 20, 1));
        borderInnerLineSize.setFont(NORMAL_FONT);
        content.add(borderInnerLineSize, gbc);

        gbc.gridx = 2;
        content.add(createLabel("宽度:"), gbc);
        gbc.gridx = 3;
        borderInnerWidth = new JSpinner(new SpinnerNumberModel(135, 50, 200, 1));
        borderInnerWidth.setFont(NORMAL_FONT);
        content.add(borderInnerWidth, gbc);

        gbc.gridx = 4;
        content.add(createLabel("高度:"), gbc);
        gbc.gridx = 5;
        borderInnerHeight = new JSpinner(new SpinnerNumberModel(95, 50, 200, 1));
        borderInnerHeight.setFont(NORMAL_FONT);
        content.add(borderInnerHeight, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        content.add(createLabel("内环线宽:"), gbc);
        gbc.gridx = 1;
        innerLineSize = new JSpinner(new SpinnerNumberModel(2, 0, 20, 1));
        innerLineSize.setFont(NORMAL_FONT);
        content.add(innerLineSize, gbc);

        gbc.gridx = 2;
        content.add(createLabel("宽度:"), gbc);
        gbc.gridx = 3;
        innerWidth = new JSpinner(new SpinnerNumberModel(85, 20, 180, 1));
        innerWidth.setFont(NORMAL_FONT);
        content.add(innerWidth, gbc);

        gbc.gridx = 4;
        content.add(createLabel("高度:"), gbc);
        gbc.gridx = 5;
        innerHeight = new JSpinner(new SpinnerNumberModel(45, 20, 180, 1));
        innerHeight.setFont(NORMAL_FONT);
        content.add(innerHeight, gbc);

        panel.add(content);
        return panel;
    }

    private JPanel createStylePanel() {
        JPanel panel = createSectionPanel("样式设置");
        
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(CARD_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        content.add(createLabel("图片尺寸:"), gbc);
        gbc.gridx = 1;
        imageSize = new JSpinner(new SpinnerNumberModel(300, 100, 800, 10));
        imageSize.setFont(NORMAL_FONT);
        content.add(imageSize, gbc);

        gbc.gridx = 2;
        content.add(createLabel("印章颜色:"), gbc);
        gbc.gridx = 3;
        colorButton = new JButton();
        colorButton.setPreferredSize(new Dimension(60, 30));
        colorButton.setBackground(selectedColor);
        colorButton.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        colorButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        colorButton.addActionListener(e -> chooseColor());
        content.add(colorButton, gbc);

        panel.add(content);
        return panel;
    }

    private JPanel createPersonalSealPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel namePanel = createSectionPanel("姓名设置");
        JPanel nameContent = new JPanel(new GridBagLayout());
        nameContent.setBackground(CARD_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        nameContent.add(createLabel("姓名:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        personNameText = new JTextField("诸葛孔明", 25);
        personNameText.setFont(NORMAL_FONT);
        nameContent.add(personNameText, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        nameContent.add(createLabel("字体:"), gbc);
        gbc.gridx = 1;
        personFontFamily = createFontComboBox();
        nameContent.add(personFontFamily, gbc);

        gbc.gridx = 2;
        nameContent.add(createLabel("大小:"), gbc);
        gbc.gridx = 3;
        personFontSize = new JSpinner(new SpinnerNumberModel(120, 20, 200, 5));
        personFontSize.setFont(NORMAL_FONT);
        nameContent.add(personFontSize, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        personFontBold = new JCheckBox("加粗", true);
        personFontBold.setFont(NORMAL_FONT);
        personFontBold.setBackground(CARD_COLOR);
        nameContent.add(personFontBold, gbc);

        namePanel.add(nameContent);

        JPanel stylePanel = createSectionPanel("样式设置");
        JPanel styleContent = new JPanel(new GridBagLayout());
        styleContent.setBackground(CARD_COLOR);
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        styleContent.add(createLabel("图片尺寸:"), gbc);
        gbc.gridx = 1;
        personImageSize = new JSpinner(new SpinnerNumberModel(300, 100, 600, 10));
        personImageSize.setFont(NORMAL_FONT);
        styleContent.add(personImageSize, gbc);

        gbc.gridx = 2;
        styleContent.add(createLabel("边框宽度:"), gbc);
        gbc.gridx = 3;
        personLineSize = new JSpinner(new SpinnerNumberModel(16, 1, 30, 1));
        personLineSize.setFont(NORMAL_FONT);
        styleContent.add(personLineSize, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        styleContent.add(createLabel("追加字符:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        addStringText = new JTextField("印", 10);
        addStringText.setFont(NORMAL_FONT);
        styleContent.add(addStringText, gbc);

        stylePanel.add(styleContent);

        panel.add(namePanel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(stylePanel);

        return panel;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(NORMAL_FONT);
        return label;
    }

    private JComboBox<String> createFontComboBox() {
        String[] fonts = SealFont.getSupportFontNames();
        JComboBox<String> comboBox = new JComboBox<>(fonts);
        comboBox.setFont(NORMAL_FONT);
        comboBox.setSelectedItem("宋体");
        return comboBox;
    }

    private JPanel createPreviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                "预览区域",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                TITLE_FONT,
                PRIMARY_COLOR
            ),
            new EmptyBorder(10, 10, 10, 10)
        ));

        previewLabel = new JLabel();
        previewLabel.setHorizontalAlignment(JLabel.CENTER);
        previewLabel.setVerticalAlignment(JLabel.CENTER);
        previewLabel.setBackground(new Color(245, 245, 245));
        previewLabel.setOpaque(true);
        previewLabel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1, true));
        previewLabel.setText("<html><div style='text-align:center;color:#999;font-size:16px;'>点击\"生成印章\"按钮<br>预览印章效果</div></html>");

        JScrollPane scrollPane = new JScrollPane(previewLabel);
        scrollPane.setBorder(null);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        controlPanel.setBackground(CARD_COLOR);

        JButton zoomInBtn = new JButton("放大");
        zoomInBtn.setFont(NORMAL_FONT);
        zoomInBtn.addActionListener(e -> zoomPreview(1.2));

        JButton zoomOutBtn = new JButton("缩小");
        zoomOutBtn.setFont(NORMAL_FONT);
        zoomOutBtn.addActionListener(e -> zoomPreview(0.8));

        JButton fitBtn = new JButton("适应窗口");
        fitBtn.setFont(NORMAL_FONT);
        fitBtn.addActionListener(e -> fitPreview());

        controlPanel.add(zoomInBtn);
        controlPanel.add(zoomOutBtn);
        controlPanel.add(fitBtn);

        panel.add(controlPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR));
        panel.setPreferredSize(new Dimension(0, 28));

        statusLabel = new JLabel(" 就绪");
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(108, 117, 125));
        panel.add(statusLabel, BorderLayout.WEST);

        JLabel versionLabel = new JLabel("版本 1.0.0 ");
        versionLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        versionLabel.setForeground(new Color(108, 117, 125));
        panel.add(versionLabel, BorderLayout.EAST);

        return panel;
    }

    private void setupEventListeners() {
        tabbedPane.addChangeListener(e -> {
            int index = tabbedPane.getSelectedIndex();
            statusLabel.setText(" " + (index == 0 ? "公章配置模式" : "私章配置模式"));
        });
    }

    private void chooseColor() {
        Color newColor = JColorChooser.showDialog(this, "选择印章颜色", selectedColor);
        if (newColor != null) {
            selectedColor = newColor;
            colorButton.setBackground(selectedColor);
        }
    }

    private void generateSeal() {
        try {
            statusLabel.setText(" 正在验证输入...");
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

            int tabIndex = tabbedPane.getSelectedIndex();
            boolean validationPassed;

            if (tabIndex == 0) {
                validationPassed = validateOfficialSealInput();
            } else {
                validationPassed = validatePersonalSealInput();
            }

            if (!validationPassed) {
                statusLabel.setText(" 输入验证失败");
                return;
            }

            statusLabel.setText(" 正在生成印章...");

            if (tabIndex == 0) {
                generateOfficialSeal();
            } else {
                generatePersonalSeal();
            }

            statusLabel.setText(" 印章生成成功！");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "生成印章失败：" + ex.getMessage(), 
                "错误", 
                JOptionPane.ERROR_MESSAGE);
            statusLabel.setText(" 生成失败：" + ex.getMessage());
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private boolean validateOfficialSealInput() {
        String mainText = mainFontText.getText();
        int mainSize = (Integer) mainFontSize.getValue();
        double mainSpace = (Double) mainFontSpace.getValue();
        int mainMargin = (Integer) mainMarginSize.getValue();

        String viceText = viceFontText.getText();
        int viceSize = (Integer) viceFontSize.getValue();
        double viceSpace = (Double) viceFontSpace.getValue();
        int viceMargin = (Integer) viceMarginSize.getValue();

        String centerText = centerFontText.getText();
        int centerSize = (Integer) centerFontSize.getValue();

        int imgSize = (Integer) imageSize.getValue();

        int borderLine = (Integer) borderLineSize.getValue();
        int borderW = (Integer) borderWidth.getValue();
        int borderH = (Integer) borderHeight.getValue();

        int borderInnerLine = (Integer) borderInnerLineSize.getValue();
        int borderInnerW = (Integer) borderInnerWidth.getValue();
        int borderInnerH = (Integer) borderInnerHeight.getValue();

        int innerLine = (Integer) innerLineSize.getValue();
        int innerW = (Integer) innerWidth.getValue();
        int innerH = (Integer) innerHeight.getValue();

        return InputValidator.validateOfficialSealInput(
            mainText, mainSize, mainSpace, mainMargin,
            viceText, viceSize, viceSpace, viceMargin,
            centerText, centerSize,
            imgSize,
            borderLine, borderW, borderH,
            borderInnerLine, borderInnerW, borderInnerH,
            innerLine, innerW, innerH,
            this
        );
    }

    private boolean validatePersonalSealInput() {
        String name = personNameText.getText();
        int fontSize = (Integer) personFontSize.getValue();
        int imgSize = (Integer) personImageSize.getValue();
        int lineSize = (Integer) personLineSize.getValue();
        String addString = addStringText.getText();

        return InputValidator.validatePersonalSealInput(
            name, fontSize, imgSize, lineSize, addString, this
        );
    }

    private void generateOfficialSeal() throws Exception {
        SealConfiguration configuration = new SealConfiguration();

        SealFont mainFont = new SealFont();
        mainFont.setFontText(mainFontText.getText());
        mainFont.setFontFamily((String) mainFontFamily.getSelectedItem());
        mainFont.setFontSize((Integer) mainFontSize.getValue());
        mainFont.setFontSpace((Double) mainFontSpace.getValue());
        mainFont.setMarginSize((Integer) mainMarginSize.getValue());
        mainFont.setBold(mainFontBold.isSelected());
        configuration.setMainFont(mainFont);

        SealFont viceFont = new SealFont();
        viceFont.setFontText(viceFontText.getText());
        viceFont.setFontFamily((String) viceFontFamily.getSelectedItem());
        viceFont.setFontSize((Integer) viceFontSize.getValue());
        viceFont.setFontSpace((Double) viceFontSpace.getValue());
        viceFont.setMarginSize((Integer) viceMarginSize.getValue());
        viceFont.setBold(viceFontBold.isSelected());
        configuration.setViceFont(viceFont);

        SealFont centerFont = new SealFont();
        centerFont.setFontText(centerFontText.getText());
        centerFont.setFontFamily((String) centerFontFamily.getSelectedItem());
        centerFont.setFontSize((Integer) centerFontSize.getValue());
        centerFont.setBold(centerFontBold.isSelected());
        configuration.setCenterFont(centerFont);

        configuration.setImageSize((Integer) imageSize.getValue());
        configuration.setBackgroudColor(selectedColor);

        configuration.setBorderCircle(new SealCircle(
            (Integer) borderLineSize.getValue(),
            (Integer) borderWidth.getValue(),
            (Integer) borderHeight.getValue()
        ));

        configuration.setBorderInnerCircle(new SealCircle(
            (Integer) borderInnerLineSize.getValue(),
            (Integer) borderInnerWidth.getValue(),
            (Integer) borderInnerHeight.getValue()
        ));

        configuration.setInnerCircle(new SealCircle(
            (Integer) innerLineSize.getValue(),
            (Integer) innerWidth.getValue(),
            (Integer) innerHeight.getValue()
        ));

        currentSealImage = SealUtil.buildSeal(configuration);
        updatePreview();
    }

    private void generatePersonalSeal() throws Exception {
        SealFont font = new SealFont();
        font.setFontText(personNameText.getText());
        font.setFontFamily((String) personFontFamily.getSelectedItem());
        font.setFontSize((Integer) personFontSize.getValue());
        font.setBold(personFontBold.isSelected());

        String addString = addStringText.getText().trim();
        if (addString.isEmpty()) {
            addString = null;
        }

        currentSealImage = SealUtil.buildPersonSeal(
            (Integer) personImageSize.getValue(),
            (Integer) personLineSize.getValue(),
            font,
            addString
        );
        updatePreview();
    }

    private void updatePreview() {
        if (currentSealImage != null) {
            int width = currentSealImage.getWidth();
            int height = currentSealImage.getHeight();
            
            int labelWidth = previewLabel.getWidth() - 20;
            int labelHeight = previewLabel.getHeight() - 20;
            
            if (labelWidth < 100) labelWidth = 300;
            if (labelHeight < 100) labelHeight = 300;
            
            double scale = Math.min((double) labelWidth / width, (double) labelHeight / height);
            if (scale > 1) scale = 1;
            
            int scaledWidth = (int) (width * scale);
            int scaledHeight = (int) (height * scale);
            
            Image scaledImage = currentSealImage.getScaledInstance(scaledWidth, scaledHeight, Image.SCALE_SMOOTH);
            previewLabel.setIcon(new ImageIcon(scaledImage));
            previewLabel.setText(null);
        }
    }

    private void zoomPreview(double factor) {
        if (currentSealImage == null) return;
        
        Icon currentIcon = previewLabel.getIcon();
        if (currentIcon instanceof ImageIcon) {
            int currentWidth = ((ImageIcon) currentIcon).getIconWidth();
            int currentHeight = ((ImageIcon) currentIcon).getIconHeight();
            
            int newWidth = (int) (currentWidth * factor);
            int newHeight = (int) (currentHeight * factor);
            
            if (newWidth < 50 || newWidth > 2000) return;
            
            Image scaledImage = currentSealImage.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
            previewLabel.setIcon(new ImageIcon(scaledImage));
        }
    }

    private void fitPreview() {
        updatePreview();
    }

    private void saveSealImage() {
        if (currentSealImage == null) {
            JOptionPane.showMessageDialog(this, 
                "请先生成印章！", 
                "提示", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("保存印章图片");
        fileChooser.setFileFilter(new FileNameExtensionFilter("PNG图片 (*.png)", "png"));
        fileChooser.setSelectedFile(new File("印章.png"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".png")) {
                file = new File(file.getAbsolutePath() + ".png");
            }
            
            try {
                SealUtil.buildAndStoreBytes(currentSealImage, file.getAbsolutePath());
                JOptionPane.showMessageDialog(this, 
                    "印章保存成功！\n" + file.getAbsolutePath(), 
                    "成功", 
                    JOptionPane.INFORMATION_MESSAGE);
                statusLabel.setText(" 已保存到：" + file.getAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, 
                    "保存失败：" + ex.getMessage(), 
                    "错误", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetConfiguration() {
        int result = JOptionPane.showConfirmDialog(this, 
            "确定要重置所有配置吗？", 
            "确认", 
            JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            mainFontText.setText("欢乐无敌制图网淘宝店专用章");
            mainFontFamily.setSelectedItem("宋体");
            mainFontSize.setValue(25);
            mainFontSpace.setValue(12.0);
            mainMarginSize.setValue(10);
            mainFontBold.setSelected(true);

            viceFontText.setText("正版认证");
            viceFontFamily.setSelectedItem("宋体");
            viceFontSize.setValue(22);
            viceFontSpace.setValue(12.0);
            viceMarginSize.setValue(5);
            viceFontBold.setSelected(true);

            centerFontText.setText("发货专用");
            centerFontFamily.setSelectedItem("宋体");
            centerFontSize.setValue(25);
            centerFontBold.setSelected(true);

            imageSize.setValue(300);
            selectedColor = Color.RED;
            colorButton.setBackground(selectedColor);

            borderLineSize.setValue(3);
            borderWidth.setValue(140);
            borderHeight.setValue(100);
            borderInnerLineSize.setValue(1);
            borderInnerWidth.setValue(135);
            borderInnerHeight.setValue(95);
            innerLineSize.setValue(2);
            innerWidth.setValue(85);
            innerHeight.setValue(45);

            personNameText.setText("诸葛孔明");
            personFontFamily.setSelectedItem("宋体");
            personFontSize.setValue(120);
            personFontBold.setSelected(true);
            addStringText.setText("印");
            personImageSize.setValue(300);
            personLineSize.setValue(16);

            previewLabel.setIcon(null);
            previewLabel.setText("<html><div style='text-align:center;color:#999;font-size:16px;'>点击\"生成印章\"按钮<br>预览印章效果</div></html>");
            currentSealImage = null;

            statusLabel.setText(" 配置已重置");
        }
    }

    private void showAboutDialog() {
        JDialog aboutDialog = new JDialog(this, "关于", true);
        aboutDialog.setSize(400, 300);
        aboutDialog.setLocationRelativeTo(this);
        aboutDialog.setResizable(false);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel iconPanel = new JPanel();
        iconPanel.setBackground(CARD_COLOR);
        JLabel iconLabel = new JLabel(new ImageIcon(createIconImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH)));
        iconPanel.add(iconLabel);
        panel.add(iconPanel, BorderLayout.NORTH);

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(CARD_COLOR);

        JLabel titleLabel = new JLabel("印章生成器");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);

        JLabel versionLabel = new JLabel("版本 1.0.0");
        versionLabel.setFont(NORMAL_FONT);
        versionLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);

        JLabel descLabel = new JLabel("<html><div style='text-align:center;width:300px;'>一个简单易用的印章生成工具<br>支持公章和私章两种类型</div></html>");
        descLabel.setFont(NORMAL_FONT);
        descLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);

        JLabel authorLabel = new JLabel("基于 SealUtil 开发");
        authorLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        authorLabel.setForeground(new Color(108, 117, 125));
        authorLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);

        infoPanel.add(titleLabel);
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(versionLabel);
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(descLabel);
        infoPanel.add(Box.createVerticalStrut(20));
        infoPanel.add(authorLabel);

        panel.add(infoPanel, BorderLayout.CENTER);

        JButton closeBtn = new JButton("关闭");
        closeBtn.setFont(NORMAL_FONT);
        closeBtn.addActionListener(e -> aboutDialog.dispose());
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(CARD_COLOR);
        btnPanel.add(closeBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        aboutDialog.setContentPane(panel);
        aboutDialog.setVisible(true);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            SealGeneratorGUI gui = new SealGeneratorGUI();
            gui.setVisible(true);
        });
    }
}
