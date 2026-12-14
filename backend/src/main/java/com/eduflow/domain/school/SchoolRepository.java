package com.eduflow.domain.school;

import com.eduflow.domain.shared.Statuses.ActiveStatus;
import java.util.List;

public interface SchoolRepository {
    record Unit(long id, String name, String address, ActiveStatus status) {
    }

    record Classroom(long id, String name, int capacity, long unitId, String unitName) {
    }

    record Group(long id, String name, String stage, int year, int capacity, long classroomId, String classroomName,
                 String unitName, ActiveStatus status, long occupied, long available) {
    }

    record Staff(long id, String name, String role, ActiveStatus status) {
    }

    record Assignment(long id, long staffId, String staffName, long groupId, String role) {
    }

    List<Unit> units();
    Unit unit(long id);
    Unit addUnit(String name, String address, ActiveStatus status);
    List<Classroom> classrooms();
    Classroom classroom(long id);
    Classroom addClassroom(String name, int capacity, long unitId);
    Classroom updateClassroom(long id, String name, int capacity, long unitId);
    int largestGroupCapacity(long classroomId);
    List<Group> groups();
    List<Group> activeGroups();
    Group group(long id);
    Group addGroup(String name, String stage, int year, int capacity, long classroomId);
    Group groupForUpdate(long id);
    Group updateGroup(long id, String name, String stage, int year, int capacity, long classroomId);
    List<Staff> staffMembers();
    Staff staff(long id);
    Staff addStaff(String name, String role, ActiveStatus status);
    boolean assigned(long staffId, long groupId);
    Assignment addAssignment(long staffId, long groupId, String role);
    boolean hasResponsibleStaff(long groupId);
    void activate(long groupId);
}
