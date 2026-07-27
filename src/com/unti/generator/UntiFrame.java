package com.unti.generator;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

public final class UntiFrame extends JFrame {
    private static final double RARE_PROBABILITY = 1.0 / AnimStyle.RARE_SPACE;

    private final StagePanel stage = new StagePanel();
    private final JLabel status = new JLabel(" ");

    public UntiFrame() {
        super("うんちジェネレーター");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(640, 480));
        setSize(1100, 800);
        setLocationByPlatform(true);
        applyAppIcon();

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(0x0f, 0x0c, 0x1a));
        root.add(buildControls(), BorderLayout.NORTH);
        root.add(stage, BorderLayout.CENTER);

        status.setForeground(new Color(0xa8, 0x9b, 0xb8));
        status.setBorder(BorderFactory.createEmptyBorder(4, 12, 8, 12));
        status.setFont(status.getFont().deriveFont(12f));
        root.add(status, BorderLayout.SOUTH);

        setContentPane(root);
        installKeyBindings();
        SwingUtilities.invokeLater(this::generateRandom);
    }

    private void applyAppIcon() {
        Image icon = AppIcon.createImage(256);
        if (icon != null) {
            setIconImage(icon);
        }
    }

    private JPanel buildControls() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        bar.setBackground(new Color(20, 16, 32, 220));
        bar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JLabel title = new JLabel("うんちジェネレーター");
        title.setForeground(new Color(0xff, 0x9f, 0x43));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        bar.add(title);

        JButton random = new JButton("ランダム");
        random.setToolTipText("R");
        random.addActionListener(e -> generateRandom());
        bar.add(random);
        return bar;
    }

    private void installKeyBindings() {
        stage.setFocusable(true);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("R"), "randomGen");
        getRootPane().getActionMap().put("randomGen", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generateRandom();
            }
        });
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "randomGenSpace");
        getRootPane().getActionMap().put("randomGenSpace", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generateRandom();
            }
        });
    }

    private void generateRandom() {
        long seed = ThreadLocalRandom.current().nextLong(PatternEngine.PATTERN_SPACE);
        AnimStyle rare = rollRare();
        AnimStyle style = rare != null ? rare : AnimStyle.fromSeed(seed);

        Mulberry32 rand = new Mulberry32(seed);
        int count = PatternEngine.resolveCount(seed, rand);
        double density = 0.7 + rand.next() * 0.7;
        float fontSize = 14 + (int) Math.floor(rand.next() * 22);
        double layoutRotation = rand.next() * Math.PI * 2;
        long patternId = Math.floorMod(seed, PatternEngine.PATTERN_SPACE);
        List<Point2> basePoints = PatternEngine.generatePoints(patternId, count, rand, density);

        List<Glyph> visuals = rollVisuals(count, rand);
        stage.setScene(basePoints, fontSize, layoutRotation, visuals, style);

        PatternDims dims = PatternEngine.decode(patternId);
        String name = PatternEngine.synthesizeName(dims);
        status.setText(count + " 文字 · " + style.labelJa() + " · " + name);
    }

    private static AnimStyle rollRare() {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        boolean gaming = r.nextDouble() < RARE_PROBABILITY;
        boolean dance = r.nextDouble() < RARE_PROBABILITY;
        if (dance) {
            return AnimStyle.EZ_DO_DANCE;
        }
        if (gaming) {
            return AnimStyle.GAMING;
        }
        return null;
    }

    private static List<Glyph> rollVisuals(int count, Mulberry32 layoutRand) {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        List<Glyph> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            float h = r.nextFloat();
            float s = 0.65f + r.nextFloat() * 0.35f;
            float b = 0.5f + r.nextFloat() * 0.45f;
            Color c = Color.getHSBColor(h, s, b);
            double rot = (layoutRand.next() - 0.5) * 40;
            double delay = r.nextDouble() * 0.4;
            list.add(new Glyph("", 0, 0, 20f, c, rot, delay, i, 0));
        }
        return list;
    }
}
