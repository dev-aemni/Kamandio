package com.kamandio.commands.impl;

import com.kamandio.commands.ICommand;
import com.kamandio.ui.TerminalPanel;

import java.io.File;

public class CmdSlideshow implements ICommand {
    @Override
    public String getName() { return "slideshow"; }

    @Override
    public void execute(String[] args, TerminalPanel term) {
        if (args.length < 2) {
            printUsage(term);
            return;
        }

        if ("stop".equalsIgnoreCase(args[1])) {
            term.stopSlideshow();
            term.printSuccess("Slideshow stopped.");
            return;
        }

        if (args.length < 4) {
            printUsage(term);
            return;
        }

        String mode = args[1].toLowerCase();
        String folderArg = args[2];
        String secondsArg = args[3];
        boolean persist = args.length > 4 && "set".equalsIgnoreCase(args[4]);

        int seconds;
        try {
            seconds = Integer.parseInt(secondsArg);
        } catch (NumberFormatException e) {
            term.printError("Invalid seconds value: " + secondsArg);
            return;
        }

        File folder = term.resolveFile(folderArg);
        term.startSlideshow(mode, folder, seconds, persist);
    }

    private void printUsage(TerminalPanel term) {
        term.printLine("Usage:");
        term.printLine("  slideshow theme {folder} {seconds} [set]");
        term.printLine("  slideshow title {folder} {seconds} [set]");
        term.printLine("  slideshow stop");
        term.printLine("Example:");
        term.printLine("  slideshow theme th 10 set");
        term.printLine("  slideshow title kmdtitle 10");
    }
}
