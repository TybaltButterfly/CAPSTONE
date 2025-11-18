"use client";

import { useState, useEffect } from "react";
import { AppSidebar, NavigationItem } from "@/components/dashboard/app-sidebar";
import { SiteHeader } from "@/components/dashboard/site-header";
import { SidebarInset, SidebarProvider } from "@/components/ui/sidebar";
import { DashboardHomeComponent } from "@/components/dashboard/pages/DashboardHomeComponent";
import { AttendanceOverviewComponent } from "@/components/dashboard/pages/AttendanceOverviewComponent";
import { ReportsComponent } from "@/components/dashboard/pages/ReportsComponent";
import { SettingsComponent } from "@/components/dashboard/pages/SettingsComponent";
import { ManageQuarterPackagesComponent } from "@/components/dashboard/pages/ManageQuarterPackagesComponent";
import SelectClassSubjectComponent from "@/components/dashboard/pages/SelectClassSubjectComponent";
import AttendanceComponent from "@/components/dashboard/pages/AttendanceComponent";
import MaintainancePage from "@/components/MaintainancePage";
import { useAuth } from "@/contexts/auth.context";
import { ScheduleResponse } from "@/types/api";

export default function TeacherDashboard() {
  const [activeView, setActiveView] = useState<NavigationItem>("dashboard");
  const [selectedSchedule, setSelectedSchedule] = useState<ScheduleResponse | null>(null);
  const { user, profile, refreshProfile } = useAuth();

  // Ensure profile is loaded and refresh to get latest isAdviser status
  useEffect(() => {
    if (!profile) {
      refreshProfile();
    } else {
      // Refresh profile to ensure isAdviser is up to date with current section assignments
      refreshProfile();
    }
  }, [profile, refreshProfile]);

  const handleNavigation = (item: NavigationItem) => {
    setActiveView(item);
  };

  const handleScheduleSelect = (schedule: ScheduleResponse | null) => {
    setSelectedSchedule(schedule);
  };

  const renderContent = () => {
    switch (activeView) {
      case "dashboard":
        return <DashboardHomeComponent />;
      case "select-class-subject":
        return (
          <SelectClassSubjectComponent
            onScheduleSelect={handleScheduleSelect}
            selectedSchedule={selectedSchedule}
          />
        );
      case "daily-attendance":
        return <AttendanceComponent selectedSchedule={selectedSchedule} />;
      case "encode-records":
        return <MaintainancePage />;
      case "save-options":
        return <MaintainancePage />;
      case "manage-quarter-packages":
        return <ManageQuarterPackagesComponent />;
      case "status":
        return <MaintainancePage />;
      case "attendance-overview":
        return <AttendanceOverviewComponent />;
      case "reports":
        return <ReportsComponent />;
      case "settings":
        return <SettingsComponent />;
      case "adviser-dashboard":
        return <MaintainancePage />; // Placeholder for adviser dashboard
      default:
        return <DashboardHomeComponent />;
    }
  };

  return (
    <SidebarProvider
      style={
        {
          "--sidebar-width": "calc(var(--spacing) * 72)",
          "--header-height": "calc(var(--spacing) * 12)",
        } as React.CSSProperties
      }>
      <AppSidebar
        variant="inset"
        onNavigate={handleNavigation}
        activeItem={activeView}
        role={user?.role}
        isAdviser={profile?.isAdviser}
      />
      <SidebarInset>
        <SiteHeader activeItem={activeView} />
        <div className="flex flex-1 flex-col">{renderContent()}</div>
      </SidebarInset>
    </SidebarProvider>
  );
}
