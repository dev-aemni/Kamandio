package com.kamandio.commands.impl;

import com.kamandio.commands.ICommand;
import com.kamandio.ui.TerminalPanel;
import com.kamandio.core.KmsScript;
import java.io.File;

public class CmdScript implements ICommand {
    public String getName() { return "script"; }
    public void execute(String[] args, TerminalPanel term) {
        File f = term.resolveFile(args[1]);
        if(f.exists()) KmsScript.run(f, term);
        else term.printError("Script not found.");
    }
}