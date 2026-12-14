package com.eduflow.infra.student.rest;

import com.eduflow.infra.shared.rest.dto.ApiDtos.GuardianRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.GuardianListItem;
import com.eduflow.infra.shared.rest.dto.ApiDtos.GuardianView;
import com.eduflow.infra.student.application.StudentApplicationService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;

@Path("/api/v1/guardians")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class GuardiansResource {
    @Inject
    StudentApplicationService students;

    @GET
    public List<GuardianListItem> list() {
        return students.searchGuardians();
    }

    @POST
    public Response create(@Valid GuardianRequest request) {
        GuardianView guardian = students.createGuardian(request);
        return Response.created(URI.create("/api/v1/guardians/" + guardian.id()))
                .entity(guardian)
                .build();
    }

    @GET
    @Path("/{id}")
    public GuardianView get(@PathParam("id") long id) {
        return students.getGuardian(id);
    }

    @PUT
    @Path("/{id}")
    public GuardianView update(@PathParam("id") long id, @Valid GuardianRequest request) {
        return students.updateGuardian(id, request);
    }
}
