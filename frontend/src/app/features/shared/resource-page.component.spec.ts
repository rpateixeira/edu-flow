import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { MessageService } from 'primeng/api';
import { of } from 'rxjs';
import { ChildrenApiService } from '../../core/services/children-api.service';
import { GuardiansApiService } from '../../core/services/guardians-api.service';
import { ResourcePageComponent } from './resource-page.component';

describe('ResourcePageComponent child form', () => {
  let fixture: ComponentFixture<ResourcePageComponent>;
  let childrenApi: {
    selectResource: ReturnType<typeof vi.fn>;
    list: ReturnType<typeof vi.fn>;
    create: ReturnType<typeof vi.fn>;
  };

  beforeEach(async () => {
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
    };
    await TestBed.configureTestingModule({
      imports: [ResourcePageComponent],
      providers: [
        { provide: ActivatedRoute, useValue: { data: of({ resource: 'children' }) } },
        { provide: ChildrenApiService, useValue: childrenApi },
        { provide: GuardiansApiService, useValue: { list: () => of([]) } },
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
});
