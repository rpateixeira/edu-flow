package com.eduflow;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

@QuarkusTest
class BusinessFlowsTest {
    private final int academicYear = LocalDate.now().getYear();

    @Test
    void sqlSeedProvidesBaselineRecords() {
        given().get("/api/v1/children")
                .then()
                .statusCode(200)
                .body("fullName", hasItem("Maria Oliveira"));
        given().get("/api/v1/school-units")
                .then()
                .statusCode(200)
                .body("name", hasItem("EduFlow - Unidade Central"));
    }

    @Test
    void childWithoutGuardianCannotBeEnrolled() {
        long groupId = createActiveGroup(4);
        long childId = createChild(false);

        given().contentType(ContentType.JSON)
                .body(enrollment(childId, groupId))
                .post("/api/v1/enrollments")
                .then()
                .statusCode(409)
                .body("code", is("business_conflict"));
    }

    @Test
    void fullClassRejectsNewEnrollment() {
        long groupId = createActiveGroup(1);
        long firstChild = createChild(true);
        long secondChild = createChild(true);
        assertEquals(201, enroll(firstChild, groupId).statusCode());

        enroll(secondChild, groupId)
                .then()
                .statusCode(409)
                .body("message", equalTo("A turma atingiu sua capacidade máxima."));
    }

    @Test
    void duplicateEnrollmentIsRejected() {
        long groupId = createActiveGroup(3);
        long childId = createChild(true);
        assertEquals(201, enroll(childId, groupId).statusCode());

        enroll(childId, groupId)
                .then()
                .statusCode(409)
                .body("message", equalTo("Já existe matrícula ativa desta criança nesta turma e período."));
    }

    @Test
    void transferPreservesThePreviousEnrollment() {
        long sourceGroup = createActiveGroup(3);
        long targetGroup = createActiveGroup(3);
        long childId = createChild(true);
        long oldEnrollmentId = id(enroll(childId, sourceGroup).then().statusCode(201).extract().response());

        Response transfer = given().contentType(ContentType.JSON)
                .body(Map.of("classGroupId", targetGroup, "academicYear", academicYear))
                .post("/api/v1/enrollments/{id}/transfer", oldEnrollmentId)
                .then()
                .statusCode(200)
                .extract()
                .response();

        long newEnrollmentId = id(transfer);
        assertNotEquals(oldEnrollmentId, newEnrollmentId);
        given().get("/api/v1/enrollments/{id}", oldEnrollmentId)
                .then()
                .statusCode(200)
                .body("status", equalTo("TRANSFERRED"));
        given().get("/api/v1/enrollments/{id}", newEnrollmentId)
                .then()
                .statusCode(200)
                .body("status", equalTo("ACTIVE"));
    }

    @Test
    void attendanceRequiresActiveEnrollment() {
        long groupId = createActiveGroup(4);
        long childId = createChild(false);
        long sessionId = openAttendance(groupId);

        given().contentType(ContentType.JSON)
                .body(List.of(Map.of("childId", childId, "attendanceStatus", "PRESENT")))
                .put("/api/v1/attendance-sessions/{id}/records", sessionId)
                .then()
                .statusCode(409)
                .body("code", is("business_conflict"));
    }

    @Test
    void duplicateAttendanceRecordsAreRejectedWithoutPartialWrites() {
        long groupId = createActiveGroup(4);
        long childId = createChild(true);
        assertEquals(201, enroll(childId, groupId).statusCode());
        long sessionId = openAttendance(groupId);
        Map<String, Object> record = Map.of("childId", childId, "attendanceStatus", "PRESENT");

        given().contentType(ContentType.JSON)
                .body(List.of(record, record))
                .put("/api/v1/attendance-sessions/{id}/records", sessionId)
                .then()
                .statusCode(409)
                .body("message", equalTo("A mesma criança aparece mais de uma vez na sessão."));

        given().get("/api/v1/attendance-sessions/{id}", sessionId)
                .then()
                .statusCode(200)
                .body("records", hasSize(0));
    }

