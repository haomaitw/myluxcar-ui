package app.myluxcar.ui;

/** 設計數值：色彩（DARK／LIGHT）、字級、圓角、間距與時間。單位為像素，以 1080 寬的中控為準。 */
public final class Tokens {
    private Tokens() {}

    public static final class DARK {
        private DARK() {}
        public static final int CLUSTER_BG = 0xFF0B0D12;
        public static final int CLUSTER_BG_EDGE = 0xFF06070B;
        public static final int DIAL_TOP = 0xFF181C25;
        public static final int DIAL_BOTTOM = 0xFF0B0D12;
        public static final int TRACK = 0xFF34333B;
        public static final int CENTER_BG = 0xFF0B0E13;
        public static final int CENTER_PANEL = 0xFF0E1117;
        public static final int CENTER_CARD = 0xFF161B24;
        public static final int CENTER_CARD_SELECTED = 0xFF1C2330;
        public static final int CENTER_CONTROL = 0xFF222934;
        public static final int CENTER_STROKE = 0xFF2A303B;
        public static final int SCRIM = 0xB3000000;
        public static final int TEXT_PRIMARY = 0xFFF2F2F5;
        public static final int TEXT_SECONDARY = 0xFFBDBCC5;
        public static final int TEXT_TERTIARY = 0xFF9C9BA6;
        public static final int TEXT_ON_ACTIVE = 0xFFFFFFFF;
        public static final int ACTIVE = 0xFF0A84EC;
        public static final int SWITCH_OFF = 0xFF4A505C;
        public static final int TEXT_ON_SWITCH_OFF = 0xFFF2F2F5;
        public static final int RING = 0xFF3DC8FF;
        public static final int LANE = 0xFF5FD4FF;
        public static final int ROAD = 0xFF2F6BD8;
        public static final int OK = 0xFF3BD16F;
        public static final int WARNING = 0xFFF5A524;
        public static final int CRITICAL = 0xFFFF5A5F;
        public static final int NEUTRAL = 0xFFBDBCC5;
        public static final int LIMIT_RING = 0xFFE5262E;
        public static final int LIMIT_FACE = 0xFFF7F7F7;
        public static final int OBJECT = 0xFF8FA3B8;
        public static final int PEDESTRIAN = 0xFFFFC266;
        public static final int NAV_MANEUVER = 0xFF00654F;
        public static final int GEAR_P = 0xFFFF5A5F;
        public static final int GEAR_R = 0xFFF5A524;
        public static final int GEAR_N = 0xFFBDBCC5;
        public static final int GEAR_D = 0xFF3BD16F;
        public static final int STATUS_GREEN = 0xFF3BD16F;
        public static final int STATUS_AMBER = 0xFFF5A524;
        public static final int STATUS_RED = 0xFFFF5A5F;
        public static final int CARD_GRAD_TOP = 0xFF1B212C;
        public static final int CARD_GRAD_BOTTOM = 0xFF0D1117;
        public static final int GLOW_A = 0xFF0A84EC;
        public static final int GLOW_B = 0xFF4CC9F0;
        public static final int GLOW_C = 0xFF2F6BFF;
    }

