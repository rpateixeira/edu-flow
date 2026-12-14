package com.eduflow.infra.school.application;

import com.eduflow.domain.school.SchoolRepository;
import com.eduflow.domain.school.SchoolService;
import com.eduflow.infra.shared.rest.dto.ApiDtos.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class SchoolApplicationService {
    private final SchoolService service;

    @Inject
    public SchoolApplicationService(SchoolRepository repository) {
        service = new SchoolService(repository);
    }

    @Transactional
    public List<SchoolUnitView> listUnits() {
        return service.units().stream().map(this::view).toList();
    }

    @Transactional
    public SchoolUnitView createUnit(SchoolUnitRequest request) {
        return view(service.createUnit(request.name(), request.address(), request.status()));
    }

    @Transactional
    public List<ClassroomView> listClassrooms() {
        return service.classrooms().stream().map(this::view).toList();
    }

    @Transactional
    public ClassroomView createClassroom(ClassroomRequest request) {
        return view(service.createClassroom(request.name(), request.capacity(), request.schoolUnitId()));
    }

    @Transactional
    public ClassroomView updateClassroom(long id, ClassroomRequest request) {
        return view(service.updateClassroom(id, request.name(), request.capacity(), request.schoolUnitId()));
    }

    @Transactional
    public List<ClassGroupView> listClassGroups() {
        return service.groups().stream().map(this::view).toList();
    }

    @Transactional
    public List<ClassGroupView> listActiveClassGroups() {
        return service.activeGroups().stream().map(this::view).toList();
    }

    @Transactional
    public ClassGroupView createClassGroup(ClassGroupRequest request) {
        return view(service.createGroup(request.name(), request.educationalStage(), request.academicYear(),
                request.capacity(), request.classroomId()));
    }

    @Transactional
    public ClassGroupView updateClassGroup(long id, ClassGroupRequest request) {
        return view(service.updateGroup(id, request.name(), request.educationalStage(), request.academicYear(),
                request.capacity(), request.classroomId()));
    }

    @Transactional
    public List<StaffView> listStaff() {
        return service.staff().stream().map(this::view).toList();
    }

    @Transactional
    public StaffView createStaff(StaffRequest request) {
        return view(service.createStaff(request.fullName(), request.professionalRole(), request.status()));
    }

    @Transactional
    public StaffAssignmentView assignStaff(long classGroupId, StaffAssignmentRequest request) {
        SchoolRepository.Assignment assignment = service.assign(classGroupId, request.staffMemberId(), request.assignmentRole());
        return new StaffAssignmentView(assignment.id(), assignment.staffId(), assignment.staffName(),
                assignment.groupId(), assignment.role());
    }

    @Transactional
    public ClassGroupView activateClassGroup(long classGroupId) {
        return view(service.activate(classGroupId));
    }

    private SchoolUnitView view(SchoolRepository.Unit unit) {
        return new SchoolUnitView(unit.id(), unit.name(), unit.address(), unit.status());
    }

    private ClassroomView view(SchoolRepository.Classroom classroom) {
        return new ClassroomView(classroom.id(), classroom.name(), classroom.capacity(),
                classroom.unitId(), classroom.unitName());
    }

    private ClassGroupView view(SchoolRepository.Group group) {
        return new ClassGroupView(group.id(), group.name(), group.stage(), group.year(), group.capacity(),
                group.classroomId(), group.classroomName(), group.unitName(), group.status(),
                group.occupied(), group.available());
    }

    private StaffView view(SchoolRepository.Staff staff) {
        return new StaffView(staff.id(), staff.name(), staff.role(), staff.status());
    }
}
