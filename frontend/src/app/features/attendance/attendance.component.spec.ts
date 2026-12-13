import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ConfirmationService, MessageService } from 'primeng/api';
import { AttendanceApiService } from '../../core/services/attendance-api.service';
import { ChildrenApiService } from '../../core/services/children-api.service';
import { SchoolStructureApiService } from '../../core/services/school-structure-api.service';
import { AttendanceComponent } from './attendance.component';

describe('AttendanceComponent', () => {
  const originalScrollIntoView = HTMLElement.prototype.scrollIntoView;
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
  let fixture: ComponentFixture<AttendanceComponent>;

  beforeEach(async () => {
    HTMLElement.prototype.scrollIntoView = vi.fn();
    vi.stubGlobal(
      'matchMedia',
      vi.fn(() => ({
        matches: false,
        addEventListener: vi.fn(),
        removeEventListener: vi.fn(),
      })),
    );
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
    fixture = TestBed.createComponent(AttendanceComponent);
    component = fixture.componentInstance;
  });

  afterEach(() => {
    fixture.destroy();
    vi.unstubAllGlobals();
    if (originalScrollIntoView) {
      HTMLElement.prototype.scrollIntoView = originalScrollIntoView;
    } else {
      Reflect.deleteProperty(HTMLElement.prototype, 'scrollIntoView');
    }
  });

  it('changes the first child to absent without recreating the row and preserves observation focus', async () => {
    component.allChildren.set([child, { ...child, id: 8, fullName: 'Outra criança' }]);
    component.attendanceForm.setValue({ attendanceDate: new Date(), classGroupId: 4 });
    component.startSession();
    component.markAllPresent();
    fixture.detectChanges();
    await fixture.whenStable();

    const row = fixture.nativeElement.querySelector('tbody tr') as HTMLElement;
    const select = row.querySelector('p-select') as HTMLElement;
    const combo = row.querySelector('[role="combobox"]') as HTMLElement;
    const observation = row.querySelector('input.observation-input') as HTMLInputElement;
    const tableContainer = row.closest('.p-datatable-table-container') as HTMLElement;
    tableContainer.scrollLeft = 40;
    tableContainer.scrollTop = 20;

    combo.click();
    fixture.detectChanges();
    await fixture.whenStable();
    const absent = Array.from(document.querySelectorAll<HTMLElement>('[role="option"]')).find(
      (option) => option.textContent?.includes('Ausente'),
    )!;
    expect(absent).toBeDefined();
    await vi.waitFor(() => expect(tableContainer.contains(absent)).toBe(false));
    absent.click();
    fixture.detectChanges();
    await fixture.whenStable();

    expect(component.marks()[0].attendanceStatus).toBe('ABSENT');
    expect(component.marks()[1].attendanceStatus).toBe('PRESENT');
    expect(fixture.nativeElement.querySelector('tbody tr')).toBe(row);
    expect(row.querySelector('p-select')).toBe(select);
    expect(tableContainer.scrollLeft).toBe(40);
    expect(tableContainer.scrollTop).toBe(20);

    observation.focus();
    observation.value = 'Não compareceu';
    observation.dispatchEvent(new Event('input', { bubbles: true }));
    fixture.detectChanges();
    await fixture.whenStable();
    expect(document.activeElement).toBe(observation);
    expect(component.marks()[0].observation).toBe('Não compareceu');
    expect(row.querySelector('input.observation-input')).toBe(observation);

    component.saveAttendance();
    expect(attendanceApi.saveRecords).toHaveBeenCalledWith(20, [
      { childId: 7, attendanceStatus: 'ABSENT', observation: 'Não compareceu' },
      { childId: 8, attendanceStatus: 'PRESENT', observation: undefined },
    ]);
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
