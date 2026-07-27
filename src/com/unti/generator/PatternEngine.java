package com.unti.generator;

import java.util.ArrayList;
import java.util.List;

public final class PatternEngine {
    public static final long PATTERN_SPACE = 2_400_000_000L;
    public static final int[] RADICES = {10, 12, 8, 5, 100, 100, 50};

    private static final String[] FAMILY_NAMES = {
        "アルキメデス螺旋",
        "同心円リング",
        "正多角形",
        "サイン波ウェーブ",
        "リサージュ",
        "フェルマー螺旋",
        "渦巻き銀河",
        "薔薇曲線",
        "スーパーフォーミュラ",
        "エピトロコイド"
    };

    private static final String[] DENSITY_LABELS = {
        "", "中心寄せ", "外周寄せ", "交互疎密", "ランダム風"
    };

    private static final String[] KANJI_NUM = {
        "", "一", "二", "三", "四", "五", "六", "七", "八", "九", "十", "十一", "十二"
    };

    private PatternEngine() {}

    public static PatternDims decode(long id) {
        long x = Math.floorMod(id, PATTERN_SPACE);
        int family = (int) (x % 10);
        x /= 10;
        int symmetry = (int) (x % 12);
        x /= 12;
        int harmonic = (int) (x % 8);
        x /= 8;
        int densityMode = (int) (x % 5);
        x /= 5;
        int paramA = (int) (x % 100);
        x /= 100;
        int paramB = (int) (x % 100);
        x /= 100;
        int twist = (int) (x % 50);
        return new PatternDims(family, symmetry, harmonic, densityMode, paramA, paramB, twist);
    }

    public static long encode(PatternDims d) {
        long id = d.twist;
        id = id * 100 + d.paramB;
        id = id * 100 + d.paramA;
        id = id * 5 + d.densityMode;
        id = id * 8 + d.harmonic;
        id = id * 12 + d.symmetry;
        id = id * 10 + d.family;
        return Math.floorMod(id, PATTERN_SPACE);
    }

    public static String synthesizeName(PatternDims dims) {
        int k = dims.symmetry + 1;
        StringBuilder name = new StringBuilder();
        if (k >= 2) {
            name.append(KANJI_NUM[k]).append("回対称・");
        }
        if (dims.harmonic >= 1) {
            name.append("第").append(KANJI_NUM[dims.harmonic + 1]).append("高調波・");
        }
        if (dims.twist >= 15) {
            name.append("ねじれ");
        }
        if (dims.densityMode >= 1 && dims.densityMode <= 4) {
            name.append(DENSITY_LABELS[dims.densityMode]);
        }
        name.append(FAMILY_NAMES[Math.min(dims.family, FAMILY_NAMES.length - 1)]);
        return name.toString();
    }

    public static int resolveCount(long n, Mulberry32 rand) {
        if (n < 30) {
            return 30 + (int) Math.floor(rand.next() * 91);
        }
        return (int) clamp(n, 30, 400);
    }

    public static List<Point2> generatePoints(long patternId, int count, Mulberry32 rand, double density) {
        PatternDims dims = decode(patternId);
        int k = dims.symmetry + 1;
        int baseCount = Math.max(8, (int) Math.ceil(count / (double) k));

        List<Point2> pts = generateFamilyPoints(dims.family, baseCount, dims, rand, density);
        pts = applyHarmonic(pts, dims.harmonic, dims.paramB);
        pts = applySymmetry(pts, dims.symmetry, count);
        pts = applyTwist(pts, dims.twist);
        pts = applyDensityMode(pts, dims.densityMode, count, rand);
        return pts;
    }

