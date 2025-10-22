"use client";

import { Suspense } from "react";
import StudentDashboard from "@/components/dashboard/pages/StudentDashboard";
import { withRole } from "@/contexts/auth.context";
import { Role } from "@/types/auth";

// Simple loading component for Suspense fallback
function LoadingDashboard() {
  return <div>Loading dashboard...</div>;
}

const ProtectedStudentDashboard = withRole(
  function Dashboard() {
    return (
      <div className="w-full">
        <Suspense fallback={<LoadingDashboard />}>
          <StudentDashboard />
        </Suspense>
      </div>
    );
  },
  [Role.STUDENT]
);

export default ProtectedStudentDashboard;
