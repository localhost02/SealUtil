package cn.localhost01.seal.gui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class InputValidator {

    private final List<String> errors = new ArrayList<>();
    private final Component parent;

    public InputValidator(Component parent) {
        this.parent = parent;
    }

    public InputValidator() {
        this.parent = null;
    }

    public void validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            errors.add(fieldName + " 不能为空");
        }
    }

    public void validateLength(String value, int minLen, int maxLen, String fieldName) {
        if (value != null && !value.trim().isEmpty()) {
            int len = value.trim().length();
            if (len < minLen || len > maxLen) {
                errors.add(fieldName + " 长度必须在 " + minLen + " 到 " + maxLen + " 之间（当前：" + len + "）");
            }
        }
    }

    public void validateRange(int value, int min, int max, String fieldName) {
        if (value < min || value > max) {
            errors.add(fieldName + " 必须在 " + min + " 到 " + max + " 之间（当前：" + value + "）");
        }
    }

    public void validateRange(double value, double min, double max, String fieldName) {
        if (value < min || value > max) {
            errors.add(fieldName + " 必须在 " + min + " 到 " + max + " 之间（当前：" + value + "）");
        }
    }

    public void validatePositive(int value, String fieldName) {
        if (value <= 0) {
            errors.add(fieldName + " 必须大于 0（当前：" + value + "）");
        }
    }

    public void validateCircleParams(int lineSize, int width, int height, String circleName) {
        if (lineSize < 0) {
            errors.add(circleName + " 线宽不能为负数");
        }
        if (width <= 0) {
            errors.add(circleName + " 宽度必须大于 0");
        }
        if (height <= 0) {
            errors.add(circleName + " 高度必须大于 0");
        }
    }

    public void validateCircleRelation(int outerWidth, int outerHeight, int innerWidth, int innerHeight, String outerName, String innerName) {
        if (innerWidth > outerWidth) {
            errors.add(innerName + " 宽度不能大于 " + outerName + " 宽度");
        }
        if (innerHeight > outerHeight) {
            errors.add(innerName + " 高度不能大于 " + outerName + " 高度");
        }
    }

    public void validatePersonName(String name) {
        if (name == null || name.trim().isEmpty()) {
            errors.add("姓名不能为空");
        } else {
            int len = name.trim().length();
            if (len < 2 || len > 4) {
                errors.add("姓名长度必须在 2 到 4 个字符之间（当前：" + len + "）");
            }
        }
    }

    public void addError(String error) {
        errors.add(error);
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public List<String> getErrors() {
        return new ArrayList<>(errors);
    }

    public String getErrorMessage() {
        if (errors.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < errors.size(); i++) {
            sb.append((i + 1)).append(". ").append(errors.get(i));
            if (i < errors.size() - 1) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    public boolean showErrorsIfAny() {
        if (hasErrors()) {
            if (parent != null) {
                JOptionPane.showMessageDialog(parent,
                    getErrorMessage(),
                    "输入验证错误",
                    JOptionPane.ERROR_MESSAGE);
            }
            return true;
        }
        return false;
    }

    public void clear() {
        errors.clear();
    }

    public static boolean validateOfficialSealInput(
            String mainText, int mainSize, double mainSpace, int mainMargin,
            String viceText, int viceSize, double viceSpace, int viceMargin,
            String centerText, int centerSize,
            int imgSize,
            int borderLine, int borderW, int borderH,
            int borderInnerLine, int borderInnerW, int borderInnerH,
            int innerLine, int innerW, int innerH,
            Component parent) {

        InputValidator validator = new InputValidator(parent);

        validator.validateNotEmpty(mainText, "主文字");
        if (mainText != null && !mainText.trim().isEmpty()) {
            validator.validateLength(mainText, 1, 50, "主文字");
        }
        validator.validateRange(mainSize, 10, 100, "主文字大小");
        validator.validateRange(mainSpace, 0, 100, "主文字字距");
        validator.validateRange(mainMargin, 0, 100, "主文字边距");

        if (viceText != null && !viceText.trim().isEmpty()) {
            validator.validateLength(viceText, 1, 30, "副文字");
            validator.validateRange(viceSize, 10, 100, "副文字大小");
            validator.validateRange(viceSpace, 0, 100, "副文字字距");
            validator.validateRange(viceMargin, 0, 100, "副文字边距");
        }

        if (centerText != null && !centerText.trim().isEmpty()) {
            validator.validateLength(centerText, 1, 20, "中心文字");
            validator.validateRange(centerSize, 10, 200, "中心文字大小");
        }

        validator.validateRange(imgSize, 100, 2000, "图片尺寸");

        validator.validateCircleParams(borderLine, borderW, borderH, "外边框");
        validator.validateCircleParams(borderInnerLine, borderInnerW, borderInnerH, "内边框");
        validator.validateCircleParams(innerLine, innerW, innerH, "内环");

        validator.validateCircleRelation(borderW, borderH, borderInnerW, borderInnerH, "外边框", "内边框");
        validator.validateCircleRelation(borderInnerW, borderInnerH, innerW, innerH, "内边框", "内环");

        return !validator.showErrorsIfAny();
    }

    public static boolean validatePersonalSealInput(
            String name, int fontSize, int imgSize, int lineSize,
            String addString,
            Component parent) {

        InputValidator validator = new InputValidator(parent);

        validator.validatePersonName(name);
        validator.validateRange(fontSize, 10, 300, "字体大小");
        validator.validateRange(imgSize, 100, 1000, "图片尺寸");
        validator.validateRange(lineSize, 1, 50, "边框宽度");

        if (addString != null && !addString.trim().isEmpty()) {
            validator.validateLength(addString, 1, 2, "追加字符");
        }

        return !validator.showErrorsIfAny();
    }
}
