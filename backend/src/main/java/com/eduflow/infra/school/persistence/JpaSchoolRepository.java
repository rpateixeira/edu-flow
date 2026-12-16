package com.eduflow.infra.school.persistence;

import com.eduflow.domain.school.SchoolRepository;
import com.eduflow.domain.shared.ClassCapacity;
import com.eduflow.domain.shared.Statuses.ActiveStatus;
import com.eduflow.domain.shared.Statuses.EnrollmentStatus;
import com.eduflow.infra.enrollment.persistence.EnrollmentEntity;
import com.eduflow.infra.shared.persistence.JpaQueries;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class JpaSchoolRepository implements SchoolRepository {
    private final JpaQueries jpa;

    public JpaSchoolRepository(JpaQueries jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Unit> units() {
        return jpa.list(SchoolUnitEntity.class, "order by name").stream().map(this::unit).toList();
    }

    @Override
    public Unit unit(long id) {
        SchoolUnitEntity entity = jpa.find(SchoolUnitEntity.class, id);
        return entity == null ? null : unit(entity);
    }

    @Override
    public Unit addUnit(String name, String address, ActiveStatus status) {
        SchoolUnitEntity entity = new SchoolUnitEntity();
        entity.name = name;
        entity.address = address;
        entity.status = status;
        jpa.persist(entity);
        return unit(entity);
    }

    @Override
    public List<Classroom> classrooms() {
        return jpa.list(ClassroomEntity.class, "order by name").stream().map(this::classroom).toList();
    }

    @Override
    public Classroom classroom(long id) {
        ClassroomEntity entity = jpa.find(ClassroomEntity.class, id);
        return entity == null ? null : classroom(entity);
    }

    @Override
    public Classroom addClassroom(String name, int capacity, long unitId) {
        ClassroomEntity entity = new ClassroomEntity();
        entity.name = name;
        entity.capacity = capacity;
        entity.schoolUnit = jpa.find(SchoolUnitEntity.class, unitId);
        jpa.persist(entity);
        return classroom(entity);
    }

    @Override
    public Classroom updateClassroom(long id, String name, int capacity, long unitId) {
        ClassroomEntity entity = jpa.find(ClassroomEntity.class, id);
        entity.name = name;
        entity.capacity = capacity;
        entity.schoolUnit = jpa.find(SchoolUnitEntity.class, unitId);
        return classroom(entity);
    }

    @Override
    public int largestGroupCapacity(long classroomId) {
        return jpa.list(ClassGroupEntity.class, "classroom.id = ?1", classroomId).stream()
                .mapToInt(group -> group.capacity).max().orElse(0);
    }

    @Override
    public List<Group> groups() {
        return jpa.list(ClassGroupEntity.class, "order by academicYear desc, name")
                .stream().map(this::group).toList();
    }

    @Override
    public List<Group> activeGroups() {
        return jpa.list(ClassGroupEntity.class, "status = ?1 order by academicYear desc, name", ActiveStatus.ACTIVE)
                .stream().map(this::group).toList();
    }

    @Override
    public Group group(long id) {
        ClassGroupEntity entity = jpa.find(ClassGroupEntity.class, id);
        return entity == null ? null : group(entity);
    }

    @Override
    public Group addGroup(String name, String stage, int year, int capacity, long classroomId) {
        ClassGroupEntity entity = new ClassGroupEntity();
        entity.name = name;
        entity.educationalStage = stage;
        entity.academicYear = year;
        entity.capacity = capacity;
        entity.classroom = jpa.find(ClassroomEntity.class, classroomId);
        entity.status = ActiveStatus.INACTIVE;
        jpa.persist(entity);
        return group(entity);
    }

    @Override
    public Group groupForUpdate(long id) {
        ClassGroupEntity entity = jpa.findForUpdate(ClassGroupEntity.class, id);
        return entity == null ? null : group(entity);
    }

    @Override
    public Group updateGroup(long id, String name, String stage, int year, int capacity, long classroomId) {
        ClassGroupEntity entity = jpa.find(ClassGroupEntity.class, id);
        entity.name = name;
        entity.educationalStage = stage;
        entity.academicYear = year;
        entity.capacity = capacity;
        entity.classroom = jpa.find(ClassroomEntity.class, classroomId);
        return group(entity);
    }

    @Override
    public List<Staff> staffMembers() {
        return jpa.list(StaffMemberEntity.class, "order by fullName").stream().map(this::staff).toList();
    }

    @Override
    public Staff staff(long id) {
        StaffMemberEntity entity = jpa.find(StaffMemberEntity.class, id);
        return entity == null ? null : staff(entity);
    }

    @Override
    public Staff addStaff(String name, String role, ActiveStatus status) {
        StaffMemberEntity entity = new StaffMemberEntity();
        entity.fullName = name;
        entity.professionalRole = role;
        entity.status = status;
        jpa.persist(entity);
        return staff(entity);
    }

    @Override
    public boolean assigned(long staffId, long groupId) {
        return jpa.count(StaffAssignmentEntity.class, "staffMember.id = ?1 and classGroup.id = ?2", staffId, groupId) > 0;
    }

    @Override
    public Assignment addAssignment(long staffId, long groupId, String role) {
        StaffAssignmentEntity entity = new StaffAssignmentEntity();
        entity.staffMember = jpa.find(StaffMemberEntity.class, staffId);
        entity.classGroup = jpa.find(ClassGroupEntity.class, groupId);
        entity.assignmentRole = role;
        jpa.persist(entity);
        return new Assignment(entity.id, entity.staffMember.id, entity.staffMember.fullName, entity.classGroup.id, role);
    }

    @Override
    public boolean hasResponsibleStaff(long groupId) {
        return jpa.count(StaffAssignmentEntity.class, 
                "classGroup.id = ?1 and lower(assignmentRole) = ?2 and staffMember.status = ?3",
                groupId, "responsible", ActiveStatus.ACTIVE) > 0;
    }

    @Override
    public void activate(long groupId) {
        ClassGroupEntity entity = jpa.find(ClassGroupEntity.class, groupId);
        entity.status = ActiveStatus.ACTIVE;
    }

    private Unit unit(SchoolUnitEntity entity) {
        return new Unit(entity.id, entity.name, entity.address, entity.status);
    }

    private Classroom classroom(ClassroomEntity entity) {
        return new Classroom(entity.id, entity.name, entity.capacity, entity.schoolUnit.id, entity.schoolUnit.name);
    }

    private Group group(ClassGroupEntity entity) {
        long occupied = jpa.count(EnrollmentEntity.class, "classGroup.id = ?1 and academicYear = ?2 and status = ?3",
                entity.id, entity.academicYear, EnrollmentStatus.ACTIVE);
        return new Group(entity.id, entity.name, entity.educationalStage, entity.academicYear, entity.capacity,
                entity.classroom.id, entity.classroom.name, entity.classroom.schoolUnit.name, entity.status,
                occupied, new ClassCapacity(entity.capacity).available(occupied));
    }

    private Staff staff(StaffMemberEntity entity) {
        return new Staff(entity.id, entity.fullName, entity.professionalRole, entity.status);
    }
}
