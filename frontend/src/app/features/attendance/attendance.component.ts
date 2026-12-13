import { Component, computed, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin, finalize } from 'rxjs';
import { ConfirmationService, MessageService } from 'primeng/api';
import { FormsModule } from '@angular/forms';
import { ApiId, ApiRecord, ChildRecord, ClassGroupRecord } from '../../core/models/api.models';
import { AttendanceApiService } from '../../core/services/attendance-api.service';
import { ChildrenApiService } from '../../core/services/children-api.service';
import { SchoolStructureApiService } from '../../core/services/school-structure-api.service';
import { ButtonModule } from 'primeng/button';
import { DatePickerModule } from 'primeng/datepicker';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';
import { SkeletonModule } from 'primeng/skeleton';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { TextareaModule } from 'primeng/textarea';

type AttendanceStatus = 'PRESENT' | 'ABSENT' | 'JUSTIFIED_ABSENCE' | 'LATE';

interface AttendanceMark {
  child: ChildRecord;
  attendanceStatus: AttendanceStatus | null;
  observation: string;
}

@Component({
  selector: 'app-attendance',
  imports: [
    ButtonModule,
    DatePickerModule,
    FormsModule,
    InputTextModule,
    ReactiveFormsModule,
    SelectModule,
    SkeletonModule,
    TableModule,
    TagModule,
    TextareaModule,
  ],
  templateUrl: './attendance.component.html',
  styleUrl: './attendance.component.scss',
})
export class AttendanceComponent {
  private readonly attendanceApi = inject(AttendanceApiService);
  private readonly childrenApi = inject(ChildrenApiService);
  private readonly schoolApi = inject(SchoolStructureApiService);
  private readonly confirmation = inject(ConfirmationService);
  private readonly messages = inject(MessageService);

  readonly classGroups = signal<ClassGroupRecord[]>([]);
  readonly allChildren = signal<ChildRecord[]>([]);
  readonly sessions = signal<ApiRecord[]>([]);
  readonly marks = signal<AttendanceMark[]>([]);
  readonly loading = signal(true);
  readonly opening = signal(false);
  readonly saving = signal(false);
  readonly closing = signal(false);
  readonly error = signal<string | null>(null);
  readonly sessionError = signal<string | null>(null);
  readonly sessionId = signal<ApiId | null>(null);
  readonly sessionClosed = signal(false);
  readonly searchTerm = signal('');
  readonly today = new Date();
  readonly attendanceForm = new FormGroup({
    attendanceDate: new FormControl<Date | null>(new Date(), Validators.required),
    classGroupId: new FormControl<ApiId | null>(null, Validators.required),
  });
  readonly filteredMarks = computed(() => {
    const query = this.searchTerm().trim().toLocaleLowerCase('pt-BR');
    return query
      ? this.marks().filter((mark) => mark.child.fullName.toLocaleLowerCase('pt-BR').includes(query))
      : this.marks();
  });
  readonly allMarked = computed(() => this.marks().length > 0 && this.marks().every((mark) => mark.attendanceStatus !== null));

  readonly statusOptions = [
    { label: 'Presente', value: 'PRESENT' },
    { label: 'Ausente', value: 'ABSENT' },
    { label: 'Falta justificada', value: 'JUSTIFIED_ABSENCE' },
    { label: 'Atrasada', value: 'LATE' },
  ];

  constructor() {
    this.loadReferences();
  }

  loadReferences(): void {
    this.loading.set(true);
    this.error.set(null);
    forkJoin({
      classGroups: this.schoolApi.list(),
      children: this.childrenApi.list(),
      sessions: this.attendanceApi.list(),
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (data) => {
          this.classGroups.set(data.classGroups);
          this.allChildren.set(data.children);
          this.sessions.set(data.sessions);
        },
        error: (error: Error) => this.error.set(error.message),
      });
  }

  startSession(): void {
    this.attendanceForm.markAllAsTouched();
    if (this.attendanceForm.invalid) {
      return;
    }
    const date = this.attendanceForm.controls.attendanceDate.value;
    const groupId = this.attendanceForm.controls.classGroupId.value;
    if (!date || !groupId) {
      return;
    }
    if (this.localDate(date) > this.localDate(this.today)) {
      this.sessionError.set('Não é possível registrar frequência para uma data futura.');
      return;
    }
    const group = this.classGroups().find((item) => String(item.id) === String(groupId));
    if (!group || group.status !== 'ACTIVE') {
      this.sessionError.set('Selecione uma turma ativa para iniciar a chamada.');
      return;
    }
    this.sessionId.set(null);
    this.marks.set([]);
    this.sessionClosed.set(false);
    this.sessionError.set(null);
    this.opening.set(true);
    const sessionDate = this.localDate(date);
    const existing = this.sessions().find(
      (session) =>
        String(session['classGroupId']) === String(groupId) &&
        String(session['attendanceDate']).slice(0, 10) === sessionDate,
    );
    if (existing) {
      this.openExistingSession(existing, groupId);
      return;
    }
    this.attendanceApi
      .open({ classGroupId: groupId, attendanceDate: sessionDate })
      .pipe(finalize(() => this.opening.set(false)))
      .subscribe({
        next: (session) => this.activateSession(session, groupId),
        error: (error: Error) => this.sessionError.set(error.message),
      });
  }

