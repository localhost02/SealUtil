# 水印功能模块 API 文档

## 概述
水印功能模块提供了为图片添加自定义水印的能力，支持透明度、密度、字体样式、位置等多种配置选项。

## 核心类说明

### 1. WatermarkPosition.java (位置枚举)
定义水印显示位置：
- `TILED` - 平铺模式（默认）
- `TOP_LEFT` - 左上角
- `TOP_RIGHT` - 右上角
- `BOTTOM_LEFT` - 左下角
- `BOTTOM_RIGHT` - 右下角
- `CENTER` - 居中

### 2. WatermarkConfiguration.java (配置类)
水印配置类，支持链式调用：

| 方法 | 参数 | 说明 | 默认值 |
|------|------|------|--------|
| `setText(String)` | 水印文本 | 设置水印内容 | "水印" |
| `setOpacity(float)` | 0-1之间的浮点数 | 设置透明度 | 0.3f |
| `setHorizontalSpacing(int)` | 像素值 | 设置水平间距 | 200 |
| `setVerticalSpacing(int)` | 像素值 | 设置垂直间距 | 150 |
| `setFontFamily(String)` | 字体名称 | 设置字体 | "宋体" |
| `setFontSize(int)` | 字号 | 设置字体大小 | 30 |
| `setColor(Color)` | Color对象 | 设置字体颜色 | Color.GRAY |
| `setBold(Boolean)` | true/false | 是否加粗 | false |
| `setRotation(Double)` | 角度值 | 设置旋转角度 | -30.0 |
| `setPosition(WatermarkPosition)` | 位置枚举 | 设置显示位置 | TILED |

### 3. WatermarkUtil.java (工具类)
水印核心功能类，提供静态方法：

| 方法 | 说明 |
|------|------|
| `createWatermarkCanvas(width, height, config)` | 创建水印画布 |
| `createWatermarkCanvasAndStore(width, height, config, path)` | 创建水印并保存到文件 |
| `addWatermarkToImage(targetImage, config)` | 为已有图片添加水印 |
| `addWatermarkToImageAndStore(targetImage, config, outputPath)` | 为图片添加水印并保存 |
| `loadImage(path)` | 从文件加载图片 |
| `buildBytes(image)` | BufferedImage转byte数组 |
| `storeBytes(buf, fullPath)` | byte数组保存为文件 |

### 4. WatermarkPersistence.java (持久化类)
配置保存与加载功能：

| 方法 | 说明 |
|------|------|
| `saveConfiguration(config)` | 保存配置到默认文件 |
| `saveConfiguration(config, filePath)` | 保存配置到指定文件 |
| `loadConfiguration()` | 从默认文件加载配置 |
| `loadConfiguration(filePath)` | 从指定文件加载配置 |

## 使用示例

### 基本用法
```java
// 创建默认水印画布
BufferedImage watermark = WatermarkUtil.createWatermarkCanvas(800, 600, new WatermarkConfiguration());

// 保存水印图片
WatermarkUtil.createWatermarkCanvasAndStore(800, 600, new WatermarkConfiguration(), "output/watermark.png");
```

### 自定义配置
```java
WatermarkConfiguration config = new WatermarkConfiguration()
    .setText("机密文件")
    .setOpacity(0.5f)
    .setHorizontalSpacing(150)
    .setVerticalSpacing(100)
    .setFontFamily("黑体")
    .setFontSize(40)
    .setColor(Color.RED)
    .setBold(true)
    .setRotation(-45.0);

BufferedImage watermark = WatermarkUtil.createWatermarkCanvas(800, 600, config);
```

### 位置模式
```java
// 左上角水印
WatermarkConfiguration config = new WatermarkConfiguration("LOGO")
    .setPosition(WatermarkPosition.TOP_LEFT)
    .setOpacity(0.8f)
    .setRotation(0.0);

// 平铺水印
WatermarkConfiguration tiledConfig = new WatermarkConfiguration("内部使用")
    .setPosition(WatermarkPosition.TILED);
```

### 给已有图片添加水印
```java
BufferedImage originalImage = WatermarkUtil.loadImage("original.png");
WatermarkConfiguration config = new WatermarkConfiguration("已审核");
BufferedImage result = WatermarkUtil.addWatermarkToImage(originalImage, config);
WatermarkUtil.storeBytes(WatermarkUtil.buildBytes(result), "watermarked.png");
```

### 配置持久化
```java
// 保存配置
WatermarkConfiguration config = new WatermarkConfiguration("我的水印").setOpacity(0.4f);
WatermarkPersistence.saveConfiguration(config);

// 加载配置
WatermarkConfiguration loadedConfig = WatermarkPersistence.loadConfiguration();
```

## 功能特点
1. **透明度控制**：支持0-1范围精确调节
2. **密度调节**：通过水平和垂直间距控制水印分布
3. **样式自定义**：支持字体、字号、颜色、加粗、旋转
4. **多种位置模式**：平铺、四角、居中共6种模式
5. **配置持久化**：本地保存用户偏好设置
6. **兼容性**：基于Java AWT实现，跨平台兼容

## 测试说明
运行单元测试类 `WatermarkTest` 可验证所有功能：
```bash
java -ea -cp out cn.localhost01.seal.WatermarkTest
```

测试输出目录：`test_output/`