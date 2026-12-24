package app.glyphcast;

public final class Face {
  public static final int SIZE = 25;
  public static final int CLEAR = 0;
  public static final int PARTLY = 1;
  public static final int CLOUD = 2;
  public static final int FOG = 3;
  public static final int RAIN = 4;
  public static final int SNOW = 5;
  public static final int STORM = 6;
  public static final int SHOWERS = 7;
  public static final int HAIL = 8;
  public static final int SLEET = 9;
  public static final int SOLAR_ECLIPSE = 10;
  public static final int LUNAR_ECLIPSE = 11;
  public static final int KINDS = 12;
  public static final int WEATHER_ON_TOP = 0;
  public static final int TIME_ON_TOP = 1;
  public static final int ZIGZAG = 0; // battery styles
  public static final int DOTS = 1;
  public static final int LINE = 2;
  public static final int BLOCKS = 3;
  public static final int CELL = 4;
  public static final int DIGITS = 5; // the time itself, dimmed from the right
  public static final int BATTERY_STYLES = 6;
  public static final long FRAME = 500;
  public static final int MOON_PHASES = 8;
  private static final int[] NIGHT_SAMPLES = {CLEAR, PARTLY, SHOWERS};
  public static final int SAMPLES = KINDS + NIGHT_SAMPLES.length * MOON_PHASES; // day icons, then every moon phase per night sky

  // NASA eclipse tables (eclipse.gsfc.nasa.gov), greatest eclipse in TD (~1 min off UTC). Penumbral lunar eclipses left out.
  private static final long SOLAR_HALF = 2 * 60 * 60 * 1000L; // ponytail: global window, not checked against the local path
  private static final String[] SOLAR = {
    "2027-02-06T16:00:47Z", "2027-08-02T10:07:49Z", "2028-01-26T15:08:58Z", "2028-07-22T02:56:39Z", "2029-01-14T17:13:47Z",
    "2029-06-12T04:06:13Z", "2029-07-11T15:37:18Z", "2029-12-05T15:03:57Z", "2030-06-01T06:29:13Z", "2030-11-25T06:51:37Z",
    "2031-05-21T07:16:04Z", "2031-11-14T21:07:30Z", "2032-05-09T13:26:42Z", "2032-11-03T05:34:12Z", "2033-03-30T18:02:35Z",
    "2033-09-23T13:54:31Z", "2034-03-20T10:18:45Z", "2034-09-12T16:19:27Z", "2035-03-09T23:05:53Z", "2035-09-02T01:56:46Z",
    "2036-02-27T04:46:49Z", "2036-07-23T10:32:06Z", "2036-08-21T17:25:45Z", "2037-01-16T09:48:55Z", "2037-07-13T02:40:35Z",
    "2038-01-05T13:47:10Z", "2038-07-02T13:32:54Z", "2038-12-26T01:00:10Z", "2039-06-21T17:12:53Z", "2039-12-15T16:23:46Z",
    "2040-05-11T03:43:02Z", "2040-11-04T19:09:01Z"
  };
  // greatest eclipse and umbral (partial phase) duration in minutes
  private static final String[] LUNAR = {
    "2028-01-12T04:14:13Z 56", "2028-07-06T18:20:57Z 141", "2028-12-31T16:53:15Z 209", "2029-06-26T03:23:22Z 220",
    "2029-12-20T22:43:12Z 213", "2030-06-15T18:34:34Z 144", "2032-04-25T15:14:51Z 211", "2032-10-18T19:03:40Z 196",
    "2033-04-14T19:13:51Z 215", "2033-10-08T10:56:23Z 202", "2034-09-28T02:47:37Z 27", "2035-08-19T01:12:15Z 77",
    "2036-02-11T22:13:06Z 202", "2036-08-07T02:52:32Z 231", "2037-01-31T14:01:38Z 197", "2037-07-27T04:09:53Z 192",
    "2039-06-06T18:54:25Z 179", "2039-11-30T16:56:28Z 206", "2040-05-26T11:46:22Z 211", "2040-11-18T19:04:41Z 220"
  };
  private static final long[][] SOLAR_WINDOWS = windows(SOLAR); // parsed once: this is checked on every frame
  private static final long[][] LUNAR_WINDOWS = windows(LUNAR);

