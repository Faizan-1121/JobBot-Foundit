package com.faizan.jobbot;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class SummaryCard extends JPanel {
    static final Object[][] ROWS = {                             // {category, label, accent}
        {"All", "All", new Color(100, 116, 139)},               // all
        {"Success", "Success", new Color(34, 170, 98)},         // success
        {"Needs input", "Need Input", new Color(200, 145, 30)}, // need input
        {"Failed", "Failed", new Color(220, 62, 62)},           // failed
        {"Skipped", "Skipped", new Color(170, 130, 30)},        // skipped
        {"Already done", "Already Applied", new Color(37, 99, 235)}, // applied
        {"External", "External Site", new Color(124, 58, 237)}, // external
        {"Dry run", "Dry Run", new Color(20, 130, 150)}};       // dry run
    String selected = "All";                                    // active

    SummaryCard() {
        super(new FlowLayout(FlowLayout.LEFT, 5, 0));           // inline pills
        setOpaque(false);                                       // transparent
        for (int i = 0; i < ROWS.length; i++) add(pill(i));     // add pills
        refresh();                                              // counts
    }

    JPanel pill(int i) {
        Color c = (Color) ROWS[i][2];                           // accent
        JLabel name = new JLabel();                             // label
        name.setForeground(c.brighter());                       // text
        name.setFont(name.getFont().deriveFont(Font.BOLD, 11f));// bold
        JPanel p = new JPanel(new BorderLayout()) {              // rounded pill
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();        // graphics
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
                int w = getWidth(), h = getHeight();            // size
                String cat = (String) ROWS[i][0];               // category
                boolean active = cat.equals(selected);          // active
                Color base = (Color) ROWS[i][2];                // base
                g2.setColor(active ? base.darker() : base.darker().darker()); // fill
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h)); // full pill
                g2.setColor(active ? base.brighter() : base.darker()); // border
                g2.setStroke(new BasicStroke(1.3f));            // stroke
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, h - 1, h - 1)); // border
                g2.dispose();                                   // dispose
                super.paintComponent(g);                        // children
            }
        };
        p.setOpaque(false);                                     // transparent
        p.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10)); // padding
        p.add(name, BorderLayout.CENTER);                       // add label
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // hand
        p.addMouseListener(new MouseAdapter() {                 // click
            @Override public void mouseClicked(MouseEvent e) {
                String cat = (String) ROWS[i][0];               // category
                selected = cat;                                 // remember
                refresh();                                      // repaint
                MainWindow.openSummary(cat);                    // switch
            }
        });
        return p;                                               // pill
    }

    void refresh() {
        for (int i = 0; i < getComponentCount(); i++) {
            JPanel p = (JPanel) getComponent(i);                // pill
            JLabel l = (JLabel) p.getComponent(0);              // label
            l.setText(ROWS[i][1] + " (" + Store.count((String) ROWS[i][0]) + ")"); // count
            p.revalidate();                                     // relayout
            p.repaint();                                        // repaint
        }
    }
}