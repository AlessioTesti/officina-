package officina.database.web;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import officina.database.persistence.entity.Repair;
import officina.database.service.AddRepairService;
import officina.database.service.AddRepairService.AddRepairResult;
import officina.database.service.RepairService;
import officina.database.service.RepairService.UpdateStatusResult;

import java.time.LocalDate;
import java.util.List;

@Path("/repairs")
public class RepairResource {

    private final RepairService repairService;

    private final AddRepairService addRepairService;

    public RepairResource(RepairService repairService, AddRepairService addRepairService) {
        this.repairService = repairService;
        this.addRepairService = addRepairService;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response showPresent() {
        List<Repair> repairs = repairService.findPresent();
        return Response.ok(repairs).build();
    }

    @GET
    @Path("/day/{day}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response showByDay(@PathParam("day") LocalDate day) {
        List<Repair> repairs = repairService.findByDay(day);
        return Response.ok(repairs).build();
    }

    @GET
    @Path("/{licensePlate}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response showHistory(@PathParam("licensePlate") String licensePlate) {
        List<Repair> repairs = repairService.findByLicensePlate(licensePlate);
        return Response.ok(repairs).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addRepair(AddRepairRequest request) {
        if (request == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity(AddRepairResult.error("Body is required.")).build();
        }

        AddRepairResult result = addRepairService.addRepair(
                request.licensePlate(),
                request.firstName(),
                request.lastName(),
                request.phone()
        );

        if (!result.ok()) {
            return Response.status(Response.Status.BAD_REQUEST).entity(result).build();
        }
        return Response.status(Response.Status.CREATED).entity(result).build();
    }

    @PUT
    @Path("/{licensePlate}/status")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateStatus(
            @PathParam("licensePlate") String licensePlate,
            UpdateStatusRequest request
    ) {
        if (request == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity(UpdateStatusResult.error("Body is required.")).build();
        }

        UpdateStatusResult result = repairService.updateStatus(licensePlate, request.status());

        if (!result.ok()) {
            return Response.status(Response.Status.BAD_REQUEST).entity(result).build();
        }
        return Response.ok(result).build();
    }

    public record AddRepairRequest(String licensePlate, String firstName, String lastName, String phone) {
    }

    public record UpdateStatusRequest(String status) {
    }
}
