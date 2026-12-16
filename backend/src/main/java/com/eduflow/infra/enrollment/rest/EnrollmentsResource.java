package com.eduflow.infra.enrollment.rest;

import com.eduflow.infra.enrollment.application.EnrollmentApplicationService;
import com.eduflow.infra.shared.rest.RestResponses;
import com.eduflow.infra.shared.rest.dto.ApiDtos.EnrollmentRequest;
import com.eduflow.infra.shared.rest.dto.ApiDtos.EnrollmentView;
import com.eduflow.infra.shared.rest.dto.ApiDtos.TransferRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/enrollments")
public class EnrollmentsResource {
    private final EnrollmentApplicationService enrollments;

    public EnrollmentsResource(EnrollmentApplicationService enrollments) {
        this.enrollments = enrollments;
    }

    @GetMapping
    public List<EnrollmentView> search() {
        return enrollments.search();
    }

    @PostMapping
    public ResponseEntity<EnrollmentView> enroll(@Valid @RequestBody EnrollmentRequest request) {
        EnrollmentView enrollment = enrollments.enroll(request);
        return RestResponses.created("/api/v1/enrollments/" + enrollment.id(), enrollment);
    }

    @GetMapping("/{id}")
    public EnrollmentView get(@PathVariable("id") long id) {
        return enrollments.get(id);
    }

    @PostMapping("/{id}/transfer")
    public EnrollmentView transfer(@PathVariable("id") long id, @Valid @RequestBody TransferRequest request) {
        return enrollments.transfer(id, request);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable("id") long id) {
        enrollments.cancel(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/complete")
    public EnrollmentView complete(@PathVariable("id") long id) {
        return enrollments.complete(id);
    }
}
