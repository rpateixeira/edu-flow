package com.eduflow.infra.enrollment.application;

import com.eduflow.domain.enrollment.EnrollmentRepository;
import com.eduflow.domain.enrollment.EnrollmentRepository.EnrollmentDetails;
import com.eduflow.domain.enrollment.EnrollmentService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

import static com.eduflow.infra.shared.rest.dto.ApiDtos.*;

@ApplicationScoped
public class EnrollmentApplicationService {
    private final EnrollmentRepository repository;
    private final EnrollmentService service;

    @Inject
    public EnrollmentApplicationService(EnrollmentRepository repository) {
        this.repository = repository;
        this.service = new EnrollmentService(repository);
    }

    @Transactional
    public List<EnrollmentView> search() {
        return repository.findAll().stream()
                .map(this::view)
                .toList();
    }

    @Transactional
    public EnrollmentView get(long id) {
        return view(repository.findById(id));
    }

    @Transactional
    public EnrollmentView enroll(EnrollmentRequest request) {
        return get(service.enroll(request.childId(), request.classGroupId(), request.academicYear()));
    }

    @Transactional
    public EnrollmentView transfer(long id, TransferRequest request) {
        return get(service.transfer(id, request.classGroupId(), request.academicYear()));
    }

    @Transactional
    public EnrollmentView cancel(long id) {
        service.cancel(id);
        return get(id);
    }

    @Transactional
    public EnrollmentView complete(long id) {
        service.complete(id);
        return get(id);
    }

    private EnrollmentView view(EnrollmentDetails details) {
        return new EnrollmentView(
                details.id(), details.childId(), details.childName(), details.classGroupId(), details.classGroupName(),
                details.academicYear(), details.enrollmentDate(), details.status());
    }
}