  markAllPresent(): void {
    this.marks.update((marks) => marks.map((mark) => ({ ...mark, attendanceStatus: 'PRESENT' })));
  }

  trackByChildId(_index: number, mark: AttendanceMark): ApiId {
    return mark.child.id;
  }

  setStatus(childId: ApiId, status: AttendanceStatus | null): void {
    this.marks.update((marks) =>
      marks.map((mark) =>
        String(mark.child.id) === String(childId) ? { ...mark, attendanceStatus: status } : mark,
      ),
    );
  }

  setObservation(childId: ApiId, observation: string): void {
    this.marks.update((marks) =>
      marks.map((mark) =>
        String(mark.child.id) === String(childId) ? { ...mark, observation } : mark,
      ),
    );
  }

  saveAttendance(): void {
    const sessionId = this.sessionId();
    if (!sessionId || !this.allMarked()) {
      this.sessionError.set('Marque a situação de todas as crianças antes de salvar.');
      return;
    }
    this.saving.set(true);
    this.sessionError.set(null);
    const records: ApiRecord[] = this.marks().map((mark) => ({
      childId: mark.child.id,
      attendanceStatus: mark.attendanceStatus,
      observation: mark.observation || undefined,
    }));
    this.attendanceApi
      .saveRecords(sessionId, records)
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => this.messages.add({ severity: 'success', summary: 'Frequência salva', detail: 'Os registros foram atualizados.' }),
        error: (error: Error) => this.sessionError.set(error.message),
      });
  }

  closeSession(): void {
    const sessionId = this.sessionId();
    if (!sessionId) {
      return;
    }
    this.confirmation.confirm({
      header: 'Encerrar frequência',
      message: 'Após encerrar, os registros desta sessão não poderão ser alterados.',
      icon: 'pi pi-exclamation-triangle',
      acceptLabel: 'Encerrar sessão',
      rejectLabel: 'Continuar registrando',
      acceptButtonStyleClass: 'p-button-danger',
      accept: () => {
        this.closing.set(true);
        this.attendanceApi
          .close(sessionId)
          .pipe(finalize(() => this.closing.set(false)))
          .subscribe({
            next: () => {
              this.sessionClosed.set(true);
              this.messages.add({ severity: 'success', summary: 'Sessão encerrada' });
              this.loadReferences();
            },
            error: (error: Error) => this.sessionError.set(error.message),
          });
      },
    });
  }

  private openExistingSession(session: ApiRecord, groupId: ApiId): void {
    if (session['status'] === 'CLOSED') {
      this.sessionError.set('Esta sessão já foi encerrada e não pode ser modificada.');
      this.opening.set(false);
      return;
    }
    this.activateSession(session, groupId);
    this.opening.set(false);
  }

  private activateSession(session: ApiRecord, groupId: ApiId): void {
    if (session['id'] === undefined) {
      this.sessionError.set('A API retornou uma sessão sem identificador.');
      return;
    }
    const children = this.allChildren().filter((child) => {
      const childGroupId = child['classGroupId'] ?? (child['classGroup'] as ApiRecord | undefined)?.['id'];
      const childClassName = child['classGroupName'] ?? (child['classGroup'] as ApiRecord | undefined)?.['name'];
      const group = this.classGroups().find((item) => String(item.id) === String(groupId));
      const enrollment = child['enrollment'] as ApiRecord | undefined;
      const isActive =
        child['enrollmentStatus'] === 'ACTIVE' ||
        child['activeEnrollment'] === true ||
        enrollment?.['status'] === 'ACTIVE';
      return (
        isActive &&
        (String(childGroupId) === String(groupId) ||
          (typeof childClassName === 'string' && childClassName === group?.name))
      );
    });
    if (children.length === 0) {
      this.sessionError.set('Não há crianças com matrícula ativa nesta turma para a data selecionada.');
      return;
    }
    const records = Array.isArray(session['records']) ? (session['records'] as ApiRecord[]) : [];
    this.marks.set(
      children.map((child) => {
        const saved = records.find((record) => String(record['childId']) === String(child.id));
        const status = saved?.['attendanceStatus'];
        return {
          child,
          attendanceStatus:
            status === 'PRESENT' || status === 'ABSENT' || status === 'JUSTIFIED_ABSENCE' || status === 'LATE'
              ? status
              : null,
          observation: typeof saved?.['observation'] === 'string' ? saved['observation'] : '',
        };
      }),
    );
    this.sessionId.set(session['id'] as ApiId);
    this.sessionClosed.set(false);
    this.sessionError.set(null);
  }

  private localDate(date: Date): string {
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${date.getFullYear()}-${month}-${day}`;
  }
}
