package com.kamandio.ui;

import javax.swing.*;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.Desktop;
import java.io.File;
import java.util.List;

public class TerminalWindow extends JFrame {
    private final JTabbedPane tabs;
    private final JPanel topBar;
    private int sessionCounter = 1;

    public TerminalWindow() {
        setTitle("Kamandio Ultimate");
        setSize(1100, 750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setWindowIcon();

        tabs = new JTabbedPane();
        tabs.setBackground(new Color(20, 20, 20));
        tabs.setForeground(new Color(240, 240, 240));
        tabs.setOpaque(true);
        tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        tabs.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                highlight = new Color(70, 70, 82);
                lightHighlight = new Color(70, 70, 82);
                shadow = new Color(18, 18, 22);
                darkShadow = new Color(12, 12, 16);
            }
        });
        tabs.addChangeListener(e -> focusSelectedTerminal());

        topBar = buildTopBar();

        JPanel root = new JPanel(new BorderLayout());
        root.add(topBar, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);

        setupHotkeys();
        setupWindowCleanup();
        addNewTab();
    }

    public void addNewTab() {
        TerminalPanel panel = new TerminalPanel();
        panel.setSessionListener((sessionPanel, firstCommand) -> renameTabFromFirstCommand(sessionPanel, firstCommand));
        tabs.addTab("Session " + sessionCounter++, panel);
        int idx = tabs.indexOfComponent(panel);
        if (idx >= 0) {
            tabs.setForegroundAt(idx, new Color(245, 245, 245));
            tabs.setBackgroundAt(idx, new Color(28, 28, 34));
        }
        tabs.setSelectedComponent(panel);
        panel.focusInput();
    }

    private void closeCurrentTab() {
        int index = tabs.getSelectedIndex();
        if (index < 0) return;

        Component tab = tabs.getComponentAt(index);
        if (tab instanceof TerminalPanel) {
            TerminalPanel panel = (TerminalPanel) tab;
            if (panel.hasCloseWarningNeeded()) {
                int choice = JOptionPane.showConfirmDialog(
                    this,
                    "This tab has command activity or typed input.\nClose it anyway?",
                    "Close Tab Warning",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
                );
                if (choice != JOptionPane.YES_OPTION) {
                    panel.focusInput();
                    return;
                }
            }
            panel.disposeTerminal();
        }
        tabs.removeTabAt(index);

        if (tabs.getTabCount() == 0) {
            addNewTab();
        } else {
            focusSelectedTerminal();
        }
    }

    private JPanel buildTopBar() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        top.setBackground(new Color(26, 26, 30));

        JButton newTab = new JButton("+ New Tab");
        JButton closeTab = new JButton("- Close Tab");
        JLabel hint = new JLabel("Hotkeys: Ctrl+T | Ctrl+W | Ctrl+Tab");
        hint.setForeground(new Color(180, 180, 180));

        newTab.addActionListener(e -> addNewTab());
        closeTab.addActionListener(e -> closeCurrentTab());

        top.add(newTab);
        top.add(closeTab);
        top.add(hint);
        return top;
    }

    private void setupHotkeys() {
        JRootPane root = getRootPane();
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_T, InputEvent.CTRL_DOWN_MASK), "newTab");
        am.put("newTab", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addNewTab();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_W, InputEvent.CTRL_DOWN_MASK), "closeTab");
        am.put("closeTab", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                closeCurrentTab();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_TAB, InputEvent.CTRL_DOWN_MASK), "nextTab");
        am.put("nextTab", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int count = tabs.getTabCount();
                if (count < 2) return;
                tabs.setSelectedIndex((tabs.getSelectedIndex() + 1) % count);
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_TAB, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK), "prevTab");
        am.put("prevTab", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int count = tabs.getTabCount();
                if (count < 2) return;
                int current = tabs.getSelectedIndex();
                tabs.setSelectedIndex((current - 1 + count) % count);
            }
        });
    }

    private void setupWindowCleanup() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                for (int i = 0; i < tabs.getTabCount(); i++) {
                    Component tab = tabs.getComponentAt(i);
                    if (tab instanceof TerminalPanel) {
                        ((TerminalPanel) tab).disposeTerminal();
                    }
                }
            }
        });
    }

    private void focusSelectedTerminal() {
        Component selected = tabs.getSelectedComponent();
        if (selected instanceof TerminalPanel) {
            ((TerminalPanel) selected).focusInput();
        }
    }

    public void openVideoTab(List<File> files, boolean loop) {
        if (files == null || files.isEmpty()) {
            return;
        }

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel info = new JLabel("Video mode uses system player. Loop=" + loop + ", files=" + files.size());
        panel.add(info, BorderLayout.NORTH);

        DefaultListModel<File> model = new DefaultListModel<>();
        for (File f : files) model.addElement(f);
        JList<File> list = new JList<>(model);
        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index, boolean sel, boolean focus) {
                Component c = super.getListCellRendererComponent(l, value, index, sel, focus);
                if (value instanceof File) setText(((File) value).getName());
                return c;
            }
        });
        list.setSelectedIndex(0);
        panel.add(new JScrollPane(list), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton openSel = new JButton("Open Selected");
        JButton openFirst = new JButton("Open First");
        JButton closeTab = new JButton("Close Tab");
        actions.add(openSel);
        actions.add(openFirst);
        actions.add(closeTab);
        panel.add(actions, BorderLayout.SOUTH);

        openSel.addActionListener(e -> {
            File selected = list.getSelectedValue();
            if (selected != null) openExternally(selected);
        });
        openFirst.addActionListener(e -> openExternally(files.get(0)));
        closeTab.addActionListener(e -> {
            int idx = tabs.indexOfComponent(panel);
            if (idx >= 0) tabs.removeTabAt(idx);
        });

        String title = "Video: " + files.get(0).getName();
        if (title.length() > 24) title = title.substring(0, 24) + "...";
        tabs.addTab(title, panel);
        tabs.setSelectedComponent(panel);
        openExternally(files.get(0));
    }

    private void renameTabFromFirstCommand(TerminalPanel panel, String firstCommand) {
        int index = tabs.indexOfComponent(panel);
        if (index < 0 || firstCommand == null || firstCommand.trim().isEmpty()) {
            return;
        }
        // Use a compact title so the tab strip remains readable.
        String[] tokens = firstCommand.trim().split("\\s+");
        String title = tokens.length > 0 ? tokens[0] : "Session";
        if (title.length() > 14) {
            title = title.substring(0, 14);
        }
        tabs.setTitleAt(index, title);
    }

    private void setWindowIcon() {
        try {
            File iconFile = new File(System.getProperty("user.dir"), "imgs/logos/logo256px.png");
            if (!iconFile.exists()) return;
            Image icon = new ImageIcon(iconFile.getAbsolutePath()).getImage();
            if (icon != null) {
                setIconImage(icon);
            }
        } catch (Exception e) {
            System.err.println("[Kamandio][WindowIcon] " + e.getMessage());
        }
    }

    private void openExternally(File file) {
        try {
            if (!Desktop.isDesktopSupported()) return;
            Desktop.getDesktop().open(file);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to open video: " + e.getMessage(), "Video Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
