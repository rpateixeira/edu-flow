package com.eduflow.infra.dashboard.application;

import com.eduflow.domain.attendance.AttendanceRepository;
import com.eduflow.domain.attendance.AttendanceService;
import com.eduflow.domain.dashboard.DashboardService;
import com.eduflow.domain.enrollment.EnrollmentRepository;
import com.eduflow.domain.school.SchoolRepository;
import com.eduflow.infra.shared.rest.dto.ApiDtos.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class DashboardApplicationService {
    private final DashboardService service;

    @Inject
    public DashboardApplicationService(EnrollmentRepository enrollments, SchoolRepository school, AttendanceRepository attendance) {
        service = new DashboardService(enrollments, school, attendance);
    }

    @Transactional
    public DashboardOverview overview() {
        DashboardService.Overview overview = service.overview();
        return new DashboardOverview(overview.enrolledChildren(), overview.pendingEnrollments(), overview.classOccupancy(),
                overview.availablePlaces(), overview.dailyAttendanceRate(), overview.classesWithoutAttendance());
    }

    @Transactional
    public EnrollmentSummary enrollmentSummary() {
        return new EnrollmentSummary(service.enrollmentSummary());
    }

    @Transactional
    public AttendanceSummary attendanceSummary(LocalDate date) {
        AttendanceService.Summary summary = service.attendanceSummary(date);
        return new AttendanceSummary(summary.date(), summary.sessions(), summary.present(), summary.absent(),
                summary.justified(), summary.late(), summary.rate());
    }

    @Transactional
    public List<ClassCapacitySummary> classCapacity() {
        return service.classCapacity().stream().map(group -> new ClassCapacitySummary(
                group.id(), group.name(), group.capacity(), group.occupied(), group.available())).toList();
    }
}
