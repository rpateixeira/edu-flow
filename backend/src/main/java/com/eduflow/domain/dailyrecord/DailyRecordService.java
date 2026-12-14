package com.eduflow.domain.dailyrecord;

import com.eduflow.domain.shared.DomainException;
import com.eduflow.domain.shared.DomainRules;
import com.eduflow.domain.shared.Statuses.ActiveStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import static com.eduflow.domain.dailyrecord.DailyRecordRepository.*;

public final class DailyRecordService {
    private final DailyRecordRepository repository;

    public DailyRecordService(DailyRecordRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    public List<ClassRecord> classRecords() {
        return repository.classRecords();
    }

    public ClassRecord createClassRecord(long groupId, long staffId, LocalDate date, String activities, String observations) {
        activeGroup(groupId);
        assignedStaff(staffId, groupId);
        return repository.addClassRecord(groupId, staffId, date, activities.trim(),
                observations == null ? null : observations.trim());
    }

    public List<ChildNote> childNotes(long childId) {
        requireChild(childId);
        return repository.childNotes(childId);
    }

    public ChildNote addChildNote(long childId, long groupId, long staffId, LocalDate date, String description) {
        Person child = requireChild(childId);
        activeGroup(groupId);
        assignedStaff(staffId, groupId);
        if (child.status() != ActiveStatus.ACTIVE || !repository.enrolled(childId, groupId, date)) {
            throw DomainException.conflict("A criança não possui matrícula ativa nesta turma na data informada.");
        }
        DomainRules.briefObservation(description);
        return repository.addChildNote(childId, groupId, staffId, date, description.trim());
    }

    private Person requireChild(long id) {
        Person child = repository.child(id);
        if (child == null) {
            throw DomainException.notFound("Criança não encontrada.");
        }
        return child;
    }

    private void activeGroup(long id) {
        Person group = repository.group(id);
        if (group == null) {
            throw DomainException.notFound("Turma não encontrada.");
        }
        if (group.status() != ActiveStatus.ACTIVE) {
            throw DomainException.conflict("A turma está inativa.");
        }
    }

    private void assignedStaff(long staffId, long groupId) {
        Person staff = repository.staff(staffId);
        if (staff == null) {
            throw DomainException.notFound("Profissional não encontrado.");
        }
        DomainRules.canAssignStaff(staff.status() == ActiveStatus.ACTIVE);
        if (!repository.assigned(staffId, groupId)) {
            throw DomainException.conflict("O profissional não está alocado a esta turma.");
        }
    }
}