    @Test
    void unassignedStaffCannotCreateClassRoutineRecord() {
        long groupId = createActiveGroup(4);
        long unassignedStaff = createStaff("Auxiliar");

        given().contentType(ContentType.JSON)
                .body(Map.of(
                        "classGroupId", groupId,
                        "staffMemberId", unassignedStaff,
                        "recordDate", LocalDate.now().toString(),
                        "activities", "Leitura compartilhada"))
                .post("/api/v1/daily-class-records")
                .then()
                .statusCode(409)
                .body("message", equalTo("O profissional não está alocado a esta turma."));
    }

    @Test
    void classCannotBeActivatedWithoutResponsibleStaff() {
        long classroomId = createClassroom();
        long groupId = id(given().contentType(ContentType.JSON)
                .body(Map.of(
                        "name", "Turma sem responsável " + System.nanoTime(),
                        "educationalStage", "Maternal",
                        "academicYear", academicYear,
                        "capacity", 3,
                        "classroomId", classroomId))
                .post("/api/v1/class-groups")
                .then()
                .statusCode(201)
                .extract()
                .response());

        given().post("/api/v1/class-groups/{id}/activate", groupId)
                .then()
                .statusCode(409)
                .body("message", equalTo("A turma precisa de pelo menos um profissional responsável para ser ativada."));
    }

    @Test
    void classWithZeroCapacityIsRejectedByValidation() {
        long classroomId = createClassroom();

        given().contentType(ContentType.JSON)
                .body(Map.of(
                        "name", "Turma inválida " + System.nanoTime(),
                        "educationalStage", "Maternal",
                        "academicYear", academicYear,
                        "capacity", 0,
                        "classroomId", classroomId))
                .post("/api/v1/class-groups")
                .then()
                .statusCode(400)
                .body("code", is("validation_error"));
    }

    @Test
    void attendanceCanBeSavedUpdatedAndClosed() {
        long groupId = createActiveGroup(4);
        long childId = createChild(true);
        enroll(childId, groupId).then().statusCode(201);
        long sessionId = openAttendance(groupId);

        given().contentType(ContentType.JSON)
                .body(List.of(Map.of("childId", childId, "attendanceStatus", "PRESENT", "observation", "  bem  ")))
                .put("/api/v1/attendance-sessions/{id}/records", sessionId)
                .then().statusCode(200)
                .body("records", hasSize(1))
                .body("records[0].observation", equalTo("bem"));
        given().contentType(ContentType.JSON)
                .body(List.of(Map.of("childId", childId, "attendanceStatus", "LATE")))
                .put("/api/v1/attendance-sessions/{id}/records", sessionId)
                .then().statusCode(200)
                .body("records", hasSize(1))
                .body("records[0].attendanceStatus", equalTo("LATE"));
        given().contentType(ContentType.JSON)
                .post("/api/v1/attendance-sessions/{id}/close", sessionId).then().statusCode(204);
        given().contentType(ContentType.JSON)
                .body(List.of(Map.of("childId", childId, "attendanceStatus", "PRESENT")))
                .put("/api/v1/attendance-sessions/{id}/records", sessionId)
                .then().statusCode(409);

        given().queryParam("date", LocalDate.now().toString())
                .get("/api/v1/dashboard/attendance-summary")
                .then().statusCode(200)
                .body("attendanceDate", equalTo(LocalDate.now().toString()));
    }

    @Test
    void assignedStaffCanCreateClassAndChildDailyRecords() {
        long groupId = createActiveGroup(4);
        long staffId = createStaff("Auxiliar");
        given().contentType(ContentType.JSON)
                .body(Map.of("staffMemberId", staffId, "assignmentRole", "AUXILIARY"))
                .post("/api/v1/class-groups/{id}/staff-assignments", groupId).then().statusCode(201);
        long childId = createChild(true);
        enroll(childId, groupId).then().statusCode(201);

        given().contentType(ContentType.JSON)
                .body(Map.of("classGroupId", groupId, "staffMemberId", staffId,
                        "recordDate", LocalDate.now().toString(), "activities", "  Leitura  "))
                .post("/api/v1/daily-class-records")
                .then().statusCode(201).body("activities", equalTo("Leitura"));
        given().contentType(ContentType.JSON)
                .body(Map.of("classGroupId", groupId, "staffMemberId", staffId,
                        "recordDate", LocalDate.now().toString(), "description", "  Participou  "))
                .post("/api/v1/children/{id}/daily-notes", childId)
                .then().statusCode(201).body("description", equalTo("Participou"));
        given().get("/api/v1/children/{id}/daily-notes", childId)
                .then().statusCode(200).body("description", hasItem("Participou"));
    }

