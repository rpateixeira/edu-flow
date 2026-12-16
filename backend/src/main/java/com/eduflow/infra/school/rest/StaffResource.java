package com.eduflow.infra.school.rest;

import com.eduflow.infra.school.application.SchoolApplicationService;
import com.eduflow.infra.shared.rest.RestResponses;
import com.eduflow.infra.shared.rest.dto.ApiDtos.StaffRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.StaffView;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/staff")
public class StaffResource {
    private final SchoolApplicationService school;

    public StaffResource(SchoolApplicationService school) {
        this.school = school;
    }

    @GetMapping
    public List<StaffView> list() {
        return school.listStaff();
    }

    @PostMapping
    public ResponseEntity<StaffView> create(@Valid @RequestBody StaffRequest request) {
        StaffView staff = school.createStaff(request);
        return RestResponses.created("/api/v1/staff/" + staff.id(), staff);
    }
}
