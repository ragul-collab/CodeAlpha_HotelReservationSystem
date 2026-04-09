package com.hotel.util;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.*;

public class UIHelper {

    // ── Styled button ──
    public static JButton makeButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getModel().isRollover() ? bg.brighter() : bg;
                if (getModel().isPressed()) c = bg.darker();
                g2.setColor(c);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(Theme.FONT_HEADING);
        btn.setForeground(fg);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 22, 10, 22));
        return btn;
    }

    public static JButton makeIconButton(String text, Color bg) {
        return makeButton(text, bg, Color.WHITE);
    }

    // ── Styled text field ──
    public static JTextField makeField(String placeholder) {
        JTextField f = new JTextField(placeholder) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_INPUT);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        f.setFont(Theme.FONT_BODY);
        f.setForeground(Theme.TEXT_PRIMARY);
        f.setCaretColor(Theme.GOLD);
        f.setOpaque(false);
        f.setBorder(new CompoundBorder(
            new LineBorder(Theme.BORDER_LIGHT, 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        return f;
    }

    // ── Styled label ──
    public static JLabel makeLabel(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    // ── Stat card ──
    public static JPanel makeStatCard(String value, String label, Color accent) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 30));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 80));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth()-1, getHeight()-1, 16, 16));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valLbl.setForeground(accent);
        valLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nameLbl = new JLabel(label);
        nameLbl.setFont(Theme.FONT_LABEL);
        nameLbl.setForeground(Theme.TEXT_SECONDARY);
        nameLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(valLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(nameLbl);
        return card;
    }

    // ── Styled table ──
    public static JTable makeTable(String[] columns) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                c.setBackground(row % 2 == 0 ? Theme.BG_CARD : Theme.BG_TABLE_ALT);
                c.setForeground(Theme.TEXT_PRIMARY);
                if (isRowSelected(row)) c.setBackground(new Color(Theme.GOLD.getRed(), Theme.GOLD.getGreen(), Theme.GOLD.getBlue(), 40));
                return c;
            }
        };
        table.setBackground(Theme.BG_CARD);
        table.setForeground(Theme.TEXT_PRIMARY);
        table.setFont(Theme.FONT_BODY);
        table.setRowHeight(42);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 2));
        table.setSelectionBackground(new Color(Theme.GOLD.getRed(), Theme.GOLD.getGreen(), Theme.GOLD.getBlue(), 50));
        table.setSelectionForeground(Theme.TEXT_PRIMARY);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(Theme.BG_HEADER);
        header.setForeground(Theme.GOLD);
        header.setFont(Theme.FONT_LABEL);
        header.setBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER_GOLD));
        header.setReorderingAllowed(false);
        ((DefaultTableCellRenderer)header.getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);

        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer();
        leftRenderer.setHorizontalAlignment(JLabel.LEFT);
        leftRenderer.setBorder(new EmptyBorder(0, 14, 0, 14));
        for (int i = 0; i < columns.length; i++) table.getColumnModel().getColumn(i).setCellRenderer(leftRenderer);

        return table;
    }

    // ── Section header ──
    public static JPanel makeSectionHeader(String title, String sub) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 20, 0));
        JLabel t = makeLabel(title, Theme.FONT_TITLE, Theme.TEXT_PRIMARY);
        JLabel s = makeLabel(sub, Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
        p.add(t, BorderLayout.NORTH);
        p.add(s, BorderLayout.CENTER);
        return p;
    }

    // ── Combo box styled ──
    public static JComboBox<String> makeCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(Theme.FONT_BODY);
        cb.setBackground(Theme.BG_INPUT);
        cb.setForeground(Theme.TEXT_PRIMARY);
        cb.setBorder(new LineBorder(Theme.BORDER_LIGHT, 1, true));
        cb.setFocusable(false);
        return cb;
    }

    // ── Spinner styled ──
    public static JSpinner makeSpinner(int min, int max, int val) {
        JSpinner sp = new JSpinner(new SpinnerNumberModel(val, min, max, 1));
        sp.setFont(Theme.FONT_BODY);
        sp.setBackground(Theme.BG_INPUT);
        sp.setForeground(Theme.TEXT_PRIMARY);
        ((JSpinner.DefaultEditor) sp.getEditor()).getTextField().setBackground(Theme.BG_INPUT);
        ((JSpinner.DefaultEditor) sp.getEditor()).getTextField().setForeground(Theme.TEXT_PRIMARY);
        ((JSpinner.DefaultEditor) sp.getEditor()).getTextField().setCaretColor(Theme.GOLD);
        sp.setBorder(new LineBorder(Theme.BORDER_LIGHT, 1, true));
        return sp;
    }

    // ── Divider ──
    public static JSeparator makeDivider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.BORDER);
        sep.setBackground(Theme.BORDER);
        return sep;
    }

    public static JScrollPane makeScrollPane(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBackground(Theme.BG_CARD);
        sp.getViewport().setBackground(Theme.BG_CARD);
        sp.setBorder(new LineBorder(Theme.BORDER, 1, true));
        sp.getVerticalScrollBar().setUnitIncrement(12);
        return sp;
    }
}
