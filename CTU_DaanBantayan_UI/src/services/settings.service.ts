import { apiClient } from '@/lib/api-client';

import { SchoolYear, SchoolProfile, SecuritySettings, NotificationTemplate, BackupPoint } from '@/types/settings';

class SettingsService {
  // School Year Management
  async getSchoolYears(): Promise<SchoolYear[]> {
    const { data } = await apiClient.get<SchoolYear[]>('/api/school-year');
    return data;
  }

  async getActiveSchoolYear(): Promise<SchoolYear | null> {
    const { data } = await apiClient.get<SchoolYear>('/api/school-year/active');
    return data;
  }

  async createSchoolYear(schoolYear: Omit<SchoolYear, 'id'>): Promise<SchoolYear> {
    const { data } = await apiClient.post<SchoolYear>('/api/school-year', schoolYear);
    return data;
  }

  async activateSchoolYear(id: number): Promise<SchoolYear> {
    const { data } = await apiClient.patch<SchoolYear>(`/api/school-year/${id}/activate`);
    return data;
  }

  async archiveSchoolYear(id: number): Promise<SchoolYear> {
    const { data } = await apiClient.patch<SchoolYear>(`/api/school-year/${id}/archive`);
    return data;
  }

  async deleteSchoolYear(id: number): Promise<void> {
    await apiClient.delete(`/api/school-year/${id}`);
  }

  // School Profile Management
  async getSchoolProfile(): Promise<SchoolProfile> {
    const { data } = await apiClient.get<SchoolProfile>('/api/school-profile');
    return data;
  }

  async updateSchoolProfile(profile: Partial<SchoolProfile>): Promise<SchoolProfile> {
    const { data } = await apiClient.patch<SchoolProfile>('/api/school-profile', profile);
    return data;
  }

  async deleteSchoolProfile(id: number): Promise<void> {
    await apiClient.delete(`/api/school-profile/${id}`);
  }

  // Security Settings
  async getSecuritySettings(): Promise<SecuritySettings> {
    const { data } = await apiClient.get<SecuritySettings>('/api/security/settings');
    return data;
  }

  async updateSecuritySettings(settings: Partial<SecuritySettings>): Promise<SecuritySettings> {
    const { data } = await apiClient.patch<SecuritySettings>('/api/security/settings', settings);
    return data;
  }

  async deleteSecuritySettings(id: number): Promise<void> {
    await apiClient.delete(`/api/security/settings/${id}`);
  }

  // Notification Templates
  async getAllTemplates(): Promise<NotificationTemplate[]> {
    const { data } = await apiClient.get<NotificationTemplate[]>('/api/notifications/templates');
    return data;
  }

  async getTemplatesByCategory(category: string): Promise<NotificationTemplate[]> {
    const { data } = await apiClient.get<NotificationTemplate[]>(
      `/api/notifications/templates/category/${category}`
    );
    return data;
  }

  async createTemplate(template: Omit<NotificationTemplate, 'id'>): Promise<NotificationTemplate> {
    const { data } = await apiClient.post<NotificationTemplate>('/api/notifications/templates', template);
    return data;
  }

  async updateTemplate(
    id: number,
    template: Partial<NotificationTemplate>
  ): Promise<NotificationTemplate> {
    const { data } = await apiClient.patch<NotificationTemplate>(
      `/api/notifications/templates/${id}`,
      template
    );
    return data;
  }

  async deleteTemplate(id: number): Promise<void> {
    await apiClient.delete(`/api/notifications/templates/${id}`);
  }

  // Backup Management
  async getBackups(): Promise<BackupPoint[]> {
    const { data } = await apiClient.get<BackupPoint[]>('/api/system/backup');
    return data;
  }

  async createBackup(): Promise<BackupPoint> {
    const { data } = await apiClient.post<BackupPoint>('/api/system/backup');
    return data;
  }

  async completeBackup(id: number, size: number, filePath: string): Promise<BackupPoint> {
    const { data } = await apiClient.patch<BackupPoint>(`/api/system/backup/${id}/complete`, {
      size,
      filePath,
    });
    return data;
  }

  async failBackup(id: number): Promise<BackupPoint> {
    const { data } = await apiClient.patch<BackupPoint>(`/api/system/backup/${id}/fail`);
    return data;
  }

  async restoreBackup(id: number): Promise<BackupPoint> {
    const { data } = await apiClient.post<BackupPoint>(`/api/system/backup/${id}/restore`);
    return data;
  }
}

export const settingsService = new SettingsService();