    @Test
    void dashboardShowsCapacityOfActiveClasses() {
        long groupId = createActiveGroup(4);
        enroll(createChild(true), groupId).then().statusCode(201);

        List<Map<String, Object>> capacities = given().get("/api/v1/dashboard/class-capacity")
                .then().statusCode(200).extract().jsonPath().getList("");
        Map<String, Object> group = capacities.stream()
                .filter(item -> ((Number) item.get("classGroupId")).longValue() == groupId)
                .findFirst().orElseThrow();
        assertEquals(1, ((Number) group.get("occupied")).intValue());
        assertEquals(3, ((Number) group.get("available")).intValue());
        given().get("/api/v1/dashboard/overview").then().statusCode(200);
        given().get("/api/v1/dashboard/enrollment-summary").then().statusCode(200);
    }

    @Test
    void guardianCanBeUpdatedWithoutChangingChildLinks() {
        long childId = createChild(true);
        long guardianId = given().get("/api/v1/children/{id}", childId)
                .then().statusCode(200).extract().jsonPath().getLong("guardians[0].id");

        given().contentType(ContentType.JSON)
                .body(Map.of("fullName", "  Responsável atualizado  ", "relationship", "  Pai  ",
                        "phone", "  61988887777  ", "email", "pai@example.com"))
                .put("/api/v1/guardians/{id}", guardianId)
                .then().statusCode(200)
                .body("id", equalTo((int) guardianId))
                .body("fullName", equalTo("Responsável atualizado"))
                .body("relationship", equalTo("Pai"))
                .body("phone", equalTo("61988887777"))
                .body("email", equalTo("pai@example.com"))
                .body("children", hasSize(1))
                .body("children[0].id", equalTo((int) childId));

        given().get("/api/v1/guardians/{id}", guardianId).then().statusCode(200)
                .body("fullName", equalTo("Responsável atualizado"))
                .body("relationship", equalTo("Pai"))
                .body("phone", equalTo("61988887777"))
                .body("email", equalTo("pai@example.com"))
                .body("children[0].id", equalTo((int) childId));
        given().get("/api/v1/children/{id}", childId).then().statusCode(200)
                .body("guardians", hasSize(1))
                .body("guardians[0].id", equalTo((int) guardianId))
                .body("guardians[0].fullName", equalTo("Responsável atualizado"))
                .body("guardians[0].relationship", equalTo("Pai"));
        given().get("/api/v1/guardians").then().statusCode(200)
                .body("fullName", hasItem("Responsável atualizado"));
    }

    @Test
    void guardianUpdateAllowsAnOptionalEmail() {
        long guardianId = id(given().contentType(ContentType.JSON)
                .body(Map.of("fullName", "Responsável sem vínculo", "relationship", "Mãe",
                        "phone", "61999990000", "email", "mae@example.com"))
                .post("/api/v1/guardians").then().statusCode(201).extract().response());
        given().contentType(ContentType.JSON)
                .body(Map.of("fullName", "Responsável sem vínculo", "relationship", "Mãe",
                        "phone", "61999990000"))
                .put("/api/v1/guardians/{id}", guardianId)
                .then().statusCode(200).body("email", nullValue()).body("children", hasSize(0));
        given().get("/api/v1/guardians/{id}", guardianId)
                .then().statusCode(200).body("email", nullValue());
    }

    @Test
    void guardianUpdateRejectsMissingRecordsAndInvalidRequestsWithoutPartialChanges() {
        long childId = createChild(true);
        long guardianId = given().get("/api/v1/children/{id}", childId)
                .then().statusCode(200).extract().jsonPath().getLong("guardians[0].id");
        String originalName = given().get("/api/v1/guardians/{id}", guardianId)
                .then().statusCode(200).extract().path("fullName");
        Map<String, String> valid = Map.of("fullName", "Responsável atualizado",
                "relationship", "Pai", "phone", "61999990000", "email", "pai@example.com");
        given().contentType(ContentType.JSON).body(valid)
                .put("/api/v1/guardians/{id}", Long.MAX_VALUE)
                .then().statusCode(404).body("message", equalTo("Responsável não encontrado."));
        for (String field : List.of("fullName", "relationship", "phone", "email")) {
            Map<String, String> invalid = new HashMap<>(valid);
            invalid.put(field, field.equals("email") ? "email-invalido" : " ");
            given().contentType(ContentType.JSON).body(invalid)
                    .put("/api/v1/guardians/{id}", guardianId)
                    .then().statusCode(400).body("code", equalTo("validation_error"));
        }
        given().contentType(ContentType.JSON).body(Map.of())
                .put("/api/v1/guardians/{id}", guardianId).then().statusCode(400);
        given().get("/api/v1/guardians/{id}", guardianId).then().statusCode(200)
                .body("fullName", equalTo(originalName)).body("children[0].id", equalTo((int) childId));
    }

