package com.faizan.jobbot;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class HeaderBar extends JPanel {
    final RoundBtn start = new RoundBtn("▷ Start batch", Theme.GREEN, new Color(90, 230, 150)); // green pill
    final RoundBtn pause = new RoundBtn("❚❚ Pause batch", new Color(92, 68, 22), new Color(210, 150, 40)); // amber pill
    final RoundBtn stop = new RoundBtn("■ Stop batch", new Color(92, 26, 30), new Color(210, 70, 70)); // red pill
    final RoundBtn headless = new RoundBtn("🖥 Headless", Theme.CARD_HEAD, Theme.BORDER); // headless pill
    final RoundBtn showBrowser = new RoundBtn("◉ Show Browser", Theme.CARD_HEAD, Theme.BORDER); // show pill
    final JPanel toggleLive = new JPanel(new GridBagLayout()) { // live pill
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();            // graphics
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
            int h = getHeight();                                // height
            g2.setColor(live.isSelected() ? new Color(88, 22, 30) : new Color(28, 36, 54)); // fill
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), h, h, h)); // full pill
            g2.setColor(live.isSelected() ? new Color(230, 60, 70) : Theme.BORDER); // border
            g2.setStroke(new BasicStroke(1.5f));                // stroke
            g2.draw(new RoundRectangle2D.Float(1f, 1f, getWidth() - 2, h - 2, h - 2, h - 2)); // pill border
            g2.dispose();                                       // dispose
            super.paintComponent(g);                            // children
        }
    };
    final JPanel toggleDry = new JPanel(new GridBagLayout()) {  // dry pill
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();            // graphics
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
            int h = getHeight();                                // height
            g2.setColor(!live.isSelected() ? new Color(16, 48, 66) : new Color(28, 36, 54)); // fill
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), h, h, h)); // full pill
            g2.setColor(!live.isSelected() ? new Color(40, 160, 200) : Theme.BORDER); // border
            g2.setStroke(new BasicStroke(1.5f));                // stroke
            g2.draw(new RoundRectangle2D.Float(1f, 1f, getWidth() - 2, h - 2, h - 2, h - 2)); // pill border
            g2.dispose();                                       // dispose
            super.paintComponent(g);                            // children
        }
    };
    final JLabel liveLbl = new JLabel("● LIVE MODE");           // live label
    final JLabel dryLbl = new JLabel("● DRY RUN");              // dry label
    final JCheckBox live = new JCheckBox();                     // state
    final JSpinner cap = new JSpinner(new SpinnerNumberModel(App.MAX, 1, 50, 1)); // max applies
    final JCheckBox show = new JCheckBox();                     // compat
    boolean headlessOn = true;                                  // state
    final JLabel pageLbl = new JLabel("Home") {                 // glowing page pill
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();            // graphics
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
            int w = getWidth(), h = getHeight();                // size
            g2.setColor(new Color(14, 38, 72));                 // fill
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h)); // full pill
            g2.setColor(new Color(60, 165, 250));               // border
            g2.setStroke(new BasicStroke(1.8f));                // stroke
            g2.draw(new RoundRectangle2D.Float(1f, 1f, w - 2, h - 2, h - 2, h - 2)); // border
            g2.dispose();                                       // dispose
            super.paintComponent(g);                            // children
        }
    };
    final JLabel driver = new JLabel("● Selenium Driver: Idle");// driver
    final JLabel elapsed = new JLabel("Elapsed: --:--");        // elapsed
    final JLabel remain = new JLabel("Est. Remaining: --:--");  // remaining
    final JLabel notice = new JLabel(" ");                      // notice

    HeaderBar() {
        super(new BorderLayout());                              // layout
        setBackground(Theme.TOP);                               // bg
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER), // bottom line
            BorderFactory.createEmptyBorder(10, 14, 10, 14)));  // padding
        Dimension small = new Dimension(122, 30);               // pill size
        Dimension big = new Dimension(150, 62);                 // start size
        start.setPreferredSize(big);                            // tall start
        start.setFont(start.getFont().deriveFont(Font.BOLD, 14f)); // larger text
        pause.setPreferredSize(small);                          // pill
        stop.setPreferredSize(small);                           // pill
        headless.setPreferredSize(new Dimension(130, 30));      // pill
        showBrowser.setPreferredSize(new Dimension(130, 30));   // pill
        pause.setEnabled(false);                                // initial
        stop.setEnabled(false);                                 // initial
        JPanel leftStack = new JPanel(new GridLayout(2, 1, 0, 6)); // pause/stop stack
        leftStack.setOpaque(false);                             // transparent
        leftStack.add(pause); leftStack.add(stop);              // add
        toggleLive.setOpaque(false);                            // transparent
        toggleDry.setOpaque(false);                             // transparent
        liveLbl.setForeground(new Color(240, 110, 110));        // live text
        liveLbl.setFont(liveLbl.getFont().deriveFont(Font.BOLD, 11f)); // bold
        dryLbl.setForeground(new Color(90, 200, 230));          // dry text
        dryLbl.setFont(dryLbl.getFont().deriveFont(Font.BOLD, 11f)); // bold
        toggleLive.add(liveLbl);                                // add live
        toggleDry.add(dryLbl);                                  // add dry
        toggleLive.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // hand
        toggleDry.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));  // hand
        toggleLive.addMouseListener(new MouseAdapter() {        // click live
            @Override public void mouseClicked(MouseEvent e) {
                live.setSelected(true);                         // live
                repaintModes();                                 // repaint
            }
        });
        toggleDry.addMouseListener(new MouseAdapter() {         // click dry
            @Override public void mouseClicked(MouseEvent e) {
                live.setSelected(false);                        // dry
                repaintModes();                                 // repaint
            }
        });
        toggleLive.setPreferredSize(small);                     // pill size
        toggleDry.setPreferredSize(small);                      // pill size
        JPanel modeStack = new JPanel(new GridLayout(2, 1, 0, 6)); // stack
        modeStack.setOpaque(false);                             // transparent
        modeStack.add(toggleLive); modeStack.add(toggleDry);    // add
        JPanel capBox = new JPanel(new BorderLayout(0, 4));      // cap block
        capBox.setOpaque(false);                                // transparent
        JLabel capLbl = new JLabel("Max Applies:");             // label
        capLbl.setForeground(Theme.MUTED);                      // muted
        capLbl.setFont(capLbl.getFont().deriveFont(12f));       // size
        cap.setPreferredSize(small);                            // compact spinner
        capBox.add(capLbl, BorderLayout.NORTH);                 // label
        capBox.add(cap, BorderLayout.CENTER);                   // spinner
        headless.addActionListener(e -> {
            headlessOn = true;                                  // headless
            show.setSelected(false);                            // sync
            repaintModes();                                     // repaint
        });
        showBrowser.addActionListener(e -> {
            headlessOn = false;                                 // show
            show.setSelected(true);                             // sync
            repaintModes();                                     // repaint
        });
        JPanel viewStack = new JPanel(new GridLayout(2, 1, 0, 6)); // stack
        viewStack.setOpaque(false);                             // transparent
        viewStack.add(headless); viewStack.add(showBrowser);    // add
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)); // controls
        controls.setOpaque(false);                              // transparent
        controls.add(start); controls.add(leftStack); controls.add(modeStack);
        controls.add(capBox); controls.add(viewStack);          // add
        pageLbl.setOpaque(false);                               // custom
        pageLbl.setForeground(Color.WHITE);                     // text
        pageLbl.setFont(pageLbl.getFont().deriveFont(Font.BOLD, 18f)); // large
        pageLbl.setIcon(new HomeIcon());                        // icon
        pageLbl.setIconTextGap(8);                              // gap
        pageLbl.setBorder(BorderFactory.createEmptyBorder(6, 20, 6, 22)); // padding
        JPanel center = new JPanel(new GridBagLayout());        // center
        center.setOpaque(false);                                // transparent
        center.add(pageLbl);                                    // add
        driver.setForeground(Theme.GREEN);                      // green
        driver.setFont(driver.getFont().deriveFont(Font.BOLD, 12f)); // bold
        elapsed.setForeground(Theme.MUTED);                     // muted
        remain.setForeground(Theme.MUTED);                      // muted
        elapsed.setFont(elapsed.getFont().deriveFont(12f));     // small
        remain.setFont(remain.getFont().deriveFont(12f));       // small
        JPanel metrics = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0)); // metrics
        metrics.setOpaque(false);                               // transparent
        metrics.add(elapsed); metrics.add(remain);              // add
        JPanel right = new JPanel(new BorderLayout(0, 2));       // right
        right.setOpaque(false);                                 // transparent
        right.add(driver, BorderLayout.NORTH);                  // driver
        right.add(metrics, BorderLayout.SOUTH);                 // metrics
        add(controls, BorderLayout.WEST);                       // controls
        add(center, BorderLayout.CENTER);                       // center
        add(right, BorderLayout.EAST);                          // right
        live.addActionListener(e -> repaintModes());            // live changes
        repaintModes();                                         // initial
    }

    static class RoundBtn extends JButton {                     // full pill button
        final Color bg, border;                                 // colors

        RoundBtn(String text, Color bg, Color border) {
            super(text);                                        // text
            this.bg = bg;                                       // bg
            this.border = border;                               // border
            setContentAreaFilled(false);                        // custom paint
            setFocusPainted(false);                             // no focus
            setForeground(Color.WHITE);                         // text
            setFont(getFont().deriveFont(Font.BOLD, 11f));      // compact
            setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14)); // padding
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // hand
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();            // graphics
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
            int w = getWidth(), h = getHeight();                // size
            Color fill = isEnabled() ? bg : new Color(30, 40, 60); // disabled
            g2.setColor(fill);                                  // fill
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h)); // full pill
            g2.setColor(border);                                // border
            g2.setStroke(new BasicStroke(1.5f));                // stroke
            g2.draw(new RoundRectangle2D.Float(1f, 1f, w - 2, h - 2, h - 2, h - 2)); // pill border
            g2.dispose();                                       // dispose
            super.paintComponent(g);                            // text
        }
    }

    void repaintModes() {                                       // refresh pills/toggles
        toggleLive.repaint();                                   // live
        toggleDry.repaint();                                    // dry
        liveLbl.setForeground(live.isSelected() ? Color.WHITE : new Color(240, 110, 110)); // live text
        dryLbl.setForeground(!live.isSelected() ? Color.WHITE : new Color(90, 200, 230)); // dry text
        headless.setBackground(headlessOn ? Theme.CARD_HEAD.brighter() : Theme.CARD_HEAD); // headless
        showBrowser.setBackground(!headlessOn ? Theme.CARD_HEAD.brighter() : Theme.CARD_HEAD); // show
        headless.repaint();                                     // repaint
        showBrowser.repaint();                                  // repaint
    }

    void page(String text) {                                    // set page name
        pageLbl.setText(text);                                  // update
        pageLbl.revalidate();                                   // relayout
        pageLbl.repaint();                                      // repaint
    }

    static class HomeIcon implements Icon {                     // home icon
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();            // graphics
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
            g2.setColor(new Color(90, 185, 255));               // blue
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); // stroke
            g2.drawLine(x + 1, y + 9, x + 9, y + 2);            // roof left
            g2.drawLine(x + 9, y + 2, x + 17, y + 9);           // roof right
            g2.drawLine(x + 4, y + 8, x + 4, y + 16);           // wall left
            g2.drawLine(x + 14, y + 8, x + 14, y + 16);         // wall right
            g2.drawLine(x + 4, y + 16, x + 14, y + 16);         // floor
            g2.drawRect(x + 7, y + 10, 4, 6);                   // door
            g2.dispose();                                       // dispose
        }
        @Override public int getIconWidth() { return 18; }      // width
        @Override public int getIconHeight() { return 18; }     // height
    }

    String take() {
        try { cap.commitEdit(); }                               // commit spinner
        catch (java.text.ParseException e) { return "Max applies must be a number."; } // invalid
        Settings.cap = (Integer) cap.getValue();                // save cap
        Settings.headless = headlessOn;                         // save headless
        Settings.live = live.isSelected();                      // save live
        if (Settings.live) {                                    // live confirm
            int r = JOptionPane.showConfirmDialog(this, "LIVE mode sends real applications, up to "
                + Settings.cap + ". Continue?", "Confirm LIVE", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);                   // confirm
            if (r != JOptionPane.YES_OPTION) return "LIVE start cancelled."; // cancelled
        }
        return null;                                            // ok
    }

    void running(boolean r) {
        start.setEnabled(!r);                                   // lock start
        pause.setEnabled(r);                                    // enable pause
        stop.setEnabled(r);                                     // enable stop
        cap.setEnabled(!r);                                     // lock cap
        live.setEnabled(!r);                                    // lock live
        if (!r) { live.setSelected(false); pause.setText("❚❚ Pause batch"); repaintModes(); } // reset
    }

    void metrics(String el, String rem) {                        // update metrics
        elapsed.setText("Elapsed: " + el);                      // elapsed
        remain.setText("Est. Remaining: " + rem);               // remain
    }

    void metrics(String el, String rem, String sp, String dl) { // compat overload
        metrics(el, rem);                                       // base
    }

    void driver(String text, Color c) {                         // update driver
        driver.setText("● Selenium Driver: " + text);           // text
        driver.setForeground(c);                                // color
    }
}