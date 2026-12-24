package com.faizan.jobbot;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public class KeywordPopup extends JPanel {
    final boolean include;                                      // mode
    final KeywordCard owner;                                    // parent
    final JTextField field = new JTextField();                  // search/add input
    final JPanel list = new JPanel();                           // vertical rows
    final JLabel countLbl = new JLabel("0 keywords active");    // footer count
    JLayeredPane layer;                                         // overlay layer
    Component anchorRef;                                        // anchor

    KeywordPopup(boolean include, KeywordCard owner) {
        this.include = include;                                 // mode
        this.owner = owner;                                     // owner
        setOpaque(false);                                       // transparent outer
        setLayout(new BorderLayout());                          // layout
        JPanel root = new RoundedPanel(18, new Color(20, 28, 44)); // rounded body
        root.setLayout(new BorderLayout());                     // layout
        root.setBorder(new RoundedBorder(new Color(42, 56, 82), 18)); // border
        JPanel top = new JPanel(new BorderLayout());            // search row
        top.setOpaque(false);                                   // transparent
        top.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(34, 46, 68)), // divider
            BorderFactory.createEmptyBorder(12, 12, 12, 12)));  // padding
        JPanel box = new RoundedPanel(14, new Color(13, 20, 34)); // input box
        box.setLayout(new BorderLayout(8, 0));                  // layout
        box.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(new Color(42, 56, 82), 14),       // border
            BorderFactory.createEmptyBorder(7, 10, 7, 6)));     // padding
        JLabel icon = new JLabel("⌕");                           // search icon
        icon.setForeground(Theme.MUTED);                        // muted
        icon.setFont(icon.getFont().deriveFont(Font.BOLD, 16f));// bigger
        field.setEditable(true);                                // editable
        field.setEnabled(true);                                 // enabled
        field.setFocusable(true);                               // focusable
        field.setOpaque(false);                                 // transparent
        field.setBorder(null);                                  // no border
        field.setForeground(Theme.TEXT);                        // text color
        field.setCaretColor(Theme.TEXT);                        // caret
        field.setFont(field.getFont().deriveFont(13f));         // readable
        field.putClientProperty("JTextField.placeholderText", "Search or add keyword..."); // placeholder
        field.addActionListener(e -> add());                    // enter adds
        field.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { reload(); } // filter
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { reload(); } // filter
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { reload(); } // filter
        });
        JButton add = pillBtn("+ Add", new Color(24, 34, 54));  // rounded add
        add.setPreferredSize(new Dimension(72, 28));            // compact
        add.addActionListener(e -> add());                      // click adds
        box.add(icon, BorderLayout.WEST);                       // icon left
        box.add(field, BorderLayout.CENTER);                    // input center
        box.add(add, BorderLayout.EAST);                        // add right
        top.add(box, BorderLayout.CENTER);                      // add box
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));  // vertical
        list.setOpaque(false);                                  // transparent
        list.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0)); // padding
        JScrollPane scroll = new JScrollPane(list);             // scroll list
        scroll.setBorder(null);                                 // no border
        scroll.setOpaque(false);                                // transparent
        scroll.getViewport().setOpaque(false);                  // transparent
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10)); // footer buttons
        bottom.setOpaque(false);                                // transparent
        bottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(34, 46, 68))); // divider
        JButton close = pillBtn("Close  ×", new Color(28, 40, 62)); // rounded close
        close.setPreferredSize(new Dimension(140, 32));         // size
        close.addActionListener(e -> closePopup());             // hide
        JButton clear = pillBtn("🗑 Clear All", new Color(132, 40, 44)); // rounded clear
        clear.setPreferredSize(new Dimension(140, 32));         // size
        clear.addActionListener(e -> clearAll());               // clear all
        bottom.add(close);                                      // close left
        bottom.add(clear);                                      // clear right
        JPanel footer = new JPanel(new BorderLayout());         // footer wrapper
        footer.setOpaque(false);                                // transparent
        footer.add(bottom, BorderLayout.CENTER);                // buttons
        countLbl.setForeground(include ? Theme.GREEN : Theme.RED); // accent
        countLbl.setFont(countLbl.getFont().deriveFont(12f));   // small
        countLbl.setBorder(BorderFactory.createEmptyBorder(0, 14, 10, 14)); // padding
        footer.add(countLbl, BorderLayout.SOUTH);               // count below
        root.add(top, BorderLayout.NORTH);                      // top
        root.add(scroll, BorderLayout.CENTER);                  // list
        root.add(footer, BorderLayout.SOUTH);                   // footer
        add(root, BorderLayout.CENTER);                         // add body
        setSize(360, 400);                                      // size
        reload();                                               // load rows
    }

    static JButton pillBtn(String text, Color bg) {             // full pill button
        JButton b = new JButton(text) {                         // button
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();        // graphics
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
                int w = getWidth(), h = getHeight();            // size
                g2.setColor(bg);                                // fill
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h)); // full pill
                g2.setColor(bg.brighter());                     // border
                g2.setStroke(new BasicStroke(1.2f));            // stroke
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, h - 1, h - 1)); // border
                g2.dispose();                                   // dispose
                super.paintComponent(g);                        // text
            }
        };
        b.setContentAreaFilled(false);                          // custom paint
        b.setFocusPainted(false);                               // no focus
        b.setForeground(Theme.TEXT);                            // text
        b.setFont(b.getFont().deriveFont(Font.BOLD, 11f));      // bold
        b.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12)); // padding
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // hand
        return b;                                               // return
    }

    void showIn(JLayeredPane layer, Component anchor) {
        this.layer = layer;                                     // store layer
        this.anchorRef = anchor;                                // store anchor
        if (getParent() != layer) layer.add(this, JLayeredPane.POPUP_LAYER); // add overlay
        reposition();                                           // place
        setVisible(true);                                       // show
        layer.revalidate();                                     // relayout
        layer.repaint();                                        // repaint
        SwingUtilities.invokeLater(() -> field.requestFocusInWindow()); // focus
    }

    void closePopup() {
        setVisible(false);                                      // hide
        if (layer != null) layer.remove(this);                  // remove
        if (layer != null) { layer.revalidate(); layer.repaint(); } // refresh
        owner.refresh();                                        // refresh arrow
    }

    void reposition() {
        if (anchorRef == null || layer == null || !anchorRef.isShowing()) return; // nothing
        Window win = SwingUtilities.getWindowAncestor(layer);   // window
        if (win == null || !win.isShowing()) return;            // not visible
        Point p = SwingUtilities.convertPoint(anchorRef, 0, anchorRef.getHeight(), layer); // below anchor
        int x = Math.max(8, Math.min(p.x - 20, layer.getWidth() - getWidth() - 8)); // clamp x
        int y = Math.min(p.y + 6, Math.max(8, layer.getHeight() - getHeight() - 8)); // clamp y
        setLocation(x, y);                                      // apply
        setSize(360, Math.min(400, layer.getHeight() - y - 8)); // fit
    }

    void add() {
        String k = field.getText();                             // typed
        if (k == null || k.trim().isEmpty()) return;            // ignore
        Keywords.add(k, include);                               // add
        field.setText("");                                      // clear
        owner.refresh();                                        // refresh
    }

    void clearAll() {
        for (String k : include ? Keywords.included() : Keywords.excluded()) Keywords.remove(k, include); // remove all
        owner.refresh();                                        // refresh
    }

    void reload() {
        list.removeAll();                                       // clear
        String filter = field.getText() == null ? "" : field.getText().trim().toLowerCase(); // filter
        List<String> all = include ? Keywords.included() : Keywords.excluded(); // source
        int shown = 0;                                          // count
        for (String k : all) {
            if (!filter.isEmpty() && !k.toLowerCase().contains(filter)) continue; // filter
            list.add(row(k));                                   // add
            shown++;                                            // count
        }
        if (shown == 0) {
            JLabel empty = new JLabel("  No keywords yet");     // empty
            empty.setForeground(Theme.MUTED);                   // muted
            empty.setBorder(BorderFactory.createEmptyBorder(14, 12, 14, 12)); // padding
            list.add(empty);                                    // add
        }
        countLbl.setText(all.size() + " keywords active");      // count
        list.revalidate();                                      // relayout
        list.repaint();                                         // repaint
        if (isVisible()) reposition();                          // reposition
    }

    JPanel row(String k) {
        JPanel r = new JPanel(new BorderLayout());              // row
        r.setOpaque(false);                                     // transparent
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36)); // height
        r.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(30, 42, 64)), // divider
            BorderFactory.createEmptyBorder(5, 12, 5, 12)));    // padding
        JLabel tag = new JLabel("🏷");                           // tag
        tag.setForeground(Theme.MUTED);                         // muted
        JLabel text = new JLabel(k);                            // keyword
        text.setForeground(Theme.TEXT);                         // color
        text.setFont(text.getFont().deriveFont(13f));           // size
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); // left
        left.setOpaque(false);                                  // transparent
        left.add(tag); left.add(text);                          // add
        JButton x = new JButton("×");                           // remove
        x.setForeground(Theme.MUTED);                           // muted
        x.setContentAreaFilled(false);                          // transparent
        x.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6)); // tight
        x.setFocusPainted(false);                               // no focus
        x.setFont(x.getFont().deriveFont(Font.BOLD, 15f));      // bigger
        x.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // hand
        x.addActionListener(e -> {
            Keywords.remove(k, include);                        // remove
            owner.refresh();                                    // refresh
        });
        r.add(left, BorderLayout.CENTER);                       // left
        r.add(x, BorderLayout.EAST);                            // remove
        return r;                                               // row
    }

    static class RoundedPanel extends JPanel {                  // rounded panel
        final int radius;                                       // radius
        final Color bg;                                         // bg

        RoundedPanel(int radius, Color bg) {
            this.radius = radius;                               // store
            this.bg = bg;                                       // store
            setOpaque(false);                                   // transparent
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();            // graphics
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
            g2.setColor(bg);                                    // fill
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius)); // fill
            g2.dispose();                                       // dispose
            super.paintComponent(g);                            // children
        }
    }

    static class RoundedBorder extends AbstractBorder {         // rounded border
        final Color color;                                      // color
        final int radius;                                       // radius

        RoundedBorder(Color color, int radius) {
            this.color = color;                                 // store
            this.radius = radius;                               // store
        }

        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();            // graphics
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
            g2.setColor(color);                                 // border color
            g2.setStroke(new BasicStroke(1.2f));                // stroke
            g2.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1, h - 1, radius, radius)); // draw
            g2.dispose();                                       // dispose
        }

        @Override public Insets getBorderInsets(Component c) { return new Insets(2, 2, 2, 2); } // insets
    }
}