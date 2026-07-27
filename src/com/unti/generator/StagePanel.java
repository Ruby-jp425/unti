package com.unti.generator;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.Timer;

public final class StagePanel extends JPanel {
    private static final String[] CHARS = {"う", "ん", "ち"};
    private static final String POOP = "💩";

    private List<Point2> basePoints = List.of();
    private List<Glyph> glyphs = List.of();
    private float fontSize = 20f;
    private double layoutRotation;
    private AnimStyle animStyle = AnimStyle.CLOCKWISE;
    private long animStartNanos = System.nanoTime();
    private String bannerText;
    private float bannerAlpha;

    public StagePanel() {
        setOpaque(true);
        setBackground(new Color(0x0f, 0x0c, 0x1a));
        setPreferredSize(new Dimension(1100, 800));
        Timer timer = new Timer(16, (ActionEvent e) -> {
            if (bannerAlpha > 0f) {
                bannerAlpha = Math.max(0f, bannerAlpha - 0.0035f);
            }
            repaint();
        });
        timer.start();
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                reproject();
            }
        });
    }

    public void setScene(
            List<Point2> basePoints,
            float fontSize,
            double layoutRotation,
            List<Glyph> visualTemplate,
            AnimStyle animStyle) {
        this.basePoints = List.copyOf(basePoints);
        this.fontSize = fontSize;
        this.layoutRotation = layoutRotation;
        this.animStyle = animStyle == null ? AnimStyle.CLOCKWISE : animStyle;
        this.animStartNanos = System.nanoTime();

        bannerText = switch (this.animStyle) {
            case GAMING -> "ゲーミングうんち降臨";
            case EZ_DO_DANCE -> "EZ DO DANCE";
            case LUXURY -> "LUXURY UNCHI";
            case UNCHI_RYUSEIGUN -> "うんちりゅうせいぐん！";
            case HYPER_UNCHI_BEAM -> "ハイパーうんちビーム！";
            case DAI_BAKUHATSU -> "だいばくはつ！！";
            case MEGA_FLASH -> "メガシンカ…？";
            default -> null;
        };
        bannerAlpha = bannerText != null ? 1f : 0f;

        int n = visualTemplate.size();
        List<Glyph> next = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            Glyph g = visualTemplate.get(i);
            String text = this.animStyle == AnimStyle.EZ_DO_DANCE ? POOP : CHARS[i % 3];
            double phase = n <= 1 ? 0 : i / (double) n;
            next.add(new Glyph(
                    text,
                    0,
                    0,
                    fontSize,
                    g.color,
                    g.baseRotDeg,
                    g.animDelay,
                    i,
                    phase));
        }
        this.glyphs = next;
        reproject();
        repaint();
    }

    private void reproject() {
        if (basePoints.isEmpty() || glyphs.isEmpty()) {
            return;
        }
        List<Point2> screen = PatternEngine.layoutToViewport(
                basePoints, layoutRotation, Math.max(1, getWidth()), Math.max(1, getHeight()));
        int n = Math.min(screen.size(), glyphs.size());
        for (int i = 0; i < n; i++) {
            Glyph g = glyphs.get(i);
            Point2 p = screen.get(i);
            g.x = p.x;
            g.y = p.y;
            g.fontSize = fontSize;
        }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            paintBackground(g);
            double tSec = (System.nanoTime() - animStartNanos) / 1_000_000_000.0;
            for (Glyph glyph : glyphs) {
                paintGlyph(g, glyph, tSec);
            }
            if (bannerText != null && bannerAlpha > 0.02f) {
                paintBanner(g, tSec);
            }
        } finally {
            g.dispose();
        }
    }

    private void paintBackground(Graphics2D g) {
        int w = getWidth();
        int h = getHeight();
        g.setColor(new Color(0x0f, 0x0c, 0x1a));
        g.fillRect(0, 0, w, h);
        double t = System.nanoTime() / 1_000_000_000.0;
        switch (animStyle) {
            case GAMING -> {
                float hue = (float) ((t * 0.08) % 1.0);
                Color c = Color.getHSBColor(hue, 0.55f, 0.22f);
                g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 110));
                g.fillRect(0, 0, w, h);
            }
            case EZ_DO_DANCE -> {
                double beat = t * 2.1667;
                float pulse = (float) (0.5 + 0.5 * Math.sin(beat * Math.PI * 2));
                g.setColor(new Color(50, (int) (8 + 28 * pulse), (int) (70 + 50 * pulse), 70));
                g.fillRect(0, 0, w, h);
            }
            case LUXURY -> {
                g.setColor(new Color(40, 28, 8, 80));
                g.fillRect(0, 0, w, h);
            }
            case AURORA -> {
                float hue = (float) ((t * 0.04 + 0.45) % 1.0);
                Color c = Color.getHSBColor(hue, 0.45f, 0.18f);
                g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 70));
                g.fillRect(0, 0, w, h);
            }
            case DISCO, STROBE, MEGA_FLASH -> {
                float flash = (float) (0.5 + 0.5 * Math.sin(t * 12));
                if (flash > 0.85f) {
                    g.setColor(new Color(255, 255, 255, 22));
                    g.fillRect(0, 0, w, h);
                }
            }
            case FIRE, DAI_BAKUHATSU -> {
                g.setColor(new Color(50, 12, 4, 55));
                g.fillRect(0, 0, w, h);
            }
            case NEON, DENJIHA -> {
                g.setColor(new Color(8, 4, 28, 60));
                g.fillRect(0, 0, w, h);
            }
            case PRISM, RAINBOW_CHASE, HYPER_UNCHI_BEAM -> {
                float hue = (float) ((t * 0.06) % 1.0);
                Color c = Color.getHSBColor(hue, 0.35f, 0.14f);
                g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 50));
                g.fillRect(0, 0, w, h);
            }
            case UNCHI_RYUSEIGUN -> {
                g.setColor(new Color(12, 8, 28, 90));
                g.fillRect(0, 0, w, h);
                float streak = (float) (0.5 + 0.5 * Math.sin(t * 3.5));
                if (streak > 0.92f) {
                    g.setColor(new Color(255, 240, 200, 16));
                    g.fillRect(0, 0, w, h);
                }
            }
            case HAKAI_KOUSEN -> {
                g.setColor(new Color(28, 4, 40, 70));
                g.fillRect(0, 0, w, h);
            }
            case AMAGOI -> {
                g.setColor(new Color(8, 16, 36, 70));
                g.fillRect(0, 0, w, h);
            }
            case MONSTER_BALL -> {
                g.setColor(new Color(40, 8, 8, 50));
                g.fillRect(0, 0, w / 2, h);
                g.setColor(new Color(40, 40, 40, 40));
                g.fillRect(w / 2, 0, w - w / 2, h);
            }
            default -> {
            }
        }
    }

    private void paintGlyph(Graphics2D g, Glyph glyph, double tSec) {
        double localT = tSec - glyph.animDelay;
        double entrance;
        if (localT < 0) {
            entrance = 0;
        } else if (localT < 0.4) {
            double u = localT / 0.4;
            entrance = 1 - Math.pow(1 - u, 3);
        } else {
            entrance = 1;
        }
        if (entrance <= 0.001) {
            return;
        }

        double scale = entrance;
        float alpha = (float) entrance;
        double rotExtra = 0;
        Color color = glyph.color;
        double chase = chase(glyph, tSec, 0.55, 0.18, 0);
        double chaseRev = chase(glyph, tSec, -0.55, 0.18, 0);
        boolean glow = false;
        int glowLayers = 1;

        switch (animStyle) {
            case CLOCKWISE -> {
                alpha *= (float) (0.28 + 0.72 * chase);
                scale *= 0.88 + 0.22 * chase;
                color = brighten(color, 0.55 + 0.45 * chase);
            }
            case COUNTERCLOCKWISE -> {
                alpha *= (float) (0.28 + 0.72 * chaseRev);
                scale *= 0.88 + 0.22 * chaseRev;
                color = brighten(color, 0.55 + 0.45 * chaseRev);
            }
            case BLINK -> {
                double blink = 0.5 + 0.5 * Math.sin(tSec * 7.0 + glyph.pathPhase * Math.PI * 2);
                double hard = blink > 0.35 ? 1.0 : 0.12;
                alpha *= (float) hard;
                scale *= 0.92 + 0.12 * hard;
            }
            case PULSE -> {
                double p = 0.5 + 0.5 * Math.sin(tSec * 3.2 + glyph.pathPhase * Math.PI * 2);
                scale *= 0.85 + 0.25 * p;
                alpha *= (float) (0.55 + 0.45 * p);
            }
            case WAVE -> {
                double w = 0.5 + 0.5 * Math.sin(tSec * 2.6 - glyph.pathPhase * Math.PI * 4);
                alpha *= (float) (0.35 + 0.65 * w);
                scale *= 0.9 + 0.18 * w;
                rotExtra = (w - 0.5) * 16;
            }
            case SPARKLE -> {
                double sp = hash01(glyph.index, (int) Math.floor(tSec * 8));
                double spark = sp > 0.82 ? 1.0 : 0.35 + 0.25 * Math.sin(tSec * 5 + glyph.index);
                alpha *= (float) spark;
                scale *= 0.85 + 0.35 * (sp > 0.82 ? 1.0 : 0.4);
                glow = sp > 0.82;
            }
            case RAINBOW_CHASE -> {
                alpha *= (float) (0.3 + 0.7 * chase);
                scale *= 0.88 + 0.24 * chase;
                float hue = (float) ((tSec * 0.35 + glyph.pathPhase) % 1.0);
                color = Color.getHSBColor(hue, 0.9f, 0.55f + 0.45f * (float) chase);
                glow = chase > 0.5;
            }
            case DUAL_CHASE -> {
                double dual = Math.max(chase, chaseRev);
                alpha *= (float) (0.25 + 0.75 * dual);
                scale *= 0.86 + 0.26 * dual;
                color = brighten(color, 0.5 + 0.5 * dual);
                glow = dual > 0.55;
            }
            case STROBE -> {
                double strobe = 0.5 + 0.5 * Math.sin(tSec * 14);
                double on = strobe > 0.2 ? 1.0 : 0.05;
                alpha *= (float) on;
                scale *= 0.9 + 0.2 * on;
                if (on > 0.9) {
                    color = Color.WHITE;
                }
            }
            case BREATH -> {
                double b = 0.5 + 0.5 * Math.sin(tSec * 1.4);
                scale *= 0.8 + 0.35 * b;
                alpha *= (float) (0.5 + 0.5 * b);
                color = brighten(color, 0.6 + 0.4 * b);
            }
            case NEON -> {
                double n = 0.55 + 0.45 * Math.sin(tSec * 6 + glyph.pathPhase * 8);
                alpha *= (float) (0.4 + 0.6 * n);
                scale *= 0.92 + 0.14 * n;
                float[] hsb = rgbToHsb(color);
                color = Color.getHSBColor(hsb[0], Math.min(1f, hsb[1] * 1.2f), Math.min(1f, 0.7f + 0.3f * (float) n));
                glow = true;
                glowLayers = 2;
            }
            case CASCADE -> {
                double head = frac(tSec * 0.7);
                double d = Math.abs(glyph.pathPhase - head);
                d = Math.min(d, 1.0 - d);
                double band = Math.max(0, 1.0 - d / 0.12);
                double base = 0.25 + 0.2 * Math.sin(tSec * 2 + glyph.pathPhase * 6);
                alpha *= (float) (base + 0.75 * band);
                scale *= 0.88 + 0.22 * band;
                glow = band > 0.4;
            }
            case TWINKLE -> {
                double tw = 0.5 + 0.5 * Math.sin(tSec * (3 + hash01(glyph.index, 3) * 5) + glyph.index * 1.7);
                double spike = Math.pow(tw, 6);
                alpha *= (float) (0.25 + 0.75 * Math.max(tw * 0.5, spike));
                scale *= 0.85 + 0.4 * spike;
                glow = spike > 0.5;
            }
            case HEARTBEAT -> {
                double cycle = frac(tSec * 1.35);
                double beat = cycle < 0.12 ? cycle / 0.12
                        : cycle < 0.24 ? (0.24 - cycle) / 0.12
                        : cycle < 0.32 ? (cycle - 0.24) / 0.08 * 0.7
                        : cycle < 0.42 ? (0.42 - cycle) / 0.1 * 0.7
                        : 0.15;
                alpha *= (float) (0.35 + 0.65 * beat);
                scale *= 0.85 + 0.35 * beat;
                color = Color.getHSBColor(0.97f, 0.75f, 0.55f + 0.45f * (float) beat);
                glow = beat > 0.5;
            }
            case COMET -> {
                double c = chase(glyph, tSec, 0.8, 0.28, 0);
                alpha *= (float) (0.18 + 0.82 * c);
                scale *= 0.82 + 0.35 * c;
                color = brighten(color, 0.4 + 0.6 * c);
                glow = c > 0.3;
                glowLayers = c > 0.7 ? 3 : 1;
            }
            case DISCO -> {
                float hue = (float) ((Math.floor(tSec * 4) * 0.17 + glyph.pathPhase) % 1.0);
                double d = 0.5 + 0.5 * Math.sin(tSec * 10 + glyph.index);
                alpha *= (float) (0.4 + 0.6 * d);
                scale *= 0.88 + 0.22 * d;
                color = Color.getHSBColor(hue, 1f, 1f);
                glow = d > 0.7;
            }
            case AURORA -> {
                double a = 0.5 + 0.5 * Math.sin(tSec * 1.1 + glyph.pathPhase * Math.PI * 3);
                double a2 = 0.5 + 0.5 * Math.sin(tSec * 0.7 - glyph.pathPhase * Math.PI * 2);
                alpha *= (float) (0.35 + 0.55 * a);
                scale *= 0.9 + 0.16 * a2;
                float hue = (float) ((0.45 + 0.25 * a + glyph.pathPhase * 0.2) % 1.0);
                color = Color.getHSBColor(hue, 0.55f, 0.75f + 0.25f * (float) a);
                glow = true;
            }
            case SHIMMER -> {
                double sh = 0.5 + 0.5 * Math.sin(tSec * 9 + glyph.pathPhase * 20);
                alpha *= (float) (0.45 + 0.55 * sh);
                scale *= 0.93 + 0.14 * sh;
                color = brighten(color, 0.7 + 0.3 * sh);
                glow = sh > 0.75;
            }
            case ORBIT -> {
                rotExtra = tSec * 120 + glyph.pathPhase * 360;
                double o = 0.5 + 0.5 * Math.sin(tSec * 2 + glyph.pathPhase * 4);
                alpha *= (float) (0.55 + 0.45 * o);
                scale *= 0.9 + 0.15 * o;
            }
            case FIRE -> {
                double f = 0.5 + 0.5 * Math.sin(tSec * 11 + glyph.index * 2.3);
                double f2 = 0.5 + 0.5 * Math.sin(tSec * 17 + glyph.pathPhase * 9);
                alpha *= (float) (0.45 + 0.55 * f);
                scale *= 0.88 + 0.22 * f2;
                float hue = (float) (0.02 + 0.08 * f2);
                color = Color.getHSBColor(hue, 0.95f, 0.7f + 0.3f * (float) f);
                glow = true;
            }
            case LUXURY -> {
                double lux = 0.5 + 0.5 * Math.sin(tSec * 2.2 + glyph.pathPhase * Math.PI * 2);
                double sheen = chase(glyph, tSec, 0.35, 0.12, 0);
                alpha *= (float) (0.55 + 0.45 * Math.max(lux, sheen));
                scale *= 0.9 + 0.2 * sheen + 0.08 * lux;
                color = Color.getHSBColor(0.12f, 0.65f, 0.55f + 0.45f * (float) Math.max(lux, sheen));
                glow = true;
                glowLayers = 2;
            }
            case GLITCH -> {
                double gch = hash01(glyph.index, (int) Math.floor(tSec * 15));
                double on = gch > 0.55 ? 1.0 : 0.15;
                alpha *= (float) on;
                scale *= 0.85 + 0.3 * on;
                rotExtra = (gch - 0.5) * 40 * on;
                if (gch > 0.9) {
                    color = Color.getHSBColor((float) gch, 1f, 1f);
                }
            }
            case MIRROR_WAVE -> {
                double m1 = 0.5 + 0.5 * Math.sin(tSec * 2.8 - glyph.pathPhase * Math.PI * 4);
                double m2 = 0.5 + 0.5 * Math.sin(tSec * 2.8 + glyph.pathPhase * Math.PI * 4);
                double m = Math.max(m1, m2);
                alpha *= (float) (0.3 + 0.7 * m);
                scale *= 0.88 + 0.2 * m;
                rotExtra = (m1 - m2) * 14;
            }
            case RIPPLE -> {
                double center = frac(tSec * 0.45);
                double dist = Math.abs(glyph.pathPhase - center);
                dist = Math.min(dist, 1.0 - dist);
                double ring = Math.exp(-Math.pow((dist - 0.08) / 0.05, 2));
                alpha *= (float) (0.3 + 0.7 * ring);
                scale *= 0.88 + 0.28 * ring;
                glow = ring > 0.4;
            }
            case PRISM -> {
                float hue = (float) ((glyph.pathPhase + tSec * 0.2) % 1.0);
                double p = 0.5 + 0.5 * Math.sin(tSec * 3.5 + glyph.pathPhase * 10);
                alpha *= (float) (0.45 + 0.55 * p);
                scale *= 0.9 + 0.18 * p;
                color = Color.getHSBColor(hue, 0.85f, 0.85f + 0.15f * (float) p);
                glow = true;
            }
            case UNCHI_RYUSEIGUN -> {
                double h1 = chase(glyph, tSec, 1.2, 0.06, 0.00);
                double h2 = chase(glyph, tSec, 1.05, 0.06, 0.33);
                double h3 = chase(glyph, tSec, 1.35, 0.05, 0.67);
                double h4 = chase(glyph, tSec, 0.9, 0.05, 0.15);
                double head = Math.max(Math.max(h1, h2), Math.max(h3, h4));
                double t1 = chase(glyph, tSec, 1.2, 0.22, 0.00);
                double t2 = chase(glyph, tSec, 1.05, 0.22, 0.33);
                double t3 = chase(glyph, tSec, 1.35, 0.20, 0.67);
                double trail = Math.max(Math.max(t1, t2), t3) * 0.55;
                double v = Math.max(head, trail);
                alpha *= (float) (0.12 + 0.88 * v);
                scale *= 0.72 + 0.55 * head + 0.15 * trail;
                if (head > 0.55) {
                    color = Color.getHSBColor(0.10f, 0.25f, 1f);
                    glow = true;
                    glowLayers = 3;
                } else if (trail > 0.25) {
                    color = Color.getHSBColor(0.08f, 0.75f, 0.75f + 0.25f * (float) trail);
                    glow = true;
                } else {
                    color = brighten(color, 0.35);
                }
                rotExtra = (hash01(glyph.index, 7) - 0.5) * 20 * head;
            }
            case HYPER_UNCHI_BEAM -> {
                double beam = chase(glyph, tSec, 1.6, 0.14, 0);
                double pulse = 0.5 + 0.5 * Math.sin(tSec * 18);
                alpha *= (float) (0.2 + 0.8 * Math.max(beam, pulse * 0.35));
                scale *= 0.85 + 0.4 * beam;
                float hue = (float) ((0.75 + beam * 0.2 + tSec * 0.1) % 1.0);
                color = Color.getHSBColor(hue, 0.95f, 0.7f + 0.3f * (float) beam);
                glow = beam > 0.3;
                glowLayers = 2;
            }
            case DAI_BAKUHATSU -> {
                double boom = frac(tSec * 0.55);
                double dist = Math.abs(glyph.pathPhase - 0.5) * 2;
                double ring = Math.exp(-Math.pow((dist - boom * 1.2) / 0.08, 2));
                double flash = boom < 0.08 ? 1.0 - boom / 0.08 : 0;
                double v = Math.max(ring, flash * (1.0 - dist * 0.5));
                alpha *= (float) (0.2 + 0.8 * v);
                scale *= 0.8 + 0.55 * v;
                color = flash > 0.3
                        ? Color.WHITE
                        : Color.getHSBColor(0.05f, 0.9f, 0.6f + 0.4f * (float) v);
                glow = v > 0.4;
                glowLayers = 2;
            }
            case AMAGOI -> {
                double drop = hash01(glyph.index, (int) Math.floor(tSec * 6 + glyph.pathPhase * 10));
                double rain = drop > 0.72 ? 1.0 : 0.2 + 0.25 * Math.sin(tSec * 4 + glyph.index);
                alpha *= (float) rain;
                scale *= 0.88 + 0.2 * (drop > 0.72 ? 1.0 : 0.3);
                color = Color.getHSBColor(0.58f, 0.45f, 0.55f + 0.45f * (float) rain);
                glow = drop > 0.85;
            }
            case DENJIHA -> {
                double zap = hash01(glyph.index * 3, (int) Math.floor(tSec * 20));
                double wave = 0.5 + 0.5 * Math.sin(tSec * 14 - glyph.pathPhase * 20);
                double v = Math.max(wave * 0.7, zap > 0.88 ? 1.0 : 0);
                alpha *= (float) (0.3 + 0.7 * Math.max(wave, v));
                scale *= 0.9 + 0.25 * v;
                color = zap > 0.88
                        ? Color.WHITE
                        : Color.getHSBColor(0.15f, 0.9f, 0.85f + 0.15f * (float) wave);
                glow = true;
                rotExtra = (zap - 0.5) * 25;
            }
            case HAKAI_KOUSEN -> {
                double beam = chase(glyph, tSec, 1.4, 0.1, 0);
                double hum = 0.5 + 0.5 * Math.sin(tSec * 22);
                alpha *= (float) (0.25 + 0.75 * Math.max(beam, hum * 0.3));
                scale *= 0.86 + 0.35 * beam;
                color = Color.getHSBColor(0.78f, 0.85f, 0.55f + 0.45f * (float) beam);
                glow = beam > 0.35;
                glowLayers = 2;
            }
            case KAGEBUNSHIN -> {
                double twin = 0.5 + 0.5 * Math.sin(tSec * 5 + glyph.pathPhase * Math.PI * 2);
                double a1 = twin > 0.5 ? 1.0 : 0.2;
                double a2 = twin > 0.5 ? 0.25 : 1.0;
                alpha *= (float) Math.max(a1, a2) * (0.55 + 0.45 * twin);
                scale *= 0.9 + 0.12 * twin;
                color = brighten(color, 0.5 + 0.3 * twin);
            }
            case IWA_NADARE -> {
                double head = frac(tSec * 0.85);
                double d = glyph.pathPhase - head;
                if (d < 0) {
                    d += 1;
                }
                double crush = d < 0.15 ? 1.0 - d / 0.15 : 0.15;
                alpha *= (float) (0.25 + 0.75 * crush);
                scale *= 0.8 + 0.35 * crush;
                color = Color.getHSBColor(0.07f, 0.55f, 0.4f + 0.45f * (float) crush);
                rotExtra = (1.0 - crush) * 18;
            }
            case MEGA_FLASH -> {
                double cycle = frac(tSec * 0.4);
                double flash = cycle < 0.12 ? 1.0 : cycle < 0.35 ? (0.35 - cycle) / 0.23 : 0.2;
                double rainbow = cycle > 0.12 ? 0.5 + 0.5 * Math.sin(tSec * 6 + glyph.pathPhase * 8) : 0;
                alpha *= (float) (0.3 + 0.7 * Math.max(flash, rainbow * 0.8));
                scale *= 0.85 + 0.4 * flash + 0.1 * rainbow;
                if (flash > 0.6) {
                    color = Color.WHITE;
                    glow = true;
                    glowLayers = 3;
                } else {
                    float hue = (float) ((glyph.pathPhase + tSec * 0.3) % 1.0);
                    color = Color.getHSBColor(hue, 0.85f, 0.9f);
                    glow = true;
                }
            }
            case MONSTER_BALL -> {
                double spin = frac(tSec * 0.9 + glyph.pathPhase);
                boolean top = spin < 0.5;
                double click = 0.5 + 0.5 * Math.sin(tSec * 8);
                alpha *= (float) (0.45 + 0.55 * click);
                scale *= 0.9 + 0.15 * click;
                color = top
                        ? Color.getHSBColor(0.0f, 0.9f, 0.85f)
                        : Color.getHSBColor(0.0f, 0.0f, 0.95f);
                if (Math.abs(spin - 0.5) < 0.04) {
                    color = Color.getHSBColor(0.55f, 0.2f, 1f);
                    glow = true;
                }
            }
            case GAMING -> {
                double gc = chase(glyph, tSec, 0.75, 0.18, 0);
                alpha *= (float) (0.4 + 0.6 * gc);
                scale *= 0.9 + 0.2 * gc;
                float hue = (float) ((tSec * 0.45 + glyph.pathPhase) % 1.0);
                color = Color.getHSBColor(hue, 0.9f, 1f);
                glow = true;
                glowLayers = 2;
            }
            case EZ_DO_DANCE -> {
                double beat = tSec * 2.1667;
                double kick = Math.pow(0.5 + 0.5 * Math.sin(beat * Math.PI * 2), 2.2);
                double along = chase(glyph, tSec, 0.95, 0.22, 0);
                alpha *= (float) (0.35 + 0.65 * Math.max(kick, along));
                scale *= 0.82 + 0.28 * kick + 0.12 * along;
                rotExtra = Math.sin(beat * Math.PI * 2 + glyph.pathPhase * Math.PI * 2) * 12 * kick;
                float hue = (float) ((tSec * 0.55 + glyph.pathPhase * 0.7) % 1.0);
                color = Color.getHSBColor(hue, 0.92f, 1f);
                glow = true;
                glowLayers = 2;
            }
        }

        alpha = clamp01(alpha);
        scale = Math.max(0.05, scale);
        Color drawColor = withAlpha(color, alpha);

        AffineTransform old = g.getTransform();
        g.translate(glyph.x, glyph.y);
        g.rotate(Math.toRadians(glyph.baseRotDeg + rotExtra));
        g.scale(scale, scale);

        float fs = glyph.fontSize;
        if (animStyle == AnimStyle.EZ_DO_DANCE) {
            fs *= 1.12f;
        } else if (animStyle == AnimStyle.LUXURY || animStyle == AnimStyle.UNCHI_RYUSEIGUN) {
            fs *= 1.06f;
        }
        g.setFont(getFont().deriveFont(Font.BOLD, fs));
        var fm = g.getFontMetrics();
        int tw = fm.stringWidth(glyph.text);
        float tx = -tw / 2f;
        float ty = fm.getAscent() / 2.5f;

        if (glow || animStyle.isRare()) {
            for (int layer = glowLayers; layer >= 1; layer--) {
                float la = alpha * (0.12f / layer);
                g.setColor(withAlpha(color, la));
                float o = layer * 1.6f;
                g.drawString(glyph.text, tx + o, ty + o);
                g.drawString(glyph.text, tx - o * 0.5f, ty - o * 0.5f);
            }
        }
        g.setColor(drawColor);
        g.drawString(glyph.text, tx, ty);
        g.setTransform(old);
    }

    private double chase(Glyph glyph, double tSec, double speed, double width, double phaseOffset) {
        double head = frac(tSec * speed + phaseOffset);
        double phase = frac(glyph.pathPhase - head);
        double dist = Math.min(phase, 1.0 - phase) * 2.0;
        double v = 1.0 - Math.min(1.0, dist / Math.max(1e-6, width));
        return v * v;
    }

    private void paintBanner(Graphics2D g, double tSec) {
        Font font = getFont().deriveFont(Font.BOLD, 28f);
        g.setFont(font);
        var fm = g.getFontMetrics();
        int tw = fm.stringWidth(bannerText);
        int x = (getWidth() - tw) / 2;
        int y = 64;
        float pulse = (float) (0.85 + 0.15 * Math.sin(tSec * 7));
        int alpha = Math.min(255, Math.round(255 * bannerAlpha * pulse));
        Color c;
        if (animStyle == AnimStyle.EZ_DO_DANCE) {
            float hue = (float) ((tSec * 0.5) % 1.0);
            c = Color.getHSBColor(hue, 0.9f, 1f);
        } else if (animStyle == AnimStyle.LUXURY || animStyle == AnimStyle.UNCHI_RYUSEIGUN) {
            c = Color.getHSBColor(0.12f, 0.7f, 1f);
        } else if (animStyle == AnimStyle.DAI_BAKUHATSU) {
            c = Color.getHSBColor(0.05f, 0.9f, 1f);
        } else {
            c = new Color(255, 90, 200);
        }
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha));
        g.drawString(bannerText, x, y);
    }

    private static Color brighten(Color color, double amount) {
        float[] hsb = rgbToHsb(color);
        return Color.getHSBColor(hsb[0], hsb[1], Math.min(1f, (float) (hsb[2] * amount)));
    }

    private static float[] rgbToHsb(Color color) {
        return Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
    }

    private static Color withAlpha(Color color, float alpha) {
        return new Color(
                color.getRed(),
                color.getGreen(),
                color.getBlue(),
                Math.round(255 * clamp01(alpha)));
    }

    private static double frac(double v) {
        double r = v - Math.floor(v);
        return r < 0 ? r + 1.0 : r;
    }

    private static double hash01(int a, int b) {
        int x = a * 374761393 + b * 668265263;
        x = (x ^ (x >> 13)) * 1274126177;
        x ^= x >> 16;
        return (x & 0xffffff) / (double) 0xffffff;
    }

    private static float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }
}
