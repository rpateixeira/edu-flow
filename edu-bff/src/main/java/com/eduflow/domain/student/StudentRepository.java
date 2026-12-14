package com.eduflow.domain.student;

import com.eduflow.domain.shared.Statuses.ActiveStatus;
import com.eduflow.domain.shared.Statuses.EnrollmentStatus;
import java.time.LocalDate;
import java.util.List;

public interface StudentRepository {
    record GuardianSummary(long id, String name, String relationship) {
    }

    record Child(long id, String name, LocalDate birthDate, ActiveStatus status, String classGroupName,
                 EnrollmentStatus enrollmentStatus, List<GuardianSummary> guardians) {
    }

    record Guardian(long id, String name, String relationship, String phone, String email, List<Child> children) {
    }

    Child child(long id);
    List<Child> children();
    Guardian guardian(long id);
    List<GuardianSummary> guardians();
    long addChild(String name, LocalDate birthDate, ActiveStatus status);
    void updateChild(long id, String name, LocalDate birthDate, ActiveStatus status);
    long addGuardian(String name, String relationship, String phone, String email);
    void updateGuardian(long id, String name, String relationship, String phone, String email);
    boolean linkGuardian(long childId, long guardianId);
    void replaceGuardian(long childId, long guardianId);
}
