package com.faizan.jobbot;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.net.URI;
import java.util.List;

public class JobsCard extends JPanel {
    final JLabel heading = new JLabel("◉ Status: Ready  •  Press Start batch"); // heading
    final JLabel overallText = new JLabel("Overall: 0% [ 0 / 0 applied ]"); // overall
    final JLabel currentText = new JLabel("Current Application: Waiting to start..."); // current
    final JProgressBar overall = new JProgressBar(0, 100);      // overall bar
    final JProgressBar current = new JProgressBar(0, 4);        // current bar
    final DefaultTableModel model = new DefaultTableModel(
        new Object[] {"Timing", "Status", "Job Title", "Company / Platform", "Action"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; } // read-only
    };
    final JTable table = new JTable(model);                     // table
    final CardLayout cards = new CardLayout();                  // empty/table
    final JPanel body = new JPanel(cards);                      // body
    int total, done, cap;                                       // counters

    JobsCard() {
        super(new BorderLayout());                              // card
        setBackground(Theme.CARD);                              // bg
        setBorder(new RoundedBorder(18, Theme.CARD, Theme.BORDER)); // round outer
        setupTable();                                           // table config
        body.setBackground(Theme.CARD);                         // body bg
        body.add(emptyView(), "empty");                         // empty view
        body.add(scroll(), "table");                            // table view
        add(statusRow(), BorderLayout.NORTH);                   // status top
        add(body, BorderLayout.CENTER);                         // body center
        cards.show(body, "empty");                              // start empty
    }

