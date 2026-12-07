package com.mycompany.aquafishstore;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class AquaFishGUI extends Application {

    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "admin123";

    private static final String STYLE_NORMAL =
            "-fx-background-color:#2c7be5;-fx-text-fill:white;-fx-cursor:hand;";
    private static final String STYLE_HOVER =
            "-fx-background-color:#1a5cb8;-fx-text-fill:white;-fx-cursor:hand;";

    private Stage stage;
    private TokoIkan toko;

    private Scene sceneLogin;
    private Scene sceneDashboard;

    private TextField loginUser;
    private PasswordField loginPass;
    private Label loginPesan;

    private BorderPane dashRoot;
    private Label lblStatus;
    private Label lblStatistik;

    private VBox panelIkan;
    private VBox panelTambah;
    private VBox panelTransaksi;
    private VBox panelPelanggan;

    private TextField fieldCari;
    private ListView<Ikan> listIkan;
    private TextArea areaDetail;

    private TextField fieldNama;
    private TextField fieldHarga;
    private TextField fieldUkuran;
    private TextField fieldStok;
    private ComboBox<String> cbJenis;
    private Label lblPesanTambah;

    private ComboBox<Pelanggan> cbPelanggan;
    private ComboBox<Ikan> cbIkanTransaksi;
    private TextField fieldJumlah;
    private Label lblEstimasi;
    private TextArea areaHasil;

    private TextArea areaPelanggan;
    private TextField fieldIdPelanggan;
    private TextField fieldNamaPelanggan;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;

        toko = new TokoIkan();
        toko.muatDataDariFile();
        toko.isiDataAwalJikaKurang();

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        stage.setOnCloseRequest(e -> toko.simpanDataKeFile());

        tampilkanLogin();
        stage.show();
    }

    private void tampilkanLogin() {
        stage.setTitle("AquaFish Store - Login Admin");
        stage.setResizable(false);
        stage.setMinWidth(400);
        stage.setMinHeight(340);
        stage.setScene(sceneLogin);
        stage.sizeToScene();
        stage.centerOnScreen();
        loginUser.requestFocus();
    }

    private void tampilkanDashboard() {
        stage.setTitle("AquaFish Store - Dashboard Admin");
        stage.setResizable(true);
        stage.setMinWidth(900);
        stage.setMinHeight(560);
        stage.setScene(sceneDashboard);
        stage.sizeToScene();
        stage.centerOnScreen();
        refreshSemua();
        tampilkanPanel(panelIkan);
    }

    private Scene buatSceneLogin() {
        Label judul = new Label("AquaFish Store");
        judul.setStyle("-fx-font-size:28px;-fx-font-weight:bold;");

        Label subJudul = new Label("Sistem Toko Ikan Hias - Login Admin");

        loginUser = new TextField();
        loginUser.setPromptText("Username");

        loginPass = new PasswordField();
        loginPass.setPromptText("Password");

        loginPesan = new Label();
        loginPesan.setStyle("-fx-text-fill:#c0392b;");

        Button btnMasuk = new Button("Masuk");
        pasangHover(btnMasuk);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(12);
        form.setAlignment(Pos.CENTER);
        form.add(new Label("Username:"), 0, 0);
        form.add(loginUser, 1, 0);
        form.add(new Label("Password:"), 0, 1);
        form.add(loginPass, 1, 1);

        HBox barisTombol = new HBox(10, btnMasuk);
        barisTombol.setAlignment(Pos.CENTER);

        btnMasuk.setOnAction(e -> prosesLogin());
        loginPass.setOnAction(e -> prosesLogin());
        loginUser.setOnAction(e -> loginPass.requestFocus());

        VBox root = new VBox(15, judul, subJudul, form, barisTombol, loginPesan);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        return new Scene(root, 420, 360);
    }

    private void prosesLogin() {
        String user = loginUser.getText().trim();
        String pass = loginPass.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            loginPesan.setText("Username dan password tidak boleh kosong.");
        } else if (user.equals(ADMIN_USER) && pass.equals(ADMIN_PASS)) {
            loginPesan.setText("");
            loginUser.clear();
            loginPass.clear();
            tampilkanDashboard();
            setStatus("Login berhasil. Selamat datang, " + ADMIN_USER + "!");
        } else {
            loginPesan.setText("Username atau password salah.");
            loginPass.clear();
            loginPass.requestFocus();
        }
    }

    private Scene buatSceneDashboard() {
        dashRoot = new BorderPane();

        Label lblNav = new Label("AquaFish Store - Panel Admin");
        lblNav.setStyle("-fx-text-fill:white;-fx-font-size:18px;-fx-font-weight:bold;");
        Region spacerNav = new Region();
        HBox.setHgrow(spacerNav, Priority.ALWAYS);
        Label lblAdmin = new Label("Admin: " + ADMIN_USER);
        lblAdmin.setStyle("-fx-text-fill:white;");
        HBox navbar = new HBox(10, lblNav, spacerNav, lblAdmin);
        navbar.setPadding(new Insets(12, 15, 12, 15));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color:#0b3d6b;");

        Button btnIkan = new Button("Daftar Ikan");
        Button btnTambah = new Button("Tambah Ikan");
        Button btnTransaksi = new Button("Transaksi");
        Button btnPelanggan = new Button("Pelanggan");
        Button btnLogout = new Button("Logout");

        Button[] menu = {btnIkan, btnTambah, btnTransaksi, btnPelanggan, btnLogout};
        for (Button b : menu) {
            b.setMaxWidth(Double.MAX_VALUE);
            pasangHover(b);
        }

        VBox sidebar = new VBox(8, btnIkan, btnTambah, btnTransaksi, btnPelanggan, btnLogout);
        sidebar.setPadding(new Insets(12));
        sidebar.setPrefWidth(160);
        sidebar.setStyle("-fx-background-color:#eef3f9;");
        VBox.setMargin(btnLogout, new Insets(25, 0, 0, 0));

        lblStatus = new Label("Siap.");
        lblStatistik = new Label();
        Region spacerStatus = new Region();
        HBox.setHgrow(spacerStatus, Priority.ALWAYS);
        HBox statusBar = new HBox(10, lblStatus, spacerStatus, lblStatistik);
        statusBar.setPadding(new Insets(6, 15, 6, 15));
        statusBar.setStyle("-fx-background-color:#dfe6ee;");

        panelIkan = buatPanelIkan();
        panelTambah = buatPanelTambah();
        panelTransaksi = buatPanelTransaksi();
        panelPelanggan = buatPanelPelanggan();

        dashRoot.setTop(navbar);
        dashRoot.setLeft(sidebar);
        dashRoot.setBottom(statusBar);
        dashRoot.setCenter(panelIkan);

        btnIkan.setOnAction(e -> {
            refreshSemua();
            tampilkanPanel(panelIkan);
            setStatus("Menampilkan daftar ikan.");
        });
        btnTambah.setOnAction(e -> {
            tampilkanPanel(panelTambah);
            setStatus("Form tambah data ikan.");
        });
        btnTransaksi.setOnAction(e -> {
            refreshSemua();
            tampilkanPanel(panelTransaksi);
            setStatus("Form transaksi pembelian.");
        });
        btnPelanggan.setOnAction(e -> {
            refreshSemua();
            tampilkanPanel(panelPelanggan);
            setStatus("Menampilkan data pelanggan.");
        });
        btnLogout.setOnAction(e -> prosesLogout());

        Scene scene = new Scene(dashRoot, 980, 620);

        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                fieldCari.clear();
                refreshSemua();
                tampilkanPanel(panelIkan);
                setStatus("Shortcut ESC: pencarian direset.");
            }
        });

        return scene;
    }

    private void prosesLogout() {
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION,
                "Yakin ingin logout?", ButtonType.YES, ButtonType.NO);
        konfirmasi.setHeaderText("Logout");
        konfirmasi.showAndWait().ifPresent(tombol -> {
            if (tombol == ButtonType.YES) {
                toko.simpanDataKeFile();
                tampilkanLogin();
            }
        });
    }

    private VBox buatPanelIkan() {
        Label judul = judulPanel("Daftar Ikan Hias");

        fieldCari = new TextField();
        fieldCari.setPromptText("Ketik nama ikan (live search)... ESC untuk reset");
        HBox.setHgrow(fieldCari, Priority.ALWAYS);

        Button btnReset = new Button("Reset");
        pasangHover(btnReset);

        HBox barCari = new HBox(10, new Label("Cari:"), fieldCari, btnReset);
        barCari.setAlignment(Pos.CENTER_LEFT);

        listIkan = new ListView<>();
        listIkan.setCellFactory(lv -> new ListCell<Ikan>() {
            @Override
            protected void updateItem(Ikan item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getInfoTeks());
            }
        });
        VBox.setVgrow(listIkan, Priority.ALWAYS);

        areaDetail = new TextArea("Klik dua kali pada ikan untuk melihat detail.");
        areaDetail.setEditable(false);
        areaDetail.setPrefRowCount(7);

        fieldCari.setOnKeyReleased(e -> {
            refreshListIkan();
            setStatus("Pencarian: \"" + fieldCari.getText() + "\" -> "
                    + listIkan.getItems().size() + " ikan ditemukan.");
        });

        btnReset.setOnAction(e -> {
            fieldCari.clear();
            refreshListIkan();
            setStatus("Pencarian direset.");
        });

        listIkan.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2) {
                Ikan dipilih = listIkan.getSelectionModel().getSelectedItem();
                if (dipilih != null) {
                    areaDetail.setText(dipilih.getDetailTeks());
                    setStatus("Detail ikan: " + dipilih.getNama());
                }
            }
        });

        VBox panel = new VBox(10, judul, barCari, listIkan, new Label("Detail Ikan:"), areaDetail);
        panel.setPadding(new Insets(15));
        return panel;
    }

    private VBox buatPanelTambah() {
        Label judul = judulPanel("Tambah Data Ikan");

        fieldNama = new TextField();
        fieldNama.setPromptText("Contoh: Cupang");
        fieldHarga = new TextField();
        fieldHarga.setPromptText("Contoh: 5000");
        fieldUkuran = new TextField();
        fieldUkuran.setPromptText("Dalam cm, contoh: 6");
        fieldStok = new TextField();
        fieldStok.setPromptText("Contoh: 10");

        cbJenis = new ComboBox<>(FXCollections.observableArrayList(
                "Air Tawar", "Air Laut", "Air Payau"));
        cbJenis.setValue("Air Tawar");

        lblPesanTambah = new Label();

        Button btnSimpan = new Button("Simpan Ikan");
        Button btnBersih = new Button("Bersihkan");
        pasangHover(btnSimpan);
        pasangHover(btnBersih);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.add(new Label("Nama Ikan:"), 0, 0);
        form.add(fieldNama, 1, 0);
        form.add(new Label("Harga (Rp):"), 0, 1);
        form.add(fieldHarga, 1, 1);
        form.add(new Label("Ukuran (cm):"), 0, 2);
        form.add(fieldUkuran, 1, 2);
        form.add(new Label("Stok:"), 0, 3);
        form.add(fieldStok, 1, 3);
        form.add(new Label("Jenis Air:"), 0, 4);
        form.add(cbJenis, 1, 4);

        HBox barisTombol = new HBox(10, btnSimpan, btnBersih);

        cbJenis.setOnAction(e -> setStatus("Jenis air dipilih: " + cbJenis.getValue()));

        btnSimpan.setOnAction(e -> prosesTambahIkan());
        btnBersih.setOnAction(e -> {
            bersihkanFormTambah();
            lblPesanTambah.setText("");
            setStatus("Form dibersihkan.");
        });

        VBox panel = new VBox(15, judul, form, barisTombol, lblPesanTambah);
        panel.setPadding(new Insets(15));
        return panel;
    }

    private void prosesTambahIkan() {
        String nama = fieldNama.getText().trim();

        try {
            double harga = Double.parseDouble(fieldHarga.getText().trim());
            double ukuran = Double.parseDouble(fieldUkuran.getText().trim());
            int stok = Integer.parseInt(fieldStok.getText().trim());
            String jenis = cbJenis.getValue();

            if (nama.isEmpty() || harga <= 0 || ukuran <= 0 || stok < 0) {
                tampilPesanTambah("Data tidak valid. Periksa kembali input.", false);
                return;
            }

            Ikan ikanBaru;
            if ("Air Laut".equals(jenis)) {
                ikanBaru = new IkanAirLaut(nama, harga, ukuran, stok, "Air Laut");
            } else if ("Air Payau".equals(jenis)) {
                ikanBaru = new IkanAirPayau(nama, harga, ukuran, stok, "Air Payau");
            } else {
                ikanBaru = new IkanAirTawar(nama, harga, ukuran, stok, "Air Tawar");
            }

            toko.tambahIkan(ikanBaru);
            toko.simpanDataKeFile();
            refreshSemua();
            bersihkanFormTambah();
            tampilPesanTambah("Ikan \"" + nama + "\" berhasil ditambahkan.", true);
            setStatus("Data ikan baru tersimpan: " + nama);

        } catch (NumberFormatException ex) {
            tampilPesanTambah("Harga, ukuran, dan stok harus berupa angka.", false);
        }
    }

    private void tampilPesanTambah(String pesan, boolean sukses) {
        lblPesanTambah.setStyle(sukses
                ? "-fx-text-fill:#1e8449;" : "-fx-text-fill:#c0392b;");
        lblPesanTambah.setText(pesan);
    }

    private void bersihkanFormTambah() {
        fieldNama.clear();
        fieldHarga.clear();
        fieldUkuran.clear();
        fieldStok.clear();
        cbJenis.setValue("Air Tawar");
    }

    private VBox buatPanelTransaksi() {
        Label judul = judulPanel("Transaksi Pembelian");

        cbPelanggan = new ComboBox<>();
        cbPelanggan.setPromptText("Pilih pelanggan");
        cbPelanggan.setPrefWidth(320);
        cbPelanggan.setConverter(new StringConverter<Pelanggan>() {
            @Override
            public String toString(Pelanggan p) {
                return p == null ? "" : "[" + p.getIdPelanggan() + "] " + p.getNamaPelanggan();
            }

            @Override
            public Pelanggan fromString(String s) {
                return null;
            }
        });

        cbIkanTransaksi = new ComboBox<>();
        cbIkanTransaksi.setPromptText("Pilih ikan");
        cbIkanTransaksi.setPrefWidth(320);
        cbIkanTransaksi.setConverter(new StringConverter<Ikan>() {
            @Override
            public String toString(Ikan i) {
                return i == null ? "" : i.getNama() + " (stok: " + i.getStok() + ")";
            }

            @Override
            public Ikan fromString(String s) {
                return null;
            }
        });

        fieldJumlah = new TextField();
        fieldJumlah.setPromptText("Jumlah beli");

        lblEstimasi = new Label("Estimasi total: Rp0");

        areaHasil = new TextArea();
        areaHasil.setEditable(false);
        areaHasil.setPrefRowCount(10);
        VBox.setVgrow(areaHasil, Priority.ALWAYS);

        Button btnProses = new Button("Proses Transaksi");
        Button btnLihatLog = new Button("Lihat Log Transaksi");
        pasangHover(btnProses);
        pasangHover(btnLihatLog);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.add(new Label("Pelanggan:"), 0, 0);
        form.add(cbPelanggan, 1, 0);
        form.add(new Label("Ikan:"), 0, 1);
        form.add(cbIkanTransaksi, 1, 1);
        form.add(new Label("Jumlah:"), 0, 2);
        form.add(fieldJumlah, 1, 2);
        form.add(lblEstimasi, 1, 3);

        HBox barisTombol = new HBox(10, btnProses, btnLihatLog);

        cbIkanTransaksi.setOnAction(e -> hitungEstimasi());
        fieldJumlah.setOnKeyReleased(e -> hitungEstimasi());

        btnProses.setOnAction(e -> prosesTransaksi());
        btnLihatLog.setOnAction(e -> {
            areaHasil.setText(toko.getLogTransaksiTeks());
            setStatus("Menampilkan log transaksi.");
        });

        VBox panel = new VBox(15, judul, form, barisTombol, new Label("Hasil:"), areaHasil);
        panel.setPadding(new Insets(15));
        return panel;
    }

    private void hitungEstimasi() {
        Ikan ikan = cbIkanTransaksi.getValue();

        try {
            int jumlah = Integer.parseInt(fieldJumlah.getText().trim());
            if (ikan != null && jumlah > 0) {
                lblEstimasi.setText(String.format("Estimasi total: Rp%,.0f",
                        ikan.getHarga() * jumlah));
                return;
            }
        } catch (NumberFormatException ex) {
        }

        lblEstimasi.setText("Estimasi total: Rp0");
    }

    private void prosesTransaksi() {
        Pelanggan pelanggan = cbPelanggan.getValue();
        Ikan ikan = cbIkanTransaksi.getValue();

        if (pelanggan == null || ikan == null) {
            areaHasil.setText("GAGAL: pilih pelanggan dan ikan terlebih dahulu.");
            setStatus("Transaksi gagal: data belum lengkap.");
            return;
        }

        try {
            int jumlah = Integer.parseInt(fieldJumlah.getText().trim());
            String hasil = toko.prosesPembelianGUI(pelanggan, ikan, jumlah);
            areaHasil.setText(hasil);
            setStatus(hasil.startsWith("GAGAL") ? "Transaksi gagal." : "Transaksi berhasil.");
            fieldJumlah.clear();
            refreshSemua();
        } catch (NumberFormatException ex) {
            areaHasil.setText("GAGAL: jumlah harus berupa angka bulat.");
            setStatus("Transaksi gagal: jumlah tidak valid.");
        }
    }

    private VBox buatPanelPelanggan() {
        Label judul = judulPanel("Data Pelanggan");

        areaPelanggan = new TextArea();
        areaPelanggan.setEditable(false);
        VBox.setVgrow(areaPelanggan, Priority.ALWAYS);

        fieldIdPelanggan = new TextField();
        fieldIdPelanggan.setPromptText("ID");
        fieldIdPelanggan.setPrefWidth(90);
        fieldNamaPelanggan = new TextField();
        fieldNamaPelanggan.setPromptText("Nama pelanggan");
        HBox.setHgrow(fieldNamaPelanggan, Priority.ALWAYS);

        Button btnTambahPelanggan = new Button("Tambah");
        pasangHover(btnTambahPelanggan);

        HBox barTambah = new HBox(10, new Label("ID:"), fieldIdPelanggan,
                new Label("Nama:"), fieldNamaPelanggan, btnTambahPelanggan);
        barTambah.setAlignment(Pos.CENTER_LEFT);

        btnTambahPelanggan.setOnAction(e -> {
            String id = fieldIdPelanggan.getText().trim();
            String nama = fieldNamaPelanggan.getText().trim();

            if (id.isEmpty() || nama.isEmpty()) {
                setStatus("ID dan nama pelanggan tidak boleh kosong.");
            } else if (toko.cariPelanggan(id) != null) {
                setStatus("ID pelanggan sudah digunakan.");
            } else {
                toko.tambahPelanggan(new Pelanggan(id, nama));
                toko.simpanDataKeFile();
                fieldIdPelanggan.clear();
                fieldNamaPelanggan.clear();
                refreshSemua();
                setStatus("Pelanggan \"" + nama + "\" berhasil ditambahkan.");
            }
        });

        VBox panel = new VBox(10, judul, areaPelanggan, barTambah);
        panel.setPadding(new Insets(15));
        return panel;
    }

    private Label judulPanel(String teks) {
        Label label = new Label(teks);
        label.setStyle("-fx-font-size:20px;-fx-font-weight:bold;");
        return label;
    }

    private void tampilkanPanel(Node panel) {
        dashRoot.setCenter(panel);
    }

    private void setStatus(String pesan) {
        lblStatus.setText(pesan);
    }

    private void pasangHover(Button tombol) {
        tombol.setStyle(STYLE_NORMAL);
        tombol.setOnMouseEntered(e -> tombol.setStyle(STYLE_HOVER));
        tombol.setOnMouseExited(e -> tombol.setStyle(STYLE_NORMAL));
    }

    private void refreshListIkan() {
        listIkan.setItems(FXCollections.observableArrayList(
                toko.cariIkanMengandung(fieldCari.getText())));
    }

    private void refreshSemua() {
        refreshListIkan();

        cbPelanggan.setItems(FXCollections.observableArrayList(toko.getSemuaPelanggan()));
        cbIkanTransaksi.setItems(FXCollections.observableArrayList(toko.getSemuaIkan()));
        areaPelanggan.setText(toko.getDaftarPelangganTeks());

        lblStatistik.setText("Jenis ikan: " + toko.getJumlahIkan()
                + "  |  Pelanggan: " + toko.getJumlahPelanggan());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
