package com.kamandio.commands.impl;

import com.kamandio.commands.ICommand;
import com.kamandio.ui.TerminalPanel;
import java.lang.management.ManagementFactory;
import java.net.InetAddress;

public class CmdFetch implements ICommand {
    @Override
    public String getName() { return "fetch"; }

    @Override
    public void execute(String[] args, TerminalPanel term) {
        try {
            String os = System.getProperty("os.name");
            String arch = System.getProperty("os.arch");
            String user = System.getProperty("user.name");
            String version = System.getProperty("os.version");
            int cores = Runtime.getRuntime().availableProcessors();
            long maxMem = Runtime.getRuntime().maxMemory() / (1024 * 1024);
            long totalMem = Runtime.getRuntime().totalMemory() / (1024 * 1024);
            String ip = InetAddress.getLocalHost().getHostAddress();

            String logo = 
                "\n" +
                "   /\\   \n" +
                "  /  \\    OS:   " + os + " (" + arch + ")\n" +
                " /    \\   Ver:  " + version + "\n" +
                "/______\\  User: " + user + "\n" +
                "|      |  Host: " + ip + "\n" +
                "|______|  CPU:  " + cores + " Cores\n" +
                "          RAM:  " + totalMem + "MB / " + maxMem + "MB\n";

            term.printSuccess(logo);
        } catch (Exception e) {
            term.printError("Could not fetch system info.");
        }
    }
}