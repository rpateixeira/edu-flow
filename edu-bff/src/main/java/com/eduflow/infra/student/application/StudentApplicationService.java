package com.eduflow.infra.student.application;

import com.eduflow.domain.student.StudentRepository;
import com.eduflow.domain.student.StudentService;
import com.eduflow.infra.shared.rest.dto.ApiDtos.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class StudentApplicationService {
    private final StudentService service;

    @Inject
    public StudentApplicationService(StudentRepository repository) {
        service = new StudentService(repository);
    }

    @Transactional
    public ChildView registerChild(ChildRequest request) {
        return view(service.register(request.fullName(), request.birthDate(), request.status()));
    }

    @Transactional
    public ChildView updateChild(long id, ChildRequest request) {
        return view(service.update(id, request.fullName(), request.birthDate(), request.status()));
    }

    @Transactional
    public List<ChildListItem> searchChildren() {
        return service.children().stream().map(this::listItem).toList();
    }

    @Transactional
    public ChildView getChildProfile(long id) {
        return view(service.child(id));
    }

    @Transactional
    public ChildView linkGuardian(long childId, long guardianId) {
        return view(service.linkGuardian(childId, guardianId));
    }

    @Transactional
    public ChildView replaceGuardian(long childId, LinkGuardianRequest request) {
        return view(service.replaceGuardian(childId, request.guardianId()));
    }

    @Transactional
    public GuardianView createGuardian(GuardianRequest request) {
        return view(service.createGuardian(request.fullName(), request.relationship(), request.phone(), request.email()));
    }

    @Transactional
    public GuardianView updateGuardian(long id, GuardianRequest request) {
        return view(service.updateGuardian(id, request.fullName(), request.relationship(), request.phone(), request.email()));
    }

    @Transactional
    public List<GuardianListItem> searchGuardians() {
        return service.guardians().stream()
                .map(guardian -> new GuardianListItem(guardian.id(), guardian.name(), guardian.relationship())).toList();
    }

    @Transactional
    public GuardianView getGuardian(long id) {
        return view(service.guardian(id));
    }

    private ChildListItem listItem(StudentRepository.Child child) {
        return new ChildListItem(child.id(), child.name(), child.birthDate(), child.status(),
                child.classGroupName(), child.enrollmentStatus());
    }

    private ChildView view(StudentRepository.Child child) {
        return new ChildView(child.id(), child.name(), child.birthDate(), child.status(), child.classGroupName(),
                child.enrollmentStatus(), child.guardians().stream()
                        .map(guardian -> new GuardianSummary(guardian.id(), guardian.name(), guardian.relationship()))
                        .toList());
    }

    private GuardianView view(StudentRepository.Guardian guardian) {
        return new GuardianView(guardian.id(), guardian.name(), guardian.relationship(), guardian.phone(),
                guardian.email(), guardian.children().stream().map(this::listItem).toList());
    }
}
