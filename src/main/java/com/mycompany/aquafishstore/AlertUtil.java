package com.mycompany.aquafishstore;

import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;

public final class AlertUtil {

    private AlertUtil() {
    }

    private static Alert buat(AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(judul);
        alert.setContentText(pesan);
        return alert;
    }

    public static void info(String judul, String pesan) {
        buat(AlertType.INFORMATION, judul, pesan).showAndWait();
    }

    public static void warning(String judul, String pesan) {
        buat(AlertType.WARNING, judul, pesan).showAndWait();
    }

    public static void error(String judul, String pesan) {
        buat(AlertType.ERROR, judul, pesan).showAndWait();
    }

    public static boolean konfirmasi(String judul, String pesan) {
        Alert alert = buat(AlertType.CONFIRMATION, judul, pesan);
        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }
}