package com.kamandio.commands.impl;

import com.kamandio.commands.ICommand;
import com.kamandio.ui.TerminalPanel;
import com.kamandio.utils.IdEngine;
import java.io.File;
import java.nio.file.Files;

public class CmdId implements ICommand {
    @Override
    public String getName() { return "id"; }

    @Override
    public void execute(String[] args, TerminalPanel term) {
        if(args.length < 2) {
            term.printError("Usage: id {text} | id -decode {id}");
            return;
        }

        // Rejoin arguments to handle spaces in text
        String fullArgs = "";
        for(int i=1; i<args.length; i++) fullArgs += args[i] + " ";
        fullArgs = fullArgs.trim();

        boolean isDecode = false;
        if(fullArgs.startsWith("-decode")) {
            isDecode = true;
            fullArgs = fullArgs.substring(7).trim();
        }

        try {
            String result = isDecode ? IdEngine.decode(fullArgs) : IdEngine.encode(fullArgs);
            term.printSuccess(result);
        } catch (Exception e) {
            term.printError("ID Error: " + e.getMessage());
        }
    }
}