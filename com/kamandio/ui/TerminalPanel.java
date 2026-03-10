package com.kamandio.ui;

import com.kamandio.commands.CommandRegistry;
import com.kamandio.commands.ICommand;
import com.kamandio.utils.IdEngine;
import com.kamandio.utils.AliasEngine;
import com.kamandio.utils.UserPreferences;

import javax.imageio.ImageIO;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TerminalPanel extends JPanel {
    public interface SessionListener {
        void onFirstCommand(TerminalPanel panel, String firstCommand);
    }

    // --- Theme State ---
    private int themeMode = 0; // 0=Solid, 1=Gradient, 2=Image
    private Color colBackground = new Color(18, 18, 24);
    private Color[] bgGradients = {new Color(18, 18, 24), new Color(30, 30, 40)};
    private BufferedImage bgImage = null;
    
    private Color colForeground = new Color(220, 220, 220);
    private Color colPrompt     = new Color(0, 255, 127);
    private Color colError      = new Color(255, 85, 85);
    private Color colLinux      = new Color(255, 180, 100);

    // --- Title State ---
    private String currentAsciiArt = 
        "\n  K  K   AA   M   M   AA   N   N  DDDD   IIIII   OOO  \n" +
        "  K K   A  A  MM MM  A  A  NN  N  D   D    I    O   O \n" +
        "  KK    AAAA  M M M  AAAA  N N N  D   D    I    O   O \n" +
        "  K K   A  A  M   M  A  A  N  NN  D   D    I    O   O \n" +
        "  K  K  A  A  M   M  A  A  N   N  DDDD   IIIII   OOO  \n";
    private String currentTitleInfo = "  [MODULAR CORE | UTX | GOD | ID | LEM | ALIAS ONLINE]";
    private Color currentTitleColor = colPrompt;

    // --- Components ---
    private JTextPane textPane;
    private StyledDocument doc;
    private JTextField input;
    private JPanel inputPanel;
    private JLabel statusLabel;
    
    // --- Logic & History ---
    private Process shell;
    private BufferedWriter shellWriter;
    private ExecutorService shellReaderExecutor;
    private ExecutorService audioExecutor;
    private volatile boolean audioStopRequested = false;
    private Clip activeClip;
    private ScheduledExecutorService slideshowExecutor;
    private volatile boolean slideshowRunning = false;
    private File currentDir;
    private CommandRegistry registry;
    private List<String> history = new ArrayList<>();
    private int historyIndex = 0;
    private boolean hasUserActivity = false;
    private String firstUserCommand = null;
    private SessionListener sessionListener;

    public TerminalPanel() {
        setLayout(new BorderLayout());
        registry = new CommandRegistry();
        currentDir = new File(System.getProperty("user.dir"));
        
        // Load Saved Aliases
        AliasEngine.load();

        // 1. Output Area
        textPane = new BackgroundTextPane(); 
        textPane.setEditable(false);
        textPane.setFont(new Font("Consolas", Font.PLAIN, 15));
        textPane.setMargin(new Insets(10, 10, 10, 10));
        textPane.setCaretColor(Color.WHITE);
        doc = textPane.getStyledDocument();

        JScrollPane scroll = new JScrollPane(textPane);
        scroll.setBorder(null);
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        add(scroll, BorderLayout.CENTER);

        // 2. Input Area
        inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(50, 50, 50)));

        statusLabel = new JLabel(" Ready ");
        statusLabel.setFont(new Font("Consolas", Font.PLAIN, 12));
        inputPanel.add(statusLabel, BorderLayout.SOUTH);

        input = new JTextField();
        input.setFont(new Font("Consolas", Font.PLAIN, 16));
        input.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        input.setPreferredSize(new Dimension(200, 40));
        inputPanel.add(input, BorderLayout.CENTER);
        
        add(inputPanel, BorderLayout.SOUTH);

        // 3. Setup Listeners
        setupListeners();

        // 4. Init
        applyThemeUI();
        startShell();
        applySavedPreferences();
        printHeader();
    }

    private void setupListeners() {
        input.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    String cmd = input.getText();
                    if(cmd.trim().isEmpty()) return;
                    history.add(cmd);
                    historyIndex = history.size(); 
                    handleInput(cmd);
                }
                
                // History Up
                if (e.getKeyCode() == KeyEvent.VK_UP && historyIndex > 0) {
                    historyIndex--;
                    input.setText(history.get(historyIndex));
                }
                // History Down
                if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    if (historyIndex < history.size() - 1) {
                        historyIndex++;
                        input.setText(history.get(historyIndex));
                    } else {
                        historyIndex = history.size();
                        input.setText("");
                    }
                }
                
                // Ctrl+C (Stop)
                if (e.isControlDown() && e.getKeyCode() == KeyEvent.VK_C) {
                    append("^C", colError);
                    stopCurrentProcess();
                    e.consume();
                }
            }
        });
    }

    private void startShell() {
        try {
            shutdownShellReader();
            ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/Q");
            pb.directory(currentDir);
            pb.redirectErrorStream(true);
            pb.environment().put("PROMPT", "$G");
            pb.environment().put("PYTHONUNBUFFERED", "1");
            
            shell = pb.start();
            shellWriter = new BufferedWriter(new OutputStreamWriter(shell.getOutputStream()));
            
            shellReaderExecutor = Executors.newSingleThreadExecutor();
            shellReaderExecutor.submit(() -> {
                try (BufferedReader r = new BufferedReader(new InputStreamReader(shell.getInputStream(), "CP437"))) {
                    char[] buffer = new char[1024];
                    int charsRead;
                    while ((charsRead = r.read(buffer)) != -1) {
                        String chunk = new String(buffer, 0, charsRead);
                        if (!chunk.trim().equals(">")) append(chunk, colForeground);
                    }
                } catch (Exception e) {
                    reportException("Shell read error", e);
                }
            });
        } catch (Exception e) {
            reportException("Shell startup failed", e);
        }
    }

    private void stopCurrentProcess() {
        try {
            if (shell != null) shell.destroyForcibly();
            if (shellWriter != null) shellWriter.close();
            shell = null;
            shellWriter = null;
            shutdownShellReader();
            log("\n[Interrupted]\n", colError);
            startShell();
            append(currentDir.getName() + "> ", colPrompt);
        } catch (Exception e) {
            reportException("Failed to stop current process", e);
        }
    }

    public void handleInput(String cmd) {
        if (cmd == null || cmd.trim().isEmpty()) {
            return;
        }

        String normalizedCmd = cmd.trim();
        hasUserActivity = true;
        if (firstUserCommand == null) {
            firstUserCommand = normalizedCmd;
            if (sessionListener != null) {
                sessionListener.onFirstCommand(this, firstUserCommand);
            }
        }

        // Visual Echo
        append(currentDir.getName() + "> ", colPrompt);
        append(normalizedCmd + "\n", colForeground);
        input.setText("");

        // 1. Resolve Alias First
        String resolvedCmd = AliasEngine.resolve(normalizedCmd);
        
        // 2. Parse Command
        String[] parts = resolvedCmd.trim().split("\\s+");
        String commandName = parts[0].toLowerCase();

        // 3. Custom Java Command (Priority)
        ICommand customCmd = registry.get(commandName);
        if(customCmd != null) {
            customCmd.execute(parts, this);
            return; 
        }

        // 4. Directory Sync (Java needs to know current dir)
        if(commandName.equals("cd")) {
            if(parts.length > 1) {
                File target = resolveFile(parts[1]);
                if(target.exists() && target.isDirectory()) {
                    currentDir = target;
                    sendToShell("cd /d \"" + currentDir.getAbsolutePath() + "\"");
                    return;
                }
            }
        }

        // 5. Linux Translations
        String translatedCmd = translateLinux(resolvedCmd);
        
        // 6. Send to Windows Shell
        sendToShell(translatedCmd);
    }

    private String translateLinux(String cmd) {
        String[] parts = cmd.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) {
            return "";
        }
        String base = parts[0].toLowerCase();
        String args = cmd.length() > base.length() ? cmd.substring(base.length()).trim() : "";

        switch (base) {
            case "ls": return args.contains("-a") ? "dir /a" : "dir " + args;
            case "cp": return "copy " + args;
            case "mv": return "move " + args;
            case "rm":
                if (args.isEmpty()) {
                    printError("rm requires a target.");
                    return "";
                }
                if (isDangerousDeleteTarget(args)) {
                    printError("Blocked dangerous delete target: " + args);
                    return "";
                }
                return (args.contains("-rf") || args.contains("-r"))
                    ? "rmdir /s /q " + args.replace("-rf", "").replace("-r", "").trim()
                    : "del " + args;
            case "cat": return "type " + args;
            case "grep": return "findstr " + args;
            case "pwd": return "cd";
            case "clear": clearScreen(); return "";
            case "ifconfig": return "ipconfig " + args;
            case "touch": return "type nul > " + args;
            case "nano": case "vim": return "notepad " + args;
            default: return cmd;
        }
    }

    private boolean isDangerousDeleteTarget(String args) {
        String normalized = args.trim().toLowerCase();
        return normalized.equals("/")
            || normalized.equals("\\")
            || normalized.equals("*")
            || normalized.equals("/*")
            || normalized.equals("\\*")
            || normalized.matches("^[a-z]:\\\\?$")
            || normalized.contains("..");
    }

    private void sendToShell(String cmd) {
        if(cmd.isEmpty()) return;
        if (shellWriter == null) {
            printError("Shell is not ready.");
            return;
        }
        try {
            shellWriter.write(cmd);
            shellWriter.newLine();
            shellWriter.flush();
        } catch (Exception e) {
            reportException("Pipe error", e);
        }
    }

    // ==========================================
    // THEME & TITLE LOADERS
    // ==========================================

    public void loadTheme(File f) {
        try {
            String content = Files.readString(f.toPath());
            boolean isImageTheme = content.contains(".KAMANDIO_IMAGE_THEME")
                || content.contains("Image:kmdith{")
                || f.getName().toLowerCase().endsWith(".kmdith");

            if(isImageTheme) {
                int bgStart = content.indexOf("bg{");
                if (bgStart != -1) {
                    int bgEnd = content.indexOf("}", bgStart);
                    String b64 = content.substring(bgStart + 3, bgEnd).replaceAll("\\s", "");
                    byte[] imgBytes = Base64.getDecoder().decode(b64);
                    bgImage = ImageIO.read(new ByteArrayInputStream(imgBytes));
                    themeMode = 2; 
                }
                Color[] fg = extractGradientBlock(content, "fg");
                if(fg.length > 0) colForeground = fg[0];
                colPrompt = extractHex(content, "prompt");
            } else if(content.contains("Solid:kmdth{")) {
                themeMode = 0;
                colBackground = extractHex(content, "bg");
                colForeground = extractHex(content, "fg");
                colPrompt = extractHex(content, "prompt");
            } else if(content.contains("Gradient:kmdth{")) {
                themeMode = 1;
                bgGradients = extractGradientBlock(content, "bg");
                Color[] fg = extractGradientBlock(content, "fg");
                if(fg.length > 0) colForeground = fg[0];
                colPrompt = extractHex(content, "prompt");
            }
            applyThemeUI();
            printSuccess("Theme Loaded.");
        } catch(Exception e) {
            reportException("Theme error", e);
        }
    }

    public void loadTitle(File f) {
        try {
            String s = Files.readString(f.toPath());
            if (!s.contains(".KAMANDIO_TITLE")) return;
            Matcher mCol = Pattern.compile("color\\s*=\\s*(#[A-Fa-f0-9]{6})").matcher(s);
            if (mCol.find()) currentTitleColor = Color.decode(mCol.group(1));
            Matcher mInfo = Pattern.compile("info\\s*=\\s*\"([^\"]*)\"").matcher(s);
            if (mInfo.find()) currentTitleInfo = mInfo.group(1);
            int start = s.indexOf("art_start");
            int end = s.indexOf("art_end");
            if (start != -1 && end != -1) currentAsciiArt = "\n" + s.substring(start + 9, end).trim();
            clearScreen();
        } catch (Exception e) {
            reportException("Title load error", e);
        }
    }

    public synchronized void startSlideshow(String mode, File folder, int intervalSeconds, boolean persist) {
        if (folder == null || !folder.exists() || !folder.isDirectory()) {
            printError("Slideshow folder not found: " + (folder == null ? "null" : folder.getPath()));
            return;
        }
        if (intervalSeconds < 1) {
            printError("Slideshow interval must be >= 1 second.");
            return;
        }

        String effectiveMode = mode == null ? "" : mode.trim().toLowerCase();
        String extension;
        if ("theme".equals(effectiveMode)) {
            extension = ".kmdth";
        } else if ("title".equals(effectiveMode)) {
            extension = ".kmdtitle";
        } else {
            printError("Slideshow mode must be 'theme' or 'title'.");
            return;
        }

        File[] raw = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(extension));
        if (raw == null || raw.length == 0) {
            printError("No " + extension + " files found in: " + folder.getPath());
            return;
        }

        List<File> files = new ArrayList<>();
        Collections.addAll(files, raw);
        files.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));

        stopSlideshow();
        slideshowRunning = true;
        slideshowExecutor = Executors.newSingleThreadScheduledExecutor();

        final int[] index = {0};
        Runnable tick = () -> {
            if (!slideshowRunning) return;
            File next = files.get(index[0] % files.size());
            index[0]++;
            SwingUtilities.invokeLater(() -> {
                if ("theme".equals(effectiveMode)) {
                    loadTheme(next);
                } else {
                    loadTitle(next);
                }
                printLine("[slideshow] " + effectiveMode + " -> " + next.getName());
            });
        };

        // Apply first preset immediately, then schedule future ticks.
        tick.run();
        slideshowExecutor.scheduleAtFixedRate(tick, intervalSeconds, intervalSeconds, TimeUnit.SECONDS);
        printSuccess("Slideshow started (" + effectiveMode + ", " + intervalSeconds + "s, files=" + files.size() + ")");

        if (persist) {
            UserPreferences prefs = UserPreferences.load();
            prefs.slideshowEnabled = true;
            prefs.slideshowMode = effectiveMode;
            prefs.slideshowPath = folder.getPath();
            prefs.slideshowIntervalSeconds = intervalSeconds;
            prefs.save();
            printSuccess("Slideshow saved to startup preferences.");
        }
    }

    public synchronized void stopSlideshow() {
        slideshowRunning = false;
        if (slideshowExecutor != null) {
            slideshowExecutor.shutdownNow();
            slideshowExecutor = null;
        }
    }

    public synchronized void playMedia(String mode, File target, boolean nonstop, boolean loop, boolean persist, boolean unset) {
        String normalizedMode = mode == null ? "" : mode.trim().toLowerCase();
        if (!"music".equals(normalizedMode) && !"video".equals(normalizedMode)) {
            printError("play mode must be music or video");
            return;
        }
        if (target == null || !target.exists()) {
            printError("Media path not found: " + (target == null ? "null" : target.getPath()));
            return;
        }

        if (unset) {
            UserPreferences off = UserPreferences.load();
            off.playEnabled = false;
            off.playMode = "music";
            off.playPath = "";
            off.playNonstop = false;
            off.playLoop = false;
            off.save();
            printSuccess("play startup preference removed.");
        }

        List<File> playlist = buildMediaPlaylist(target, normalizedMode, nonstop);
        if (playlist.isEmpty()) {
            printError("No supported " + normalizedMode + " files found.");
            return;
        }

        if ("music".equals(normalizedMode)) {
            startAudioPlaylist(playlist, loop);
        } else {
            openVideoPlaylistInTab(playlist, loop);
        }

        if (persist && !unset) {
            UserPreferences on = UserPreferences.load();
            on.playEnabled = true;
            on.playMode = normalizedMode;
            on.playPath = target.getPath();
            on.playNonstop = nonstop;
            on.playLoop = loop;
            on.save();
            printSuccess("play startup preference saved.");
        }
    }

    private List<File> buildMediaPlaylist(File target, String mode, boolean nonstop) {
        List<File> out = new ArrayList<>();
        if (target.isDirectory()) {
            File[] files = target.listFiles();
            if (files != null) {
                for (File f : files) {
                    if ("music".equals(mode) && isAudioFile(f.getName())) out.add(f);
                    if ("video".equals(mode) && isVideoFile(f.getName())) out.add(f);
                }
            }
        } else {
            if ("music".equals(mode) && isAudioFile(target.getName())) out.add(target);
            if ("video".equals(mode) && isVideoFile(target.getName())) out.add(target);
            if (nonstop) {
                File parent = target.getParentFile();
                if (parent != null && parent.exists()) {
                    out.clear();
                    File[] files = parent.listFiles();
                    if (files != null) {
                        for (File f : files) {
                            if ("music".equals(mode) && isAudioFile(f.getName())) out.add(f);
                            if ("video".equals(mode) && isVideoFile(f.getName())) out.add(f);
                        }
                    }
                }
            }
        }
        out.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        return out;
    }

    private synchronized void startAudioPlaylist(List<File> playlist, boolean loop) {
        stopAudioPlayback();
        audioStopRequested = false;
        audioExecutor = Executors.newSingleThreadExecutor();
        audioExecutor.submit(() -> {
            try {
                do {
                    for (File f : playlist) {
                        if (audioStopRequested) return;
                        playSingleAudioFile(f);
                    }
                } while (loop && !audioStopRequested);
            } catch (Exception e) {
                reportException("Audio playback error", e);
            }
        });
        printSuccess("Audio playback started (" + playlist.size() + " file(s)).");
    }

    private void playSingleAudioFile(File file) {
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(file)) {
            Clip clip = AudioSystem.getClip();
            synchronized (this) {
                activeClip = clip;
            }
            clip.open(stream);
            clip.start();
            printLine("[play] music -> " + file.getName());
            while (!audioStopRequested && clip.isOpen() && clip.isRunning()) {
                Thread.sleep(120);
            }
            clip.stop();
            clip.close();
        } catch (Exception e) {
            printError("Cannot play audio internally: " + file.getName() + " (" + e.getMessage() + ")");
        } finally {
            synchronized (this) {
                activeClip = null;
            }
        }
    }

    public synchronized void stopAudioPlayback() {
        audioStopRequested = true;
        if (activeClip != null) {
            try {
                activeClip.stop();
                activeClip.close();
            } catch (Exception ignored) {
            }
            activeClip = null;
        }
        if (audioExecutor != null) {
            audioExecutor.shutdownNow();
            audioExecutor = null;
        }
    }

    private void openVideoPlaylistInTab(List<File> playlist, boolean loop) {
        Window w = SwingUtilities.getWindowAncestor(this);
        if (w instanceof TerminalWindow) {
            ((TerminalWindow) w).openVideoTab(playlist, loop);
            printSuccess("Video tab opened (" + playlist.size() + " file(s)).");
            return;
        }
        printError("Unable to open video tab.");
    }

    private boolean isAudioFile(String name) {
        String lower = name.toLowerCase();
        return lower.endsWith(".mp3") || lower.endsWith(".wav") || lower.endsWith(".aiff") || lower.endsWith(".au")
            || lower.endsWith(".ogg") || lower.endsWith(".flac") || lower.endsWith(".m4a") || lower.endsWith(".aac");
    }

    private boolean isVideoFile(String name) {
        String lower = name.toLowerCase();
        return lower.endsWith(".mp4") || lower.endsWith(".mkv") || lower.endsWith(".avi")
            || lower.endsWith(".mov") || lower.endsWith(".wmv") || lower.endsWith(".webm");
    }

    private Color extractHex(String d, String k) {
        Matcher m = Pattern.compile(k + "\\s*=\\s*(#[A-Fa-f0-9]{6})").matcher(d);
        return m.find() ? Color.decode(m.group(1)) : Color.WHITE;
    }
    private Color[] extractGradientBlock(String d, String b) {
        Matcher m = Pattern.compile(b + "\\s*\\{([^}]+)\\}").matcher(d);
        if (m.find()) {
            List<Color> c = new ArrayList<>();
            Matcher h = Pattern.compile("#[A-Fa-f0-9]{6}").matcher(m.group(1));
            while(h.find()) c.add(Color.decode(h.group()));
            return c.toArray(new Color[0]);
        }
        return new Color[]{Color.BLACK};
    }

    private void applyThemeUI() {
        if (themeMode == 0) {
            textPane.setBackground(colBackground); textPane.setOpaque(true);
            inputPanel.setBackground(colBackground); input.setBackground(colBackground);
            input.setOpaque(true);
        } else if (themeMode == 1) {
            textPane.setOpaque(false);
            Color base = bgGradients[bgGradients.length - 1];
            inputPanel.setBackground(base);
            input.setBackground(base);
            input.setOpaque(true);
        } else if (themeMode == 2) {
            textPane.setOpaque(false);
            // Keep input area opaque enough for readability over image backgrounds.
            inputPanel.setBackground(new Color(10, 10, 14, 235));
            input.setBackground(new Color(20, 20, 28, 245));
            input.setOpaque(true);
        }
        inputPanel.setOpaque(true);
        inputPanel.setPreferredSize(new Dimension(0, 64));
        inputPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(70, 70, 70)));
        input.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        statusLabel.setForeground(colForeground);
        statusLabel.setOpaque(false);
        input.setForeground(colForeground);
        input.setCaretColor(colPrompt);
        textPane.repaint();
    }

    // Helpers
    private void printHeader() {
        append(currentAsciiArt + "\n", currentTitleColor);
        append(currentTitleInfo + "\n\n", colForeground);
    }
    public void clearScreen() { textPane.setText(""); printHeader(); }
    public void printError(String msg) { append(msg + "\n", colError); }
    public void printSuccess(String msg) { append(msg + "\n", colPrompt); }
    public void printLine(String msg) { append(msg + "\n", colForeground); }
    public void focusInput() { input.requestFocusInWindow(); }

    private void log(String s, Color c) { append(s, c); }
    private void append(String s, Color c) {
        SwingUtilities.invokeLater(() -> {
            try {
                SimpleAttributeSet set = new SimpleAttributeSet();
                StyleConstants.setForeground(set, c);
                doc.insertString(doc.getLength(), s, set);
                textPane.setCaretPosition(doc.getLength());
            } catch (Exception e) {
                System.err.println("[Kamandio][UI append] " + e.getMessage());
            }
        });
    }

    public File resolveFile(String path) {
        if (path.matches("\\d+") && path.length() >= 3) {
            try { path = IdEngine.decode(path); } catch (Exception e) { reportException("ID decode failed", e); }
        }
        File f = new File(currentDir, path);
        if (!f.exists()) f = new File(path);
        try { return f.getCanonicalFile(); } catch(Exception e) { return f; }
    }

    public void disposeTerminal() {
        stopSlideshow();
        stopAudioPlayback();
        try {
            if (shellWriter != null) {
                shellWriter.close();
            }
        } catch (Exception e) {
            System.err.println("[Kamandio][disposeTerminal] Failed to close shell writer: " + e.getMessage());
        }
        if (shell != null) {
            shell.destroyForcibly();
            shell = null;
        }
        shellWriter = null;
        shutdownShellReader();
    }

    public void setSessionListener(SessionListener listener) {
        this.sessionListener = listener;
    }

    public boolean hasCloseWarningNeeded() {
        String pending = input == null ? "" : input.getText();
        return hasUserActivity || (pending != null && !pending.trim().isEmpty());
    }

    private void shutdownShellReader() {
        if (shellReaderExecutor != null) {
            shellReaderExecutor.shutdownNow();
            shellReaderExecutor = null;
        }
    }

    private void applySavedPreferences() {
        try {
            UserPreferences prefs = UserPreferences.load();

            if (!prefs.startupTheme.isEmpty()) {
                File themeFile = resolveFile(prefs.startupTheme);
                if (themeFile.exists()) {
                    loadTheme(themeFile);
                }
            }

            if (!prefs.startupTitle.isEmpty()) {
                File titleFile = resolveFile(prefs.startupTitle);
                if (titleFile.exists()) {
                    loadTitle(titleFile);
                }
            }

            if (prefs.slideshowEnabled && !prefs.slideshowPath.isEmpty()) {
                File slideFolder = resolveFile(prefs.slideshowPath);
                startSlideshow(prefs.slideshowMode, slideFolder, prefs.slideshowIntervalSeconds, false);
            }

            if (prefs.playEnabled && !prefs.playPath.isEmpty()) {
                File mediaTarget = resolveFile(prefs.playPath);
                playMedia(prefs.playMode, mediaTarget, prefs.playNonstop, prefs.playLoop, false, false);
            }
        } catch (Exception e) {
            reportException("Preference apply error", e);
        }
    }

    private void reportException(String context, Exception e) {
        String msg = (e == null || e.getMessage() == null) ? "unknown error" : e.getMessage();
        printError(context + ": " + msg);
        if (e != null) {
            System.err.println("[Kamandio][" + context + "] " + e);
        }
    }

    // Background Paint
    private class BackgroundTextPane extends JTextPane {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            int w = getWidth(), h = getHeight();
            if (themeMode == 1 && bgGradients != null) {
                float[] f = new float[bgGradients.length];
                for (int i = 0; i < bgGradients.length; i++) f[i] = (float) i / (bgGradients.length - 1);
                LinearGradientPaint p = new LinearGradientPaint(new Point2D.Float(0, 0), new Point2D.Float(0, h), f, bgGradients);
                g2d.setPaint(p); g2d.fillRect(0, 0, w, h);
            } else if (themeMode == 2 && bgImage != null) {
                g2d.drawImage(bgImage, 0, 0, w, h, this);
                g2d.setColor(new Color(0, 0, 0, 100)); g2d.fillRect(0, 0, w, h);
            }
            g2d.dispose();
            super.paintComponent(g); 
        }
    }
}
