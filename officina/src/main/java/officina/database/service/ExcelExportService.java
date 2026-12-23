package officina.database.service;

import jakarta.enterprise.context.ApplicationScoped;
import officina.database.persistence.entity.Repair;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

@ApplicationScoped
public class ExcelExportService {

    public void exportRepairsToExcel(List<Repair> repairs, String path) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Repairs");

            // Header
            Row headerRow = sheet.createRow(0);
            String[] header = {"TARGA", "NOME", "COGNOME", "TELEFONO", "STATO", "ARRIVO", "INIZIO LAVORAZIONE", "FINE LAVORAZIONE", "RITIRO"};
            for (int i = 0; i < header.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(header[i]);
            }

            int rowNum = 1;
            for (Repair r : repairs) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(r.getVehicle().getLicensePlate());
                row.createCell(1).setCellValue(r.getVehicle().getOwner().getFirstName());
                row.createCell(2).setCellValue(r.getVehicle().getOwner().getLastName());
                row.createCell(3).setCellValue(r.getVehicle().getOwner().getPhone());
                row.createCell(4).setCellValue(r.getStatus());
                row.createCell(5).setCellValue(r.getArrivedAt().toString());
                row.createCell(6).setCellValue((r.getWorkStartedAt() != null) ? r.getWorkStartedAt().toString() : "");
                row.createCell(7).setCellValue((r.getWorkEndedAt() != null) ? r.getWorkEndedAt().toString() : "");
                row.createCell(8).setCellValue((r.getPickedUpAt() != null) ? r.getPickedUpAt().toString() : "");
            }

            try (FileOutputStream fileOut = new FileOutputStream(path)) {
                workbook.write(fileOut);
            }
        }
    }
}
