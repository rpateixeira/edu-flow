import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { MessageService } from 'primeng/api';
import { of, Subject, throwError } from 'rxjs';
import { ChildrenApiService } from '../../core/services/children-api.service';
import { DailyRecordsApiService } from '../../core/services/daily-records-api.service';
import { GuardiansApiService } from '../../core/services/guardians-api.service';
import { SchoolStructureApiService } from '../../core/services/school-structure-api.service';
import { StaffApiService } from '../../core/services/staff-api.service';
import { ResourcePageComponent } from './resource-page.component';

describe('ResourcePageComponent child form', () => {
  const originalScrollIntoView = HTMLElement.prototype.scrollIntoView;
  let fixture: ComponentFixture<ResourcePageComponent>;
  let childrenApi: {
    selectResource: ReturnType<typeof vi.fn>;
    list: ReturnType<typeof vi.fn>;
    create: ReturnType<typeof vi.fn>;
    getChild: ReturnType<typeof vi.fn>;
    replaceGuardian: ReturnType<typeof vi.fn>;
  };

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
      selectResource: vi.fn(),
      list: vi.fn(() => of([])),
      create: vi.fn(() => of({ id: 1 })),
      getChild: vi.fn(() => of({ id: 1, guardians: [{ id: 3, fullName: 'Responsável atual' }] })),
      replaceGuardian: vi.fn(() => of({ id: 1 })),
    };
    await TestBed.configureTestingModule({
      imports: [ResourcePageComponent],
      providers: [
        { provide: ActivatedRoute, useValue: { data: of({ resource: 'children' }) } },
        { provide: ChildrenApiService, useValue: childrenApi },
        {
          provide: GuardiansApiService,
          useValue: {
            list: () =>
              of([
                { id: 3, fullName: 'Responsável atual' },
                { id: 4, fullName: 'Novo responsável' },
              ]),
          },
        },
        MessageService,
      ],
    }).compileComponents();
    fixture = TestBed.createComponent(ResourcePageComponent);
    fixture.detectChanges();
    await fixture.whenStable();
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

  async function fillAndSubmit(): Promise<void> {
    fixture.componentInstance.openCreate();
    fixture.detectChanges();
    await fixture.whenStable();

    const name = document.getElementById('field-fullName') as HTMLInputElement;
    name.value = 'Criança Exemplo';
    name.dispatchEvent(new Event('input', { bubbles: true }));

    const birthDate = document.getElementById('field-birthDate') as HTMLInputElement;
    birthDate.dispatchEvent(new KeyboardEvent('keydown', { key: '2', bubbles: true }));
    birthDate.value = '10/01/2022';
    birthDate.dispatchEvent(new Event('input', { bubbles: true }));
    birthDate.dispatchEvent(new Event('blur', { bubbles: true }));

    const status = document.getElementById('field-status') as HTMLElement;
    status.click();
    fixture.detectChanges();
    await fixture.whenStable();
    const option = document.querySelector('[role="option"]') as HTMLElement;
    option.click();
    fixture.detectChanges();
    await fixture.whenStable();

    expect(fixture.componentInstance.form.getRawValue()).toEqual({
      fullName: 'Criança Exemplo',
      birthDate: new Date(2022, 0, 10),
      status: 'ACTIVE',
    });

    const save = Array.from(document.querySelectorAll('button')).find((button) =>
      button.textContent?.includes('Salvar'),
    )!;
    save.click();
    fixture.detectChanges();
    await fixture.whenStable();
  }

  it('creates a child from the filled dialog', async () => {
    await fillAndSubmit();

    expect(childrenApi.create).toHaveBeenCalledWith({
      fullName: 'Criança Exemplo',
      birthDate: '2022-01-10',
      status: 'ACTIVE',
    });
    expect(fixture.componentInstance.dialogVisible()).toBe(false);
  });

  it('creates another child after reopening the dialog', async () => {
    await fillAndSubmit();
    await fillAndSubmit();

    expect(childrenApi.create).toHaveBeenCalledTimes(2);
  });

  it('preselects the current guardian and replaces it with the selected guardian', async () => {
    fixture.componentInstance.openGuardianLink({ id: 1 });
    fixture.detectChanges();
    await fixture.whenStable();

    expect(childrenApi.getChild).toHaveBeenCalledWith(1);
    expect(fixture.componentInstance.linkForm.controls['guardianId'].value).toBe(3);
    const combo = document.getElementById('guardianId')!;
    expect(combo.textContent).toContain('Responsável atual');
    const dialogContent = combo.closest('.p-dialog-content')!;
    combo.click();
    fixture.detectChanges();
    await fixture.whenStable();
    const option = Array.from(document.querySelectorAll<HTMLElement>('[role="option"]')).find(
      (element) => element.textContent?.includes('Novo responsável'),
    )!;
    expect(option).toBeDefined();
    await vi.waitFor(() => expect(dialogContent.contains(option)).toBe(false));
    option.click();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.componentInstance.linkGuardian();

    expect(childrenApi.replaceGuardian).toHaveBeenCalledWith(1, 4);
    expect(fixture.componentInstance.linkVisible()).toBe(false);
  });

  it('requires a selection when the child has no guardian', () => {
    childrenApi.getChild.mockReturnValue(of({ id: 1, guardians: [] }));
    fixture.componentInstance.openGuardianLink({ id: 1 });
    expect(fixture.componentInstance.linkForm.controls['guardianId'].value).toBe('');
    fixture.componentInstance.linkGuardian();
    expect(childrenApi.replaceGuardian).not.toHaveBeenCalled();

    fixture.componentInstance.linkForm.patchValue({ guardianId: 3 });
    fixture.componentInstance.linkGuardian();
    expect(childrenApi.replaceGuardian).toHaveBeenCalledWith(1, 3);
  });

  it('prevents saving while loading or when the current link cannot be loaded', () => {
    const profile = new Subject<Record<string, unknown>>();
    childrenApi.getChild.mockReturnValue(profile);
    fixture.componentInstance.openGuardianLink({ id: 1 });
    fixture.componentInstance.linkForm.patchValue({ guardianId: 4 });
    fixture.componentInstance.linkGuardian();
    expect(childrenApi.replaceGuardian).not.toHaveBeenCalled();
    expect(fixture.componentInstance.linkLoading()).toBe(true);
    profile.error(new Error('Falha de conexão'));
    expect(fixture.componentInstance.linkLoading()).toBe(false);
    expect(fixture.componentInstance.linkError()).toContain(
      'Não foi possível carregar o vínculo atual',
    );
    fixture.componentInstance.linkGuardian();
    expect(childrenApi.replaceGuardian).not.toHaveBeenCalled();
  });

  it('ignores a previous child response after opening the modal for another child', () => {
    const previous = new Subject<Record<string, unknown>>();
    childrenApi.getChild.mockReturnValueOnce(previous);
    fixture.componentInstance.openGuardianLink({ id: 1 });
    childrenApi.getChild.mockReturnValueOnce(of({ id: 2, guardians: [{ id: 4 }] }));
    fixture.componentInstance.openGuardianLink({ id: 2 });
    previous.next({ id: 1, guardians: [{ id: 3 }] });
    previous.complete();
    expect(fixture.componentInstance.linkForm.controls['guardianId'].value).toBe(4);
    fixture.componentInstance.linkGuardian();
    expect(childrenApi.replaceGuardian).toHaveBeenCalledWith(2, 4);
  });
});

