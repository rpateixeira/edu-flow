import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin, finalize, Subscription } from 'rxjs';
import { ConfirmationService, MessageService } from 'primeng/api';
import { ApiId, ApiRecord, ClassGroupRecord, ChildRecord, EnrollmentRecord } from '../../core/models/api.models';
import { ChildrenApiService } from '../../core/services/children-api.service';
import { EnrollmentsApiService } from '../../core/services/enrollments-api.service';
import { SchoolStructureApiService } from '../../core/services/school-structure-api.service';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { DialogModule } from 'primeng/dialog';
import { InputNumberModule } from 'primeng/inputnumber';
import { SelectModule } from 'primeng/select';
import { SkeletonModule } from 'primeng/skeleton';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { statusLabel, statusSeverity } from '../shared/feature-definitions';

@Component({
  selector: 'app-enrollment',
  imports: [
    ButtonModule,
    CardModule,
    DialogModule,
    InputNumberModule,
    ReactiveFormsModule,
    SelectModule,
    SkeletonModule,
    TableModule,
    TagModule,
  ],
  templateUrl: './enrollment.component.html',
  styleUrl: './enrollment.component.scss',
})
export class EnrollmentComponent {
  private readonly childrenApi = inject(ChildrenApiService);
  private readonly schoolApi = inject(SchoolStructureApiService);
  private readonly enrollmentsApi = inject(EnrollmentsApiService);
  private readonly confirmation = inject(ConfirmationService);
  private readonly messages = inject(MessageService);
  private readonly destroyRef = inject(DestroyRef);
  private availabilityRequest?: Subscription;
  private checkedChild: ApiRecord | null = null;

