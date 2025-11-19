"use client";

import { createContext, useContext, useEffect, useState } from 'react';
import { settingsService } from '@/services/settings.service';
import { SchoolYear, SchoolProfile, SecuritySettings, NotificationTemplate, BackupPoint, SchoolYearQuarter } from '@/types/settings';
import { useQuarterUpdates, QuarterData } from '@/hooks/useQuarterUpdates';
import { useAuth } from '@/contexts/auth.context';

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
  activeQuarter: QuarterData | undefined;
  quarterUpdateMessage: string | null;
}

const SettingsContext = createContext<SettingsContextType | undefined>(undefined);

export function SettingsProvider({ children }: { children: React.ReactNode }) {
  const { authState } = useAuth();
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

      // Only fetch authenticated data if user is logged in
      if (authState.isAuthenticated) {
        const [
          activeYear,
          allYears,
          profile
        ] = await Promise.all([
          settingsService.getActiveSchoolYear(),
          settingsService.getSchoolYears(),
          settingsService.getSchoolProfile()
        ]);

        setSchoolYear(activeYear);
        setSchoolYears(allYears);
        setSchoolProfile(profile);

        // Only fetch admin-only data if user has ADMIN role
        console.log('🔐 Auth state for security settings:', {
          isAuthenticated: authState.isAuthenticated,
          userRole: authState.user?.role,
          userId: authState.user?.id
        });

        if (authState.user?.role === 'ADMIN') {
          console.log('🔑 Fetching admin-only settings...');
          try {
            const [
              security,
              templates,
              backupPoints
            ] = await Promise.all([
              settingsService.getSecuritySettings(),
              settingsService.getAllTemplates(),
              settingsService.getBackups()
            ]);

            setSecuritySettings(security);
            setNotificationTemplates(templates);
            setBackups(backupPoints);
            console.log('✅ Admin settings fetched successfully');
          } catch (error) {
            console.error('❌ Failed to fetch admin settings:', error);
            // Don't clear admin data on error - keep previous state
            // setSecuritySettings(null);
            // setNotificationTemplates([]);
            // setBackups([]);
          }
        } else {
          console.log('🚫 User is not admin, skipping admin settings');
          // Clear admin-only data for non-admin users
          setSecuritySettings(null);
          setNotificationTemplates([]);
          setBackups([]);
        }
      } else {
        // For unauthenticated users, only fetch public data
        const [
          activeYear,
          allYears,
          profile
        ] = await Promise.all([
          settingsService.getActiveSchoolYear(),
          settingsService.getSchoolYears(),
          settingsService.getSchoolProfile()
        ]);

        setSchoolYear(activeYear);
        setSchoolYears(allYears);
        setSchoolProfile(profile);
        // Clear authenticated-only data
        setSecuritySettings(null);
        setNotificationTemplates([]);
        setBackups([]);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'An error occurred');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    refreshSettings();
  }, [authState.isAuthenticated]);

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
