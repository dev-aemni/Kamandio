package com.kamandio.utils;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AliasEngine {
    private static final String FILE_NAME = "aliases.kmd";
    private static Map<String, String> aliases = new HashMap<>(); 
    private static boolean loaded = false;

    // Call this from Main or Registry
    public static void load() {
        if (loaded) return;
        File f = new File(System.getProperty("user.dir"), FILE_NAME);
        if (!f.exists()) {
            loaded = true;
            return;
        }
        
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.contains("=")) {
                    String[] parts = line.split("=", 2);
                    aliases.put(parts[0].trim().toLowerCase(), parts[1].trim());
                }
            }
        } catch (Exception e) {
            logError("load", e);
        }
        loaded = true;
    }

    public static void set(String name, String command) {
        aliases.put(name.toLowerCase(), command);
        save();
    }

    public static void remove(String name) {
        aliases.remove(name.toLowerCase());
        save();
    }

    public static boolean exists(String name) {
        if (!loaded) load();
        return aliases.containsKey(name.toLowerCase());
    }

    public static String resolve(String command) {
        if (!loaded) load();
        String[] tokens = command.trim().split("\\s+");
        if (tokens.length == 0 || tokens[0].isEmpty()) {
            return command;
        }
        String cmdName = tokens[0].toLowerCase();
        
        if (aliases.containsKey(cmdName)) {
            String aliased = aliases.get(cmdName);
            return command.replaceFirst("(?i)^" + Pattern.quote(cmdName), Matcher.quoteReplacement(aliased));
        }
        return command;
    }

    public static Map<String, String> getAll() {
        if (!loaded) load();
        return aliases;
    }

    private static void save() {
        File f = new File(System.getProperty("user.dir"), FILE_NAME);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f))) {
            for (Map.Entry<String, String> entry : aliases.entrySet()) {
                bw.write(entry.getKey() + "=" + entry.getValue());
                bw.newLine();
            }
        } catch (Exception e) {
            logError("save", e);
        }
    }

    private static void logError(String context, Exception e) {
        System.err.println("[Kamandio][AliasEngine][" + context + "] " + e);
    }
}
