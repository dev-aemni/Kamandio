package com.kamandio.commands.impl;

import com.kamandio.commands.ICommand;
import com.kamandio.ui.TerminalPanel;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

public class CmdFeatures implements ICommand {
    @Override
    public String getName() { return "features"; }

    @Override
    public void execute(String[] args, TerminalPanel term) {
        File f = term.resolveFile("info/FEATURES.md");
        if (!f.exists()) {
            term.printError("FEATURES file not found: " + f.getPath());
            return;
        }

        term.printLine("");
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                renderMarkdownLike(term, line);
            }
        } catch (Exception e) {
            term.printError("features failed: " + e.getMessage());
        }
        term.printLine("");
    }

    private void renderMarkdownLike(TerminalPanel term, String line) {
        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            term.printLine("");
            return;
        }

        if (trimmed.startsWith("#")) {
            term.printSuccess(trimmed);
            return;
        }

        if (trimmed.startsWith("- ")) {
            term.printLine("  " + trimmed);
            return;
        }

        term.printLine(trimmed);
    }
}
