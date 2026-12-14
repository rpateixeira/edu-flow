-- Basic demo data loaded whenever Hibernate creates the schema.
INSERT INTO school_units (id, name, address, status)
VALUES (NEXT VALUE FOR school_units_SEQ, 'EduFlow - Unidade Central', 'Rua das Flores, 100', 'ACTIVE');

INSERT INTO classrooms (id, name, capacity, school_unit_id)
SELECT NEXT VALUE FOR classrooms_SEQ, 'Sala Ipê', 16, id
FROM school_units
WHERE name = 'EduFlow - Unidade Central';

INSERT INTO classrooms (id, name, capacity, school_unit_id)
SELECT NEXT VALUE FOR classrooms_SEQ, 'Sala Girassol', 18, id
FROM school_units
WHERE name = 'EduFlow - Unidade Central';

INSERT INTO staff_members (id, fullName, professionalRole, status)
VALUES (NEXT VALUE FOR staff_members_SEQ, 'Ana Martins', 'Professora', 'ACTIVE');

INSERT INTO staff_members (id, fullName, professionalRole, status)
VALUES (NEXT VALUE FOR staff_members_SEQ, 'Caio Souza', 'Educador infantil', 'ACTIVE');

INSERT INTO class_groups (
    id, name, educationalStage, academicYear, capacity, classroom_id, status, version
)
SELECT
    NEXT VALUE FOR class_groups_SEQ, 'Turma Ipê', 'Maternal', YEAR(CURRENT_DATE), 16, id, 'ACTIVE', 0
FROM classrooms
WHERE name = 'Sala Ipê';

INSERT INTO class_groups (
    id, name, educationalStage, academicYear, capacity, classroom_id, status, version
)
SELECT
    NEXT VALUE FOR class_groups_SEQ, 'Turma Girassol', 'Pré-escola', YEAR(CURRENT_DATE), 18, id, 'ACTIVE', 0
FROM classrooms
WHERE name = 'Sala Girassol';

INSERT INTO staff_assignments (id, staff_member_id, class_group_id, assignmentRole)
SELECT NEXT VALUE FOR staff_assignments_SEQ, staff.id, class_group.id, 'RESPONSIBLE'
FROM staff_members staff
CROSS JOIN class_groups class_group
WHERE staff.fullName = 'Ana Martins'
  AND class_group.name = 'Turma Ipê';

INSERT INTO staff_assignments (id, staff_member_id, class_group_id, assignmentRole)
SELECT NEXT VALUE FOR staff_assignments_SEQ, staff.id, class_group.id, 'RESPONSIBLE'
FROM staff_members staff
CROSS JOIN class_groups class_group
WHERE staff.fullName = 'Caio Souza'
  AND class_group.name = 'Turma Girassol';

INSERT INTO children (id, fullName, birthDate, status)
VALUES (NEXT VALUE FOR children_SEQ, 'Maria Oliveira', DATE '2022-04-12', 'ACTIVE');

INSERT INTO children (id, fullName, birthDate, status)
VALUES (NEXT VALUE FOR children_SEQ, 'João Ferreira', DATE '2021-09-03', 'ACTIVE');

INSERT INTO children (id, fullName, birthDate, status)
VALUES (NEXT VALUE FOR children_SEQ, 'Helena Costa', DATE '2020-02-21', 'ACTIVE');

INSERT INTO children (id, fullName, birthDate, status)
VALUES (NEXT VALUE FOR children_SEQ, 'Theo Almeida', DATE '2023-01-15', 'ACTIVE');

INSERT INTO guardians (id, fullName, relationship, phone)
VALUES (NEXT VALUE FOR guardians_SEQ, 'Carolina Oliveira', 'Responsável', '(61) 90000-0001');

INSERT INTO guardians (id, fullName, relationship, phone)
VALUES (NEXT VALUE FOR guardians_SEQ, 'Rafael Ferreira', 'Responsável', '(61) 90000-0002');

INSERT INTO guardians (id, fullName, relationship, phone)
VALUES (NEXT VALUE FOR guardians_SEQ, 'Patrícia Costa', 'Responsável', '(61) 90000-0003');

INSERT INTO guardians (id, fullName, relationship, phone)
VALUES (NEXT VALUE FOR guardians_SEQ, 'Bruno Almeida', 'Responsável', '(61) 90000-0004');

