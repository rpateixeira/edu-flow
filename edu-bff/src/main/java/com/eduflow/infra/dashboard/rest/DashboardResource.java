package com.eduflow.infra.dashboard.rest;

import com.eduflow.infra.dashboard.application.DashboardApplicationService;
import com.eduflow.infra.shared.rest.dto.ApiDtos.AttendanceSummary;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ClassCapacitySummary;
import com.eduflow.infra.shared.rest.dto.ApiDtos.DashboardOverview;
import com.eduflow.infra.shared.rest.dto.ApiDtos.EnrollmentSummary;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.time.LocalDate;
import java.util.List;

@Path("/api/v1/dashboard")
@Produces(MediaType.APPLICATION_JSON)
public class DashboardResource {
    @Inject
    DashboardApplicationService dashboard;

    @GET
    @Path("/overview")
    public DashboardOverview overview() {
        return dashboard.overview();
    }

    @GET
    @Path("/enrollment-summary")
    public EnrollmentSummary enrollmentSummary() {
        return dashboard.enrollmentSummary();
    }

    @GET
    @Path("/attendance-summary")
    public AttendanceSummary attendanceSummary(@QueryParam("date") LocalDate date) {
        return dashboard.attendanceSummary(date);
    }

    @GET
    @Path("/class-capacity")
    public List<ClassCapacitySummary> classCapacity() {
        return dashboard.classCapacity();
    }
}
