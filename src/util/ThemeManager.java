package util;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ThemeManager {
    public enum Theme {
        DARK, LIGHT
    }

    public enum SidebarIcon {
        HOME("🏠"), SEARCH("🔎"), FILTER("⚙"), FAVORITE("♥"), EDIT("✎"), THEME("☀"), PROFILE("👤");

        public final String iconString;

        SidebarIcon(String iconString) {
            this.iconString = iconString;
        }
    }

    private Theme currentTheme = Theme.DARK;
    private final java.util.List<ThemeListener> listeners = new ArrayList<>();

    public interface ThemeListener {
        void onThemeChange(Theme theme);
    }

    public interface RecipeDataListener {
        void onRecipeDataChange();
    }

    private final java.util.List<RecipeDataListener> dataListeners = new ArrayList<>();

    public void addListener(ThemeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(ThemeListener listener) {
        listeners.remove(listener);
    }

    public void addDataListener(RecipeDataListener listener) {
        if (listener != null && !dataListeners.contains(listener)) {
            dataListeners.add(listener);
        }
    }

    public void removeDataListener(RecipeDataListener listener) {
        dataListeners.remove(listener);
    }

    public void notifyDataListeners() {
        for (RecipeDataListener listener : new ArrayList<>(dataListeners)) {
            listener.onRecipeDataChange();
        }
    }

    public void setTheme(Theme newTheme) {
        if (this.currentTheme != newTheme) {
            this.currentTheme = newTheme;
            notifyListeners();
        }
    }

    public Theme getCurrentTheme() {
        return currentTheme;
    }

    private void notifyListeners() {
        for (ThemeListener listener : new ArrayList<>(listeners)) {
            listener.onThemeChange(currentTheme);
        }
    }

    public static Color getBackgroundColor(Theme theme) {
        return theme == Theme.DARK ? new Color(18, 18, 18) : new Color(245, 245, 245);
    }

    public static Color getSidebarColor(Theme theme) {
        return theme == Theme.DARK ? new Color(30, 30, 30) : new Color(220, 220, 220);
    }

    public static Color getContentColor(Theme theme) {
        return theme == Theme.DARK ? new Color(40, 40, 40) : Color.WHITE;
    }

    public static Color getCardColor(Theme theme) {
        return theme == Theme.DARK ? new Color(70, 70, 70) : new Color(220, 220, 220);
    }

    public static Color getTextColor(Theme theme) {
        return theme == Theme.DARK ? new Color(250, 250, 250) : new Color(20, 20, 20);
    }

    public static Color getAccentColor(Theme theme) {
        return theme == Theme.DARK ? new Color(255, 179, 0) : new Color(255, 128, 0);
    }

    public static Color getRecipeDetailBgColor(Theme theme) {
        return theme == Theme.DARK ? new Color(20, 20, 20) : new Color(230, 230, 230);
    }

    public static Color getDetailSubLabelColor(Theme theme) {
        return theme == Theme.DARK ? new Color(180, 180, 180) : new Color(80, 80, 80);
    }
}
