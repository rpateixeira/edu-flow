package com.eduflow.domain.enrollment;

import static com.eduflow.domain.shared.Statuses.EnrollmentStatus.ACTIVE;
import static com.eduflow.domain.shared.Statuses.EnrollmentStatus.TRANSFERRED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.eduflow.domain.shared.DomainException;
import com.eduflow.domain.shared.Statuses;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class EnrollmentServiceTest {
    private final FakeRepository repository = new FakeRepository();
    private final EnrollmentService service = new EnrollmentService(repository);
    private final int year = LocalDate.now().getYear();

    @Test
    void enrollmentWithoutGuardianIsRejectedBeforePersisting() {
        repository.child = new EnrollmentRepository.Child(1, Statuses.ActiveStatus.ACTIVE, false);

        assertThrows(DomainException.class, () -> service.enroll(1, 2, year));
        assertNull(repository.added);
    }

    @Test
    void transferUpdatesTheOriginalAndAddsAnActiveReplacement() {
        repository.current = Enrollment.start(1, 3, year, LocalDate.now());

        assertEquals(42, service.transfer(10, 2, year));

        assertEquals(TRANSFERRED, repository.updatedStatus);
        assertEquals(1, repository.added.childId());
        assertEquals(2, repository.added.classGroupId());
        assertEquals(ACTIVE, repository.added.status());
    }

    private static class FakeRepository implements EnrollmentRepository {
        Child child = new Child(1, Statuses.ActiveStatus.ACTIVE, true);
        Enrollment current;
        Enrollment added;
        Statuses.EnrollmentStatus updatedStatus;

        @Override
        public List<EnrollmentDetails> findAll() {
            throw new UnsupportedOperationException();
        }

        @Override
        public EnrollmentDetails findById(long id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Child findChild(long id) {
            return child;
        }

        @Override
        public ClassGroup lockClassGroup(long id) {
            return new ClassGroup(id, Statuses.ActiveStatus.ACTIVE, 10);
        }

        @Override
        public Enrollment findEnrollmentForUpdate(long id) {
            return current;
        }

        @Override
        public long countActive(long classGroupId, int academicYear) {
            return 0;
        }

        @Override
        public long countByStatus(Statuses.EnrollmentStatus status) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean hasActiveEnrollment(long childId, long classGroupId, int academicYear) {
            return false;
        }

        @Override
        public long add(Enrollment enrollment) {
            added = enrollment;
            return 42;
        }

        @Override
        public void updateStatus(long enrollmentId, Statuses.EnrollmentStatus status) {
            updatedStatus = status;
        }
    }
}
