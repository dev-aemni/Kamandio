package com.kamandio.utils;

public class IdEngine {
    public static String encode(String t) {
        StringBuilder sb = new StringBuilder();
        for(char c : t.toCharArray()) sb.append(String.format("%03d", (int)c > 999 ? 999 : (int)c));
        return sb.toString();
    }
    public static String decode(String n) {
        StringBuilder sb = new StringBuilder();
        for(int i=0; i<n.length(); i+=3) sb.append((char)Integer.parseInt(n.substring(i, Math.min(i+3, n.length()))));
        return sb.toString();
    }
}