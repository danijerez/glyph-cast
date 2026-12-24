package app.glyphcast;

import java.util.Arrays;

// Plain Java, so the build can check it.
final class Version {
  private Version() {}

  // by number, not by text: 2.10.0 is newer than 2.9.0
  static boolean newer(String candidate, String current) {
    return Arrays.compare(numbers(candidate), numbers(current)) > 0;
  }

  private static int[] numbers(String version) {
    return Arrays.stream(version.split("\\D+")).filter(part -> !part.isEmpty()).mapToInt(Integer::parseInt).toArray();
  }
}
