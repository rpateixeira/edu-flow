package com.eduflow.infra.school.rest;

import com.eduflow.infra.school.application.SchoolApplicationService;
import com.eduflow.infra.shared.rest.dto.ApiDtos.StaffRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.StaffView;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;

@Path("/api/v1/staff")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class StaffResource {
    @Inject
    SchoolApplicationService school;

    @GET
    public List<StaffView> list() {
        return school.listStaff();
    }

    @POST
    public Response create(@Valid StaffRequest request) {
        StaffView staff = school.createStaff(request);
        return Response.created(URI.create("/api/v1/staff/" + staff.id())).entity(staff).build();
    }
}
