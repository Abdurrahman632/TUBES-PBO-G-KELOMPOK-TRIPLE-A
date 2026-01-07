package com.laundrytriplea.controllers.admin;

import java.io.File;
import java.io.FileOutputStream;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.laundrytriplea.controllers.BaseController;
import com.laundrytriplea.models.DatabaseConnection;
import com.laundrytriplea.models.LaporanModel;
import com.laundrytriplea.models.Order;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.stage.FileChooser;

public class ManagementController extends BaseController {

    @FXML private Label totalRevenueLabel;
    @FXML private TableView<Order> transactionTable;
    @FXML private TableColumn<Order, Integer> idOrderCol;
    @FXML private TableColumn<Order, String> pelangganCol;
    @FXML private TableColumn<Order, String> noTelpCol;
    @FXML private TableColumn<Order, LocalDate> tglSelesaiCol;
    @FXML private TableColumn<Order, String> layananCol;
    @FXML private TableColumn<Order, String> kasirCol;
    @FXML private TableColumn<Order, LocalDate> tglMasukCol;
    @FXML private TableColumn<Order, Integer> totalBiayaCol; 
    @FXML private TableColumn<Order, String> metodePembayaranCol;
    @FXML private TableColumn<Order, Integer> qtyCol;
    @FXML private TableColumn<Order, String> rincianCol;
    
    // Tombol Export
    @FXML private Button btnExportPDF;
    
    private LaporanModel laporanModel;
    
    @FXML
    public void initialize() {
        super.initialize();
        // Hapus kode style manual

        try {
            this.laporanModel = new LaporanModel(new DatabaseConnection());
            setupTable();
            loadDataAsync(); 
        } catch (SQLException e) {
            e.printStackTrace();
            totalRevenueLabel.setText("Error DB");
        }
    }

    private void setupTable() {
        idOrderCol.setCellValueFactory(new PropertyValueFactory<>("idOrder"));
        pelangganCol.setCellValueFactory(new PropertyValueFactory<>("namaPelanggan"));
        noTelpCol.setCellValueFactory(new PropertyValueFactory<>("noTelp"));
        tglSelesaiCol.setCellValueFactory(new PropertyValueFactory<>("tglSelesai"));
        layananCol.setCellValueFactory(new PropertyValueFactory<>("namaLayanan"));
        kasirCol.setCellValueFactory(new PropertyValueFactory<>("kasirUsername"));
        tglMasukCol.setCellValueFactory(new PropertyValueFactory<>("tglMasuk"));
        metodePembayaranCol.setCellValueFactory(new PropertyValueFactory<>("metodePembayaran"));
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("jumlahSepatu"));
        rincianCol.setCellValueFactory(new PropertyValueFactory<>("rincianSepatu"));
        
        rincianCol.setCellFactory(tc -> {
            javafx.scene.control.TableCell<Order, String> cell = new javafx.scene.control.TableCell<>();
            javafx.scene.text.Text text = new javafx.scene.text.Text();
            cell.setGraphic(text);
            cell.setPrefHeight(javafx.scene.control.Control.USE_COMPUTED_SIZE);
            text.wrappingWidthProperty().bind(rincianCol.widthProperty());
            text.textProperty().bind(cell.itemProperty());
            return cell;
        });

