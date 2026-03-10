package com.kamandio.commands.impl;

import com.kamandio.commands.ICommand;
import com.kamandio.ui.TerminalPanel;

public class CmdHelpx implements ICommand {
    @Override
    public String getName() { return "helpx"; }

    @Override
    public void execute(String[] args, TerminalPanel term) {
        term.printLine("");
        term.printSuccess("=== KAMANDIO HELPX ===");
        term.printLine("Core:");
        term.printLine("  clear / cls");
        term.printLine("  theme {file.kmdth}");
        term.printLine("  script {file.kms}");
        term.printLine("  id {text}");
        term.printLine("  utx {encode|decode} {text}");
        term.printLine("  lem {text}");
        term.printLine("");
        term.printLine("Utility:");
        term.printLine("  alias");
        term.printLine("  alias ll='dir /a'");
        term.printLine("  alias -d ll");
        term.printLine("  fetch");
        term.printLine("  hash {file} [md5|sha1|sha256]");
        term.printLine("  scan {ip} [timeout_ms]");
        term.printLine("  open {path}");
        term.printLine("  features");
        term.printLine("  play music|video {path} [nonstop] [loop] [set] [unset]");
        term.printLine("  slideshow theme {folder} {seconds} [set]");
        term.printLine("  slideshow title {folder} {seconds} [set]");
        term.printLine("  slideshow stop");
        term.printLine("");
        term.printLine("New Custom Commands:");
        term.printLine("  ports");
        term.printLine("    Show local listening ports (PID included).");
        term.printLine("  proc list [filter]");
        term.printLine("    List running processes, optional text filter.");
        term.printLine("  proc find {name}");
        term.printLine("    Find processes by name fragment.");
        term.printLine("  proc kill {pid}");
        term.printLine("    Force-kill a process by PID.");
        term.printLine("");
        term.printLine("Tab Hotkeys:");
        term.printLine("  Ctrl+T new tab, Ctrl+W close tab, Ctrl+Tab switch tab");
        term.printLine("");
    }
}
