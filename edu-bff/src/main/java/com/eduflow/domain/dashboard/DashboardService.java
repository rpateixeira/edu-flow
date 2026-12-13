package com.eduflow.domain.dashboard;

import com.eduflow.domain.attendance.AttendanceRepository;
import com.eduflow.domain.attendance.AttendanceService;
import com.eduflow.domain.enrollment.EnrollmentRepository;
import com.eduflow.domain.school.SchoolRepository;
import com.eduflow.domain.shared.Statuses.ActiveStatus;
import com.eduflow.domain.shared.Statuses.AttendanceStatus;
import com.eduflow.domain.shared.Statuses.EnrollmentStatus;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class DashboardService {
    public record Overview(long enrolledChildren, long pendingEnrollments, int classOccupancy, long availablePlaces,
                           int dailyAttendanceRate, long classesWithoutAttendance) {
    }

    private final EnrollmentRepository enrollments;
    private final SchoolRepository school;
    private final AttendanceRepository attendance;

    public DashboardService(EnrollmentRepository enrollments, SchoolRepository school, AttendanceRepository attendance) {
        this.enrollments = Objects.requireNonNull(enrollments);
        this.school = Objects.requireNonNull(school);
        this.attendance = Objects.requireNonNull(attendance);
    }

    public Overview overview() {
        long activeEnrollments = enrollments.countByStatus(EnrollmentStatus.ACTIVE);
        long pendingEnrollments = enrollments.countByStatus(EnrollmentStatus.PENDING);
        List<SchoolRepository.Group> groups = activeGroups();
        long capacity = groups.stream().mapToLong(SchoolRepository.Group::capacity).sum();
        long occupied = groups.stream().mapToLong(SchoolRepository.Group::occupied).sum();
        long available = Math.max(0, capacity - occupied);
        int occupancyRate = capacity == 0 ? 0 : (int) Math.round(occupied * 100.0 / capacity);

        List<AttendanceRepository.Session> sessions = attendance.sessionsOn(LocalDate.now());
        List<AttendanceRepository.Record> records = sessions.stream().flatMap(session -> session.records().stream()).toList();
        long attended = records.stream().filter(record -> record.status() == AttendanceStatus.PRESENT
                || record.status() == AttendanceStatus.LATE).count();
        int attendanceRate = records.isEmpty() ? 0 : (int) Math.round(attended * 100.0 / records.size());
        long recordedGroups = sessions.stream().map(AttendanceRepository.Session::groupId).distinct().count();
        return new Overview(activeEnrollments, pendingEnrollments, occupancyRate, available, attendanceRate,
                Math.max(0, groups.size() - recordedGroups));
    }

    public Map<String, Long> enrollmentSummary() {
        Map<String, Long> result = new LinkedHashMap<>();
        for (EnrollmentStatus status : EnrollmentStatus.values()) {
            result.put(status.name(), enrollments.countByStatus(status));
        }
        return result;
    }

    public AttendanceService.Summary attendanceSummary(LocalDate date) {
        return new AttendanceService(attendance).summary(date);
    }

    public List<SchoolRepository.Group> classCapacity() {
        return activeGroups().stream().sorted(Comparator.comparing(SchoolRepository.Group::name)).toList();
    }

    private List<SchoolRepository.Group> activeGroups() {
        return school.groups().stream().filter(group -> group.status() == ActiveStatus.ACTIVE).toList();
    }
}
