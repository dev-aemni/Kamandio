package com.kamandio.tests;

import com.kamandio.commands.CommandRegistry;
import com.kamandio.commands.ICommand;

public class CommandRegistrySelfTest {
    public static void main(String[] args) {
        CommandRegistry registry = new CommandRegistry();
        ICommand cmd = registry.get("slideshow");
        if (cmd == null) {
            throw new RuntimeException("slideshow command is NOT registered");
        }
        System.out.println("CommandRegistrySelfTest: PASS -> " + cmd.getName());
    }
}