  private static final int[] HALF_WIDTHS = {3, 5, 7, 8, 9, 10, 10, 11, 11, 12, 12, 12, 12, 12, 12, 12, 11, 11, 10, 10, 9, 8, 7, 5, 3};
  private static final int TIME = 255;
  private static final int TEMP = 170;
  private static final int ICON = 210;
  private static final int SHADE = 140;
  private static final int BATTERY = 110;
  private static final int TRACK = 30;
  private static final int FAINT = 50;
  private static final int MOON_SIZE = 5;
  private static final double MOON_RADIUS = 2.4;
  private static final double NEW_MOON_DAY = 10962.76;
  private static final double SYNODIC_MONTH = 29.530588853;
  private static final int[][] BATTERY_ROW = {{}, {14, 10}, {14, 9}, {13, 9}}; // [rows][layout], between the weather and the time
  private static final int BATTERY_ALONE_ROW = 22;
  private static final int BATTERY_HALF = 8; // 17 LEDs; battery() also keeps it one LED clear of the rim
  // [battery in two or three rows, in one, no battery][layout]: without the battery the weather and the time close up around the centre
  private static final int[][] BAND_TOP = {{4, 12}, {4, 12}, {5, 11}};
  private static final int[][] TIME_TOP = {{17, 3}, {16, 4}, {15, 5}};
  private static final int GAP = 2;
  private static final int ROW_GAP = 3;
  private static final int STEP_DIGITS = 5;
  public static final int WIDE = 61;
  public static final int ROW_SPAN = 15; // cells down, at least, when in a row
  public static final int WIDGET_ICON = 2; // widget contents; 0 is the icon and the temperature
  public static final int WIDGET_RANGE = 1;
  public static final int WIDGET_TEMPERATURE = 3;
  public static final int WIDGET_NONE = 4; // no weather, only what goes under it
  public static final int[] WIDGET_SPANS = {25, 27, 15, 17, 11}; // cells across, at least, for each content
  private static final double MARGIN = 2.4; // cells from the centre of a dot to the edge
  private static final int SWEEP = 65;
  private static final int[] BAR_LEVELS = {TRACK, SWEEP, BATTERY}; // [charge()]
  private static final int[] CELL_LEVELS = {0, SWEEP, TEMP};
  private static final int[] DIGIT_LEVELS = {80, 150, TIME};
  private static final int LOW_BATTERY = 15;
  private static final int BLINK = 4;
  private static final int[] DROP_TOP = {0, 22}; // next to the weather: above it, or below it when the time is on top
  private static final int ALONE_ICON_TOP = 4;
  private static final int ALONE_TEMP_TOP = 14;
  private static final int DETAIL_TOP = 6;
  private static final int DETAIL_TOP_BATTERY = 3;
  private static final int DETAIL_STEP = 8;

  private static final String[][] BIG = {
    {".##.", "#..#", "#..#", "#..#", "#..#", "#..#", ".##."},
    {"..#.", ".##.", "..#.", "..#.", "..#.", "..#.", ".###"},
    {".##.", "#..#", "...#", "..#.", ".#..", "#...", "####"},
    {"###.", "...#", "...#", ".##.", "...#", "...#", "###."},
    {"..#.", ".##.", "#.#.", "#.#.", "####", "..#.", "..#."},
    {"####", "#...", "###.", "...#", "...#", "#..#", ".##."},
    {".##.", "#...", "#...", "###.", "#..#", "#..#", ".##."},
    {"####", "...#", "..#.", "..#.", ".#..", ".#..", ".#.."},
    {".##.", "#..#", "#..#", ".##.", "#..#", "#..#", ".##."},
    {".##.", "#..#", "#..#", ".###", "...#", "...#", ".##."}
  };

  private static final String[][] SMALL = {
    {"###", "#.#", "#.#", "#.#", "###"},
    {".#.", "##.", ".#.", ".#.", "###"},
    {"###", "..#", "###", "#..", "###"},
    {"###", "..#", ".##", "..#", "###"},
    {"#.#", "#.#", "###", "..#", "..#"},
    {"###", "#..", "###", "..#", "###"},
    {"###", "#..", "###", "#.#", "###"},
    {"###", "..#", ".#.", ".#.", ".#."},
    {"###", "#.#", "###", "#.#", "###"},
    {"###", "#.#", "###", "..#", "###"}
  };

  private static final String LETTERS = "ABCDEFGHIJLMNOPRSTUVWY/"; // the ones in the months and the days
  private static final String[][] LETTER = {
    {".#.", "#.#", "###", "#.#", "#.#"},
    {"##.", "#.#", "##.", "#.#", "##."},
    {"###", "#..", "#..", "#..", "###"},
    {"##.", "#.#", "#.#", "#.#", "##."},
    {"###", "#..", "##.", "#..", "###"},
    {"###", "#..", "##.", "#..", "#.."},
    {"###", "#..", "#.#", "#.#", "###"},
    {"#.#", "#.#", "###", "#.#", "#.#"},
    {"###", ".#.", ".#.", ".#.", "###"},
    {"..#", "..#", "..#", "#.#", "###"},
    {"#..", "#..", "#..", "#..", "###"},
    {"#...#", "##.##", "#.#.#", "#...#", "#...#"},
    {"#..#", "##.#", "#.##", "#..#", "#..#"},
    {"###", "#.#", "#.#", "#.#", "###"},
    {"###", "#.#", "###", "#..", "#.."},
    {"##.", "#.#", "##.", "#.#", "#.#"},
    {".##", "#..", ".#.", "..#", "##."},
    {"###", ".#.", ".#.", ".#.", ".#."},
    {"#.#", "#.#", "#.#", "#.#", "###"},
    {"#.#", "#.#", "#.#", "#.#", ".#."},
    {"#...#", "#...#", "#.#.#", "##.##", "#...#"},
    {"#.#", "#.#", ".#.", ".#.", ".#."},
    {"..#", "..#", ".#.", "#..", "#.."}
  };

