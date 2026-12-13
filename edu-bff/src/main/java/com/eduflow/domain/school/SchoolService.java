package com.eduflow.domain.school;

import com.eduflow.domain.shared.DomainException;
import com.eduflow.domain.shared.DomainRules;
import com.eduflow.domain.shared.Statuses.ActiveStatus;
import java.util.List;
import java.util.Objects;

import static com.eduflow.domain.school.SchoolRepository.*;

public final class SchoolService {
    private final SchoolRepository repository;

    public SchoolService(SchoolRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    public List<Unit> units() {
        return repository.units();
    }

    public Unit createUnit(String name, String address, ActiveStatus status) {
        String validName = DomainRules.validName(name, "A unidade escolar");
        return repository.addUnit(validName, address == null || address.isBlank() ? null : address.trim(),
                status == null ? ActiveStatus.ACTIVE : status);
    }

    public List<Classroom> classrooms() {
        return repository.classrooms();
    }

    public Classroom createClassroom(String name, int capacity, long unitId) {
        String validName = DomainRules.validName(name, "A sala");
        DomainRules.positiveCapacity(capacity);
        Unit unit = repository.unit(unitId);
        if (unit == null) {
            throw DomainException.notFound("Unidade escolar não encontrada.");
        }
        if (unit.status() != ActiveStatus.ACTIVE) {
            throw DomainException.conflict("Não é possível cadastrar uma sala em uma unidade inativa.");
        }
        return repository.addClassroom(validName, capacity, unitId);
    }

    public Classroom updateClassroom(long id, String name, int capacity, long unitId) {
        if (repository.classroom(id) == null) {
            throw DomainException.notFound("Sala não encontrada.");
        }
        String validName = DomainRules.validName(name, "A sala");
        DomainRules.positiveCapacity(capacity);
        Unit unit = repository.unit(unitId);
        if (unit == null) {
            throw DomainException.notFound("Unidade escolar não encontrada.");
        }
        if (unit.status() != ActiveStatus.ACTIVE) {
            throw DomainException.conflict("Não é possível vincular uma sala a uma unidade inativa.");
        }
        if (capacity < repository.largestGroupCapacity(id)) {
            throw DomainException.conflict("A capacidade da sala não pode ser menor que a capacidade de suas turmas.");
        }
        return repository.updateClassroom(id, validName, capacity, unitId);
    }

    public List<Group> groups() {
        return repository.groups();
    }

    public List<Group> activeGroups() {
        return repository.activeGroups();
    }

    public Group createGroup(String name, String stage, int year, int capacity, long classroomId) {
        String validName = DomainRules.validName(name, "A turma");
        DomainRules.positiveCapacity(capacity);
        Classroom classroom = repository.classroom(classroomId);
        if (classroom == null) {
            throw DomainException.notFound("Sala não encontrada.");
        }
        if (capacity > classroom.capacity()) {
            throw DomainException.conflict("A capacidade da turma não pode exceder a capacidade da sala.");
        }
        return repository.addGroup(validName, stage.trim(), year, capacity, classroomId);
    }

    public Group updateGroup(long id, String name, String stage, int year, int capacity, long classroomId) {
        Group group = repository.groupForUpdate(id);
        if (group == null) {
            throw DomainException.notFound("Turma não encontrada.");
        }
        String validName = DomainRules.validName(name, "A turma");
        DomainRules.positiveCapacity(capacity);
        Classroom classroom = repository.classroom(classroomId);
        if (classroom == null) {
            throw DomainException.notFound("Sala não encontrada.");
        }
        if (capacity > classroom.capacity()) {
            throw DomainException.conflict("A capacidade da turma não pode exceder a capacidade da sala.");
        }
        if (capacity < group.occupied()) {
            throw DomainException.conflict("A capacidade da turma não pode ser menor que o número de matrículas ativas.");
        }
        if (year != group.year() && group.occupied() > 0) {
            throw DomainException.conflict("Não é possível alterar o período letivo de uma turma com matrículas ativas.");
        }
        return repository.updateGroup(id, validName, stage.trim(), year, capacity, classroomId);
    }

    public List<Staff> staff() {
        return repository.staffMembers();
    }

    public Staff createStaff(String name, String role, ActiveStatus status) {
        String validName = DomainRules.validName(name, "O profissional");
        return repository.addStaff(validName, role.trim(), status == null ? ActiveStatus.ACTIVE : status);
    }

    public Assignment assign(long groupId, long staffId, String role) {
        requireGroup(groupId);
        Staff staff = repository.staff(staffId);
        if (staff == null) {
            throw DomainException.notFound("Profissional não encontrado.");
        }
        DomainRules.canAssignStaff(staff.status() == ActiveStatus.ACTIVE);
        if (repository.assigned(staffId, groupId)) {
            throw DomainException.conflict("O profissional já está alocado a esta turma.");
        }
        return repository.addAssignment(staffId, groupId, role.trim());
    }

    public Group activate(long groupId) {
        requireGroup(groupId);
        DomainRules.canActivateClass(repository.hasResponsibleStaff(groupId));
        repository.activate(groupId);
        return requireGroup(groupId);
    }

    private Group requireGroup(long id) {
        Group group = repository.group(id);
        if (group == null) {
            throw DomainException.notFound("Turma não encontrada.");
        }
        return group;
    }
}
