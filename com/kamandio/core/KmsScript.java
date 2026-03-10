package com.kamandio.core;

import com.kamandio.ui.TerminalPanel;
import java.nio.file.Files;
import java.io.File;
import java.util.List;

public class KmsScript {
    public static void run(File scriptFile, TerminalPanel term) {
        try {
            List<String> lines = Files.readAllLines(scriptFile.toPath());
            for(String line : lines) {
                line = line.trim();
                if(line.isEmpty() || line.startsWith("#")) continue;

                if(line.startsWith("print ")) {
                    term.printLine(line.substring(6));
                } 
                else if (line.startsWith("wait ")) {
                    try { Thread.sleep(Integer.parseInt(line.substring(5))); } catch(Exception e){}
                }
                else if (line.startsWith("exec ")) {
                    term.handleInput(line.substring(5)); // Recursive command execution
                }
            }
        } catch (Exception e) {
            term.printError("Script Error: " + e.getMessage());
        }
    }
}