package com.kamandio.commands.impl;
import com.kamandio.commands.ICommand;
import com.kamandio.ui.TerminalPanel;
import java.awt.Desktop;
import java.io.File;

public class CmdOpen implements ICommand {
    public String getName() { return "open"; }
    public void execute(String[] args, TerminalPanel term) {
        try {
            String path = args.length > 1 ? args[1] : ".";
            File f = term.resolveFile(path);
            Desktop.getDesktop().open(f);
            term.printSuccess("Opening " + f.getName() + "...");
        } catch(Exception e) { term.printError("Cannot open file."); }
    }
}