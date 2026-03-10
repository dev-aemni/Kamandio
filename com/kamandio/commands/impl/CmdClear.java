package com.kamandio.commands.impl;
import com.kamandio.commands.ICommand;
import com.kamandio.ui.TerminalPanel;

public class CmdClear implements ICommand {
    public String getName() { return "cls"; }
    public void execute(String[] args, TerminalPanel term) {
        term.clearScreen();
    }
}