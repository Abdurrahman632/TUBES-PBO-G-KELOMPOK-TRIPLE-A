package com.laundrytriplea.controllers.kasir;

import java.io.File;
import java.io.FileOutputStream;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.laundrytriplea.controllers.BaseController;
import com.laundrytriplea.models.DatabaseConnection;
import com.laundrytriplea.models.Layanan;
import com.laundrytriplea.models.OrderModel;
import com.laundrytriplea.models.Sepatu;
import com.laundrytriplea.models.SessionManager;

import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

public class DetailOrderController extends BaseController {

    @FXML private Label infoLabel;
    @FXML private VBox detailSepatuContainer;
    @FXML private ComboBox<Layanan> layananBox;
    @FXML private Label tglMasukLabel;
    @FXML private Label tglSelesaiLabel;
    @FXML private Label totalFinalLabel;
    @FXML private Label errorLabel;
    
    // Button baru
    @FXML private Button btnBuatNota;
    @FXML private Button btnSimpanPDF;

    private OrderModel orderModel;
    private List<Sepatu> sepatuList = new ArrayList<>();
    private List<TextField> jenisFields = new ArrayList<>();
    private List<TextField> warnaFields = new ArrayList<>();
    private List<TextField> ukuranFields = new ArrayList<>();
    
    // Variabel state
    private final int idOrder = SessionManager.getTempIdOrder();
    private final int idPelanggan = SessionManager.getTempIdPelanggan();
    private final int jumlahSepatu = SessionManager.getTempJumlahSepatu();
    private int hargaLayananTerpilih = 0;
    private LocalDate tglMasuk = LocalDate.now();
    private LocalDate tglSelesai = LocalDate.now();
    
    // Data untuk PDF
    private List<Sepatu> finalizedSepatuList;
    private int finalizedTotal;
    private String finalizedLayananName;

