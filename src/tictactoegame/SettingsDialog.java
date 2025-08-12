package tictactoegame;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.Border;
import javax.swing.border.BevelBorder;

public class SettingsDialog extends JDialog {
    private JToggleButton timerToggle;
    private JToggleButton spotsToggle;
    private JToggleButton winsToggle;

    private JPanel difficultyPanel;
    private JComboBox<String> difficultyCombo;

    public SettingsDialog(JFrame parent) {
        super(parent, "Settings", true);
        setSize(420, 380);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();

        // General Settings Tab
        JPanel generalPanel = new JPanel(new GridBagLayout());
        generalPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.NORTH; // force top alignment

        // Game Mode Panel
        JPanel modePanel = createLabeledPanel("Game Mode:", "game.png");
        JComboBox<String> modeCombo = new JComboBox<>(new String[]{"Singleplayer", "Multiplayer"});
        modeCombo.setSelectedIndex(Settings.playWithBot ? 0 : 1);
        modePanel.add(modeCombo, BorderLayout.EAST);

        // Board Size Panel
        JPanel sizePanel = createLabeledPanel("Board Size:", "board.png");
        JComboBox<String> sizeCombo = new JComboBox<>(new String[]{"3x3", "4x4", "5x5", "6x6"});
        switch (Settings.boardSize) {
            case 3 -> sizeCombo.setSelectedIndex(0);
            case 4 -> sizeCombo.setSelectedIndex(1);
            case 5 -> sizeCombo.setSelectedIndex(2);
            case 6 -> sizeCombo.setSelectedIndex(3);
            default -> sizeCombo.setSelectedIndex(0);
        }
        sizePanel.add(sizeCombo, BorderLayout.EAST);

        // Difficulty Panel
        difficultyPanel = createLabeledPanel("Difficulty:", "game.png");
        difficultyCombo = new JComboBox<>(new String[]{"Easy", "Medium", "Hard"});
        difficultyCombo.setSelectedItem(Settings.difficulty);
        difficultyPanel.add(difficultyCombo, BorderLayout.EAST);
        difficultyPanel.setVisible(Settings.playWithBot);

        // Music Checkbox
        JCheckBox musicCheck = new JCheckBox("Background Music", Settings.musicOn);

        // Add components to generalPanel
        generalPanel.add(modePanel, gbc);
        generalPanel.add(sizePanel, gbc);
        generalPanel.add(difficultyPanel, gbc);
        generalPanel.add(musicCheck, gbc);

        // Glue panel to force top alignment
        gbc.weighty = 1.0;
        generalPanel.add(Box.createVerticalGlue(), gbc);

        // Match Info Tab
        JPanel matchPanel = new JPanel();
        matchPanel.setLayout(new BoxLayout(matchPanel, BoxLayout.Y_AXIS));
        matchPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        matchPanel.add(createTogglePanel("Match Timer", Settings.trackTime));
        matchPanel.add(Box.createVerticalStrut(6));
        matchPanel.add(createTogglePanel("Spots Taken Counter", Settings.trackMoves));
        matchPanel.add(Box.createVerticalStrut(6));
        matchPanel.add(createTogglePanel("Win Counter", Settings.trackWins));

        tabbedPane.addTab("General", generalPanel);
        tabbedPane.addTab("Match Info", matchPanel);

        // ActionListener: toggle Difficulty panel
        modeCombo.addActionListener(e -> {
            boolean single = modeCombo.getSelectedIndex() == 0;
            difficultyPanel.setVisible(single);
            generalPanel.revalidate();
            generalPanel.repaint();
        });

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton resetButton = new JButton("Reset Defaults");
        JButton saveButton = new JButton("Save");

        resetButton.addActionListener(e -> {
            modeCombo.setSelectedIndex(0);
            sizeCombo.setSelectedIndex(0);
            musicCheck.setSelected(true);
            timerToggle.setSelected(true);
            spotsToggle.setSelected(true);
            winsToggle.setSelected(true);
            difficultyCombo.setSelectedItem("Medium");
        });

        saveButton.addActionListener(e -> {
            Settings.playWithBot = modeCombo.getSelectedIndex() == 0;
            Settings.musicOn = musicCheck.isSelected();
            Settings.trackTime = timerToggle.isSelected();
            Settings.trackMoves = spotsToggle.isSelected();
            Settings.trackWins = winsToggle.isSelected();
            Settings.difficulty = (String) difficultyCombo.getSelectedItem();

            switch (sizeCombo.getSelectedIndex()) {
                case 0 -> Settings.boardSize = 3;
                case 1 -> Settings.boardSize = 4;
                case 2 -> Settings.boardSize = 5;
                case 3 -> Settings.boardSize = 6;
                default -> Settings.boardSize = 3;
            }

            Settings.saveSettings();
            dispose();
        });

        buttonPanel.add(resetButton);
        buttonPanel.add(saveButton);

        add(tabbedPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    // Helper: create section panel with border & background
    private JPanel createLabeledPanel(String labelText, String iconFile) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(2, 2, 2, 2),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createBevelBorder(
                                BevelBorder.RAISED,
                                new Color(220, 220, 220),
                                new Color(150, 150, 150),
                                new Color(240, 240, 240),
                                new Color(180, 180, 180)
                        ),
                        BorderFactory.createEmptyBorder(8, 15, 8, 15)
                )
        ));
        panel.setBackground(new Color(245, 245, 245));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        label.setForeground(new Color(50, 50, 50));
        label.setIconTextGap(10);
        ImageIcon icon = loadIcon(iconFile);
        if (icon != null) label.setIcon(icon);

        panel.add(label, BorderLayout.WEST);

        return panel;
    }

    // Match Info toggles
    private JPanel createTogglePanel(String labelText, boolean selected) {
        JPanel panel = new JPanel(new BorderLayout());

        Border bevelBorder = BorderFactory.createBevelBorder(
                BevelBorder.RAISED,
                new Color(220, 220, 220),
                new Color(150, 150, 150),
                new Color(240, 240, 240),
                new Color(180, 180, 180)
        );

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(2, 2, 2, 2),
                BorderFactory.createCompoundBorder(
                        bevelBorder,
                        BorderFactory.createEmptyBorder(8, 15, 8, 15)
                )
        ));
        panel.setBackground(new Color(245, 245, 245));

        JLabel label = new JLabel();
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        label.setForeground(new Color(50, 50, 50));
        label.setIconTextGap(10);

        String iconFile = switch (labelText) {
            case "Match Timer" -> "timers.png";
            case "Spots Taken Counter" -> "tictac.png";
            case "Win Counter" -> "win.png";
            default -> null;
        };

        if (iconFile != null) {
            ImageIcon icon = loadIcon(iconFile);
            if (icon != null) label.setIcon(icon);
        }

        label.setText(labelText);

        JToggleButton toggle = new JToggleButton();
        toggle.setSelected(selected);
        toggle.setPreferredSize(new Dimension(70, 30));
        toggle.setFocusPainted(false);
        toggle.setBorderPainted(false);
        toggle.setContentAreaFilled(false);
        toggle.setUI(new ToggleSwitchUI());
        toggle.setText(toggle.isSelected() ? "ON" : "OFF");
        toggle.addItemListener(e -> toggle.setText(toggle.isSelected() ? "ON" : "OFF"));

        switch (labelText) {
            case "Match Timer" -> timerToggle = toggle;
            case "Spots Taken Counter" -> spotsToggle = toggle;
            case "Win Counter" -> winsToggle = toggle;
        }

        JPanel contentPanel = new JPanel(new BorderLayout(10, 0));
        contentPanel.setOpaque(false);
        contentPanel.add(label, BorderLayout.WEST);

        JPanel toggleContainer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        toggleContainer.setOpaque(false);
        toggleContainer.add(toggle);

        contentPanel.add(toggleContainer, BorderLayout.EAST);
        panel.add(contentPanel, BorderLayout.CENTER);

        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        panel.setPreferredSize(new Dimension(350, 55));

        return panel;
    }

    // Icon loader
    private ImageIcon loadIcon(String fileName) {
        java.net.URL iconURL = getClass().getResource("/" + fileName);
        if (iconURL != null) {
            ImageIcon originalIcon = new ImageIcon(iconURL);
            Image scaled = originalIcon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } else {
            System.err.println("Icon not found: " + fileName);
            return null;
        }
    }
}
