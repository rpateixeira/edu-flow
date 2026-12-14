package com.eduflow.infra.attendance.persistence;

import com.eduflow.domain.attendance.AttendanceRepository;
import com.eduflow.domain.attendance.AttendanceRepository.Record;
import com.eduflow.domain.shared.Statuses.AttendanceStatus;
import com.eduflow.domain.shared.Statuses.EnrollmentStatus;
import com.eduflow.domain.shared.Statuses.SessionStatus;
import com.eduflow.infra.enrollment.persistence.EnrollmentEntity;
import com.eduflow.infra.school.persistence.ClassGroupEntity;
import com.eduflow.infra.student.persistence.ChildEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class PanacheAttendanceRepository implements AttendanceRepository {
    @Override
    public Group lockGroup(long id) {
        ClassGroupEntity group = ClassGroupEntity.<ClassGroupEntity>find("id = ?1", id)
                .withLock(LockModeType.PESSIMISTIC_WRITE).firstResult();
        return group == null ? null : new Group(group.id, group.status);
    }

    @Override
    public boolean sessionExists(long groupId, LocalDate date) {
        return AttendanceSessionEntity.count("classGroup.id = ?1 and attendanceDate = ?2", groupId, date) > 0;
    }

    @Override
    public long addSession(long groupId, LocalDate date, SessionStatus status) {
        AttendanceSessionEntity entity = new AttendanceSessionEntity();
        entity.classGroup = ClassGroupEntity.findById(groupId);
        entity.attendanceDate = date;
        entity.status = status;
        entity.persist();
        return entity.id;
    }

    @Override
    public List<Session> sessions() {
        return AttendanceSessionEntity.<AttendanceSessionEntity>list("order by attendanceDate desc, id desc")
                .stream().map(this::map).toList();
    }

    @Override
    public List<Session> sessionsOn(LocalDate date) {
        return AttendanceSessionEntity.<AttendanceSessionEntity>list("attendanceDate = ?1", date)
                .stream().map(this::map).toList();
    }

    @Override
    public Session session(long id, boolean forUpdate) {
        AttendanceSessionEntity entity = forUpdate
                ? AttendanceSessionEntity.<AttendanceSessionEntity>find("id = ?1", id)
                        .withLock(LockModeType.PESSIMISTIC_WRITE).firstResult()
                : AttendanceSessionEntity.findById(id);
        return entity == null ? null : map(entity);
    }

    @Override
    public Child child(long id) {
        ChildEntity child = ChildEntity.findById(id);
        return child == null ? null : new Child(child.id, child.status);
    }

    @Override
    public boolean hasActiveEnrollment(long childId, long groupId, LocalDate date) {
        return EnrollmentEntity.count(
                "child.id = ?1 and classGroup.id = ?2 and status = ?3 and enrollmentDate <= ?4",
                childId, groupId, EnrollmentStatus.ACTIVE, date) > 0;
    }

    @Override
    public void saveRecord(long sessionId, long childId, AttendanceStatus status, String observation) {
        AttendanceRecordEntity record = AttendanceRecordEntity.<AttendanceRecordEntity>find(
                "attendanceSession.id = ?1 and child.id = ?2", sessionId, childId).firstResult();
        if (record == null) {
            record = new AttendanceRecordEntity();
            record.attendanceSession = AttendanceSessionEntity.findById(sessionId);
            record.child = ChildEntity.findById(childId);
        }
        record.attendanceStatus = status;
        record.observation = observation;
        record.persist();
    }

    @Override
    public void setSessionStatus(long id, SessionStatus status) {
        AttendanceSessionEntity session = AttendanceSessionEntity.findById(id);
        session.status = status;
    }

    private Session map(AttendanceSessionEntity entity) {
        List<Record> records = AttendanceRecordEntity.<AttendanceRecordEntity>list(
                "attendanceSession.id = ?1 order by child.fullName", entity.id).stream()
                .map(record -> new Record(record.id, record.child.id, record.child.fullName,
                        record.attendanceStatus, record.observation))
                .toList();
        return new Session(entity.id, entity.classGroup.id, entity.classGroup.name,
                entity.attendanceDate, entity.status, records);
    }
}
