package com.eduflow.infra.student.rest;

import com.eduflow.domain.shared.DomainException;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ChildListItem;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ChildRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ChildView;
import com.eduflow.infra.shared.rest.dto.ApiDtos.LinkGuardianRequest;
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

@Path("/api/v1/children")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ChildrenResource {
    @Inject
    StudentApplicationService students;

    @GET
    public List<ChildListItem> search() {
        return students.searchChildren();
    }

    @POST
    public Response register(@Valid ChildRequest request) {
        ChildView child = students.registerChild(request);
        return Response.created(URI.create("/api/v1/children/" + child.id())).entity(child).build();
    }

    @GET
    @Path("/{id}")
    public ChildView get(@PathParam("id") long id) {
        return students.getChildProfile(id);
    }

    @PUT
    @Path("/{id}")
    public ChildView update(@PathParam("id") long id, @Valid ChildRequest request) {
        return students.updateChild(id, request);
    }

    @PUT
    @Path("/{id}/guardians")
    public ChildView replaceGuardian(@PathParam("id") long id, @Valid LinkGuardianRequest request) {
        return students.replaceGuardian(id, request);
    }

    @POST
    @Path("/{id}/guardians")
    public ChildView linkGuardian(@PathParam("id") long id, @Valid LinkGuardianRequest request) {
        if (request.guardianId() == null) {
            throw DomainException.badRequest("O identificador do responsável é obrigatório.");
        }
        return students.linkGuardian(id, request.guardianId());
    }
}
