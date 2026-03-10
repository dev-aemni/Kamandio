package com.kamandio.commands.impl;

import com.kamandio.commands.ICommand;
import com.kamandio.ui.TerminalPanel;

import java.io.File;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class CmdPlay implements ICommand {
    @Override
    public String getName() { return "play"; }

    @Override
    public void execute(String[] args, TerminalPanel term) {
        if (args.length < 3) {
            printUsage(term);
            return;
        }

        String mode = args[1].toLowerCase(Locale.ROOT);
        if (!"music".equals(mode) && !"video".equals(mode)) {
            term.printError("Mode must be: music or video");
            return;
        }

        File target = term.resolveFile(args[2]);
        Set<String> flags = new HashSet<>();
        for (int i = 3; i < args.length; i++) {
            flags.add(args[i].toLowerCase(Locale.ROOT));
        }

        boolean nonstop = flags.contains("nonstop");
        boolean loop = flags.contains("loop");
        boolean set = flags.contains("set");
        boolean unset = flags.contains("unset");

        term.playMedia(mode, target, nonstop, loop, set, unset);
    }

    private void printUsage(TerminalPanel term) {
        term.printLine("Usage:");
        term.printLine("  play music {path} [nonstop] [loop] [set] [unset]");
        term.printLine("  play video {path} [nonstop] [loop] [set] [unset]");
    }
}
