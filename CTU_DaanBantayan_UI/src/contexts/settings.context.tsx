"use client";

import { createContext, useContext, useEffect, useState } from 'react';
import { settingsService } from '@/services/settings.service';
import { SchoolYear, SchoolProfile, SecuritySettings, NotificationTemplate, BackupPoint } from '@/types/settings';
import { useQuarterUpdates } from '@/hooks/useQuarterUpdates';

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
  activeQuarter: any;
  quarterUpdateMessage: string | null;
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
  const [quarterUpdateMessage, setQuarterUpdateMessage] = useState<string | null>(null);

  const { quarters, lastUpdate } = useQuarterUpdates();

  // Get the active quarter from the quarters map
  const activeQuarter = Array.from(quarters.values()).find(q => q.status === 'ACTIVE');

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

  // Show quarter update message when quarter changes
  useEffect(() => {
    if (lastUpdate) {
      setQuarterUpdateMessage(`Quarter updated at ${lastUpdate.toLocaleTimeString()}`);
      const timer = setTimeout(() => setQuarterUpdateMessage(null), 5000);
      return () => clearTimeout(timer);
    }
  }, [lastUpdate]);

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
        refreshSettings,
        activeQuarter,
        quarterUpdateMessage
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
