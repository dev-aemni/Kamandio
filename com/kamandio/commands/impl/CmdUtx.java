package com.kamandio.commands.impl;

import com.kamandio.commands.ICommand;
import com.kamandio.ui.TerminalPanel;
import com.kamandio.utils.UtxEngine;
import java.io.File;
import java.nio.file.Files;

public class CmdUtx implements ICommand {
    public String getName() { return "utx"; }
    public void execute(String[] args, TerminalPanel term) {
        if(args.length < 3) { term.printError("Usage: utx -m {file}"); return; }
        try {
            File f = term.resolveFile(args[2]);
            if(args[1].equals("-m")) {
                String res = UtxEngine.encode(Files.readAllBytes(f.toPath()));
                Files.writeString(new File(f.getAbsolutePath()+".utx").toPath(), res);
                term.printSuccess("Encoded.");
            }
        } catch(Exception e) { term.printError("Error: " + e.getMessage()); }
    }
}