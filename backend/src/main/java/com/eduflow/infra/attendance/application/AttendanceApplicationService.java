package com.eduflow.infra.attendance.application;

import com.eduflow.domain.attendance.AttendanceRepository;
import com.eduflow.domain.attendance.AttendanceService;
import com.eduflow.domain.attendance.AttendanceService.RecordInput;
import com.eduflow.infra.shared.rest.dto.ApiDtos.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class AttendanceApplicationService {
    private final AttendanceService service;

    @Inject
    public AttendanceApplicationService(AttendanceRepository repository) {
        service = new AttendanceService(repository);
    }

    @Transactional
    public AttendanceSessionView open(AttendanceSessionRequest request) {
        return view(service.open(request.classGroupId(), request.attendanceDate()));
    }

    @Transactional
    public List<AttendanceSessionView> search() {
        return service.search().stream().map(this::view).toList();
    }

    @Transactional
    public AttendanceSessionView get(long id) {
        return view(service.get(id));
    }

    @Transactional
    public AttendanceSessionView saveRecords(long id, List<AttendanceRecordRequest> requests) {
        return view(service.saveRecords(id, requests.stream()
                .map(request -> new RecordInput(request.childId(), request.attendanceStatus(), request.observation()))
                .toList()));
    }

    @Transactional
    public AttendanceSessionView close(long id) {
        return view(service.close(id));
    }

    @Transactional
    public AttendanceSummary summary(LocalDate date) {
        AttendanceService.Summary summary = service.summary(date);
        return new AttendanceSummary(summary.date(), summary.sessions(), summary.present(), summary.absent(),
                summary.justified(), summary.late(), summary.rate());
    }

    private AttendanceSessionView view(AttendanceRepository.Session session) {
        return new AttendanceSessionView(session.id(), session.groupId(), session.groupName(), session.date(),
                session.status(), session.records().stream()
                        .map(record -> new AttendanceRecordView(record.id(), record.childId(), record.childName(),
                                record.status(), record.observation()))
                        .toList());
    }
}
