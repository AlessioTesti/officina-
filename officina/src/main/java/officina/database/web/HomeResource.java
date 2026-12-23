package officina.database.web;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import officina.database.service.RepairService;

@Path("/home")
public class HomeResource {

    private final Template homeTemplate;

    private final RepairService repairService;

    public HomeResource(@Location("home.qute.html") Template homeTemplate, RepairService repairService) {
        this.homeTemplate = homeTemplate;
        this.repairService = repairService;
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response load() {
        return Response.ok(page()).build();
    }

    private TemplateInstance page() {
        return homeTemplate
                .data("present", repairService.findPresent());
    }
}
