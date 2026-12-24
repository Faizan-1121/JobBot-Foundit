package com.faizan.jobbot;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class CategoryDialog extends JDialog {
    CategoryDialog(Window owner, String cat) {
        super(owner, cat, Dialog.ModalityType.APPLICATION_MODAL);
        List<Result> items = Store.of(cat);
        DefaultListModel<Result> m = new DefaultListModel<>();
        items.forEach(m::addElement);
        JList<Result> list = new JList<>(m);
        list.setFont(list.getFont().deriveFont(14f));
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int i = list.locationToIndex(e.getPoint());
                if (i >= 0 && list.getCellBounds(i, i).contains(e.getPoint())) {
                    new ItemDialog(CategoryDialog.this, m.get(i)).setVisible(true);
                }
            }
        });
        JButton back = new JButton("Close");
        back.addActionListener(e -> dispose());
        setLayout(new BorderLayout(6, 6));
        add(new JLabel("  " + cat + ": " + items.size() + " (click one to open)"),
            BorderLayout.NORTH);
        add(new JScrollPane(list), BorderLayout.CENTER);
        add(back, BorderLayout.SOUTH);
        setSize(780, 480);
        setLocationRelativeTo(owner);
    }
}