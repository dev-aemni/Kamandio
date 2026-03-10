package com.kamandio.utils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class UtxEngine {
    private static final char C0 = '\u200B', C1 = '\u200C', C2 = '\u200D';
    private static final String SEP = "\u2060";

    public static String encode(byte[] data) {
        String b64 = Base64.getEncoder().encodeToString(data);
        StringBuilder sb = new StringBuilder();
        for (byte b : b64.getBytes(StandardCharsets.UTF_8)) {
            String base3 = Integer.toString(b & 0xFF, 3);
            for (char c : base3.toCharArray()) {
                if(c=='0') sb.append(C0); else if(c=='1') sb.append(C1); else sb.append(C2);
            }
            sb.append(SEP);
        }
        return sb.toString();
    }

    public static byte[] decode(String data) {
        // Logic to decode back to byte[]
        try {
            String[] parts = data.split(SEP);
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            for(String p : parts) {
                StringBuilder b3 = new StringBuilder();
                for(char c : p.toCharArray()) b3.append(c==C0?'0':c==C1?'1':'2');
                if(b3.length()>0) bos.write(Integer.parseInt(b3.toString(), 3));
            }
            return Base64.getDecoder().decode(new String(bos.toByteArray(), StandardCharsets.UTF_8));
        } catch (Exception e) { return null; }
    }
}