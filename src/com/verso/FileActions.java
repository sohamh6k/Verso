
package com.verso;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class FileActions {

    public static void attachMenu(JButton button,
                                  Component parent,
                                  JTextArea original,
                                  JTextArea modified) {

        JPopupMenu menu = new JPopupMenu();

        JMenuItem openOriginal = new JMenuItem("Open original file");
        JMenuItem openModified = new JMenuItem("Open modified file");
        JMenuItem export = new JMenuItem("Export comparison");

        openOriginal.addActionListener(
                e -> openFile(parent, original)
        );

        openModified.addActionListener(
                e -> openFile(parent, modified)
        );

        export.addActionListener(
                e -> exportComparison(
                        parent,
                        original.getText(),
                        modified.getText()
                )
        );

        menu.add(openOriginal);
        menu.add(openModified);
        menu.addSeparator();
        menu.add(export);

        button.addActionListener(
                e -> menu.show(button, 0, button.getHeight())
        );
    }

    // Opens a file in the selected editor
    public static void openFile(Component parent, JTextArea editor) {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Open text file");

        chooser.setFileFilter(new FileNameExtensionFilter(
                "Text and source files",
                "txt", "md", "java", "py", "json",
                "xml", "csv", "html", "css", "js", "log"
        ));

        if (chooser.showOpenDialog(parent)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        try {

            String content = Files.readString(
                    file.toPath(),
                    StandardCharsets.UTF_8
            );

            // Keep line endings consistent
            content = content.replace("\r\n", "\n")
                    .replace("\r", "\n");

            if (!editor.getText().isEmpty()) {

                int confirm = JOptionPane.showConfirmDialog(
                        parent,
                        "Replace the current text?",
                        "Open file",
                        JOptionPane.YES_NO_OPTION
                );

                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            editor.setText(content);
            editor.setCaretPosition(0);

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    parent,
                    "Unable to open the selected file.",
                    "File error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Exports the comparison to a text file
    public static void exportComparison(Component parent,
                                         String original,
                                         String modified) {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Export comparison");
        chooser.setSelectedFile(new File("verso-comparison.txt"));

        chooser.setFileFilter(
                new FileNameExtensionFilter("Text files", "txt")
        );

        if (chooser.showSaveDialog(parent)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".txt")) {
            file = new File(file.getAbsolutePath() + ".txt");
        }

        if (file.exists()) {

            int confirm = JOptionPane.showConfirmDialog(
                    parent,
                    "This file already exists. Replace it?",
                    "Confirm overwrite",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }

        StringBuilder output = new StringBuilder();

        output.append("Verso - Text Comparison\n");
        output.append("=======================\n\n");

        var differences = DiffEngine.compare(original, modified);

        int added = 0;
        int removed = 0;
        int unchanged = 0;

        for (var difference : differences) {

            switch (difference.type()) {

                case UNCHANGED -> {
                    output.append("  ");
                    unchanged++;
                }

                case REMOVED -> {
                    output.append("- ");
                    removed++;
                }

                case ADDED -> {
                    output.append("+ ");
                    added++;
                }
            }

            output.append(difference.text()).append("\n");
        }

        output.append("\nComparison statistics\n");
        output.append("Added: ").append(added).append("\n");
        output.append("Removed: ").append(removed).append("\n");
        output.append("Unchanged: ").append(unchanged).append("\n");

        try {

            Files.writeString(
                    file.toPath(),
                    output.toString(),
                    StandardCharsets.UTF_8
            );

            JOptionPane.showMessageDialog(
                    parent,
                    "Comparison exported successfully."
            );

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    parent,
                    "Unable to export the comparison.",
                    "Export error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
