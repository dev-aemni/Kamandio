package com.kamandio.commands.impl;

import com.kamandio.commands.ICommand;
import com.kamandio.ui.TerminalPanel;
import com.kamandio.utils.AliasEngine;

import java.util.Map;

public class CmdAlias implements ICommand {
    @Override
    public String getName() { return "alias"; }

    @Override
    public void execute(String[] args, TerminalPanel term) {
        // Usage: alias
        if (args.length == 1) {
            term.printLine("\n--- SAVED ALIASES ---");
            if (AliasEngine.getAll().isEmpty()) {
                term.printLine("(none)");
            }
            for (Map.Entry<String, String> entry : AliasEngine.getAll().entrySet()) {
                term.printSuccess(entry.getKey() + " = " + entry.getValue());
            }
            term.printLine("");
            return;
        }

        // Usage: alias -d name / alias remove name / alias del name
        if (args.length >= 3 && (
            "-d".equalsIgnoreCase(args[1]) ||
            "remove".equalsIgnoreCase(args[1]) ||
            "del".equalsIgnoreCase(args[1]))
        ) {
            String name = args[2].trim().toLowerCase();
            if (name.isEmpty()) {
                term.printError("Usage: alias -d {name}");
                return;
            }
            if (!AliasEngine.exists(name)) {
                term.printError("Alias not found: " + name);
                return;
            }
            AliasEngine.remove(name);
            term.printSuccess("Alias Removed: " + name);
            return;
        }
        
        // Usage: alias name=command
        String fullArg = String.join(" ", args).substring(6).trim(); // Remove "alias "
        
        if (fullArg.contains("=")) {
            String[] parts = fullArg.split("=", 2);
            String name = parts[0].trim();
            String code = parts[1].trim();
            
            // Clean up quotes if user typed 'code'
            if (code.startsWith("'") && code.endsWith("'")) 
                code = code.substring(1, code.length() - 1);
            if (code.startsWith("\"") && code.endsWith("\"")) 
                code = code.substring(1, code.length() - 1);
            
            AliasEngine.set(name, code);
            term.printSuccess("Alias Saved: " + name + " -> " + code);
        } else {
            term.printError("Usage: alias {name}='{code}' | alias -d {name}");
        }
    }
}
