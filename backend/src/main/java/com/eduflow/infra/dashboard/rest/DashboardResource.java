package com.eduflow.infra.dashboard.rest;

import com.eduflow.infra.dashboard.application.DashboardApplicationService;
import com.eduflow.infra.shared.rest.dto.ApiDtos.AttendanceSummary;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ClassCapacitySummary;
import com.eduflow.infra.shared.rest.dto.ApiDtos.DashboardOverview;
import com.eduflow.infra.shared.rest.dto.ApiDtos.EnrollmentSummary;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardResource {
    private final DashboardApplicationService dashboard;

    public DashboardResource(DashboardApplicationService dashboard) {
        this.dashboard = dashboard;
    }

    @GetMapping("/overview")
    public DashboardOverview overview() {
        return dashboard.overview();
    }

    @GetMapping("/enrollment-summary")
    public EnrollmentSummary enrollmentSummary() {
        return dashboard.enrollmentSummary();
    }

    @GetMapping("/attendance-summary")
    public AttendanceSummary attendanceSummary(@RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return dashboard.attendanceSummary(date);
    }

    @GetMapping("/class-capacity")
    public List<ClassCapacitySummary> classCapacity() {
        return dashboard.classCapacity();
    }
}
