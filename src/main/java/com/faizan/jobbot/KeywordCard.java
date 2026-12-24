package com.faizan.jobbot;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class KeywordCard extends JPanel {
    final JLabel incBtn = new JLabel("Include (0)") {           // rounded include trigger
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();            // graphics
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
            int w = getWidth(), h = getHeight();                // size
            g2.setColor(new Color(13, 48, 38));                 // dark green fill
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h)); // full pill
            g2.setColor(new Color(28, 120, 80));                // green border
            g2.setStroke(new BasicStroke(1.5f));                // stroke
            g2.draw(new RoundRectangle2D.Float(1f, 1f, w - 2, h - 2, h - 2, h - 2)); // pill border
            g2.dispose();                                       // dispose
            super.paintComponent(g);                            // text/icon
        }
    };
    final JLabel excBtn = new JLabel("Exclude (0)") {           // rounded exclude trigger
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();            // graphics
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
            int w = getWidth(), h = getHeight();                // size
            g2.setColor(new Color(54, 22, 28));                 // dark red fill
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h)); // full pill
            g2.setColor(new Color(150, 48, 55));                // red border
            g2.setStroke(new BasicStroke(1.5f));                // stroke
            g2.draw(new RoundRectangle2D.Float(1f, 1f, w - 2, h - 2, h - 2, h - 2)); // pill border
            g2.dispose();                                       // dispose
            super.paintComponent(g);                            // text/icon
        }
    };
    final JLabel count = new JLabel("0 inc • 0 exc");           // summary counts
    KeywordPopup incPopup;                                      // include overlay
    KeywordPopup excPopup;                                      // exclude overlay

    KeywordCard() {
        super(new FlowLayout(FlowLayout.RIGHT, 8, 0));          // right aligned
        setOpaque(false);                                       // transparent
        JLabel title = new JLabel("KEYWORDS");                  // title
        title.setForeground(Theme.MUTED);                       // muted
        title.setFont(title.getFont().deriveFont(Font.BOLD, 11f)); // bold
        incBtn.setIcon(new Icon() {                             // tag icon
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();        // graphics
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
                g2.setColor(Theme.GREEN);                       // green
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); // stroke
                g2.drawPolygon(new int[] {x + 2, x + 10, x + 14, x + 6}, new int[] {y + 3, y + 1, y + 5, y + 7}, 4); // tag
                g2.fillOval(x + 4, y + 2, 3, 3);                // hole
                g2.dispose();                                   // dispose
            }
            @Override public int getIconWidth() { return 15; }  // width
            @Override public int getIconHeight() { return 10; } // height
        });
        excBtn.setIcon(new Icon() {                             // ban icon
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();        // graphics
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
                g2.setColor(Theme.RED);                         // red
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); // stroke
                g2.drawOval(x + 1, y + 1, 10, 10);              // circle
                g2.drawLine(x + 3, y + 9, x + 9, y + 3);        // slash
                g2.dispose();                                   // dispose
            }
            @Override public int getIconWidth() { return 13; }  // width
            @Override public int getIconHeight() { return 12; } // height
        });
        style(incBtn, true);                                    // green
        style(excBtn, false);                                   // red
        count.setForeground(Theme.MUTED);                       // muted
        count.setFont(count.getFont().deriveFont(11f));         // small
        add(title); add(incBtn); add(excBtn); add(count);       // add items
        incPopup = new KeywordPopup(true, this);                // include popup
        excPopup = new KeywordPopup(false, this);               // exclude popup
        incPopup.setVisible(false);                             // hidden
        excPopup.setVisible(false);                             // hidden
        incBtn.addMouseListener(new MouseAdapter() {            // open include
            @Override public void mouseClicked(MouseEvent e) {
                if (excPopup.isVisible()) excPopup.closePopup(); // close exclude
                if (incPopup.isVisible()) { incPopup.closePopup(); refresh(); return; } // toggle off
                JLayeredPane layer = SwingUtilities.getRootPane(KeywordCard.this).getLayeredPane(); // layer
                incPopup.showIn(layer, incBtn);                 // show
                refresh();                                      // refresh labels
            }
        });
        excBtn.addMouseListener(new MouseAdapter() {            // open exclude
            @Override public void mouseClicked(MouseEvent e) {
                if (incPopup.isVisible()) incPopup.closePopup(); // close include
                if (excPopup.isVisible()) { excPopup.closePopup(); refresh(); return; } // toggle off
                JLayeredPane layer = SwingUtilities.getRootPane(KeywordCard.this).getLayeredPane(); // layer
                excPopup.showIn(layer, excBtn);                 // show
                refresh();                                      // refresh labels
            }
        });
        refresh();                                              // initial counts
    }

    static void style(JLabel l, boolean include) {
        Color c = include ? Theme.GREEN : Theme.RED;            // accent
        l.setOpaque(false);                                     // custom pill paint
        l.setForeground(c.brighter());                          // text
        l.setFont(l.getFont().deriveFont(Font.BOLD, 11f));      // bold
        l.setIconTextGap(5);                                    // gap
        l.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12)); // padding
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // hand
    }

    void refresh() {
        int i = Keywords.included().size();                     // inc count
        int e = Keywords.excluded().size();                     // exc count
        boolean iOpen = incPopup != null && incPopup.isVisible(); // inc open
        boolean eOpen = excPopup != null && excPopup.isVisible(); // exc open
        incBtn.setText("Include (" + i + ")  " + (iOpen ? "▴" : "▾")); // label
        excBtn.setText("Exclude (" + e + ")  " + (eOpen ? "▴" : "▾")); // label
        count.setText(i + " inc • " + e + " exc");              // counts
        incBtn.repaint();                                       // repaint include
        excBtn.repaint();                                       // repaint exclude
        if (incPopup != null) incPopup.reload();                // refresh include
        if (excPopup != null) excPopup.reload();                // refresh exclude
    }
}