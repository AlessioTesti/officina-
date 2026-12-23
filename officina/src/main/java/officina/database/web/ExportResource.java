package officina.database.web;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import officina.database.persistence.entity.Repair;
import officina.database.service.ExcelExportService;
import officina.database.service.RepairService;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Path("/export")
public class ExportResource {

    private final RepairService repairService;

    private final ExcelExportService excelExportService;

    public ExportResource(RepairService repairService, ExcelExportService excelExportService) {
        this.repairService = repairService;
        this.excelExportService = excelExportService;
    }

    @GET
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response exportToday() {
        File tempFile = null;
        try {
            tempFile = File.createTempFile("repairs_", ".xlsx");
            tempFile.deleteOnExit();

            List<Repair> repairs = repairService.findByDay(LocalDate.now());

            if (repairs != null && !repairs.isEmpty()) {
                excelExportService.exportRepairsToExcel(repairs, tempFile.getAbsolutePath());

                if (tempFile.exists() && tempFile.length() > 0) {
                    return Response.ok(tempFile)
                            .header("Content-Disposition", "attachment; filename=\"veicoli_" + LocalDate.now() + ".xlsx\"")
                            .build();
                }
            }

            // Se la lista è vuota o il file non è stato generato correttamente, pulisce e risponde NO_CONTENT
            if (tempFile.exists()) {
                tempFile.delete();
            }
            return Response.status(Response.Status.NO_CONTENT).build();

        } catch (IOException e) {
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
            return Response.serverError().build();
        }
    }
}
