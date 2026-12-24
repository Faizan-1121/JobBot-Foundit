package com.faizan.jobbot;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;

public class UpdateDialog extends JDialog {
    final boolean available;                                        // update flag
    final String current;                                           // current ver
    final String latest;                                            // latest ver
    final String downloadUrl;                                       // url
    final String error;                                             // error
    final PillAction updateBtn;                                     // update button
    final JPanel progressTrack = new JPanel();                      // progress bar
    final JLabel progressLbl = new JLabel("Downloading update..."); // progress label

    UpdateDialog(Window owner, UpdateChecker.Info info) {
        super(owner, "Software Update Check", ModalityType.APPLICATION_MODAL); // modal
        this.available = info.available;                            // store
        this.current = info.current;                                // store
        this.latest = info.latest;                                  // store
        this.downloadUrl = info.downloadUrl;                        // store
        this.error = info.error;                                    // store
        setUndecorated(true);                                       // custom rounded
        setBackground(new Color(0, 0, 0, 0));                       // transparent corners
        setSize(620, 342);                                          // tight balanced height
        setLocationRelativeTo(owner);                               // center

        JPanel shell = new JPanel(new BorderLayout()) {             // outer rounded shell
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();            // graphics
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
                int w = getWidth(), h = getHeight();                // size
                RoundRectangle2D outer = new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 24, 24); // shape
                g2.setColor(new Color(15, 23, 42));                 // outer bg
                g2.fill(outer);                                     // fill
                g2.setColor(new Color(42, 58, 88));                 // outer border
                g2.setStroke(new BasicStroke(1.4f));                // stroke
                g2.draw(outer);                                     // border
                Shape clip = g2.getClip();                          // save clip
                g2.setClip(outer);                                  // clip top strip
                g2.setColor(new Color(56, 189, 248));               // top accent
                g2.fillRect(0, 0, w, 3);                            // strip
                g2.setClip(clip);                                   // restore clip
                g2.dispose();                                       // dispose
            }
        };
        shell.setOpaque(false);                                     // custom
        shell.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24)); // outer padding

        JPanel content = new JPanel();                              // vertical content
        content.setOpaque(false);                                   // transparent
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS)); // stack

        // ---- Header ----
        JPanel header = new JPanel(new BorderLayout());             // header
        header.setOpaque(false);                                    // transparent
        header.setAlignmentX(Component.LEFT_ALIGNMENT);             // align
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46)); // tight height

        JPanel iconBox = new JPanel() {                             // rounded icon tile
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();            // graphics
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
                g2.setColor(new Color(12, 19, 34));                 // bg
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14)); // round
                g2.setColor(new Color(45, 62, 94));                 // border
                g2.setStroke(new BasicStroke(1.2f));                // stroke
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 14, 14)); // border
                g2.setColor(new Color(203, 213, 225));              // doc
                g2.fill(new RoundRectangle2D.Float(11, 8, 13, 18, 3, 3)); // doc body
                g2.setColor(new Color(56, 189, 248));               // cyan
                g2.fillOval(14, 12, 4, 4);                          // avatar
                g2.setColor(new Color(148, 163, 184));              // gray lines
                g2.fillRect(13, 19, 8, 1);                          // line 1
                g2.fillRect(13, 22, 6, 1);                          // line 2
                g2.setColor(new Color(12, 19, 34));                 // cutout
                g2.fillOval(20, 18, 12, 12);                        // lens bg
                g2.setColor(new Color(74, 222, 128));               // green lens
                g2.setStroke(new BasicStroke(1.8f));                // stroke
                g2.drawOval(22, 20, 8, 8);                          // lens
                g2.drawLine(29, 27, 34, 32);                        // handle
                g2.dispose();                                       // dispose
            }
        };
        iconBox.setOpaque(false);                                   // custom
        iconBox.setPreferredSize(new Dimension(42, 42));            // compact
        JLabel title = new JLabel("JobBot Foundit");                // title
        title.setForeground(Color.WHITE);                           // white
        title.setFont(title.getFont().deriveFont(Font.BOLD, 21f));  // large bold
        JLabel sub = new JLabel("Software Update Check");           // subtitle
        sub.setForeground(new Color(148, 163, 184));                // muted
        sub.setFont(sub.getFont().deriveFont(12.5f));               // readable
        JPanel titleCol = new JPanel(new GridLayout(2, 1, 0, 0));   // title stack
        titleCol.setOpaque(false);                                  // transparent
        titleCol.add(title); titleCol.add(sub);                     // add
        JPanel headerLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)); // left
        headerLeft.setOpaque(false);                                // transparent
        headerLeft.add(iconBox); headerLeft.add(titleCol);          // add
        JPanel statusPill = pillPanel(available ? "Update Available" : "Up to Date", available); // badge
        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6)); // align
        badgeWrap.setOpaque(false);                                 // transparent
        badgeWrap.add(statusPill);                                  // add
        header.add(headerLeft, BorderLayout.WEST);                  // left
        header.add(badgeWrap, BorderLayout.EAST);                   // right

        // ---- Version Box ----
        JPanel versions = new JPanel(new GridLayout(2, 1)) {        // version container
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();            // graphics
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
                g2.setColor(new Color(12, 19, 34));                 // bg
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16)); // round
                g2.setColor(new Color(40, 56, 86));                 // border
                g2.setStroke(new BasicStroke(1.2f));                // stroke
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 16, 16)); // border
                g2.dispose();                                       // dispose
            }
        };
        versions.setOpaque(false);                                  // custom
        versions.setAlignmentX(Component.LEFT_ALIGNMENT);           // align
        versions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 102)); // height
        versions.setPreferredSize(new Dimension(560, 102));         // preferred
        versions.setBorder(BorderFactory.createEmptyBorder(2, 16, 2, 16)); // pad
        versions.add(versionRow("Current Version", "v" + stripV(current), new Color(56, 189, 248), false)); // current
        versions.add(versionRow("Latest Version", available ? "v" + stripV(latest) : "N/A",
            available ? new Color(74, 222, 128) : new Color(148, 163, 184), !available)); // latest

        // ---- Info Banner / Progress ----
        String infoText = error != null ? "Update check failed: " + error
            : available ? "A new version is available on GitHub." : "You are running the latest version. No update needed."; // text
        JPanel infoBanner = new JPanel(new BorderLayout(8, 0)) {     // banner
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();            // graphics
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
                g2.setColor(new Color(12, 19, 34));                 // bg
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14)); // round
                g2.setColor(new Color(40, 56, 86));                 // border
                g2.setStroke(new BasicStroke(1.2f));                // stroke
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 14, 14)); // border
                g2.dispose();                                       // dispose
            }
        };
        infoBanner.setOpaque(false);                                // custom
        infoBanner.setAlignmentX(Component.LEFT_ALIGNMENT);         // align
        infoBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42)); // height
        infoBanner.setPreferredSize(new Dimension(560, 42));        // preferred
        infoBanner.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14)); // pad
        JLabel infoIcon = new JLabel("ⓘ");                          // icon
        infoIcon.setForeground(error != null ? new Color(248, 113, 113) : new Color(56, 189, 248)); // color
        infoIcon.setFont(infoIcon.getFont().deriveFont(Font.BOLD, 16f)); // size
        JLabel infoLbl = new JLabel(infoText);                      // text
        infoLbl.setForeground(error != null ? new Color(248, 113, 113) : new Color(203, 213, 225)); // color
        infoLbl.setFont(infoLbl.getFont().deriveFont(13.5f));       // readable
        infoBanner.add(infoIcon, BorderLayout.WEST);                // icon
        infoBanner.add(infoLbl, BorderLayout.CENTER);               // text

        // ---- Inline progress (hidden until download starts) ----
        progressTrack.setOpaque(false);                             // custom
        progressTrack.setPreferredSize(new Dimension(560, 8));      // slim
        progressTrack.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8)); // tight
        progressTrack.setVisible(false);                            // hidden initially
        progressTrack.setLayout(null);                              // custom paint
        progressLbl.setForeground(new Color(148, 163, 184));        // muted
        progressLbl.setFont(progressLbl.getFont().deriveFont(12f)); // small
        progressLbl.setVisible(false);                              // hidden initially

        // ---- Buttons ----
        JPanel actions = new JPanel(new GridLayout(1, 2, 14, 0));   // buttons
        actions.setOpaque(false);                                   // transparent
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);            // align
        actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40)); // tight
        actions.setPreferredSize(new Dimension(560, 40));           // preferred
        PillAction closeBtn = new PillAction("✕  Close", false);    // close
        closeBtn.addActionListener(e -> dispose());                 // close
        updateBtn = new PillAction("⬇  Update", true);              // update
        updateBtn.setEnabled(available);                            // disable when latest
        updateBtn.addActionListener(e -> startDownload());          // download & install inside app
        actions.add(closeBtn);                                      // add
        actions.add(updateBtn);                                     // add

        // ---- Assemble ----
        content.add(header);                                        // header
        content.add(Box.createVerticalStrut(14));                   // gap
        content.add(versions);                                      // versions
        content.add(Box.createVerticalStrut(10));                   // gap
        content.add(infoBanner);                                    // info
        content.add(Box.createVerticalStrut(8));                    // gap
        content.add(progressLbl);                                   // progress text
        content.add(Box.createVerticalStrut(4));                    // gap
        content.add(progressTrack);                                 // progress bar
        content.add(Box.createVerticalStrut(12));                   // gap
        content.add(actions);                                       // buttons

        shell.add(content, BorderLayout.CENTER);                    // root
        setContentPane(shell);                                      // apply
    }

    void startDownload() {                                          // download + run installer
        updateBtn.setEnabled(false);                                // lock button
        updateBtn.setText("⬇  Downloading...");                     // label
        progressLbl.setVisible(true);                               // show progress text
        progressTrack.setVisible(true);                             // show progress bar
        progressLbl.setText("Downloading update package... 0%");    // initial
        new Thread(() -> {
            try {
                File exe = UpdateChecker.downloadToTemp(downloadUrl, pct ->
                    SwingUtilities.invokeLater(() -> {
                        progressLbl.setText("Downloading update package... " + pct + "%"); // text
                        progressTrack.putClientProperty("pct", pct); // store
                        progressTrack.repaint();                // repaint bar
                    })
                );
                SwingUtilities.invokeLater(() -> {
                    progressLbl.setText("Launching installer..."); // done
                    progressTrack.putClientProperty("pct", 100); // full
                    progressTrack.repaint();                    // repaint
                });
                UpdateChecker.launchInstaller(exe);             // run exe
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    progressLbl.setText("Download failed: " + ex.getMessage()); // error
                    updateBtn.setEnabled(true);                 // allow retry
                    updateBtn.setText("⬇  Update");              // reset
                });
            }
        }, "update-download").start();                              // start thread
    }

    static String stripV(String v) { return v == null ? "?" : v.replaceFirst("^v", ""); } // strip v

    static JPanel pillPanel(String text, boolean green) {           // status badge
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 7, 4)) { // badge
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();            // graphics
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
                int h = getHeight();                                // height
                g2.setColor(green ? new Color(16, 52, 38) : new Color(26, 38, 58)); // fill
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), h, h, h)); // pill
                g2.setColor(green ? new Color(52, 168, 110) : new Color(58, 78, 112)); // border
                g2.setStroke(new BasicStroke(1.2f));                // stroke
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, h - 1, h - 1, h - 1)); // border
                g2.dispose();                                       // dispose
            }
        };
        p.setOpaque(false);                                         // custom
        JLabel dot = new JLabel("●");                               // dot
        dot.setForeground(green ? new Color(74, 222, 128) : new Color(56, 189, 248)); // color
        dot.setFont(dot.getFont().deriveFont(8.5f));                // tiny
        JLabel lbl = new JLabel(text);                              // text
        lbl.setForeground(green ? new Color(110, 231, 183) : new Color(203, 213, 225)); // color
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 11.5f));    // bold
        p.add(dot); p.add(lbl);                                     // add
        return p;                                                   // badge
    }

    static JPanel versionRow(String label, String value, Color valueColor, boolean mutedLabel) { // row
        JPanel row = new JPanel(new BorderLayout());                // row
        row.setOpaque(false);                                       // transparent
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(35, 50, 78)), // divider
            BorderFactory.createEmptyBorder(8, 0, 8, 0)));          // vertical pad
        JLabel k = new JLabel(label);                               // label
        k.setForeground(mutedLabel ? new Color(148, 163, 184) : new Color(226, 232, 240)); // color
        k.setFont(k.getFont().deriveFont(Font.BOLD, 13.5f));        // bold
        JLabel v = new JLabel(value) {                              // value pill
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();            // graphics
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
                int w = getWidth(), h = getHeight();                // size
                g2.setColor(new Color(14, 22, 38));                 // pill bg
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h)); // pill
                g2.setColor(valueColor.darker());                   // border
                g2.setStroke(new BasicStroke(1.2f));                // stroke
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, h - 1, h - 1)); // border
                g2.dispose();                                       // dispose
                super.paintComponent(g);                            // text
            }
        };
        v.setOpaque(false);                                         // custom
        v.setForeground(valueColor);                                // text color
        v.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));        // crisp mono
        v.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12)); // pad
        row.add(k, BorderLayout.WEST);                              // left
        row.add(v, BorderLayout.EAST);                              // right
        return row;                                                 // row
    }

    static class PillAction extends JButton {                       // custom pill button
        final boolean updateBtn;                                    // style flag

        PillAction(String text, boolean updateBtn) {
            super(text);                                            // text
            this.updateBtn = updateBtn;                             // flag
            setContentAreaFilled(false);                            // custom
            setFocusPainted(false);                                 // no focus
            setFont(getFont().deriveFont(Font.BOLD, 13.5f));        // bold
            setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16)); // pad
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // hand
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();                // graphics
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
            int w = getWidth(), h = getHeight();                    // size
            boolean on = isEnabled();                               // enabled
            Color fill, border, fg;
            if (updateBtn) {
                fill = on ? new Color(16, 52, 38) : new Color(24, 34, 52); // green or disabled
                border = on ? new Color(44, 160, 100) : new Color(58, 72, 98); // border
                fg = on ? new Color(74, 222, 128) : new Color(100, 116, 139); // text
            } else {
                fill = new Color(56, 18, 24);                       // dark red
                border = new Color(185, 58, 62);                    // red
                fg = new Color(248, 113, 113);                      // light red
            }
            g2.setColor(fill);                                      // fill
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));  // pill
            g2.setColor(border);                                    // border
            g2.setStroke(new BasicStroke(1.4f));                    // stroke
            g2.draw(new RoundRectangle2D.Float(0.7f, 0.7f, w - 1.4f, h - 1.4f, h - 1.4f, h - 1.4f)); // border
            g2.setColor(fg);                                        // text
            g2.setFont(getFont());                                  // font
            FontMetrics fm = g2.getFontMetrics();                   // metrics
            int tx = (w - fm.stringWidth(getText())) / 2;           // center x
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();     // center y
            g2.drawString(getText(), tx, ty);                       // draw
            g2.dispose();                                           // dispose
        }
    }
}