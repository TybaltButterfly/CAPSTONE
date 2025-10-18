"use client";

import React, { useState, useEffect } from "react";
import {
  DataManagementTable,
  TableColumn,
  FormField,
  FilterOption,
  BaseItem,
} from "../DataManagementTable";
import { usersService } from "@/services/users.service";
import { sectionsService } from "@/services/sections.service";
import { enrollmentService } from "@/services/enrollment.service";
import { Profile, Section } from "@/types/api";
import { Role } from "@/types/auth";
import { Gender } from "@/types/api";
import { TableLoading } from "@/components/utils";
import { profilesService } from "@/services/profiles.service";
import { DeleteConfirmationDialog } from "../DeleteConfirmationDialog";
import { AdviserDeleteConfirmationDialog } from "../AdviserDeleteConfirmationDialog";
import { useAuth } from "@/contexts/auth.context";

// Action types for user management
type UserAction = 'changeEmail' | 'resetPassword' | 'resetOtp' | 'search';

// User interface extending BaseItem - Simple setup as originally specified
interface User extends BaseItem {
  name: string;
  email: string;
  role: string;
  uuid?: string; // User UUID for API calls
  profileId?: string; // Profile UUID for reference
}

// Roles used in forms - Must match backend RoleEnum.kt order
const roles = ["ADMIN", "TEACHER", "STUDENT"];

// Table columns configuration
const userColumns: TableColumn[] = [
  { key: "name", label: "Name", searchable: true },
  { key: "email", label: "Email", searchable: true },
  { key: "role", label: "Role" },
  { key: "status", label: "Status" },
];

// Form fields configuration - Simple 3-field setup as originally specified
const userFormFields: FormField[] = [
  {
    key: "email",
    label: "Email",
    type: "email",
    required: true,
  },
  {
    key: "role",
    label: "Role",
    type: "select",
    required: true,
    options: roles,
  },
  {
    key: "gradeLevel",
    label: "Grade Level",
    type: "select",
    required: true,
    options: ["7", "8", "9", "10", "11", "12"],
    dependsOn: "role",
    dependsOnValue: "STUDENT",
  },
  {
    key: "section",
    label: "Section",
    type: "select",
    required: true,
    options: [], // Will be populated dynamically
    dependsOn: "role",
    dependsOnValue: "STUDENT",
  },
];

// Filter options configuration
const userFilterOptions: FilterOption[] = [
  { key: "role", label: "Roles", options: roles },
  { key: "grade", label: "Grade", options: ["7", "8", "9", "10", "11", "12"] },
  { key: "section", label: "Section", options: ["A", "B", "C", "D", "E", "F", "G", "H"] },
];

// Badge color function
const getUserBadgeColor = (key: string, value: unknown) => {
  if (key === "role") {
    switch (value) {
      case "ADMIN":
        return "bg-red-100 text-red-800";
      case "TEACHER":
        return "bg-blue-100 text-blue-800";
      case "STUDENT":
        return "bg-gray-100 text-gray-800";
      default:
        return "bg-gray-100 text-gray-800";
    }
  }
  if (key === "status") {
    switch (value) {
      case "active":
        return "bg-green-100 text-green-800";
      case "pending_profile":
        return "bg-yellow-100 text-yellow-800";
      case "inactive":
        return "bg-red-100 text-red-800";
      default:
        return "bg-gray-100 text-gray-800";
    }
  }
  return "bg-gray-100 text-gray-800";
};

