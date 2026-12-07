package com.mycompany.aquafishstore;

import java.time.LocalDate;
import java.util.function.Consumer;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

public class TambahIkanController {

    private static final String STYLE_ERROR = "-fx-border-color:#c0392b;-fx-border-width:1.5;";
    private static final int MAKS_CATATAN = 100;

    @FXML private TextField fieldNama;
    @FXML private TextField fieldHarga;
    @FXML private TextField fieldUkuran;
    @FXML private TextField fieldStok;
    @FXML private ComboBox<String> cbJenis;
    @FXML private DatePicker dpTanggal;
    @FXML private RadioButton rbSehat;
    @FXML private RadioButton rbPerawatan;
    @FXML private ToggleGroup tgKondisi;
    @FXML private TextArea areaCatatan;
    @FXML private CheckBox chkVerifikasi;
    @FXML private Button btnSimpan;
    @FXML private Button btnBersih;

    @FXML private Label errNama;
    @FXML private Label errHarga;
    @FXML private Label errUkuran;
    @FXML private Label errStok;
    @FXML private Label errJenis;
    @FXML private Label errTanggal;
    @FXML private Label errVerifikasi;
    @FXML private Label lblJumlahKarakter;
    @FXML private Label lblPesan;

    private TokoIkan toko;
    private Runnable onDataBerubah = () -> { };
    private Consumer<String> statusListener = s -> { };

    public void setKonteks(TokoIkan toko, Runnable onDataBerubah, Consumer<String> statusListener) {
        this.toko = toko;
        this.onDataBerubah = onDataBerubah;
        this.statusListener = statusListener;
    }

