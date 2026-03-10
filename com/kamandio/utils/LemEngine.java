package com.kamandio.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Base64;

public class LemEngine {
    public static void pack(File f, StringBuilder sb) throws IOException {
        if (f.isDirectory()) {
            sb.append("dir:\"").append(f.getName()).append("\"{");
            File[] children = f.listFiles();
            if (children != null) {
                for (File child : children) pack(child, sb);
            }
            sb.append("}");
        } else {
            sb.append("file:\"").append(f.getName()).append("\"[data:");
            sb.append(Base64.getEncoder().encodeToString(Files.readAllBytes(f.toPath())));
            sb.append("]");
        }
    }

    public static void unpack(String content, File outputDir) throws IOException {
        // Simple unpacking logic stub for modularity
        // (Full recursive logic from v5.8 com.kamandio.Main.java goes here in a real scenario)
        // For now, to make it compile, we will leave this as a placeholder or copy the logic:
        int i = 0, len = content.length();
        while (i < len) {
            if (content.startsWith("dir:\"", i)) {
                int nameEnd = content.indexOf("\"{", i + 5);
                String name = content.substring(i + 5, nameEnd);
                File newDir = new File(outputDir, name);
                newDir.mkdirs();
                int j = nameEnd + 2, depth = 1;
                int startContent = j;
                while (j < len && depth > 0) {
                    if (content.charAt(j) == '{') depth++;
                    if (content.charAt(j) == '}') depth--;
                    j++;
                }
                unpack(content.substring(startContent, j - 1), newDir);
                i = j;
            } else if (content.startsWith("file:\"", i)) {
                int nameEnd = content.indexOf("\"[data:", i + 6);
                String name = content.substring(i + 6, nameEnd);
                int dataEnd = content.indexOf("]", nameEnd + 7);
                byte[] bytes = Base64.getDecoder().decode(content.substring(nameEnd + 7, dataEnd));
                Files.write(new File(outputDir, name).toPath(), bytes);
                i = dataEnd + 1;
            } else i++;
        }
    }
}