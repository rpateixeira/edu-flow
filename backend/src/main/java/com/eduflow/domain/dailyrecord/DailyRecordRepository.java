package com.eduflow.domain.dailyrecord;

import com.eduflow.domain.shared.Statuses.ActiveStatus;
import java.time.LocalDate;
import java.util.List;

public interface DailyRecordRepository {
    record Person(long id, ActiveStatus status) {
    }

    record ClassRecord(long id, long groupId, String groupName, long staffId, String staffName,
                       LocalDate date, String activities, String observations) {
    }

    record ChildNote(long id, long childId, String childName, long groupId, long staffId, String staffName,
                     LocalDate date, String description) {
    }

    Person group(long id);
    Person staff(long id);
    Person child(long id);
    boolean assigned(long staffId, long groupId);
    boolean enrolled(long childId, long groupId, LocalDate date);
    List<ClassRecord> classRecords();
    List<ChildNote> childNotes(long childId);
    ClassRecord addClassRecord(long groupId, long staffId, LocalDate date, String activities, String observations);
    ChildNote addChildNote(long childId, long groupId, long staffId, LocalDate date, String description);
}
