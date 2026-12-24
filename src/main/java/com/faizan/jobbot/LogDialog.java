package com.faizan.jobbot;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class LogDialog extends JDialog {
    final JLabel pic = new JLabel("  No screenshot for this item."); // screenshot view

    LogDialog(Window owner, Result r) {
        super(owner, "View Log - " + r.title, Dialog.ModalityType.APPLICATION_MODAL); // modal dialog
        JTextArea info = new JTextArea(7, 50);                  // detail text
        info.setEditable(false);                                // read-only
        info.setLineWrap(true);                                 // wrap lines
        info.setWrapStyleWord(true);                            // wrap words
        info.setText("Job: " + r.title + "\nTiming: " + r.timing
            + "\nStatus: " + r.status + " (" + r.category + ")"
            + "\nCompany: " + (r.company.isEmpty() ? "-" : r.company)
            + "\nReason: " + (r.reason.isEmpty() ? "none" : r.reason)); // fill info
        info.setCaretPosition(0);                               // scroll top
        pic.setHorizontalAlignment(SwingConstants.CENTER);      // center image
        load(r);                                                // load screenshot
        JButton close = new JButton("Close");                   // close button
        close.addActionListener(e -> dispose());                // close action
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT)); // bottom row
        bottom.add(close);                                      // add close
        add(new JScrollPane(info), BorderLayout.NORTH);         // text at top
        add(new JScrollPane(pic), BorderLayout.CENTER);         // image center
        add(bottom, BorderLayout.SOUTH);                        // close at bottom
        setSize(900, 700);                                      // dialog size
        setLocationRelativeTo(owner);                           // center on owner
    }

    void load(Result r) {
        try {
            File f = new File(r.shot);                          // shot file
            if (r.shot.isEmpty() || !f.exists()) return;        // nothing to load
            BufferedImage img = ImageIO.read(f);                // read image
            int w = Math.min(860, img.getWidth());              // scaled width
            int h = img.getHeight() * w / img.getWidth();       // scaled height
            pic.setText("");                                    // clear placeholder
            pic.setIcon(new ImageIcon(img.getScaledInstance(w, h, Image.SCALE_SMOOTH))); // set icon
        } catch (Exception e) {
            pic.setText("  Screenshot could not be opened.");   // load failed
        }
    }
}