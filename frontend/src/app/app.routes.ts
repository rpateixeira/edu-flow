import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  {
    path: 'dashboard',
    loadComponent: () => import('./features/dashboard/dashboard.component').then((m) => m.DashboardComponent),
    title: 'Visão geral | EduFlow',
  },
  {
    path: 'children',
    loadComponent: () => import('./features/shared/resource-page.component').then((m) => m.ResourcePageComponent),
    data: { resource: 'children' },
    title: 'Crianças | EduFlow',
  },
  {
    path: 'guardians',
    loadComponent: () => import('./features/shared/resource-page.component').then((m) => m.ResourcePageComponent),
    data: { resource: 'guardians' },
    title: 'Responsáveis | EduFlow',
  },
  {
    path: 'enrollments',
    loadComponent: () => import('./features/enrollments/enrollment.component').then((m) => m.EnrollmentComponent),
    title: 'Matrículas | EduFlow',
  },
  {
    path: 'school-structure',
    loadComponent: () => import('./features/shared/resource-page.component').then((m) => m.ResourcePageComponent),
    data: { resource: 'schoolStructure' },
    title: 'Turmas e salas | EduFlow',
  },
  {
    path: 'staff',
    loadComponent: () => import('./features/shared/resource-page.component').then((m) => m.ResourcePageComponent),
    data: { resource: 'staff' },
    title: 'Equipe | EduFlow',
  },
  {
    path: 'attendance',
    loadComponent: () => import('./features/attendance/attendance.component').then((m) => m.AttendanceComponent),
    title: 'Frequência | EduFlow',
  },
  {
    path: 'daily-records',
    loadComponent: () => import('./features/shared/resource-page.component').then((m) => m.ResourcePageComponent),
    data: { resource: 'dailyRecords' },
    title: 'Diário de rotina | EduFlow',
  },
  { path: '**', redirectTo: 'dashboard' },
];
