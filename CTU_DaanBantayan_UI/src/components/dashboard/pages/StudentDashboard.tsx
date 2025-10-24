"use client";

import { useState } from "react";
import { AppSidebar, NavigationItem } from "@/components/dashboard/app-sidebar";
import { SiteHeader } from "@/components/dashboard/site-header";
import { SidebarInset, SidebarProvider } from "@/components/ui/sidebar";
import { DashboardHomeComponent } from "@/components/dashboard/pages/DashboardHomeComponent";
import MaintainancePage from "@/components/MaintainancePage";
import { useAuth } from "@/contexts/auth.context";

export default function StudentDashboard() {
  const [activeView, setActiveView] = useState<NavigationItem>("dashboard");
  const { user } = useAuth();

  const handleNavigation = (item: NavigationItem) => {
    setActiveView(item);
  };

  const renderContent = () => {
    switch (activeView) {
      case "dashboard":
        return <DashboardHomeComponent />;
      case "view-records":
        return <MaintainancePage />;
      case "respond-feedback":
        return <MaintainancePage />;
      case "acknowledgements":
        return <MaintainancePage />;
      case "profile":
        return <MaintainancePage />;
      case "request-corrections":
        return <MaintainancePage />;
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
      />
      <SidebarInset>
        <SiteHeader activeItem={activeView} />
        <div className="flex flex-1 flex-col">{renderContent()}</div>
      </SidebarInset>
    </SidebarProvider>
  );
}
