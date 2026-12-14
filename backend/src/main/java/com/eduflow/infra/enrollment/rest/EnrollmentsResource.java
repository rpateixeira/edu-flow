package com.eduflow.infra.enrollment.rest;

import com.eduflow.infra.enrollment.application.EnrollmentApplicationService;
import com.eduflow.infra.shared.rest.dto.ApiDtos.EnrollmentRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.EnrollmentView;
import com.eduflow.infra.shared.rest.dto.ApiDtos.TransferRequest;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;

@Path("/api/v1/enrollments")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class EnrollmentsResource {
    @Inject
    EnrollmentApplicationService enrollments;

    @GET
    public List<EnrollmentView> search() {
        return enrollments.search();
    }

    @POST
    public Response enroll(@Valid EnrollmentRequest request) {
        EnrollmentView enrollment = enrollments.enroll(request);
        return Response.created(URI.create("/api/v1/enrollments/" + enrollment.id()))
                .entity(enrollment)
                .build();
    }

    @GET
    @Path("/{id}")
    public EnrollmentView get(@PathParam("id") long id) {
        return enrollments.get(id);
    }

    @POST
    @Path("/{id}/transfer")
    public EnrollmentView transfer(@PathParam("id") long id, @Valid TransferRequest request) {
        return enrollments.transfer(id, request);
    }

    @POST
    @Path("/{id}/cancel")
    public Response cancel(@PathParam("id") long id) {
        enrollments.cancel(id);
        return Response.noContent().build();
    }

    @POST
    @Path("/{id}/complete")
    public EnrollmentView complete(@PathParam("id") long id) {
        return enrollments.complete(id);
    }
}
