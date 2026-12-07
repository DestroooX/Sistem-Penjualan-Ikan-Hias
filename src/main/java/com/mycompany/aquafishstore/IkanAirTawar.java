package com.mycompany.aquafishstore;

public class IkanAirTawar extends Ikan implements DapatDibeli, DapatDirawat {
    private static final long serialVersionUID = 1L;

    private String jenisAir;

    public IkanAirTawar(String nama, double harga, double ukuran,
                        int stok, String jenisAir) {
        super(nama, harga, ukuran, stok);
        this.jenisAir = jenisAir;
    }

    public String getJenisAir() {
        return jenisAir;
    }

    public void setJenisAir(String jenisAir) {
        if (jenisAir != null && !jenisAir.isEmpty()) {
            this.jenisAir = jenisAir;
        }
    }

    @Override
    public void tampilkanInfo() {
        System.out.println("--------------------------------");
        System.out.println("        IKAN AIR TAWAR");
        System.out.println("--------------------------------");
        super.tampilkanInfo();
        System.out.println("Jenis Air  : " + jenisAir);
    }

    @Override
    public void tampilkanHabitatIdeal() {
        System.out.println("Habitat ideal: Air tawar bersih dengan suhu stabil.");
    }

    @Override
    public void beli(int jumlah) {
        System.out.println("Proses pembelian ikan air tawar.");
        super.beli(jumlah);
    }

    @Override
    public void prosesPembelian(int jumlah) {
        beli(jumlah);
    }

    @Override
    public void tampilkanTipsPerawatan() {
        System.out.println("Tips: Jaga kebersihan akuarium dan beri pakan sesuai kebutuhan.");
    }

    @Override
    public String getJenisTeks() {
        return "Air Tawar";
    }

    @Override
    public String getHabitatTeks() {
        return "Air tawar bersih dengan suhu stabil.";
    }
}
