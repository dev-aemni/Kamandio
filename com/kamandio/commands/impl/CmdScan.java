package com.kamandio.commands.impl;

import com.kamandio.commands.ICommand;
import com.kamandio.ui.TerminalPanel;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class CmdScan implements ICommand {
    @Override
    public String getName() { return "scan"; }

    @Override
    public void execute(String[] args, TerminalPanel term) {
        if(args.length < 2) {
            term.printError("Usage: scan {ip} [timeout_ms]");
            return;
        }

        String ip = args[1];
        int timeout = 200;
        if (args.length > 2) {
            try {
                timeout = Integer.parseInt(args[2]);
                if (timeout < 1 || timeout > 10_000) {
                    term.printError("timeout_ms must be between 1 and 10000.");
                    return;
                }
            } catch (NumberFormatException e) {
                term.printError("Invalid timeout_ms: " + args[2]);
                return;
            }
        }
        final int connectTimeout = timeout;
        
        term.printLine("Scanning " + ip + " (Common Ports)...");

        // Common ports to scan
        int[] ports = {21, 22, 23, 25, 53, 80, 110, 135, 139, 143, 443, 445, 3306, 3389, 8080};
        
        ExecutorService executor = Executors.newFixedThreadPool(10);
        List<Future<Boolean>> futures = new ArrayList<>();

        for (int port : ports) {
            futures.add(executor.submit(() -> {
                try {
                    Socket socket = new Socket();
                    socket.connect(new InetSocketAddress(ip, port), connectTimeout);
                    socket.close();
                    term.printSuccess(" [OPEN] Port " + port);
                    return true;
                } catch (Exception e) {
                    // Port closed, do nothing
                    return false;
                }
            }));
        }

        int openCount = 0;
        for (Future<Boolean> future : futures) {
            try {
                if (future.get()) {
                    openCount++;
                }
            } catch (Exception e) {
                term.printError("Scan task failed: " + e.getMessage());
            }
        }

        executor.shutdown();
        try {
            executor.awaitTermination(3, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            term.printError("Scan interrupted.");
        }
        term.printLine("Scan complete. Open ports found: " + openCount);
    }
}
