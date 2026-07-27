package com.unti.generator;

public enum AnimStyle {
    CLOCKWISE,
    COUNTERCLOCKWISE,
    BLINK,
    PULSE,
    WAVE,
    SPARKLE,
    RAINBOW_CHASE,
    DUAL_CHASE,
    STROBE,
    BREATH,
    NEON,
    CASCADE,
    TWINKLE,
    HEARTBEAT,
    COMET,
    DISCO,
    AURORA,
    SHIMMER,
    ORBIT,
    FIRE,
    LUXURY,
    GLITCH,
    MIRROR_WAVE,
    RIPPLE,
    PRISM,
    UNCHI_RYUSEIGUN,
    HYPER_UNCHI_BEAM,
    DAI_BAKUHATSU,
    AMAGOI,
    DENJIHA,
    HAKAI_KOUSEN,
    KAGEBUNSHIN,
    IWA_NADARE,
    MEGA_FLASH,
    MONSTER_BALL,
    EZ_DO_DANCE,
    GAMING;

    private static final AnimStyle[] COMMON = {
        CLOCKWISE,
        COUNTERCLOCKWISE,
        BLINK,
        PULSE,
        WAVE,
        SPARKLE,
        RAINBOW_CHASE,
        DUAL_CHASE,
        STROBE,
        BREATH,
        NEON,
        CASCADE,
        TWINKLE,
        HEARTBEAT,
        COMET,
        DISCO,
        AURORA,
        SHIMMER,
        ORBIT,
        FIRE,
        LUXURY,
        GLITCH,
        MIRROR_WAVE,
        RIPPLE,
        PRISM,
        UNCHI_RYUSEIGUN,
        HYPER_UNCHI_BEAM,
        DAI_BAKUHATSU,
        AMAGOI,
        DENJIHA,
        HAKAI_KOUSEN,
        KAGEBUNSHIN,
        IWA_NADARE,
        MEGA_FLASH,
        MONSTER_BALL
    };

    public static final long RARE_SPACE = 1_000_000_000_000L;

    public static int commonCount() {
        return COMMON.length;
    }

    public static AnimStyle fromSeed(long seed) {
        return COMMON[(int) Math.floorMod(seed, COMMON.length)];
    }

    public boolean isRare() {
        return this == EZ_DO_DANCE || this == GAMING;
    }

    public String labelJa() {
        return switch (this) {
            case CLOCKWISE -> "右回り";
            case COUNTERCLOCKWISE -> "左回り";
            case BLINK -> "点滅";
            case PULSE -> "パルス";
            case WAVE -> "ウェーブ";
            case SPARKLE -> "スパークル";
            case RAINBOW_CHASE -> "虹チェイス";
            case DUAL_CHASE -> "双方向チェイス";
            case STROBE -> "ストロボ";
            case BREATH -> "ブレス";
            case NEON -> "ネオン";
            case CASCADE -> "カスケード";
            case TWINKLE -> "トゥインクル";
            case HEARTBEAT -> "ハートビート";
            case COMET -> "コメット";
            case DISCO -> "ディスコ";
            case AURORA -> "オーロラ";
            case SHIMMER -> "シマー";
            case ORBIT -> "オービット";
            case FIRE -> "ファイア";
            case LUXURY -> "ラグジュアリー";
            case GLITCH -> "グリッチ";
            case MIRROR_WAVE -> "ミラーウェーブ";
            case RIPPLE -> "リップル";
            case PRISM -> "プリズム";
            case UNCHI_RYUSEIGUN -> "うんちりゅうせいぐん";
            case HYPER_UNCHI_BEAM -> "ハイパーうんちビーム";
            case DAI_BAKUHATSU -> "だいばくはつ";
            case AMAGOI -> "あまごい";
            case DENJIHA -> "でんじは";
            case HAKAI_KOUSEN -> "はかいこうせん";
            case KAGEBUNSHIN -> "かげぶんしん";
            case IWA_NADARE -> "いわなだれ";
            case MEGA_FLASH -> "メガシンカフラッシュ";
            case MONSTER_BALL -> "モンスターボール";
            case EZ_DO_DANCE -> "EZ DO DANCE";
            case GAMING -> "GAMING";
        };
    }
}
