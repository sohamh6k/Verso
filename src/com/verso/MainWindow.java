
package com.verso;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class MainWindow extends JFrame {

    // Application theme
    private static final Color BACKGROUND = Color.decode("#101318");
    private static final Color SURFACE = Color.decode("#191D25");
    private static final Color HEADER = Color.decode("#222731");
    private static final Color BORDER = Color.decode("#2C3340");

    private static final Color TEXT = Color.decode("#F3F4F6");
    private static final Color MUTED = Color.decode("#8E97A7");

    private static final Color ACCENT = Color.decode("#6366F1");
    private static final Color ACCENT_HOVER = Color.decode("#818CF8");

    private static final Color REMOVED = Color.decode("#612D38");
    private static final Color ADDED = Color.decode("#234B39");

    private static final Color RED_TEXT = Color.decode("#FCA5A5");
    private static final Color GREEN_TEXT = Color.decode("#86EFAC");

    private static final Font UI_FONT =
            new Font("Segoe UI", Font.PLAIN, 13);

    private static final Font EDITOR_FONT =
            new Font("Monospaced", Font.PLAIN, 14);

    private final JTextArea originalText = new JTextArea();
    private final JTextArea modifiedText = new JTextArea();

    private final JTextPane originalResult = createResultPane();
    private final JTextPane modifiedResult = createResultPane();

    private final JLabel statistics = new JLabel("Ready to compare");

    private final JCheckBox liveCompare =
            new JCheckBox("Live Compare");

    private final CardLayout cardLayout = new CardLayout();

    private final JPanel pages = new JPanel(cardLayout);

    private final JButton editTab =
            createButton("Edit Text", false);

    private final JButton comparisonTab =
            createButton("Comparison", false);

    private final Timer compareTimer =
            new Timer(400, e -> compareText(false));

    private boolean updatingEditors = false;

    private String currentPage = "edit";

    public MainWindow() {

        setTitle("Verso");
        setSize(1200, 750);
        setMinimumSize(new Dimension(850, 550));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 14));

        root.setBackground(BACKGROUND);
        root.setBorder(
                BorderFactory.createEmptyBorder(18, 20, 12, 20)
        );

        setContentPane(root);

        configureEditor(originalText);
        configureEditor(modifiedText);

        // Main application sections
        root.add(createHeader(), BorderLayout.NORTH);

        createPages();

        root.add(pages, BorderLayout.CENTER);
        root.add(createStatusBar(), BorderLayout.SOUTH);

        // Live comparison
        compareTimer.setRepeats(false);

        liveCompare.addActionListener(e -> {

            compareTimer.stop();

            if (liveCompare.isSelected()) {
                compareText(false);
            }
        });

        addEditorListener(originalText);
        addEditorListener(modifiedText);
        setupShortcuts();

        showPage("edit");

        setLocationRelativeTo(null);


    }

    // Creates the application header
    private JPanel createHeader() {

        JPanel header = new JPanel();

        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(BACKGROUND);

        JPanel branding = new JPanel(new BorderLayout());

        branding.setBackground(BACKGROUND);

        JLabel title = new JLabel("verso.");

        title.setFont(new Font("Segoe UI", Font.BOLD, 34));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel("A clearer view of change.");

        subtitle.setFont(UI_FONT);
        subtitle.setForeground(MUTED);

        JPanel brandText = new JPanel();

        brandText.setLayout(
                new BoxLayout(brandText, BoxLayout.Y_AXIS)
        );

        brandText.setBackground(BACKGROUND);

        brandText.add(title);
        brandText.add(subtitle);

        JLabel offline = new JLabel("Offline");

        offline.setFont(UI_FONT);
        offline.setForeground(GREEN_TEXT);

        branding.add(brandText, BorderLayout.WEST);
        branding.add(offline, BorderLayout.EAST);

        header.add(branding);
        header.add(Box.createVerticalStrut(22));

        // Comparison controls
        JButton compareButton =
                createButton("Compare Text", true);

        JButton swapButton =
                createButton("Swap", false);

        JButton clearButton =
                createButton("Clear", false);

        compareButton.addActionListener(
                e -> compareText(true)
        );

        swapButton.addActionListener(e -> swapText());
        clearButton.addActionListener(e -> clearText());

        JPanel controls = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        controls.setBackground(BACKGROUND);

        controls.add(compareButton);
        controls.add(swapButton);
        controls.add(clearButton);
        JButton filesButton = createButton("Files", false);

        FileActions.attachMenu(
                filesButton,
                this,
                originalText,
                modifiedText
        );

        controls.add(filesButton);

        liveCompare.setFont(UI_FONT);
        liveCompare.setForeground(MUTED);
        liveCompare.setOpaque(false);
        liveCompare.setFocusPainted(false);

        JPanel toolbar = new JPanel(new BorderLayout());

        toolbar.setBackground(BACKGROUND);

        toolbar.add(controls, BorderLayout.WEST);
        toolbar.add(liveCompare, BorderLayout.EAST);

        header.add(toolbar);
        header.add(Box.createVerticalStrut(16));

        // Navigation buttons
        JPanel navigation = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        navigation.setBackground(BACKGROUND);

        editTab.addActionListener(
                e -> showPage("edit")
        );

        comparisonTab.addActionListener(
                e -> showPage("comparison")
        );

        navigation.add(editTab);
        navigation.add(comparisonTab);

        header.add(navigation);

        return header;
    }

    // Creates a themed button
    private JButton createButton(String text, boolean primary) {

        JButton button = new JButton(text);

        button.setUI(new BasicButtonUI());
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));

        button.setForeground(TEXT);
        button.setBackground(primary ? ACCENT : HEADER);

        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setRolloverEnabled(false);

        button.setBorder(
                BorderFactory.createEmptyBorder(10, 18, 10, 18)
        );

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {

                button.setBackground(
                        primary ? ACCENT_HOVER : BORDER
                );
            }

            @Override
            public void mouseExited(MouseEvent e) {

                if (button == editTab
                        || button == comparisonTab) {

                    updateNavigation();

                } else {

                    button.setBackground(
                            primary ? ACCENT : HEADER
                    );
                }
            }
        });

        return button;
    }

    // Creates the editor and comparison pages
    private void createPages() {

        pages.setBackground(BACKGROUND);

        JSplitPane editorSplit = createSplitPane(

                createPanel(
                        "Original Text",
                        createScrollPane(originalText, false)
                ),

                createPanel(
                        "Modified Text",
                        createScrollPane(modifiedText, false)
                )
        );

        JScrollPane originalScroll =
                createScrollPane(originalResult, true);

        JScrollPane modifiedScroll =
                createScrollPane(modifiedResult, true);

        // Synchronised vertical scrolling
        modifiedScroll.getVerticalScrollBar().setModel(
                originalScroll.getVerticalScrollBar().getModel()
        );

        JSplitPane resultSplit = createSplitPane(

                createPanel("Original Text", originalScroll),

                createPanel("Modified Text", modifiedScroll)
        );

        pages.add(editorSplit, "edit");
        pages.add(resultSplit, "comparison");
    }

    private void showPage(String page) {

        currentPage = page;

        cardLayout.show(pages, page);

        updateNavigation();
    }

    private void updateNavigation() {

        boolean editing = currentPage.equals("edit");

        editTab.setBackground(
                editing ? HEADER : BACKGROUND
        );

        comparisonTab.setBackground(
                editing ? BACKGROUND : HEADER
        );

        editTab.setForeground(
                editing ? TEXT : MUTED
        );

        comparisonTab.setForeground(
                editing ? MUTED : TEXT
        );
    }

    // Creates a themed text panel
    private JPanel createPanel(String title, Component component) {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(SURFACE);

        panel.setPreferredSize(new Dimension(500, 400));
        panel.setMinimumSize(new Dimension(0, 0));

        panel.setBorder(
                BorderFactory.createLineBorder(BORDER)
        );

        JLabel label = new JLabel(title);

        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(TEXT);

        JPanel panelHeader = new JPanel(new BorderLayout());

        panelHeader.setBackground(HEADER);

        panelHeader.setBorder(
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        );

        panelHeader.add(label, BorderLayout.WEST);

        panel.add(panelHeader, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);

        return panel;
    }

    private JSplitPane createSplitPane(
            Component left, Component right) {

        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                left,
                right
        );

        split.setUI(new BasicSplitPaneUI());

        split.setBackground(BACKGROUND);
        split.setBorder(null);

        split.setDividerSize(12);
        split.setResizeWeight(0.5);
        split.setContinuousLayout(true);

        BasicSplitPaneUI ui =
                (BasicSplitPaneUI) split.getUI();

        ui.getDivider().setBackground(BACKGROUND);
        ui.getDivider().setBorder(null);

        return split;
    }

    // Configures the editable text areas
    private void configureEditor(JTextArea area) {

        area.setFont(EDITOR_FONT);

        area.setBackground(SURFACE);
        area.setForeground(TEXT);
        area.setCaretColor(TEXT);

        area.setSelectionColor(ACCENT);
        area.setSelectedTextColor(Color.WHITE);

        area.setMargin(new Insets(14, 14, 14, 14));

        area.setTabSize(4);
        area.setLineWrap(false);
        area.setBorder(null);
    }

    // Creates a read-only comparison pane
    private JTextPane createResultPane() {

        JTextPane pane = new JTextPane() {

            @Override
            public boolean getScrollableTracksViewportWidth() {
                return false;
            }
        };

        pane.setEditable(false);
        pane.setFont(EDITOR_FONT);

        pane.setBackground(SURFACE);
        pane.setForeground(TEXT);

        pane.setSelectionColor(ACCENT);
        pane.setSelectedTextColor(Color.WHITE);

        pane.setMargin(new Insets(14, 14, 14, 14));

        return pane;
    }

    // Creates a scroll pane using our custom theme
    private JScrollPane createScrollPane(
            Component component, boolean result) {

        JScrollPane scroll = new JScrollPane(component);

        scroll.setBorder(null);
        scroll.setViewportBorder(null);

        scroll.getViewport().setBackground(SURFACE);

        scroll.setVerticalScrollBarPolicy(
                result
                        ? JScrollPane.VERTICAL_SCROLLBAR_ALWAYS
                        : JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        scroll.setHorizontalScrollBarPolicy(
                result
                        ? JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS
                        : JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        styleScrollBar(scroll.getVerticalScrollBar());
        styleScrollBar(scroll.getHorizontalScrollBar());

        JPanel corner = new JPanel();

        corner.setBackground(SURFACE);

        scroll.setCorner(
                JScrollPane.LOWER_RIGHT_CORNER,
                corner
        );

        return scroll;
    }

    // Custom minimal scrollbars
    private void styleScrollBar(JScrollBar scrollBar) {

        scrollBar.setPreferredSize(new Dimension(11, 11));
        scrollBar.setUnitIncrement(16);

        scrollBar.setUI(new BasicScrollBarUI() {

            @Override
            protected void configureScrollBarColors() {

                thumbColor = BORDER;
                trackColor = SURFACE;
            }

            @Override
            protected JButton createDecreaseButton(
                    int orientation) {

                return createEmptyButton();
            }

            @Override
            protected JButton createIncreaseButton(
                    int orientation) {

                return createEmptyButton();
            }

            private JButton createEmptyButton() {

                JButton button = new JButton();

                Dimension size = new Dimension(0, 0);

                button.setPreferredSize(size);
                button.setMinimumSize(size);
                button.setMaximumSize(size);

                return button;
            }

            @Override
            protected void paintTrack(
                    Graphics g, JComponent c, Rectangle bounds) {

                g.setColor(SURFACE);

                g.fillRect(
                        bounds.x,
                        bounds.y,
                        bounds.width,
                        bounds.height
                );
            }

            @Override
            protected void paintThumb(
                    Graphics g, JComponent c, Rectangle bounds) {

                if (bounds.isEmpty()) {
                    return;
                }

                Graphics2D graphics = (Graphics2D) g.create();

                graphics.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                graphics.setColor(
                        isDragging ? MUTED : BORDER
                );

                graphics.fillRoundRect(
                        bounds.x + 2,
                        bounds.y + 2,
                        Math.max(1, bounds.width - 4),
                        Math.max(1, bounds.height - 4),
                        8,
                        8
                );

                graphics.dispose();
            }
        });
    }

    // Bottom status bar
    private JPanel createStatusBar() {

        JPanel statusBar = new JPanel(new BorderLayout());

        statusBar.setBackground(BACKGROUND);

        statusBar.setBorder(
                BorderFactory.createEmptyBorder(4, 4, 0, 4)
        );

        statistics.setFont(UI_FONT);
        statistics.setForeground(MUTED);

        JLabel version = new JLabel("VERSO");

        version.setFont(new Font("Segoe UI", Font.BOLD, 11));
        version.setForeground(MUTED);

        statusBar.add(statistics, BorderLayout.WEST);
        statusBar.add(version, BorderLayout.EAST);

        return statusBar;
    }

    // Detects changes in the editors
    private void addEditorListener(JTextArea area) {

        area.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        textChanged();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        textChanged();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        textChanged();
                    }
                }
        );
    }

    private void textChanged() {

        if (updatingEditors) {
            return;
        }

        statistics.setText("Text changed - comparison needs updating");

        if (liveCompare.isSelected()) {
            compareTimer.restart();
        }
    }

    // Swaps the original and modified text
    private void swapText() {

        compareTimer.stop();

        String original = originalText.getText();

        updatingEditors = true;

        try {

            originalText.setText(modifiedText.getText());
            modifiedText.setText(original);

        } finally {

            updatingEditors = false;
        }

        compareText(false);
    }

    // Clears the entire workspace
    private void clearText() {

        compareTimer.stop();

        updatingEditors = true;

        try {

            originalText.setText("");
            modifiedText.setText("");

            originalResult.setText("");
            modifiedResult.setText("");

        } finally {

            updatingEditors = false;
        }

        statistics.setText("Ready to compare");

        showPage("edit");

        originalText.requestFocusInWindow();
    }

    // Performs the text comparison
    private void compareText(boolean openResults) {

        compareTimer.stop();

        originalResult.setText("");
        modifiedResult.setText("");

        var differences = DiffEngine.compare(
                originalText.getText(),
                modifiedText.getText()
        );

        int originalLine = 1;
        int modifiedLine = 1;

        int added = 0;
        int removed = 0;
        int unchanged = 0;

        int i = 0;

        while (i < differences.size()) {

            var difference = differences.get(i);

            if (difference.type() == DiffEngine.Type.UNCHANGED) {

                appendLine(
                        originalResult,
                        originalLine++,
                        difference.text(),
                        null
                );

                appendLine(
                        modifiedResult,
                        modifiedLine++,
                        difference.text(),
                        null
                );

                unchanged++;
                i++;

                continue;
            }

            List<String> removedLines = new ArrayList<>();
            List<String> addedLines = new ArrayList<>();

            // Collect consecutive differences
            while (i < differences.size()
                    && differences.get(i).type()
                    != DiffEngine.Type.UNCHANGED) {

                var change = differences.get(i++);

                if (change.type() == DiffEngine.Type.REMOVED) {

                    removedLines.add(change.text());
                    removed++;

                } else {

                    addedLines.add(change.text());
                    added++;
                }
            }

            int pairs = Math.min(
                    removedLines.size(),
                    addedLines.size()
            );

            // Compare modified lines word by word
            for (int j = 0; j < pairs; j++) {

                appendModifiedLines(
                        removedLines.get(j),
                        addedLines.get(j),
                        originalLine++,
                        modifiedLine++
                );
            }

            // Completely removed lines
            for (int j = pairs; j < removedLines.size(); j++) {

                appendLine(
                        originalResult,
                        originalLine++,
                        removedLines.get(j),
                        REMOVED
                );

                appendPlaceholder(modifiedResult);
            }

            // Completely added lines
            for (int j = pairs; j < addedLines.size(); j++) {

                appendPlaceholder(originalResult);

                appendLine(
                        modifiedResult,
                        modifiedLine++,
                        addedLines.get(j),
                        ADDED
                );
            }
        }

        // Coloured comparison statistics
        statistics.setText(
                "<html>"
                        + "<font color='#86EFAC'>+" + added
                        + " added</font>"
                        + "&nbsp;&nbsp;&nbsp; "
                        + "<font color='#FCA5A5'>-" + removed
                        + " removed</font>"
                        + "&nbsp;&nbsp;&nbsp; "
                        + "<font color='#8E97A7'>" + unchanged
                        + " unchanged</font>"
                        + "</html>"
        );

        if (openResults) {
            showPage("comparison");
        }

        originalResult.setCaretPosition(0);
        modifiedResult.setCaretPosition(0);
    }

    // Displays an unchanged, added or removed line
    private void appendLine(
            JTextPane pane, int lineNumber,
            String text, Color background) {

        beginLine(pane, lineNumber, background);

        Color foreground = TEXT;

        if (REMOVED.equals(background)) {

            foreground = RED_TEXT;

        } else if (ADDED.equals(background)) {

            foreground = GREEN_TEXT;
        }

        appendText(
                pane,
                text.isEmpty() ? " " : text,
                foreground,
                background
        );
    }

    // Displays an empty alignment row
    private void appendPlaceholder(JTextPane pane) {

        beginLine(pane, -1, HEADER);

        appendText(pane, " ", MUTED, HEADER);
    }

    // Displays individual word differences
    private void appendModifiedLines(
            String original, String modified,
            int originalLine, int modifiedLine) {

        beginLine(originalResult, originalLine, REMOVED);

        beginLine(modifiedResult, modifiedLine, ADDED);

        var differences = DiffEngine.compareWords(
                original,
                modified
        );

        for (var difference : differences) {

            switch (difference.type()) {

                case UNCHANGED -> {

                    appendText(
                            originalResult,
                            difference.text(),
                            TEXT,
                            null
                    );

                    appendText(
                            modifiedResult,
                            difference.text(),
                            TEXT,
                            null
                    );
                }

                case REMOVED -> appendText(
                        originalResult,
                        difference.text(),
                        RED_TEXT,
                        REMOVED
                );

                case ADDED -> appendText(
                        modifiedResult,
                        difference.text(),
                        GREEN_TEXT,
                        ADDED
                );
            }
        }
    }

    // Inserts line numbers
    private void beginLine(
            JTextPane pane, int lineNumber,
            Color background) {

        if (pane.getDocument().getLength() > 0) {

            appendText(pane, "\n", TEXT, null);
        }

        String number = lineNumber == -1
                ? "-"
                : String.valueOf(lineNumber);

        Color numberColour = MUTED;

        if (REMOVED.equals(background)) {

            numberColour = RED_TEXT;

        } else if (ADDED.equals(background)) {

            numberColour = GREEN_TEXT;
        }

        appendText(
                pane,
                String.format("%4s  ", number),
                numberColour,
                background
        );
    }

    // Inserts styled text into the result panes
    private void appendText(
            JTextPane pane, String text,
            Color foreground, Color background) {

        StyledDocument document = pane.getStyledDocument();

        SimpleAttributeSet style = new SimpleAttributeSet();

        StyleConstants.setFontFamily(style, "Monospaced");
        StyleConstants.setFontSize(style, 14);
        StyleConstants.setForeground(style, foreground);

        StyleConstants.setBackground(
                style,
                background == null ? SURFACE : background
        );

        try {

            document.insertString(
                    document.getLength(),
                    text,
                    style
            );

        } catch (BadLocationException e) {

            throw new IllegalStateException(
                    "Unable to display comparison", e
            );
        }
    }


    // Sets up keyboard shortcuts
    private void setupShortcuts() {

        addShortcut("ctrl ENTER", "compare",
                () -> compareText(true));

        addShortcut("ctrl shift X", "swap",
                () -> swapText());

        addShortcut("ctrl shift L", "clear",
                () -> clearText());

        addShortcut("ctrl O", "openOriginal",
                () -> FileActions.openFile(this, originalText));

        addShortcut("ctrl shift O", "openModified",
                () -> FileActions.openFile(this, modifiedText));

        addShortcut("ctrl shift S", "export",
                () -> FileActions.exportComparison(
                        this,
                        originalText.getText(),
                        modifiedText.getText()
                ));
    }

    // Registers a shortcut for the application window
    private void addShortcut(String shortcut, String name,
                             Runnable action) {

        JRootPane root = getRootPane();

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(shortcut), name);

        root.getActionMap().put(name, new AbstractAction() {

            @Override
            public void actionPerformed(
                    java.awt.event.ActionEvent e) {

                action.run();
            }
        });
    }

}
