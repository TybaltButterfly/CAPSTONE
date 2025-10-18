"use client";

import {
  DataManagementTable,
  TableColumn,
  FormField,
  FilterOption,
  BaseItem,
} from "../DataManagementTable";
import { Clock } from "lucide-react";
import { useState, useEffect } from "react";
import { schedulesService } from "@/services/schedules.service";
import { usersService } from "@/services/users.service";
import { subjectsService } from "@/services/subjects.service";
import { sectionsService } from "@/services/sections.service";
import { Profile, Subject, Section, CreateScheduleRequest, CreateScheduleByIdRequest, UpdateScheduleByIdRequest, ApiPaginatedResponse } from "@/types/api";
import { DeleteConfirmationDialog } from "../DeleteConfirmationDialog";

// Teacher Load interface (using string ID to match API UUIDs)
interface TeacherLoad {
  id: string;
  teacherName: string;
  subjectName: string;
  sectionName: string;
  days: string;
  startTime: string;
  endTime: string;
  teacherId?: string;
  subjectId?: string;
  sectionId?: string;
}

// Define table columns
const columns: TableColumn[] = [
  {
    key: "teacherName",
    label: "Teacher Name",
    searchable: true,
  },
  {
    key: "subjectName",
    label: "Subject",
    searchable: true,
    render: (value: unknown) => (
      <span className="inline-flex items-center rounded-md bg-blue-50 px-2 py-1 text-xs font-medium text-blue-700 ring-1 ring-inset ring-blue-700/10">
        {value as string}
      </span>
    ),
  },
  {
    key: "sectionName",
    label: "Section",
    searchable: true,
    render: (value: unknown) => (
      <span className="inline-flex items-center rounded-md bg-gray-50 px-2 py-1 text-xs font-medium text-gray-600 ring-1 ring-inset ring-gray-500/10">
        {value as string}
      </span>
    ),
  },
  {
    key: "days",
    label: "Days",
    searchable: true,
    render: (value: unknown) => (
      <span className="inline-flex items-center rounded-md bg-green-50 px-2 py-1 text-xs font-medium text-green-700 ring-1 ring-inset ring-green-700/10">
        {value as string}
      </span>
    ),
  },
  {
    key: "schedule",
    label: "Schedule",
    render: (_: unknown, item: unknown) => {
      const teacherLoad = item as TeacherLoad;
      const formatTime = (time: string) => {
        const [hours, minutes] = time.split(":");
        const hour12 = parseInt(hours) % 12 || 12;
        const ampm = parseInt(hours) >= 12 ? "PM" : "AM";
        return `${hour12}:${minutes} ${ampm}`;
      };

      return (
        <div className="flex items-center gap-1 text-sm">
          <Clock className="h-3 w-3" />
          {formatTime(teacherLoad.startTime)} -{" "}
          {formatTime(teacherLoad.endTime)}
        </div>
      );
    },
  },
];

// Define form fields (will be populated with dynamic data)
const getFormFields = (
  teachers: { value: string; label: string }[],
  subjects: { value: string; label: string }[],
  sections: { value: string; label: string }[]
): FormField[] => [
  {
    key: "teacherId",
    label: "Teacher",
    type: "select",
    required: true,
    options: teachers,
  },
  {
    key: "subjectId",
    label: "Subject",
    type: "select",
    required: true,
    options: subjects,
  },
  {
    key: "sectionId",
    label: "Section",
    type: "select",
    required: true,
    options: sections,
  },
  {
    key: "days",
    label: "Days",
    type: "select",
    required: true,
    options: [
      { value: "MWF", label: "Monday, Wednesday, Friday" },
      { value: "TTH", label: "Tuesday, Thursday" },
      { value: "MW", label: "Monday, Wednesday" },
      { value: "TF", label: "Tuesday, Friday" },
      { value: "M", label: "Monday" },
      { value: "T", label: "Tuesday" },
      { value: "W", label: "Wednesday" },
      { value: "TH", label: "Thursday" },
      { value: "F", label: "Friday" },
      { value: "S", label: "Saturday" },
    ],
  },
  {
    key: "startTime",
    label: "Start Time",
    type: "time",
    required: true,
  },
  {
    key: "endTime",
    label: "End Time",
    type: "time",
    required: true,
  },
];

