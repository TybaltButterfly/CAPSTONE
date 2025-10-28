"use client";

import { useEffect } from "react";
import {
  Tabs,
  TabsList,
  TabsTrigger,
  TabsContent,
} from "@/components/ui/tabs";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui";
import { Loader2 } from "lucide-react";
import { useSettings } from "@/contexts/settings.context";
import { SchoolYearSetup } from "@/components/dashboard/settings/SchoolYearSetup";
import { SchoolProfileSetup } from "@/components/dashboard/settings/SchoolProfileSetup";
import { SecuritySetup } from "@/components/dashboard/settings/SecuritySetup";
import { NotificationTemplatesSetup } from "@/components/dashboard/settings/NotificationTemplatesSetup";
import { DataBackupSetup } from "@/components/dashboard/settings/DataBackupSetup";
import { useAuth } from "@/contexts/auth.context";

export function SettingsComponent() {
  const { user } = useAuth();
  const { loading, error, refreshSettings } = useSettings();

  useEffect(() => {
    // Check if user has admin privileges
    if (user?.role !== "ADMIN") {
      // Redirect or show error message
      console.error("Unauthorized access to settings");
    }
  }, [user]);

  if (loading) {
    return (
      <div className="flex items-center justify-center h-full">
        <Loader2 className="w-8 h-8 animate-spin" />
      </div>
    );
  }

  if (error) {
    return (
      <Alert variant="destructive">
        <AlertTitle>Error</AlertTitle>
        <AlertDescription>{error}</AlertDescription>
      </Alert>
    );
  }

  return (
    <>
      <div className="h-6" />
      <div className="flex flex-1 flex-col gap-4 p-4 pt-0">
        <div className="bg-card text-card-foreground rounded-xl border shadow-sm">
          <div className="p-6">
            <div className="space-y-1.5">
              <h2 className="text-2xl font-semibold leading-none tracking-tight">
                System Settings
              </h2>
              <p className="text-sm text-muted-foreground">Configure and maintain core aspects of the academic system. Select a tab to manage settings.</p>
            </div>
          </div>
          <div className="p-6 pt-0">
            <Tabs defaultValue="school-year" className="w-full">
              <TabsList>
                <TabsTrigger value="school-year">School Year Setup</TabsTrigger>
                <TabsTrigger value="school-profile">School Profile & Branding</TabsTrigger>
                <TabsTrigger value="security">Security</TabsTrigger>
                <TabsTrigger value="notifications">Notification Templates</TabsTrigger>
                <TabsTrigger value="backup">Data Backup & Retention</TabsTrigger>
              </TabsList>
              <TabsContent value="school-year">
                <SchoolYearSetup />
              </TabsContent>
              <TabsContent value="school-profile">
                <SchoolProfileSetup />
              </TabsContent>
              <TabsContent value="security">
                <SecuritySetup />
              </TabsContent>
              <TabsContent value="notifications">
                <NotificationTemplatesSetup />
              </TabsContent>
              <TabsContent value="backup">
                <DataBackupSetup />
              </TabsContent>
            </Tabs>
          </div>
        </div>
      </div>
    </>
  );
}