    @FXML
    public void initialize() {
        super.initialize();
        // Hapus kode style manual (sudah dihandle FXML)
        
        infoLabel.setText(String.format("Detail Order ID: %d (%d Pasang Sepatu)", idOrder, jumlahSepatu));
        btnSimpanPDF.setVisible(false); // Sembunyikan PDF di awal

        try {
            this.orderModel = new OrderModel(new DatabaseConnection()); 
            loadData();
            generateDynamicInputFields();
            
            layananBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                updateCalculation(newVal);
            });
            
        } catch (SQLException e) {
            errorLabel.setText("Error DB: " + e.getMessage());
        }
    }

    private void loadData() {
        try {
            List<Layanan> layanan = orderModel.getAllLayanan();
            layananBox.setItems(FXCollections.observableArrayList(layanan));
            List<Sepatu> allSepatu = orderModel.getSepatuIdsByOrder(idOrder, idPelanggan);
            sepatuList.clear();
            for(int i=0; i<Math.min(jumlahSepatu, allSepatu.size()); i++) {
                sepatuList.add(allSepatu.get(i));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }
    
    private void updateCalculation(Layanan layanan) {
        if (layanan != null) {
            hargaLayananTerpilih = layanan.getHarga();
            int total = OrderModel.hitungTotal(jumlahSepatu, hargaLayananTerpilih);
            tglMasuk = LocalDate.now();
            if (layanan.getNamaLayanan().equalsIgnoreCase("Express")) {
                tglSelesai = tglMasuk.plusDays(1);
            } else {
                tglSelesai = tglMasuk.plusDays(3);
            }
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", new Locale("id", "ID"));
            tglMasukLabel.setText("Tgl Masuk: " + tglMasuk.format(formatter));
            tglSelesaiLabel.setText("Estimasi Selesai: " + tglSelesai.format(formatter));
            NumberFormat rp = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
            totalFinalLabel.setText("TOTAL: " + rp.format(total));
        }
    }

    private void generateDynamicInputFields() {
        ColumnConstraints col0 = new ColumnConstraints(100, 100, 100, Priority.NEVER, HPos.LEFT, true);
        ColumnConstraints col123 = new ColumnConstraints(150, 200, Double.MAX_VALUE, Priority.ALWAYS, HPos.LEFT, true);
        
        GridPane header = createDetailGrid(0);
        header.getColumnConstraints().addAll(col0, col123, col123, col123);
        header.add(new Label("Jenis Sepatu"), 1, 0);
        header.add(new Label("Warna Sepatu"), 2, 0);
        header.add(new Label("Ukuran (EU)"), 3, 0);
        header.getStyleClass().add("form-section-title");
        detailSepatuContainer.getChildren().add(header);

        for (int i = 0; i < jumlahSepatu; i++) {
            GridPane grid = createDetailGrid(i + 1);
            grid.getColumnConstraints().addAll(col0, col123, col123, col123);
            
            Label noLabel = new Label("Sepatu " + (i + 1));
            noLabel.getStyleClass().add("form-input-label");

            TextField jenis = new TextField(); jenis.setPromptText("Jenis"); jenisFields.add(jenis);
            TextField warna = new TextField(); warna.setPromptText("Warna"); warnaFields.add(warna);
            TextField ukuran = new TextField(); ukuran.setPromptText("Ukuran"); ukuranFields.add(ukuran);
            
            grid.add(noLabel, 0, 0);
            grid.add(jenis, 1, 0);
            grid.add(warna, 2, 0);
            grid.add(ukuran, 3, 0);
            
            detailSepatuContainer.getChildren().add(grid);
        }
    }
    
    private GridPane createDetailGrid(int rowIndex) {
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(5, 0, 5, 0));
        return grid;
    }

    @FXML
    private void handleFinalizeOrder() {
        Layanan selectedLayanan = layananBox.getSelectionModel().getSelectedItem();
        if (selectedLayanan == null) {
            errorLabel.setText("Mohon pilih layanan terlebih dahulu.");
            return;
        }
        
        List<Sepatu> finalSepatuList = new ArrayList<>();
        for (int i = 0; i < jumlahSepatu; i++) {
             String jenis = jenisFields.get(i).getText();
             String warna = warnaFields.get(i).getText();
             String ukuranStr = ukuranFields.get(i).getText();
             if(jenis.isEmpty() || warna.isEmpty() || ukuranStr.isEmpty()){
                 errorLabel.setText("Data sepatu harus lengkap."); return;
             }
             try {
                 Sepatu s = sepatuList.get(i);
                 s.setJenisSepatu(jenis);
                 s.setWarnaSepatu(warna);
                 s.setUkuranSepatu(Integer.parseInt(ukuranStr));
                 finalSepatuList.add(s);
             } catch(Exception e) { errorLabel.setText("Ukuran harus angka."); return; }
        }
        
        int totalFinal = OrderModel.hitungTotal(jumlahSepatu, hargaLayananTerpilih);

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                orderModel.updateFinalOrder(idOrder, finalSepatuList, selectedLayanan.getIdLayanan(), hargaLayananTerpilih, totalFinal, tglMasuk, tglSelesai);
                return null;
            }
            @Override
            protected void succeeded() {
                finalizedSepatuList = finalSepatuList;
                finalizedTotal = totalFinal;
                finalizedLayananName = selectedLayanan.getNamaLayanan();

                btnBuatNota.setDisable(true);
                btnBuatNota.setText("SUKSES DISIMPAN");
                btnSimpanPDF.setVisible(true);
                
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Sukses");
                alert.setHeaderText("Order Berhasil!");
                alert.setContentText("Klik 'SIMPAN PDF' untuk mencetak nota.");
                alert.showAndWait();
            }
            @Override
            protected void failed() {
                errorLabel.setText("Gagal simpan: " + getException().getMessage());
            }
        };
        new Thread(task).start();
    }
    
    // --- FITUR PDF ---
    @FXML
    private void handleSavePDF() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Simpan Nota PDF");
        fileChooser.setInitialFileName("Nota_Laundry_" + idOrder + ".pdf");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        File file = fileChooser.showSaveDialog(btnSimpanPDF.getScene().getWindow());

        if (file != null) {
            try {
                Document document = new Document();
                PdfWriter.getInstance(document, new FileOutputStream(file));
                document.open();

                // Judul
                Font fontHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLUE);
                Font fontSub = FontFactory.getFont(FontFactory.HELVETICA, 12, BaseColor.BLACK);
                
                Paragraph title = new Paragraph("LAUNDRY TRIPLE A", fontHeader);
                title.setAlignment(Element.ALIGN_CENTER);
                document.add(title);
                
                document.add(new Paragraph("Alamat: Bogor", fontSub));
                document.add(new Paragraph("----------------------------------------------------------"));
                document.add(new Paragraph("ID Order: " + idOrder));
                document.add(new Paragraph("Tanggal Masuk: " + tglMasuk));
                document.add(new Paragraph("Estimasi Selesai: " + tglSelesai));
                document.add(new Paragraph("Layanan: " + finalizedLayananName));
                document.add(new Paragraph("----------------------------------------------------------"));
                document.add(Chunk.NEWLINE);

                // Tabel
                PdfPTable table = new PdfPTable(3);
                table.setWidthPercentage(100);
                table.addCell(new PdfPCell(new Phrase("Jenis")));
                table.addCell(new PdfPCell(new Phrase("Warna")));
                table.addCell(new PdfPCell(new Phrase("Ukuran")));

                for (Sepatu s : finalizedSepatuList) {
                    table.addCell(s.getJenisSepatu());
                    table.addCell(s.getWarnaSepatu());
                    table.addCell(String.valueOf(s.getUkuranSepatu()));
                }
                document.add(table);

                // Total
                document.add(Chunk.NEWLINE);
                NumberFormat rp = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
                Paragraph totalPar = new Paragraph("TOTAL BAYAR: " + rp.format(finalizedTotal), fontHeader);
                totalPar.setAlignment(Element.ALIGN_RIGHT);
                document.add(totalPar);
                
                document.add(Chunk.NEWLINE);
                Paragraph footer = new Paragraph("*Terima kasih atas kepercayaan Anda.", fontSub);
                footer.setAlignment(Element.ALIGN_CENTER);
                document.add(footer);

                document.close();
                
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("PDF Tersimpan");
                alert.setHeaderText("Nota berhasil diekspor!");
                alert.showAndWait();
                
                SessionManager.setTempOrderData(-1, -1, 0);
                loadScene("/fxml/kasir/KasirDashboard.fxml");
                
            } catch (Exception e) {
                e.printStackTrace();
                errorLabel.setText("Gagal buat PDF: " + e.getMessage());
            }
        }
    }
}