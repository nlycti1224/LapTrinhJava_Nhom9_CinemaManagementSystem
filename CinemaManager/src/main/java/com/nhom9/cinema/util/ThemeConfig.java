package com.nhom9.cinema.util;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.UIManager;

/**
 * Cấu hình giao diện FlatLaf đồng nhất cho toàn bộ ứng dụng CinemaManager (Quest JV-11).
 */
public final class ThemeConfig {

    private ThemeConfig() {
    }

    public static void apply() {
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("TabbedPane.showTabSeparators", true);
    }
}
