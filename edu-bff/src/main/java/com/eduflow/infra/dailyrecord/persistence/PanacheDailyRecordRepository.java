package com.eduflow.infra.dailyrecord.persistence;

import com.eduflow.domain.dailyrecord.DailyRecordRepository;
import com.eduflow.domain.shared.Statuses.EnrollmentStatus;
import com.eduflow.infra.enrollment.persistence.EnrollmentEntity;
import com.eduflow.infra.school.persistence.ClassGroupEntity;
import com.eduflow.infra.school.persistence.StaffAssignmentEntity;
import com.eduflow.infra.school.persistence.StaffMemberEntity;
import com.eduflow.infra.student.persistence.ChildEntity;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class PanacheDailyRecordRepository implements DailyRecordRepository {
    @Override
    public Person group(long id) {
        ClassGroupEntity group = ClassGroupEntity.findById(id);
        return group == null ? null : new Person(group.id, group.status);
    }

    @Override
    public Person staff(long id) {
        StaffMemberEntity staff = StaffMemberEntity.findById(id);
        return staff == null ? null : new Person(staff.id, staff.status);
    }

    @Override
    public Person child(long id) {
        ChildEntity child = ChildEntity.findById(id);
        return child == null ? null : new Person(child.id, child.status);
    }

    @Override
    public boolean assigned(long staffId, long groupId) {
        return StaffAssignmentEntity.count("staffMember.id = ?1 and classGroup.id = ?2", staffId, groupId) > 0;
    }

    @Override
    public boolean enrolled(long childId, long groupId, LocalDate date) {
        return EnrollmentEntity.count("child.id = ?1 and classGroup.id = ?2 and status = ?3 and enrollmentDate <= ?4",
                childId, groupId, EnrollmentStatus.ACTIVE, date) > 0;
    }

    @Override
    public List<ClassRecord> classRecords() {
        return DailyClassRecordEntity.<DailyClassRecordEntity>list("order by recordDate desc, id desc")
                .stream().map(this::classRecord).toList();
    }

    @Override
    public List<ChildNote> childNotes(long childId) {
        return ChildDailyNoteEntity.<ChildDailyNoteEntity>list("child.id = ?1 order by recordDate desc, id desc", childId)
                .stream().map(this::childNote).toList();
    }

    @Override
    public ClassRecord addClassRecord(long groupId, long staffId, LocalDate date, String activities, String observations) {
        DailyClassRecordEntity entity = new DailyClassRecordEntity();
        entity.classGroup = ClassGroupEntity.findById(groupId);
        entity.staffMember = StaffMemberEntity.findById(staffId);
        entity.recordDate = date;
        entity.activities = activities;
        entity.observations = observations;
        entity.persist();
        return classRecord(entity);
    }

    @Override
    public ChildNote addChildNote(long childId, long groupId, long staffId, LocalDate date, String description) {
        ChildDailyNoteEntity entity = new ChildDailyNoteEntity();
        entity.child = ChildEntity.findById(childId);
        entity.classGroup = ClassGroupEntity.findById(groupId);
        entity.staffMember = StaffMemberEntity.findById(staffId);
        entity.recordDate = date;
        entity.description = description;
        entity.persist();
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