    public static List<Point2> layoutToViewport(
            List<Point2> points,
            double rotation,
            int width,
            int height) {
        if (points.isEmpty()) {
            return List.of();
        }
        double cosR = Math.cos(rotation);
        double sinR = Math.sin(rotation);
        List<Point2> rotated = new ArrayList<>(points.size());
        for (Point2 p : points) {
            rotated.add(new Point2(p.x * cosR - p.y * sinR, p.x * sinR + p.y * cosR));
        }

        double minX = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        for (Point2 p : rotated) {
            minX = Math.min(minX, p.x);
            maxX = Math.max(maxX, p.x);
            minY = Math.min(minY, p.y);
            maxY = Math.max(maxY, p.y);
        }
        double cx = (minX + maxX) / 2;
        double cy = (minY + maxY) / 2;
        double w = maxX - minX;
        double h = maxY - minY;
        if (w < 1e-6) w = 1;
        if (h < 1e-6) h = 1;

        int topPad = 100;
        int bottomPad = 24;
        int sidePad = 24;
        double usableW = Math.max(80, width - sidePad * 2);
        double usableH = Math.max(80, height - topPad - bottomPad);
        double margin = 0.08;
        double fitW = usableW * (1 - margin * 2);
        double fitH = usableH * (1 - margin * 2);
        double scale = Math.min(fitW / w, fitH / h);
        double originX = sidePad + usableW / 2;
        double originY = topPad + usableH / 2;

        List<Point2> out = new ArrayList<>(rotated.size());
        for (Point2 p : rotated) {
            out.add(new Point2(originX + (p.x - cx) * scale, originY + (p.y - cy) * scale));
        }
        return out;
    }

    private static double mapParam(int p, double lo, double hi) {
        return lo + (clamp(p, 0, 99) / 99.0) * (hi - lo);
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static long clamp(long v, long lo, long hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static List<Point2> generateFamilyPoints(
            int family, int count, PatternDims dims, Mulberry32 rand, double density) {
        int paramA = dims.paramA;
        int paramB = dims.paramB;
        int symmetry = dims.symmetry;
        return switch (family) {
            case 1 -> familyConcentricRings(count, paramA, paramB, density);
            case 2 -> familyRegularPolygon(count, paramA, paramB, density);
            case 3 -> familySineWaves(count, paramA, paramB, density);
            case 4 -> familyLissajous(count, paramA, paramB, density);
            case 5 -> familyFermat(count, paramA, paramB, density);
            case 6 -> familyGalaxy(count, paramA, paramB, density, rand);
            case 7 -> familyRose(count, paramA, paramB, density, symmetry);
            case 8 -> familySuperformula(count, paramA, paramB, density, symmetry);
            case 9 -> familyEpitrochoid(count, paramA, paramB, density);
            default -> familyArchimedean(count, paramA, paramB, density);
        };
    }

    private static List<Point2> familyArchimedean(int count, int paramA, int paramB, double density) {
        double turns = mapParam(paramA, 2.0, 6.5);
        double a = mapParam(paramB, 0.12, 0.40);
        double b = (0.07 + (paramA / 99.0) * 0.10) * density;
        List<Point2> pts = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            double t = i / (double) Math.max(1, count - 1);
            double theta = t * turns * Math.PI * 2;
            double r = a + b * theta;
            pts.add(new Point2(r * Math.cos(theta), r * Math.sin(theta)));
        }
        return pts;
    }

    private static List<Point2> familyConcentricRings(int count, int paramA, int paramB, double density) {
        int rings = 3 + (int) Math.floor(mapParam(paramA, 0, 9.999));
        double phase0 = mapParam(paramB, 0, Math.PI * 2);
        List<Point2> pts = new ArrayList<>();
        int[] weights = new int[rings];
        int weightSum = 0;
        for (int r = 0; r < rings; r++) {
            weights[r] = r + 1;
            weightSum += weights[r];
        }
        int assigned = 0;
        for (int r = 0; r < rings; r++) {
            int ringCount;
            if (r == rings - 1) {
                ringCount = Math.max(0, count - assigned);
            } else {
                int ideal = (int) Math.round((weights[r] / (double) weightSum) * count);
                ringCount = Math.min(count - assigned, Math.max(1, ideal));
                assigned += ringCount;
            }
            if (ringCount <= 0) continue;
            double radius = ((r + 1) / (double) rings) * (1.2 * density);
            double phase = phase0 + r * (paramB / 99.0) * 0.4;
            for (int i = 0; i < ringCount; i++) {
                double ang = phase + (i / (double) ringCount) * Math.PI * 2;
                pts.add(new Point2(radius * Math.cos(ang), radius * Math.sin(ang)));
            }
        }
        return pts.size() > count ? pts.subList(0, count) : pts;
    }

    private static List<Point2> familyRegularPolygon(int count, int paramA, int paramB, double density) {
        int sides = 3 + (int) Math.floor(mapParam(paramA, 0, 9.999));
        double radius = 1.0 * density;
        double rotation = mapParam(paramB, 0, Math.PI * 2);
        Point2[] verts = new Point2[sides];
        for (int i = 0; i < sides; i++) {
            double ang = rotation + (i / (double) sides) * Math.PI * 2 - Math.PI / 2;
            verts[i] = new Point2(radius * Math.cos(ang), radius * Math.sin(ang));
        }
        double[] edgeLens = new double[sides];
        double peri = 0;
        for (int i = 0; i < sides; i++) {
            Point2 a = verts[i];
            Point2 b = verts[(i + 1) % sides];
            edgeLens[i] = Math.hypot(b.x - a.x, b.y - a.y);
            peri += edgeLens[i];
        }
        List<Point2> pts = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            double d = (i / (double) count) * peri;
            int e = 0;
            while (e < sides - 1 && d > edgeLens[e]) {
                d -= edgeLens[e];
                e++;
            }
            double t = edgeLens[e] > 0 ? d / edgeLens[e] : 0;
            Point2 a = verts[e];
            Point2 b = verts[(e + 1) % sides];
            pts.add(new Point2(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t));
        }
        return pts;
    }

