package app.glyphcast;

// Plain-Java checks for the renderer; build.mjs runs them before packaging.
public final class FaceCheck {
  private static final long FULL_MOON = 1706205240000L; // 2024-01-25 17:54 UTC

  public static void main(String[] args) {
    int leds = 0;
    for (int y = 0; y < Face.SIZE; y++) for (int x = 0; x < Face.SIZE; x++) if (Face.led(x, y)) leds++;
    check(leds == 489, "LED count " + leds);

    check(Face.kind(0) == Face.CLEAR && Face.kind(2) == Face.PARTLY && Face.kind(3) == Face.CLOUD && Face.kind(45) == Face.FOG
        && Face.kind(61) == Face.RAIN && Face.kind(73) == Face.SNOW && Face.kind(95) == Face.STORM && Face.kind(81) == Face.SHOWERS
        && Face.kind(99) == Face.HAIL && Face.kind(66) == Face.SLEET && Face.kind(86) == Face.SNOW, "weather codes");

    long total = java.time.Instant.parse("2027-08-02T10:07:49Z").toEpochMilli();
    long blood = java.time.Instant.parse("2028-12-31T16:53:15Z").toEpochMilli();
    check(Face.eclipse(total, true) == Face.SOLAR_ECLIPSE && Face.eclipse(total + 3600000, true) == Face.SOLAR_ECLIPSE, "solar eclipse");
    check(Face.eclipse(total, false) == -1 && Face.eclipse(total + 3 * 3600000, true) == -1, "solar eclipse window");
    check(Face.eclipse(blood, false) == Face.LUNAR_ECLIPSE && Face.eclipse(blood, true) == -1, "lunar eclipse");
    check(Face.eclipse(blood + 2 * 3600000, false) == -1, "lunar eclipse window");

    double phase = Face.moonPhase(FULL_MOON);
    check(Math.abs(phase - 0.5) < 0.03, "moon phase " + phase);

    int[] north = Face.draw(new Face.Scene(23, 0, 8, Face.CLEAR, false, 0.2, -1, false, false, 0, Face.WEATHER_ON_TOP, false, false, false, false, Face.ZIGZAG));
    int[] south = Face.draw(new Face.Scene(23, 0, 8, Face.CLEAR, false, 1 - 0.2, -1, false, false, 0, Face.WEATHER_ON_TOP, false, false, false, false, Face.ZIGZAG));
    for (int i = 0; i < north.length; i++) {
      check(north[i] == south[i / Face.SIZE * Face.SIZE + Face.SIZE - 1 - i % Face.SIZE], "the southern moon mirrors the northern one");
    }

    for (int layout : new int[] {Face.WEATHER_ON_TOP, Face.TIME_ON_TOP}) {
      for (Integer temperature : new Integer[] {null, -40, -5, 0, 21, 104}) {
        for (int kind = Face.CLEAR; kind < Face.KINDS; kind++) {
          for (int battery : new int[] {-1, 0, 10, 100}) {
            for (boolean clock : new boolean[] {true, false}) {
              inside(Face.draw(new Face.Scene(23, 59, temperature, kind, kind % 2 == 0, 0.3, battery, battery == 10, true, 3, layout, false, clock, false, true, Face.ZIGZAG)));
              for (int tick = 0; tick < 8; tick++) {
                inside(Face.draw(new Face.Scene(23, 59, temperature, kind, kind % 2 == 0, 0.3, battery, false, true, tick, layout, false, clock, true, true, Face.ZIGZAG)));
              }
            }
          }
        }
      }
    }
    for (int content = 0; content <= Face.WIDGET_TEMPERATURE; content++) {
      for (int temperature : new int[] {-40, -5, 0, 21, 104}) {
        for (int kind = Face.CLEAR; kind < Face.KINDS; kind++) {
          for (boolean rain : new boolean[] {true, false}) {
            int[] widget = Face.widget(content, kind, kind % 2 == 0, 0.4, rain, temperature, 104, -40);
            check(java.util.Arrays.stream(widget).anyMatch(level -> level > 0), "widget " + content + " is empty");
            for (String date : new String[] {"", "28/12", "28 MAY", "WED 28 MAY"}) {
              for (int event = -1; event < 14; event += 7) {
                for (boolean row : new boolean[] {true, false}) {
                  if (row && content > Face.WIDGET_RANGE) continue;
                  int[] picture = row ? Face.widgetRow(content, kind, kind % 2 == 0, 0.4, rain, temperature, 104, -40) : widget;
                  boolean plain = date.isEmpty() && event < 0;
                  Face.Grid grid = plain ? new Face.Grid(picture, picture.length / Face.SIZE) : Face.caption(new Face.Grid(picture, picture.length / Face.SIZE), event, date);
                  check(plain || lit(grid.pixels()) > lit(picture) + 10, "the date or the event is missing or covers the weather");
                  int before = lit(grid.pixels());
                  if (kind % 2 == 0) grid = Face.steps(grid, kind == 0 ? 0 : 123456, kind % 4 == 0);
                  check(kind % 2 != 0 || lit(grid.pixels()) > before + 25, "the steps are missing");
                  // height 1, corners from a rounded square to a pill
                  float width = row ? 2 : 1;
                  for (float corner : new float[] {0.18f, 0.5f}) {
                    float cell = Face.fit(grid, width, 1, corner, 1 / 15f);
                    check(cell > 1 / 75f, "widget " + content + " gets too small: " + 1 / cell + " cells, row " + row + " temperature " + temperature + " " + date);
                  }
                }
              }
            }
          }
        }
      }
    }
    for (String month : "JAN FEB MAR APR MAY JUN JUL AUG SEP OCT NOV DEC ENE ABR AGO DIC SUN MON TUE WED THU FRI SAT DOM LUN MIE JUE VIE SAB".split(" ")) Face.caption(new Face.Grid(Face.unknown(), Face.SIZE), -1, "30 " + month); // every letter exists
    String[] days = {"2026-12-24 0", "2026-12-20 0", "2026-12-25 6", "2026-12-26 7", "2026-12-23 8", "2026-12-31 9", "2027-01-01 1", "2027-01-05 10", "2027-01-06 2", "2027-02-14 3", "2026-10-29 11", "2026-10-30 12", "2026-10-31 4", "2027-03-28 5", "2027-03-26 5", "2027-03-27 13", "2027-03-29 13", "2027-03-30 -1",
        "2028-04-16 5", "2030-04-21 5", "2026-12-27 -1", "2027-07-15 -1"};
    for (String day : days) check(Face.event(java.time.LocalDate.parse(day.split(" ")[0])) == Integer.parseInt(day.split(" ")[1]), "event on " + day);
    inside(Face.unknown());
    int[] blank = new int[Face.SIZE * Face.SIZE]; // widgets without the weather
    check(new Face.Grid(blank, Face.SIZE).empty(), "nothing is not empty");
    Face.Grid date = Face.caption(new Face.Grid(blank, Face.SIZE), -1, "24/12");
    check(date.rows() == 5 && Face.steps(new Face.Grid(blank, Face.SIZE), 0, true).rows() == 8 && Face.steps(date, 0, true).rows() == 15, "a gap is left for the hidden weather");
    check(text("\u4f60 \ud83d\ude00 ").empty() && text("").empty(), "text the font cannot write is left out");
    check(java.util.Arrays.equals(shape(text("jos\u00e9")), shape(text("jose"))), "accents are simplified");
    int[] big8 = new int[Face.PICTURE * Face.SHRINK * Face.PICTURE * Face.SHRINK];
    java.util.Arrays.fill(big8, 0xFF102030);
    Face.Grid square = Face.shrink(big8);
    check(square.pixels()[60] == (Face.COLORED | 0x102030), "the emojis keep their color");
    java.util.Arrays.fill(big8, 0xFFFFFFFF);
    check(Face.shrink(big8).pixels()[60] == 255, "other alphabets take the color of the text");
    int[] emoji = Face.text("a\ud83d\ude00b", missing -> square).pixels();
    check(java.util.Arrays.stream(emoji).filter(dot -> dot >= Face.COLORED).count() == 121 && parts(emoji, Face.TEXT) > 10, "an emoji between letters");
    String font = "ABCDEFGHIJKLMN\u00d1OPQRSTUVWXYZ0123456789/.,:!?-+'%&\u00b0()#\u00a1\u00bf\u2764abcdefghijklmnopqrstuvwxyz\u00f1";
    java.util.Set<String> shapes = new java.util.HashSet<>();
    for (char c : font.toCharArray()) {
      Face.Grid glyph = text("" + c);
      check(!glyph.empty(), "no dots for " + c);
      check(c == '0' || shapes.add(java.util.Arrays.toString(glyph.pixels())), "two characters look like " + c); // 0 is an O
    }
    for (int content : new int[] {Face.WIDGET_ICON, Face.WIDGET_TEMPERATURE, Face.WIDGET_NONE}) { // the high and the low on their own
      int[] picture = content == Face.WIDGET_NONE ? blank : Face.widget(content, Face.RAIN, true, 0, false, -40, 104, -40);
      Face.Grid range = Face.range(picture, 104, -40);
      check(parts(range.pixels(), Face.WEATHER) == lit(picture) && parts(range.pixels(), Face.RANGE) > 30, "the high and the low with content " + content);
    }
    for (int[] both : new int[][] {Face.widget(Face.WIDGET_RANGE, Face.RAIN, true, 0, true, -40, 104, -40), Face.widgetRow(Face.WIDGET_RANGE, Face.RAIN, true, 0, true, -40, 104, -40)}) {
      check(parts(both, Face.RANGE) == parts(Face.range(blank, 104, -40).pixels(), Face.RANGE), "the high and the low have their own color");
    }
    int[] big = new int[489];
    big[0] = 300;
    big[488] = 7;
    int[] matrix = Face.design(big).pixels();
    check(matrix[9] == 255 && matrix[24 * Face.SIZE + 15] == 7 && Face.design(new int[5]) == null, "the design lands on the first and last LED");
    int[] whole = new int[489];
    java.util.Arrays.fill(whole, 200);
    int[] small = new int[137];
    java.util.Arrays.fill(small, 100);
    check(lit(Face.design(small).pixels()) == 137, "all the LEDs of the Phone (4a) Pro");
    for (int count = 1; count <= 12; count++) {
      java.util.List<int[]> designs = java.util.Collections.nCopies(count, count % 2 == 0 ? whole : small);
      for (int columns = 1; columns <= count; columns++) {
        Face.Grid all = Face.under(Face.under(Face.caption(new Face.Grid(blank, Face.SIZE), 0, "24/12"), Face.designs(designs, columns)), text("HI"));
        check(java.util.Arrays.stream(all.pixels()).filter(dot -> dot >> 8 == Face.MUSEUM && (dot & 255) > 0).count() == count * designs.get(0).length, count + " designs in " + columns + " columns");
        for (int part : new int[] {Face.DATE, Face.EVENT, Face.TEXT}) check(java.util.Arrays.stream(all.pixels()).anyMatch(dot -> dot >> 8 == part), "part " + part + " is missing");
      }
    }
    check(java.util.Arrays.stream(Face.unknown()).filter(level -> level > 0).count() == 4, "unknown weather");
    for (int battery : new int[] {-1, 0, 7, 100}) {
      inside(Face.detail(104, -12, battery));
      inside(Face.detail(-12, -40, battery));
    }
    for (int layout : new int[] {Face.WEATHER_ON_TOP, Face.TIME_ON_TOP}) {
      for (Integer temperature : new Integer[] {null, -12, 21}) {
        for (boolean clock : new boolean[] {true, false}) {
          inside(Face.draw(new Face.Scene(9, 41, temperature, Face.RAIN, true, 0, 60, true, true, 5, layout, false, clock, true, true, Face.DOTS)));
        }
      }
    }
    for (int kind : new int[] {Face.RAIN, Face.SNOW, Face.SHOWERS, Face.HAIL, Face.SLEET}) { // icon box: rows and columns 8 to 16
      int[] icon = Face.sample(kind, -1);
      int from = Face.SIZE;
      int to = 0;
      for (int y = kind == Face.SHOWERS ? 15 : 13; y <= 16; y++) {
        for (int x = 0; x < Face.SIZE; x++) {
          if (icon[y * Face.SIZE + x] == 0) continue;
          from = Math.min(from, x);
          to = Math.max(to, x);
        }
      }
      check(from + to == Face.SIZE - 1, "kind " + kind + " falls off centre: " + from + ".." + to);
    }
    for (int i = 0; i < Face.SAMPLES; i++) {
      int[] sample = Face.sample(i, -1);
      for (int tick = 0; tick < 8; tick++) inside(Face.sample(i, tick));
      inside(sample);
      check(java.util.Arrays.stream(sample).anyMatch(level -> level > 0), "sample " + i + " is empty");
    }

    int[] twelve = Face.draw(new Face.Scene(8, 8, null, Face.CLEAR, true, 0, -1, false, false, 0, Face.WEATHER_ON_TOP, true, true, false, true, Face.ZIGZAG));
    int left = Face.SIZE;
    int right = 0;
    for (int i = 0; i < twelve.length; i++) {
      if (twelve[i] == 0) continue;
      left = Math.min(left, i % Face.SIZE);
      right = Math.max(right, i % Face.SIZE);
    }
    check(Math.abs(left - (Face.SIZE - 1 - right)) <= 1, "12 h clock off centre: " + left + ".." + right);

    int[] untimed = Face.draw(new Face.Scene(12, 0, 21, Face.CLEAR, true, 0, -1, false, false, 0, Face.WEATHER_ON_TOP, false, false, false, true, Face.ZIGZAG));
    int[] timed = Face.draw(new Face.Scene(12, 0, 21, Face.CLEAR, true, 0, -1, false, false, 0, Face.WEATHER_ON_TOP, false, true, false, true, Face.ZIGZAG));
    check(!java.util.Arrays.equals(untimed, timed), "hiding the time changes the face");

    Face.Scene low = new Face.Scene(12, 0, null, Face.CLEAR, true, 0, 10, false, false, 0, Face.WEATHER_ON_TOP, false, true, false, true, Face.ZIGZAG);
    check(Face.interval(low) == Face.FRAME * 4, "low battery blinks slowly");

    for (int kind : new int[] {Face.RAIN, Face.SNOW, Face.FOG, Face.CLEAR, Face.SHOWERS}) {
      int[] first = Face.draw(new Face.Scene(12, 0, 21, kind, true, 0, -1, false, false, 0, Face.WEATHER_ON_TOP, false, true, true, true, Face.ZIGZAG));
      int[] later = Face.draw(new Face.Scene(12, 0, 21, kind, true, 0, -1, false, false, 3, Face.WEATHER_ON_TOP, false, true, true, true, Face.ZIGZAG));
      int[] still = Face.draw(new Face.Scene(12, 0, 21, kind, true, 0, -1, false, false, 2, Face.WEATHER_ON_TOP, false, true, false, true, Face.ZIGZAG));
      check(!java.util.Arrays.equals(first, later), "kind " + kind + " animates");
      check(java.util.Arrays.equals(still, Face.draw(new Face.Scene(12, 0, 21, kind, true, 0, -1, false, false, 0, Face.WEATHER_ON_TOP, false, true, false, true, Face.ZIGZAG))),
          "kind " + kind + " stays still without animation");
    }
    for (boolean clock : new boolean[] {true, false}) {
      for (int layout : new int[] {Face.WEATHER_ON_TOP, Face.TIME_ON_TOP}) {
        int[] bare = Face.draw(new Face.Scene(12, 0, -12, Face.SNOW, true, 0, 50, false, true, 0, layout, false, clock, false, false, Face.ZIGZAG));
        int[] full = Face.draw(new Face.Scene(12, 0, -12, Face.SNOW, true, 0, 50, false, true, 0, layout, false, clock, false, true, Face.ZIGZAG));
        inside(bare);
        check(!java.util.Arrays.equals(bare, full), "hiding the temperature changes the face");
      }
    }
    Face.Scene moving = new Face.Scene(12, 0, 21, Face.RAIN, true, 0, -1, false, false, 0, Face.WEATHER_ON_TOP, false, true, true, true, Face.ZIGZAG);
    Face.Scene cloudy = new Face.Scene(12, 0, 21, Face.CLOUD, true, 0, -1, false, false, 0, Face.WEATHER_ON_TOP, false, true, true, true, Face.ZIGZAG);
    check(Face.interval(moving) == Face.FRAME && Face.interval(cloudy) == 0, "only moving icons redraw every frame");
    check(Version.newer("v2.10.0", "2.9.0") && Version.newer("2.5.1", "2.5") && !Version.newer("v2.5.0", "2.5.0") && !Version.newer("2.4.9", "2.5.0"), "version order");
    for (int style = 0; style < Face.BATTERY_STYLES; style++) {
      for (boolean clock : new boolean[] {true, false}) {
        for (int layout : new int[] {Face.WEATHER_ON_TOP, Face.TIME_ON_TOP}) {
          for (Integer temperature : new Integer[] {null, -12, 21}) {
            for (boolean shortHour : new boolean[] {true, false}) {
              String name = "battery style " + style + " clock " + clock + " layout " + layout + " temperature " + temperature;
              int light = 0;
              for (int battery = 20; battery <= 100; battery += 20) { // more charge, more light
                int[] face = Face.draw(new Face.Scene(8, 48, temperature, Face.CLOUD, true, 0, battery, false, false, 0, layout, shortHour, clock, false, true, style));
                inside(face);
                int sum = java.util.Arrays.stream(face).sum();
                check(sum > light, name + " does not grow at " + battery);
                light = sum;
              }
              int[] drained = Face.draw(new Face.Scene(8, 48, temperature, Face.CLOUD, true, 0, 10, false, false, 0, layout, shortHour, clock, false, true, style));
              int[] blink = Face.draw(new Face.Scene(8, 48, temperature, Face.CLOUD, true, 0, 10, false, false, 4, layout, shortHour, clock, false, true, style));
              int[] sweep = Face.draw(new Face.Scene(8, 48, temperature, Face.CLOUD, true, 0, 10, true, false, 4, layout, shortHour, clock, false, true, style));
              inside(sweep);
              check(!java.util.Arrays.equals(drained, blink) && !java.util.Arrays.equals(drained, sweep), name + " does not blink or sweep");
            }
          }
        }
      }
    }
    int[] plain = Face.draw(new Face.Scene(20, 48, 21, Face.CLOUD, true, 0, -1, false, false, 0, Face.WEATHER_ON_TOP, false, true, false, true, Face.LINE));
    int[] dimmed = Face.draw(new Face.Scene(20, 48, 21, Face.CLOUD, true, 0, 5, false, false, 4, Face.WEATHER_ON_TOP, false, true, false, true, Face.DIGITS));
    for (int i = 0; i < plain.length; i++) check(plain[i] > 0 == dimmed[i] > 0, "the time stays complete with a low battery");
    for (boolean clock : new boolean[] {true, false}) {
      for (int layout : new int[] {Face.WEATHER_ON_TOP, Face.TIME_ON_TOP}) {
        for (Integer temperature : new Integer[] {null, -12, 21}) {
          Face.Scene none = new Face.Scene(20, 48, temperature, Face.RAIN, true, 0, 0, false, true, 0, layout, false, clock, false, true, Face.LINE);
          Face.Scene full = new Face.Scene(20, 48, temperature, Face.RAIN, true, 0, 100, false, true, 0, layout, false, clock, false, true, Face.LINE);
          int[] empty = Face.draw(none);
          int[] charged = Face.draw(full);
          inside(charged);
          int first = -1;
          int last = -1;
          int changed = 0;
          for (int i = 0; i < charged.length; i++) {
            if (empty[i] == charged[i]) continue;
            if (first < 0) first = i;
            last = i;
            changed++;
          }
          check(changed > 10 && last - first + 1 == changed && first / Face.SIZE == last / Face.SIZE, "the battery line has no gaps");
        }
      }
    }
    System.out.println("Face checks passed");
  }

  private static Face.Grid text(String text) {
    return Face.text(text, missing -> null);
  }

  // the lit dots, whatever the room around them
  private static int[] shape(Face.Grid grid) {
    return Face.under(grid, Face.EMPTY).empty() ? new int[0] : Face.under(Face.EMPTY, grid).pixels();
  }

  private static int parts(int[] pixels, int part) {
    return (int) java.util.Arrays.stream(pixels).filter(dot -> dot > 0 && dot >> 8 == part).count();
  }

  private static int lit(int[] pixels) {
    return (int) java.util.Arrays.stream(pixels).filter(level -> level > 0).count();
  }

  private static void inside(int[] pixels) {
    for (int i = 0; i < pixels.length; i++) check(pixels[i] == 0 || Face.led(i % Face.SIZE, i / Face.SIZE), "pixel outside the matrix at " + i);
  }

  private static void check(boolean ok, String message) {
    if (!ok) throw new AssertionError(message);
  }
}