INSERT INTO child_guardians (child_id, guardian_id)
SELECT child.id, guardian.id
FROM children child
CROSS JOIN guardians guardian
WHERE child.fullName = 'Maria Oliveira'
  AND guardian.fullName = 'Carolina Oliveira';

INSERT INTO child_guardians (child_id, guardian_id)
SELECT child.id, guardian.id
FROM children child
CROSS JOIN guardians guardian
WHERE child.fullName = 'João Ferreira'
  AND guardian.fullName = 'Rafael Ferreira';

INSERT INTO child_guardians (child_id, guardian_id)
SELECT child.id, guardian.id
FROM children child
CROSS JOIN guardians guardian
WHERE child.fullName = 'Helena Costa'
  AND guardian.fullName = 'Patrícia Costa';

INSERT INTO child_guardians (child_id, guardian_id)
SELECT child.id, guardian.id
FROM children child
CROSS JOIN guardians guardian
WHERE child.fullName = 'Theo Almeida'
  AND guardian.fullName = 'Bruno Almeida';

INSERT INTO enrollments (id, child_id, class_group_id, academicYear, enrollmentDate, status)
SELECT NEXT VALUE FOR enrollments_SEQ, child.id, class_group.id, YEAR(CURRENT_DATE), CURRENT_DATE, 'ACTIVE'
FROM children child
CROSS JOIN class_groups class_group
WHERE child.fullName IN ('Maria Oliveira', 'João Ferreira')
  AND class_group.name = 'Turma Girassol';

INSERT INTO enrollments (id, child_id, class_group_id, academicYear, enrollmentDate, status)
SELECT NEXT VALUE FOR enrollments_SEQ, child.id, class_group.id, YEAR(CURRENT_DATE), CURRENT_DATE, 'ACTIVE'
FROM children child
CROSS JOIN class_groups class_group
WHERE child.fullName = 'Helena Costa'
  AND class_group.name = 'Turma Ipê';

INSERT INTO enrollments (id, child_id, class_group_id, academicYear, enrollmentDate, status)
SELECT NEXT VALUE FOR enrollments_SEQ, child.id, class_group.id, YEAR(CURRENT_DATE), CURRENT_DATE, 'PENDING'
FROM children child
CROSS JOIN class_groups class_group
WHERE child.fullName = 'Theo Almeida'
  AND class_group.name = 'Turma Ipê';

INSERT INTO attendance_sessions (id, class_group_id, attendance_date, status)
SELECT NEXT VALUE FOR attendance_sessions_SEQ, id, CURRENT_DATE, 'OPEN'
FROM class_groups
WHERE name = 'Turma Girassol';

INSERT INTO attendance_records (id, attendance_session_id, child_id, attendance_status)
SELECT NEXT VALUE FOR attendance_records_SEQ, session.id, child.id, 'PRESENT'
FROM attendance_sessions session
CROSS JOIN children child
CROSS JOIN class_groups class_group
WHERE session.class_group_id = class_group.id
  AND class_group.name = 'Turma Girassol'
  AND child.fullName IN ('Maria Oliveira', 'João Ferreira');

INSERT INTO daily_class_records (
    id, class_group_id, staff_member_id, recordDate, activities, observations
)
SELECT NEXT VALUE FOR daily_class_records_SEQ, class_group.id, staff.id, CURRENT_DATE,
       'Leitura compartilhada e exploração de elementos da natureza.',
       'As crianças participaram das propostas coletivas.'
FROM class_groups class_group
CROSS JOIN staff_members staff
WHERE class_group.name = 'Turma Girassol'
  AND staff.fullName = 'Caio Souza';

INSERT INTO child_daily_notes (
    id, child_id, class_group_id, staff_member_id, recordDate, description
)
SELECT NEXT VALUE FOR child_daily_notes_SEQ, child.id, class_group.id, staff.id, CURRENT_DATE,
       'Participou com interesse da leitura compartilhada.'
FROM children child
CROSS JOIN class_groups class_group
CROSS JOIN staff_members staff
WHERE child.fullName = 'Maria Oliveira'
  AND class_group.name = 'Turma Girassol'
  AND staff.fullName = 'Caio Souza';
