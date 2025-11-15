"use client";

import { useState } from "react";
import { AppSidebar, NavigationItem } from "@/components/dashboard/app-sidebar";
import { SiteHeader } from "@/components/dashboard/site-header";
import { SidebarInset, SidebarProvider } from "@/components/ui/sidebar";
import { AdminRoute, ProtectedRoute } from "@/components/auth/protected-route";
import { Role } from "@/types/auth";
import { DashboardHomeComponent } from "@/components/dashboard/pages/DashboardHomeComponent";
import { ManageUsersComponent as ManageUsersReusable } from "@/components/dashboard/pages/ManageUsersComponent";
import { ManageSectionsComponent } from "@/components/dashboard/pages/ManageSectionsComponent";
import { ManageSubjectsComponent } from "@/components/dashboard/pages/ManageSubjectsComponent";
import { ManageClassListComponent } from "@/components/dashboard/pages/ManageClassListComponent";

import TeacherLoadsComponent from "@/components/dashboard/pages/TeacherLoadsComponent";
import { MonitorRecordsComponent } from "@/components/dashboard/pages/MonitorRecordsComponent";
import { AttendanceOverviewComponent } from "@/components/dashboard/pages/AttendanceOverviewComponent";
import { ReportsComponent } from "@/components/dashboard/pages/ReportsComponent";
import { SettingsComponent } from "@/components/dashboard/pages/SettingsComponent";
import { SettingsProvider } from "@/contexts/settings.context";

import data from "./data.json";

export default function Page() {
  const [activeView, setActiveView] = useState<NavigationItem>("dashboard");
  const [navigationParams, setNavigationParams] = useState<Record<string, string>>({});

  const handleNavigation = (item: NavigationItem) => {
    // Handle parameterized navigation like "manage-class-list:sectionId"
    if (typeof item === 'string' && item.includes(':')) {
      const [baseItem, param] = item.split(':');
      setActiveView(baseItem as NavigationItem);
      setNavigationParams({ sectionId: param });
    } else {
      setActiveView(item);
      setNavigationParams({});
    }
  };

  const renderContent = () => {
    switch (activeView) {
      case "dashboard":
        return <DashboardHomeComponent />;
      case "manage-users-reusable":
        return <ManageUsersReusable />;
      case "manage-sections":
        return <ManageSectionsComponent />;
      case "manage-subjects":
        return <ManageSubjectsComponent />;
      case "manage-class-list":
        return <ManageClassListComponent preSelectedSectionId={navigationParams.sectionId} />;

      case "teacher-loads":
        return <TeacherLoadsComponent />;
      case "monitor-records":
        return <MonitorRecordsComponent />;
      case "attendance-overview":
        return <AttendanceOverviewComponent />;
      case "reports":
        return <ReportsComponent />;
      case "settings":
        return (
          <SettingsProvider>
            <SettingsComponent />
          </SettingsProvider>
        );
      default:
        return <DashboardHomeComponent />;
    }
  };

  return (
    <ProtectedRoute requiredRoles={[Role.ADMIN]}>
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
          role="ADMIN"
        />
        <SidebarInset>
          <SiteHeader activeItem={activeView} />
          <div className="flex flex-1 flex-col">{renderContent()}</div>
        </SidebarInset>
      </SidebarProvider>
    </ProtectedRoute>
  );
}
