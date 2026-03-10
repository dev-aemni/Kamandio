package com.kamandio.commands;

import com.kamandio.commands.impl.*;
import java.util.HashMap;
import java.util.Map;

public class CommandRegistry {
    private Map<String, ICommand> commands = new HashMap<>();

    public CommandRegistry() {
        // --- CORE COMMANDS ---
        register(new CmdCorrupt());
        register(new CmdUtx());
        register(new CmdLem());
        register(new CmdTheme());
        register(new CmdScript());

        // --- FIX: REGISTER THE ID COMMAND ---
        register(new CmdId());

        // --- UTILS ---
        register(new CmdClear());
        register(new CmdOpen());
        // ... inside CommandRegistry constructor ...
        register(new CmdScan());
        register(new CmdFetch());
        register(new CmdHash());
        register(new CmdAlias());
        register(new CmdHelpx());
        register(new CmdPorts());
        register(new CmdProc());
        register(new CmdSlideshow());
        register(new CmdFeatures());
        register(new CmdQuickQuit());
        register(new CmdPlay());
    }

    private void register(ICommand cmd) {
        // Use lowercase to make matching case-insensitive
        commands.put(cmd.getName().toLowerCase(), cmd);
    }

    public ICommand get(String name) {
        return commands.get(name.toLowerCase());
    }
}
