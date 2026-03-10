package com.kamandio.commands.impl;

import com.kamandio.commands.ICommand;
import com.kamandio.ui.TerminalPanel;

public class CmdQuickQuit implements ICommand {
    @Override
    public String getName() { return "*q"; }

    @Override
    public void execute(String[] args, TerminalPanel term) {
        System.exit(0);
    }
}