        totalBiayaCol.setCellValueFactory(new PropertyValueFactory<>("totalBiaya")); 
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        totalBiayaCol.setCellFactory(column -> new TextFieldTableCell<Order, Integer>() {
            @Override
            public void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String formatted = formatRupiah.format(item).replace(",00", "");
                    setText(formatted);
                }
            }
        });
    }
    
    private void loadDataAsync() {
        Task<Void> task = new Task<>() {
            private int totalRevenue = 0;
            private ObservableList<Order> orderList;

            @Override
            protected Void call() throws Exception {
                totalRevenue = laporanModel.calculateTotalRevenue();
                orderList = FXCollections.observableArrayList(laporanModel.getAllFinalOrders());
                return null;
            }

            @Override
            protected void succeeded() {
                NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
                String formattedRevenue = formatRupiah.format(totalRevenue).replace(",00", "");
                totalRevenueLabel.setText(formattedRevenue);
                transactionTable.setItems(orderList);
            }

            @Override
            protected void failed() {
                getException().printStackTrace();
                totalRevenueLabel.setText("Rp ERROR");
            }
        };
        new Thread(task).start();
    }

    // --- FITUR EXPORT PDF ---
    @FXML
    private void handleExportPDF() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Simpan Laporan PDF");
        fileChooser.setInitialFileName("Laporan_Laundry_" + LocalDate.now() + ".pdf");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        File file = fileChooser.showSaveDialog(totalRevenueLabel.getScene().getWindow());

        if (file != null) {
            try {
                // 1. Setup Document (LANDSCAPE agar muat banyak kolom)
                Document document = new Document(PageSize.A4.rotate()); 
                PdfWriter.getInstance(document, new FileOutputStream(file));
                document.open();

                // 2. Header Laporan
                Font fontHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, BaseColor.BLACK);
                Font fontSub = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.DARK_GRAY);
                
                Paragraph title = new Paragraph("LAPORAN DATA ORDER LAUNDRY TRIPLE A", fontHeader);
                title.setAlignment(Element.ALIGN_CENTER);
                document.add(title);
                
                Paragraph subTitle = new Paragraph("Dicetak pada: " + LocalDate.now().toString(), fontSub);
                subTitle.setAlignment(Element.ALIGN_CENTER);
                document.add(subTitle);
                document.add(Chunk.NEWLINE);

                // 3. Tabel PDF (11 Kolom)
                PdfPTable table = new PdfPTable(11);
                table.setWidthPercentage(100);
                // Atur lebar relatif kolom (Kolom rincian dibuat paling lebar "5")
                table.setWidths(new float[]{1f, 3f, 3f, 2f, 2f, 2f, 1f, 5f, 3f, 2f, 2f});

                // Header Tabel
                String[] headers = {"ID", "Pelanggan", "No. Telp", "Layanan", "Masuk", "Selesai", "Qty", "Rincian Item", "Total", "Byr", "Kasir"};
                Font fontTableHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, BaseColor.WHITE);
                
                for (String header : headers) {
                    PdfPCell cell = new PdfPCell(new Phrase(header, fontTableHeader));
                    cell.setBackgroundColor(BaseColor.DARK_GRAY);
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setPadding(5);
                    table.addCell(cell);
                }

                // 4. Isi Data
                Font fontData = FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.BLACK);
                NumberFormat rp = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
                DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd/MM/yy");

                for (Order o : transactionTable.getItems()) {
                    addCell(table, String.valueOf(o.getIdOrder()), fontData);
                    addCell(table, o.getNamaPelanggan(), fontData);
                    addCell(table, o.getNoTelp(), fontData);
                    addCell(table, o.getNamaLayanan(), fontData);
                    addCell(table, o.getTglMasuk() != null ? o.getTglMasuk().format(dateFmt) : "-", fontData);
                    addCell(table, o.getTglSelesai() != null ? o.getTglSelesai().format(dateFmt) : "-", fontData);
                    addCell(table, String.valueOf(o.getJumlahSepatu()), fontData);
                    addCell(table, o.getRincianSepatu(), fontData); // Otomatis wrap text
                    addCell(table, rp.format(o.getTotalBiaya()).replace(",00", ""), fontData);
                    addCell(table, o.getMetodePembayaran(), fontData);
                    addCell(table, o.getKasirUsername(), fontData);
                }

                document.add(table);
                
                // 5. Footer Total Omzet
                document.add(Chunk.NEWLINE);
                Paragraph omzet = new Paragraph("TOTAL OMZET PERIODE INI: " + totalRevenueLabel.getText(), fontHeader);
                omzet.setAlignment(Element.ALIGN_RIGHT);
                document.add(omzet);

                document.close();

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Export Berhasil");
                alert.setHeaderText("Laporan PDF berhasil disimpan!");
                alert.showAndWait();

            } catch (Exception e) {
                e.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Export Gagal");
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            }
        }
    }
    
    // Helper untuk menambah sel tabel
    private void addCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "-", font));
        cell.setPadding(3);
        table.addCell(cell);
    }
}