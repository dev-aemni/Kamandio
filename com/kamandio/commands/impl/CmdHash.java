package com.kamandio.commands.impl;

import com.kamandio.commands.ICommand;
import com.kamandio.ui.TerminalPanel;
import java.io.File;
import java.io.FileInputStream;
import java.security.MessageDigest;

public class CmdHash implements ICommand {
    @Override
    public String getName() { return "hash"; }

    @Override
    public void execute(String[] args, TerminalPanel term) {
        if(args.length < 2) {
            term.printError("Usage: hash {file} [md5|sha1|sha256]");
            return;
        }
        
        String algo = args.length > 2 ? normalizeAlgo(args[2]) : "MD5";
        if (algo == null) {
            term.printError("Unsupported algorithm. Use md5, sha1, or sha256.");
            return;
        }
        
        try {
            File f = term.resolveFile(args[1]);
            if(!f.exists()) { term.printError("File not found."); return; }

            MessageDigest md = MessageDigest.getInstance(algo);
            try (FileInputStream fis = new FileInputStream(f)) {
                byte[] dataBytes = new byte[1024];
                int nread;
                while ((nread = fis.read(dataBytes)) != -1) {
                    md.update(dataBytes, 0, nread);
                }
            }
            
            byte[] mdbytes = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : mdbytes) sb.append(Integer.toString((b & 0xff) + 0x100, 16).substring(1));
            
            term.printLine(algo + ": " + sb.toString());
            
        } catch (Exception e) {
            term.printError("Error: " + e.getMessage());
        }
    }

    private String normalizeAlgo(String input) {
        String raw = input.trim().toUpperCase().replace("-", "");
        if ("MD5".equals(raw)) return "MD5";
        if ("SHA1".equals(raw)) return "SHA-1";
        if ("SHA256".equals(raw)) return "SHA-256";
        return null;
    }
}