  private static final String[][] EVENTS = { // tree, fireworks, crown, heart, pumpkin, egg, gift, bauble, snowman, glass, star, bat, ghost, rabbit
    {"...+...", "...#...", "..###..", "..#+#..", ".#####.", ".#+#+#.", "...#..."},
    {"...#...", ".+.#.+.", "..+.+..", "##.#.##", "..+.+..", ".+.#.+.", "...#..."},
    {".......", "#..#..#", "#..#..#", "##.#.##", "#######", "#+#+#+#", "#######"},
    {".##.##.", "#######", "#######", "#######", ".#####.", "..###..", "...#..."},
    {"...+...", ".##+##.", "#######", "#..#..#", "#######", "#.#.#.#", ".#####."},
    {"...#...", "..###..", ".+#+#+.", "#######", "+#+#+#+", "#######", ".#####."},
    {".##.##.", "..###..", "###+###", "###+###", "+++++++", "###+###", "###+###"},
    {"...+...", "..###..", ".#####.", "+#+#+#+", "#######", ".#####.", "..###.."},
    {"..+++..", "..#.#..", "..###..", ".#####.", "+##.##+", ".#####.", "..###.."},
    {"#.....#", "#+++++#", ".#+++#.", "..###..", "...#...", "...#...", "..###.."},
    {"...#...", "..###..", "#######", ".#####.", ".#####.", "##...##", "#.....#"},
    {".......", "#.....#", "##.#.##", "#######", "#######", "#.###.#", "...#..."},
    {"..###..", ".#####.", "##.#.##", "##.#.##", "#######", "#######", "#.#.#.#"},
    {".#...#.", ".#...#.", ".##.##.", ".#####.", "##.#.##", "###+###", ".#####."}
  };

  private static final String[] WALKER = {"..##..", "..##..", ".####.", "#.#...", "..#...", "..##..", ".#..#.", "#...##"};
  private static final String[] MINUS = {"..", "..", "##", "..", ".."};
  private static final String[] DROP = {".#.", "###", "###"};
  private static final String[] UP = {".#.", "###", ".#.", ".#.", ".#."};
  private static final String[] DOWN = {".#.", ".#.", ".#.", "###", ".#."};
  private static final String[] CELL_ICON = {".#.", "###", "###", "###", "###"};
  private static final String[] NIGHT_CLOUD = {
    ".........",
    ".........",
    ".........",
    ".........",
    "....##...",
    "...#--##.",
    "..#-----#",
    ".#------#",
    ".#######."
  };
  private static final String[] SHOWER_CLOUD = {
    ".........",
    ".........",
    "....##...",
    "...#--##.",
    "..#-----#",
    ".#------#",
    ".#######.",
    "...+..+..",
    "..+..+..."
  };
  private static final String[] SMALL_SUN = {"+.+.+", ".+++.", "+++++", ".+++.", "+.+.+"};

  private static final String[][] ICONS = {
    {
      "....+....",
      ".+.....+.",
      "...###...",
      "..#+++#..",
      "+.#+++#.+",
      "..#+++#..",
      "...###...",
      ".+.....+.",
      "....+...."
    },
    {
      ".+..+....",
      "..+++....",
      ".+++++...",
      "..++##...",
      ".+.#--##.",
      "..#-----#",
      ".#------#",
      ".#######.",
      "........."
    },
    {
      ".........",
      ".........",
      "....###..",
      ".##.#--#.",
      "#--#----#",
      "#-------#",
      ".#######.",
      ".........",
      "........."
    },
    {
      ".........",
      ".#######.",
      ".........",
      "..+++++++",
      ".........",
      "#######..",
      ".........",
      ".+++++++.",
      "........."
    },
    {
      "....###..",
      ".##.#--#.",
      "#--#----#",
      "#-------#",
      ".#######.",
      ".........",
      "...+..+..",
      "..+..+...",
      "........."
    },
    {
      "....###..",
      ".##.#--#.",
      "#--#----#",
      "#-------#",
      ".#######.",
      ".........",
      "..+...+..",
      ".+#+.+#+.",
      "..+...+.."
    },
    {
      "....###..",
      ".##.#--#.",
      "#--#----#",
      "#-------#",
      ".#######.",
      "....##...",
      "...##....",
      "....##...",
      "...#....."
    },
    behind(SHOWER_CLOUD, SMALL_SUN),
    {
      "....###..",
      ".##.#--#.",
      "#--#----#",
      "#-------#",
      ".#######.",
      ".........",
      ".+..+..+.",
      ".........",
      "..+...+.."
    },
    {
      "....###..",
      ".##.#--#.",
      "#--#----#",
      "#-------#",
      ".#######.",
      ".........",
      "..+...+..",
      ".+...+#+.",
      "......+.."
    },
    {
      "....#....",
      ".#.+++.#.",
      "..+---+..",
      ".+-----+.",
      "#+-----+#",
      ".+-----+.",
      "..+---+..",
      ".#.+++.#.",
      "....#...."
    },
    {
      "...###...",
      ".###++++.",
      ".##+++++.",
      "##+++++++",
      "#++++++++",
      "#++++++++",
      ".+++++++.",
      ".+++++++.",
      "...+++..."
    }
  };

  private Face() {}

  public static boolean led(int x, int y) {
    return y >= 0 && y < SIZE && Math.abs(x - SIZE / 2) <= HALF_WIDTHS[y];
  }