    @FXML
    private void initialize() {
        cbJenis.setItems(FXCollections.observableArrayList("Air Tawar", "Air Laut", "Air Payau"));

        dpTanggal.setValue(LocalDate.now());
        dpTanggal.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate tanggal, boolean kosong) {
                super.updateItem(tanggal, kosong);
                setDisable(!kosong && tanggal != null && tanggal.isAfter(LocalDate.now()));
            }
        });

        areaCatatan.textProperty().addListener((obs, lama, baru) -> {
            if (baru != null && baru.length() > MAKS_CATATAN) {
                areaCatatan.setText(lama);
                return;
            }
            lblJumlahKarakter.setText((baru == null ? 0 : baru.length()) + "/" + MAKS_CATATAN);
        });

        hapusErrorSaatDiubah(fieldNama, errNama);
        hapusErrorSaatDiubah(fieldHarga, errHarga);
        hapusErrorSaatDiubah(fieldUkuran, errUkuran);
        hapusErrorSaatDiubah(fieldStok, errStok);
    }

    private void hapusErrorSaatDiubah(TextField field, Label label) {
        field.textProperty().addListener((obs, lama, baru) -> hapusError(field, label));
    }


    @FXML
    private void onKeyTypedAngka(KeyEvent event) {
        String karakter = event.getCharacter();
        if (karakter.isEmpty() || Character.isISOControl(karakter.charAt(0))) {
            return;
        }

        TextField sumber = (TextField) event.getSource();
        char c = karakter.charAt(0);
        boolean titikBoleh = sumber == fieldUkuran && !sumber.getText().contains(".");

        if (!Character.isDigit(c) && !(c == '.' && titikBoleh)) {
            event.consume();
            statusListener.accept("Karakter '" + c + "' ditolak: hanya angka yang diperbolehkan.");
        }
    }

    @FXML
    private void onKeyPressedField(KeyEvent event) {
        Object sumber = event.getSource();

        if (event.getCode() == KeyCode.ENTER) {
            if (sumber == fieldNama) {
                fieldHarga.requestFocus();
            } else if (sumber == fieldHarga) {
                fieldUkuran.requestFocus();
            } else if (sumber == fieldUkuran) {
                fieldStok.requestFocus();
            } else if (sumber == fieldStok) {
                cbJenis.requestFocus();
            }
            event.consume();
        } else if (event.getCode() == KeyCode.ESCAPE) {
            bersihkanForm();
            statusListener.accept("Form dibersihkan (tombol ESC).");
            event.consume();
        }
    }

    @FXML
    private void onMouseClickedField(MouseEvent event) {
        if (event.getClickCount() == 2) {
            ((TextField) event.getSource()).selectAll();
            statusListener.accept("Teks diseleksi (klik ganda).");
        }
    }

    @FXML
    private void onKondisiAction(ActionEvent event) {
        RadioButton dipilih = (RadioButton) event.getSource();
        statusListener.accept("Kondisi ikan dipilih: " + dipilih.getText());
    }

    @FXML
    private void onJenisAction(ActionEvent event) {
        ComboBox<?> sumber = (ComboBox<?>) event.getSource();
        if (sumber.getValue() != null) {
            hapusError(cbJenis, errJenis);
            statusListener.accept("Jenis air dipilih: " + sumber.getValue());
        }
    }

    @FXML
    private void onBersihAction(ActionEvent event) {
        Button tombol = (Button) event.getSource();
        bersihkanForm();
        statusListener.accept("Tombol \"" + tombol.getText() + "\" ditekan: form dibersihkan.");
    }

    @FXML
    private void onSimpanAction(ActionEvent event) {
        Button tombol = (Button) event.getSource();
        statusListener.accept("Tombol \"" + tombol.getText() + "\" ditekan: memeriksa input...");

        if (toko == null) {
            AlertUtil.error("Kesalahan Aplikasi", "Controller belum terhubung dengan data toko.");
            return;
        }

        resetSemuaError();

        int jumlahError = 0;
        Control kolomPertamaSalah = null;

        String nama = fieldNama.getText().trim();
        if (nama.isEmpty()) {
            tandaiError(fieldNama, errNama, "Nama ikan tidak boleh kosong.");
            jumlahError++;
            kolomPertamaSalah = fieldNama;
        } else if (!nama.matches("[\\p{L}0-9 ()'\\-]{2,40}")) {
            tandaiError(fieldNama, errNama, "Nama 2-40 karakter (huruf, angka, spasi, tanda kurung).");
            jumlahError++;
            kolomPertamaSalah = fieldNama;
        } else if (namaSudahAda(nama)) {
            tandaiError(fieldNama, errNama, "Nama ikan sudah terdaftar (duplikat).");
            jumlahError++;
            kolomPertamaSalah = fieldNama;
        }

        String teksHarga = fieldHarga.getText().trim();
        if (teksHarga.isEmpty()) {
            tandaiError(fieldHarga, errHarga, "Harga tidak boleh kosong.");
            jumlahError++;
            if (kolomPertamaSalah == null) kolomPertamaSalah = fieldHarga;
        } else if (!teksHarga.matches("\\d{1,9}")) {
            tandaiError(fieldHarga, errHarga, "Harga harus bilangan bulat positif.");
            jumlahError++;
            if (kolomPertamaSalah == null) kolomPertamaSalah = fieldHarga;
        }

        String teksUkuran = fieldUkuran.getText().trim();
        if (teksUkuran.isEmpty()) {
            tandaiError(fieldUkuran, errUkuran, "Ukuran tidak boleh kosong.");
            jumlahError++;
            if (kolomPertamaSalah == null) kolomPertamaSalah = fieldUkuran;
        } else if (!teksUkuran.matches("\\d{1,3}(\\.\\d{1,2})?")) {
            tandaiError(fieldUkuran, errUkuran, "Format ukuran salah (contoh: 6 atau 6.5).");
            jumlahError++;
            if (kolomPertamaSalah == null) kolomPertamaSalah = fieldUkuran;
        }

        String teksStok = fieldStok.getText().trim();
        if (teksStok.isEmpty()) {
            tandaiError(fieldStok, errStok, "Stok tidak boleh kosong.");
            jumlahError++;
            if (kolomPertamaSalah == null) kolomPertamaSalah = fieldStok;
        } else if (!teksStok.matches("\\d{1,4}")) {
            tandaiError(fieldStok, errStok, "Stok harus bilangan bulat 0-9999.");
            jumlahError++;
            if (kolomPertamaSalah == null) kolomPertamaSalah = fieldStok;
        }

        if (cbJenis.getValue() == null) {
            tandaiError(cbJenis, errJenis, "Pilih jenis air.");
            jumlahError++;
            if (kolomPertamaSalah == null) kolomPertamaSalah = cbJenis;
        }

        LocalDate tanggal = dpTanggal.getValue();
        if (tanggal == null) {
            tandaiError(dpTanggal, errTanggal, "Tanggal masuk wajib diisi.");
            jumlahError++;
            if (kolomPertamaSalah == null) kolomPertamaSalah = dpTanggal;
        } else if (tanggal.isAfter(LocalDate.now())) {
            tandaiError(dpTanggal, errTanggal, "Tanggal tidak boleh di masa depan.");
            jumlahError++;
            if (kolomPertamaSalah == null) kolomPertamaSalah = dpTanggal;
        }

        if (!chkVerifikasi.isSelected()) {
            errVerifikasi.setText("Centang pernyataan ini.");
            jumlahError++;
            if (kolomPertamaSalah == null) kolomPertamaSalah = chkVerifikasi;
        }

        if (jumlahError > 0) {
            tampilPesan("Terdapat " + jumlahError + " isian yang belum valid.", false);
            statusListener.accept("Validasi gagal: " + jumlahError + " isian bermasalah.");
            AlertUtil.warning("Validasi Gagal",
                    "Terdapat " + jumlahError + " isian yang belum valid.\n"
                    + "Periksa kolom yang ditandai merah.");
            if (kolomPertamaSalah != null) {
                kolomPertamaSalah.requestFocus();
            }
            return;
        }

        boolean setuju = AlertUtil.konfirmasi("Konfirmasi Simpan",
                "Simpan ikan \"" + nama + "\" (" + cbJenis.getValue() + ") ke daftar?");
        if (!setuju) {
            tampilPesan("Penyimpanan dibatalkan.", false);
            statusListener.accept("Penyimpanan ikan dibatalkan pengguna.");
            return;
        }

        try {
            double harga = Double.parseDouble(teksHarga);
            double ukuran = Double.parseDouble(teksUkuran);
            int stok = Integer.parseInt(teksStok);
            String jenis = cbJenis.getValue();

            Ikan ikanBaru;
            if ("Air Laut".equals(jenis)) {
                ikanBaru = new IkanAirLaut(nama, harga, ukuran, stok, "Air Laut");
            } else if ("Air Payau".equals(jenis)) {
                ikanBaru = new IkanAirPayau(nama, harga, ukuran, stok, "Air Payau");
            } else {
                ikanBaru = new IkanAirTawar(nama, harga, ukuran, stok, "Air Tawar");
            }

            Toggle terpilih = tgKondisi.getSelectedToggle();
            ikanBaru.setKondisi(terpilih == null ? "Sehat" : ((RadioButton) terpilih).getText());
            ikanBaru.setTanggalMasuk(tanggal);
            ikanBaru.setCatatan(areaCatatan.getText().trim());

            toko.tambahIkan(ikanBaru);
            toko.simpanDataKeFile();
            onDataBerubah.run();

            bersihkanForm();
            tampilPesan("Ikan \"" + nama + "\" berhasil ditambahkan.", true);
            statusListener.accept("Data ikan baru tersimpan: " + nama);
            AlertUtil.info("Berhasil", "Ikan \"" + nama + "\" berhasil disimpan.");

        } catch (NumberFormatException ex) {
            tampilPesan("Gagal mengonversi angka: " + ex.getMessage(), false);
            AlertUtil.error("Kesalahan Konversi Angka",
                    "Harga, ukuran, atau stok tidak dapat dikonversi menjadi angka.\n" + ex.getMessage());
        } catch (NullPointerException ex) {
            tampilPesan("Ada data yang belum terisi (null).", false);
            AlertUtil.error("Data Tidak Lengkap", "Terdapat data yang bernilai kosong (null).");
        } catch (Exception ex) {
            tampilPesan("Terjadi kesalahan: " + ex.getMessage(), false);
            AlertUtil.error("Kesalahan Tidak Terduga", ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }


    private boolean namaSudahAda(String nama) {
        try {
            toko.cariIkan(nama);
            return true;
        } catch (IkanTidakDitemukanException ex) {
            return false;
        }
    }

    private void tandaiError(Control kontrol, Label label, String pesan) {
        kontrol.setStyle(STYLE_ERROR);
        label.setText(pesan);
    }

    private void hapusError(Control kontrol, Label label) {
        kontrol.setStyle("");
        label.setText("");
    }

    private void resetSemuaError() {
        hapusError(fieldNama, errNama);
        hapusError(fieldHarga, errHarga);
        hapusError(fieldUkuran, errUkuran);
        hapusError(fieldStok, errStok);
        hapusError(cbJenis, errJenis);
        hapusError(dpTanggal, errTanggal);
        errVerifikasi.setText("");
        lblPesan.setText("");
    }

    private void tampilPesan(String pesan, boolean sukses) {
        lblPesan.setStyle(sukses ? "-fx-text-fill:#1e8449;" : "-fx-text-fill:#c0392b;");
        lblPesan.setText(pesan);
    }

    private void bersihkanForm() {
        fieldNama.clear();
        fieldHarga.clear();
        fieldUkuran.clear();
        fieldStok.clear();
        cbJenis.setValue(null);
        dpTanggal.setValue(LocalDate.now());
        rbSehat.setSelected(true);
        areaCatatan.clear();
        chkVerifikasi.setSelected(false);
        resetSemuaError();
    }
}