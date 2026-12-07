package com.mycompany.aquafishstore;

import java.io.Serializable;

public abstract class Ikan implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nama;
    private double harga;
    private double ukuran;
    private int stok;
    private java.time.LocalDate tanggalMasuk;
    private String kondisi;
    private String catatan;

    private static int totalIkan = 0;

    public Ikan(String nama, double harga, double ukuran, int stok) {
        this.nama = nama;
        this.setHarga(harga);
        this.setUkuran(ukuran);
        this.setStok(stok);
        totalIkan++;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama != null && !nama.isEmpty()) {
            this.nama = nama;
        }
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        if (harga > 0) {
            this.harga = harga;
        }
    }

    public double getUkuran() {
        return ukuran;
    }

    public void setUkuran(double ukuran) {
        if (ukuran > 0) {
            this.ukuran = ukuran;
        }
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok >= 0) {
            this.stok = stok;
        }
    }
    
    public java.time.LocalDate getTanggalMasuk() {
        return tanggalMasuk;
    }

    public void setTanggalMasuk(java.time.LocalDate tanggalMasuk) {
        this.tanggalMasuk = tanggalMasuk;
    }

    public String getKondisi() {
        return kondisi;
    }

    public void setKondisi(String kondisi) {
        this.kondisi = kondisi;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public static int getTotalIkan() {
        return totalIkan;
    }

    public static void setTotalIkan(int total) {
        totalIkan = total;
    }

    public void tampilkanInfo() {
        System.out.println("Nama       : " + nama);
        System.out.printf("Harga      : Rp%.0f%n", harga);
        System.out.println("Ukuran     : " + ukuran + " cm");
        System.out.println("Stok       : " + stok);
    }

    public abstract void tampilkanHabitatIdeal();

    public void beli(int jumlah) {
        if (jumlah > 0 && jumlah <= stok) {
            stok -= jumlah;
            System.out.println("Pembelian berhasil!");
            System.out.println("Jumlah dibeli : " + jumlah);
            System.out.println("Total harga   : Rp" + (harga * jumlah));
            System.out.println("Sisa stok     : " + stok);
        } else {
            System.out.println("Jumlah pembelian tidak valid atau stok tidak cukup.");
        }
    }

    public String getInfoTeks() {
        return String.format("%-14s | %-9s | Rp%,.0f | %.1f cm | stok: %d",
                nama, getJenisTeks(), harga, ukuran, stok);
    }

    public String getJenisTeks() {
        return "-";
    }

    public String getHabitatTeks() {
        return "-";
    }

        public String getDetailTeks() {
        return "Nama       : " + nama + "\n"
                + String.format("Harga      : Rp%,.0f%n", harga)
                + "Ukuran     : " + ukuran + " cm\n"
                + "Stok       : " + stok + "\n"
                + "Jenis Air  : " + getJenisTeks() + "\n"
                + "Habitat    : " + getHabitatTeks()
                + (kondisi == null ? "" : "\nKondisi    : " + kondisi)
                + (tanggalMasuk == null ? "" : "\nTgl Masuk  : " + tanggalMasuk)
                + (catatan == null || catatan.isEmpty() ? "" : "\nCatatan    : " + catatan);
    }
}