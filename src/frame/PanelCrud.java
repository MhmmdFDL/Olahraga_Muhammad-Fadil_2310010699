package frame;

import crud.logicCrud;
import java.awt.*;
import java.util.UUID;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/** Satu panel CRUD (form + tabel) untuk satu tabel database. */
public class PanelCrud extends JPanel {

    private final logicCrud db;
    private final String tabel;
    private final String[] kolom, label;
    private final boolean[] wajib;
    private final JTextField[] txt;
    private final JTextField txtCari = Tema.field("Cari data...");
    private final JLabel lblStatus = new JLabel(" ");
    private final JTable grid = new JTable() {
        // lebar tabel mengikuti panel bila kolom sedikit, scroll horizontal bila kolom banyak
        @Override
        public boolean getScrollableTracksViewportWidth() {
            return getPreferredSize().width < getParent().getWidth();
        }
    };
    private String idTerpilih = null;

    /** cfg: {{namaKolom, label, "*" jika wajib}, ...} */
    public PanelCrud(logicCrud db, String tabel, String[][] cfg) {
        this.db = db;
        this.tabel = tabel;
        int n = cfg.length;
        kolom = new String[n]; label = new String[n]; wajib = new boolean[n]; txt = new JTextField[n];
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        // ----- Kartu form -----
        JPanel grd = new JPanel(new GridLayout(0, n > 8 ? 4 : 3, 16, 12));
        grd.setOpaque(false);
        for (int i = 0; i < n; i++) {
            kolom[i] = cfg[i][0];
            label[i] = cfg[i][1];
            wajib[i] = cfg[i][2].equals("*");
            txt[i] = Tema.field(null);
            JPanel sel = new JPanel(new BorderLayout(0, 4));
            sel.setOpaque(false);
            sel.add(Tema.label(label[i], wajib[i]), BorderLayout.NORTH);
            sel.add(txt[i], BorderLayout.CENTER);
            grd.add(sel);
        }

        JButton btnSimpan = new Tema.Tombol("Simpan", Tema.AKSEN);
        JButton btnUbah = new Tema.Tombol("Ubah", Tema.BIRU);
        JButton btnHapus = new Tema.Tombol("Hapus", Tema.MERAH);
        JButton btnBersih = new Tema.Tombol("Bersihkan", Tema.ABU);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tombol.setOpaque(false);
        tombol.setBorder(new EmptyBorder(14, 0, 0, 0));
        tombol.add(btnSimpan); tombol.add(btnUbah); tombol.add(btnHapus); tombol.add(btnBersih);

        JLabel jdlForm = new JLabel("Form Data");
        jdlForm.setFont(new Font("Segoe UI", Font.BOLD, 15));
        jdlForm.setForeground(Tema.TEKS);
        jdlForm.setBorder(new EmptyBorder(0, 0, 12, 0));

        Tema.Kartu kartuForm = new Tema.Kartu(new BorderLayout());
        kartuForm.add(jdlForm, BorderLayout.NORTH);
        kartuForm.add(grd, BorderLayout.CENTER);
        kartuForm.add(tombol, BorderLayout.SOUTH);
        add(kartuForm, BorderLayout.NORTH);

        // ----- Kartu tabel -----
        JLabel jdlTabel = new JLabel("Daftar Data");
        jdlTabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        jdlTabel.setForeground(Tema.TEKS);
        txtCari.setPreferredSize(new Dimension(260, 36));
        JPanel barAtas = new JPanel(new BorderLayout());
        barAtas.setOpaque(false);
        barAtas.setBorder(new EmptyBorder(0, 0, 12, 0));
        barAtas.add(jdlTabel, BorderLayout.WEST);
        barAtas.add(txtCari, BorderLayout.EAST);

        Tema.tabel(grid);
        JScrollPane sp = new JScrollPane(grid);
        sp.setBorder(new LineBorder(Tema.GARIS));
        sp.getViewport().setBackground(Color.WHITE);

        lblStatus.setFont(Tema.FONT_KECIL);
        lblStatus.setForeground(Tema.TEKS_REDUP);
        lblStatus.setBorder(new EmptyBorder(10, 2, 0, 0));

        Tema.Kartu kartuTabel = new Tema.Kartu(new BorderLayout());
        kartuTabel.add(barAtas, BorderLayout.NORTH);
        kartuTabel.add(sp, BorderLayout.CENTER);
        kartuTabel.add(lblStatus, BorderLayout.SOUTH);
        add(kartuTabel, BorderLayout.CENTER);

        // ----- Aksi -----
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());

        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { cari(); }
            public void removeUpdate(DocumentEvent e) { cari(); }
            public void changedUpdate(DocumentEvent e) { cari(); }
        });

        grid.getSelectionModel().addListSelectionListener(e -> {
            int r = grid.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0) {
                int m = grid.convertRowIndexToModel(r);
                idTerpilih = String.valueOf(grid.getModel().getValueAt(m, 0));
                for (int i = 0; i < txt.length; i++) {
                    Object v = grid.getModel().getValueAt(m, i + 1);
                    txt[i].setText(v == null ? "" : v.toString());
                }
            }
        });
        tampil();
    }

    private void tampil() {
        DefaultTableModel model = db.tampil(tabel, kolom, label);
        grid.setModel(model);
        grid.setRowSorter(new TableRowSorter<>(model));
        Tema.lebarKolom(grid);
        cari();
    }

    @SuppressWarnings("unchecked")
    private void cari() {
        TableRowSorter<DefaultTableModel> s = (TableRowSorter<DefaultTableModel>) grid.getRowSorter();
        if (s == null) return;
        String q = txtCari.getText().trim();
        s.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(q)));
        lblStatus.setText("Menampilkan " + grid.getRowCount() + " dari " + grid.getModel().getRowCount() + " data");
    }

    private void bersihkan() {
        for (JTextField t : txt) t.setText("");
        idTerpilih = null;
        grid.clearSelection();
    }

    private boolean valid() {
        for (int i = 0; i < txt.length; i++) {
            if (wajib[i] && txt[i].getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, label[i] + " harus diisi");
                txt[i].requestFocus();
                return false;
            }
        }
        return true;
    }

    private String[] nilai() {
        String[] v = new String[txt.length];
        for (int i = 0; i < v.length; i++) {
            v[i] = txt[i].getText().trim();
            // password: simpan sebagai hash SHA-256 bila belum berupa hash
            if (kolom[i].equals("password_hash") && !v[i].matches("[0-9a-f]{64}")) v[i] = logicCrud.hash(v[i]);
            // token QR member dibuat otomatis bila kosong
            if (kolom[i].equals("qr_token") && v[i].isEmpty()) v[i] = UUID.randomUUID().toString();
        }
        return v;
    }

    private void simpan() {
        if (!valid()) return;
        if (db.simpan(tabel, kolom, nilai())) { tampil(); bersihkan(); }
    }

    private void ubah() {
        if (idTerpilih == null) { JOptionPane.showMessageDialog(this, "Pilih data di tabel dulu"); return; }
        if (!valid()) return;
        if (db.ubah(tabel, idTerpilih, kolom, nilai())) { tampil(); bersihkan(); }
    }

    private void hapus() {
        if (idTerpilih == null) { JOptionPane.showMessageDialog(this, "Pilih data di tabel dulu"); return; }
        int ok = JOptionPane.showConfirmDialog(this, "Hapus data ID " + idTerpilih + "?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION && db.hapus(tabel, idTerpilih)) { tampil(); bersihkan(); }
    }
}