  readonly children = signal<ChildRecord[]>([]);
  readonly classGroups = signal<ClassGroupRecord[]>([]);
  readonly enrollments = signal<EnrollmentRecord[]>([]);
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);
  readonly checkedAvailability = signal(false);
  readonly checkingAvailability = signal(false);
  readonly availabilityError = signal<string | null>(null);
  readonly transferVisible = signal(false);
  readonly transferSaving = signal(false);
  readonly selectedEnrollment = signal<EnrollmentRecord | null>(null);
  readonly transferError = signal<string | null>(null);
  readonly enrollmentForm = new FormGroup({
    childId: new FormControl<ApiId | null>(null, Validators.required),
    academicYear: new FormControl<number>(new Date().getFullYear(), {
      nonNullable: true,
      validators: [Validators.required, Validators.min(2000)],
    }),
    classGroupId: new FormControl<ApiId | null>(null, Validators.required),
  });
  readonly transferForm = new FormGroup({
    academicYear: new FormControl<number>(new Date().getFullYear(), {
      nonNullable: true,
      validators: [Validators.required, Validators.min(2000)],
    }),
    classGroupId: new FormControl<ApiId | null>(null, Validators.required),
  });
  readonly availableSeats = computed(() => {
    if (!this.checkedAvailability()) {
      return null;
    }
    const groupId = this.enrollmentForm.controls.classGroupId.value;
    const year = this.enrollmentForm.controls.academicYear.value;
    const group = this.classGroups().find((item) => String(item.id) === String(groupId));
    if (!group) {
      return null;
    }
    const occupied = this.enrollments().filter(
      (enrollment) =>
        String(enrollment.classGroupId) === String(groupId) &&
        Number(enrollment.academicYear) === Number(year) &&
        enrollment.status === 'ACTIVE',
    ).length;
    return Math.max(0, Number(group.capacity) - occupied);
  });

  constructor() {
    this.load();
    this.enrollmentForm.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
      this.availabilityRequest?.unsubscribe();
      this.checkedAvailability.set(false);
      this.checkedChild = null;
      this.availabilityError.set(null);
    });
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    forkJoin({
      children: this.childrenApi.list(),
      classGroups: this.schoolApi.list(),
      enrollments: this.enrollmentsApi.list(),
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (data) => {
          this.children.set(data.children);
          this.classGroups.set(data.classGroups);
          this.enrollments.set(data.enrollments);
        },
        error: (error: Error) => this.error.set(error.message),
      });
  }

  checkAvailability(): void {
    if (this.saving()) {
      return;
    }
    this.availabilityRequest?.unsubscribe();
    this.checkedAvailability.set(false);
    this.checkedChild = null;
    this.availabilityError.set(null);
    this.enrollmentForm.markAllAsTouched();
    const { childId, classGroupId, academicYear } = this.enrollmentForm.getRawValue();
    if (this.enrollmentForm.invalid || !childId || !classGroupId || !Number.isInteger(academicYear)) {
      this.availabilityError.set('Selecione uma criança, uma turma e um período letivo válido para consultar as vagas.');
      return;
    }
    if (academicYear < new Date().getFullYear()) {
      this.availabilityError.set('O período letivo informado já foi encerrado.');
      return;
    }
    this.checkingAvailability.set(true);
    this.availabilityRequest = forkJoin({
      classGroups: this.schoolApi.list(),
      enrollments: this.enrollmentsApi.list(),
      child: this.childrenApi.getChild(childId),
    })
      .pipe(takeUntilDestroyed(this.destroyRef), finalize(() => this.checkingAvailability.set(false)))
      .subscribe({
        next: ({ classGroups, enrollments, child }) => {
          this.classGroups.set(classGroups);
          this.enrollments.set(enrollments);
          const group = classGroups.find((item) => String(item.id) === String(classGroupId));
          if (!group) {
            this.availabilityError.set('A turma selecionada não foi encontrada.');
            return;
          }
          if (group.status !== 'ACTIVE') {
            this.availabilityError.set('Esta turma não está ativa e não pode receber matrículas.');
            return;
          }
          if (!Number.isFinite(Number(group.capacity)) || Number(group.capacity) < 1) {
            this.availabilityError.set('A turma não possui uma capacidade válida para novas matrículas.');
            return;
          }
          if (child['status'] === 'INACTIVE') {
            this.availabilityError.set('Crianças inativas não podem receber matrícula.');
            return;
          }
          if (!Array.isArray(child['guardians']) || child['guardians'].length === 0) {
            this.availabilityError.set('A criança precisa ter ao menos um responsável vinculado antes da matrícula.');
            return;
          }
          const duplicate = enrollments.some((enrollment) =>
            String(enrollment.childId) === String(childId) &&
            String(enrollment.classGroupId) === String(classGroupId) &&
            Number(enrollment.academicYear) === academicYear &&
            enrollment.status === 'ACTIVE',
          );
          if (duplicate) {
            this.availabilityError.set('Esta criança já possui matrícula ativa nesta turma e período.');
            return;
          }
          this.checkedChild = child;
          this.checkedAvailability.set(true);
          if (this.availableSeats() === 0) {
            this.availabilityError.set('Não há vagas disponíveis nesta turma para o período selecionado.');
          }
        },
        error: (error: Error) => this.availabilityError.set(error.message),
      });
  }

  requestEnrollment(): void {
    if (this.saving() || this.checkingAvailability()) {
      return;
    }
    this.enrollmentForm.markAllAsTouched();
    if (this.enrollmentForm.invalid || this.availableSeats() === null) {
      return;
    }
    if (this.availableSeats() === 0) {
      this.availabilityError.set('Não há vagas disponíveis nesta turma para o período selecionado.');
      return;
    }
    const childId = this.enrollmentForm.controls.childId.value;
    const child = this.checkedChild;
    if (!child) {
      this.availabilityError.set('Selecione uma criança cadastrada.');
      return;
    }
    const duplicate = this.enrollments().some(
      (enrollment) =>
        String(enrollment.childId) === String(childId) &&
        String(enrollment.classGroupId) === String(this.enrollmentForm.controls.classGroupId.value) &&
        Number(enrollment.academicYear) === Number(this.enrollmentForm.controls.academicYear.value) &&
        enrollment.status === 'ACTIVE',
    );
    if (duplicate) {
      this.availabilityError.set('Esta criança já possui matrícula ativa nesta turma e período.');
      return;
    }
    const payload = this.enrollmentForm.getRawValue();
    this.confirmation.confirm({
      header: 'Confirmar matrícula',
      message: `Deseja confirmar a matrícula de ${child['fullName']} nesta turma? A API validará novamente as regras e a capacidade.`,
      icon: 'pi pi-check-circle',
      acceptLabel: 'Confirmar matrícula',
      rejectLabel: 'Voltar',
      accept: () => this.createEnrollment(payload),
    });
  }

  openTransfer(enrollment: EnrollmentRecord): void {
    this.selectedEnrollment.set(enrollment);
    this.transferForm.reset({
      academicYear: enrollment.academicYear,
      classGroupId: null,
    });
    this.transferError.set(null);
    this.transferVisible.set(true);
  }

  transfer(): void {
    const enrollment = this.selectedEnrollment();
    this.transferForm.markAllAsTouched();
    if (!enrollment || this.transferForm.invalid) {
      return;
    }
    const classGroupId = this.transferForm.controls.classGroupId.value;
    if (String(classGroupId) === String(enrollment.classGroupId)) {
      this.transferError.set('Selecione uma turma diferente da matrícula atual.');
      return;
    }
    const targetGroup = this.classGroups().find((group) => String(group.id) === String(classGroupId));
    if (!targetGroup || targetGroup.status !== 'ACTIVE') {
      this.transferError.set('Selecione uma turma ativa para receber a transferência.');
      return;
    }
    const occupied = this.enrollments().filter(
      (item) =>
        String(item.classGroupId) === String(classGroupId) &&
        Number(item.academicYear) === Number(this.transferForm.controls.academicYear.value) &&
        item.status === 'ACTIVE',
    ).length;
    if (occupied >= Number(targetGroup.capacity)) {
      this.transferError.set('Não há vagas disponíveis na turma selecionada.');
      return;
    }
    this.transferSaving.set(true);
    this.transferError.set(null);
    this.enrollmentsApi
      .transfer(enrollment.id, {
        classGroupId,
        academicYear: this.transferForm.controls.academicYear.value,
      })
      .pipe(finalize(() => this.transferSaving.set(false)))
      .subscribe({
        next: () => {
          this.transferVisible.set(false);
          this.messages.add({ severity: 'success', summary: 'Transferência realizada', detail: 'O histórico anterior foi preservado.' });
          this.load();
        },
        error: (error: Error) => this.transferError.set(error.message),
      });
  }

  cancel(enrollment: EnrollmentRecord): void {
    this.confirmation.confirm({
      header: 'Cancelar matrícula',
      message: `Deseja cancelar a matrícula de ${this.childName(enrollment.childId)}? Esta ação será registrada no histórico.`,
      icon: 'pi pi-exclamation-triangle',
      acceptLabel: 'Cancelar matrícula',
      rejectLabel: 'Manter matrícula',
      acceptButtonStyleClass: 'p-button-danger',
      accept: () => {
        this.enrollmentsApi.cancel(enrollment.id).subscribe({
          next: () => {
            this.messages.add({ severity: 'success', summary: 'Matrícula cancelada' });
            this.load();
          },
          error: (error: Error) => {
            this.messages.add({ severity: 'error', summary: 'Não foi possível cancelar', detail: error.message });
          },
        });
      },
    });
  }

  childName(id: ApiId): string {
    return this.children().find((item) => String(item.id) === String(id))?.fullName ?? `Criança ${id}`;
  }

  classGroupName(id: ApiId): string {
    return this.classGroups().find((item) => String(item.id) === String(id))?.name ?? `Turma ${id}`;
  }

  statusLabel(value: string): string {
    return statusLabel(value);
  }

  statusSeverity(value: string): 'success' | 'info' | 'warn' | 'danger' | 'secondary' {
    return statusSeverity(value);
  }

  private createEnrollment(payload: { childId: ApiId | null; classGroupId: ApiId | null; academicYear: number }): void {
    if (this.saving()) {
      return;
    }
    this.saving.set(true);
    this.availabilityError.set(null);
    this.enrollmentsApi
      .create({
        childId: payload.childId,
        classGroupId: payload.classGroupId,
        academicYear: payload.academicYear,
      })
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => {
          this.messages.add({ severity: 'success', summary: 'Matrícula confirmada', detail: 'A criança foi matriculada com sucesso.' });
          this.enrollmentForm.reset({
            childId: null,
            academicYear: new Date().getFullYear(),
            classGroupId: null,
          });
          this.checkedAvailability.set(false);
          this.load();
        },
        error: (error: Error) => this.availabilityError.set(error.message),
      });
  }
}
