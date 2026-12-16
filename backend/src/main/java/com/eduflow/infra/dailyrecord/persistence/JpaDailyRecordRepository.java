package com.eduflow.infra.dailyrecord.persistence;

import com.eduflow.domain.dailyrecord.DailyRecordRepository;
import com.eduflow.domain.shared.Statuses.EnrollmentStatus;
import com.eduflow.infra.enrollment.persistence.EnrollmentEntity;
import com.eduflow.infra.school.persistence.ClassGroupEntity;
import com.eduflow.infra.school.persistence.StaffAssignmentEntity;
import com.eduflow.infra.school.persistence.StaffMemberEntity;
import com.eduflow.infra.student.persistence.ChildEntity;
import com.eduflow.infra.shared.persistence.JpaQueries;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public class JpaDailyRecordRepository implements DailyRecordRepository {
    private final JpaQueries jpa;

    public JpaDailyRecordRepository(JpaQueries jpa) {
        this.jpa = jpa;
    }

    @Override
    public Person group(long id) {
        ClassGroupEntity group = jpa.find(ClassGroupEntity.class, id);
        return group == null ? null : new Person(group.id, group.status);
    }

    @Override
    public Person staff(long id) {
        StaffMemberEntity staff = jpa.find(StaffMemberEntity.class, id);
        return staff == null ? null : new Person(staff.id, staff.status);
    }

    @Override
    public Person child(long id) {
        ChildEntity child = jpa.find(ChildEntity.class, id);
        return child == null ? null : new Person(child.id, child.status);
    }

    @Override
    public boolean assigned(long staffId, long groupId) {
        return jpa.count(StaffAssignmentEntity.class, "staffMember.id = ?1 and classGroup.id = ?2", staffId, groupId) > 0;
    }

    @Override
    public boolean enrolled(long childId, long groupId, LocalDate date) {
        return jpa.count(EnrollmentEntity.class, "child.id = ?1 and classGroup.id = ?2 and status = ?3 and enrollmentDate <= ?4",
                childId, groupId, EnrollmentStatus.ACTIVE, date) > 0;
    }

    @Override
    public List<ClassRecord> classRecords() {
        return jpa.list(DailyClassRecordEntity.class, "order by recordDate desc, id desc")
                .stream().map(this::classRecord).toList();
    }

    @Override
    public List<ChildNote> childNotes(long childId) {
        return jpa.list(ChildDailyNoteEntity.class, "child.id = ?1 order by recordDate desc, id desc", childId)
                .stream().map(this::childNote).toList();
    }

    @Override
    public ClassRecord addClassRecord(long groupId, long staffId, LocalDate date, String activities, String observations) {
        DailyClassRecordEntity entity = new DailyClassRecordEntity();
        entity.classGroup = jpa.find(ClassGroupEntity.class, groupId);
        entity.staffMember = jpa.find(StaffMemberEntity.class, staffId);
        entity.recordDate = date;
        entity.activities = activities;
        entity.observations = observations;
        jpa.persist(entity);
        return classRecord(entity);
    }

    @Override
    public ChildNote addChildNote(long childId, long groupId, long staffId, LocalDate date, String description) {
        ChildDailyNoteEntity entity = new ChildDailyNoteEntity();
        entity.child = jpa.find(ChildEntity.class, childId);
        entity.classGroup = jpa.find(ClassGroupEntity.class, groupId);
        entity.staffMember = jpa.find(StaffMemberEntity.class, staffId);
        entity.recordDate = date;
        entity.description = description;
        jpa.persist(entity);
        return childNote(entity);
    }

    private ClassRecord classRecord(DailyClassRecordEntity entity) {
        return new ClassRecord(entity.id, entity.classGroup.id, entity.classGroup.name, entity.staffMember.id,
                entity.staffMember.fullName, entity.recordDate, entity.activities, entity.observations);
    }

    private ChildNote childNote(ChildDailyNoteEntity entity) {
        return new ChildNote(entity.id, entity.child.id, entity.child.fullName, entity.classGroup.id,
                entity.staffMember.id, entity.staffMember.fullName, entity.recordDate, entity.description);
    }
}
