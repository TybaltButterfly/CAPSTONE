export interface SchoolYear {
  id: number;
  startDate: string;
  endDate: string;
  termType: 'QUARTER' | 'SEMESTER';
  isActive: boolean;
  isArchived: boolean;
}

export interface SchoolProfile {
  id?: number;
  name: string;
  address?: string;
  contactInfo?: string;
  email?: string;
  officeHours?: string;
  logoUrl?: string;
  updatedAt?: string;
}

export interface SecuritySettings {
  passwordMinLength: number;
  requireNumbers: boolean;
  requireSpecialChars: boolean;
  passwordExpirationDays: number;
  twoFactorEnabled: boolean;
  twoFactorRequiredForAdmins: boolean;
}

export interface NotificationTemplate {
  id: number;
  name: string;
  category: string;
  content: string;
  type: 'SMS' | 'EMAIL';
  variables: string[];
}

export interface BackupPoint {
  id: number;
  createdAt: string;
  size?: number;
  status: 'COMPLETED' | 'IN_PROGRESS' | 'FAILED';
  filePath?: string;
}
