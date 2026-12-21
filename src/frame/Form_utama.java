package frame;

import crud.logicCrud;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

public class Form_utama extends JFrame {

    static { Tema.pasang(); } // tema dipasang sebelum komponen dibuat

    private logicCrud db = new logicCrud();

    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final JPanel sidebar = new JPanel();
    private final JLabel judul = new JLabel(" ");
    private final JLabel subjudul = new JLabel(" ");
    private final List<Nav> daftarNav = new ArrayList<>();

    /** Tombol menu di sidebar. */
    private static class Nav extends JButton {
        boolean aktif;
        Nav(String teks) {
            super(teks);
            setHorizontalAlignment(LEFT);
            setFont(Tema.FONT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setBorder(new EmptyBorder(12, 26, 12, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        }
        @Override
        protected void paintComponent(Graphics g) {
            if (aktif) {
                g.setColor(Tema.SIDEBAR_HOVER);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Tema.AKSEN);
                g.fillRect(0, 0, 4, getHeight());
            } else if (getModel().isRollover()) {
                g.setColor(new Color(0x1B2433));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
            setForeground(aktif ? Color.WHITE : new Color(0x9CA3AF));
            setFont(aktif ? Tema.FONT_BOLD : Tema.FONT);
            super.paintComponent(g);
        }
    }

    public Form_utama() {
        setTitle("HeyFit Fitness - Manajemen Data");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ----- Sidebar -----
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Tema.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(236, 0));

        JLabel brand = new JLabel("<html><span style='font-size:24px;color:white'><b>Hey</b></span>"
                + "<span style='font-size:24px;color:#F97316'><b>Fit</b></span><br>"
                + "<span style='font-size:10px;color:#9CA3AF'>FITNESS PONTIANAK</span></html>");
        brand.setBorder(new EmptyBorder(26, 26, 22, 10));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(brand);

        JLabel menu = new JLabel("MENU");
        menu.setFont(new Font("Segoe UI", Font.BOLD, 11));
        menu.setForeground(new Color(0x6B7280));
        menu.setBorder(new EmptyBorder(0, 26, 8, 10));
        menu.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(menu);

        // ----- Halaman (satu per tabel) -----
        tambah("Pengguna", "Data Pengguna", "Kelola akun admin dan member", "users", new String[][]{
            {"nama", "Nama", "*"}, {"email", "Email", "*"}, {"password_hash", "Password", "*"},
            {"role", "Role (admin/member)", "*"}, {"qr_token", "Token QR (otomatis)", ""}});

        tambah("Instruktur", "Data Instruktur", "Kelola instruktur kelas", "instructors", new String[][]{
            {"nama", "Nama", "*"}, {"spesialisasi", "Spesialisasi", ""},
            {"bio", "Bio", ""}, {"aktif", "Aktif (1/0)", ""}});

        tambah("Kelas", "Data Kelas", "Jadwal, kuota, dan harga kelas", "classes", new String[][]{
            {"nama", "Nama", "*"}, {"kategori", "Kategori", ""}, {"instructor_id", "ID Instruktur", "*"},
            {"jadwal", "Jadwal (yyyy-MM-dd HH:mm:ss)", "*"}, {"durasi_menit", "Durasi (menit)", "*"},
            {"kuota", "Kuota", "*"}, {"intensitas", "Intensitas", ""}, {"harga", "Harga", "*"},
            {"masa_berlaku_hari", "Masa Berlaku (hari)", ""}, {"aktif", "Aktif (1/0)", ""}});

        tambah("Membership", "Data Membership", "Paket dan masa aktif member", "memberships", new String[][]{
            {"user_id", "ID User", "*"}, {"paket", "Paket", "*"}, {"mulai", "Mulai (yyyy-MM-dd)", "*"},
            {"berakhir", "Berakhir (yyyy-MM-dd)", "*"}, {"status", "Status", "*"}});

        tambah("Booking", "Data Booking", "Pemesanan kelas oleh member", "bookings", new String[][]{
            {"class_id", "ID Kelas", "*"}, {"user_id", "ID User", "*"},
            {"berlaku_sampai", "Berlaku Sampai", ""}});

        tambah("Pembayaran", "Data Pembayaran", "Verifikasi pembayaran kelas dan membership", "payments", new String[][]{
            {"user_id", "ID User", "*"}, {"jenis", "Jenis", "*"}, {"paket", "Paket", ""},
            {"class_id", "ID Kelas", ""}, {"nominal", "Nominal", "*"}, {"metode", "Metode", "*"},
            {"bukti_transfer", "Bukti Transfer", ""}, {"catatan", "Catatan", ""}, {"status", "Status", "*"},
            {"catatan_admin", "Catatan Admin", ""}, {"reviewed_by", "Direview Oleh (ID)", ""},
            {"reviewed_at", "Direview Pada", ""}});

        tambah("Absensi", "Data Absensi", "Riwayat kehadiran member", "attendances", new String[][]{
            {"user_id", "ID User", "*"}, {"scanned_by", "Discan Oleh (ID)", "*"}});

        tambah("Galeri", "Data Galeri", "Konten galeri dan artikel gym", "galleries", new String[][]{
            {"judul", "Judul", "*"}, {"kategori", "Kategori", ""}, {"ringkasan", "Ringkasan", ""},
            {"konten", "Konten", ""}, {"gambar", "Gambar", ""}, {"tampil", "Tampil (1/0)", ""}});

        sidebar.add(Box.createVerticalGlue());
        JLabel foot = new JLabel("Praktek PBO2");
        foot.setFont(Tema.FONT_KECIL);
        foot.setForeground(new Color(0x6B7280));
        foot.setBorder(new EmptyBorder(10, 26, 20, 10));
        foot.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(foot);

        // ----- Header -----
        judul.setFont(Tema.FONT_JUDUL);
        judul.setForeground(Tema.TEKS);
        subjudul.setFont(Tema.FONT);
        subjudul.setForeground(Tema.TEKS_REDUP);
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setBackground(Color.WHITE);
        header.setBorder(new javax.swing.border.CompoundBorder(new MatteBorder(0, 0, 1, 0, Tema.GARIS),
                new EmptyBorder(18, 28, 16, 28)));
        header.add(judul);
        header.add(subjudul);

        // ----- Susunan akhir -----
        isi.setOpaque(false);
        JPanel konten = new JPanel(new BorderLayout());
        konten.setBackground(Tema.BG);
        konten.setBorder(new EmptyBorder(20, 24, 20, 24));
        konten.add(isi, BorderLayout.CENTER);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.add(header, BorderLayout.NORTH);
        kanan.add(konten, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(kanan, BorderLayout.CENTER);

        pilih(0, "users", "Data Pengguna", "Kelola akun admin dan member");
        setSize(1280, 760);
        setMinimumSize(new Dimension(1000, 620));
        setLocationRelativeTo(null);
    }

    private void tambah(String menu, String jdl, String ket, String tabel, String[][] cfg) {
        isi.add(new PanelCrud(db, tabel, cfg), tabel);
        final int idx = daftarNav.size();
        Nav nav = new Nav(menu);
        nav.addActionListener(e -> pilih(idx, tabel, jdl, ket));
        daftarNav.add(nav);
        sidebar.add(nav);
    }

    private void pilih(int idx, String tabel, String jdl, String ket) {
        for (int i = 0; i < daftarNav.size(); i++) {
            daftarNav.get(i).aktif = (i == idx);
            daftarNav.get(i).repaint();
        }
        kartu.show(isi, tabel);
        judul.setText(jdl);
        subjudul.setText(ket);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Form_utama().setVisible(true));
    }
}
