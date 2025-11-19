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
import QuarterlyEncodingComponent from "@/components/dashboard/pages/QuarterlyEncodingComponent";
import MaintainancePage from "@/components/MaintainancePage";
import { useAuth } from "@/contexts/auth.context";
import { useSettings } from "@/contexts/settings.context";
import { ScheduleResponse, Quarter } from "@/types/api";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Badge } from "@/components/ui/badge";
import { Alert, AlertDescription } from "@/components/ui/alert";
import { settingsService } from "@/services/settings.service";
import { ActiveQuarterResponse } from "@/types/settings";
import { Bell } from "lucide-react";

export default function TeacherDashboard() {
  const [activeView, setActiveView] = useState<NavigationItem>("dashboard");
  const [selectedSchedule, setSelectedSchedule] = useState<ScheduleResponse | null>(null);
  const [selectedQuarter, setSelectedQuarter] = useState<Quarter>(() => {
    const now = new Date();
    const month = now.getMonth() + 1;
    if (month >= 1 && month <= 3) return Quarter.Q1;
    if (month >= 4 && month <= 6) return Quarter.Q2;
    if (month >= 7 && month <= 9) return Quarter.Q3;
    return Quarter.Q4;
  });
  const [activeQuarterData, setActiveQuarterData] = useState<ActiveQuarterResponse | null>(null);
  const [isLoadingQuarter, setIsLoadingQuarter] = useState(true);
  const { user, profile, refreshProfile } = useAuth();
  const { activeQuarter, quarterUpdateMessage } = useSettings();

  // Ensure profile is loaded and refresh to get latest isAdviser status
  useEffect(() => {
    if (!profile) {
      refreshProfile();
    } else {
      // Refresh profile to ensure isAdviser is up to date with current section assignments
      refreshProfile();
    }
  }, [profile, refreshProfile]);

  useEffect(() => {
    const fetchActiveQuarter = async () => {
      try {
        const data = await settingsService.getActiveQuarter();
        setActiveQuarterData(data);
        if (data) {
          setSelectedQuarter(data.activeQuarter as Quarter);
        }
      } catch (error) {
        console.error('Failed to fetch active quarter:', error);
      } finally {
        setIsLoadingQuarter(false);
      }
    };

    fetchActiveQuarter();
  }, []);

  // Update selected quarter when active quarter changes via WebSocket
  useEffect(() => {
    if (activeQuarter && activeQuarter.quarter) {
      setSelectedQuarter(activeQuarter.quarter as Quarter);
      // Update active quarter data for display
      setActiveQuarterData({
        schoolYear: activeQuarter.schoolYear ? `${activeQuarter.schoolYear.startDate.split('-')[0]}-${activeQuarter.schoolYear.endDate.split('-')[0]}` : '',
        activeQuarter: activeQuarter.quarter,
        quarterDetails: {
          id: activeQuarter.id,
          startDate: activeQuarter.startDate,
          endDate: activeQuarter.endDate,
          status: activeQuarter.status
        }
      });
    }
  }, [activeQuarter]);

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
            selectedQuarter={selectedQuarter}
          />
        );
      case "daily-attendance":
        return <AttendanceComponent selectedSchedule={selectedSchedule} selectedQuarter={selectedQuarter} />;
      case "encode-records":
        return <QuarterlyEncodingComponent selectedSchedule={selectedSchedule} selectedQuarter={selectedQuarter} />;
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
        {/* Quarter Update Notification */}
        {quarterUpdateMessage && (
          <Alert className="mx-4 lg:mx-6 mt-2">
            <Bell className="h-4 w-4" />
            <AlertDescription>{quarterUpdateMessage}</AlertDescription>
          </Alert>
        )}

        {/* Quarter Selector - Show only for relevant views */}
        {["select-class-subject", "daily-attendance", "encode-records"].includes(activeView) && (
          <div className="px-4 lg:px-6 py-2 border-b bg-muted/50">
            <div className="flex items-center gap-4">
              {/* Active Quarter Display */}
              {activeQuarterData && (
                <div className="flex items-center gap-2">
                  <span className="text-sm font-medium">School Year:</span>
                  <Badge variant="secondary" className="text-xs">
                    {activeQuarterData.schoolYear}
                  </Badge>
                  <span className="text-sm font-medium">Quarter:</span>
                  <Badge variant="default" className="text-xs">
                    {activeQuarterData.activeQuarter} (Active)
                  </Badge>
                  {activeQuarter?.customMonths && activeQuarter.customMonths.length > 0 && (
                    <>
                      <span className="text-sm font-medium">Months:</span>
                      <Badge variant="outline" className="text-xs">
                        {activeQuarter.customMonths.map((m: number) => new Date(2024, m-1, 1).toLocaleString('default', { month: 'short' })).join(', ')}
                      </Badge>
                    </>
                  )}
                </div>
              )}

              {/* Quarter Selector */}
              <div className="flex items-center gap-2">
                <span className="text-sm font-medium">Select Quarter:</span>
                <Select value={selectedQuarter} onValueChange={(value) => setSelectedQuarter(value as Quarter)}>
                  <SelectTrigger className="w-[120px]">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value={Quarter.Q1}>1st Quarter</SelectItem>
                    <SelectItem value={Quarter.Q2}>2nd Quarter</SelectItem>
                    <SelectItem value={Quarter.Q3}>3rd Quarter</SelectItem>
                    <SelectItem value={Quarter.Q4}>4th Quarter</SelectItem>
                  </SelectContent>
                </Select>
                <Badge variant="outline" className="text-xs">
                  {selectedQuarter === Quarter.Q1 ? "Jan-Mar" :
                   selectedQuarter === Quarter.Q2 ? "Apr-Jun" :
                   selectedQuarter === Quarter.Q3 ? "Jul-Sep" : "Oct-Dec"}
                </Badge>
              </div>
            </div>
          </div>
        )}
        <div className="flex flex-1 flex-col">{renderContent()}</div>
      </SidebarInset>
    </SidebarProvider>
  );
}
