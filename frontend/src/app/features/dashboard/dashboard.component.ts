import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { Chart, registerables } from 'chart.js';
import { DashboardOverview } from '../../core/models/api.models';
import { DashboardApiService } from '../../core/services/dashboard-api.service';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { ChartModule } from 'primeng/chart';
import { SkeletonModule } from 'primeng/skeleton';

Chart.register(...registerables);

interface DashboardMetric {
  label: string;
  value: number | null;
  detail: string;
  icon: string;
  color: string;
  route: string;
}

@Component({
  selector: 'app-dashboard',
  imports: [ButtonModule, CardModule, ChartModule, RouterLink, SkeletonModule],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss',
})
export class DashboardComponent {
  private readonly dashboardApi = inject(DashboardApiService);

  readonly overview = signal<DashboardOverview | null>(null);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly metrics = computed<DashboardMetric[]>(() => {
    const data = this.overview();
    return [
      {
        label: 'Crianças matriculadas',
        value: data?.enrolledChildren ?? null,
        detail: 'Matrículas ativas',
        icon: 'pi pi-users',
        color: 'violet',
        route: '/children',
      },
      {
        label: 'Matrículas pendentes',
        value: data?.pendingEnrollments ?? null,
        detail: 'Aguardando confirmação',
        icon: 'pi pi-file-edit',
        color: 'amber',
        route: '/enrollments',
      },
      {
        label: 'Ocupação das turmas',
        value: data?.classOccupancy ?? null,
        detail: 'Vagas ocupadas',
        icon: 'pi pi-chart-pie',
        color: 'blue',
        route: '/school-structure',
      },
      {
        label: 'Vagas disponíveis',
        value: data?.availablePlaces ?? null,
        detail: 'Em todas as turmas',
        icon: 'pi pi-check-circle',
        color: 'green',
        route: '/school-structure',
      },
      {
        label: 'Frequência do dia',
        value: data?.dailyAttendanceRate ?? null,
        detail: 'Percentual de presença',
        icon: 'pi pi-calendar-check',
        color: 'pink',
        route: '/attendance',
      },
      {
        label: 'Turmas sem frequência',
        value: data?.classesWithoutAttendance ?? null,
        detail: 'Precisam de registro',
        icon: 'pi pi-exclamation-circle',
        color: 'orange',
        route: '/attendance',
      },
    ];
  });
  readonly chartData = computed(() => {
    const data = this.overview();
    const occupied = Math.max(0, data?.classOccupancy ?? 0);
    const available = Math.max(0, data?.availablePlaces ?? 0);
    return {
      labels: ['Vagas ocupadas', 'Vagas disponíveis'],
      datasets: [
        {
          data: [occupied, available],
          backgroundColor: ['#7168e8', '#e9eaff'],
          hoverBackgroundColor: ['#6259d4', '#dadaff'],
          borderWidth: 0,
          cutout: '76%',
        },
      ],
    };
  });
  readonly chartOptions = {
    plugins: {
      legend: { display: false },
      tooltip: { enabled: true },
    },
    maintainAspectRatio: false,
  };
  readonly todayLabel = new Intl.DateTimeFormat('pt-BR', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
  }).format(new Date());

  constructor() {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.dashboardApi
      .overview()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (data) => this.overview.set(data),
        error: (error: Error) => this.error.set(error.message),
      });
  }

  formatMetric(metric: DashboardMetric): string {
    if (metric.value === null) {
      return '—';
    }
    return metric.label === 'Ocupação das turmas' || metric.label === 'Frequência do dia'
      ? `${metric.value}%`
      : new Intl.NumberFormat('pt-BR').format(metric.value);
  }
}
