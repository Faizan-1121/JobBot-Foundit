package com.faizan.jobbot;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class ItemDialog extends JDialog {
    ItemDialog(Window owner, Result r) {
        super(owner, r.category, Dialog.ModalityType.APPLICATION_MODAL);
        JTextArea info = new JTextArea(r.title + "\n\nOutcome: " + r.category
            + "\nStatus: " + r.status
            + "\nReason: " + (r.reason.isEmpty() ? "none" : r.reason));
        info.setEditable(false);
        info.setLineWrap(true);
        info.setWrapStyleWord(true);
        info.setRows(6);
        info.setFont(info.getFont().deriveFont(14f));
        JButton back = new JButton("Back");
        back.addActionListener(e -> dispose());
        setLayout(new BorderLayout(6, 6));
        add(new JScrollPane(info), BorderLayout.NORTH);
        add(new JScrollPane(shot(r)), BorderLayout.CENTER);
        add(back, BorderLayout.SOUTH);
        setSize(900, 700);
        setLocationRelativeTo(owner);
    }

    static JComponent shot(Result r) {
        try {
            File f = new File(r.shot);
            if (r.shot.isEmpty() || !f.exists()) return new JLabel("  No screenshot for this item.");
            BufferedImage img = ImageIO.read(f);
            int w = Math.min(860, img.getWidth());
            int h = img.getHeight() * w / img.getWidth();
            return new JLabel(new ImageIcon(img.getScaledInstance(w, h, Image.SCALE_SMOOTH)));
        } catch (Exception e) {
            return new JLabel("  Screenshot could not be opened.");
        }
    }
}