  public static int kind(int code) {
    if (code <= 1) return CLEAR;
    if (code == 2) return PARTLY;
    if (code == 3) return CLOUD;
    if (code == 45 || code == 48) return FOG;
    if (code >= 96) return HAIL;
    if (code == 95) return STORM;
    if (code == 56 || code == 57 || code == 66 || code == 67) return SLEET;
    if (code >= 80 && code <= 82) return SHOWERS;
    if ((code >= 71 && code <= 77) || code == 85 || code == 86) return SNOW;
    return RAIN;
  }

  // Solar eclipses show by day, lunar ones by night (the moon is up when the sun is down); -1 when none.
  public static int eclipse(long millis, boolean day) {
    for (long[] window : day ? SOLAR_WINDOWS : LUNAR_WINDOWS) {
      if (Math.abs(millis - window[0]) <= window[1]) return day ? SOLAR_ECLIPSE : LUNAR_ECLIPSE;
    }
    return -1;
  }

  // {greatest eclipse, half its duration}, in milliseconds
  private static long[][] windows(String[] entries) {
    long[][] windows = new long[entries.length][];
    for (int i = 0; i < entries.length; i++) {
      String[] parts = entries[i].split(" ");
      windows[i] = new long[] {java.time.Instant.parse(parts[0]).toEpochMilli(), parts.length == 1 ? SOLAR_HALF : Long.parseLong(parts[1]) * 30000L};
    }
    return windows;
  }

  public static double moonPhase(long millis) {
    double cycles = (millis / 86400000.0 - NEW_MOON_DAY) / SYNODIC_MONTH;
    return cycles - Math.floor(cycles);
  }

  public record Scene(int hour, int minute, Integer temperature, int kind, boolean day, double moon,
      int battery, boolean charging, boolean rainSoon, long tick, int layout, boolean twelve, boolean clock, boolean animate,
      boolean showTemperature, int batteryStyle) {}

  public static long interval(Scene scene) {
    if (scene.animate() && scene.temperature() != null && (moves(scene.kind(), scene.day()) || drop(scene))) return FRAME;
    if (scene.battery() < 0) return 0;
    if (scene.charging()) return FRAME;
    return scene.battery() <= LOW_BATTERY ? FRAME * BLINK : 0;
  }

  public static int[] draw(Scene scene) {
    return clip(compose(scene));
  }

  private static int[] compose(Scene scene) {
    int[] pixels = new int[SIZE * SIZE];
    int hour = scene.hour();
    int minute = scene.minute();
    int[] digits = {scene.twelve() && hour < 10 ? -1 : hour / 10, hour % 10, minute / 10, minute % 10}; // 12 h drops the leading zero
    Integer temperature = scene.temperature();
    boolean alone = temperature == null || !scene.clock();
    int rows = switch (scene.battery() < 0 ? DIGITS : scene.batteryStyle()) {
      case ZIGZAG -> 2;
      case CELL -> 3;
      case DIGITS -> 0;
      default -> 1;
    };
    if (temperature == null) { // the time alone, the battery right below it
      int top = (SIZE + 1 - BIG[0].length - (rows == 0 ? 0 : 1 + rows)) / 2; // centre the time, with the battery if shown
      clock(pixels, scene, digits, BIG, top);
      battery(pixels, scene, top + BIG[0].length + 1, rows);
      return pixels;
    }
    if (alone) battery(pixels, scene, BATTERY_ALONE_ROW, 1); // always one row: no room for more under the big temperature
    else if (rows > 0) battery(pixels, scene, BATTERY_ROW[rows][scene.layout()], rows);
    int kind = scene.kind();
    boolean drop = drop(scene);
    int dropLevel = scene.animate() && scene.tick() / 2 % 2 == 1 ? SHADE : ICON; // the rain alert pulses
    String[] icon = icon(kind, scene.day(), scene.moon());
    if (scene.animate()) icon = animate(icon, kind, scene.day(), scene.tick());
    String text = Integer.toString(Math.abs(temperature));
    int sign = temperature < 0 ? MINUS[0].length() + 1 : 0;
    if (alone) {
      if (drop) stamp(pixels, DROP, (SIZE - DROP[0].length()) / 2, 0, dropLevel);
      if (!scene.showTemperature()) { // the icon alone, in the middle of the matrix
        stamp(pixels, icon, (SIZE - icon[0].length()) / 2, (SIZE - icon.length) / 2, ICON);
        return pixels;
      }
      stamp(pixels, icon, (SIZE - icon[0].length()) / 2, ALONE_ICON_TOP, ICON);
      int width = sign + text.length() * (BIG[0][0].length() + 1) - 1;
      number(pixels, (SIZE - width) / 2, ALONE_TEMP_TOP, temperature, TEMP, BIG);
      return pixels;
    }
    int mode = Math.max(0, 2 - rows);
    int band = BAND_TOP[mode][scene.layout()];
    clock(pixels, scene, digits, SMALL, TIME_TOP[mode][scene.layout()]);
    if (drop) stamp(pixels, DROP, (SIZE - DROP[0].length()) / 2, DROP_TOP[scene.layout()], dropLevel);
    if (!scene.showTemperature()) { // the icon alone, centred in its band
      stamp(pixels, icon, (SIZE - icon[0].length()) / 2, band, ICON);
      return pixels;
    }
    int width = icon[0].length() + GAP + sign + text.length() * 4 - 1; // no degree sign: the minus always fits
    int x = (SIZE - width) / 2;
    stamp(pixels, icon, x, band, ICON);
    number(pixels, x + icon[0].length() + GAP, band + (icon.length - SMALL[0].length) / 2, temperature, TEMP, SMALL);
    return pixels;
  }