    public static final class LIGHT {
        private LIGHT() {}
        public static final int CLUSTER_BG = 0xFFE7EBF1;
        public static final int CLUSTER_BG_EDGE = 0xFFD9DFE7;
        public static final int DIAL_TOP = 0xFFFFFFFF;
        public static final int DIAL_BOTTOM = 0xFFE8EDF3;
        public static final int TRACK = 0xFFDCE2EA;
        public static final int CENTER_BG = 0xFFE6EBF0;
        public static final int CENTER_PANEL = 0xFFFFFFFF;
        public static final int CENTER_CARD = 0xFFF0F3F6;
        public static final int CENTER_CARD_SELECTED = 0xFFE6F0FB;
        public static final int CENTER_CONTROL = 0xFFE2E7ED;
        public static final int CENTER_STROKE = 0xFFDCE2EA;
        public static final int SCRIM = 0xB3000000;
        public static final int TEXT_PRIMARY = 0xFF141A22;
        public static final int TEXT_SECONDARY = 0xFF4A5363;
        public static final int TEXT_TERTIARY = 0xFF6B7484;
        public static final int TEXT_ON_ACTIVE = 0xFFFFFFFF;
        public static final int ACTIVE = 0xFF0A6FD0;
        public static final int SWITCH_OFF = 0xFFAEB7C3;
        public static final int TEXT_ON_SWITCH_OFF = 0xFF141A22;
        public static final int RING = 0xFF1E88E5;
        public static final int LANE = 0xFF1E88E5;
        public static final int ROAD = 0xFF2F6BD8;
        public static final int OK = 0xFF18733F;
        public static final int WARNING = 0xFF8F5300;
        public static final int CRITICAL = 0xFFB3262C;
        public static final int NEUTRAL = 0xFF5E6878;
        public static final int LIMIT_RING = 0xFFE5262E;
        public static final int LIMIT_FACE = 0xFFFFFFFF;
        public static final int OBJECT = 0xFF6B7C8F;
        public static final int PEDESTRIAN = 0xFFB26A00;
        public static final int NAV_MANEUVER = 0xFF00654F;
        public static final int GEAR_P = 0xFFB3262C;
        public static final int GEAR_R = 0xFF8F5300;
        public static final int GEAR_N = 0xFF5E6878;
        public static final int GEAR_D = 0xFF18733F;
        public static final int STATUS_GREEN = 0xFF17844A;
        public static final int STATUS_AMBER = 0xFFA86400;
        public static final int STATUS_RED = 0xFFC9302F;
        public static final int CARD_GRAD_TOP = 0xFFFFFFFF;
        public static final int CARD_GRAD_BOTTOM = 0xFFFFFFFF;
        public static final int GLOW_A = 0xFF0A6FD0;
        public static final int GLOW_B = 0xFF1E88E5;
        public static final int GLOW_C = 0xFF2F6BD8;
    }

    public static int pick(boolean light, int dark, int lightColor) { return light ? lightColor : dark; }

    public static final int SPACE_1 = 8;
    public static final int SPACE_2 = 12;
    public static final int SPACE_3 = 16;
    public static final int SPACE_4 = 24;
    public static final int SPACE_5 = 36;
    public static final int SPACE_6 = 48;

    public static final int RADIUS_BAR = 4;
    public static final int RADIUS_GEAR = 10;
    public static final int RADIUS_CHIP = 14;
    public static final int RADIUS_CARD = 30;
    public static final int RADIUS_PANEL = 28;
    public static final int RADIUS_PILL = 999;

    public static final int SIZE_TOUCH_MIN = 72;
    public static final int SIZE_TOUCH_PRIMARY = 120;
    public static final int SIZE_TELLTALE = 48;
    public static final int SIZE_DIAL_DIAMETER = 500;
    public static final int SIZE_QUICKKEY_WIDTH = 240;
    public static final int SIZE_GLOW_EDGE = 3;
    public static final int SIZE_GLOW_KEY = 4;
    public static final int SIZE_GLOW_PANEL = 150;

    public static final int DURATION_FAST = 160;
    public static final int DURATION_BASE = 380;
    public static final int DURATION_EXIT = 260;
    public static final int DURATION_SLOW = 520;
    public static final int DURATION_PRESS = 120;
    public static final int DURATION_RELEASE = 200;
    public static final int DURATION_OPEN = 220;
    public static final int DURATION_CLOSE = 180;
    public static final int DURATION_THEME_FADE = 350;
    public static final int DUR_RESPONSE_MAX = 250;
    public static final int DUR_GLOW_SURGE = 600;
    public static final int DUR_GLOW_BREATH = 2400;

    public static final int TYPE_CLUSTER_SPEED_XL = 180;
    public static final int TYPE_CLUSTER_SPEED_L = 140;
    public static final int TYPE_CLUSTER_SPEED_M = 108;
    public static final int TYPE_CLUSTER_VALUE = 46;
    public static final int TYPE_CLUSTER_LABEL = 36;
    public static final int TYPE_CLUSTER_CAPTION = 28;
    public static final int TYPE_CENTER_TITLE = 44;
    public static final int TYPE_CENTER_KEY = 38;
    public static final int TYPE_CENTER_CONTROL = 32;
    public static final int TYPE_CENTER_BODY = 28;
    public static final int TYPE_MIN_CENTER = 28;
}