    @Test
    void childGuardianCanBeReplacedWithoutDeletingGuardianRecords() {
        long childId = createChild(true);
        long otherChildId = createChild(true);
        long oldGuardianId = given().get("/api/v1/children/{id}", childId)
                .then().statusCode(200).extract().jsonPath().getLong("guardians[0].id");
        long newGuardianId = given().get("/api/v1/children/{id}", otherChildId)
                .then().statusCode(200).extract().jsonPath().getLong("guardians[0].id");

        given().contentType(ContentType.JSON).body(Map.of("guardianId", newGuardianId))
                .post("/api/v1/children/{id}/guardians", childId).then().statusCode(200)
                .body("guardians", hasSize(2));
        for (int attempt = 0; attempt < 2; attempt++) {
            given().contentType(ContentType.JSON).body(Map.of("guardianId", newGuardianId))
                    .put("/api/v1/children/{id}/guardians", childId)
                    .then().statusCode(200).body("guardians", hasSize(1))
                    .body("guardians[0].id", equalTo((int) newGuardianId));
        }
        given().get("/api/v1/children/{id}", childId).then().statusCode(200)
                .body("guardians", hasSize(1)).body("guardians[0].id", equalTo((int) newGuardianId));
        given().get("/api/v1/guardians/{id}", oldGuardianId).then().statusCode(200);
        given().get("/api/v1/children/{id}", otherChildId).then().statusCode(200)
                .body("guardians[0].id", equalTo((int) newGuardianId));
        long withoutGuardian = createChild(false);
        given().contentType(ContentType.JSON).body(Map.of("guardianId", newGuardianId))
                .put("/api/v1/children/{id}/guardians", withoutGuardian)
                .then().statusCode(200).body("guardians", hasSize(1));
    }

    @Test
    void invalidGuardianReplacementPreservesTheExistingLink() {
        long childId = createChild(true);
        long guardianId = given().get("/api/v1/children/{id}", childId)
                .then().statusCode(200).extract().jsonPath().getLong("guardians[0].id");
        given().contentType(ContentType.JSON).body(Map.of("guardianId", Long.MAX_VALUE))
                .put("/api/v1/children/{id}/guardians", childId)
                .then().statusCode(404).body("message", equalTo("Responsável não encontrado."));
        given().contentType(ContentType.JSON).body(Map.of())
                .put("/api/v1/children/{id}/guardians", childId).then().statusCode(400);
        given().contentType(ContentType.JSON).body(Map.of("guardianId", guardianId))
                .put("/api/v1/children/{id}/guardians", Long.MAX_VALUE)
                .then().statusCode(404).body("message", equalTo("Criança não encontrada."));
        given().get("/api/v1/children/{id}", childId).then().statusCode(200)
                .body("guardians", hasSize(1)).body("guardians[0].id", equalTo((int) guardianId));
    }

    @Test
    void activeClassGroupsEndpointExcludesInactiveGroupsWithoutChangingTheGeneralList() {
        long activeId = createActiveGroup(4);
        long inactiveId = id(given().contentType(ContentType.JSON)
                .body(groupUpdate(createClassroom(), 4, academicYear))
                .post("/api/v1/class-groups")
                .then().statusCode(201).extract().response());
        enroll(createChild(true), activeId).then().statusCode(201);

        List<Map<String, Object>> activeGroups = given().get("/api/v1/class-groups/active")
                .then().statusCode(200).extract().jsonPath().getList("");
        assertTrue(activeGroups.stream()
                .allMatch(group -> "ACTIVE".equals(group.get("status"))));
        assertFalse(activeGroups.stream()
                .anyMatch(group -> ((Number) group.get("id")).longValue() == inactiveId));
        Map<String, Object> active = activeGroups.stream()
                .filter(group -> ((Number) group.get("id")).longValue() == activeId)
                .findFirst().orElseThrow();
        assertEquals(1, ((Number) active.get("occupied")).intValue());
        assertEquals(3, ((Number) active.get("available")).intValue());

        given().get("/api/v1/class-groups").then().statusCode(200)
                .body("id", hasItem((int) inactiveId));
    }

