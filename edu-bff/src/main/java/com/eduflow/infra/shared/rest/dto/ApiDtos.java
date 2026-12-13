package com.eduflow.infra.shared.rest.dto;

import com.eduflow.domain.shared.Statuses.ActiveStatus;
import com.eduflow.domain.shared.Statuses.AttendanceStatus;
import com.eduflow.domain.shared.Statuses.EnrollmentStatus;
import com.eduflow.domain.shared.Statuses.SessionStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class ApiDtos {
    private ApiDtos() {
    }

    public record ChildRequest(
            @NotBlank String fullName,
            @NotNull @PastOrPresent LocalDate birthDate,
            ActiveStatus status) {
    }

    public record GuardianRequest(
            @NotBlank String fullName,
            @NotBlank String relationship,
            @NotBlank String phone,
            @Email String email) {
    }

    public record LinkGuardianRequest(@NotNull Long guardianId) {
    }

    public record GuardianSummary(Long id, String fullName, String relationship) {
    }

    public record GuardianListItem(Long id, String fullName, String relationship) {
    }

    public record ChildListItem(
            Long id,
            String fullName,
            LocalDate birthDate,
            ActiveStatus status,
            String classGroupName,
            EnrollmentStatus enrollmentStatus) {
    }

    public record ChildView(
            Long id,
            String fullName,
            LocalDate birthDate,
            ActiveStatus status,
            String classGroupName,
            EnrollmentStatus enrollmentStatus,
            List<GuardianSummary> guardians) {
    }

    public record GuardianView(
            Long id,
            String fullName,
            String relationship,
            String phone,
            String email,
            List<ChildListItem> children) {
    }

    public record SchoolUnitRequest(@NotBlank String name, String address, ActiveStatus status) {
    }

    public record SchoolUnitView(Long id, String name, String address, ActiveStatus status) {
    }

    public record ClassroomRequest(
            @NotBlank String name,
            @NotNull @Min(1) Integer capacity,
            @NotNull Long schoolUnitId) {
    }

    public record ClassroomView(
            Long id,
            String name,
            Integer capacity,
            Long schoolUnitId,
            String schoolUnitName) {
    }

    public record ClassGroupRequest(
            @NotBlank String name,
            @NotBlank String educationalStage,
            @NotNull @Min(2000) Integer academicYear,
            @NotNull @Min(1) Integer capacity,
            @NotNull Long classroomId) {
    }

    public record ClassGroupView(
            Long id,
            String name,
            String educationalStage,
            Integer academicYear,
            Integer capacity,
            Long classroomId,
            String classroomName,
            String schoolUnitName,
            ActiveStatus status,
            long occupied,
            long available) {
    }

    public record StaffRequest(
            @NotBlank String fullName,
            @NotBlank String professionalRole,
            ActiveStatus status) {
    }

    public record StaffView(Long id, String fullName, String professionalRole, ActiveStatus status) {
    }

    public record StaffAssignmentRequest(
            @NotNull Long staffMemberId,
            @NotBlank String assignmentRole) {
    }

    public record StaffAssignmentView(
            Long id,
            Long staffMemberId,
            String staffMemberName,
            Long classGroupId,
            String assignmentRole) {
    }

    public record EnrollmentRequest(
            @NotNull Long childId,
            @NotNull Long classGroupId,
            @NotNull @Min(2000) Integer academicYear) {
    }

    public record TransferRequest(
            @NotNull Long classGroupId,
            @NotNull @Min(2000) Integer academicYear) {
    }

    public record EnrollmentView(
            Long id,
            Long childId,
            String childName,
            Long classGroupId,
            String classGroupName,
            Integer academicYear,
            LocalDate enrollmentDate,
            EnrollmentStatus status) {
    }

    public record AttendanceSessionRequest(
            @NotNull Long classGroupId,
            @NotNull @PastOrPresent LocalDate attendanceDate) {
    }

    public record AttendanceRecordRequest(
            @NotNull Long childId,
            @NotNull AttendanceStatus attendanceStatus,
            @Size(max = 500) String observation) {
    }

    public record AttendanceRecordView(
            Long id,
            Long childId,
            String childName,
            AttendanceStatus attendanceStatus,
            String observation) {
    }

    public record AttendanceSessionView(
            Long id,
            Long classGroupId,
            String classGroupName,
            LocalDate attendanceDate,
            SessionStatus status,
            List<AttendanceRecordView> records) {
    }

    public record DailyClassRecordRequest(
            @NotNull Long classGroupId,
            @NotNull Long staffMemberId,
            @NotNull @PastOrPresent LocalDate recordDate,
            @NotBlank @Size(max = 4000) String activities,
            @Size(max = 1000) String observations) {
    }

    public record DailyClassRecordView(
            Long id,
            Long classGroupId,
            String classGroupName,
            Long staffMemberId,
            String staffMemberName,
            LocalDate recordDate,
            String activities,
            String observations) {
    }

    public record ChildDailyNoteRequest(
            @NotNull Long classGroupId,
            @NotNull Long staffMemberId,
            @NotNull @PastOrPresent LocalDate recordDate,
            @NotBlank @Size(max = 500) String description) {
    }

    public record ChildDailyNoteView(
            Long id,
            Long childId,
            String childName,
            Long classGroupId,
            Long staffMemberId,
            String staffMemberName,
            LocalDate recordDate,
            String description) {
    }

    public record DashboardOverview(
            long enrolledChildren,
            long pendingEnrollments,
            int classOccupancy,
            long availablePlaces,
            int dailyAttendanceRate,
            long classesWithoutAttendance) {
    }

    public record EnrollmentSummary(Map<String, Long> counts) {
    }

    public record AttendanceSummary(
            LocalDate attendanceDate,
            long sessions,
            long present,
            long absent,
            long justifiedAbsence,
            long late,
            int attendanceRate) {
    }

    public record ClassCapacitySummary(
            Long classGroupId,
            String classGroupName,
            int capacity,
            long occupied,
            long available) {
    }

    public record ApiError(String code, String message, String timestamp) {
    }
}
