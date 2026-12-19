package com.yosua.ringan;

import android.graphics.drawable.Drawable;

public class AppEntry {
    public final String label;
    public final String pkg;
    public final String cls;
    public final Drawable icon;

    public AppEntry(String label, String pkg, String cls, Drawable icon) {
        this.label = label;
        this.pkg = pkg;
        this.cls = cls;
        this.icon = icon;
    }

    public String key() {
        return pkg + "/" + cls;
    }

    public char letter() {
        if (label == null || label.isEmpty()) return '#';
        char c = Character.toUpperCase(label.charAt(0));
        if (c >= 'A' && c <= 'Z') return c;
        return '#';
    }

    public static int rank(char c) {
        if (c == '#') return 0;
        return c - 'A' + 1;
    }
}
