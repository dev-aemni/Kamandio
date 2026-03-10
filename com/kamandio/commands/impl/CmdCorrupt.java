package com.kamandio.commands.impl;

import com.kamandio.commands.ICommand;
import com.kamandio.ui.TerminalPanel;
import com.kamandio.utils.GodEngine;
import java.io.File;

public class CmdCorrupt implements ICommand {
    @Override
    public String getName() { return "corrupt"; }

    @Override
    public void execute(String[] args, TerminalPanel term) {
        if(args.length < 2) {
            term.printError("Usage: corrupt {file} | -decode {file}");
            return;
        }

        try {
            File f = term.resolveFile(args[args.length - 1]); // ID Engine integration inside resolveFile
            
            if(args[1].equals("-decode")) {
                byte[] data = GodEngine.decode(f);
                // Save logic...
                term.printSuccess("Decoded successfully.");
            } else {
                GodEngine.corrupt(f);
                term.printSuccess("File corrupted.");
            }
        } catch (Exception e) {
            term.printError("GOD Engine Failure: " + e.getMessage());
        }
    }
}