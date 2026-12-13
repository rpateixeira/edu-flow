import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ConfirmationService, MessageService } from 'primeng/api';
import { AttendanceApiService } from '../../core/services/attendance-api.service';
import { ChildrenApiService } from '../../core/services/children-api.service';
import { SchoolStructureApiService } from '../../core/services/school-structure-api.service';
import { AttendanceComponent } from './attendance.component';

describe('AttendanceComponent', () => {
  const child = {
    id: 7,
    fullName: 'Criança Exemplo',
    birthDate: '2021-01-10',
    classGroupId: 4,
    enrollmentStatus: 'ACTIVE',
  };
  const group = { id: 4, name: 'Turma Girassol', capacity: 12, status: 'ACTIVE' };
  let attendanceApi: {
    list: ReturnType<typeof vi.fn>;
    open: ReturnType<typeof vi.fn>;
    saveRecords: ReturnType<typeof vi.fn>;
    close: ReturnType<typeof vi.fn>;
  };
  let component: AttendanceComponent;

  beforeEach(async () => {
    attendanceApi = {
      list: vi.fn(() => of([])),
      open: vi.fn(() => of({ id: 20 })),
      saveRecords: vi.fn(() => of({ id: 20 })),
      close: vi.fn(() => of(void 0)),
    };
    TestBed.configureTestingModule({
      imports: [AttendanceComponent],
      providers: [
        { provide: AttendanceApiService, useValue: attendanceApi },
        { provide: ChildrenApiService, useValue: { list: () => of([child]) } },
        { provide: SchoolStructureApiService, useValue: { list: () => of([group]) } },
        ConfirmationService,
        MessageService,
      ],
    });
    await TestBed.compileComponents();
    component = TestBed.createComponent(AttendanceComponent).componentInstance;
  });

  it('opens a session, marks the children present, and saves records', () => {
    component.attendanceForm.setValue({ attendanceDate: new Date(), classGroupId: 4 });

    component.startSession();
    component.markAllPresent();
    component.saveAttendance();

    expect(attendanceApi.open).toHaveBeenCalledWith({
      classGroupId: 4,
      attendanceDate: expect.any(String),
    });
    expect(component.allMarked()).toBe(true);
    expect(attendanceApi.saveRecords).toHaveBeenCalledWith(20, [
      { childId: 7, attendanceStatus: 'PRESENT', observation: undefined },
    ]);
  });

  it('refuses to open a session for a future date', () => {
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    component.attendanceForm.setValue({ attendanceDate: tomorrow, classGroupId: 4 });

    component.startSession();

    expect(attendanceApi.open).not.toHaveBeenCalled();
    expect(component.sessionError()).toContain('data futura');
  });
});