export function ManageUsersComponent() {
  const { authState } = useAuth();
  const [users, setUsers] = useState<User[]>([]);
  const [sections, setSections] = useState<Section[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [currentAction, setCurrentAction] = useState<UserAction | null>(null);
  const [selectedUser, setSelectedUser] = useState<User | null>(null);
  const [deleteDialogOpen, setDeleteDialogOpen] = useState(false);
  const [adviserDeleteDialogOpen, setAdviserDeleteDialogOpen] = useState(false);
  const [userToDelete, setUserToDelete] = useState<User | null>(null);
  const [isDeleting, setIsDeleting] = useState(false);



  // Load users and sections on component mount
  useEffect(() => {
    loadUsers();
    loadSections();
  }, []);

  const loadSections = async () => {
    try {
      console.log("🔄 Loading sections for student enrollment...");
      const sectionsData = await sectionsService.getAllSections();
      setSections(sectionsData);
      console.log("✅ Sections loaded:", sectionsData.length);
    } catch (err) {
      console.error("❌ Failed to load sections:", err);
      // Don't set error state for sections loading failure as it's not critical
    }
  };

  // Listen for profile updates and auto-refresh users list
  useEffect(() => {
    const handleProfileUpdate = (event: CustomEvent) => {
      console.log("📊 Profile updated event received:", event.detail);
      // Auto-refresh users list when any profile is updated
      loadUsers(true); // Pass true to skip loading state for smoother UX
    };

    // Add event listener for profile updates
    window.addEventListener(
      "profileUpdated",
      handleProfileUpdate as EventListener
    );

    // Cleanup event listener on component unmount
    return () => {
      window.removeEventListener(
        "profileUpdated",
        handleProfileUpdate as EventListener
      );
    };
  }, []);

  const loadUsers = async (skipLoadingState = false) => {
    try {
      if (!skipLoadingState) {
        setLoading(true);
      }
      setError(null);

      console.log("🔄 Loading users from /api/users...");

      // Use the users endpoint which returns system users with profile data
      const response = await usersService.getAllSystemUsers({ size: 1000 });
      console.log(
        "📊 Raw API Response from /api/users:",
        JSON.stringify(response, null, 2)
      );

      // Check if response has the expected structure
      if (!response || !response.content || !Array.isArray(response.content)) {
        console.error("❌ Invalid response structure:", response);
        throw new Error("Invalid response structure from API");
      }

      console.log("📊 Number of users found:", response.content.length);

      // Transform system users to UI format - users with nested profile data
      const transformedUsers: User[] = response.content.map(
        (user: any, index: number) => {
          const hasCompleteProfile = user.profile?.firstName && user.profile?.lastName;
          const displayName = hasCompleteProfile
            ? `${user.profile?.firstName} ${user.profile?.lastName}`
            : user.email || "No Name";

          console.log(`📊 Processing user:`, {
            userId: user.id,
            userEmail: user.email,
            userRole: user.role,
            profileId: user.profile?.id,
            hasCompleteProfile: hasCompleteProfile,
            displayName: displayName,
            assignedTableId: index + 1,
          });

          return {
            id: index + 1, // Use sequential IDs starting from 1
            uuid: user.id, // User UUID for API calls
            profileId: user.profile?.id, // Keep profile ID for reference
            name: displayName,
            email: user.email || "",
            role: user.role || "",
            status: user.isActive ? "active" : "inactive",
          };
        }
      );

      console.log("📊 Final transformed users:", transformedUsers);
      console.log("📊 Total users in table:", transformedUsers.length);

      setUsers(transformedUsers);
    } catch (err) {
      console.error("❌ Failed to load users - full error:", err);
      const errorMessage =
        err instanceof Error ? err.message : "Failed to load users";
      setError(errorMessage);
      console.error("Failed to load users:", err);
    } finally {
      setLoading(false);
    }
  };

  const handleAddUser = async (user: Omit<User, "id">) => {
    try {
      setError(null);
      setSuccess(null);

      console.log("👤 Creating new user:", user);

      // Validate authentication before attempting user creation
      if (!authState.isAuthenticated) {
        const authError = "You must be logged in to create users. Please log in and try again.";
        setError(authError);
        throw new Error(authError);
      }

      // Create user account only with default password
      const newUser = await usersService.createUser({
        email: user.email as string,
        password: "admin123", // Default password as specified
        role: user.role as Role,
      });

      console.log("✅ User account created successfully:", newUser);

      // If the user is a student, enroll them in the specified section
      if (user.role === "STUDENT" && user.section) {
        console.log("📚 Enrolling student in section:", {
          studentId: newUser,
          sectionId: user.section,
        });

        try {
          await enrollmentService.assignStudentToSection({
            studentId: newUser,
            sectionId: user.section as string,
          });
          console.log("✅ Student enrolled successfully");
        } catch (enrollmentErr) {
          console.error("❌ Failed to enroll student:", enrollmentErr);
          // Don't throw here - user account was created successfully
          setError("User created but enrollment failed. Please enroll manually.");
        }
      }

      console.log(
        "ℹ️ Note: Profile will be created when user logs in for the first time"
      );

      // Set success message
      setSuccess(`User ${user.email} has been successfully added to the system.`);

      // Reload users to get the updated list
      console.log("🔄 Reloading users list after creation...");
      await loadUsers();
    } catch (err) {
      const errorMessage =
        err instanceof Error ? err.message : "Failed to add user";
      setError(errorMessage);
      console.error("❌ Failed to add user:", err);
      throw new Error(errorMessage);
    }
  };

  const handleEditUser = async (id: number, userData: Partial<User>) => {
    try {
      setError(null);

      const user = users.find((u) => u.id === id);
      if (!user) {
        throw new Error("User not found");
      }

      console.log("👤 Found user for editing:", {
        tableId: user.id,
        userUuid: user.uuid,
        profileId: user.profileId,
        userName: user.name,
        userEmail: user.email,
      });

      // Extract first and last name from the full name
      const nameParts = userData.name
        ? userData.name.split(" ")
        : user.name.split(" ");
      const firstName = nameParts[0] || "";
      const lastName = nameParts.slice(1).join(" ") || "";

      console.log("📝 Preparing user update data:", {
        userUuid: user.uuid, // This is sent as query param to PUT /api/users
        profileId: user.profileId, // Profile ID for reference
        firstName,
        lastName,
        userData,
      });

      if (!user.uuid) {
        throw new Error("User UUID is required for editing");
      }

      // Update user profile - use user UUID for PUT /api/users
      const updateResult = await usersService.updateUser(
        user.uuid,
        {
          firstName: firstName,
          middleName: "",
          lastName: lastName,
          gender: Gender.OTHER,
          birthDate: new Date().toISOString().split("T")[0],
          contactNumber: "",
          address: "",
        }
      );

      console.log("✅ User update result:", updateResult);

      // If backend returns updated user data, we could use it here
      if (updateResult.updatedUser) {
        console.log(
          "📊 Backend returned updated user data:",
          updateResult.updatedUser
        );
      }

      console.log("✅ User updated successfully:", id, userData);

      // Reload users to get the updated list
      console.log("🔄 Reloading users after update...");
      await loadUsers();
      console.log("✅ Users reloaded successfully after update");

      // Verify the update by checking the reloaded data
      const updatedUser = users.find((u) => u.id === id);
      if (updatedUser) {
        console.log("👤 Updated user data after reload:", {
          tableId: updatedUser.id,
          userUuid: updatedUser.uuid,
          profileId: updatedUser.profileId,
          name: updatedUser.name,
          email: updatedUser.email,
          role: updatedUser.role,
        });
      } else {
        console.log("❌ Updated user not found in reloaded data!");
      }
    } catch (err) {
      const errorMessage =
        err instanceof Error ? err.message : "Failed to edit user";
      setError(errorMessage);
      console.error("Failed to edit user:", err);
      throw new Error(errorMessage);
    }
  };

  const handleDeleteUser = async (id: number) => {
    const user = users.find((u) => u.id === id);
    if (!user) return;

    // Check if user is an adviser
    const adviserSections = sections.filter(section => section.adviser?.id === user.profileId);
    if (adviserSections.length > 0) {
      setUserToDelete(user);
      setAdviserDeleteDialogOpen(true);
    } else {
      setUserToDelete(user);
      setDeleteDialogOpen(true);
    }
  };

  const handleConfirmDelete = async () => {
    if (!userToDelete) return;

    setIsDeleting(true);
    try {
      setError(null);

      console.log("🗑️ Deleting user:", {
        tableId: userToDelete.id,
        userUuid: userToDelete.uuid,
        profileId: userToDelete.profileId,
        userName: userToDelete.name,
        userEmail: userToDelete.email,
      });

      if (!userToDelete.uuid) {
        throw new Error("User UUID is required for deletion");
      }
      await usersService.deleteUser(userToDelete.uuid);

      console.log("User deleted successfully:", userToDelete.id);

      // Set success message
      setSuccess("User deleted successfully. All associated records have been preserved.");

      // Refresh the users list
      await loadUsers();

      // Close the dialog
      setDeleteDialogOpen(false);
      setAdviserDeleteDialogOpen(false);
      setUserToDelete(null);
    } catch (err) {
      console.error("Failed to delete user:", err);
      let errorMessage = "Failed to delete user";

      if (err instanceof Error) {
        // Handle network connectivity errors
        if (err.message.includes('fetch') || err.message.includes('network') || err.message.includes('connection')) {
          errorMessage = "Network error: Please check your internet connection and try again.";
        } else if (err.message.includes('timeout')) {
          errorMessage = "Request timed out: The server is taking too long to respond. Please try again.";
        } else if (err.message.includes('404')) {
          errorMessage = "User not found: The item may have already been deleted.";
        } else if (err.message.includes('500')) {
          errorMessage = "Server error: Please try again later or contact your administrator.";
        } else if (err.message.includes('401') || err.message.includes('403')) {
          errorMessage = "Authentication error: Please refresh the page and log in again.";
        } else {
          // Use the specific error message from the API
          errorMessage = err.message;
        }
      }

      setError(errorMessage);
    } finally {
      setIsDeleting(false);
    }
  };

  const handleCancelDelete = () => {
    setDeleteDialogOpen(false);
    setAdviserDeleteDialogOpen(false);
    setUserToDelete(null);
  };

  const handleToggleUserStatus = async (id: number) => {
    try {
      setError(null);

      const user = users.find((u) => u.id === id);
      if (!user) {
        throw new Error("User not found");
      }

      console.log("🔄 Toggling user status:", {
        tableId: user.id,
        userUuid: user.uuid,
        profileId: user.profileId,
        userName: user.name,
        userEmail: user.email,
      });

      if (!user.uuid) {
        throw new Error("User UUID is required for status toggle");
      }
      await usersService.toggleUserStatus(user.uuid);

      console.log("✅ User status toggled successfully:", id);

      // Reload users to get the updated list
      console.log("🔄 Reloading users after status toggle...");
      await loadUsers();
      console.log("✅ Users reloaded successfully after status toggle");
    } catch (err) {
      const errorMessage =
        err instanceof Error ? err.message : "Failed to toggle user status";
      setError(errorMessage);
      console.error("Failed to toggle user status:", err);
      // Don't throw here since this feature might not be implemented in backend yet
    }
  };

  const handleChangeEmail = async (id: number) => {
    try {
      setError(null);
      const user = users.find((u) => u.id === id);
      if (!user) return;

      // For now, just show a placeholder - in a real implementation, you'd open a modal for email/OTP input
      console.log("📧 Change email requested for user:", user.email);
      alert(`Change email functionality for ${user.email} - This would open a modal for new email and OTP verification`);
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : "Failed to change email";
      setError(errorMessage);
      console.error("Failed to change email:", err);
    }
  };

  const handleResetPassword = async (id: number) => {
    try {
      setError(null);
      const user = users.find((u) => u.id === id);
      if (!user) return;

      console.log("🔗 Sending password reset link to:", user.email);
      await usersService.sendPasswordResetLink(user.email);
      console.log("✅ Password reset link sent");
      alert(`Password reset link sent to ${user.email}`);
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : "Failed to send password reset link";
      setError(errorMessage);
      console.error("Failed to send password reset link:", err);
    }
  };

  const handleResetOtp = async (id: number) => {
    try {
      setError(null);
      const user = users.find((u) => u.id === id);
      if (!user) return;

      console.log("🔄 Resetting OTP for user:", user.email);
      await usersService.resetOtp();
      console.log("✅ OTP reset successfully");
      alert(`OTP/2FA reset for ${user.email}`);
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : "Failed to reset OTP";
      setError(errorMessage);
      console.error("Failed to reset OTP:", err);
    }
  };

  // Show loading state
  if (loading) {
    return <TableLoading text="Loading users..." />;
  }

  // Show error state
  if (error && users.length === 0) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[400px] space-y-4">
        <div className="text-red-600 text-lg font-semibold">
          Failed to load users
        </div>
        <div className="text-gray-600">{error}</div>
        <button
          onClick={() => loadUsers()}
          className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700">
          Retry
        </button>
      </div>
    );
  }

  return (
    <>
      {success && (
        <div className="mb-4 p-4 bg-green-50 border border-green-200 rounded-md">
          <div className="text-green-800 font-medium">Success</div>
          <div className="text-green-600 text-sm">{success}</div>
        </div>
      )}

      {error && (
        <div className="mb-4 p-4 bg-red-50 border border-red-200 rounded-md">
          <div className="text-red-800 font-medium">Error</div>
          <div className="text-red-600 text-sm">{error}</div>
        </div>
      )}

      <DataManagementTable
        title="Manage Users"
        description="Add, edit, and manage system users including students, teachers, and admins."
        data={users}
        columns={userColumns}
        formFields={userFormFields}
        filterOptions={userFilterOptions}
        onAdd={handleAddUser}
        onEdit={handleEditUser}
        onDelete={handleDeleteUser}
        onStatusToggle={handleToggleUserStatus}
        onChangeEmail={handleChangeEmail}
        onResetPassword={handleResetPassword}
        onResetOtp={handleResetOtp}
        onRefresh={() => loadUsers()}
        searchPlaceholder="Search users..."
        addButtonText="Add User"
        editModalTitle="Edit User"
        addModalTitle="Add New User"
        editModalDescription="Update the user details below."
        addModalDescription="Fill in the details to create a new user account."
        getBadgeColor={getUserBadgeColor}
        actions={{
          edit: false,
          statusToggle: true,
          delete: true,
          changeEmail: true,
          resetPassword: true,
          resetOtp: true,
        }}
      />

      <DeleteConfirmationDialog
        isOpen={deleteDialogOpen}
        onClose={handleCancelDelete}
        onConfirm={handleConfirmDelete}
        title="Delete User"
        description="Are you sure you want to delete this user? This action cannot be undone."
        itemName={userToDelete?.name}
        isLoading={isDeleting}
      />

      <AdviserDeleteConfirmationDialog
        isOpen={adviserDeleteDialogOpen}
        onClose={handleCancelDelete}
        onConfirm={handleConfirmDelete}
        adviserName={userToDelete?.name || ""}
        sectionNames={sections.filter(section => section.adviser?.id === userToDelete?.profileId).map(section => `${section.gradeLevel}-${section.name}`)}
        isLoading={isDeleting}
      />

    </>
  );
}
