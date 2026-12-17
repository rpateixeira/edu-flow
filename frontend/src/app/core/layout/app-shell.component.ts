import { Component, signal } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ToastModule } from 'primeng/toast';
import { NotificationsService } from '../services/notifications.service';

interface NavigationItem {
  label: string;
  icon: string;
  route: string;
}

@Component({
  selector: 'app-shell',
  imports: [RouterLink, RouterLinkActive, ToastModule, ConfirmDialogModule],
  templateUrl: './app-shell.component.html',
  styleUrl: './app-shell.component.scss',
})
export class AppShellComponent {
  readonly notifications: NotificationsService;
  readonly notificationsOpen = signal(false);

  constructor(notifications: NotificationsService) {
    this.notifications = notifications;
  }

  readonly menuOpen = signal(false);
  readonly todayLabel = new Intl.DateTimeFormat('pt-BR', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
  }).format(new Date());

  readonly navigation: NavigationItem[] = [
    { label: 'Visão geral', icon: 'pi pi-th-large', route: '/dashboard' },
    { label: 'Crianças', icon: 'pi pi-users', route: '/children' },
    { label: 'Responsáveis', icon: 'pi pi-user', route: '/guardians' },
    { label: 'Matrículas', icon: 'pi pi-file-edit', route: '/enrollments' },
    { label: 'Turmas e salas', icon: 'pi pi-building', route: '/school-structure' },
    { label: 'Equipe', icon: 'pi pi-id-card', route: '/staff' },
    { label: 'Frequência', icon: 'pi pi-calendar-check', route: '/attendance' },
    { label: 'Diário de rotina', icon: 'pi pi-book', route: '/daily-records' },
  ];

  closeMenu(): void {
    this.menuOpen.set(false);
  }

  toggleNotifications(): void {
    this.notificationsOpen.update((open) => !open);
    if (this.notificationsOpen()) this.notifications.markRead();
  }
}
