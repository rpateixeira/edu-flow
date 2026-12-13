import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { SchoolStructureApiService } from './school-structure-api.service';

describe('SchoolStructureApiService', () => {
  let service: SchoolStructureApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(SchoolStructureApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('loads active groups from the dedicated endpoint regardless of the selected resource', () => {
    const groups = [{ id: 101, name: 'Turma Girassol', status: 'ACTIVE' }];
    let response: unknown;
    service.selectResource('classrooms');

    service.listActiveClassGroups().subscribe((result) => (response = result));

    const request = http.expectOne('http://localhost:8080/api/v1/class-groups/active');
    expect(request.request.method).toBe('GET');
    request.flush(groups);
    expect(response).toEqual(groups);
  });
});
