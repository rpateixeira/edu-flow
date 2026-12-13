package com.eduflow.infra.school.rest;

import com.eduflow.infra.school.application.SchoolApplicationService;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ClassGroupRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ClassGroupView;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ClassroomRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ClassroomView;
import com.eduflow.infra.shared.rest.dto.ApiDtos.SchoolUnitRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.SchoolUnitView;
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

@Path("/api/v1")
@Produces(MediaType.APPLICATION_JSON)
public class SchoolResource {
    @Inject
    SchoolApplicationService school;

    @GET
    @Path("/school-units")
    public List<SchoolUnitView> listUnits() {
        return school.listUnits();
    }

    @POST
    @Path("/school-units")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createUnit(@Valid SchoolUnitRequest request) {
        SchoolUnitView unit = school.createUnit(request);
        return Response.created(URI.create("/api/v1/school-units/" + unit.id())).entity(unit).build();
    }

    @GET
    @Path("/classrooms")
    public List<ClassroomView> listClassrooms() {
        return school.listClassrooms();
    }

    @POST
    @Path("/classrooms")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createClassroom(@Valid ClassroomRequest request) {
        ClassroomView classroom = school.createClassroom(request);
        return Response.created(URI.create("/api/v1/classrooms/" + classroom.id()))
                .entity(classroom)
                .build();
    }

    @PUT
    @Path("/classrooms/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public ClassroomView updateClassroom(@PathParam("id") long id, @Valid ClassroomRequest request) {
        return school.updateClassroom(id, request);
    }

    @GET
    @Path("/class-groups")
    public List<ClassGroupView> listClassGroups() {
        return school.listClassGroups();
    }

    @GET
    @Path("/class-groups/active")
    public List<ClassGroupView> listActiveClassGroups() {
        return school.listActiveClassGroups();
    }

    @POST
    @Path("/class-groups")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createClassGroup(@Valid ClassGroupRequest request) {
        ClassGroupView group = school.createClassGroup(request);
        return Response.created(URI.create("/api/v1/class-groups/" + group.id())).entity(group).build();
    }

    @PUT
    @Path("/class-groups/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public ClassGroupView updateClassGroup(@PathParam("id") long id, @Valid ClassGroupRequest request) {
        return school.updateClassGroup(id, request);
    }

    @POST
    @Path("/class-groups/{id}/staff-assignments")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response assignStaff(@PathParam("id") long id, @Valid com.eduflow.infra.shared.rest.dto.ApiDtos.StaffAssignmentRequest request) {
        var assignment = school.assignStaff(id, request);
        return Response.created(URI.create("/api/v1/class-groups/" + id + "/staff-assignments/" + assignment.id()))
                .entity(assignment)
                .build();
    }

    @POST
    @Path("/class-groups/{id}/activate")
    public ClassGroupView activate(@PathParam("id") long id) {
        return school.activateClassGroup(id);
    }
}
