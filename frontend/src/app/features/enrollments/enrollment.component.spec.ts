import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { of, Subject, throwError } from 'rxjs';
import { ConfirmationService, MessageService } from 'primeng/api';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ChildrenApiService } from '../../core/services/children-api.service';
import { EnrollmentsApiService } from '../../core/services/enrollments-api.service';
import { SchoolStructureApiService } from '../../core/services/school-structure-api.service';
import { EnrollmentComponent } from './enrollment.component';

@Component({
  imports: [EnrollmentComponent, ConfirmDialogModule],
  template: '<app-enrollment /><p-confirmdialog />',
})
class EnrollmentTestHost {}

describe('EnrollmentComponent', () => {
  const year = new Date().getFullYear();
  const originalScrollIntoView = HTMLElement.prototype.scrollIntoView;
  const child = { id: 1, fullName: 'Criança Exemplo', birthDate: '2021-01-10' };
  const group = { id: 4, name: 'Turma Girassol', capacity: 2, status: 'ACTIVE' };
  let enrollmentsApi: {
    list: ReturnType<typeof vi.fn>;
    create: ReturnType<typeof vi.fn>;
    transfer: ReturnType<typeof vi.fn>;
    cancel: ReturnType<typeof vi.fn>;
  };
  let component: EnrollmentComponent;
  let confirmation: ConfirmationService;
  let fixture: ComponentFixture<EnrollmentComponent>;
  let hostFixture: ComponentFixture<EnrollmentTestHost> | undefined;
  let childrenApi: { list: ReturnType<typeof vi.fn>; getChild: ReturnType<typeof vi.fn> };
  let schoolApi: { list: ReturnType<typeof vi.fn> };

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
    childrenApi = {
      list: vi.fn(() => of([child])),
      getChild: vi.fn(() => of({ ...child, status: 'ACTIVE', guardians: [{ id: 3 }] })),
    };
    schoolApi = { list: vi.fn(() => of([group])) };
    enrollmentsApi = {
      list: vi.fn(() => of([])),
      create: vi.fn(() => of({ id: 10 })),
      transfer: vi.fn(() => of({ id: 10 })),
      cancel: vi.fn(() => of(void 0)),
    };
    TestBed.configureTestingModule({
      imports: [EnrollmentComponent, EnrollmentTestHost],
      providers: [
        { provide: ChildrenApiService, useValue: childrenApi },
        { provide: SchoolStructureApiService, useValue: schoolApi },
        { provide: EnrollmentsApiService, useValue: enrollmentsApi },
        ConfirmationService,
        MessageService,
      ],
    });
    await TestBed.compileComponents();
    fixture = TestBed.createComponent(EnrollmentComponent);
    component = fixture.componentInstance;
    hostFixture = undefined;
    confirmation = TestBed.inject(ConfirmationService);
  });

  afterEach(() => {
    fixture.destroy();
    hostFixture?.destroy();
    vi.unstubAllGlobals();
    if (originalScrollIntoView) {
      HTMLElement.prototype.scrollIntoView = originalScrollIntoView;
    } else {
      Reflect.deleteProperty(HTMLElement.prototype, 'scrollIntoView');
    }
  });

  it('checks seats and creates the enrollment after confirmation', () => {
    vi.spyOn(confirmation, 'confirm').mockImplementation((options) => options.accept?.());
    component.enrollmentForm.setValue({ childId: 1, academicYear: year, classGroupId: 4 });

    component.checkAvailability();
    expect(component.availableSeats()).toBe(2);
    component.requestEnrollment();

    expect(enrollmentsApi.create).toHaveBeenCalledWith({
      childId: 1,
      classGroupId: 4,
      academicYear: year,
    });
  });

  it('blocks a duplicate active enrollment for the same class and year', () => {
    enrollmentsApi.list.mockReturnValue(
      of([{ id: 11, childId: 1, classGroupId: 4, academicYear: year, status: 'ACTIVE' }]),
    );
    component.load();
    component.enrollmentForm.setValue({ childId: 1, academicYear: year, classGroupId: 4 });
    component.checkAvailability();

    component.requestEnrollment();

    expect(enrollmentsApi.create).not.toHaveBeenCalled();
    expect(component.availabilityError()).toContain('já possui matrícula ativa');
  });

  it('refreshes vacancy data and counts only active enrollments in the selected class and year', () => {
    expect(component.availableSeats()).toBeNull();
    schoolApi.list.mockReturnValue(of([{ ...group, capacity: 3 }]));
    enrollmentsApi.list.mockReturnValue(
      of([
        { id: 10, childId: 2, classGroupId: 4, academicYear: year, status: 'ACTIVE' },
        { id: 11, childId: 3, classGroupId: 4, academicYear: year - 1, status: 'ACTIVE' },
        { id: 12, childId: 4, classGroupId: 4, academicYear: year, status: 'CANCELLED' },
        { id: 13, childId: 5, classGroupId: 5, academicYear: year, status: 'ACTIVE' },
      ]),
    );
    component.enrollmentForm.setValue({ childId: 1, academicYear: year, classGroupId: 4 });
    component.checkAvailability();
    expect(component.availableSeats()).toBe(2);
    expect(childrenApi.getChild).toHaveBeenCalledWith(1);
    expect(enrollmentsApi.list).toHaveBeenCalledTimes(2);
    expect(schoolApi.list).toHaveBeenCalledTimes(2);
  });

  it('does not confirm a full class', () => {
    schoolApi.list.mockReturnValue(of([{ ...group, capacity: 1 }]));
    enrollmentsApi.list.mockReturnValue(
      of([{ id: 10, childId: 2, classGroupId: 4, academicYear: year, status: 'ACTIVE' }]),
    );
    const confirm = vi.spyOn(confirmation, 'confirm');
    component.enrollmentForm.setValue({ childId: 1, academicYear: year, classGroupId: 4 });
    component.checkAvailability();
    component.requestEnrollment();
    expect(component.availableSeats()).toBe(0);
    expect(component.availabilityError()).toContain('Não há vagas');
    expect(confirm).not.toHaveBeenCalled();
    expect(enrollmentsApi.create).not.toHaveBeenCalled();
  });

  it('rejects invalid and closed periods, inactive classes and children without a guardian', () => {
    component.enrollmentForm.setValue({ childId: 1, academicYear: 1999, classGroupId: 4 });
    component.checkAvailability();
    expect(component.availabilityError()).toContain('período letivo válido');
    component.enrollmentForm.controls.academicYear.setValue(year - 1);
    component.checkAvailability();
    expect(component.availabilityError()).toContain('encerrado');
    expect(childrenApi.getChild).not.toHaveBeenCalled();

    component.enrollmentForm.controls.academicYear.setValue(year);
    schoolApi.list.mockReturnValue(of([{ ...group, status: 'INACTIVE' }]));
    component.checkAvailability();
    expect(component.availabilityError()).toContain('não está ativa');
    schoolApi.list.mockReturnValue(of([group]));
    childrenApi.getChild.mockReturnValue(of({ ...child, status: 'ACTIVE', guardians: [] }));
    component.checkAvailability();
    expect(component.availabilityError()).toContain('responsável vinculado');
    childrenApi.getChild.mockReturnValue(
      of({ ...child, status: 'INACTIVE', guardians: [{ id: 3 }] }),
    );
    component.checkAvailability();
    expect(component.availabilityError()).toContain('Crianças inativas');
    expect(component.checkedAvailability()).toBe(false);
    expect(enrollmentsApi.create).not.toHaveBeenCalled();
  });

  it('invalidates availability on any selection change and ignores late responses', () => {
    component.enrollmentForm.setValue({ childId: 1, academicYear: year, classGroupId: 4 });
    component.checkAvailability();
    expect(component.availableSeats()).toBe(2);
    component.enrollmentForm.controls.childId.setValue(2);
    expect(component.availableSeats()).toBeNull();

    const pending = new Subject<unknown[]>();
    enrollmentsApi.list.mockReturnValue(pending);
    component.checkAvailability();
    expect(component.checkingAvailability()).toBe(true);
    component.enrollmentForm.controls.academicYear.setValue(year + 1);
    pending.next([]);
    pending.complete();
    expect(component.checkedAvailability()).toBe(false);
    expect(component.checkingAvailability()).toBe(false);
    expect(component.availableSeats()).toBeNull();
  });

  it('shows API failures without marking availability as checked or hiding enrollment errors', () => {
    component.enrollmentForm.setValue({ childId: 1, academicYear: year, classGroupId: 4 });
    enrollmentsApi.list.mockReturnValueOnce(
      throwError(() => new Error('Falha ao consultar vagas')),
    );
    component.checkAvailability();
    expect(component.checkedAvailability()).toBe(false);
    expect(component.availabilityError()).toBe('Falha ao consultar vagas');
    expect(component.checkingAvailability()).toBe(false);

    component.checkAvailability();
    vi.spyOn(confirmation, 'confirm').mockImplementation((options) => options.accept?.());
    enrollmentsApi.create.mockReturnValueOnce(
      throwError(() => new Error('A turma atingiu sua capacidade máxima.')),
    );
    component.requestEnrollment();
    expect(component.availabilityError()).toBe('A turma atingiu sua capacidade máxima.');
    expect(component.saving()).toBe(false);
    expect(component.enrollmentForm.controls.childId.value).toBe(1);
  });

  it('creates an enrollment through the real buttons and confirmation dialog and refreshes history', async () => {
    fixture.destroy();
    hostFixture = TestBed.createComponent(EnrollmentTestHost);
    hostFixture.detectChanges();
    await hostFixture.whenStable();
    component = hostFixture.debugElement.query(By.directive(EnrollmentComponent)).componentInstance;
    expect(component.availableSeats()).toBeNull();
    component.enrollmentForm.setValue({ childId: 1, academicYear: year, classGroupId: 4 });
    hostFixture.detectChanges();
    const consult = Array.from(
      hostFixture.nativeElement.querySelectorAll('button') as NodeListOf<HTMLButtonElement>,
    ).find((button) => button.textContent?.includes('Consultar vagas'))!;
    consult.click();
    hostFixture.detectChanges();
    await hostFixture.whenStable();
    expect(component.availableSeats()).toBe(2);

    const record = { id: 10, childId: 1, classGroupId: 4, academicYear: year, status: 'ACTIVE' };
    enrollmentsApi.create.mockImplementation(() => {
      enrollmentsApi.list.mockReturnValue(of([record]));
      return of(record);
    });
    const submit = Array.from(
      hostFixture.nativeElement.querySelectorAll('button') as NodeListOf<HTMLButtonElement>,
    ).find((button) => button.textContent?.includes('Confirmar matrícula'))!;
    expect(submit.disabled).toBe(false);
    submit.click();
    hostFixture.detectChanges();
    await hostFixture.whenStable();
    expect(enrollmentsApi.create).not.toHaveBeenCalled();
    const accept = Array.from(
      document.querySelectorAll<HTMLButtonElement>('.p-confirmdialog button'),
    ).find((button) => button.textContent?.includes('Confirmar matrícula'))!;
    expect(accept).toBeDefined();
    accept.click();
    hostFixture.detectChanges();
    await hostFixture.whenStable();

    expect(enrollmentsApi.create).toHaveBeenCalledExactlyOnceWith({
      childId: 1,
      academicYear: year,
      classGroupId: 4,
    });
    expect(component.enrollments()).toEqual([record]);
    expect(component.enrollmentForm.controls.childId.value).toBeNull();
    expect(hostFixture.nativeElement.querySelector('.history-card tbody')?.textContent).toContain(
      'Criança Exemplo',
    );
  });
});