    @Test
    void classGroupCanBeUpdatedAndChangesArePersisted() {
        long groupId = createActiveGroup(4);
        long classroomId = createClassroom();
        Map<String, Object> request = groupUpdate(classroomId, 6, academicYear + 1);

        given().contentType(ContentType.JSON).body(request)
                .put("/api/v1/class-groups/{id}", groupId)
                .then().statusCode(200)
                .body("id", equalTo((int) groupId))
                .body("name", equalTo("Turma atualizada"))
                .body("educationalStage", equalTo("Maternal"))
                .body("academicYear", equalTo(academicYear + 1))
                .body("capacity", equalTo(6))
                .body("classroomId", equalTo((int) classroomId))
                .body("status", equalTo("ACTIVE"))
                .body("occupied", equalTo(0))
                .body("available", equalTo(6));

        Map<String, Object> saved = given().get("/api/v1/class-groups")
                .then().statusCode(200).extract().jsonPath().<Map<String, Object>>getList("")
                .stream().filter(group -> ((Number) group.get("id")).longValue() == groupId)
                .findFirst().orElseThrow();
        assertEquals("Turma atualizada", saved.get("name"));
        assertEquals("Maternal", saved.get("educationalStage"));
        assertEquals(academicYear + 1, ((Number) saved.get("academicYear")).intValue());
        assertEquals(6, ((Number) saved.get("capacity")).intValue());
        assertEquals(classroomId, ((Number) saved.get("classroomId")).longValue());
        assertEquals("ACTIVE", saved.get("status"));
    }

    @Test
    void classGroupUpdateRejectsMissingRecordsAndInvalidRequests() {
        long groupId = createActiveGroup(4);
        long classroomId = createClassroom();

        given().contentType(ContentType.JSON).body(groupUpdate(classroomId, 4, academicYear))
                .put("/api/v1/class-groups/{id}", Long.MAX_VALUE)
                .then().statusCode(404).body("message", equalTo("Turma não encontrada."));
        given().contentType(ContentType.JSON).body(groupUpdate(Long.MAX_VALUE, 4, academicYear))
                .put("/api/v1/class-groups/{id}", groupId)
                .then().statusCode(404).body("message", equalTo("Sala não encontrada."));
        given().contentType(ContentType.JSON).body(groupUpdate(classroomId, 21, academicYear))
                .put("/api/v1/class-groups/{id}", groupId)
                .then().statusCode(409)
                .body("message", equalTo("A capacidade da turma não pode exceder a capacidade da sala."));
        given().contentType(ContentType.JSON).body(groupUpdate(classroomId, 0, academicYear))
                .put("/api/v1/class-groups/{id}", groupId)
                .then().statusCode(400).body("code", equalTo("validation_error"));
        given().contentType(ContentType.JSON).body(Map.of())
                .put("/api/v1/class-groups/{id}", groupId)
                .then().statusCode(400).body("code", equalTo("validation_error"));
    }

    @Test
    void classGroupUpdatePreservesActiveEnrollments() {
        long groupId = createActiveGroup(4);
        long classroomId = createClassroom();
        enroll(createChild(true), groupId).then().statusCode(201);
        enroll(createChild(true), groupId).then().statusCode(201);

        given().contentType(ContentType.JSON).body(groupUpdate(classroomId, 1, academicYear))
                .put("/api/v1/class-groups/{id}", groupId)
                .then().statusCode(409)
                .body("message", equalTo("A capacidade da turma não pode ser menor que o número de matrículas ativas."));
        given().contentType(ContentType.JSON).body(groupUpdate(classroomId, 4, academicYear + 1))
                .put("/api/v1/class-groups/{id}", groupId)
                .then().statusCode(409)
                .body("message", equalTo("Não é possível alterar o período letivo de uma turma com matrículas ativas."));
        given().contentType(ContentType.JSON).body(groupUpdate(classroomId, 2, academicYear))
                .put("/api/v1/class-groups/{id}", groupId)
                .then().statusCode(200)
                .body("status", equalTo("ACTIVE"))
                .body("occupied", equalTo(2))
                .body("available", equalTo(0));
    }

