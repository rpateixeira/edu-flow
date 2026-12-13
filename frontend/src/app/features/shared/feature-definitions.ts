export interface FieldOption {
  label: string;
  value: string;
}

export interface FeatureField {
  key: string;
  label: string;
  kind?: 'text' | 'date' | 'select' | 'textarea' | 'number' | 'email';
  required?: boolean;
  options?: FieldOption[];
  optionsSource?: 'schoolUnits' | 'classrooms' | 'classGroups' | 'staff';
}

export interface FeatureColumn {
  key: string;
  label: string;
  status?: boolean;
}

export interface FeatureSection {
  label: string;
  endpoint: string;
  columns: FeatureColumn[];
  fields: FeatureField[];
}

export interface FeatureDefinition {
  title: string;
  description: string;
  singular: string;
  service: 'children' | 'guardians' | 'schoolStructure' | 'staff' | 'dailyRecords';
  endpoint: string;
  columns: FeatureColumn[];
  fields: FeatureField[];
  sections?: FeatureSection[];
}

const activeStates = [
  { label: 'Ativo', value: 'ACTIVE' },
  { label: 'Inativo', value: 'INACTIVE' },
];

export const FEATURE_DEFINITIONS: Record<string, FeatureDefinition> = {
  children: {
    title: 'Crianças',
    description: 'Consulte os cadastros e acompanhe os vínculos escolares.',
    singular: 'criança',
    service: 'children',
    endpoint: 'children',
    columns: [
      { key: 'fullName', label: 'Nome' },
      { key: 'birthDate', label: 'Nascimento' },
      { key: 'classGroupName', label: 'Turma' },
      { key: 'enrollmentStatus', label: 'Matrícula', status: true },
    ],
    fields: [
      { key: 'fullName', label: 'Nome completo', required: true },
      { key: 'birthDate', label: 'Data de nascimento', kind: 'date', required: true },
      { key: 'status', label: 'Situação', kind: 'select', required: true, options: activeStates },
    ],
  },
  guardians: {
    title: 'Responsáveis',
    description: 'Cadastre responsáveis e mantenha os vínculos com as crianças.',
    singular: 'responsável',
    service: 'guardians',
    endpoint: 'guardians',
    columns: [
      { key: 'fullName', label: 'Nome' },
      { key: 'relationship', label: 'Vínculo' },
    ],
    fields: [
      { key: 'fullName', label: 'Nome completo', required: true },
      { key: 'relationship', label: 'Vínculo com a criança', required: true },
      { key: 'phone', label: 'Telefone', kind: 'text', required: true },
      { key: 'email', label: 'E-mail', kind: 'email' },
    ],
  },
  schoolStructure: {
    title: 'Turmas e salas',
    description: 'Organize unidades, espaços e grupos por período letivo.',
    singular: 'turma',
    service: 'schoolStructure',
    endpoint: 'class-groups',
    columns: [
      { key: 'name', label: 'Turma' },
      { key: 'educationalStage', label: 'Etapa' },
      { key: 'academicYear', label: 'Período letivo' },
      { key: 'capacity', label: 'Vagas' },
      { key: 'status', label: 'Situação', status: true },
    ],
    fields: [
      { key: 'name', label: 'Nome da turma', required: true },
      { key: 'educationalStage', label: 'Etapa de ensino', required: true },
      { key: 'academicYear', label: 'Período letivo', kind: 'number', required: true },
      { key: 'capacity', label: 'Capacidade máxima', kind: 'number', required: true },
      {
        key: 'classroomId',
        label: 'Sala',
        kind: 'select',
        required: true,
        optionsSource: 'classrooms',
      },
    ],
    sections: [
      {
        label: 'Turmas',
        endpoint: 'class-groups',
        columns: [
          { key: 'name', label: 'Turma' },
          { key: 'educationalStage', label: 'Etapa' },
          { key: 'academicYear', label: 'Período letivo' },
          { key: 'capacity', label: 'Vagas' },
          { key: 'status', label: 'Situação', status: true },
        ],
        fields: [
          { key: 'name', label: 'Nome da turma', required: true },
          { key: 'educationalStage', label: 'Etapa de ensino', required: true },
          { key: 'academicYear', label: 'Período letivo', kind: 'number', required: true },
          { key: 'capacity', label: 'Capacidade máxima', kind: 'number', required: true },
          {
            key: 'classroomId',
            label: 'Sala',
            kind: 'select',
            required: true,
            optionsSource: 'classrooms',
          },
        ],
      },
      {
        label: 'Salas',
        endpoint: 'classrooms',
        columns: [
          { key: 'name', label: 'Sala' },
          { key: 'schoolUnitName', label: 'Unidade' },
          { key: 'capacity', label: 'Capacidade' },
        ],
        fields: [
          { key: 'name', label: 'Nome da sala', required: true },
          {
            key: 'schoolUnitId',
            label: 'Unidade',
            kind: 'select',
            required: true,
            optionsSource: 'schoolUnits',
          },
          { key: 'capacity', label: 'Capacidade máxima', kind: 'number', required: true },
        ],
      },
      {
        label: 'Unidades',
        endpoint: 'school-units',
        columns: [
          { key: 'name', label: 'Unidade' },
          { key: 'address', label: 'Endereço' },
          { key: 'status', label: 'Situação', status: true },
        ],
        fields: [
          { key: 'name', label: 'Nome da unidade', required: true },
          { key: 'address', label: 'Endereço', required: true },
        ],
      },
    ],
  },
  staff: {
    title: 'Equipe',
    description: 'Gerencie profissionais e as turmas em que atuam.',
    singular: 'profissional',
    service: 'staff',
    endpoint: 'staff',
    columns: [
      { key: 'fullName', label: 'Nome' },
      { key: 'professionalRole', label: 'Função' },
      { key: 'status', label: 'Situação', status: true },
    ],
    fields: [
      { key: 'fullName', label: 'Nome completo', required: true },
      { key: 'professionalRole', label: 'Função', required: true },
      { key: 'status', label: 'Situação', kind: 'select', required: true, options: activeStates },
    ],
  },
  dailyRecords: {
    title: 'Diário de rotina',
    description: 'Registre atividades coletivas e observações pedagógicas breves.',
    singular: 'registro de rotina',
    service: 'dailyRecords',
    endpoint: 'daily-class-records',
    columns: [
      { key: 'recordDate', label: 'Data' },
      { key: 'classGroupName', label: 'Turma' },
      { key: 'activities', label: 'Atividades' },
      { key: 'staffMemberName', label: 'Profissional' },
    ],
    fields: [
      { key: 'recordDate', label: 'Data do registro', kind: 'date', required: true },
      { key: 'classGroupId', label: 'Turma', kind: 'select', required: true, optionsSource: 'classGroups' },
      { key: 'staffMemberId', label: 'Profissional', kind: 'select', required: true, optionsSource: 'staff' },
      { key: 'activities', label: 'Atividades e experiências', kind: 'textarea', required: true },
      { key: 'observations', label: 'Observações operacionais', kind: 'textarea' },
    ],
  },
};

export function statusLabel(value: unknown): string {
  if (typeof value !== 'string') {
    return value == null ? '—' : String(value);
  }
  const labels: Record<string, string> = {
    ACTIVE: 'Ativa',
    PENDING: 'Pendente',
    TRANSFERRED: 'Transferida',
    CANCELLED: 'Cancelada',
    COMPLETED: 'Concluída',
    INACTIVE: 'Inativa',
    PRESENT: 'Presente',
    ABSENT: 'Ausente',
    JUSTIFIED_ABSENCE: 'Falta justificada',
    LATE: 'Atrasada',
    CLOSED: 'Encerrada',
    OPEN: 'Em andamento',
  };
  return labels[value] ?? value;
}

export function statusSeverity(
  value: unknown,
): 'success' | 'info' | 'warn' | 'danger' | 'secondary' {
  switch (value) {
    case 'ACTIVE':
    case 'PRESENT':
    case 'COMPLETED':
      return 'success';
    case 'PENDING':
    case 'LATE':
      return 'warn';
    case 'CANCELLED':
    case 'INACTIVE':
    case 'ABSENT':
      return 'danger';
    case 'TRANSFERRED':
      return 'info';
    default:
      return 'secondary';
  }
}
