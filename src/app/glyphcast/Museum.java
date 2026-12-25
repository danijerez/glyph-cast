package app.glyphcast;

import android.text.Html;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

// A design published in Glyph Museum, one still frame of it. Its rules (glyphmuseum.com/developers) ask to credit the author,
// to link to the post, and to download one design at a time, when the user asks for it.
record Museum(int id, String title, String author, int remix, int[] leds) {
  static final String SITE = "https://app.glyphmuseum.com";
  private static final Pattern POST = Pattern.compile("glyphmuseum\\.com/post/(\\d{1,9})(?!\\d)|^\\s*(\\d{1,9})\\s*$");
  private static final Pattern TITLE = Pattern.compile("<h1[^>]*>(.*?)</h1>", Pattern.DOTALL);
  private static final Pattern AUTHOR = Pattern.compile("href=\"/u/([^\"/?]+)\"");
  private static final Pattern REMIX = Pattern.compile("remixOf\\\\\":(\\d{1,9})(?!\\d)");

  // the number of the post in a link, or typed on its own; -1 when there is none
  static int id(String text) {
    Matcher post = POST.matcher(text);
    if (!post.find()) return -1;
    return Integer.parseInt(post.group(1) != null ? post.group(1) : post.group(2));
  }

  String link() {
    return SITE + "/post/" + id;
  }

  String credit() {
    return "@" + author + (remix > 0 ? " \u00b7 remix #" + remix : "");
  }

  // FileNotFoundException when there is no such design or nobody to credit for it
  static Museum download(int id) throws Exception {
    String design = Weather.get(SITE + "/api/posts/frames?ids=" + id).optString(Integer.toString(id));
    if (design.isEmpty()) throw new FileNotFoundException();
    int[] leds = brightest(new JSONObject(design).getJSONArray("frames"));
    String page = Weather.download(SITE + "/post/" + id);
    page = page.substring(Math.max(0, page.indexOf("<main"))); // the header may link to other people
    String author = first(AUTHOR, page);
    if (leds == null || author.isEmpty()) throw new FileNotFoundException();
    String remix = first(REMIX, page);
    return new Museum(id, Html.fromHtml(first(TITLE, page), Html.FROM_HTML_MODE_LEGACY).toString().trim(), author,
        remix.isEmpty() ? 0 : Integer.parseInt(remix), leds);
  }

  private static String first(Pattern pattern, String page) {
    Matcher match = pattern.matcher(page);
    return match.find() ? match.group(1) : "";
  }

  // a widget does not move, and animations often start or end empty: the frame with the most light tells the most
  private static int[] brightest(JSONArray frames) throws JSONException {
    int[] best = null;
    int most = 0;
    for (int i = 0; i < frames.length(); i++) {
      int[] leds = ints(frames.getJSONObject(i).getJSONArray("p"));
      int light = 0;
      for (int level : leds) light += level;
      if (light <= most || Face.design(leds) == null) continue;
      most = light;
      best = leds;
    }
    return best;
  }

  private static int[] ints(JSONArray array) {
    int[] ints = new int[array.length()];
    for (int i = 0; i < ints.length; i++) ints[i] = Math.max(0, Math.min(255, array.optInt(i)));
    return ints;
  }

  static String json(List<Museum> designs) {
    JSONArray list = new JSONArray();
    try {
      for (Museum design : designs) {
        list.put(new JSONObject().put("id", design.id).put("title", design.title).put("author", design.author)
            .put("remix", design.remix).put("p", new JSONArray(design.leds)));
      }
    } catch (JSONException impossible) {
      throw new IllegalStateException(impossible);
    }
    return list.toString();
  }

  static List<Museum> list(String json) {
    List<Museum> designs = new ArrayList<>();
    try {
      JSONArray list = new JSONArray(json);
      for (int i = 0; i < list.length(); i++) {
        JSONObject design = list.getJSONObject(i);
        designs.add(new Museum(design.getInt("id"), design.getString("title"), design.getString("author"), design.getInt("remix"), ints(design.getJSONArray("p"))));
      }
    } catch (JSONException impossible) {
      throw new IllegalStateException(impossible);
    }
    return designs;
  }
}
