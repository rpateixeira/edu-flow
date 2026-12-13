import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ConfirmationService, MessageService } from 'primeng/api';
import { ChildrenApiService } from '../../core/services/children-api.service';
import { EnrollmentsApiService } from '../../core/services/enrollments-api.service';
import { SchoolStructureApiService } from '../../core/services/school-structure-api.service';
import { EnrollmentComponent } from './enrollment.component';

describe('EnrollmentComponent', () => {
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

  beforeEach(async () => {
    enrollmentsApi = {
      list: vi.fn(() => of([])),
      create: vi.fn(() => of({ id: 10 })),
      transfer: vi.fn(() => of({ id: 10 })),
      cancel: vi.fn(() => of(void 0)),
    };
    TestBed.configureTestingModule({
      imports: [EnrollmentComponent],
      providers: [
        { provide: ChildrenApiService, useValue: { list: () => of([child]) } },
        { provide: SchoolStructureApiService, useValue: { list: () => of([group]) } },
        { provide: EnrollmentsApiService, useValue: enrollmentsApi },
        ConfirmationService,
        MessageService,
      ],
    });
    await TestBed.compileComponents();
    component = TestBed.createComponent(EnrollmentComponent).componentInstance;
    confirmation = TestBed.inject(ConfirmationService);
  });

  it('checks seats and creates the enrollment after confirmation', () => {
    vi.spyOn(confirmation, 'confirm').mockImplementation((options) => options.accept?.());
    component.enrollmentForm.setValue({ childId: 1, academicYear: 2026, classGroupId: 4 });

    component.checkAvailability();
    expect(component.availableSeats()).toBe(2);
    component.requestEnrollment();

    expect(enrollmentsApi.create).toHaveBeenCalledWith({
      childId: 1,
      classGroupId: 4,
      academicYear: 2026,
    });
  });

  it('blocks a duplicate active enrollment for the same class and year', () => {
    enrollmentsApi.list.mockReturnValue(
      of([{ id: 11, childId: 1, classGroupId: 4, academicYear: 2026, status: 'ACTIVE' }]),
    );
    component.load();
    component.enrollmentForm.setValue({ childId: 1, academicYear: 2026, classGroupId: 4 });
    component.checkAvailability();

    component.requestEnrollment();

    expect(enrollmentsApi.create).not.toHaveBeenCalled();
    expect(component.availabilityError()).toContain('já possui matrícula ativa');
  });
});
