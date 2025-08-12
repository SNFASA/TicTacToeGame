package tictactoegame;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import java.awt.RenderingHints;


public class WelcomeScreen extends JFrame {
    public WelcomeScreen() {
        setTitle("Tic Tac Toe - Welcome");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                MusicPlayer.stopMusic();
            }
        });

        JLabel titleLabel = new JLabel("Welcome to Tic Tac Toe!", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH); 
        
        //load play icon
        ImageIcon playIcon = loadIcon("assets/play.png",24,24);
        JButton playButton = new JButton("Play", playIcon);
        playButton.setFont(new Font("Arial", Font.PLAIN, 18));
        playButton.setHorizontalTextPosition(SwingConstants.RIGHT);
        playButton.setIconTextGap(10);
        playButton.addActionListener(e -> {
            dispose();
            new GameBoard().setVisible(true);
        });

        //load settings icon
        ImageIcon settingsIcon = loadIcon("assets/settings.png", 24, 24);
        JButton settingsButton = new JButton("Settings", settingsIcon);
        settingsButton.setFont(new Font("Arial", Font.PLAIN, 18));
        settingsButton.setHorizontalTextPosition(SwingConstants.RIGHT);
        settingsButton.setIconTextGap(10);
        settingsButton.addActionListener(e -> new SettingsDialog(this).setVisible(true));
        
        //create and add the button panel
        JPanel buttonPanel=new JPanel(new GridLayout(2,1,10,10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        buttonPanel.add(playButton);
        buttonPanel.add(settingsButton);
        add(buttonPanel, BorderLayout.CENTER);
    } 
    private ImageIcon loadIcon(String fileName, int width, int height) {
        try {
            java.net.URL url = getClass().getResource("/" + fileName);
            if (url != null) {
                ImageIcon icon = new ImageIcon(url);
                Image img = icon.getImage();

                BufferedImage resized = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2d = resized.createGraphics();
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2d.drawImage(img, 0, 0, width, height, null);
                g2d.dispose();

                return new ImageIcon(resized);
            } else {
                System.out.println("Image not found: " + fileName);
            }
        } catch (Exception e) {
            System.out.println("Failed to load image: " + fileName);
        }
        return null;
    }

    }
