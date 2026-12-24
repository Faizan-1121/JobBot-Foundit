package com.faizan.jobbot;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class MainWindow {
    static MainWindow INSTANCE;                                 // active instance
    final JFrame frame = new JFrame("JobBot Foundit • v1.2.2");  // window
    final JMenuBar menuBar = new JMenuBar();                    // menu bar
    final HeaderBar bar = new HeaderBar();                      // top bar
    final BatchBanner banner = new BatchBanner();               // batch progress banner
    final JobsCard jobs = new JobsCard();                       // jobs card
    final SummaryCard summary = new SummaryCard();              // summary
    final KeywordCard keys = new KeywordCard();                 // keywords
    final JLabel footerLeft = new JLabel("System Status: Ready  |  Connected: Local Chrome Browser"); // left
    final JLabel footerMid = new JLabel("Batch Limit: " + App.MAX + " applications"); // mid
    final JLabel footerRight = new JLabel("v1.2.2  •  Session ID: #FJB-4820"); // right
    final CardLayout pages = new CardLayout();                  // page switcher
    final JPanel pageHolder = new JPanel(pages);                // pages
    final JPanel summaryPage = new JPanel(new BorderLayout());  // page 2
    final JPanel logPage = new JPanel(new BorderLayout(0, 12)); // page 3
    final JPanel pillsBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0)); // filter pills
    final JLabel navCat = new JLabel("All");                    // active category
    final JLabel navCount = new JLabel("Showing 0 applications"); // count
    final JTextField search = new JTextField();                 // search
    final DefaultTableModel smModel = new DefaultTableModel(
        new Object[] {"Timing", "Status", "Job Title", "Company / Platform", "Reason / Details", "Action"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; } // read-only
    };
    final JTable smTable = new JTable(smModel);                 // summary table
    final JLabel smFooter = new JLabel("Page 1 of 1  •  0 records found", SwingConstants.CENTER); // footer
    final JLabel logTitle = new JLabel("Job Title");            // page 3 title
    final JLabel logCat = new JLabel("Failed");                 // status pill
    final JLabel logReason = new JLabel("-");                   // reason
    final JLabel logCompany = new JLabel("-");                  // company
    final JLabel logShot = new JLabel("No screenshot captured for this item.", SwingConstants.CENTER); // shot
    final JLabel logZoomLbl = new JLabel("100%", SwingConstants.CENTER); // zoom
    JScrollPane logShotScroll;                                  // shot scroll
    BufferedImage currentImg;                                   // image
    double zoom = 1.0;                                          // zoom
    Result currentLog;                                          // result
    String currentCat = "All";                                  // category
    Color currentAccent = new Color(100, 116, 139);             // accent
    boolean running;                                            // running
    long t0;                                                    // start time
    final Timer tick = new Timer(1000, e -> metrics());        // timer

    MainWindow() {
        INSTANCE = this;                                        // register
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // close guard
        frame.setSize(1500, 880);                               // size
        frame.setLocationRelativeTo(null);                      // center
        setAppIcon();                                           // app logo/icon
        buildMenus();                                           // menus
        frame.setJMenuBar(menuBar);                             // attach
        JPanel root = new JPanel(new BorderLayout(0, 8));       // root
        root.setBackground(Theme.BG);                           // bg
        root.setBorder(BorderFactory.createEmptyBorder(0, 12, 6, 12)); // padding
        root.add(bar, BorderLayout.NORTH);                      // bar
        buildSummaryPage();                                     // page 2
        buildLogPage();                                         // page 3
        pageHolder.setOpaque(false);                            // transparent
        pageHolder.add(homePage(), "home");                     // home
        pageHolder.add(summaryPage, "summary");                 // summary
        pageHolder.add(logPage, "log");                         // log
        root.add(pageHolder, BorderLayout.CENTER);              // pages
        root.add(footer(), BorderLayout.SOUTH);                 // footer
        frame.setContentPane(root);                             // root
        bar.start.addActionListener(e -> begin());              // start
        bar.pause.addActionListener(e -> pause());              // pause
        bar.stop.addActionListener(e -> halt());                // stop
        frame.addWindowListener(new WindowAdapter() {           // close
            @Override public void windowClosing(WindowEvent e) { close(); }
        });
        Events.L = new UiEvents(this);                          // listener
        bar.driver("Idle", Theme.GREEN);                        // driver
        pages.show(pageHolder, "home");                         // home
        bar.page("Home");                                       // label
        banner.setIdle();                                       // idle banner
    }

    void setAppIcon() {                                         // set window/taskbar icon
        try (InputStream in = getClass().getResourceAsStream("/icon.png")) { // classpath resource
            if (in != null) {
                BufferedImage img = javax.imageio.ImageIO.read(in); // read png
                if (img != null) {
                    java.util.List<Image> icons = new java.util.ArrayList<>(); // multi-size list
                    icons.add(img.getScaledInstance(16, 16, Image.SCALE_SMOOTH)); // 16px
                    icons.add(img.getScaledInstance(32, 32, Image.SCALE_SMOOTH)); // 32px
                    icons.add(img.getScaledInstance(48, 48, Image.SCALE_SMOOTH)); // 48px
                    icons.add(img.getScaledInstance(64, 64, Image.SCALE_SMOOTH)); // 64px
                    icons.add(img.getScaledInstance(128, 128, Image.SCALE_SMOOTH)); // 128px
                    frame.setIconImages(icons);                 // apply sizes
                    return;                                     // done
                }
            }
        } catch (Exception ignored) { }                         // ignore fallback
        File f = new File(AppDir.root(), "icon.png");           // fallback on disk
        if (f.exists()) {
            try {
                BufferedImage img = javax.imageio.ImageIO.read(f); // read file
                if (img != null) frame.setIconImage(img);       // apply
            } catch (Exception ignored) { }                     // ignore
        }
    }

    JPanel homePage() {                                         // main home page
        JPanel page = new JPanel(new BorderLayout(0, 8));       // page
        page.setOpaque(false);                                  // transparent
        JPanel strip = new JPanel(new GridBagLayout());         // single-row strip
        strip.setOpaque(false);                                 // transparent
        GridBagConstraints c = new GridBagConstraints();        // constraints
        c.gridy = 0; c.fill = GridBagConstraints.BOTH;          // row
        c.weighty = 1;                                          // height
        c.gridx = 0; c.weightx = 1;                             // summary left
        c.insets = new Insets(0, 0, 0, 8);                      // gap
        strip.add(jobs.summaryBox(summary), c);                 // summary box
        c.gridx = 1; c.weightx = 0;                             // keywords right
        c.insets = new Insets(0, 0, 0, 0);                      // no gap
        strip.add(jobs.keywordsBox(keys), c);                   // keywords box
        JPanel north = new JPanel(new BorderLayout(0, 6));      // top stack
        north.setOpaque(false);                                 // transparent
        north.add(strip, BorderLayout.NORTH);                   // strip
        north.add(banner, BorderLayout.SOUTH);                  // progress banner
        page.add(north, BorderLayout.NORTH);                    // north
        page.add(jobs, BorderLayout.CENTER);                    // jobs
        return page;                                            // home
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

    void fillPills() {                                          // rebuild filter pills
        pillsBar.removeAll();                                   // clear
        for (Object[] row : SummaryCard.ROWS) {
            String cat = (String) row[0];                       // category
            Color accent = (Color) row[2];                      // accent
            JButton p = pillBtn(row[1] + " (" + Store.count(cat) + ")", accent.darker().darker()); // pill
            p.addActionListener(e -> showCategory(cat));        // filter
            pillsBar.add(p);                                    // add
        }
        pillsBar.revalidate();                                  // relayout
        pillsBar.repaint();                                     // repaint
    }

    void buildSummaryPage() {                                   // build page 2
        summaryPage.setOpaque(false);                           // transparent
        JPanel top = new JPanel(new BorderLayout(12, 0));       // top bar
        top.setBackground(Theme.CARD);                          // bg
        top.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1, true), // border
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));    // padding
        JButton back = pillBtn("← Back", Theme.CARD_HEAD);        // back
        back.addActionListener(e -> {                           // home
            pages.show(pageHolder, "home");                     // switch
            bar.page("Home");                                   // label
        });
        JLabel home = new JLabel("Home  /  Batch Summary:");    // breadcrumb
        home.setForeground(Theme.BLUE);                         // blue
        home.setFont(home.getFont().deriveFont(12f));           // size
        navCat.setText("All");                                  // category
        navCat.setOpaque(false);                                // custom paint
        navCat.setForeground(currentAccent.brighter());         // accent text
        navCat.setFont(navCat.getFont().deriveFont(Font.BOLD, 11f)); // bold
        navCat.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10)); // padding
        navCat.setUI(new javax.swing.plaf.basic.BasicLabelUI() { // full pill
            @Override public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();        // graphics
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
                int h = c.getHeight();                          // height
                g2.setColor(currentAccent.darker().darker());   // fill
                g2.fill(new RoundRectangle2D.Float(0, 0, c.getWidth(), h, h, h)); // pill
                g2.setColor(currentAccent.darker());            // border
                g2.setStroke(new BasicStroke(1.2f));            // stroke
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, c.getWidth() - 1, h - 1, h - 1, h - 1)); // border
                g2.dispose();                                   // dispose
                super.paint(g, c);                              // text
            }
        });
        JLabel filtered = new JLabel("Filtered View");          // tag
        filtered.setOpaque(true);                               // pill
        filtered.setBackground(new Color(30, 52, 86));          // dark blue
        filtered.setForeground(Theme.BLUE);                     // text
        filtered.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8)); // padding
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); // left
        left.setOpaque(false);                                  // transparent
        left.add(back); left.add(home); left.add(navCat); left.add(filtered); // add
        top.add(left, BorderLayout.WEST);                       // left
        JPanel filterBar = new JPanel(new BorderLayout(12, 0)); // filter row
        filterBar.setBackground(Theme.CARD);                    // bg
        filterBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1, true), // border
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));    // padding
        pillsBar.setOpaque(false);                              // transparent
        fillPills();                                            // populate
        search.putClientProperty("JTextField.placeholderText", "⌕  Search applications..."); // placeholder
        search.setPreferredSize(new Dimension(200, 28));        // width
        search.setBackground(Theme.TOP);                        // bg
        search.setForeground(Theme.TEXT);                       // text
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { fillSummary(); } // filter
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { fillSummary(); } // filter
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { fillSummary(); } // filter
        });
        navCount.setForeground(Theme.MUTED);                    // muted
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); // right
        right.setOpaque(false);                                 // transparent
        right.add(search); right.add(navCount);                 // add
        filterBar.add(pillsBar, BorderLayout.WEST);             // pills
        filterBar.add(right, BorderLayout.EAST);                // search
        JPanel topWrap = new JPanel(new BorderLayout(0, 8));    // wrap
        topWrap.setOpaque(false);                               // transparent
        topWrap.add(top, BorderLayout.NORTH);                   // top
        topWrap.add(filterBar, BorderLayout.SOUTH);             // filter
        setupSummaryTable();                                    // table
        JScrollPane scroll = new JScrollPane(smTable);          // scroll
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1, true)); // border
        scroll.getViewport().setBackground(Theme.CARD);         // bg
        smFooter.setForeground(Theme.MUTED);                    // muted
        smFooter.setBorder(BorderFactory.createEmptyBorder(4, 0, 2, 0)); // padding
        summaryPage.add(topWrap, BorderLayout.NORTH);           // header
        summaryPage.add(scroll, BorderLayout.CENTER);           // table
        summaryPage.add(smFooter, BorderLayout.SOUTH);          // footer
    }

    void setupSummaryTable() {                                  // configure summary table
        smTable.setRowHeight(36);                               // rows
        smTable.setShowGrid(false);                             // no grid
        smTable.setBackground(Theme.CARD);                      // bg
        smTable.setForeground(Theme.TEXT);                      // text
        smTable.setSelectionBackground(Theme.CARD_HEAD);        // selection
        smTable.getTableHeader().setBackground(Theme.CARD_HEAD); // header bg
        smTable.getTableHeader().setForeground(Theme.MUTED);    // header text
        smTable.getTableHeader().setReorderingAllowed(false);   // no reorder
        smTable.getTableHeader().setPreferredSize(new Dimension(100, 32)); // height
        smTable.getColumnModel().getColumn(0).setPreferredWidth(90);  // timing
        smTable.getColumnModel().getColumn(1).setPreferredWidth(100); // status
        smTable.getColumnModel().getColumn(2).setPreferredWidth(320); // title
        smTable.getColumnModel().getColumn(3).setPreferredWidth(210); // company
        smTable.getColumnModel().getColumn(4).setPreferredWidth(260); // reason
        smTable.getColumnModel().getColumn(5).setPreferredWidth(280); // action
        smTable.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s,
                boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c); // label
                String st = String.valueOf(v);                  // text
                Color col = st.equalsIgnoreCase("Skipped") ? new Color(200, 145, 30)
                    : st.equalsIgnoreCase("Failed") ? Theme.RED
                    : st.equalsIgnoreCase("Success") ? Theme.GREEN : Theme.MUTED; // color
                l.setOpaque(false);                             // transparent
                l.setForeground(col);                           // color
                return l;                                       // return
            }
        });
        smTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s,
                boolean f, int r, int c) {
                JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 4)); // actions
                p.setBackground(Theme.CARD);                    // bg
                p.add(pillBtn("▤ View Log", Theme.CARD_HEAD));    // log
                p.add(pillBtn("↗ Open Link", Theme.CARD_HEAD));   // link
                p.add(pillBtn("▤ Details", Theme.CARD_HEAD));     // details
                return p;                                       // return
            }
        });
        smTable.getColumnModel().getColumn(5).setCellEditor(new JobsCard.ActionEditor()); // dummy
        smTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                int r = smTable.rowAtPoint(e.getPoint());       // row
                if (r < 0) return;                              // ignore
                Rectangle cell = smTable.getCellRect(r, 5, false); // cell
                int x = e.getPoint().x - cell.x;                // relative x
                Result res = summaryRow(r);                     // result
                if (res == null) return;                        // none
                if (x < 90) openLog(res);                       // log
                else if (x < 180) openLink(res);                // link
                else openLog(res);                              // details
            }
        });
    }

    void buildLogPage() {                                       // page 3 log viewer
        logPage.setOpaque(false);                               // transparent
        logPage.setBorder(BorderFactory.createEmptyBorder(0, 60, 0, 60)); // inset
        JPanel head = new JPanel(new BorderLayout(12, 6));      // header
        head.setBackground(Theme.CARD);                         // bg
        head.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1, true), // border
            BorderFactory.createEmptyBorder(10, 14, 10, 14)));  // padding
        JButton back = pillBtn("← Back", Theme.CARD_HEAD);        // back
        back.addActionListener(e -> {                           // back to summary
            pages.show(pageHolder, "summary");                  // switch
            bar.page("Batch Summary");                          // label
            fillPills();                                        // counts
            fillSummary();                                      // table
        });
        JLabel crumb = new JLabel("Home  /  Batch Summary  /  View Log"); // breadcrumb
        crumb.setForeground(Theme.MUTED);                       // muted
        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); // row
        topRow.setOpaque(false);                                // transparent
        topRow.add(back); topRow.add(crumb);                    // add
        logCat.setOpaque(false);                                // custom pill
        logCat.setForeground(Color.WHITE);                      // text
        logCat.setFont(logCat.getFont().deriveFont(Font.BOLD, 11f)); // bold
        logCat.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10)); // padding
        logCat.setUI(new javax.swing.plaf.basic.BasicLabelUI() { // full pill
            @Override public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();        // graphics
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
                int h = c.getHeight();                          // height
                Color base = Outcome.color(logCat.getText());   // color
                g2.setColor(base);                              // fill
                g2.fill(new RoundRectangle2D.Float(0, 0, c.getWidth(), h, h, h)); // pill
                g2.dispose();                                   // dispose
                super.paint(g, c);                              // text
            }
        });
        logTitle.setFont(logTitle.getFont().deriveFont(Font.BOLD, 18f)); // title
        logTitle.setForeground(Theme.TEXT);                     // color
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); // row
        titleRow.setOpaque(false);                              // transparent
        titleRow.add(logCat); titleRow.add(logTitle);           // add
        JPanel left = new JPanel(new BorderLayout(0, 4));        // left
        left.setOpaque(false);                                  // transparent
        left.add(topRow, BorderLayout.NORTH);                   // crumb
        left.add(titleRow, BorderLayout.CENTER);                // title
        JButton open = pillBtn("↗ Open Link", Theme.CARD_HEAD);   // open link
        open.addActionListener(e -> openLink(currentLog));      // open
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0)); // right
        right.setOpaque(false);                                 // transparent
        right.add(open);                                        // add
        head.add(left, BorderLayout.WEST);                       // left
        head.add(right, BorderLayout.EAST);                      // right
        JPanel meta = new JPanel(new GridLayout(2, 1, 0, 4));   // meta card
        meta.setBackground(Theme.CARD);                         // bg
        meta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1, true), // border
            BorderFactory.createEmptyBorder(8, 14, 8, 14)));    // padding
        meta.add(metaRow("COMPANY", logCompany, Theme.TEXT));   // company
        meta.add(metaRow("FAILURE REASON", logReason, Theme.RED)); // reason
        JPanel viewer = new JPanel(new BorderLayout(0, 8));      // viewer
        viewer.setBackground(Theme.CARD);                       // bg
        viewer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1, true), // border
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));    // padding
        JLabel cap = new JLabel("🖼  Captured Browser Screenshot"); // title
        cap.setForeground(Theme.TEXT);                          // color
        cap.setFont(cap.getFont().deriveFont(Font.BOLD, 13f));  // bold
        JButton minus = pillBtn("−", Theme.CARD_HEAD);           // zoom out
        minus.addActionListener(e -> setZoom(zoom - 0.25));     // zoom
        JButton plus = pillBtn("+", Theme.CARD_HEAD);           // zoom in
        plus.addActionListener(e -> setZoom(zoom + 0.25));      // zoom
        JButton fit = pillBtn("⛶ Fit to Screen", Theme.CARD_HEAD); // fit
        fit.addActionListener(e -> setZoom(0.0));               // fit
        logZoomLbl.setForeground(Theme.TEXT);                   // text
        logZoomLbl.setPreferredSize(new Dimension(48, 26));     // width
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0)); // tools
        tools.setOpaque(false);                                 // transparent
        tools.add(minus); tools.add(logZoomLbl); tools.add(plus); tools.add(fit); // add
        JPanel vHead = new JPanel(new BorderLayout());           // head
        vHead.setOpaque(false);                                 // transparent
        vHead.add(cap, BorderLayout.WEST);                      // left
        vHead.add(tools, BorderLayout.EAST);                    // right
        logShot.setForeground(Theme.MUTED);                     // placeholder
        logShotScroll = new JScrollPane(logShot);               // scroll
        logShotScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1, true)); // border
        logShotScroll.getViewport().setBackground(new Color(8, 13, 24)); // viewport
        viewer.add(vHead, BorderLayout.NORTH);                  // head
        viewer.add(logShotScroll, BorderLayout.CENTER);         // shot
        logPage.add(head, BorderLayout.NORTH);                  // header
        JPanel mid = new JPanel(new BorderLayout(0, 10));        // mid
        mid.setOpaque(false);                                   // transparent
        mid.add(meta, BorderLayout.NORTH);                      // meta
        mid.add(viewer, BorderLayout.CENTER);                   // viewer
        logPage.add(mid, BorderLayout.CENTER);                  // center
    }

    static JPanel metaRow(String key, JLabel value, Color valColor) { // key/value row
        JPanel p = new JPanel(new BorderLayout(16, 0));          // row
        p.setOpaque(false);                                     // transparent
        JLabel k = new JLabel(key);                             // key
        k.setForeground(Theme.MUTED);                           // muted
        k.setFont(k.getFont().deriveFont(Font.BOLD, 11f));      // bold
        k.setPreferredSize(new Dimension(130, 20));             // width
        value.setForeground(valColor);                          // color
        value.setFont(value.getFont().deriveFont(12f));         // size
        p.add(k, BorderLayout.WEST);                            // key
        p.add(value, BorderLayout.CENTER);                      // value
        return p;                                               // row
    }

    void setZoom(double z) {                                    // zoom screenshot
        if (currentImg == null) return;                         // none
        if (z <= 0) {                                           // fit
            Dimension vp = logShotScroll.getViewport().getSize(); // viewport
            double sx = vp.width / (double) currentImg.getWidth(); // scale x
            double sy = vp.height / (double) currentImg.getHeight(); // scale y
            zoom = Math.max(0.2, Math.min(sx, sy));             // fit
        } else {
            zoom = Math.max(0.25, Math.min(3.0, z));            // clamp
        }
        int w = (int) (currentImg.getWidth() * zoom);           // width
        int h = (int) (currentImg.getHeight() * zoom);          // height
        logShot.setIcon(new ImageIcon(currentImg.getScaledInstance(w, h, Image.SCALE_SMOOTH))); // icon
        logShot.setText("");                                    // clear
        logShot.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // padding
        logZoomLbl.setText(Math.round(zoom * 100) + "%");       // percent
        logShot.revalidate();                                   // layout
        logShot.repaint();                                      // paint
    }

    void showLog(Result r) {                                    // open log page
        if (r == null) return;                                  // guard
        currentLog = r;                                         // store
        logTitle.setText(r.title);                              // title
        logCat.setText(r.category);                             // status
        logCat.repaint();                                       // repaint
        logCompany.setText(r.company.isEmpty() ? "-" : r.company); // company
        logReason.setText(r.status + (r.reason.isEmpty() ? "" : " — " + r.reason)); // reason
        currentImg = loadImage(r.shot);                         // image
        if (currentImg == null) {
            logShot.setIcon(null);                              // clear
            logShot.setText("No screenshot captured for this item."); // placeholder
            logZoomLbl.setText("--");                           // zoom
        } else {
            setZoom(0.0);                                       // fit
        }
        pages.show(pageHolder, "log");                          // switch
        bar.page("View Log");                                   // label
    }

    static BufferedImage loadImage(String shot) {               // load image
        try {
            if (shot == null || shot.isEmpty()) return null;    // none
            File f = new File(shot);                            // file
            if (!f.exists()) return null;                       // missing
            return javax.imageio.ImageIO.read(f);               // read
        } catch (Exception e) {
            return null;                                        // fail
        }
    }

    void showCategory(String cat) {                             // filtered page
        currentCat = cat;                                       // category
        currentAccent = accentFor(cat);                         // accent
        search.setText("");                                     // clear
        navCat.setText(cat);                                    // label
        navCat.setForeground(currentAccent.brighter());         // color
        navCat.repaint();                                       // repaint
        fillPills();                                            // counts
        fillSummary();                                          // rows
        pages.show(pageHolder, "summary");                      // switch
        bar.page("Batch Summary");                              // label
    }

    static Color accentFor(String cat) {                        // accent lookup
        for (Object[] row : SummaryCard.ROWS) {
            if (row[0].equals(cat)) return (Color) row[2];      // match
        }
        return new Color(100, 116, 139);                        // fallback
    }

    void fillSummary() {                                        // fill summary rows
        smModel.setRowCount(0);                                 // clear
        String q = search.getText() == null ? "" : search.getText().trim().toLowerCase(); // query
        List<Result> list = Store.of(currentCat);               // list
        int shown = 0;                                          // count
        for (int i = list.size() - 1; i >= 0; i--) {
            Result r = list.get(i);                             // newest first
            String hay = (r.title + " " + r.company + " " + r.reason).toLowerCase(); // searchable
            if (!q.isEmpty() && !hay.contains(q)) continue;     // filter
            smModel.addRow(new Object[] {r.timing.isEmpty() ? "00:00:00" : r.timing,
                r.category, r.title, r.company.isEmpty() ? "-" : r.company,
                r.reason.isEmpty() ? "-" : r.reason, ""});       // add
            shown++;                                            // count
        }
        navCount.setText("Showing " + shown + " " + currentCat + " Jobs"); // label
        smFooter.setText("Page 1 of 1  •  " + shown + " records found matching \"" + currentCat + "\""); // footer
    }

    Result summaryRow(int r) {                                  // row to result
        String q = search.getText() == null ? "" : search.getText().trim().toLowerCase(); // query
        List<Result> list = Store.of(currentCat);               // source
        int seen = 0;                                           // index
        for (int i = list.size() - 1; i >= 0; i--) {
            Result res = list.get(i);                           // candidate
            String hay = (res.title + " " + res.company + " " + res.reason).toLowerCase(); // searchable
            if (!q.isEmpty() && !hay.contains(q)) continue;     // filter
            if (seen == r) return res;                          // match
            seen++;                                             // next
        }
        return null;                                            // none
    }

    static void openSummary(String cat) {                       // bridge
        if (INSTANCE != null) SwingUtilities.invokeLater(() -> INSTANCE.showCategory(cat)); // switch
    }

    static void openLog(Result r) {                             // bridge
        if (INSTANCE == null || r == null) return;              // guard
        SwingUtilities.invokeLater(() -> INSTANCE.showLog(r));  // switch
    }

    void openLink(Result r) {                                   // open link
        try {
            String u = Search.url();                            // url
            if (u != null) Desktop.getDesktop().browse(new java.net.URI(u)); // open
        } catch (Exception ignored) { }                         // ignore
    }

    static class RoundMenu extends JMenu {                      // pill menu
        RoundMenu(String text) {
            super(text);                                        // text
            setOpaque(false);                                   // custom
            setForeground(Theme.TEXT);                          // color
            setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12)); // padding
            setFont(getFont().deriveFont(Font.BOLD, 12f));      // bold
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // hand
            setUI(new javax.swing.plaf.basic.BasicMenuUI() {    // custom UI
                @Override protected void paintBackground(Graphics g, JMenuItem m, Color c) {
                    Graphics2D g2 = (Graphics2D) g.create();    // graphics
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
                    boolean active = m.isSelected() || ((JMenu) m).isPopupMenuVisible()
                        || m.getModel().isRollover();           // active
                    if (active) {
                        g2.setColor(new Color(24, 36, 58, 220)); // fill
                        g2.fill(new RoundRectangle2D.Float(1, 1, m.getWidth() - 2, m.getHeight() - 2, 18, 18)); // pill
                        g2.setColor(Theme.BORDER);              // border
                        g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, m.getWidth() - 3, m.getHeight() - 3, 18, 18)); // border
                    }
                    g2.dispose();                               // dispose
                }
            });
        }
    }

    void buildMenus() {
        menuBar.setBackground(Theme.TOP);                       // bg
        menuBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER), // line
            BorderFactory.createEmptyBorder(3, 8, 3, 8)));      // padding
        JMenu file = new RoundMenu("File");                     // File
        file.add(item("📗", "Export Batch Results (CSV)", "Ctrl+E", Theme.GREEN, this::exportCsv)); // export
        file.add(item("📋", "Copy Logs", "Ctrl+C", new Color(220, 165, 70), this::copyLogs)); // copy
        file.addSeparator();                                    // divider
        file.add(item("♻", "Clear Cache", "", new Color(60, 190, 110), () -> {
            Store.reset(); summary.refresh(); jobs.reset();     // clear
        }));
        file.addSeparator();                                    // divider
        file.add(item("⏻", "Exit", "Alt+F4", new Color(235, 90, 90), this::close)); // exit
        JMenu options = new RoundMenu("Options");               // Options
        for (String name : new String[] {"Desktop Alerts", "Dark Theme", "Run at Startup", "Minimize to System Tray"}) {
            JCheckBoxMenuItem c = new JCheckBoxMenuItem(name, name.equals("Dark Theme")); // toggle
            c.setForeground(Theme.TEXT);                        // text
            if (name.equals("Dark Theme")) c.addActionListener(e -> Theme.apply(c.isSelected())); // theme
            options.add(c);                                     // add
        }
        JMenu help = new RoundMenu("Help");                     // Help
        help.add(item("📘", "User Guide", "F1", Theme.BLUE, () -> info("User Guide", "Set keywords, max applies, then Start batch."))); // guide
        help.add(item("⌨", "Keyboard Shortcuts", "Ctrl+K", Theme.MUTED, () -> info("Shortcuts", "Ctrl+C Copy logs • Ctrl+E Export CSV • Alt+F4 Exit"))); // keys
        help.add(item("🐞", "Report a Bug", "", Theme.RED, () -> info("Report a Bug", "Copy logs and share TODO.md."))); // bug
        help.add(item("📦", "Export Diagnostics", "", Theme.AMBER, this::copyLogs)); // diag
        help.add(item("🔄", "Check for Updates", "", Theme.GREEN, () -> new Thread(() -> {
            UpdateChecker.Info result = UpdateChecker.check();   // check
            SwingUtilities.invokeLater(() -> new UpdateDialog(frame, result).setVisible(true)); // dialog
        }).start())); // updates
        help.addSeparator();                                    // divider
        help.add(item("ℹ", "About JobBot Foundit", "", Theme.BLUE, () -> info("About", "JobBot Foundit v1.2.2"))); // about
        menuBar.add(file); menuBar.add(options); menuBar.add(help); // attach
    }

    static JMenuItem item(String icon, String text, String accel, Color iconColor, Runnable action) {
        JMenuItem m = new JMenuItem(text) {                      // item
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();        // graphics
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
                if (isArmed()) {
                    g2.setColor(Theme.CARD_HEAD);               // hover
                    g2.fill(new RoundRectangle2D.Float(4, 2, getWidth() - 8, getHeight() - 4, 14, 14)); // round
                }
                g2.dispose();                                   // dispose
                super.paintComponent(g);                        // text
            }
        };
        m.setOpaque(false);                                     // custom
        m.setForeground(Theme.TEXT);                            // text
        m.setIcon(new ColorIcon(icon, iconColor));              // icon
        m.setIconTextGap(8);                                    // gap
        if (accel != null && !accel.isEmpty()) m.setAccelerator(KeyStroke.getKeyStroke(accel)); // shortcut
        m.addActionListener(e -> action.run());                 // action
        return m;                                               // return
    }

    static class ColorIcon implements Icon {                    // colored icon
        final String glyph;                                     // symbol
        final Color color;                                      // color

        ColorIcon(String glyph, Color color) {
            this.glyph = glyph;                                 // store
            this.color = color;                                 // store
        }

        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();            // graphics
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 45)); // soft bg
            g2.fillRoundRect(x, y, 16, 16, 6, 6);               // round
            g2.setColor(color);                                 // icon color
            g2.setFont(new Font("Segoe UI Symbol", Font.BOLD, 11)); // font
            FontMetrics fm = g2.getFontMetrics();               // metrics
            int tx = x + (16 - fm.stringWidth(glyph)) / 2;      // center x
            int ty = y + (16 + fm.getAscent() - fm.getDescent()) / 2; // center y
            g2.drawString(glyph, tx, ty);                       // glyph
            g2.dispose();                                       // dispose
        }

        @Override public int getIconWidth() { return 16; }      // width
        @Override public int getIconHeight() { return 16; }     // height
    }

    void info(String title, String text) {
        JOptionPane.showMessageDialog(frame, text, title, JOptionPane.INFORMATION_MESSAGE); // dialog
    }

    JPanel footer() {
        JPanel p = new JPanel(new BorderLayout());               // footer
        p.setBackground(Theme.BG);                              // bg
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER), // line
            BorderFactory.createEmptyBorder(4, 4, 0, 4)));      // padding
        for (JLabel l : new JLabel[] {footerLeft, footerMid, footerRight}) {
            l.setForeground(Theme.MUTED);                       // muted
            l.setFont(l.getFont().deriveFont(11f));             // small
        }
        p.add(footerLeft, BorderLayout.WEST);                   // left
        p.add(footerMid, BorderLayout.CENTER);                  // mid
        p.add(footerRight, BorderLayout.EAST);                  // right
        return p;                                               // footer
    }

    void exportCsv() {
        try {
            List<String> lines = new ArrayList<>();             // lines
            lines.add("Timing,Status,Category,Job Title,Company,Reason"); // header
            for (Result r : Store.of("All")) {
                lines.add(String.join(",", q(r.timing), q(r.status), q(r.category),
                    q(r.title), q(r.company), q(r.reason)));    // row
            }
            File f = new File(AppDir.shots().getParentFile(), "batch-results.csv"); // file
            f.getParentFile().mkdirs();                         // dir
            Files.write(f.toPath(), lines, StandardCharsets.UTF_8); // write
            bar.notice.setText("Exported: " + f.getAbsolutePath()); // notice
            JOptionPane.showMessageDialog(frame, "Exported CSV:\n" + f.getAbsolutePath(), // dialog
                "Export Batch Results", JOptionPane.INFORMATION_MESSAGE); // title
        } catch (Exception e) {
            bar.notice.setText("Export failed: " + e.getClass().getSimpleName()); // error
            JOptionPane.showMessageDialog(frame, "Export failed: " + e.getMessage(), // dialog
                "Export Error", JOptionPane.ERROR_MESSAGE);     // title
        }
    }

    static String q(String s) {
        return "\"" + String.valueOf(s).replace("\"", "\"\"") + "\""; // quote
    }

    void begin() {
        if (running) return;                                    // guard
        String err = bar.take();                                // settings
        if (err != null) { bar.notice.setText(err); return; }   // error
        running = true;                                         // running
        t0 = System.currentTimeMillis();                        // timer
        bar.notice.setText(" ");                                // clear
        bar.running(true);                                      // buttons
        bar.driver("Active", Theme.GREEN);                      // driver
        banner.startBatch(Settings.cap);                        // start banner
        footerLeft.setText("System Status: Running  |  Browser: " + Settings.browser); // footer
        Store.reset();                                          // reset
        jobs.reset();                                           // reset
        summary.refresh();                                      // counts
        LogTap.clear();                                         // logs
        tick.start();                                           // timer
        pages.show(pageHolder, "home");                         // home
        bar.page("Home");                                       // label
        new Thread(() -> {                                      // thread
            try {
                Runner.batch(null);                             // run
                Beep.done();                                    // beep
            } finally {
                SwingUtilities.invokeLater(this::ended);        // finish
            }
        }, "batch").start();                                    // start
    }

    void pause() {
        boolean p = !Control.paused();                          // toggle
        Control.pause(p);                                       // apply
        bar.pause.setText(p ? "▶ Resume batch" : "❚❚ Pause batch"); // label
        bar.driver(p ? "Paused" : "Active", p ? Theme.AMBER : Theme.GREEN); // driver
        banner.setPaused(p);                                    // banner state
        footerLeft.setText("System Status: " + (p ? "Paused" : "Running") + "  |  Browser: " + Settings.browser); // footer
        if (p) jobs.currentText.setText("Current Application: Pausing before next item..."); // hint
    }

    void halt() {
        Control.requestStop();                                  // stop
        bar.stop.setEnabled(false);                             // lock
        bar.pause.setEnabled(false);                            // lock
        bar.driver("Stopping", Theme.AMBER);                    // driver
        banner.setStopped();                                    // stopped state
        jobs.currentText.setText("Current Application: Stopping after current item..."); // hint
    }

    void ended() {
        running = false;                                        // not running
        tick.stop();                                            // timer off
        bar.running(false);                                     // buttons
        bar.driver("Idle", Theme.GREEN);                        // idle
        if (Control.stopped()) {
            banner.setStopped();                                // stopped
        } else {
            banner.setCompleted();                              // completed
        }
        footerLeft.setText("System Status: Ready  |  Browser: " + Settings.browser); // footer
        summary.refresh();                                      // counts
        metrics();                                              // metrics
    }

    void copyLogs() {
        String t = LogTap.clean();                              // logs
        Toolkit.getDefaultToolkit().getSystemClipboard()
            .setContents(new StringSelection(t), null);         // copy
        bar.notice.setText("Copied " + t.length() + " characters."); // notice
    }

    void close() {
        if (running) { bar.notice.setText("Stop the batch first."); return; } // guard
        frame.dispose();                                        // dispose
        System.exit(0);                                         // exit
    }

    void metrics() {
        long s = t0 == 0 ? 0 : Math.max(1, (System.currentTimeMillis() - t0) / 1000); // seconds
        bar.metrics(fmt(s), "--:--");                           // update
    }

    static String fmt(long s) { return String.format("%02d:%02d", s / 60, s % 60); } // mm:ss

    void show() { frame.setVisible(true); }                     // show
}