    private Map<String, Object> groupUpdate(long classroomId, int capacity, int year) {
        return Map.of("name", "  Turma atualizada  ", "educationalStage", "  Maternal  ",
                "academicYear", year, "capacity", capacity, "classroomId", classroomId);
    }

    private long createActiveGroup(int capacity) {
        long classroomId = createClassroom();
        long groupId = id(given().contentType(ContentType.JSON)
                .body(Map.of(
                        "name", "Turma " + System.nanoTime(),
                        "educationalStage", "Pré-escola",
                        "academicYear", academicYear,
                        "capacity", capacity,
                        "classroomId", classroomId))
                .post("/api/v1/class-groups")
                .then()
                .statusCode(201)
                .extract()
                .response());
        long staffId = createStaff("Professora responsável");
        given().contentType(ContentType.JSON)
                .body(Map.of("staffMemberId", staffId, "assignmentRole", "RESPONSIBLE"))
                .post("/api/v1/class-groups/{id}/staff-assignments", groupId)
                .then()
                .statusCode(201);
        given().post("/api/v1/class-groups/{id}/activate", groupId)
                .then()
                .statusCode(200);
        return groupId;
    }

    private long createClassroom() {
        long unitId = id(given().contentType(ContentType.JSON)
                .body(Map.of("name", "Unidade " + System.nanoTime(), "address", "Rua de teste"))
                .post("/api/v1/school-units")
                .then()
                .statusCode(201)
                .extract()
                .response());
        return id(given().contentType(ContentType.JSON)
                .body(Map.of("name", "Sala " + System.nanoTime(), "capacity", 20, "schoolUnitId", unitId))
                .post("/api/v1/classrooms")
                .then()
                .statusCode(201)
                .extract()
                .response());
    }

    private long createStaff(String role) {
        return id(given().contentType(ContentType.JSON)
                .body(Map.of(
                        "fullName", role + " " + System.nanoTime(),
                        "professionalRole", role,
                        "status", "ACTIVE"))
                .post("/api/v1/staff")
                .then()
                .statusCode(201)
                .extract()
                .response());
    }

    private long createChild(boolean withGuardian) {
        long childId = id(given().contentType(ContentType.JSON)
                .body(Map.of(
                        "fullName", "Criança de teste " + System.nanoTime(),
                        "birthDate", LocalDate.now().minusYears(4).toString()))
                .post("/api/v1/children")
                .then()
                .statusCode(201)
                .extract()
                .response());
        if (withGuardian) {
            long guardianId = id(given().contentType(ContentType.JSON)
                    .body(Map.of(
                            "fullName", "Responsável " + System.nanoTime(),
                            "relationship", "Responsável",
                            "phone", "61999990000"))
                    .post("/api/v1/guardians")
                    .then()
                    .statusCode(201)
                    .extract()
                    .response());
            given().contentType(ContentType.JSON)
                    .body(Map.of("guardianId", guardianId))
                    .post("/api/v1/children/{id}/guardians", childId)
                    .then()
                    .statusCode(200);
        }
        return childId;
    }

    private Map<String, Object> enrollment(long childId, long groupId) {
        return Map.of("childId", childId, "classGroupId", groupId, "academicYear", academicYear);
    }

    private Response enroll(long childId, long groupId) {
        return given().contentType(ContentType.JSON)
                .body(enrollment(childId, groupId))
                .post("/api/v1/enrollments");
    }

    private long openAttendance(long groupId) {
        return id(given().contentType(ContentType.JSON)
                .body(Map.of("classGroupId", groupId, "attendanceDate", LocalDate.now().toString()))
                .post("/api/v1/attendance-sessions")
                .then()
                .statusCode(201)
                .extract()
                .response());
    }

    private long id(Response response) {
        return ((Number) response.path("id")).longValue();
    }
}
