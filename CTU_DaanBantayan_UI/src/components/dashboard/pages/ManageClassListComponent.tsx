"use client";

import React, { useState, useEffect } from "react";
import {
  DataManagementTable,
  TableColumn,
  FormField,
  FilterOption,
  BaseItem,
} from "../DataManagementTable";
import { enrollmentService, EnrolledStudentResponse, UnassignedStudentResponse, StudentWithEnrollmentResponse } from "@/services/enrollment.service";
import { sectionsService } from "@/services/sections.service";
import { TableLoading } from "@/components/utils";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";

// Action types for enrollment management
type EnrollmentAction = 'assignStudent' | 'moveStudent' | 'markInactive' | 'viewParentContacts';

// Student interface extending BaseItem
interface Student extends BaseItem {
  studentId: string;
  studentName: string;
  email: string;
  gradeLevel: string;
  currentSectionId?: string;
  currentSectionName?: string;
  parentName: string;
  parentContact: string;
  enrolledAt?: string;
  schoolYear?: string;
  semester?: string;
}

// Table columns configuration
const enrolledStudentColumns: TableColumn[] = [
  { key: "studentName", label: "Student Name", searchable: true },
  { key: "email", label: "Email", searchable: true },
  { key: "gradeLevel", label: "Grade Level" },
  { key: "parentName", label: "Parent/Guardian", searchable: true },
  { key: "parentContact", label: "Contact" },
  { key: "enrolledAt", label: "Enrolled Date" },
];

const unassignedStudentColumns: TableColumn[] = [
  { key: "studentName", label: "Student Name", searchable: true },
  { key: "email", label: "Email", searchable: true },
  { key: "gradeLevel", label: "Grade Level" },
  { key: "parentName", label: "Parent/Guardian", searchable: true },
  { key: "parentContact", label: "Contact" },
];

// Filter options configuration
const studentFilterOptions: FilterOption[] = [
  { key: "gradeLevel", label: "Grade Level", options: ["7", "8", "9", "10", "11", "12"] },
  { key: "section", label: "Section", options: ["A", "B", "C", "D", "E", "F", "G", "H"] },
];

// Badge color function
const getStudentBadgeColor = (key: string, value: unknown) => {
  if (key === "gradeLevel") {
    const gradeNum = parseInt(value as string);
    if (gradeNum <= 8) {
      return "bg-blue-100 text-blue-800";
    } else if (gradeNum <= 10) {
      return "bg-green-100 text-green-800";
    } else {
      return "bg-purple-100 text-purple-800";
    }
  }
  return "bg-gray-100 text-gray-800";
};

interface ManageClassListComponentProps {
  preSelectedSectionId?: string;
}

