// Teacher-Adviser Settings Types
export interface NotificationPreferences {
  teachingAlerts: {
    scheduleChanges: boolean;
    attendanceIssues: boolean;
    gradeSubmissionReminder: boolean;
  };
  advisoryAlerts?: {
    newQuarterPackages: boolean;
    parentCommunication: boolean;
    weeklyAdvisorySummary: boolean;
  };
  channels: {
    inApp: boolean;
    email: boolean;
    sms: boolean;
  };
}

export interface TeachingPreferences {
  defaultGradingView: 'table' | 'card' | 'compact';
  attendanceOptions: {
    autoFillPresent: boolean;
    showAbsentsFirst: boolean;
    requireExcuseNotes: boolean;
  };
  displayOptions: {
    showArchivedSubjects: boolean;
    showUnpublishedSections: boolean;
    groupClassesByTime: boolean;
  };
}

export interface AdvisorySettings {
  advisorySection: string; // Read-only, e.g., "Grade 8 – St. Paul"
  advisoryTools: {
    notifyOnPackageSubmission: boolean;
    alertOnAttendanceIssues: boolean;
    weeklyParentSummary: boolean;
  };
  communicationFooter: string;
}

export interface TeacherAdviserSettings {
  notificationPreferences: NotificationPreferences;
  teachingPreferences: TeachingPreferences;
  advisorySettings?: AdvisorySettings; // Only for advisers
}
