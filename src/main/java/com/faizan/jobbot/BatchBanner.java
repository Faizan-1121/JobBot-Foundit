package com.faizan.jobbot;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class BatchBanner extends JPanel {
    enum State { IDLE, IN_PROGRESS, PAUSED, STOPPED, COMPLETED }     // batch states

    State state = State.IDLE;                                        // current state
    int processed = 0;                                               // completed count
    int total = 15;                                                  // total cap
    String jobTitle = "";                                            // current title
    String company = "";                                             // current company
    int percent = 0;                                                 // 0..100
    String remaining = "--:--";                                      // est remaining

    final JLabel statusLbl = new JLabel("Batch Idle");              // left pill text
    final JLabel detailLbl = new JLabel("No active batch running."); // bottom detail
    final JLabel pctLbl = new JLabel("0% Complete");                 // right text
    final JPanel statusPill = new JPanel(new FlowLayout(FlowLayout.CENTER, 7, 3)) { // status badge
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();                 // graphics
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
            int h = getHeight();                                     // height
            Color[] c = stateColors();                               // fill + border
            g2.setColor(c[0]);                                       // fill
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), h, h, h)); // pill
            g2.setColor(c[1]);                                       // border
            g2.setStroke(new BasicStroke(1.3f));                     // stroke
            g2.draw(new RoundRectangle2D.Float(0.6f, 0.6f, getWidth() - 1.2f, h - 1.2f, h - 1.2f, h - 1.2f)); // border
            g2.dispose();                                            // dispose
        }
    };
    final JPanel progressTrack = new JPanel() {                      // progress bar
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();                 // graphics
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
            int w = getWidth(), h = getHeight();                     // size
            g2.setColor(new Color(22, 33, 54));                      // track bg
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));   // track pill
            g2.setColor(new Color(40, 56, 86));                      // track border
            g2.setStroke(new BasicStroke(1f));                       // stroke
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, h - 1, h - 1)); // border
            int fillW = Math.max(h, (int) Math.round(w * (percent / 100.0))); // bar width
            if (percent > 0) {
                Color c1, c2;
                if (state == State.COMPLETED) { c1 = new Color(34, 197, 94); c2 = new Color(74, 222, 128); } // green
                else if (state == State.PAUSED) { c1 = new Color(245, 158, 11); c2 = new Color(253, 224, 71); } // amber
                else if (state == State.STOPPED) { c1 = new Color(239, 68, 68); c2 = new Color(248, 113, 113); } // red
                else { c1 = new Color(14, 165, 233); c2 = new Color(56, 189, 248); } // cyan
                GradientPaint gp = new GradientPaint(0, 0, c1, fillW, 0, c2); // gradient
                g2.setPaint(gp);                                     // paint
                g2.fill(new RoundRectangle2D.Float(0, 0, Math.min(fillW, w), h, h, h)); // bar fill
            }
            g2.dispose();                                            // dispose
        }
    };
    final JLabel dotLbl = new JLabel("●");                           // dot

    BatchBanner() {
        setOpaque(false);                                            // transparent container
        setLayout(new BorderLayout());                               // layout
        setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));      // tight outer margin
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));        // compact height
        setPreferredSize(new Dimension(100, 54));                    // preferred height

        JPanel card = new JPanel(new BorderLayout(12, 0)) {          // rounded banner card
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();             // graphics
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth
                g2.setColor(new Color(17, 26, 44));                  // card bg
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12)); // round
                g2.setColor(new Color(40, 56, 86));                  // card border
                g2.setStroke(new BasicStroke(1.2f));                 // stroke
                g2.draw(new RoundRectangle2D.Float(0.6f, 0.6f, getWidth() - 1.2f, getHeight() - 1.2f, 12, 12)); // border
                g2.dispose();                                        // dispose
            }
        };
        card.setOpaque(false);                                       // custom paint
        card.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 14)); // compact inner padding

        // Left status pill
        statusPill.setOpaque(false);                                 // custom paint
        dotLbl.setForeground(new Color(56, 189, 248));               // dot color
        dotLbl.setFont(dotLbl.getFont().deriveFont(9f));             // small
        statusLbl.setForeground(new Color(125, 211, 252));           // text color
        statusLbl.setFont(statusLbl.getFont().deriveFont(Font.BOLD, 11.5f)); // bold
        statusPill.add(dotLbl); statusPill.add(statusLbl);           // add
        JPanel leftWrap = new JPanel(new GridBagLayout());           // center vertically
        leftWrap.setOpaque(false);                                   // transparent
        leftWrap.add(statusPill);                                    // add pill
        card.add(leftWrap, BorderLayout.WEST);                       // left

        // Center: progress bar + detail text
        JPanel mid = new JPanel(new BorderLayout(0, 3));              // tight stack
        mid.setOpaque(false);                                        // transparent
        progressTrack.setOpaque(false);                              // custom paint
        progressTrack.setPreferredSize(new Dimension(100, 8));       // slim bar
        detailLbl.setForeground(new Color(148, 163, 184));           // muted text
        detailLbl.setFont(detailLbl.getFont().deriveFont(12f));      // readable
        mid.add(progressTrack, BorderLayout.NORTH);                  // bar
        mid.add(detailLbl, BorderLayout.SOUTH);                      // detail
        card.add(mid, BorderLayout.CENTER);                          // center

        // Right: percent + remaining
        JPanel rightWrap = new JPanel(new GridBagLayout());          // vertical center
        rightWrap.setOpaque(false);                                  // transparent
        pctLbl.setForeground(new Color(226, 232, 240));              // bright text
        pctLbl.setFont(pctLbl.getFont().deriveFont(Font.BOLD, 12f)); // bold
        rightWrap.add(pctLbl);                                       // add
        card.add(rightWrap, BorderLayout.EAST);                      // right

        add(card, BorderLayout.CENTER);                              // root
        updateState(State.IDLE);                                     // initial
    }

    Color[] stateColors() {                                          // fill + border per state
        switch (state) {
            case IN_PROGRESS: return new Color[]{ new Color(12, 48, 66), new Color(45, 185, 225) }; // cyan
            case PAUSED:      return new Color[]{ new Color(56, 38, 12), new Color(220, 150, 40) }; // amber
            case STOPPED:     return new Color[]{ new Color(56, 16, 20), new Color(220, 65, 65) }; // red
            case COMPLETED:   return new Color[]{ new Color(14, 52, 34), new Color(52, 190, 115) }; // green
            default:          return new Color[]{ new Color(26, 36, 54), new Color(70, 88, 118) }; // idle slate
        }
    }

    void updateState(State s) {                                      // set state + colors
        this.state = s;                                              // store
        Color[] c = stateColors();                                   // colors
        dotLbl.setForeground(c[1].brighter());                       // dot
        statusLbl.setForeground(c[1].brighter());                    // text
        switch (s) {
            case IN_PROGRESS: statusLbl.setText("Batch In Progress"); break; // running
            case PAUSED:      statusLbl.setText("Batch Paused"); break; // paused
            case STOPPED:     statusLbl.setText("Batch Stopped"); break; // stopped
            case COMPLETED:   statusLbl.setText("Batch Completed"); break; // done
            default:          statusLbl.setText("Batch Idle"); break; // idle
        }
        statusPill.revalidate();                                     // relayout
        statusPill.repaint();                                        // repaint
        progressTrack.repaint();                                     // repaint bar
    }

    void startBatch(int totalCap) {                                  // called on Start
        this.total = Math.max(1, totalCap);                          // total
        this.processed = 0;                                          // reset
        this.percent = 0;                                            // 0%
        this.remaining = "--:--";                                    // unknown
        this.jobTitle = "";                                          // clear
        this.company = "";                                           // clear
        detailLbl.setText("Processing: 0 / " + total + " applications • Preparing..."); // text
        pctLbl.setText("0% Complete");                               // right
        updateState(State.IN_PROGRESS);                              // state
    }

    void setJob(String title, String company, int processedCount, int totalCap) { // per-job update
        this.jobTitle = title == null ? "" : title;                  // store
        this.company = company == null ? "" : company;               // store
        this.processed = processedCount;                             // count
        this.total = Math.max(1, totalCap);                          // cap
        this.percent = Math.min(100, (int) Math.round((processed * 100.0) / total)); // percent
        String target = (jobTitle.isEmpty() ? "-" : jobTitle) + (company.isEmpty() ? "" : " at " + company); // target
        detailLbl.setText("Processing: " + processed + " / " + total + " applications • Applying to: " + target); // detail
        pctLbl.setText(percent + "% Complete" + (remaining != null && !remaining.equals("--:--") ? " • " + remaining : "")); // right
        updateState(state == State.PAUSED ? State.PAUSED : State.IN_PROGRESS); // keep paused if paused
    }

    void setPaused(boolean paused) {                                 // pause toggle
        if (state == State.STOPPED || state == State.COMPLETED || state == State.IDLE) return; // ignore
        updateState(paused ? State.PAUSED : State.IN_PROGRESS);      // switch
    }

    void setStopped() {                                              // stop clicked/finished
        updateState(State.STOPPED);                                  // red
    }

    void setCompleted() {                                            // finished normally
        this.percent = 100;                                          // 100%
        pctLbl.setText("100% Complete");                             // right
        detailLbl.setText("Processing: " + processed + " / " + total + " applications • Batch finished"); // detail
        updateState(State.COMPLETED);                                // green
    }

    void setIdle() {                                                 // reset to idle
        this.processed = 0;                                          // 0
        this.percent = 0;                                            // 0%
        this.remaining = "--:--";                                    // clear
        detailLbl.setText("No active batch running.");               // message
        pctLbl.setText("0% Complete");                               // right
        updateState(State.IDLE);                                     // slate
    }

    void setRemaining(String rem) {                                  // update remaining text
        this.remaining = rem == null ? "--:--" : rem;                // store
        if (state == State.IN_PROGRESS || state == State.PAUSED) {   // update right label
            pctLbl.setText(percent + "% Complete" + (remaining.equals("--:--") ? "" : " • " + remaining)); // right
        }
    }
}