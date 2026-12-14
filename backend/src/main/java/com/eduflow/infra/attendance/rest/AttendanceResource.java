package com.eduflow.infra.attendance.rest;

import com.eduflow.infra.attendance.application.AttendanceApplicationService;
import com.eduflow.infra.shared.rest.dto.ApiDtos.AttendanceRecordRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.AttendanceSessionRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.AttendanceSessionView;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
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

@Path("/api/v1/attendance-sessions")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AttendanceResource {
    @Inject
    AttendanceApplicationService attendance;

    @POST
    public Response open(@Valid AttendanceSessionRequest request) {
        AttendanceSessionView session = attendance.open(request);
        return Response.created(URI.create("/api/v1/attendance-sessions/" + session.id()))
                .entity(session)
                .build();
    }

    @GET
    public List<AttendanceSessionView> search() {
        return attendance.search();
    }

    @GET
    @Path("/{id}")
    public AttendanceSessionView get(@PathParam("id") long id) {
        return attendance.get(id);
    }

    @PUT
    @Path("/{id}/records")
    public AttendanceSessionView saveRecords(
            @PathParam("id") long id,
            List<@NotNull @Valid AttendanceRecordRequest> requests) {
        return attendance.saveRecords(id, requests);
    }

    @POST
    @Path("/{id}/close")
    public Response close(@PathParam("id") long id) {
        attendance.close(id);
        return Response.noContent().build();
    }
}
