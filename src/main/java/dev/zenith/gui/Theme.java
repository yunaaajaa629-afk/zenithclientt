package dev.zenith.gui;

public final class Theme {
    public static final String[] NAMES = {"Ice", "Violet", "Cyan", "Rose", "Lime", "Amber"};
    public static final int[] COLORS = {
            0xFFD0D6E0, 0xFF8B5CF6, 0xFF22D3EE, 0xFFF43F5E, 0xFF84CC16, 0xFFF59E0B
    };

    public static int index = 0;

    private Theme() {}

    public static int accent() { return COLORS[index]; }
    public static String name() { return NAMES[index]; }
    public static void next() { index = (index + 1) % COLORS.length; }
}
