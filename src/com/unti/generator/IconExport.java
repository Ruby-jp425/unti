package com.unti.generator;

import java.nio.file.Path;

public final class IconExport {
    public static void main(String[] args) throws Exception {
        Path out = Path.of("assets", "icon.png");
        if (args != null && args.length == 1 && isSafeRelativePng(args[0])) {
            out = Path.of(args[0]);
        }
        AppIcon.writePng(out, 512);
        System.out.println(out.toAbsolutePath());
    }

    private static boolean isSafeRelativePng(String raw) {
        if (raw == null || raw.isBlank() || raw.length() > 180) {
            return false;
        }
        if (raw.indexOf('\0') >= 0) {
            return false;
        }
        if (raw.contains("..") || raw.contains(":") || raw.startsWith("/") || raw.startsWith("\\")) {
            return false;
        }
        String lower = raw.toLowerCase();
        return lower.endsWith(".png") && lower.indexOf(".png") == lower.length() - 4;
    }

    private IconExport() {}
}
