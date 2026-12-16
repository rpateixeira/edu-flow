package com.eduflow.infra.school.rest;

import com.eduflow.infra.school.application.SchoolApplicationService;
import com.eduflow.infra.shared.rest.RestResponses;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ClassGroupRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ClassGroupView;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ClassroomRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ClassroomView;
import com.eduflow.infra.shared.rest.dto.ApiDtos.SchoolUnitRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.SchoolUnitView;
import com.eduflow.infra.shared.rest.dto.ApiDtos.StaffAssignmentRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.StaffAssignmentView;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class SchoolResource {
    private final SchoolApplicationService school;

    public SchoolResource(SchoolApplicationService school) {
        this.school = school;
    }

    @GetMapping("/school-units")
    public List<SchoolUnitView> listUnits() {
        return school.listUnits();
    }

    @PostMapping("/school-units")
    public ResponseEntity<SchoolUnitView> createUnit(@Valid @RequestBody SchoolUnitRequest request) {
        SchoolUnitView unit = school.createUnit(request);
        return RestResponses.created("/api/v1/school-units/" + unit.id(), unit);
    }

    @GetMapping("/classrooms")
    public List<ClassroomView> listClassrooms() {
        return school.listClassrooms();
    }

    @PostMapping("/classrooms")
    public ResponseEntity<ClassroomView> createClassroom(@Valid @RequestBody ClassroomRequest request) {
        ClassroomView classroom = school.createClassroom(request);
        return RestResponses.created("/api/v1/classrooms/" + classroom.id(), classroom);
    }

    @PutMapping("/classrooms/{id}")
    public ClassroomView updateClassroom(@PathVariable("id") long id, @Valid @RequestBody ClassroomRequest request) {
        return school.updateClassroom(id, request);
    }

    @GetMapping("/class-groups")
    public List<ClassGroupView> listClassGroups() {
        return school.listClassGroups();
    }

    @GetMapping("/class-groups/active")
    public List<ClassGroupView> listActiveClassGroups() {
        return school.listActiveClassGroups();
    }

    @PostMapping("/class-groups")
    public ResponseEntity<ClassGroupView> createClassGroup(@Valid @RequestBody ClassGroupRequest request) {
        ClassGroupView group = school.createClassGroup(request);
        return RestResponses.created("/api/v1/class-groups/" + group.id(), group);
    }

    @PutMapping("/class-groups/{id}")
    public ClassGroupView updateClassGroup(@PathVariable("id") long id, @Valid @RequestBody ClassGroupRequest request) {
        return school.updateClassGroup(id, request);
    }

    @PostMapping("/class-groups/{id}/staff-assignments")
    public ResponseEntity<StaffAssignmentView> assignStaff(
            @PathVariable("id") long id, @Valid @RequestBody StaffAssignmentRequest request) {
        StaffAssignmentView assignment = school.assignStaff(id, request);
        return RestResponses.created("/api/v1/class-groups/" + id + "/staff-assignments/" + assignment.id(), assignment);
    }

    @PostMapping("/class-groups/{id}/activate")
    public ClassGroupView activate(@PathVariable("id") long id) {
        return school.activateClassGroup(id);
    }
}