    private static List<Point2> familySineWaves(int count, int paramA, int paramB, double density) {
        int rows = 3 + (int) Math.floor(mapParam(paramA, 0, 3.999));
        double amp = mapParam(paramA, 0.22, 0.55) * density;
        double freq = mapParam(paramB, 1.4, 4.0);
        double phaseStep = mapParam(paramB, 0.2, Math.PI);
        List<Point2> pts = new ArrayList<>(count);
        int perRow = (int) Math.ceil(count / (double) rows);
        for (int row = 0; row < rows; row++) {
            double yBase = ((row / (double) Math.max(1, rows - 1)) - 0.5) * 2 * density;
            double phase = row * phaseStep;
            for (int i = 0; i < perRow && pts.size() < count; i++) {
                double t = i / (double) Math.max(1, perRow - 1);
                double x = (t - 0.5) * 2.4 * density;
                double y = yBase + Math.sin(t * Math.PI * 2 * freq + phase) * amp;
                pts.add(new Point2(x, y));
            }
        }
        return pts.size() > count ? pts.subList(0, count) : pts;
    }

    private static List<Point2> familyLissajous(int count, int paramA, int paramB, double density) {
        int a = 1 + (int) Math.floor(mapParam(paramA, 0, 7.999));
        int b = 1 + (int) Math.floor(mapParam(paramB, 0, 7.999));
        if (a == b) b = (b % 8) + 1;
        double delta = mapParam(paramB, 0, Math.PI);
        int cycles = 1 + (Math.min(a, b) % 3);
        double scale = 1.1 * density;
        List<Point2> pts = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            double t = (i / (double) count) * Math.PI * 2 * cycles;
            pts.add(new Point2(scale * Math.sin(a * t + delta), scale * Math.sin(b * t)));
        }
        return pts;
    }

    private static List<Point2> familyFermat(int count, int paramA, int paramB, double density) {
        double golden = Math.PI * (3 - Math.sqrt(5));
        double angleStep = golden * mapParam(paramB, 0.85, 1.15);
        double c = mapParam(paramA, 0.05, 0.11) * density;
        List<Point2> pts = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            double r = c * Math.sqrt(i + 1);
            double theta = i * angleStep;
            pts.add(new Point2(r * Math.cos(theta), r * Math.sin(theta)));
        }
        return pts;
    }

    private static List<Point2> familyGalaxy(
            int count, int paramA, int paramB, double density, Mulberry32 rand) {
        int arms = 2 + (int) Math.floor(mapParam(paramA, 0, 4.999));
        double wind = mapParam(paramB, 0.30, 0.85);
        double scale = 1.15 * density;
        double armOffset = (Math.PI * 2) / arms;
        List<Point2> pts = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            int arm = i % arms;
            double t = Math.floor(i / (double) arms)
                    / Math.max(1, Math.ceil(count / (double) arms) - 1);
            double r = Math.pow(Math.max(t, 0.001), 0.75) * scale;
            double theta = arm * armOffset + t * Math.PI * 2 * wind;
            double thick = (rand.next() - 0.5) * 0.12 * scale * (0.3 + t);
            double nx = -Math.sin(theta);
            double ny = Math.cos(theta);
            pts.add(new Point2(
                    r * Math.cos(theta) + nx * thick,
                    r * Math.sin(theta) + ny * thick));
        }
        return pts;
    }

    private static List<Point2> familyRose(
            int count, int paramA, int paramB, double density, int symmetry) {
        int k = symmetry + 1;
        double scale = mapParam(paramA, 0.7, 1.3) * density;
        double phase = mapParam(paramB, 0, Math.PI);
        double thetaMax = (k % 2 == 1 ? 1 : 2) * Math.PI * Math.max(1, Math.ceil(k / 2.0));
        List<Point2> pts = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            double t = i / (double) Math.max(1, count - 1);
            double theta = t * thetaMax + phase;
            double r = Math.abs(Math.cos(k * theta)) * scale + 0.02 * density;
            pts.add(new Point2(r * Math.cos(theta), r * Math.sin(theta)));
        }
        return pts;
    }

    private static List<Point2> familySuperformula(
            int count, int paramA, int paramB, double density, int symmetry) {
        int m = symmetry + 1;
        double a = 1;
        double b = 1;
        double n1 = mapParam(paramA, 0.25, 4.0);
        double n2 = mapParam(paramB, 0.4, 8.0);
        double n3 = mapParam(paramA, 0.4, 8.0) * 0.5 + mapParam(paramB, 0.2, 4.0) * 0.5;
        double scale = 1.0 * density;
        List<Point2> pts = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            double theta = (i / (double) count) * Math.PI * 2;
            double tt = m * theta / 4;
            double c = Math.abs(Math.cos(tt) / a);
            double s = Math.abs(Math.sin(tt) / b);
            double inner = Math.pow(c, n2) + Math.pow(s, n3);
            double r = scale * Math.pow(Math.max(inner, 1e-6), -1 / n1);
            double rr = clamp(r, 0.02 * density, 3.5 * density);
            pts.add(new Point2(rr * Math.cos(theta), rr * Math.sin(theta)));
        }
        return pts;
    }

    private static List<Point2> familyEpitrochoid(int count, int paramA, int paramB, double density) {
        double R = 1.0;
        int p = 2 + (int) Math.floor(mapParam(paramA, 0, 10.999));
        int q = 3 + (int) Math.floor(mapParam(paramB, 0, 12.999));
        int g = gcd(p, q);
        double rp = p / (double) g;
        double rq = q / (double) g;
        double r = R * (rp / (rp + rq + 2));
        double d = mapParam(paramA, 0.25, 0.95) * r + 0.08;
        int periods = Math.min(24, Math.max(1, (int) rq));
        double scale = density / (R + r + d);
        List<Point2> pts = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            double theta = (i / (double) count) * Math.PI * 2 * periods;
            double x = (R + r) * Math.cos(theta) - d * Math.cos(((R + r) / r) * theta);
            double y = (R + r) * Math.sin(theta) - d * Math.sin(((R + r) / r) * theta);
            pts.add(new Point2(x * scale, y * scale));
        }
        return pts;
    }

    private static int gcd(int a, int b) {
        a = Math.abs(a);
        b = Math.abs(b);
        while (b != 0) {
            int t = a % b;
            a = b;
            b = t;
        }
        return a == 0 ? 1 : a;
    }

    private static List<Point2> applyHarmonic(List<Point2> points, int harmonic, int paramB) {
        int n = harmonic + 1;
        double phi = mapParam(paramB, 0, Math.PI * 2);
        List<Point2> out = new ArrayList<>(points.size());
        for (Point2 p : points) {
            double theta = Math.atan2(p.y, p.x);
            double r = Math.hypot(p.x, p.y);
            r = r * (1 + 0.15 * Math.sin(n * theta + phi));
            if (r < 1e-8) r = 1e-8;
            out.add(new Point2(r * Math.cos(theta), r * Math.sin(theta)));
        }
        return out;
    }

    private static List<Point2> applySymmetry(List<Point2> basePoints, int symmetry, int totalCount) {
        int k = symmetry + 1;
        if (k == 1) {
            if (basePoints.size() == totalCount) {
                return new ArrayList<>(basePoints);
            }
            return resamplePolyline(basePoints, totalCount);
        }
        int perCopy = totalCount / k;
        int remainder = totalCount - perCopy * k;
        List<Point2> unit = resamplePolyline(basePoints, Math.max(1, perCopy + remainder));
        List<Point2> out = new ArrayList<>(totalCount);
        for (int s = 0; s < k; s++) {
            double ang = (s / (double) k) * Math.PI * 2;
            double cos = Math.cos(ang);
            double sin = Math.sin(ang);
            int n = s == 0 ? unit.size() : perCopy;
            for (int i = 0; i < n && out.size() < totalCount; i++) {
                Point2 p = unit.get(i);
                out.add(new Point2(p.x * cos - p.y * sin, p.x * sin + p.y * cos));
            }
        }
        while (out.size() < totalCount && !unit.isEmpty()) {
            Point2 p = unit.get(out.size() % unit.size());
            out.add(new Point2(p.x, p.y));
        }
        return out.size() > totalCount ? out.subList(0, totalCount) : out;
    }

    private static List<Point2> applyTwist(List<Point2> points, int twist) {
        if (twist <= 0 || points.isEmpty()) {
            return points;
        }
        double rMax = 0;
        for (Point2 p : points) {
            rMax = Math.max(rMax, p.hypot());
        }
        if (rMax < 1e-9) {
            return points;
        }
        double maxAng = (twist / 49.0) * Math.PI * 2;
        double sign = twist % 2 == 0 ? 1 : -1;
        List<Point2> out = new ArrayList<>(points.size());
        for (Point2 p : points) {
            double r = p.hypot();
            double ang = sign * maxAng * (r / rMax);
            double cos = Math.cos(ang);
            double sin = Math.sin(ang);
            out.add(new Point2(p.x * cos - p.y * sin, p.x * sin + p.y * cos));
        }
        return out;
    }

    private static List<Point2> applyDensityMode(
            List<Point2> points, int densityMode, int count, Mulberry32 rand) {
        if (points.isEmpty()) {
            return points;
        }
        if (densityMode == 0) {
            return resamplePolyline(points, count);
        }

        int n = points.size();
        double[] seg = new double[n];
        seg[0] = 0;
        for (int i = 1; i < n; i++) {
            seg[i] = seg[i - 1]
                    + Math.hypot(points.get(i).x - points.get(i - 1).x, points.get(i).y - points.get(i - 1).y);
        }
        double totalLen = seg[n - 1];
        if (totalLen < 1e-9) {
            List<Point2> pts = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                double a = (i / (double) count) * Math.PI * 2;
                pts.add(new Point2(0.05 * Math.cos(a), 0.05 * Math.sin(a)));
            }
            return pts;
        }

        double cx = 0;
        double cy = 0;
        for (Point2 p : points) {
            cx += p.x;
            cy += p.y;
        }
        cx /= n;
        cy /= n;
        double[] radii = new double[n];
        double rMax = 1e-9;
        for (int i = 0; i < n; i++) {
            radii[i] = Math.hypot(points.get(i).x - cx, points.get(i).y - cy);
            rMax = Math.max(rMax, radii[i]);
        }

        double[] weights = new double[n - 1];
        double wSum = 0;
        for (int i = 0; i < n - 1; i++) {
            double ds = seg[i + 1] - seg[i];
            double rNorm = ((radii[i] + radii[i + 1]) * 0.5) / rMax;
            double w;
            switch (densityMode) {
                case 1 -> w = ds * (1.2 - 0.95 * rNorm);
                case 2 -> w = ds * (0.25 + 0.95 * rNorm);
                case 3 -> {
                    double t = i / (double) Math.max(1, n - 2);
                    w = ds * (0.35 + 0.65 * (0.5 + 0.5 * Math.sin(t * Math.PI * 8)));
                }
                case 4 -> w = ds * (0.3 + rand.next() * 1.4);
                default -> w = ds;
            }
            w = Math.max(w, 1e-9);
            weights[i] = w;
            wSum += w;
        }

        List<Point2> out = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            double target = ((i + 0.5) / count) * wSum;
            double acc = 0;
            int idx = 0;
            while (idx < weights.length - 1 && acc + weights[idx] < target) {
                acc += weights[idx];
                idx++;
            }
            double local = (target - acc) / weights[idx];
            double t = clamp(local, 0, 1);
            Point2 a = points.get(idx);
            Point2 b = points.get(idx + 1);
            out.add(new Point2(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t));
        }
        return out;
    }

    private static List<Point2> resamplePolyline(List<Point2> points, int count) {
        if (count <= 0 || points.isEmpty()) {
            return List.of();
        }
        if (points.size() == 1) {
            Point2 p = points.get(0);
            List<Point2> out = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                double a = (i / (double) count) * Math.PI * 2;
                out.add(new Point2(p.x + 0.05 * Math.cos(a), p.y + 0.05 * Math.sin(a)));
            }
            return out;
        }
        int n = points.size();
        double[] seg = new double[n];
        seg[0] = 0;
        for (int i = 1; i < n; i++) {
            seg[i] = seg[i - 1]
                    + Math.hypot(points.get(i).x - points.get(i - 1).x, points.get(i).y - points.get(i - 1).y);
        }
        double total = seg[n - 1];
        if (total < 1e-9) {
            List<Point2> out = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                double a = (i / (double) count) * Math.PI * 2;
                out.add(new Point2(
                        points.get(0).x + 0.05 * Math.cos(a),
                        points.get(0).y + 0.05 * Math.sin(a)));
            }
            return out;
        }
        List<Point2> out = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            double target = (count == 1) ? 0 : (i / (double) (count - 1)) * total;
            int lo = 0;
            int hi = n - 1;
            while (lo < hi - 1) {
                int mid = (lo + hi) >> 1;
                if (seg[mid] < target) lo = mid;
                else hi = mid;
            }
            double span = seg[hi] - seg[lo];
            double t = span > 1e-12 ? (target - seg[lo]) / span : 0;
            Point2 a = points.get(lo);
            Point2 b = points.get(hi);
            out.add(new Point2(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t));
        }
        return out;
    }

    public static boolean verifyCodec() {
        long[] samples = {
            0, 1, 7, 42, 99, 123456789L, 999999999L, PATTERN_SPACE - 1
        };
        Mulberry32 pr = new Mulberry32(20260718);
        for (long id : samples) {
            if (encode(decode(id)) != Math.floorMod(id, PATTERN_SPACE)) {
                return false;
            }
        }
        for (int i = 0; i < 200; i++) {
            long id = (long) Math.floor(pr.next() * PATTERN_SPACE);
            if (encode(decode(id)) != id) {
                return false;
            }
        }
        long prod = 1;
        for (int r : RADICES) {
            prod *= r;
        }
        return prod == PATTERN_SPACE;
    }
}
