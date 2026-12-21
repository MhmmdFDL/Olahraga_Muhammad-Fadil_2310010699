package frame;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

/** Warna, font, dan komponen kustom agar tampilan konsisten. */
public class Tema {

    public static final Color BG = new Color(0xF3F4F6);
    public static final Color SIDEBAR = new Color(0x111827);
    public static final Color SIDEBAR_HOVER = new Color(0x1F2937);
    public static final Color AKSEN = new Color(0xF97316);
    public static final Color TEKS = new Color(0x111827);
    public static final Color TEKS_REDUP = new Color(0x6B7280);
    public static final Color GARIS = new Color(0xE5E7EB);
    public static final Color BIRU = new Color(0x2563EB);
    public static final Color MERAH = new Color(0xDC2626);
    public static final Color ABU = new Color(0x6B7280);
    public static final Color BARIS_GANJIL = new Color(0xF9FAFB);
    public static final Color PILIH = new Color(0xFFEDD5);

    public static final Font FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_KECIL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_JUDUL = new Font("Segoe UI", Font.BOLD, 22);

    public static void pasang() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) { }
        for (String k : new String[]{"Label.font", "Button.font", "TextField.font", "Table.font",
            "TableHeader.font", "OptionPane.messageFont", "OptionPane.buttonFont", "ComboBox.font"}) {
            UIManager.put(k, FONT);
        }
    }

    // ---------- Border ----------
    static class BorderBulat extends AbstractBorder {
        private final Color warna;
        private final int radius;
        BorderBulat(Color warna, int radius) { this.warna = warna; this.radius = radius; }
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(warna);
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }
        @Override
        public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }
    }

    static Border isian(Color warna) {
        return new CompoundBorder(new BorderBulat(warna, 10), new EmptyBorder(7, 11, 7, 11));
    }

    // ---------- Field input ----------
    public static JTextField field(final String hint) {
        JTextField f = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (hint != null && getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(new Color(0x9CA3AF));
                    g2.setFont(getFont());
                    Insets in = getInsets();
                    g2.drawString(hint, in.left, (getHeight() + g2.getFontMetrics().getAscent()
                            - g2.getFontMetrics().getDescent()) / 2);
                    g2.dispose();
                }
            }
        };
        f.setFont(FONT);
        f.setForeground(TEKS);
        f.setBorder(isian(GARIS));
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) { f.setBorder(isian(AKSEN)); }
            @Override public void focusLost(java.awt.event.FocusEvent e) { f.setBorder(isian(GARIS)); }
        });
        return f;
    }

    public static JLabel label(String teks, boolean wajib) {
        String t = wajib ? "<html>" + teks + " <font color='#DC2626'>*</font></html>" : teks;
        JLabel l = new JLabel(t);
        l.setFont(FONT_KECIL);
        l.setForeground(TEKS_REDUP);
        return l;
    }

    // ---------- Tombol ----------
    public static class Tombol extends JButton {
        private final Color warna;
        public Tombol(String teks, Color warna) {
            super(teks);
            this.warna = warna;
            setFont(FONT_BOLD);
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 20, 9, 20));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = getModel().isPressed() ? warna.darker().darker()
                    : getModel().isRollover() ? warna.darker() : warna;
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ---------- Kartu putih membulat ----------
    public static class Kartu extends JPanel {
        public Kartu(LayoutManager lm) {
            super(lm);
            setOpaque(false);
            setBorder(new EmptyBorder(18, 20, 18, 20));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.setColor(GARIS);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ---------- Tabel ----------
    public static void tabel(JTable t) {
        t.setFont(FONT);
        t.setRowHeight(34);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(GARIS);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(PILIH);
        t.setSelectionForeground(TEKS);
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 38));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            {
                setOpaque(true);
            }
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tb, v, false, false, r, c);
                setBackground(SIDEBAR);
                setForeground(Color.WHITE);
                setFont(FONT_BOLD);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return this;
            }
        });

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tb, v == null ? "-" : v, sel, false, r, c);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setForeground(v == null ? new Color(0x9CA3AF) : TEKS);
                if (!sel) setBackground(r % 2 == 0 ? Color.WHITE : BARIS_GANJIL);
                return this;
            }
        });
    }

    /** Sesuaikan lebar kolom dengan isinya. */
    public static void lebarKolom(JTable t) {
        for (int c = 0; c < t.getColumnCount(); c++) {
            TableColumn col = t.getColumnModel().getColumn(c);
            int w = t.getTableHeader().getDefaultRenderer()
                    .getTableCellRendererComponent(t, col.getHeaderValue(), false, false, -1, c).getPreferredSize().width;
            for (int r = 0; r < Math.min(t.getRowCount(), 100); r++) {
                w = Math.max(w, t.prepareRenderer(t.getCellRenderer(r, c), r, c).getPreferredSize().width);
            }
            col.setPreferredWidth(Math.max(70, Math.min(280, w + 16)));
        }
    }
}
