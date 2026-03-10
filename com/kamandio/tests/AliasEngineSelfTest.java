package com.kamandio.tests;

import com.kamandio.utils.AliasEngine;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public class AliasEngineSelfTest {
    public static void main(String[] args) throws Exception {
        Path tempDir = Files.createTempDirectory("kamandio-alias-test-");
        String oldUserDir = System.getProperty("user.dir");
        System.setProperty("user.dir", tempDir.toString());
        try {
            AliasEngine.load();

            AliasEngine.set("ll", "ls -la");
            String resolved = AliasEngine.resolve("ll docs");
            assertTrue("ls -la docs".equals(resolved), "Alias resolve failed");

            File aliasFile = tempDir.resolve("aliases.kmd").toFile();
            assertTrue(aliasFile.exists(), "aliases.kmd was not created");
            String fileText = Files.readString(aliasFile.toPath());
            assertTrue(fileText.contains("ll=ls -la"), "aliases.kmd content mismatch");

            AliasEngine.remove("ll");
            String unresolved = AliasEngine.resolve("ll docs");
            assertTrue("ll docs".equals(unresolved), "Alias remove failed");

            System.out.println("AliasEngineSelfTest: PASS");
        } finally {
            System.setProperty("user.dir", oldUserDir);
            try {
                Files.walk(tempDir)
                    .map(Path::toFile)
                    .sorted((a, b) -> b.getAbsolutePath().length() - a.getAbsolutePath().length())
                    .forEach(File::delete);
            } catch (Exception ignored) {
            }
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new RuntimeException(message);
        }
    }
}
