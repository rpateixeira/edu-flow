import { TestBed } from '@angular/core/testing';
import { NotificationsService } from './notifications.service';

class FakeWebSocket {
  static instances: FakeWebSocket[] = [];
  onopen?: () => void;
  onmessage?: (event: { data: unknown }) => void;
  onerror?: () => void;
  onclose?: () => void;

  constructor(readonly url: string) {
    FakeWebSocket.instances.push(this);
  }

  close(): void {
    this.onclose?.();
  }
}

describe('NotificationsService', () => {
  beforeEach(() => {
    FakeWebSocket.instances = [];
    vi.stubGlobal('WebSocket', FakeWebSocket);
  });

  afterEach(() => {
    TestBed.resetTestingModule();
    vi.unstubAllGlobals();
  });

  it('receives simulated notifications and marks them as read', () => {
    const service = TestBed.inject(NotificationsService);
    const socket = FakeWebSocket.instances[0];
    expect(socket.url).toBe('ws://localhost:8080/start-websocket/demo');
    socket.onopen?.();
    expect(service.status()).toBe('connected');
    socket.onmessage?.({ data: JSON.stringify({
      event: 'PAYMENT_PENDING',
      simulated: true,
      message: 'Pendência fictícia.',
    }) });
    expect(service.notification()?.message).toBe('Pendência fictícia.');
    expect(service.unread()).toBe(true);
    service.markRead();
    expect(service.unread()).toBe(false);
  });

  it('ignores malformed and non-simulated messages and reconnects after a close', () => {
    const service = TestBed.inject(NotificationsService);
    const socket = FakeWebSocket.instances[0];
    socket.onmessage?.({ data: '{' });
    socket.onmessage?.({ data: JSON.stringify({ event: 'PAYMENT_PENDING', simulated: false, message: 'Real' }) });
    expect(service.notification()).toBeNull();
    socket.close();
    expect(service.status()).toBe('disconnected');
    service.connect();
    expect(FakeWebSocket.instances).toHaveLength(2);
    expect(service.status()).toBe('connecting');
  });
});
