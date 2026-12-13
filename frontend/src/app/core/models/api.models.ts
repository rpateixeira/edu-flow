export type ApiId = string | number;

export interface ApiRecord {
  id?: ApiId;
  [key: string]: unknown;
}

export interface ChildRecord extends ApiRecord {
  id: ApiId;
  fullName: string;
  birthDate: string;
  classGroupName?: string;
  enrollmentStatus?: string;
}

export interface GuardianRecord extends ApiRecord {
  id: ApiId;
  fullName: string;
  relationship?: string;
  phone?: string;
  email?: string;
}

export interface ClassGroupRecord extends ApiRecord {
  id: ApiId;
  name: string;
  capacity: number;
  academicYear?: number | string;
  classroomName?: string;
  status?: string;
}

export interface StaffRecord extends ApiRecord {
  id: ApiId;
  fullName: string;
  professionalRole?: string;
  status?: string;
}

export interface EnrollmentRecord extends ApiRecord {
  id: ApiId;
  childId: ApiId;
  classGroupId: ApiId;
  academicYear: number;
  status: string;
}

export interface DashboardOverview extends ApiRecord {
  enrolledChildren?: number;
  pendingEnrollments?: number;
  classOccupancy?: number;
  availablePlaces?: number;
  dailyAttendanceRate?: number;
  classesWithoutAttendance?: number;
}
