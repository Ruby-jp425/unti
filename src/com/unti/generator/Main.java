package com.unti.generator;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class Main {
    public static void main(String[] args) {
        if (args != null && args.length > 0) {
            System.err.println("usage: java -jar unti.jar");
            System.exit(1);
        }
        if (!PatternEngine.verifyCodec()) {
            System.err.println("pattern codec self-check failed");
            System.exit(2);
        }
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            UntiFrame frame = new UntiFrame();
            frame.setVisible(true);
        });
    }

    private Main() {}
}
