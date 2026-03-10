package com.kamandio.commands.impl;

import com.kamandio.commands.ICommand;
import com.kamandio.ui.TerminalPanel;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class CmdPorts implements ICommand {
    @Override
    public String getName() { return "ports"; }

    @Override
    public void execute(String[] args, TerminalPanel term) {
        List<String> lines = new ArrayList<>();
        Process process = null;
        try {
            process = new ProcessBuilder("cmd.exe", "/c", "netstat -ano").start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.startsWith("TCP") || trimmed.startsWith("UDP")) {
                        if (trimmed.contains("LISTENING") || trimmed.startsWith("UDP")) {
                            lines.add(trimmed);
                        }
                    }
                }
            }
            process.waitFor();

            if (lines.isEmpty()) {
                term.printLine("No listening ports found.");
                return;
            }

            term.printSuccess("--- LISTENING PORTS (LOCAL) ---");
            int max = Math.min(lines.size(), 120);
            for (int i = 0; i < max; i++) {
                term.printLine(lines.get(i));
            }
            if (lines.size() > max) {
                term.printLine("... " + (lines.size() - max) + " more lines not shown");
            }
            term.printLine("Total entries: " + lines.size());
        } catch (Exception e) {
            term.printError("ports failed: " + e.getMessage());
        } finally {
            if (process != null) {
                process.destroy();
            }
        }
    }
}