  // one gallery icon, centred; tick < 0 draws it still
  public static int[] sample(int index, long tick) {
    int night = index - KINDS;
    boolean day = night < 0;
    int kind = day ? index : NIGHT_SAMPLES[night / MOON_PHASES];
    String[] icon = icon(kind, day, day ? 0 : night % MOON_PHASES / (double) MOON_PHASES);
    if (tick >= 0) icon = animate(icon, kind, day, tick);
    int[] pixels = new int[SIZE * SIZE];
    stamp(pixels, icon, (SIZE - icon[0].length()) / 2, (SIZE - icon.length) / 2, ICON);
    return clip(pixels);
  }

  private static String[] icon(int kind, boolean day, double moon) {
    if (day) return ICONS[kind];
    if (kind == CLEAR) return centred(moon(moon, MOON_SIZE, MOON_RADIUS, '#'));
    String[] small = moon(moon, MOON_SIZE, MOON_RADIUS, '+');
    if (kind == PARTLY) return behind(NIGHT_CLOUD, small);
    return kind == SHOWERS ? behind(SHOWER_CLOUD, small) : ICONS[kind];
  }

  // the moon disc is as big as the sun's, centred in the 9 × 9 icon box
  private static String[] centred(String[] disc) {
    int size = ICONS[CLEAR].length;
    String pad = ".".repeat((size - disc.length) / 2);
    String[] rows = new String[size];
    java.util.Arrays.fill(rows, ".".repeat(size));
    for (int y = 0; y < disc.length; y++) rows[pad.length() + y] = pad + disc[y] + pad;
    return rows;
  }

  // nothing outside the round matrix
  private static int[] clip(int[] pixels) {
    for (int i = 0; i < pixels.length; i++) if (!led(i % SIZE, i / SIZE)) pixels[i] = 0;
    return pixels;
  }

  // The home screen widget. It is not the matrix, so it may use the corners; fit() says how big to draw it.
  public static int[] widget(int content, int kind, boolean day, double moon, boolean rain, int temperature, int max, int min) {
    int[] pixels = new int[SIZE * SIZE];
    String[] icon = icon(kind, day, moon);
    int center = SIZE / 2;
    String text = Integer.toString(Math.abs(temperature));
    int sign = temperature < 0 ? MINUS[0].length() + 1 : 0;
    if (content == WIDGET_RANGE) { // icon and temperature side by side, the high and the low below, the drop next to them
      int x = (SIZE - (icon[0].length() + GAP + sign + text.length() * 4 - 1)) / 2;
      stamp(pixels, icon, x, 2, ICON);
      number(pixels, x + icon[0].length() + GAP, 4, temperature, TIME, SMALL);
      extreme(pixels, UP, max, 12, TEMP);
      extreme(pixels, DOWN, min, 18, TEMP);
      if (rain) stamp(pixels, DROP, 21, 13, ICON);
      return pixels;
    }
    boolean showIcon = content != WIDGET_TEMPERATURE;
    boolean showTemperature = content != WIDGET_ICON;
    int height = (rain ? DROP.length + 1 : 0) + (showIcon ? icon.length + 1 : 0) + (showTemperature ? BIG[0].length + 1 : 0) - 1;
    int top = (SIZE - height) / 2;
    if (rain) {
      stamp(pixels, DROP, center - 1, top, ICON);
      top += DROP.length + 1;
    }
    if (showIcon) {
      stamp(pixels, icon, (SIZE - icon[0].length()) / 2, top, ICON);
      top += icon.length + 1;
    }
    if (showTemperature) number(pixels, (SIZE - sign - text.length() * 5 + 1) / 2, top, temperature, showIcon ? TEMP : TIME, BIG);
    return pixels;
  }

  // The same in a row, for a widget wider than it is tall: WIDE columns, SIZE rows.
  public static int[] widgetRow(int content, int kind, boolean day, double moon, boolean rain, int temperature, int max, int min) {
    int[] pixels = new int[WIDE * SIZE];
    String[] icon = icon(kind, day, moon);
    boolean range = content == WIDGET_RANGE;
    int size = icon.length;
    int temperatureWidth = width(temperature, BIG);
    int rangeWidth = UP[0].length() + 2 + Math.max(width(max, SMALL), width(min, SMALL));
    int total = size + ROW_GAP + temperatureWidth + (range ? ROW_GAP + rangeWidth : 0) + (rain ? ROW_GAP + DROP[0].length() : 0);
    int x = (WIDE - total) / 2;
    stamp(pixels, icon, x, 8, ICON);
    x += size + ROW_GAP;
    number(pixels, x, 9, temperature, range ? TIME : TEMP, BIG);
    x += temperatureWidth + ROW_GAP;
    if (range) {
      extreme(pixels, UP, max, x, 7, TEMP);
      extreme(pixels, DOWN, min, x, 13, TEMP);
      x += rangeWidth + ROW_GAP;
    }
    if (rain) stamp(pixels, DROP, x, 11, ICON);
    return pixels;
  }

