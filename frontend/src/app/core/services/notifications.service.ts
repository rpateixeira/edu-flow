import { DestroyRef, Injectable, inject, signal } from '@angular/core';
import { environment } from '../../../environments/environment';

type ConnectionStatus = 'connecting' | 'connected' | 'disconnected';

interface Notification {
  event: 'PAYMENT_PENDING';
  simulated: true;
  message: string;
}

@Injectable({ providedIn: 'root' })
export class NotificationsService {
  readonly status = signal<ConnectionStatus>('connecting');
  readonly notification = signal<Notification | null>(null);
  readonly unread = signal(false);

  private socket?: WebSocket;
  private readonly destroyRef = inject(DestroyRef);

  constructor() {
    this.connect();
    this.destroyRef.onDestroy(() => {
      const socket = this.socket;
      this.socket = undefined;
      socket?.close();
    });
  }

  connect(): void {
    if (this.socket) return;

    this.status.set('connecting');
    const url = new URL(environment.webSocketUrl, window.location.origin);
    if (window.location.protocol === 'https:' && url.protocol === 'http:') {
      url.protocol = 'https:';
    }
    url.protocol = url.protocol === 'https:' ? 'wss:' : 'ws:';

    try {
      const socket = new WebSocket(url.toString());
      this.socket = socket;
      socket.onopen = () => this.status.set('connected');
      socket.onmessage = (event: MessageEvent) => this.receive(event.data);
      socket.onerror = () => socket.close();
      socket.onclose = () => {
        if (this.socket === socket) {
          this.socket = undefined;
          this.status.set('disconnected');
        }
      };
    } catch {
      this.status.set('disconnected');
    }
  }

  markRead(): void {
    this.unread.set(false);
  }

  private receive(data: unknown): void {
    if (typeof data !== 'string') return;

    try {
      const value: unknown = JSON.parse(data);
      if (
        typeof value === 'object' &&
        value !== null &&
        'event' in value && value.event === 'PAYMENT_PENDING' &&
        'simulated' in value && value.simulated === true &&
        'message' in value && typeof value.message === 'string'
      ) {
        this.notification.set({ event: value.event, simulated: value.simulated, message: value.message });
        this.unread.set(true);
      }
    } catch {
      // Ignore messages that do not follow the notification protocol.
    }
  }
}