// Define filter options
const getFilterOptions = (
  teachers: { value: string; label: string }[],
  subjects: { value: string; label: string }[],
  sections: { value: string; label: string }[]
): FilterOption[] => [
  {
    key: "teacherId",
    label: "Teacher",
    options: teachers,
  },
  {
    key: "subjectId",
    label: "Subject",
    options: subjects,
  },
  {
    key: "sectionId",
    label: "Section",
    options: sections,
  },
  {
    key: "days",
    label: "Days",
    options: [
      { value: "MWF", label: "Monday, Wednesday, Friday" },
      { value: "TTH", label: "Tuesday, Thursday" },
      { value: "MW", label: "Monday, Wednesday" },
      { value: "TF", label: "Tuesday, Friday" },
      { value: "M", label: "Monday" },
      { value: "T", label: "Tuesday" },
      { value: "W", label: "Wednesday" },
      { value: "TH", label: "Thursday" },
      { value: "F", label: "Friday" },
      { value: "S", label: "Saturday" },
    ],
  },
];

export default function TeacherLoadsComponent() {
  const [teacherLoads, setTeacherLoads] = useState<TeacherLoad[]>([]);
  const [teachers, setTeachers] = useState<{ value: string; label: string }[]>([]);
  const [subjects, setSubjects] = useState<{ value: string; label: string }[]>([]);
  const [sections, setSections] = useState<{ value: string; label: string }[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [deleteDialogOpen, setDeleteDialogOpen] = useState(false);
  const [teacherLoadToDelete, setTeacherLoadToDelete] = useState<TeacherLoad | null>(null);

  // Helper function to convert time string to ISO 8601 datetime
  const convertTimeToDateTime = (timeString: string): string => {
    const today = new Date();
    const [hours, minutes] = timeString.split(':');

    // Create a new date object with today's date and the selected time
    // Use local timezone to avoid timezone conversion issues
    const dateTime = new Date(today.getFullYear(), today.getMonth(), today.getDate(),
                              parseInt(hours), parseInt(minutes), 0, 0);

    // Format as ISO string but preserve local time by not converting to UTC
    const year = dateTime.getFullYear();
    const month = String(dateTime.getMonth() + 1).padStart(2, '0');
    const day = String(dateTime.getDate()).padStart(2, '0');
    const hours24 = String(dateTime.getHours()).padStart(2, '0');
    const minutesStr = String(dateTime.getMinutes()).padStart(2, '0');
    const seconds = String(dateTime.getSeconds()).padStart(2, '0');

    return `${year}-${month}-${day}T${hours24}:${minutesStr}:${seconds}`;
  };

  // Load initial data
  useEffect(() => {
    loadInitialData();
    loadTeacherLoads();
  }, []);

  const loadInitialData = async () => {
    try {
      const [teachersResponse, subjectsData, sectionsData] = await Promise.all([
        usersService.getAllSystemUsers({ role: "TEACHER", size: 1000 }),
        subjectsService.getAllSubjects(),
        sectionsService.getAllSections(),
      ]);

      console.log("🔍 Debug - Teachers API Response:", teachersResponse);
      console.log("🔍 Debug - Number of system users:", teachersResponse.content?.length || 0);
      console.log("🔍 Debug - First user structure:", teachersResponse.content?.[0]);

      // Transform teachers data - access the content property with validation
      let teacherOptions: { value: string; label: string }[] = [];
      if (teachersResponse.content && Array.isArray(teachersResponse.content)) {
        teacherOptions = teachersResponse.content
          .filter((user: any) => user.role === "TEACHER" && user.profile)
          .map((user: any) => {
            const displayName = user.profile?.firstName && user.profile?.lastName
              ? `${user.profile.firstName} ${user.profile.lastName}`
              : user.email || "No Name";
            return {
              value: user.profile.id,
              label: displayName,
            };
          });
      } else {
        console.error("❌ Teachers API response does not have valid content array:", teachersResponse);
      }

      console.log("🔍 Debug - Filtered teacher options:", teacherOptions);

      // Transform subjects data with validation
      let subjectOptions: { value: string; label: string }[] = [];
      if (Array.isArray(subjectsData)) {
        subjectOptions = subjectsData.map((subject: Subject) => ({
          value: subject.id,
          label: `${subject.subjectCode} - ${subject.name}`,
        }));
      } else {
        console.error("❌ Subjects API response is not a valid array:", subjectsData);
      }

      // Transform sections data with validation
      let sectionOptions: { value: string; label: string }[] = [];
      if (Array.isArray(sectionsData)) {
        sectionOptions = sectionsData.map((section: Section) => ({
          value: section.id,
          label: `${section.name} (${section.gradeLevel})`,
        }));
      } else {
        console.error("❌ Sections API response is not a valid array:", sectionsData);
      }

      setTeachers(teacherOptions);
      setSubjects(subjectOptions);
      setSections(sectionOptions);
    } catch (err) {
      console.error("Failed to load initial data:", err);
    }
  };

  const loadTeacherLoads = async () => {
    try {
      setIsLoading(true);
      setError(null);

      const schedules = await schedulesService.getAllSchedules();

      // Transform schedules to teacher loads format
      const teacherLoads: TeacherLoad[] = schedules.map((schedule, index) => ({
        id: schedule.id, // Use the actual UUID from the API
        teacherName: `${schedule.teacher.firstName} ${schedule.teacher.lastName}`,
        subjectName: schedule.subject.name,
        sectionName: schedule.section.name,
        days: schedule.days,
        startTime: schedule.startTime.split('T')[1]?.substring(0, 5) || '00:00',
        endTime: schedule.endTime.split('T')[1]?.substring(0, 5) || '00:00',
        teacherId: schedule.teacher.id,
        subjectId: schedule.subject.id,
        sectionId: schedule.section.id,
      }));

      setTeacherLoads(teacherLoads);
    } catch (err) {
      const errorMessage =
        err instanceof Error ? err.message : "Failed to load teacher loads";
      setError(errorMessage);
      throw new Error(errorMessage);
    } finally {
      setIsLoading(false);
    }
  };

  const handleAddTeacherLoad = async (data: Record<string, unknown>) => {
    try {
      setError(null);

      const scheduleData: CreateScheduleByIdRequest = {
        teacherId: data.teacherId as string,
        subjectId: data.subjectId as string,
        sectionId: data.sectionId as string,
        days: data.days as string,
        startTime: convertTimeToDateTime(data.startTime as string),
        endTime: convertTimeToDateTime(data.endTime as string),
      };

      await schedulesService.createScheduleByIds(scheduleData);
      await loadTeacherLoads(); // Refresh the list
    } catch (err) {
      let errorMessage = "Failed to add teacher load";

      if (err instanceof Error) {
        // Handle network connectivity errors
        if (err.message.includes('fetch') || err.message.includes('network') || err.message.includes('connection')) {
          errorMessage = "Network error: Please check your internet connection and try again.";
        } else if (err.message.includes('timeout')) {
          errorMessage = "Request timed out: The server is taking too long to respond. Please try again.";
        } else if (err.message.includes('404')) {
          errorMessage = "Service not found: Please contact your administrator.";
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
      throw new Error(errorMessage);
    }
  };

  const handleEditTeacherLoad = async (id: number, data: Record<string, unknown>) => {
    try {
      setError(null);

      // Find the original schedule to get the correct UUID
      const originalSchedule = teacherLoads.find(load => load.id === id.toString());

      if (!originalSchedule) {
        throw new Error("Schedule not found. Please refresh the page and try again.");
      }

      const scheduleData: UpdateScheduleByIdRequest = {
        teacherId: data.teacherId as string,
        subjectId: data.subjectId as string,
        sectionId: data.sectionId as string,
        days: data.days as string,
        startTime: convertTimeToDateTime(data.startTime as string),
        endTime: convertTimeToDateTime(data.endTime as string),
      };

      await schedulesService.updateScheduleByIds(originalSchedule.id, scheduleData);
      await loadTeacherLoads(); // Refresh the list
    } catch (err) {
      let errorMessage = "Failed to update teacher load";

      if (err instanceof Error) {
        // Handle network connectivity errors
        if (err.message.includes('fetch') || err.message.includes('network') || err.message.includes('connection')) {
          errorMessage = "Network error: Please check your internet connection and try again.";
        } else if (err.message.includes('timeout')) {
          errorMessage = "Request timed out: The server is taking too long to respond. Please try again.";
        } else if (err.message.includes('404')) {
          errorMessage = "Schedule not found: The item may have been deleted by another user.";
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
      throw new Error(errorMessage);
    }
  };

  const handleDeleteTeacherLoad = (id: number) => {
    const teacherLoad = teacherLoads.find(load => load.id === id.toString());
    if (teacherLoad) {
      setTeacherLoadToDelete(teacherLoad);
      setDeleteDialogOpen(true);
    }
  };

  const handleConfirmDelete = async () => {
    if (!teacherLoadToDelete) return;

    try {
      setError(null);

      // First, delete from the server
      await schedulesService.deleteSchedule(teacherLoadToDelete.id);

      // Then refresh the list from the server to ensure consistency
      await loadTeacherLoads();

      console.log(`✅ Successfully deleted teacher load with ID: ${teacherLoadToDelete.id}`);
    } catch (err) {
      console.error(`❌ Failed to delete teacher load with ID: ${teacherLoadToDelete.id}`, err);

      let errorMessage = "Failed to delete teacher load";

      if (err instanceof Error) {
        // Handle network connectivity errors
        if (err.message.includes('fetch') || err.message.includes('network') || err.message.includes('connection')) {
          errorMessage = "Network error: Please check your internet connection and try again.";
        } else if (err.message.includes('timeout')) {
          errorMessage = "Request timed out: The server is taking too long to respond. Please try again.";
        } else if (err.message.includes('404')) {
          errorMessage = "Schedule not found: The item may have already been deleted.";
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
      throw new Error(errorMessage);
    } finally {
      setDeleteDialogOpen(false);
      setTeacherLoadToDelete(null);
    }
  };

  const handleCancelDelete = () => {
    setDeleteDialogOpen(false);
    setTeacherLoadToDelete(null);
  };

  if (isLoading) {
    return (
      <div className="flex items-center justify-center h-96">
        <div className="text-center">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600 mx-auto mb-4"></div>
          <p className="text-gray-600">Loading teacher loads...</p>
        </div>
      </div>
    );
  }

  if (error && teacherLoads.length === 0) {
    return (
      <div className="flex items-center justify-center h-96">
        <div className="text-center">
          <p className="text-red-600 mb-4">Error loading teacher loads</p>
          <p className="text-gray-600">{error}</p>
          <button
            onClick={() => loadTeacherLoads()}
            className="mt-4 px-4 py-2 bg-blue-500 text-white rounded hover:bg-blue-600">
            Retry
          </button>
        </div>
      </div>
    );
  }

  return (
    <>
      <DataManagementTable
        title="Teacher Loads"
        description="Manage teacher assignments, schedules, and workloads"
        data={teacherLoads as unknown as BaseItem[]}
        columns={columns}
        formFields={getFormFields(teachers, subjects, sections)}
        filterOptions={getFilterOptions(teachers, subjects, sections)}
        addButtonText="Add Teacher Load"
        searchPlaceholder="Search teacher loads..."
        addModalTitle="Add New Teacher Load"
        editModalTitle="Edit Teacher Load"
        addModalDescription="Assign a teacher to a subject and section with specific time schedule."
        editModalDescription="Update teacher assignment and schedule details."
        onAdd={handleAddTeacherLoad}
        onEdit={handleEditTeacherLoad}
        onDelete={handleDeleteTeacherLoad}
        actions={{
          edit: true,
          statusToggle: false,
          delete: true,
        }}
      />
      <DeleteConfirmationDialog
        isOpen={deleteDialogOpen}
        onClose={handleCancelDelete}
        onConfirm={handleConfirmDelete}
        title="Delete Teacher Load"
        description={`Are you sure you want to delete the teacher load for ${teacherLoadToDelete?.teacherName} - ${teacherLoadToDelete?.subjectName} in ${teacherLoadToDelete?.sectionName}? This action cannot be undone.`}
      />
    </>
  );
}