  private static int width(int value, String[][] font) {
    return (value < 0 ? MINUS[0].length() + 1 : 0) + Integer.toString(Math.abs(value)).length() * (font[0][0].length() + 1) - 1;
  }

  // The biggest cell with which every dot stays inside a rounded rectangle, up to a limit that keeps small contents from
  // filling it. corner: radius of its corners; half the short side makes a circle or a pill.
  public static float fit(Grid grid, float width, float height, float corner, float limit) {
    float low = 0;
    float high = limit;
    if (fits(grid, width, height, corner, high)) return high;
    for (int i = 0; i < 20; i++) {
      float middle = (low + high) / 2;
      if (fits(grid, width, height, corner, middle)) low = middle;
      else high = middle;
    }
    return low;
  }

  private static boolean fits(Grid grid, float width, float height, float corner, float cell) {
    for (int i = 0; i < grid.pixels().length; i++) {
      if (grid.pixels()[i] == 0) continue;
      double x = (Math.abs(i % grid.columns() - (grid.columns() - 1) / 2.0) + MARGIN) * cell;
      double y = (Math.abs(i / grid.columns() - (grid.rows() - 1) / 2.0) + MARGIN) * cell;
      if (x > width / 2 || y > height / 2) return false;
      double right = Math.max(0, x - (width / 2 - corner));
      double down = Math.max(0, y - (height / 2 - corner));
      if (right > 0 && down > 0 && Math.hypot(right, down) > corner) return false;
    }
    return true;
  }

  // the icon in EVENTS for that day, -1 when there is nothing to celebrate; it changes with the day, never within it
  public static int event(java.time.LocalDate date) {
    int day = date.getMonthValue() * 100 + date.getDayOfMonth();
    if (day >= 1220 && day <= 1226) return new int[] {0, 6, 7, 8}[(day - 1220) % 4]; // Christmas
    if (day == 1231) return 9; // New Year's Eve
    if (day == 101) return 1; // New Year
    if (day == 105) return 10; // the star, on the eve of Epiphany
    if (day == 106) return 2;
    if (day == 214) return 3; // Valentine's Day
    if (day >= 1029 && day <= 1031) return new int[] {11, 12, 4}[day - 1029]; // Halloween
    long easter = java.time.temporal.ChronoUnit.DAYS.between(easter(date.getYear()), date);
    if (easter < -2 || easter > 1) return -1;
    return easter % 2 == 0 ? 5 : 13; // Good Friday to Easter Monday
  }

  // anonymous Gregorian algorithm
  static java.time.LocalDate easter(int year) {
    int a = year % 19;
    int b = year / 100;
    int c = year % 100;
    int h = (19 * a + b - b / 4 - (b - (b + 8) / 25 + 1) / 3 + 15) % 30;
    int l = (32 + 2 * (b % 4) + 2 * (c / 4) - h - c % 4) % 7;
    int m = (a + 11 * h + 22 * l) / 451;
    int day = h + l - 7 * m + 114;
    return java.time.LocalDate.of(year, day / 31, day % 31 + 1);
  }

  // lit or not, any number of columns
  public record Grid(int[] pixels, int columns) {
    public int rows() {
      return pixels.length / columns;
    }

    public boolean empty() {
      return java.util.Arrays.stream(pixels).allMatch(level -> level == 0);
    }
  }

  // an event icon (or -1) and a text of digits, spaces and LETTERS under the picture, both centred; the picture may be SIZE or WIDE columns
  public static Grid caption(int[] pixels, int event, String text) {
    int[] line = new int[WIDE * SIZE];
    int x = 0;
    if (event >= 0) {
      stamp(line, EVENTS[event], 0, 0, ICON);
      x = EVENTS[event][0].length() + GAP;
    }
    write(line, text, x, 1, TEMP); // centred on the event icon
    return under(new Grid(pixels, pixels.length / SIZE), line);
  }

  // a figure, bright while walking, and the steps under the picture; dim zeros on the left keep the line in place as they grow
  public static Grid steps(Grid picture, int steps, boolean walking) {
    int[] line = new int[WIDE * SIZE];
    stamp(line, WALKER, 0, 0, walking ? TIME : SHADE);
    String count = Integer.toString(steps);
    String zeros = "0".repeat(Math.max(0, STEP_DIGITS - count.length()));
    int x = write(line, zeros, WALKER[0].length() + GAP, 2, FAINT);
    write(line, count, x, 2, TEMP);
    return under(picture, line);
  }

  // returns where the next character goes
  private static int write(int[] line, String text, int x, int y, int level) {
    for (char c : text.toCharArray()) {
      if (c == ' ') {
        x += 2;
        continue;
      }
      String[] glyph = c >= '0' && c <= '9' ? SMALL[c - '0'] : LETTER[LETTERS.indexOf(c)];
      stamp(line, glyph, x, y, level);
      x += glyph[0].length() + 1;
    }
    return x;
  }

