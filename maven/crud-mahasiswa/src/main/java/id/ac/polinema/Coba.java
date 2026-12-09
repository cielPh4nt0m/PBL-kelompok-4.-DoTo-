package id.ac.polinema;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;

public class Coba {
    static int selectedRow = -1;

    public static void main(String[] args) {
        JFrame frame = new JFrame();
        frame.setSize(400, 360);
        frame.setTitle("Aplikasi Database Java");
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);

        // Label NIM
        JLabel lblNIM = new JLabel("NIM");
        lblNIM.setBounds(30, 30, 100, 25);
        frame.add(lblNIM);

        // Label Nama
        JLabel lblNama = new JLabel("Nama");
        lblNama.setBounds(30, 65, 100, 25);
        frame.add(lblNama);

        // Input NIM
        JTextField txtNIM = new JTextField();
        txtNIM.setBounds(140, 30, 210, 25);
        frame.add(txtNIM);

        // Input Nama
        JTextField txtNama = new JTextField();
        txtNama.setBounds(140, 65, 210, 25);
        frame.add(txtNama);

        // Tombol Create, Update, Delete
        JButton btnCreate = new JButton("Create");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");

        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);

        btnCreate.setBounds(30, 120, 100, 30);
        btnUpdate.setBounds(140, 120, 100, 30);
        btnDelete.setBounds(250, 120, 100, 30);

        frame.add(btnCreate);
        frame.add(btnUpdate);
        frame.add(btnDelete);

        // Model & Tabel dengan JScrollPane
        String[] kolom = { "NIM", "Nama" };
        DefaultTableModel model = new DefaultTableModel(kolom, 0);
        JTable tabel = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(tabel);
        scrollPane.setBounds(30, 170, 210, 100);
        frame.add(scrollPane);

        // Tombol Edit & View
        JButton btnEdit = new JButton("Edit");
        JButton btnView = new JButton("View");

        // Action tombol Create
        btnCreate.addActionListener(e -> {
            String nim = txtNIM.getText().trim();
            String nama = txtNama.getText().trim();

            // Validasi input tidak boleh kosong
            if (nim.isEmpty() || nama.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "NIM dan Nama harus diisi!");
                return;
            }

            // Validasi NIM harus berupa angka
            try {
                Integer.parseInt(nim);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "NIM harus berupa angka!");
                return;
            }

            // Memasukkan data ke dalam tabel
            model.addRow(new Object[] { nim, nama });

            // Mengosongkan textfield kembali
            txtNIM.setText("");
            txtNama.setText("");
        });

        // action
        btnEdit.addActionListener(e -> {
            btnCreate.setEnabled(false);
            btnUpdate.setEnabled(true);
            btnDelete.setEnabled(true);
        });

        // tombol view menampilkan popup data yg di klik
        btnView.addActionListener(e -> {
            int row = tabel.getSelectedRow();
            if (row != -1) {
                String nim = model.getValueAt(row, 0).toString();
                String nama = model.getValueAt(row, 1).toString();

                JOptionPane.showMessageDialog(
                        frame,
                        "NIM : " + nim + "\nNama : " + nama,
                        "Detail Data",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(frame, "Pilih data di tabel terlebih dahulu!");
            }
        });

        // tombol edit binding data ke jtextfield
        btnEdit.addActionListener(e -> {
            int row = tabel.getSelectedRow();
            if (row != -1) {
                selectedRow = row;

                txtNIM.setText(model.getValueAt(row, 0).toString());
                txtNama.setText(model.getValueAt(row, 1).toString());

                btnCreate.setEnabled(false);
                btnUpdate.setEnabled(true);
                btnDelete.setEnabled(true);
            } else {
                JOptionPane.showMessageDialog(frame, "Pilih data di tabel terlebih dahulu!");
            }
        });

        btnEdit.setBounds(250, 170, 100, 30);
        btnView.setBounds(250, 210, 100, 30);

        frame.add(btnEdit);
        frame.add(btnView);

        frame.setVisible(true);
    }
}
