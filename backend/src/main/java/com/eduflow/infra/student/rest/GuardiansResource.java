package com.eduflow.infra.student.rest;

import com.eduflow.infra.shared.rest.RestResponses;
import com.eduflow.infra.shared.rest.dto.ApiDtos.GuardianListItem;
import com.eduflow.infra.shared.rest.dto.ApiDtos.GuardianRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.GuardianView;
import com.eduflow.infra.student.application.StudentApplicationService;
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
@RequestMapping("/api/v1/guardians")
public class GuardiansResource {
    private final StudentApplicationService students;

    public GuardiansResource(StudentApplicationService students) {
        this.students = students;
    }

    @GetMapping
    public List<GuardianListItem> list() {
        return students.searchGuardians();
    }

    @PostMapping
    public ResponseEntity<GuardianView> create(@Valid @RequestBody GuardianRequest request) {
        GuardianView guardian = students.createGuardian(request);
        return RestResponses.created("/api/v1/guardians/" + guardian.id(), guardian);
    }

    @GetMapping("/{id}")
    public GuardianView get(@PathVariable("id") long id) {
        return students.getGuardian(id);
    }

    @PutMapping("/{id}")
    public GuardianView update(@PathVariable("id") long id, @Valid @RequestBody GuardianRequest request) {
        return students.updateGuardian(id, request);
    }
}
