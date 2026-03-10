package com.kamandio.commands.impl;

import com.kamandio.commands.ICommand;
import com.kamandio.ui.TerminalPanel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class CmdProc implements ICommand {
    @Override
    public String getName() { return "proc"; }

    @Override
    public void execute(String[] args, TerminalPanel term) {
        if (args.length < 2) {
            printUsage(term);
            return;
        }

        String action = args[1].toLowerCase(Locale.ROOT);
        switch (action) {
            case "list":
                String filter = args.length > 2 ? joinFrom(args, 2).toLowerCase(Locale.ROOT) : "";
                listProcesses(term, filter);
                return;
            case "find":
                if (args.length < 3) {
                    term.printError("Usage: proc find {name}");
                    return;
                }
                listProcesses(term, joinFrom(args, 2).toLowerCase(Locale.ROOT));
                return;
            case "kill":
                if (args.length < 3) {
                    term.printError("Usage: proc kill {pid}");
                    return;
                }
                killProcess(term, args[2]);
                return;
            default:
                printUsage(term);
        }
    }

    private void listProcesses(TerminalPanel term, String filter) {
        List<ProcessHandle> all = new ArrayList<>();
        ProcessHandle.allProcesses().forEach(all::add);
        all.sort(Comparator.comparingLong(ProcessHandle::pid));

        term.printSuccess("--- PROCESS LIST ---");
        int shown = 0;
        for (ProcessHandle ph : all) {
            long pid = ph.pid();
            String cmd = safeCommand(ph.info().command());
            String name = extractName(cmd);
            String line = String.format("%6d  %s", pid, name);

            if (!filter.isEmpty()) {
                String hay = (line + " " + cmd).toLowerCase(Locale.ROOT);
                if (!hay.contains(filter)) {
                    continue;
                }
            }

            term.printLine(line);
            shown++;
            if (shown >= 150) {
                term.printLine("... output limited to 150 rows");
                break;
            }
        }
        term.printLine("Shown: " + shown);
    }

    private void killProcess(TerminalPanel term, String pidArg) {
        long pid;
        try {
            pid = Long.parseLong(pidArg);
        } catch (NumberFormatException e) {
            term.printError("Invalid PID: " + pidArg);
            return;
        }

        Optional<ProcessHandle> target = ProcessHandle.of(pid);
        if (!target.isPresent()) {
            term.printError("PID not found: " + pid);
            return;
        }

        ProcessHandle handle = target.get();
        boolean stopped = handle.destroy();
        if (!stopped) {
            stopped = handle.destroyForcibly();
        }
        if (stopped) {
            term.printSuccess("Process terminated: " + pid);
        } else {
            term.printError("Failed to terminate process: " + pid);
        }
    }

    private String safeCommand(Optional<String> command) {
        return command.orElse("<unknown>");
    }

    private String extractName(String command) {
        int slash = Math.max(command.lastIndexOf('/'), command.lastIndexOf('\\'));
        if (slash >= 0 && slash < command.length() - 1) {
            return command.substring(slash + 1);
        }
        return command;
    }

    private String joinFrom(String[] args, int start) {
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < args.length; i++) {
            if (i > start) sb.append(' ');
            sb.append(args[i]);
        }
        return sb.toString();
    }

    private void printUsage(TerminalPanel term) {
        term.printLine("Usage:");
        term.printLine("  proc list [filter]");
        term.printLine("  proc find {name}");
        term.printLine("  proc kill {pid}");
    }
}