  private static Grid under(Grid picture, int[] line) {
    Grid bottom = crop(new Grid(line, WIDE));
    if (picture.empty()) return bottom;
    Grid top = crop(picture);
    int columns = Math.max(top.columns(), bottom.columns());
    int[] both = new int[columns * (top.rows() + GAP + bottom.rows())];
    copy(top, both, columns, 0);
    copy(bottom, both, columns, top.rows() + GAP);
    return new Grid(both, columns);
  }

  private static Grid crop(Grid grid) {
    int[] pixels = grid.pixels();
    int columns = grid.columns();
    int left = columns;
    int right = 0;
    int top = grid.rows();
    int bottom = 0;
    for (int i = 0; i < pixels.length; i++) {
      if (pixels[i] == 0) continue;
      left = Math.min(left, i % columns);
      right = Math.max(right, i % columns);
      top = Math.min(top, i / columns);
      bottom = Math.max(bottom, i / columns);
    }
    int width = right - left + 1;
    int[] cropped = new int[width * (bottom - top + 1)];
    for (int i = 0; i < cropped.length; i++) cropped[i] = pixels[(top + i / width) * columns + left + i % width];
    return new Grid(cropped, width);
  }

  private static void copy(Grid from, int[] to, int columns, int top) {
    int left = (columns - from.columns()) / 2;
    for (int i = 0; i < from.pixels().length; i++) to[(top + i / from.columns()) * columns + left + i % from.columns()] = from.pixels()[i];
  }

  // two dashes, for when there is no recent weather
  public static int[] unknown() {
    int[] pixels = new int[SIZE * SIZE];
    int top = (SIZE - MINUS.length) / 2;
    stamp(pixels, MINUS, SIZE / 2 - 3, top, TEMP);
    stamp(pixels, MINUS, SIZE / 2 + 2, top, TEMP);
    return pixels;
  }

  // battery: -1 leaves it out
  public static int[] detail(int max, int min, int battery) {
    int[] pixels = new int[SIZE * SIZE];
    int top = battery < 0 ? DETAIL_TOP : DETAIL_TOP_BATTERY;
    int step = battery < 0 ? DETAIL_STEP : DETAIL_STEP - 1;
    extreme(pixels, UP, max, top, TIME);
    extreme(pixels, DOWN, min, top + step, TEMP);
    if (battery >= 0) extreme(pixels, CELL_ICON, battery, top + step * 2, BATTERY);
    return clip(pixels);
  }

  private static void extreme(int[] pixels, String[] arrow, int value, int top, int level) {
    int sign = value < 0 ? MINUS[0].length() + 1 : 0;
    int width = arrow[0].length() + 2 + sign + Integer.toString(Math.abs(value)).length() * 4 - 1;
    extreme(pixels, arrow, value, (SIZE - width) / 2, top, level);
  }

  private static void extreme(int[] pixels, String[] arrow, int value, int x, int top, int level) {
    stamp(pixels, arrow, x, top, level);
    number(pixels, x + arrow[0].length() + 2, top, value, level, SMALL);
  }

  private static void number(int[] pixels, int x, int top, int value, int level, String[][] font) {
    if (value < 0) {
      stamp(pixels, MINUS, x, top + (font[0].length - MINUS.length) / 2, level);
      x += MINUS[0].length() + 1;
    }
    for (char c : Integer.toString(Math.abs(value)).toCharArray()) {
      stamp(pixels, font[c - '0'], x, top, level);
      x += font[0][0].length() + 1;
    }
  }

  private static String[] moon(double phase, int size, double radius, char light) {
    String[] rows = new String[size];
    double edge = Math.cos(2 * Math.PI * phase);
    for (int y = 0; y < size; y++) {
      StringBuilder row = new StringBuilder();
      double dy = y - size / 2;
      double reach = Math.sqrt(Math.max(0, radius * radius - dy * dy));
      for (int x = 0; x < size; x++) {
        double dx = x - size / 2;
        boolean lit = phase < 0.5 ? dx > reach * edge : dx < -reach * edge;
        row.append(Math.abs(dx) > reach ? '.' : lit ? light : '-');
      }
      rows[y] = row.toString();
    }
    return rows;
  }

  private static boolean drop(Scene scene) {
    return scene.rainSoon() && (scene.kind() < RAIN || scene.kind() > SLEET);
  }

  public static boolean sampleMoves(int index) {
    return index < KINDS ? moves(index, true) : moves(NIGHT_SAMPLES[(index - KINDS) / MOON_PHASES], false);
  }

  private static boolean moves(int kind, boolean day) {
    return (kind >= FOG && kind <= SLEET) || (kind == CLEAR && day);
  }

