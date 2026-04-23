package com.riceclient.borderless;

import com.riceclient.borderless.util.Util;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

public class BorderlessUI {

    private static boolean autoClose = false;

    private static class WindowEntry {
        HWND hwnd;
        String title;

        public WindowEntry(HWND hwnd, String title) {
            this.hwnd = hwnd;
            this.title = title;
        }

        @Override
        public String toString() {
            return title;
        }
    }

    private static List<WindowEntry> getOpenWindows() {
        List<WindowEntry> windows = new ArrayList<>();

        User32.INSTANCE.EnumWindows((hwnd, data) -> {
            if (!User32.INSTANCE.IsWindowVisible(hwnd)) return true;

            char[] buffer = new char[512];
            User32.INSTANCE.GetWindowText(hwnd, buffer, 512);
            String title = new String(buffer).trim();

            if (!title.isEmpty()) {
                windows.add(new WindowEntry(hwnd, title));
            }

            return true;
        }, Pointer.NULL);

        return windows;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Borderless Window Tool");
            frame.setSize(420, 220);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLayout(new BorderLayout());

            DefaultComboBoxModel<WindowEntry> model = new DefaultComboBoxModel<>();
            JComboBox<WindowEntry> comboBox = new JComboBox<>(model);

            JButton refreshButton = new JButton("Refresh");
            JButton applyButton = new JButton("Start Borderless");

            JCheckBox autoCloseCheck = new JCheckBox("Auto Close");

            // Sync checkbox → variable
            autoCloseCheck.addActionListener(e -> {
                autoClose = autoCloseCheck.isSelected();
            });

            JPanel topPanel = new JPanel(new BorderLayout());
            topPanel.add(comboBox, BorderLayout.CENTER);
            topPanel.add(refreshButton, BorderLayout.EAST);

            // Bottom layout (left + right)
            JPanel bottomPanel = new JPanel(new BorderLayout());
            bottomPanel.add(autoCloseCheck, BorderLayout.WEST);
            bottomPanel.add(applyButton, BorderLayout.EAST);

            frame.add(topPanel, BorderLayout.NORTH);
            frame.add(bottomPanel, BorderLayout.SOUTH);

            // Load windows
            Runnable refresh = () -> {
                model.removeAllElements();
                for (WindowEntry entry : getOpenWindows()) {
                    model.addElement(entry);
                }
            };

            refresh.run();

            refreshButton.addActionListener(e -> refresh.run());

            applyButton.addActionListener((ActionEvent e) -> {
                WindowEntry selected = (WindowEntry) comboBox.getSelectedItem();
                if (selected != null) {
                    try {
                        Util.makeBorderless(selected.hwnd);

                        JOptionPane.showMessageDialog(frame, "Applied borderless!");

                        if (autoClose) {
                            frame.dispose();
                        }

                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(frame, "Failed: " + ex.getMessage());
                    }
                }
            });

            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}