export function ManageClassListComponent({ preSelectedSectionId }: ManageClassListComponentProps) {
  const [activeTab, setActiveTab] = useState<'enrolled' | 'unassigned' | 'all'>('enrolled');
  const [enrolledStudents, setEnrolledStudents] = useState<Student[]>([]);
  const [unassignedStudents, setUnassignedStudents] = useState<Student[]>([]);
  const [allStudents, setAllStudents] = useState<Student[]>([]);
  const [sections, setSections] = useState<Array<{ id: string; name: string; gradeLevel: string; studentCount?: number }>>([]);
  const [selectedSection, setSelectedSection] = useState<string>(preSelectedSectionId || '');
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [sectionsLoading, setSectionsLoading] = useState(false);

  // Modal states
  const [assignModalOpen, setAssignModalOpen] = useState(false);
  const [moveModalOpen, setMoveModalOpen] = useState(false);
  const [selectedStudent, setSelectedStudent] = useState<Student | null>(null);
  const [targetSection, setTargetSection] = useState<string>('');

  // Load data on component mount
  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      setIsLoading(true);
      setError(null);

      // Load sections with student counts
      await loadSectionsWithCounts();

      // Load students based on active tab
      if (activeTab === 'enrolled' && selectedSection) {
        const enrolledResponse = await enrollmentService.getEnrolledStudents(selectedSection);
        setEnrolledStudents(enrolledResponse.map(mapEnrolledStudentResponse));
      } else if (activeTab === 'unassigned') {
        const unassignedResponse = await enrollmentService.getUnassignedStudents();
        setUnassignedStudents(unassignedResponse.map(mapUnassignedStudentResponse));
      } else if (activeTab === 'all') {
        const allResponse = await enrollmentService.getAllStudentsWithEnrollmentStatus();
        setAllStudents(allResponse.map(mapStudentWithEnrollmentResponse));
      }
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : "Failed to load data";
      setError(errorMessage);
      console.error("Failed to load enrollment data:", err);
    } finally {
      setIsLoading(false);
    }
  };

  const loadSectionsWithCounts = async () => {
    try {
      setSectionsLoading(true);
      const sectionsResponse = await sectionsService.getAllSections();
      const sectionsArray = Array.isArray(sectionsResponse) ? sectionsResponse : [];

      // Load student counts for each section
      const sectionsWithCounts = await Promise.all(
        sectionsArray.map(async (section) => {
          try {
            const enrolledStudents = await enrollmentService.getEnrolledStudents(section.id);
            return {
              id: section.id,
              name: section.name,
              gradeLevel: section.gradeLevel,
              studentCount: enrolledStudents.length
            };
          } catch (err) {
            console.warn(`Failed to load count for section ${section.id}:`, err);
            return {
              id: section.id,
              name: section.name,
              gradeLevel: section.gradeLevel,
              studentCount: 0
            };
          }
        })
      );

      setSections(sectionsWithCounts);
    } catch (err) {
      console.error("Failed to load sections:", err);
      // Don't set error state for sections loading failure as it's not critical
    } finally {
      setSectionsLoading(false);
    }
  };

  const mapEnrolledStudentResponse = (response: EnrolledStudentResponse): Student => ({
    id: parseInt(response.enrollmentId),
    studentId: response.studentId,
    studentName: response.studentName,
    email: response.email,
    gradeLevel: response.gradeLevel,
    currentSectionName: response.sectionName,
    parentName: response.parentName,
    parentContact: response.parentContact,
    enrolledAt: response.enrolledAt,
    schoolYear: response.schoolYear,
    semester: response.semester,
  });

  const mapUnassignedStudentResponse = (response: UnassignedStudentResponse): Student => ({
    id: parseInt(response.studentId),
    studentId: response.studentId,
    studentName: response.studentName,
    email: response.email,
    gradeLevel: response.gradeLevel,
    parentName: response.parentName,
    parentContact: response.parentContact,
  });

  const mapStudentWithEnrollmentResponse = (response: StudentWithEnrollmentResponse): Student => ({
    id: parseInt(response.studentId),
    studentId: response.studentId,
    studentName: response.studentName,
    email: response.email,
    gradeLevel: response.gradeLevel,
    currentSectionId: response.currentSectionId || undefined,
    currentSectionName: response.currentSectionName || undefined,
    parentName: response.parentName,
    parentContact: response.parentContact,
  });

  const handleAssignStudent = async (student: Student) => {
    if (!targetSection) return;

    try {
      await enrollmentService.assignStudentToSection({
        studentId: student.studentId,
        sectionId: targetSection,
      });
      alert(`Student ${student.studentName} has been assigned to the section successfully.`);
      setAssignModalOpen(false);
      setSelectedStudent(null);
      setTargetSection('');
      loadData();
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : "Failed to assign student";
      setError(errorMessage);
      console.error("Failed to assign student:", err);
    }
  };

  const handleMoveStudent = async (student: Student) => {
    if (!targetSection) return;

    try {
      await enrollmentService.moveStudentToSection({
        studentId: student.studentId,
        newSectionId: targetSection,
      });
      alert(`Student ${student.studentName} has been moved to the new section successfully.`);
      setMoveModalOpen(false);
      setSelectedStudent(null);
      setTargetSection('');
      loadData();
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : "Failed to move student";
      setError(errorMessage);
      console.error("Failed to move student:", err);
    }
  };

  const handleMarkInactive = async (student: Student) => {
    if (!confirm(`Are you sure you want to mark ${student.studentName} as inactive (graduated/transferred)?`)) {
      return;
    }

    try {
      await enrollmentService.markStudentInactive(student.studentId);
      alert(`Student ${student.studentName} has been marked as inactive.`);
      loadData();
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : "Failed to mark student inactive";
      setError(errorMessage);
      console.error("Failed to mark student inactive:", err);
    }
  };

  const handleViewParentContacts = (student: Student) => {
    alert(`Parent/Guardian: ${student.parentName}\nContact: ${student.parentContact}`);
  };

  const getCurrentData = () => {
    switch (activeTab) {
      case 'enrolled':
        return enrolledStudents;
      case 'unassigned':
        return unassignedStudents;
      case 'all':
        return allStudents;
      default:
        return [];
    }
  };

  const getCurrentColumns = () => {
    return activeTab === 'enrolled' ? enrolledStudentColumns : unassignedStudentColumns;
  };

  // Show loading state
  if (isLoading) {
    return <TableLoading text="Loading enrollment data..." />;
  }

  // Show error state
  if (error && getCurrentData().length === 0) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[400px] space-y-4">
        <div className="text-red-600 text-lg font-semibold">
          Failed to load enrollment data
        </div>
        <div className="text-gray-600">{error}</div>
        <button
          onClick={() => loadData()}
          className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700">
          Retry
        </button>
      </div>
    );
  }

  return (
    <>
      {error && (
        <div className="mb-4 p-4 bg-red-50 border border-red-200 rounded-md">
          <div className="text-red-800 font-medium">Error</div>
          <div className="text-red-600 text-sm">{error}</div>
        </div>
      )}

      {/* Tab Navigation */}
      <div className="mb-6">
        <div className="border-b border-gray-200">
          <nav className="-mb-px flex space-x-8">
            <button
              onClick={() => setActiveTab('enrolled')}
              className={`py-2 px-1 border-b-2 font-medium text-sm ${
                activeTab === 'enrolled'
                  ? 'border-blue-500 text-blue-600'
                  : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
              }`}>
              Enrolled Students
            </button>
            <button
              onClick={() => setActiveTab('unassigned')}
              className={`py-2 px-1 border-b-2 font-medium text-sm ${
                activeTab === 'unassigned'
                  ? 'border-blue-500 text-blue-600'
                  : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
              }`}>
              Unassigned Students
            </button>
            <button
              onClick={() => setActiveTab('all')}
              className={`py-2 px-1 border-b-2 font-medium text-sm ${
                activeTab === 'all'
                  ? 'border-blue-500 text-blue-600'
                  : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
              }`}>
              All Students
            </button>
          </nav>
        </div>
      </div>

      {/* Section Selector for Enrolled Students */}
      {activeTab === 'enrolled' && (
        <div className="mb-4 ml-4">
          <Label htmlFor="section-select" className="block mb-2 font-medium">Select Section:</Label>
          <div className="flex items-center gap-2">
            <Select value={selectedSection} onValueChange={setSelectedSection}>
              <SelectTrigger className="w-64">
                <SelectValue placeholder="Choose a section" />
              </SelectTrigger>
              <SelectContent>
                {sections.map((section) => (
                  <SelectItem key={section.id} value={section.id}>
                    {section.name} (Grade {section.gradeLevel}) {section.studentCount !== undefined ? `(${section.studentCount} students)` : ''}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
            <Button
              onClick={loadData}
              disabled={!selectedSection}>
              Load Students
            </Button>
          </div>
        </div>
      )}

      <DataManagementTable
        title={`Manage Class List - ${activeTab === 'enrolled' ? 'Enrolled Students' : activeTab === 'unassigned' ? 'Unassigned Students' : 'All Students'}`}
        description="Manage student enrollment in class sections, including assignment, transfers, and parent contact information."
        data={getCurrentData()}
        columns={getCurrentColumns()}
        formFields={[]} // No form fields for this component
        filterOptions={studentFilterOptions}
        onRefresh={loadData}
        searchPlaceholder="Search students..."
        addButtonText=""
        editModalTitle=""
        addModalTitle=""
        editModalDescription=""
        addModalDescription=""
        getBadgeColor={getStudentBadgeColor}
        actions={{
          edit: false,
          statusToggle: false,
          delete: false,
          changeEmail: false,
          resetPassword: false,
          resetOtp: false,
          assignStudent: activeTab === 'unassigned' || activeTab === 'all',
          moveStudent: activeTab === 'enrolled' || activeTab === 'all',
          markInactive: activeTab === 'enrolled' || activeTab === 'all',
          viewParentContacts: true,
        }}
        onAssignStudent={(student) => {
          setSelectedStudent(student as Student);
          setAssignModalOpen(true);
        }}
        onMoveStudent={(student) => {
          setSelectedStudent(student as Student);
          setMoveModalOpen(true);
        }}
        onMarkInactive={(student) => handleMarkInactive(student as Student)}
        onViewParentContacts={(student) => handleViewParentContacts(student as Student)}
      />

      {/* Assign Student Modal */}
      <Dialog open={assignModalOpen} onOpenChange={setAssignModalOpen}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Assign Student to Section</DialogTitle>
            <DialogDescription>
              Select a section to assign {selectedStudent?.studentName} to.
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4">
            <div>
              <Label htmlFor="target-section">Target Section:</Label>
              <Select value={targetSection} onValueChange={setTargetSection}>
                <SelectTrigger>
                  <SelectValue placeholder="Choose a section" />
                </SelectTrigger>
                <SelectContent>
                  {sections.map((section) => (
                    <SelectItem key={section.id} value={section.id}>
                      {section.name} (Grade {section.gradeLevel}) {section.studentCount !== undefined ? `(${section.studentCount} students)` : ''}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
            <div className="flex justify-end space-x-2">
              <Button variant="outline" onClick={() => setAssignModalOpen(false)}>
                Cancel
              </Button>
              <Button
                onClick={() => selectedStudent && handleAssignStudent(selectedStudent)}
                disabled={!targetSection}>
                Assign Student
              </Button>
            </div>
          </div>
        </DialogContent>
      </Dialog>

      {/* Move Student Modal */}
      <Dialog open={moveModalOpen} onOpenChange={setMoveModalOpen}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Move Student to Another Section</DialogTitle>
            <DialogDescription>
              Select a new section to move {selectedStudent?.studentName} to.
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4">
            <div>
              <Label htmlFor="new-section">New Section:</Label>
              <Select value={targetSection} onValueChange={setTargetSection}>
                <SelectTrigger>
                  <SelectValue placeholder="Choose a section" />
                </SelectTrigger>
                <SelectContent>
                  {sections
                    .filter(section => section.id !== selectedStudent?.currentSectionId)
                    .map((section) => (
                      <SelectItem key={section.id} value={section.id}>
                        {section.name} (Grade {section.gradeLevel}) {section.studentCount !== undefined ? `(${section.studentCount} students)` : ''}
                      </SelectItem>
                    ))}
                </SelectContent>
              </Select>
            </div>
            <div className="flex justify-end space-x-2">
              <Button variant="outline" onClick={() => setMoveModalOpen(false)}>
                Cancel
              </Button>
              <Button
                onClick={() => selectedStudent && handleMoveStudent(selectedStudent)}
                disabled={!targetSection}>
                Move Student
              </Button>
            </div>
          </div>
        </DialogContent>
      </Dialog>
    </>
  );
}
