package com.kamandio.commands.impl;

import com.kamandio.commands.ICommand;
import com.kamandio.ui.TerminalPanel;
import java.io.File;

public class CmdTheme implements ICommand {
    public String getName() { return "set"; } // "set theme ..."

    public void execute(String[] args, TerminalPanel term) {
        if(args.length >= 4 && args[1].equals("theme") && args[2].equals("import")) {
            File f = term.resolveFile(args[3]);
            term.loadTheme(f);
        }
        else if(args.length >= 4 && args[1].equals("title") && args[2].equals("import")) {
            // Forward to title loader if user types 'set title import...'
            File f = term.resolveFile(args[3]);
            term.loadTitle(f);
        }
        else {
            term.printError("Usage: set theme/title import {file}");
        }
    }
}