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

            try (FileOutputStream fileOut = new FileOutputStream(path)) {
                workbook.write(fileOut);
            }
        }
    }
}