describe('ResourcePageComponent daily record form', () => {
  let fixture: ComponentFixture<ResourcePageComponent>;
  let dailyRecordsApi: {
    selectResource: ReturnType<typeof vi.fn>;
    list: ReturnType<typeof vi.fn>;
    create: ReturnType<typeof vi.fn>;
  };
  let schoolApi: { listActiveClassGroups: ReturnType<typeof vi.fn> };
  let staffApi: { list: ReturnType<typeof vi.fn> };

  beforeEach(async () => {
    vi.stubGlobal(
      'matchMedia',
      vi.fn(() => ({
        matches: false,
        addEventListener: vi.fn(),
        removeEventListener: vi.fn(),
      })),
    );
    dailyRecordsApi = {
      selectResource: vi.fn(),
      list: vi.fn(() => of([])),
      create: vi.fn(() => of({ id: 1 })),
    };
    schoolApi = {
      listActiveClassGroups: vi.fn(() =>
        of([{ id: 101, name: 'Turma Girassol', status: 'ACTIVE' }]),
      ),
    };
    staffApi = { list: vi.fn(() => of([{ id: 7, fullName: 'Ana Silva' }])) };
    await TestBed.configureTestingModule({
      imports: [ResourcePageComponent],
      providers: [
        { provide: ActivatedRoute, useValue: { data: of({ resource: 'dailyRecords' }) } },
        { provide: DailyRecordsApiService, useValue: dailyRecordsApi },
        { provide: SchoolStructureApiService, useValue: schoolApi },
        { provide: StaffApiService, useValue: staffApi },
        MessageService,
      ],
    }).compileComponents();
    fixture = TestBed.createComponent(ResourcePageComponent);
    fixture.detectChanges();
    await fixture.whenStable();
  });

  afterEach(() => {
    fixture.destroy();
    vi.unstubAllGlobals();
  });

  it('selects groups and staff by name and submits their IDs', async () => {
    fixture.componentInstance.openCreate();
    fixture.detectChanges();
    await fixture.whenStable();

    for (const [key, name] of [
      ['classGroupId', 'Turma Girassol'],
      ['staffMemberId', 'Ana Silva'],
    ]) {
      document.getElementById(`field-${key}`)!.click();
      fixture.detectChanges();
      await fixture.whenStable();
      if (key === 'classGroupId') {
        expect(document.querySelectorAll('[role="option"]')).toHaveLength(1);
        expect(document.querySelector('[role="option"]')?.textContent).not.toContain(
          'Turma inativa',
        );
      }
      const option = Array.from(document.querySelectorAll<HTMLElement>('[role="option"]')).find(
        (element) => element.textContent?.includes(name),
      )!;
      expect(option).toBeDefined();
      option.click();
      fixture.detectChanges();
      await fixture.whenStable();
    }

    expect(fixture.componentInstance.form.controls['classGroupId'].value).toBe(101);
    expect(fixture.componentInstance.form.controls['staffMemberId'].value).toBe(7);
    fixture.componentInstance.form.patchValue({
      recordDate: new Date(2026, 11, 13),
      activities: 'Leitura compartilhada',
    });
    fixture.componentInstance.save();
    expect(dailyRecordsApi.create).toHaveBeenCalledWith({
      recordDate: '2026-12-13',
      classGroupId: 101,
      staffMemberId: 7,
      activities: 'Leitura compartilhada',
      observations: '',
    });
  });

  it('loads options on edit without replacing the saved IDs', () => {
    fixture.componentInstance.openEdit({ id: 10, classGroupId: 101, staffMemberId: 7 });
    expect(schoolApi.listActiveClassGroups).toHaveBeenCalledOnce();
    expect(staffApi.list).toHaveBeenCalledOnce();
    expect(fixture.componentInstance.form.controls['classGroupId'].value).toBe(101);
    expect(fixture.componentInstance.form.controls['staffMemberId'].value).toBe(7);
  });

  it('leaves the combo empty when no active groups exist', () => {
    schoolApi.listActiveClassGroups.mockReturnValue(of([]));
    fixture.componentInstance.openCreate();
    expect(fixture.componentInstance.classGroupOptions()).toEqual([]);
    expect(fixture.componentInstance.form.controls['classGroupId'].invalid).toBe(true);
  });

  it('reports option loading failures and keeps selection required', () => {
    schoolApi.listActiveClassGroups.mockReturnValue(
      throwError(() => new Error('Falha de conexão')),
    );
    fixture.componentInstance.openCreate();
    expect(fixture.componentInstance.error()).toContain('Não foi possível carregar turmas');
    expect(fixture.componentInstance.classGroupOptions()).toEqual([]);
    fixture.componentInstance.save();
    expect(dailyRecordsApi.create).not.toHaveBeenCalled();

    schoolApi.listActiveClassGroups.mockReturnValue(of([]));
    staffApi.list.mockReturnValue(throwError(() => new Error('Falha de conexão')));
    fixture.componentInstance.openCreate();
    expect(fixture.componentInstance.error()).toContain('Não foi possível carregar profissionais');
    expect(fixture.componentInstance.staffOptions()).toEqual([]);
  });
});
