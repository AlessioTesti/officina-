package officina.database.web;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import officina.database.persistence.entity.Repair;
import officina.database.service.AddRepairService;
import officina.database.service.AddRepairService.AddRepairResult;
import officina.database.service.RepairService;
import officina.database.service.RepairService.UpdateStatusResult;

import java.net.URI;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Path("/home")
public class HomeResource {

    private final Template homeTemplate;

    private final RepairService repairService;

    private final AddRepairService addRepairService;

    public HomeResource(@Location("home.qute.html") Template homeTemplate, RepairService repairService, AddRepairService addRepairService) {
        this.homeTemplate = homeTemplate;
        this.repairService = repairService;
        this.addRepairService = addRepairService;
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response load(
            @QueryParam("licensePlate") String licensePlate,
            @QueryParam("day") String day
    ) {
        List<Repair> history = null;
        if (licensePlate != null && !licensePlate.isBlank()) {
            history = repairService.findByLicensePlate(licensePlate);
        }

        List<Repair> byDay = null;
        if (day != null && !day.isBlank()) {
            try {
                byDay = repairService.findByDay(LocalDate.parse(day));
            } catch (DateTimeParseException e) {
                return Response.ok(page(null, null, "Day is not valid.")).build();
            }
        }

        return Response.ok(page(history, byDay, null)).build();
    }

    @POST
    @Path("/add")
    @Produces(MediaType.TEXT_HTML)
    public Response addRepair(
            @FormParam("licensePlate") String licensePlate,
            @FormParam("firstName") String firstName,
            @FormParam("lastName") String lastName,
            @FormParam("phone") String phone
    ) {
        AddRepairResult result = addRepairService.addRepair(licensePlate, firstName, lastName, phone);

        if (!result.ok()) {
            return Response.ok(page(null, null, result.errorMessage())).build();
        }
        return Response.seeOther(URI.create("/home")).build();
    }

    @POST
    @Path("/status")
    @Produces(MediaType.TEXT_HTML)
    public Response updateStatus(
            @FormParam("licensePlate") String licensePlate,
            @FormParam("status") String status
    ) {
        UpdateStatusResult result = repairService.updateStatus(licensePlate, status);

        if (!result.ok()) {
            return Response.ok(page(null, null, result.errorMessage())).build();
        }
        return Response.seeOther(URI.create("/home")).build();
    }

    private TemplateInstance page(List<Repair> history, List<Repair> byDay, String errorMessage) {
        return homeTemplate
                .data("present", repairService.findPresent())
                .data("history", history)
                .data("byDay", byDay)
                .data("errorMessage", errorMessage);
    }
}
