import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { ConfirmationService, MessageService } from 'primeng/api';
import { NotificationsService } from '../services/notifications.service';
import { AppShellComponent } from './app-shell.component';

describe('AppShellComponent notifications', () => {
  it('opens the notification panel and clears the unread indicator', async () => {
    const unread = signal(true);
    const notifications = {
      unread,
      notification: signal({ event: 'PAYMENT_PENDING', simulated: true, message: 'Pendência fictícia.' }),
      status: signal('connected'),
      markRead: () => unread.set(false),
      connect: vi.fn(),
    };
    await TestBed.configureTestingModule({
      imports: [AppShellComponent],
      providers: [
        provideRouter([]), ConfirmationService, MessageService,
        { provide: NotificationsService, useValue: notifications },
      ],
    }).compileComponents();
    const fixture = TestBed.createComponent(AppShellComponent);
    fixture.detectChanges();
    const element = fixture.nativeElement as HTMLElement;
    expect(element.querySelector('.notification-dot')).toBeTruthy();
    const bell = element.querySelector<HTMLButtonElement>('button[aria-label="Notificações"]')!;
    bell.click();
    fixture.detectChanges();
    expect(bell.getAttribute('aria-expanded')).toBe('true');
    expect(element.querySelector('#notifications-panel')?.textContent).toContain('Pendência fictícia.');
    expect(element.querySelector('.notification-dot')).toBeNull();
  });
});
