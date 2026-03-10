package com.kamandio.utils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UserPreferences {
    private static final String FILE_NAME = "user_preferences.json";

    public String startupTheme = "";
    public String startupTitle = "";
    public boolean slideshowEnabled = false;
    public String slideshowMode = "theme";
    public String slideshowPath = "";
    public int slideshowIntervalSeconds = 10;
    public boolean playEnabled = false;
    public String playMode = "music";
    public String playPath = "";
    public boolean playNonstop = false;
    public boolean playLoop = false;

    public static UserPreferences load() {
        UserPreferences prefs = new UserPreferences();
        File f = new File(System.getProperty("user.dir"), FILE_NAME);
        if (!f.exists()) return prefs;

        try {
            String json = Files.readString(f.toPath(), StandardCharsets.UTF_8);
            prefs.startupTheme = getString(json, "startupTheme", "");
            prefs.startupTitle = getString(json, "startupTitle", "");
            prefs.slideshowEnabled = getBoolean(json, "slideshowEnabled", false);
            prefs.slideshowMode = getString(json, "slideshowMode", "theme");
            prefs.slideshowPath = getString(json, "slideshowPath", "");
            prefs.slideshowIntervalSeconds = getInt(json, "slideshowIntervalSeconds", 10);
            if (prefs.slideshowIntervalSeconds < 1) prefs.slideshowIntervalSeconds = 10;
            prefs.playEnabled = getBoolean(json, "playEnabled", false);
            prefs.playMode = getString(json, "playMode", "music");
            prefs.playPath = getString(json, "playPath", "");
            prefs.playNonstop = getBoolean(json, "playNonstop", false);
            prefs.playLoop = getBoolean(json, "playLoop", false);
        } catch (Exception e) {
            System.err.println("[Kamandio][UserPreferences][load] " + e.getMessage());
        }
        return prefs;
    }

    public void save() {
        File f = new File(System.getProperty("user.dir"), FILE_NAME);
        String json =
            "{\n" +
            "  \"startupTheme\": " + quote(startupTheme) + ",\n" +
            "  \"startupTitle\": " + quote(startupTitle) + ",\n" +
            "  \"slideshowEnabled\": " + slideshowEnabled + ",\n" +
            "  \"slideshowMode\": " + quote(slideshowMode) + ",\n" +
            "  \"slideshowPath\": " + quote(slideshowPath) + ",\n" +
            "  \"slideshowIntervalSeconds\": " + slideshowIntervalSeconds + ",\n" +
            "  \"playEnabled\": " + playEnabled + ",\n" +
            "  \"playMode\": " + quote(playMode) + ",\n" +
            "  \"playPath\": " + quote(playPath) + ",\n" +
            "  \"playNonstop\": " + playNonstop + ",\n" +
            "  \"playLoop\": " + playLoop + "\n" +
            "}\n";

        try {
            Files.writeString(f.toPath(), json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("[Kamandio][UserPreferences][save] " + e.getMessage());
        }
    }

    private static String getString(String json, String key, String fallback) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"(.*?)\"", Pattern.DOTALL).matcher(json);
        if (!m.find()) return fallback;
        return m.group(1).replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private static boolean getBoolean(String json, String key, boolean fallback) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(true|false)", Pattern.CASE_INSENSITIVE).matcher(json);
        if (!m.find()) return fallback;
        return Boolean.parseBoolean(m.group(1));
    }

    private static int getInt(String json, String key, int fallback) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?\\d+)").matcher(json);
        if (!m.find()) return fallback;
        try {
            return Integer.parseInt(m.group(1));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static String quote(String s) {
        if (s == null) s = "";
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
}
