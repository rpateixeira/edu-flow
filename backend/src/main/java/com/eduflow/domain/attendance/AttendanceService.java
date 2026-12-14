package com.eduflow.domain.attendance;

import com.eduflow.domain.shared.DomainException;
import com.eduflow.domain.shared.Statuses.ActiveStatus;
import com.eduflow.domain.shared.Statuses.AttendanceStatus;
import com.eduflow.domain.attendance.AttendanceRepository.Record;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static com.eduflow.domain.attendance.AttendanceRepository.*;

public final class AttendanceService {
    public record RecordInput(long childId, AttendanceStatus status, String observation) {
    }

    public record Summary(LocalDate date, long sessions, long present, long absent, long justified, long late, int rate) {
    }

    private final AttendanceRepository repository;

    public AttendanceService(AttendanceRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    public Session open(long groupId, LocalDate date) {
        Group group = repository.lockGroup(groupId);
        if (group == null) {
            throw DomainException.notFound("Turma não encontrada.");
        }
        if (group.status() != ActiveStatus.ACTIVE) {
            throw DomainException.conflict("Não é possível abrir frequência para uma turma inativa.");
        }
        AttendanceSession aggregate = AttendanceSession.open(group.id(), date);
        if (repository.sessionExists(groupId, date)) {
            throw DomainException.conflict("Já existe uma sessão de frequência para esta turma e data.");
        }
        return repository.session(repository.addSession(groupId, date, aggregate.status()), false);
    }

    public List<Session> search() {
        return repository.sessions();
    }

    public Session get(long id) {
        return requireSession(id, false);
    }

    public Session saveRecords(long id, List<RecordInput> requests) {
        Session session = requireSession(id, true);
        AttendanceSession aggregate = aggregate(session);
        aggregate.ensureCanRecord(true);
        Set<Long> submitted = new HashSet<>();
        for (RecordInput request : requests) {
            if (!submitted.add(request.childId())) {
                throw DomainException.conflict("A mesma criança aparece mais de uma vez na sessão.");
            }
            Child child = repository.child(request.childId());
            if (child == null) {
                throw DomainException.notFound("Criança não encontrada.");
            }
            aggregate.ensureCanRecord(child.status() == ActiveStatus.ACTIVE
                    && repository.hasActiveEnrollment(child.id(), session.groupId(), session.date()));
            String observation = request.observation() == null || request.observation().isBlank()
                    ? null : request.observation().trim();
            repository.saveRecord(id, child.id(), request.status(), observation);
        }
        return requireSession(id, false);
    }

    public Session close(long id) {
        Session session = requireSession(id, true);
        AttendanceSession aggregate = aggregate(session);
        aggregate.close();
        repository.setSessionStatus(id, aggregate.status());
        return requireSession(id, false);
    }

    public Summary summary(LocalDate date) {
        LocalDate summaryDate = date == null ? LocalDate.now() : date;
        List<Session> sessions = repository.sessionsOn(summaryDate);
        List<Record> records = sessions.stream().flatMap(session -> session.records().stream()).toList();
        long present = count(records, AttendanceStatus.PRESENT);
        long absent = count(records, AttendanceStatus.ABSENT);
        long justified = count(records, AttendanceStatus.JUSTIFIED_ABSENCE);
        long late = count(records, AttendanceStatus.LATE);
        int rate = records.isEmpty() ? 0 : (int) Math.round((present + late) * 100.0 / records.size());
        return new Summary(summaryDate, sessions.size(), present, absent, justified, late, rate);
    }

    private long count(List<Record> records, AttendanceStatus status) {
        return records.stream().filter(record -> record.status() == status).count();
    }

    private Session requireSession(long id, boolean forUpdate) {
        Session session = repository.session(id, forUpdate);
        if (session == null) {
            throw DomainException.notFound("Sessão de frequência não encontrada.");
        }
        return session;
    }

    private AttendanceSession aggregate(Session session) {
        return AttendanceSession.reconstitute(session.groupId(), session.date(), session.status());
    }
}
