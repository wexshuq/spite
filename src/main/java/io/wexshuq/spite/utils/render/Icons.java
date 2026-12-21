package io.wexshuq.spite.utils.render;

import io.wexshuq.spite.modules.Category;


public final class Icons {

    public static final String LOGO = "S";
    public static final String COMBAT = "C";
    public static final String MOVEMENT = "M";
    public static final String VISUALS = "V";
    public static final String PLAYER = "P";
    public static final String MISC = "B";


    public static final String HOUSE = "H";
    public static final String LAYOUT_GRID = "G";
    public static final String USERS = "U";
    public static final String SPARKLES = "A";
    public static final String SETTINGS = "T";
    public static final String SEARCH = "F";
    public static final String KEYBOARD = "K";
    public static final String MOUSE = "m";
    public static final String PALETTE = "p";
    public static final String SLIDERS_HORIZONTAL = "s";
    public static final String MENU = "=";
    public static final String POWER = "Q";


    public static final String X = "X";
    public static final String CHECK = "v";
    public static final String PLUS = "+";
    public static final String MINUS = "-";
    public static final String CHEVRON_LEFT = "<";
    public static final String CHEVRON_RIGHT = ">";
    public static final String CHEVRON_UP = "^";
    public static final String CHEVRON_DOWN = "_";
    public static final String ARROW_LEFT = "[";
    public static final String ARROW_RIGHT = "]";
    public static final String REFRESH_CW = "R";
    public static final String STAR = "*";
    public static final String TRIANGLE_ALERT = "!";
    public static final String INFO = "i";
    public static final String HELP = "?";
    public static final String BELL = "N";
    public static final String LOCK = "L";
    public static final String LOCK_OPEN = "l";


    public static final String ZAP = "Z";
    public static final String HEART = "h";
    public static final String SHIELD = "D";
    public static final String CROSSHAIR = "O";
    public static final String CLOCK = "t";
    public static final String ACTIVITY = "a";
    public static final String WIFI = "W";
    public static final String MONITOR = "E";
    public static final String GAUGE = "f";
    public static final String SERVER = "n";
    public static final String COMPASS = "c";
    public static final String GLOBE = "w";
    public static final String MAP_PIN = "d";
    public static final String RADAR = "r";
    public static final String TIMER = "b";
    public static final String BATTERY = "%";
    public static final String SIGNAL = "y";
    public static final String BACKPACK = "I";

    public static final String SWORD = "1";
    public static final String AXE = "2";
    public static final String PICKAXE = "3";
    public static final String BOW_ARROW = "4";
    public static final String GEM = "5";
    public static final String CROWN = "6";
    public static final String POTION = "7";
    public static final String APPLE = "8";
    public static final String FLAME = "9";
    public static final String SNOWFLAKE = "0";
    public static final String TARGET = "@";
    public static final String GHOST = "&";
    public static final String COINS = "$";
    public static final String BOX = "#";
    public static final String SUN = "Y";
    public static final String MOON = "J";
    public static final String WAVES = "~";
    public static final String CLOUD = ".";


    public static final String PENCIL = "e";
    public static final String UPLOAD = "u";
    public static final String DOWNLOAD = "j";
    public static final String FOLDER = "o";
    public static final String KEY = "k";
    public static final String SAVE = "z";
    public static final String TRASH = "x";
    public static final String COPY = "q";
    public static final String LINK = "/";
    public static final String CHAT = "g";
    public static final String SEND = ":";
    public static final String VOLUME = "(";
    public static final String MUTE = ")";
    public static final String HEADPHONES = "|";
    public static final String MUSIC = ",";
    public static final String CAMERA = "{";
    public static final String IMAGE = "}";
    public static final String MIC = ";";


    public static final String SWORDS = "\uE2B4";
    public static final String FOOTPRINTS = "\uE3B9";
    public static final String EYE = "\uE0BA";
    public static final String USER = "\uE19F";
    public static final String BOXES = "\uE2D0";
    public static final String GAMEPAD = "\uE0DF";
    public static final String AI_SPARK = "\uE900";


    public static final class Modules {
        public static final String AUTO_SPRINT = "\uE901";
        public static final String ESP = "\uE902";
        public static final String FULL_BRIGHT = "\uE903";
        public static final String HUD = "\uE904";

        private Modules() {}
    }

    public static String forCategory(Category category) {
        return switch (category) {
            case COMBAT -> COMBAT;
            case MOVEMENT -> MOVEMENT;
            case VISUALS -> VISUALS;
            case PLAYER -> PLAYER;
            case MISC -> MISC;
        };
    }

    private Icons() {}
}
