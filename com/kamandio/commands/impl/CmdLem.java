package com.kamandio.commands.impl;

import com.kamandio.commands.ICommand;
import com.kamandio.ui.TerminalPanel;
import com.kamandio.utils.LemEngine;
import java.io.File;
import java.nio.file.Files;

public class CmdLem implements ICommand {
    public String getName() { return "lem"; }
    public void execute(String[] args, TerminalPanel term) {
        try {
            if(args[1].equals("-extract")) {
                File f = term.resolveFile(args[2]);
                LemEngine.unpack(Files.readString(f.toPath()), f.getParentFile());
                term.printSuccess("Extracted.");
            } else {
                File f = term.resolveFile(args[1]);
                StringBuilder sb = new StringBuilder();
                LemEngine.pack(f, sb);
                Files.writeString(new File(f.getParent(), f.getName()+".lem").toPath(), sb.toString());
                term.printSuccess("Compressed.");
            }
        } catch(Exception e) { term.printError("LEM Error."); }
    }
}