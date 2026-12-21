package crud;

import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class logicCrud {

    private Connection koneksi;
    private String user = "root";
    private String pass = "";
    private String Urldb = "jdbc:mysql://localhost/heyfit_fitness?tinyInt1isBit=false";

    public logicCrud() {
        try {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");   // Connector/J 8+
            } catch (ClassNotFoundException e) {
                Class.forName("com.mysql.jdbc.Driver");      // Connector/J 5 (seperti praktek PBO2)
            }
            this.koneksi = DriverManager.getConnection(Urldb, user, pass);
            System.out.println("Berhasil dikoneksikan...");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }

    // nilai kosong disimpan sebagai NULL
    private void isi(PreparedStatement ps, String[] nilai, int mulai) throws SQLException {
        for (int i = 0; i < nilai.length; i++) {
            if (nilai[i] == null || nilai[i].isEmpty()) {
                ps.setNull(mulai + i, Types.VARCHAR);
            } else {
                ps.setString(mulai + i, nilai[i]);
            }
        }
    }

    public boolean simpan(String tabel, String[] kolom, String[] nilai) {
        try {
            StringBuilder q = new StringBuilder();
            for (int i = 0; i < kolom.length; i++) q.append(i > 0 ? ",?" : "?");
            String sql = "insert into " + tabel + " (" + String.join(",", kolom) + ") values(" + q + ")";
            PreparedStatement ps = this.koneksi.prepareStatement(sql);
            isi(ps, nilai, 1);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(null, "data berhasil disimpan");
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
            return false;
        }
    }

    public DefaultTableModel tampil(String tabel, String[] kolom, String[] label) {
        String[] header = new String[label.length + 1];
        header[0] = "ID";
        System.arraycopy(label, 0, header, 1, label.length);
        DefaultTableModel model = new DefaultTableModel(header, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        try {
            String sql = "select id," + String.join(",", kolom) + " from " + tabel + " order by id";
            PreparedStatement ps = this.koneksi.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Object[] baris = new Object[header.length];
                for (int i = 0; i < header.length; i++) baris[i] = rs.getString(i + 1);
                model.addRow(baris);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
        return model;
    }

    public boolean ubah(String tabel, String id, String[] kolom, String[] nilai) {
        try {
            StringBuilder set = new StringBuilder();
            for (int i = 0; i < kolom.length; i++) set.append(i > 0 ? "," : "").append(kolom[i]).append("=?");
            String sql = "update " + tabel + " set " + set + " where id=?";
            PreparedStatement ps = this.koneksi.prepareStatement(sql);
            isi(ps, nilai, 1);
            ps.setString(kolom.length + 1, id);
            int hasil = ps.executeUpdate();
            if (hasil == 0) {
                JOptionPane.showMessageDialog(null, "ID " + id + " tidak ditemukan");
                return false;
            }
            JOptionPane.showMessageDialog(null, "data berhasil diubah");
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
            return false;
        }
    }

    public boolean hapus(String tabel, String id) {
        try {
            String sql = "delete from " + tabel + " where id=?";
            PreparedStatement ps = this.koneksi.prepareStatement(sql);
            ps.setString(1, id);
            int hasil = ps.executeUpdate();
            if (hasil == 0) {
                JOptionPane.showMessageDialog(null, "ID " + id + " tidak ditemukan");
                return false;
            }
            JOptionPane.showMessageDialog(null, "data berhasil dihapus");
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
            return false;
        }
    }

    public static String hash(String s) {
        try {
            StringBuilder sb = new StringBuilder();
            for (byte b : MessageDigest.getInstance("SHA-256").digest(s.getBytes("UTF-8")))
                sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
