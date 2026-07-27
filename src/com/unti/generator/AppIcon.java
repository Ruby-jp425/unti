package com.unti.generator;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

public final class AppIcon {
    private AppIcon() {}

    public static Image createImage(int size) {
        int s = Math.max(32, size);
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setColor(new Color(0x2a, 0x18, 0x10));
            g.fillRoundRect(0, 0, s, s, s / 5, s / 5);
            g.setColor(new Color(0x6b, 0x3f, 0x22));
            g.fillRoundRect(s / 12, s / 12, s - s / 6, s - s / 6, s / 6, s / 6);
            g.setColor(new Color(0xf2, 0xee, 0xe8));
            String[] chars = {"う", "ん", "ち"};
            float fs = s * 0.28f;
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.round(fs)));
            var fm = g.getFontMetrics();
            int total = 0;
            int[] widths = new int[3];
            for (int i = 0; i < 3; i++) {
                widths[i] = fm.stringWidth(chars[i]);
                total += widths[i];
            }
            int gap = Math.max(1, s / 40);
            total += gap * 2;
            int x = (s - total) / 2;
            int y = (s + fm.getAscent() - fm.getDescent()) / 2;
            for (int i = 0; i < 3; i++) {
                g.drawString(chars[i], x, y);
                x += widths[i] + gap;
            }
        } finally {
            g.dispose();
        }
        return img;
    }

    public static void writePng(Path path, int size) throws IOException {
        Image image = createImage(size);
        BufferedImage bi;
        if (image instanceof BufferedImage b) {
            bi = b;
        } else {
            bi = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = bi.createGraphics();
            g.drawImage(image, 0, 0, null);
            g.dispose();
        }
        Files.createDirectories(path.getParent() == null ? Path.of(".") : path.getParent());
        ImageIO.write(bi, "png", path.toFile());
    }
}
