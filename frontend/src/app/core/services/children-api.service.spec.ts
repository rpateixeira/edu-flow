import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ChildrenApiService } from './children-api.service';

describe('ChildrenApiService', () => {
  let service: ChildrenApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ChildrenApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('loads children from the centralized API base URL', () => {
    const children = [{ id: 8, fullName: 'Criança Exemplo', birthDate: '2021-05-04' }];
    let response: unknown;

    service.list().subscribe((result) => (response = result));

    const request = http.expectOne('http://localhost:8080/api/v1/children');
    expect(request.request.method).toBe('GET');
    request.flush(children);
    expect(response).toEqual(children);
  });

  it('supports the API collection response envelope', () => {
    let response: unknown;

    service.list().subscribe((result) => (response = result));
    http.expectOne('http://localhost:8080/api/v1/children').flush({ content: [{ id: 1 }] });

    expect(response).toEqual([{ id: 1 }]);
  });

  it('loads the child profile with the current guardians', () => {
    const profile = { id: 8, guardians: [{ id: 3, fullName: 'Responsável atual' }] };
    let response: unknown;
    service.getChild(8).subscribe((result) => (response = result));
    const request = http.expectOne('http://localhost:8080/api/v1/children/8');
    expect(request.request.method).toBe('GET');
    request.flush(profile);
    expect(response).toEqual(profile);
  });

  it('uses PUT to replace the guardian instead of adding another link', () => {
    service.replaceGuardian(8, 4).subscribe();
    const request = http.expectOne('http://localhost:8080/api/v1/children/8/guardians');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({ guardianId: 4 });
    request.flush({ id: 8, guardians: [{ id: 4 }] });
  });
});