  // One small step per frame: rays twinkle, fog drifts, the bolt flickers, rain, hail and sleet fall, snow falls slower.
  private static String[] animate(String[] icon, int kind, boolean day, long tick) {
    if (!moves(kind, day)) return icon;
    String[] rows = icon.clone();
    boolean odd = tick / 2 % 2 == 1;
    if (kind == CLEAR) {
      int[][] rays = odd ? new int[][] {{1, 1}, {7, 1}, {1, 7}, {7, 7}} : new int[][] {{4, 0}, {0, 4}, {8, 4}, {4, 8}};
      for (int[] ray : rays) {
        char[] row = rows[ray[1]].toCharArray();
        row[ray[0]] = '-';
        rows[ray[1]] = new String(row);
      }
      return rows;
    }
    if (kind == FOG) {
      if (!odd) return rows;
      for (int y = 1; y < rows.length; y += 2) {
        String row = rows[y];
        rows[y] = y % 4 == 1 ? "." + row.substring(0, row.length() - 1) : row.substring(1) + ".";
      }
      return rows;
    }
    int base = 0;
    for (int y = 0; y < rows.length; y++) if (rows[y].contains("#######")) base = y;
    if (kind == STORM) {
      if (tick % 4 == 3) for (int y = base + 1; y < rows.length; y++) rows[y] = rows[y].replace('#', '.');
      return rows;
    }
    int fall = rows.length - base - 1;
    int step = (int) ((kind == SNOW ? tick / 2 : tick) % fall);
    for (int y = 0; y < fall; y++) rows[base + 1 + (y + step) % fall] = icon[base + 1 + y];
    return rows;
  }

  // the sun or moon peeks out from the top-left corner; the cloud's faint fill hides what is behind it
  private static String[] behind(String[] cloud, String[] back) {
    String[] rows = new String[cloud.length];
    for (int y = 0; y < cloud.length; y++) {
      char[] row = cloud[y].toCharArray();
      for (int x = 0; y < back.length && x < back[y].length(); x++) if (row[x] == '.') row[x] = back[y].charAt(x);
      rows[y] = new String(row);
    }
    return rows;
  }

  // 3 rows: a battery outline that fills up; 2: a zigzag, even LEDs on the first row and odd ones on the second;
  // 1: every other LED, four blocks, or all of them for the other styles; 0: nothing, the time shows it
  private static void battery(int[] pixels, Scene scene, int row, int rows) {
    if (scene.battery() < 0 || rows == 0) return;
    int style = scene.batteryStyle();
    int half = BATTERY_HALF;
    for (int y = row; y < row + rows; y++) half = Math.min(half, HALF_WIDTHS[y] - 1); // keep one LED clear of the rim
    int length = half * 2 + 1;
    int left = SIZE / 2 - half;
    if (rows == 3) {
      for (int y = 0; y < rows; y++) {
        for (int x = 0; x < length; x++) {
          boolean tip = x == length - 1;
          boolean inner = y == 1 && x > 0 && x < length - 2;
          if (tip ? y == 1 : !inner) pixels[(row + y) * SIZE + left + x] = FAINT;
          else if (inner) pixels[(row + y) * SIZE + left + x] = CELL_LEVELS[charge(scene, x - 1, length - 3)];
        }
      }
      return;
    }
    if (rows == 1 && style == BLOCKS) {
      int size = (length - 3) / 4;
      left = SIZE / 2 - (size * 4 + 3) / 2;
      for (int i = 0; i < size * 4; i++) pixels[row * SIZE + left + i + i / size] = BAR_LEVELS[charge(scene, i, size * 4)];
      return;
    }
    int step = rows == 1 && (style == DOTS || style == ZIGZAG) ? 2 : 1;
    for (int i = 0; i < length; i += step) pixels[(row + i % rows) * SIZE + left + i] = BAR_LEVELS[charge(scene, i, length)];
  }

  // state of LED i of a bar: 0 empty, 1 swept while charging, 2 charged; the charged part blinks when low
  private static int charge(Scene scene, int i, int length) {
    int lit = Math.max(1, Math.round(Math.min(100, scene.battery()) * length / 100f));
    if (i < lit) return !scene.charging() && scene.battery() <= LOW_BATTERY && scene.tick() / BLINK % 2 == 1 ? 0 : 2;
    return scene.charging() && i < lit + (int) (scene.tick() % (length - lit + 1)) ? 1 : 0;
  }

  private static void clock(int[] pixels, Scene scene, int[] digits, String[][] font, int top) {
    int width = font[0][0].length();
    int height = font[0].length;
    int first = digits[0] < 0 ? 1 : 0;
    int length = (4 - first) * (width + 1) + 1;
    int left = (SIZE - length) / 2;
    int x = left;
    for (int i = first; i < 4; i++) {
      if (i == 2) {
        pixels[(top + height / 2 - 1) * SIZE + x] = TIME;
        pixels[(top + height / 2 + 1) * SIZE + x] = TIME;
        x += 2;
      }
      stamp(pixels, font[digits[i]], x, top, TIME);
      x += width + 1;
    }
    if (scene.battery() < 0 || scene.batteryStyle() != DIGITS) return;
    for (int y = top; y < top + height; y++) {
      for (int i = 0; i < length; i++) {
        int led = y * SIZE + left + i;
        if (pixels[led] > 0) pixels[led] = DIGIT_LEVELS[charge(scene, i, length)];
      }
    }
  }

  // always SIZE rows; only the wide widget has more columns
  private static void stamp(int[] pixels, String[] rows, int left, int top, int level) {
    int columns = pixels.length / SIZE;
    for (int y = 0; y < rows.length; y++) {
      for (int x = 0; x < rows[y].length(); x++) {
        char c = rows[y].charAt(x);
        if (c == '.' || left + x < 0 || left + x >= columns || top + y < 0 || top + y >= SIZE) continue;
        pixels[(top + y) * columns + left + x] = c == '+' ? SHADE : c == '-' ? FAINT : level;
      }
    }
  }
}
