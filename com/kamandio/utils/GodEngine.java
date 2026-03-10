package com.kamandio.utils;

import java.io.File;
import java.nio.file.Files;
import java.util.Base64;
import java.util.Random;

public class GodEngine {
    private static final String SIGNATURE = "GOD%CRPT19158LVL/";
    private static final char[] ZW = {'\u200B', '\u200C', '\u200D', '\u2060'};
    private static final char[] COMB = {'\u0301', '\u0307', '\u0308', '\u0327', '\u0336', '\u034F'};

    public static void corrupt(File f) throws Exception {
        byte[] data = Files.readAllBytes(f.toPath());
        String b64 = Base64.getEncoder().encodeToString(data);
        StringBuilder sb = new StringBuilder(SIGNATURE).append(generateKey()).append("$");
        
        Random r = new Random();
        for (int i = 0; i < b64.length(); i++) {
            sb.append(b64.charAt(i));
            if (i % 3 == 0) sb.append(ZW[r.nextInt(ZW.length)]);
            if (i % 5 == 0) sb.append(COMB[r.nextInt(COMB.length)]);
        }
        
        String name = f.getName();
        String base = name.contains(".") ? name.substring(0, name.lastIndexOf('.')) : name;
        String ext = name.contains(".") ? name.substring(name.lastIndexOf('.')) : "";
        File out = new File(f.getParent(), base + "_god%crpt19158" + ext);
        Files.writeString(out.toPath(), sb.toString());
    }

    public static byte[] decode(File f) throws Exception {
        String s = Files.readString(f.toPath());
        if (!s.startsWith(SIGNATURE)) throw new Exception("Invalid Signature");
        String payload = s.split("\\$")[1];
        // Clean all non-base64 chars
        payload = payload.replaceAll("[^A-Za-z0-9+/=]", "");
        return Base64.getDecoder().decode(payload);
    }

    private static String generateKey() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();
        Random r = new Random();
        for(int i=0; i<64; i++) sb.append(chars.charAt(r.nextInt(chars.length())));
        return sb.toString();
    }
}