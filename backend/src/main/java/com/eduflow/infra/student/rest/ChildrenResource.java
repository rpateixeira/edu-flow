package com.eduflow.infra.student.rest;

import com.eduflow.domain.shared.DomainException;
import com.eduflow.infra.shared.rest.RestResponses;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ChildListItem;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ChildRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.ChildView;
import com.eduflow.infra.shared.rest.dto.ApiDtos.LinkGuardianRequest;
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
@RequestMapping("/api/v1/children")
public class ChildrenResource {
    private final StudentApplicationService students;

    public ChildrenResource(StudentApplicationService students) {
        this.students = students;
    }

    @GetMapping
    public List<ChildListItem> search() {
        return students.searchChildren();
    }

    @PostMapping
    public ResponseEntity<ChildView> register(@Valid @RequestBody ChildRequest request) {
        ChildView child = students.registerChild(request);
        return RestResponses.created("/api/v1/children/" + child.id(), child);
    }

    @GetMapping("/{id}")
    public ChildView get(@PathVariable("id") long id) {
        return students.getChildProfile(id);
    }

    @PutMapping("/{id}")
    public ChildView update(@PathVariable("id") long id, @Valid @RequestBody ChildRequest request) {
        return students.updateChild(id, request);
    }

    @PutMapping("/{id}/guardians")
    public ChildView replaceGuardian(@PathVariable("id") long id, @Valid @RequestBody LinkGuardianRequest request) {
        return students.replaceGuardian(id, request);
    }

    @PostMapping("/{id}/guardians")
    public ChildView linkGuardian(@PathVariable("id") long id, @Valid @RequestBody LinkGuardianRequest request) {
        if (request.guardianId() == null) {
            throw DomainException.badRequest("O identificador do responsável é obrigatório.");
        }
        return students.linkGuardian(id, request.guardianId());
    }
}
