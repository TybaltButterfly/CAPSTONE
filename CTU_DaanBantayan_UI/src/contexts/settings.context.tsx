import { createContext, useContext, useEffect, useState } from 'react';
import { settingsService } from '@/services/settings.service';
import { SchoolYear, SchoolProfile, SecuritySettings, NotificationTemplate, BackupPoint } from '@/types/settings';

interface SettingsContextType {
  schoolYear: SchoolYear | null;
  schoolYears: SchoolYear[];
  schoolProfile: SchoolProfile | null;
  securitySettings: SecuritySettings | null;
  notificationTemplates: NotificationTemplate[];
  backups: BackupPoint[];
  loading: boolean;
  error: string | null;
  refreshSettings: () => Promise<void>;
}

const SettingsContext = createContext<SettingsContextType | undefined>(undefined);

export function SettingsProvider({ children }: { children: React.ReactNode }) {
  const [schoolYear, setSchoolYear] = useState<SchoolYear | null>(null);
  const [schoolYears, setSchoolYears] = useState<SchoolYear[]>([]);
  const [schoolProfile, setSchoolProfile] = useState<SchoolProfile | null>(null);
  const [securitySettings, setSecuritySettings] = useState<SecuritySettings | null>(null);
  const [notificationTemplates, setNotificationTemplates] = useState<NotificationTemplate[]>([]);
  const [backups, setBackups] = useState<BackupPoint[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refreshSettings = async () => {
    try {
      setLoading(true);
      setError(null);

      const [
        activeYear,
        allYears,
        profile,
        security,
        templates,
        backupPoints
      ] = await Promise.all([
        settingsService.getActiveSchoolYear(),
        settingsService.getSchoolYears(),
        settingsService.getSchoolProfile(),
        settingsService.getSecuritySettings(),
        settingsService.getAllTemplates(),
        settingsService.getBackups()
      ]);

      setSchoolYear(activeYear);
      setSchoolYears(allYears);
      setSchoolProfile(profile);
      setSecuritySettings(security);
      setNotificationTemplates(templates);
      setBackups(backupPoints);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'An error occurred');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    refreshSettings();
  }, []);

  return (
    <SettingsContext.Provider
      value={{
        schoolYear,
        schoolYears,
        schoolProfile,
        securitySettings,
        notificationTemplates,
        backups,
        loading,
        error,
        refreshSettings
      }}
    >
      {children}
    </SettingsContext.Provider>
  );
}

export function useSettings() {
  const context = useContext(SettingsContext);
  if (context === undefined) {
    throw new Error('useSettings must be used within a SettingsProvider');
  }
  return context;
}