    JPanel summaryBox(SummaryCard summary) {                    // summary box
        JPanel p = new RoundedPanel(16, Theme.CARD, Theme.BORDER); // round container
        p.setLayout(new BorderLayout(8, 0));                    // horizontal layout
        p.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12)); // padding
        JLabel t = new JLabel("BATCH SUMMARY");                 // title
        t.setForeground(Theme.MUTED);                           // muted
        t.setFont(t.getFont().deriveFont(Font.BOLD, 11f));      // bold small
        p.add(t, BorderLayout.WEST);                            // title left
        p.add(summary, BorderLayout.CENTER);                    // pills right
        return p;                                               // box
    }

    JPanel keywordsBox(KeywordCard keys) {                      // keywords box
        JPanel p = new RoundedPanel(16, Theme.CARD, Theme.BORDER); // round container
        p.setLayout(new BorderLayout(8, 0));                    // horizontal
        p.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12)); // padding
        p.add(keys, BorderLayout.CENTER);                       // controls
        return p;                                               // box
    }

    JPanel statusRow() {                                        // status + bars
        JPanel p = new RoundedPanel(0, Theme.CARD_HEAD, Theme.CARD_HEAD); // header tint
        p.setLayout(new BorderLayout(20, 0));                   // row
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER), // divider
            BorderFactory.createEmptyBorder(8, 14, 8, 14)));    // padding
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 13f)); // font
        heading.setForeground(Theme.TEXT);                      // color
        overallText.setForeground(Theme.TEXT);                  // color
        overallText.setFont(overallText.getFont().deriveFont(12f)); // small
        currentText.setForeground(Theme.TEXT);                  // color
        currentText.setFont(currentText.getFont().deriveFont(12f)); // small
        for (JProgressBar b : new JProgressBar[] {overall, current}) {
            b.setStringPainted(false);                          // no text
            b.setForeground(new Color(120, 140, 170));          // bar
            b.setBackground(Theme.BORDER);                      // track
            b.setPreferredSize(new Dimension(220, 5));          // slim
        }
        overall.setValue(0);                                    // init
        current.setMaximum(4);                                  // steps
        JPanel mid = new JPanel(new BorderLayout(0, 4));        // overall block
        mid.setOpaque(false);                                   // transparent
        mid.add(overallText, BorderLayout.NORTH);               // label
        mid.add(overall, BorderLayout.CENTER);                  // bar
        JPanel right = new JPanel(new BorderLayout(0, 4));      // current block
        right.setOpaque(false);                                 // transparent
        right.add(currentText, BorderLayout.NORTH);             // label
        right.add(current, BorderLayout.CENTER);                // bar
        JPanel bars = new JPanel(new GridLayout(1, 2, 24, 0));  // two bars
        bars.setOpaque(false);                                  // transparent
        bars.add(mid); bars.add(right);                         // add
        p.add(heading, BorderLayout.WEST);                      // heading left
        p.add(bars, BorderLayout.CENTER);                       // bars center
        return p;                                               // row
    }

    void setupTable() {
        table.setRowHeight(34);                                 // compact rows
        table.setShowGrid(false);                               // no grid
        table.setBackground(Theme.CARD);                        // bg
        table.setForeground(Theme.TEXT);                        // text
        table.setSelectionBackground(Theme.CARD_HEAD);          // selection
        table.getTableHeader().setBackground(Theme.CARD_HEAD);  // header bg
        table.getTableHeader().setForeground(Theme.MUTED);      // header text
        table.getTableHeader().setReorderingAllowed(false);     // no reorder
        table.getTableHeader().setPreferredSize(new Dimension(100, 32)); // height
        table.getColumnModel().getColumn(0).setPreferredWidth(90);  // timing
        table.getColumnModel().getColumn(1).setPreferredWidth(120); // status
        table.getColumnModel().getColumn(2).setPreferredWidth(420); // title
        table.getColumnModel().getColumn(3).setPreferredWidth(220); // company
        table.getColumnModel().getColumn(4).setPreferredWidth(200); // actions
        table.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s,
                boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c); // label
                String cat = String.valueOf(v);             // category
                l.setText(cat.toUpperCase());               // upper
                l.setBackground(Theme.CARD);                // bg
                if (!s) l.setForeground(Outcome.color(cat)); // color
                return l;                                   // return
            }
        });
        table.getColumnModel().getColumn(4).setCellRenderer(actionRenderer()); // actions
        table.getColumnModel().getColumn(4).setCellEditor(new ActionEditor()); // editor
        table.addMouseListener(new MouseAdapter() {             // clicks
            @Override public void mouseClicked(MouseEvent e) {
                int r = table.rowAtPoint(e.getPoint());         // row
                if (r < 0) return;                              // ignore
                Rectangle cell = table.getCellRect(r, 4, false);// cell
                Rectangle hit = new Rectangle(cell.x + 4, cell.y, 100, cell.height); // log
                if (hit.contains(e.getPoint())) { showLog(r); return; } // log
                Rectangle hit2 = new Rectangle(cell.x + 108, cell.y, 100, cell.height); // link
                if (hit2.contains(e.getPoint())) { openLink(r); } // link
            }
        });
    }

    static DefaultTableCellRenderer actionRenderer() {          // action labels
        return new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s,
                boolean f, int r, int c) {
                JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 4)); // actions
                p.setBackground(Theme.CARD);                // bg
                for (String text : new String[] {"▤ View Log", "↗ Open Link"}) { // labels
                    JLabel l = new JLabel(text);            // label
                    l.setForeground(Theme.MUTED);           // muted
                    l.setFont(l.getFont().deriveFont(12f)); // small
                    p.add(l);                               // add
                }
                return p;                                   // panel
            }
        };
    }

    static class ActionEditor extends DefaultCellEditor {       // dummy editor
        ActionEditor() { super(new JTextField()); }             // super
        @Override public Component getTableCellEditorComponent(JTable t, Object v,
            boolean s, int r, int c) { return new JLabel(); }   // invisible
    }

    JPanel emptyView() {                                        // empty state
        JPanel p = new RoundedPanel(16, Theme.CARD, Theme.BORDER); // round dashed box
        p.setLayout(new GridBagLayout());                       // center
        JLabel icon = new JLabel("🤖");                          // icon
        icon.setFont(icon.getFont().deriveFont(40f));           // big
        JLabel a = new JLabel("No active batch running.");      // title
        a.setForeground(Theme.TEXT);                            // color
        a.setFont(a.getFont().deriveFont(Font.BOLD, 15f));      // bold
        JLabel b = new JLabel("Click 'Start batch' above to begin processing jobs and view live applications."); // hint
        b.setForeground(Theme.MUTED);                           // muted
        JPanel box = new JPanel();                              // inner
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));    // vertical
        box.setOpaque(false);                                   // transparent
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);         // center
        a.setAlignmentX(Component.CENTER_ALIGNMENT);            // center
        b.setAlignmentX(Component.CENTER_ALIGNMENT);            // center
        box.add(icon); box.add(Box.createVerticalStrut(8));     // icon
        box.add(a); box.add(Box.createVerticalStrut(4)); box.add(b); // texts
        p.add(box);                                             // add
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(16, 30, 16, 30),    // margin
            BorderFactory.createDashedBorder(Theme.BORDER, 1f, 6f))); // dashed
        return p;                                               // view
    }

    JScrollPane scroll() {                                      // table scroll
        JScrollPane s = new JScrollPane(table);                 // wrap
        s.setBorder(BorderFactory.createEmptyBorder());         // no border
        s.getViewport().setBackground(Theme.CARD);              // bg
        return s;                                               // return
    }

    void reset() {
        total = 0; done = 0; cap = Settings.cap;                // reset
        model.setRowCount(0);                                   // clear
        heading.setText("◉ Status: Starting browser...");       // heading
        overall.setMaximum(Math.max(1, cap));                   // max
        overall.setValue(0);                                    // bar
        overallText.setText("Overall: 0% [ 0 / " + cap + " applied ]"); // label
        current.setMaximum(4); current.setValue(0);             // current
        currentText.setText("Current Application: Starting...");// text
        cards.show(body, "empty");                              // empty
    }

    void begin(int t, int max) {
        total = t; cap = max; done = 0;                         // start
        overall.setMaximum(Math.max(1, max));                   // cap
        overall.setValue(0);                                    // zero
        overallText.setText("Overall: 0% [ 0 / " + max + " applied ]"); // label
        heading.setText("◉ Status: Running  •  Item 0 of " + t); // heading
        cards.show(body, "table");                              // table
    }

    void working(int n, int t, String title) {
        heading.setText("◉ Status: Running  •  Item " + n + " of " + t); // heading
        currentText.setText("Current Application: " + title);   // current
        current.setMaximum(4); current.setValue(0);             // reset
    }

    void step(int d, int of, String label) {
        current.setMaximum(Math.max(1, of));                    // max
        current.setValue(d);                                    // value
        currentText.setText("Current Application: " + label);   // label
    }

    void result(Result r) {
        done++;                                                 // done
        model.insertRow(0, new Object[] {r.timing, r.category, r.title,
            r.company.isEmpty() ? "-" : r.company, ""});        // row
        overall.setValue(Math.min(overall.getMaximum(), done)); // bar
        int pct = Math.min(100, overall.getMaximum() > 0 ? done * 100 / overall.getMaximum() : 0); // pct
        int applied = Store.count("Success");                   // applied
        overallText.setText("Overall: " + pct + "% [ " + applied + " / " + cap + " applied ]"); // label
    }

    void finish(String msg, boolean stopped) {
        boolean failed = msg.startsWith("Failed");              // failed
        heading.setText(stopped ? "◉ Status: Stopped by user" : failed ? "◉ Status: Batch failed" : "◉ Status: Ready  •  Batch finished"); // heading
        current.setMaximum(4); current.setValue(0);             // reset
        currentText.setText("Current Application: Waiting to start..."); // idle
    }

    Result row(int r) {
        List<Result> all = Store.of("All");                     // all
        int idx = all.size() - 1 - r;                           // index
        return idx >= 0 && idx < all.size() ? all.get(idx) : null; // result
    }

    void showLog(int r) {
        Result x = row(r);                                      // result
        if (x != null) MainWindow.openLog(x);                   // in-window log
    }

    void openLink(int r) {
        Result x = row(r);                                      // result
        if (x == null) return;                                  // none
        try {
            String u = Search.url();                            // url
            if (u != null) Desktop.getDesktop().browse(new URI(u)); // open
        } catch (Exception ignored) { }                         // ignore
    }

    static class RoundedPanel extends JPanel {                  // rounded panel
        final int radius;                                       // radius
        final Color bg, border;                                 // colors

        RoundedPanel(int radius, Color bg, Color border) {
            this.radius = radius;                               // store
            this.bg = bg;                                       // store
            this.border = border;                               // store
            setOpaque(false);                                   // transparent
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();            // graphics
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
            g2.setColor(bg);                                    // fill
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius)); // round fill
            g2.setColor(border);                                // border
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, radius, radius)); // border
            g2.dispose();                                       // dispose
            super.paintComponent(g);                            // children
        }
    }

    static class RoundedBorder extends javax.swing.border.AbstractBorder { // outer border
        final int radius;                                       // radius
        final Color bg, border;                                 // colors

        RoundedBorder(int radius, Color bg, Color border) {
            this.radius = radius;                               // store
            this.bg = bg;                                       // store
            this.border = border;                               // store
        }

        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();            // graphics
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
            g2.setColor(bg);                                    // fill
            g2.fill(new RoundRectangle2D.Float(x, y, w, h, radius, radius)); // rounded fill
            g2.setColor(border);                                // border
            g2.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1, h - 1, radius, radius)); // border
            g2.dispose();                                       // dispose
        }

        @Override public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); } // insets
    }
}