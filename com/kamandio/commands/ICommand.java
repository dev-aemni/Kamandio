package com.kamandio.commands;

import com.kamandio.ui.TerminalPanel;

public interface ICommand {
    String getName();
    void execute(String[] args, TerminalPanel terminal);
}