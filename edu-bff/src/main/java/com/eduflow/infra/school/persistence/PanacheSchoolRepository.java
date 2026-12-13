package com.eduflow.infra.school.persistence;

import com.eduflow.domain.school.SchoolRepository;
import com.eduflow.domain.shared.ClassCapacity;
import com.eduflow.domain.shared.Statuses.ActiveStatus;
import com.eduflow.domain.shared.Statuses.EnrollmentStatus;
import com.eduflow.infra.enrollment.persistence.EnrollmentEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;
import java.util.List;

@ApplicationScoped
public class PanacheSchoolRepository implements SchoolRepository {
    @Override
    public List<Unit> units() {
        return SchoolUnitEntity.<SchoolUnitEntity>list("order by name").stream().map(this::unit).toList();
    }

    @Override
    public Unit unit(long id) {
        SchoolUnitEntity entity = SchoolUnitEntity.findById(id);
        return entity == null ? null : unit(entity);
    }

    @Override
    public Unit addUnit(String name, String address, ActiveStatus status) {
        SchoolUnitEntity entity = new SchoolUnitEntity();
        entity.name = name;
        entity.address = address;
        entity.status = status;
        entity.persist();
        return unit(entity);
    }

    @Override
    public List<Classroom> classrooms() {
        return ClassroomEntity.<ClassroomEntity>list("order by name").stream().map(this::classroom).toList();
    }

    @Override
    public Classroom classroom(long id) {
        ClassroomEntity entity = ClassroomEntity.findById(id);
        return entity == null ? null : classroom(entity);
    }

    @Override
    public Classroom addClassroom(String name, int capacity, long unitId) {
        ClassroomEntity entity = new ClassroomEntity();
        entity.name = name;
        entity.capacity = capacity;
        entity.schoolUnit = SchoolUnitEntity.findById(unitId);
        entity.persist();
        return classroom(entity);
    }

    @Override
    public Classroom updateClassroom(long id, String name, int capacity, long unitId) {
        ClassroomEntity entity = ClassroomEntity.findById(id);
        entity.name = name;
        entity.capacity = capacity;
        entity.schoolUnit = SchoolUnitEntity.findById(unitId);
        return classroom(entity);
    }

    @Override
    public int largestGroupCapacity(long classroomId) {
        return ClassGroupEntity.<ClassGroupEntity>list("classroom.id", classroomId).stream()
                .mapToInt(group -> group.capacity).max().orElse(0);
    }

    @Override
    public List<Group> groups() {
        return ClassGroupEntity.<ClassGroupEntity>list("order by academicYear desc, name")
                .stream().map(this::group).toList();
    }

    @Override
    public List<Group> activeGroups() {
        return ClassGroupEntity.<ClassGroupEntity>list("status = ?1 order by academicYear desc, name", ActiveStatus.ACTIVE)
                .stream().map(this::group).toList();
    }

    @Override
    public Group group(long id) {
        ClassGroupEntity entity = ClassGroupEntity.findById(id);
        return entity == null ? null : group(entity);
    }

    @Override
    public Group addGroup(String name, String stage, int year, int capacity, long classroomId) {
        ClassGroupEntity entity = new ClassGroupEntity();
        entity.name = name;
        entity.educationalStage = stage;
        entity.academicYear = year;
        entity.capacity = capacity;
        entity.classroom = ClassroomEntity.findById(classroomId);
        entity.status = ActiveStatus.INACTIVE;
        entity.persist();
        return group(entity);
    }

    @Override
    public Group groupForUpdate(long id) {
        ClassGroupEntity entity = ClassGroupEntity.findById(id, LockModeType.PESSIMISTIC_WRITE);
        return entity == null ? null : group(entity);
    }

    @Override
    public Group updateGroup(long id, String name, String stage, int year, int capacity, long classroomId) {
        ClassGroupEntity entity = ClassGroupEntity.findById(id);
        entity.name = name;
        entity.educationalStage = stage;
        entity.academicYear = year;
        entity.capacity = capacity;
        entity.classroom = ClassroomEntity.findById(classroomId);
        return group(entity);
    }

    @Override
    public List<Staff> staffMembers() {
        return StaffMemberEntity.<StaffMemberEntity>list("order by fullName").stream().map(this::staff).toList();
    }

    @Override
    public Staff staff(long id) {
        StaffMemberEntity entity = StaffMemberEntity.findById(id);
        return entity == null ? null : staff(entity);
    }

    @Override
    public Staff addStaff(String name, String role, ActiveStatus status) {
        StaffMemberEntity entity = new StaffMemberEntity();
        entity.fullName = name;
        entity.professionalRole = role;
        entity.status = status;
        entity.persist();
        return staff(entity);
    }

    @Override
    public boolean assigned(long staffId, long groupId) {
        return StaffAssignmentEntity.count("staffMember.id = ?1 and classGroup.id = ?2", staffId, groupId) > 0;
    }

    @Override
    public Assignment addAssignment(long staffId, long groupId, String role) {
        StaffAssignmentEntity entity = new StaffAssignmentEntity();
        entity.staffMember = StaffMemberEntity.findById(staffId);
        entity.classGroup = ClassGroupEntity.findById(groupId);
        entity.assignmentRole = role;
        entity.persist();
        return new Assignment(entity.id, entity.staffMember.id, entity.staffMember.fullName, entity.classGroup.id, role);
    }

    @Override
    public boolean hasResponsibleStaff(long groupId) {
        return StaffAssignmentEntity.count(
                "classGroup.id = ?1 and lower(assignmentRole) = ?2 and staffMember.status = ?3",
                groupId, "responsible", ActiveStatus.ACTIVE) > 0;
    }

    @Override
    public void activate(long groupId) {
        ClassGroupEntity entity = ClassGroupEntity.findById(groupId);
        entity.status = ActiveStatus.ACTIVE;
    }

    private Unit unit(SchoolUnitEntity entity) {
        return new Unit(entity.id, entity.name, entity.address, entity.status);
    }

    private Classroom classroom(ClassroomEntity entity) {
        return new Classroom(entity.id, entity.name, entity.capacity, entity.schoolUnit.id, entity.schoolUnit.name);
    }

    private Group group(ClassGroupEntity entity) {
        long occupied = EnrollmentEntity.count("classGroup.id = ?1 and academicYear = ?2 and status = ?3",
                entity.id, entity.academicYear, EnrollmentStatus.ACTIVE);
        return new Group(entity.id, entity.name, entity.educationalStage, entity.academicYear, entity.capacity,
                entity.classroom.id, entity.classroom.name, entity.classroom.schoolUnit.name, entity.status,
                occupied, new ClassCapacity(entity.capacity).available(occupied));
    }

    private Staff staff(StaffMemberEntity entity) {
        return new Staff(entity.id, entity.fullName, entity.professionalRole, entity.status);
    }
}
