import { Component, DestroyRef, Injector, Type, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, FormRecord, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { finalize, forkJoin, Subscription } from 'rxjs';
import { ApiRecord } from '../../core/models/api.models';
import { ChildrenApiService } from '../../core/services/children-api.service';
import { DailyRecordsApiService } from '../../core/services/daily-records-api.service';
import { GuardiansApiService } from '../../core/services/guardians-api.service';
import { ResourceApiService } from '../../core/services/resource-api.service';
import { SchoolStructureApiService } from '../../core/services/school-structure-api.service';
import { StaffApiService } from '../../core/services/staff-api.service';
import {
  FeatureColumn,
  FeatureDefinition,
  FeatureField,
  FeatureSection,
  FEATURE_DEFINITIONS,
  statusLabel,
  statusSeverity,
} from './feature-definitions';
import { futureDateValidator } from '../../shared/validators/date.validators';
import { ButtonModule } from 'primeng/button';
import { DatePickerModule } from 'primeng/datepicker';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';
import { SkeletonModule } from 'primeng/skeleton';
import { TableModule } from 'primeng/table';
import { TabsModule } from 'primeng/tabs';
import { TagModule } from 'primeng/tag';
import { TextareaModule } from 'primeng/textarea';
import { MessageService } from 'primeng/api';

type ResourceClient = ResourceApiService<ApiRecord>;

const RESOURCE_SERVICES: Record<FeatureDefinition['service'], Type<ResourceClient>> = {
  children: ChildrenApiService,
  guardians: GuardiansApiService,
  schoolStructure: SchoolStructureApiService,
  staff: StaffApiService,
  dailyRecords: DailyRecordsApiService,
};

@Component({
  selector: 'app-resource-page',
  imports: [
    ButtonModule,
    DatePickerModule,
    DialogModule,
    InputTextModule,
    ReactiveFormsModule,
    SelectModule,
    SkeletonModule,
    TableModule,
    TabsModule,
    TagModule,
    TextareaModule,
  ],
  templateUrl: './resource-page.component.html',
  styleUrl: './resource-page.component.scss',
})
export class ResourcePageComponent {
  private readonly route = inject(ActivatedRoute);
  private readonly injector = inject(Injector);
  private readonly messages = inject(MessageService);
  private readonly destroyRef = inject(DestroyRef);
  private linkLoadSubscription?: Subscription;
  private service: ResourceClient | null = null;
  editingId: string | number | null = null;
  private selectedChild: ApiRecord | null = null;

  readonly definition = signal<FeatureDefinition | null>(null);
  readonly activeSection = signal<FeatureSection | null>(null);
  readonly items = signal<ApiRecord[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);
  readonly searchTerm = signal('');
  readonly dialogVisible = signal(false);
  readonly profileVisible = signal(false);
  readonly linkVisible = signal(false);
  readonly linkSaving = signal(false);
  readonly linkLoading = signal(false);
  readonly linkReady = signal(false);
  readonly linkError = signal<string | null>(null);
  readonly guardianLoadError = signal<string | null>(null);
  readonly selectedRecord = signal<ApiRecord | null>(null);
  readonly guardianOptions = signal<ApiRecord[]>([]);
  readonly schoolUnitOptions = signal<ApiRecord[]>([]);
  readonly classroomOptions = signal<ApiRecord[]>([]);
  readonly classGroupOptions = signal<ApiRecord[]>([]);
  readonly staffOptions = signal<ApiRecord[]>([]);
  form = new FormRecord<FormControl<unknown>>({});
  readonly linkForm = new FormRecord<FormControl<unknown>>({
    guardianId: new FormControl<unknown>('', Validators.required),
  });
  readonly submitted = signal(false);
  readonly filteredItems = computed(() => {
    const query = this.searchTerm().trim().toLocaleLowerCase('pt-BR');
    const columns = this.definition()?.columns ?? [];
    if (!query) {
      return this.items();
    }
    return this.items().filter((item) =>
      columns.some((column) =>
        String(item[column.key] ?? '')
          .toLocaleLowerCase('pt-BR')
          .includes(query),
      ),
    );
  });

  constructor() {
    this.route.data.subscribe((data) => {
      const key = data['resource'];
      const definition = typeof key === 'string' ? FEATURE_DEFINITIONS[key] : undefined;
      if (!definition) {
        this.error.set('Esta tela não está configurada.');
        return;
      }
      this.definition.set(definition);
      this.activeSection.set(definition.sections?.[0] ?? null);
      this.buildForm();
      this.service = this.injector.get(RESOURCE_SERVICES[definition.service]);
      this.selectEndpoint(definition.endpoint);
      this.load();
      if (definition.service === 'children') {
        this.loadGuardians();
      }
    });
  }

  get columns(): FeatureColumn[] {
    return this.activeSection()?.columns ?? this.definition()?.columns ?? [];
  }

  get fields(): FeatureField[] {
    return this.activeSection()?.fields ?? this.definition()?.fields ?? [];
  }

  selectSection(section: NonNullable<FeatureDefinition['sections']>[number]): void {
    this.activeSection.set(section);
    this.buildForm();
    this.selectEndpoint(section.endpoint);
    this.load();
  }

  openCreate(): void {
    this.editingId = null;
    this.submitted.set(false);
    this.error.set(null);
    this.buildForm();
    this.loadRemoteOptions();
    this.dialogVisible.set(true);
  }

  openEdit(record: ApiRecord): void {
    this.editingId = record['id'] as string | number;
    this.submitted.set(false);
    this.error.set(null);
    this.buildForm(record);
    this.loadRemoteOptions();
    this.dialogVisible.set(true);
  }

  openProfile(record: ApiRecord): void {
    this.selectedRecord.set(record);
    this.profileVisible.set(true);
  }

  onSearch(event: Event): void {
    this.searchTerm.set((event.target as HTMLInputElement).value);
  }

  openGuardianLink(child: ApiRecord): void {
    this.linkLoadSubscription?.unsubscribe();
    this.selectedChild = child;
    this.linkError.set(null);
    this.guardianLoadError.set(null);
    this.linkReady.set(false);
    this.linkForm.reset({ guardianId: '' });
    this.linkVisible.set(true);
    const childId = child['id'];
    if (childId === undefined) {
      this.linkError.set('Não foi possível identificar a criança selecionada.');
      return;
    }
    this.linkLoading.set(true);
    this.linkLoadSubscription = forkJoin({
      child: this.injector.get(ChildrenApiService).getChild(childId),
      guardians: this.injector.get(GuardiansApiService).list(),
    })
      .pipe(takeUntilDestroyed(this.destroyRef), finalize(() => this.linkLoading.set(false)))
      .subscribe({
        next: ({ child: profile, guardians }) => {
          this.guardianOptions.set(guardians);
          const linked = Array.isArray(profile['guardians']) ? profile['guardians'] as ApiRecord[] : [];
          const currentId = linked[0]?.['id'];
          const current = guardians.find((guardian) => String(guardian['id']) === String(currentId));
          this.linkForm.reset({ guardianId: current?.['id'] ?? '' });
          this.linkReady.set(true);
        },
        error: (error: Error) => {
          this.linkError.set(`Não foi possível carregar o vínculo atual: ${error.message}`);
        },
      });
  }

  setLinkVisible(visible: boolean): void {
    this.linkVisible.set(visible);
    if (!visible) {
      this.linkLoadSubscription?.unsubscribe();
    }
  }

  save(): void {
    this.submitted.set(true);
    if (!this.service || this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const payload = this.toPayload(this.form.getRawValue());
    const operation =
      this.editingId === null
        ? this.service.create(payload)
        : this.service.update(this.editingId, payload);
    this.saving.set(true);
    this.error.set(null);
    operation.pipe(finalize(() => this.saving.set(false))).subscribe({
      next: () => {
        this.dialogVisible.set(false);
        this.messages.add({
          severity: 'success',
          summary: 'Salvo com sucesso',
          detail: `${this.definition()?.singular} ${this.editingId === null ? 'cadastrado' : 'atualizado'}.`,
        });
        this.load();
      },
      error: (error: Error) => {
        this.error.set(error.message);
        this.messages.add({
          severity: 'error',
          summary: 'Não foi possível salvar',
          detail: error.message,
        });
      },
    });
  }

  linkGuardian(): void {
    if (!this.linkReady() || this.linkLoading() || this.linkSaving()) {
      return;
    }
    const guardianId = this.linkForm.controls['guardianId']?.value;
    if (!this.selectedChild || !guardianId || this.linkForm.invalid) {
      this.linkForm.markAllAsTouched();
      return;
    }
    const childId = this.selectedChild['id'];
    if (childId === undefined) {
      this.linkError.set('Não foi possível identificar a criança selecionada.');
      return;
    }
    this.linkSaving.set(true);
    this.linkError.set(null);
    this.injector
      .get(ChildrenApiService)
      .replaceGuardian(childId, guardianId as string | number)
      .pipe(finalize(() => this.linkSaving.set(false)))
      .subscribe({
        next: () => {
          this.linkVisible.set(false);
          this.messages.add({
            severity: 'success',
            summary: 'Vínculo criado',
            detail: 'Responsável vinculado à criança.',
          });
          this.load();
        },
        error: (error: Error) => {
          this.linkError.set(error.message);
        },
      });
  }

  displayValue(record: ApiRecord, key: string): string {
    const value = record[key];
    if (value === undefined || value === null || value === '') {
      return '—';
    }
    if (value instanceof Date) {
      return new Intl.DateTimeFormat('pt-BR').format(value);
    }
    if (typeof value === 'string' && /^\d{4}-\d{2}-\d{2}/.test(value)) {
      const date = new Date(`${value.slice(0, 10)}T12:00:00`);
      return Number.isNaN(date.getTime()) ? value : new Intl.DateTimeFormat('pt-BR').format(date);
    }
    return String(value);
  }

  formatStatus(value: unknown): string {
    return statusLabel(value);
  }

  severity(value: unknown): 'success' | 'info' | 'warn' | 'danger' | 'secondary' {
    return statusSeverity(value);
  }

  trackByKey(_index: number, field: FeatureField): string {
    return field.key;
  }

  fieldInvalid(field: FeatureField): boolean {
    return this.submitted() && !!field.required && !!this.form.controls[field.key]?.invalid;
  }

  fieldError(field: FeatureField): string {
    const errors = this.form.controls[field.key]?.errors;
    if (errors?.['futureDate']) {
      return 'A data de nascimento não pode ser futura.';
    }
    if (errors?.['min']) {
      return `${field.label} precisa ser maior que zero.`;
    }
    return `${field.label} é obrigatório.`;
  }

  load(): void {
    if (!this.service) {
      return;
    }
    this.loading.set(true);
    this.error.set(null);
    this.service
      .list()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (records) => this.items.set(records),
        error: (error: Error) => this.error.set(error.message),
      });
  }

  private loadGuardians(): void {
    this.injector
      .get(GuardiansApiService)
      .list()
      .subscribe({
        next: (records) => {
          this.guardianOptions.set(records);
          this.guardianLoadError.set(null);
        },
        error: (error: Error) => {
          this.guardianLoadError.set(error.message);
          this.guardianOptions.set([]);
        },
      });
  }

  private loadRemoteOptions(): void {
    if (this.fields.some((field) => field.optionsSource === 'schoolUnits')) {
      this.loadSchoolUnits();
    }
    if (this.fields.some((field) => field.optionsSource === 'classrooms')) {
      this.loadClassrooms();
    }
    if (this.fields.some((field) => field.optionsSource === 'classGroups')) {
      this.loadClassGroups();
    }
    if (this.fields.some((field) => field.optionsSource === 'staff')) {
      this.loadStaff();
    }
  }

  remoteOptions(field: FeatureField): unknown[] {
    switch (field.optionsSource) {
      case 'schoolUnits':
        return this.schoolUnitOptions();
      case 'classrooms':
        return this.classroomOptions();
      case 'classGroups':
        return this.classGroupOptions();
      case 'staff':
        return this.staffOptions();
      default:
        return field.options ?? [];
    }
  }

  private loadClassGroups(): void {
    this.injector
      .get(SchoolStructureApiService)
      .listActiveClassGroups()
      .subscribe({
        next: (records) => this.classGroupOptions.set(records),
        error: (error: Error) => {
          this.classGroupOptions.set([]);
          this.error.set(`Não foi possível carregar turmas: ${error.message}`);
        },
      });
  }

  private loadStaff(): void {
    this.injector
      .get(StaffApiService)
      .list()
      .subscribe({
        next: (records) => this.staffOptions.set(records),
        error: (error: Error) => {
          this.staffOptions.set([]);
          this.error.set(`Não foi possível carregar profissionais: ${error.message}`);
        },
      });
  }

  private loadClassrooms(): void {
    this.injector
      .get(SchoolStructureApiService)
      .listClassrooms()
      .subscribe({
        next: (records) => this.classroomOptions.set(records),
        error: (error: Error) => {
          this.classroomOptions.set([]);
          this.error.set(`Não foi possível carregar salas: ${error.message}`);
        },
      });
  }

  private loadSchoolUnits(): void {
    this.injector
      .get(SchoolStructureApiService)
      .listUnits()
      .subscribe({
        next: (records) => this.schoolUnitOptions.set(records),
        error: (error: Error) => {
          this.schoolUnitOptions.set([]);
          this.error.set(`Não foi possível carregar unidades: ${error.message}`);
        },
      });
  }

  private selectEndpoint(endpoint: string): void {
    if (this.service) {
      this.service.selectResource(endpoint);
    }
  }

  private buildForm(record?: ApiRecord): void {
    const controls: Record<string, FormControl<unknown>> = {};
    for (const field of this.fields) {
      const value = record?.[field.key] ?? '';
      const validators = field.required ? [Validators.required] : [];
      if (field.key === 'birthDate') {
        validators.push(futureDateValidator);
      }
      if (field.kind === 'number' && field.key === 'capacity') {
        validators.push(Validators.min(1));
      }
      controls[field.key] = new FormControl<unknown>(value, validators);
    }
    this.form = new FormRecord(controls);
  }

  private toPayload(values: Record<string, unknown>): Record<string, unknown> {
    const payload: Record<string, unknown> = {};
    for (const field of this.fields) {
      const value = values[field.key];
      payload[field.key] =
        field.kind === 'number' && value !== '' && value !== null
          ? Number(value)
          : value instanceof Date
            ? this.localDate(value)
            : value;
    }
    return payload;
  }

  private localDate(date: Date): string {
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${date.getFullYear()}-${month}-${day}`;
  }
}
