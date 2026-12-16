package com.eduflow.infra.attendance.persistence;

import com.eduflow.domain.attendance.AttendanceRepository;
import com.eduflow.domain.attendance.AttendanceRepository.Record;
import com.eduflow.domain.shared.Statuses.AttendanceStatus;
import com.eduflow.domain.shared.Statuses.EnrollmentStatus;
import com.eduflow.domain.shared.Statuses.SessionStatus;
import com.eduflow.infra.enrollment.persistence.EnrollmentEntity;
import com.eduflow.infra.school.persistence.ClassGroupEntity;
import com.eduflow.infra.student.persistence.ChildEntity;
import com.eduflow.infra.shared.persistence.JpaQueries;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public class JpaAttendanceRepository implements AttendanceRepository {
    private final JpaQueries jpa;

    public JpaAttendanceRepository(JpaQueries jpa) {
        this.jpa = jpa;
    }

    @Override
    public Group lockGroup(long id) {
        ClassGroupEntity group = jpa.findForUpdate(ClassGroupEntity.class, id);
        return group == null ? null : new Group(group.id, group.status);
    }

    @Override
    public boolean sessionExists(long groupId, LocalDate date) {
        return jpa.count(AttendanceSessionEntity.class, "classGroup.id = ?1 and attendanceDate = ?2", groupId, date) > 0;
    }

    @Override
    public long addSession(long groupId, LocalDate date, SessionStatus status) {
        AttendanceSessionEntity entity = new AttendanceSessionEntity();
        entity.classGroup = jpa.find(ClassGroupEntity.class, groupId);
        entity.attendanceDate = date;
        entity.status = status;
        jpa.persist(entity);
        return entity.id;
    }

    @Override
    public List<Session> sessions() {
        return jpa.list(AttendanceSessionEntity.class, "order by attendanceDate desc, id desc")
                .stream().map(this::map).toList();
    }

    @Override
    public List<Session> sessionsOn(LocalDate date) {
        return jpa.list(AttendanceSessionEntity.class, "attendanceDate = ?1", date)
                .stream().map(this::map).toList();
    }

    @Override
    public Session session(long id, boolean forUpdate) {
        AttendanceSessionEntity entity = forUpdate
                ? jpa.findForUpdate(AttendanceSessionEntity.class, id)
                : jpa.find(AttendanceSessionEntity.class, id);
        return entity == null ? null : map(entity);
    }

    @Override
    public Child child(long id) {
        ChildEntity child = jpa.find(ChildEntity.class, id);
        return child == null ? null : new Child(child.id, child.status);
    }

    @Override
    public boolean hasActiveEnrollment(long childId, long groupId, LocalDate date) {
        return jpa.count(EnrollmentEntity.class, 
                "child.id = ?1 and classGroup.id = ?2 and status = ?3 and enrollmentDate <= ?4",
                childId, groupId, EnrollmentStatus.ACTIVE, date) > 0;
    }

    @Override
    public void saveRecord(long sessionId, long childId, AttendanceStatus status, String observation) {
        AttendanceRecordEntity record = jpa.first(AttendanceRecordEntity.class, 
                "attendanceSession.id = ?1 and child.id = ?2", sessionId, childId);
        if (record == null) {
            record = new AttendanceRecordEntity();
            record.attendanceSession = jpa.find(AttendanceSessionEntity.class, sessionId);
            record.child = jpa.find(ChildEntity.class, childId);
        }
        record.attendanceStatus = status;
        record.observation = observation;
        jpa.persist(record);
    }

    @Override
    public void setSessionStatus(long id, SessionStatus status) {
        AttendanceSessionEntity session = jpa.find(AttendanceSessionEntity.class, id);
        session.status = status;
    }

    private Session map(AttendanceSessionEntity entity) {
        List<Record> records = jpa.list(AttendanceRecordEntity.class, 
                "attendanceSession.id = ?1 order by child.fullName", entity.id).stream()
                .map(record -> new Record(record.id, record.child.id, record.child.fullName,
                        record.attendanceStatus, record.observation))
                .toList();
        return new Session(entity.id, entity.classGroup.id, entity.classGroup.name,
                entity.attendanceDate, entity.status, records);
    }
}
