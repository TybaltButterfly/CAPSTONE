"use client";

import { useState, useEffect } from "react";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Checkbox } from "@/components/ui/checkbox";
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/components/ui/dialog";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import { Alert, AlertDescription } from "@/components/ui/alert";
import { Badge } from "@/components/ui/badge";
import { settingsService } from "@/services/settings.service";
import { SchoolYearQuarter, SchoolYear } from "@/types/settings";
import { Loader2, AlertCircle, CheckCircle, Edit, Plus, Calendar } from "lucide-react";

interface QuarterManagementProps {
  schoolYearId: number;
}

export function QuarterManagement({ schoolYearId }: QuarterManagementProps) {
  const [quarters, setQuarters] = useState<SchoolYearQuarter[]>([]);
  const [schoolYear, setSchoolYear] = useState<SchoolYear | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [showCreateDialog, setShowCreateDialog] = useState(false);
  const [showMonthEditor, setShowMonthEditor] = useState(false);
  const [selectedQuarter, setSelectedQuarter] = useState<SchoolYearQuarter | null>(null);
  const [isCreating, setIsCreating] = useState(false);
  const [isUpdatingMonths, setIsUpdatingMonths] = useState(false);
  const [selectedMonths, setSelectedMonths] = useState<number[]>([]);

  useEffect(() => {
    fetchSchoolYearAndQuarters();
  }, [schoolYearId]);

  const fetchSchoolYearAndQuarters = async () => {
    try {
      setLoading(true);
      setError(null);

      // Fetch school year data
      const schoolYears = await settingsService.getSchoolYears();
      const currentSchoolYear = schoolYears.find(sy => sy.id === schoolYearId);

      if (!currentSchoolYear) {
        throw new Error('School year not found');
      }

      setSchoolYear(currentSchoolYear);

      // Fetch quarters for this school year
      const quartersData = await settingsService.getQuartersBySchoolYear(schoolYearId);
      setQuarters(quartersData);
    } catch (err) {
      console.error("Failed to fetch school year and quarters:", err);
      setError(err instanceof Error ? err.message : "Failed to load data");
    } finally {
      setLoading(false);
    }
  };

  const fetchQuarters = async () => {
    try {
      setLoading(true);
      setError(null);
      const data = await settingsService.getQuartersBySchoolYear(schoolYearId);
      setQuarters(data);
    } catch (err) {
      console.error("Failed to fetch quarters:", err);
      setError(err instanceof Error ? err.message : "Failed to load quarters");
    } finally {
      setLoading(false);
    }
  };

  const handleCreateQuarter = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const formData = new FormData(e.currentTarget);
    setIsCreating(true);
    setError(null);
    setSuccessMessage(null);

    try {
      const quarter = formData.get("quarter") as string;
      const startDate = formData.get("startDate") as string;
      const endDate = formData.get("endDate") as string;

      if (!quarter || !startDate || !endDate) {
        throw new Error("All fields are required");
      }

      // Validate dates
      const start = new Date(startDate);
      const end = new Date(endDate);
      if (end <= start) {
        throw new Error("End date must be after start date");
      }

      if (!schoolYear) {
        throw new Error("School year data not available");
      }

      const newQuarter = {
        schoolYear: {
          id: schoolYear.id,
          startDate: schoolYear.startDate,
          endDate: schoolYear.endDate,
          termType: schoolYear.termType,
          isActive: schoolYear.isActive,
          isArchived: schoolYear.isArchived
        },
        quarter: quarter as 'Q1' | 'Q2' | 'Q3' | 'Q4',
        startDate,
        endDate,
        status: 'UPCOMING' as const,
        customMonths: [],
        createdAt: new Date().toISOString(),
      };

      await settingsService.createQuarter(newQuarter);
      await fetchQuarters();
      setShowCreateDialog(false);
      setSuccessMessage("Quarter created successfully!");
      setTimeout(() => setSuccessMessage(null), 3000);
    } catch (err) {
      console.error("Failed to create quarter:", err);
      setError(err instanceof Error ? err.message : "Failed to create quarter");
    } finally {
      setIsCreating(false);
    }
  };

  const handleEditMonths = (quarter: SchoolYearQuarter) => {
    setSelectedQuarter(quarter);
    setSelectedMonths(quarter.customMonths || []);
    setShowMonthEditor(true);
  };

  const handleUpdateMonths = async () => {
    if (!selectedQuarter) return;

    setIsUpdatingMonths(true);
    setError(null);
    try {
      await settingsService.updateQuarterMonths(selectedQuarter.id, selectedMonths);
      await fetchQuarters();
      setShowMonthEditor(false);
      setSuccessMessage("Quarter months updated successfully!");
      setTimeout(() => setSuccessMessage(null), 3000);
    } catch (err) {
      console.error("Failed to update quarter months:", err);
      setError(err instanceof Error ? err.message : "Failed to update quarter months");
    } finally {
      setIsUpdatingMonths(false);
    }
  };

  const handleActivateQuarter = async (quarter: SchoolYearQuarter) => {
    try {
      await settingsService.activateQuarter(quarter.id);
      await fetchQuarters();
      setSuccessMessage("Quarter activated successfully!");
      setTimeout(() => setSuccessMessage(null), 3000);
    } catch (err) {
      console.error("Failed to activate quarter:", err);
      setError(err instanceof Error ? err.message : "Failed to activate quarter");
    }
  };

  const handleCloseQuarter = async (quarter: SchoolYearQuarter) => {
    try {
      await settingsService.closeQuarter(quarter.id);
      await fetchQuarters();
      setSuccessMessage("Quarter closed successfully!");
      setTimeout(() => setSuccessMessage(null), 3000);
    } catch (err) {
      console.error("Failed to close quarter:", err);
      setError(err instanceof Error ? err.message : "Failed to close quarter");
    }
  };

  const months = [
    { value: 1, label: "January" },
    { value: 2, label: "February" },
    { value: 3, label: "March" },
    { value: 4, label: "April" },
    { value: 5, label: "May" },
    { value: 6, label: "June" },
    { value: 7, label: "July" },
    { value: 8, label: "August" },
    { value: 9, label: "September" },
    { value: 10, label: "October" },
    { value: 11, label: "November" },
    { value: 12, label: "December" },
  ];

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'ACTIVE':
        return 'bg-green-100 text-green-800';
      case 'CLOSED':
        return 'bg-red-100 text-red-800';
      case 'UPCOMING':
        return 'bg-blue-100 text-blue-800';
      default:
        return 'bg-gray-100 text-gray-800';
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center p-8">
        <Loader2 className="h-8 w-8 animate-spin" />
        <span className="ml-2">Loading quarters...</span>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Success Display */}
      {successMessage && (
        <Alert>
          <CheckCircle className="h-4 w-4" />
          <AlertDescription>{successMessage}</AlertDescription>
        </Alert>
      )}

      {/* Error Display */}
      {error && (
        <Alert variant="destructive">
          <AlertCircle className="h-4 w-4" />
          <AlertDescription>{error}</AlertDescription>
        </Alert>
      )}

      {/* Create Quarter Button */}
      <div className="flex justify-between items-center">
        <h3 className="text-lg font-semibold">Quarters</h3>
        <Dialog open={showCreateDialog} onOpenChange={setShowCreateDialog}>
          <DialogTrigger asChild>
            <Button size="sm">
              <Plus className="h-4 w-4 mr-1" />
              Add Quarter
            </Button>
          </DialogTrigger>
          <DialogContent>
            <DialogHeader>
              <DialogTitle>Create New Quarter</DialogTitle>
            </DialogHeader>
            <form onSubmit={handleCreateQuarter} className="space-y-4">
              <div>
                <Label htmlFor="quarter">Quarter</Label>
                <select
                  id="quarter"
                  name="quarter"
                  className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                  required
                >
                  <option value="">Select Quarter</option>
                  <option value="Q1">Q1 (First Quarter)</option>
                  <option value="Q2">Q2 (Second Quarter)</option>
                  <option value="Q3">Q3 (Third Quarter)</option>
                  <option value="Q4">Q4 (Fourth Quarter)</option>
                </select>
              </div>
              <div>
                <Label htmlFor="startDate">Start Date</Label>
                <Input
                  id="startDate"
                  name="startDate"
                  type="date"
                  required
                />
              </div>
              <div>
                <Label htmlFor="endDate">End Date</Label>
                <Input
                  id="endDate"
                  name="endDate"
                  type="date"
                  required
                />
              </div>
              <Button type="submit" disabled={isCreating}>
                {isCreating ? (
                  <>
                    <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                    Creating...
                  </>
                ) : (
                  "Create Quarter"
                )}
              </Button>
            </form>
          </DialogContent>
        </Dialog>
      </div>

      {/* Quarters Table */}
      <Card>
        <CardContent className="pt-6">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead>Quarter</TableHead>
                <TableHead>Start Date</TableHead>
                <TableHead>End Date</TableHead>
                <TableHead>Status</TableHead>
                <TableHead>Custom Months</TableHead>
                <TableHead>Actions</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {quarters.map((quarter) => (
                <TableRow key={quarter.id}>
                  <TableCell className="font-medium">{quarter.quarter}</TableCell>
                  <TableCell>{new Date(quarter.startDate).toLocaleDateString()}</TableCell>
                  <TableCell>{new Date(quarter.endDate).toLocaleDateString()}</TableCell>
                  <TableCell>
                    <Badge className={getStatusColor(quarter.status)}>
                      {quarter.status}
                    </Badge>
                  </TableCell>
                  <TableCell>
                    {quarter.customMonths && quarter.customMonths.length > 0 ? (
                      <div className="flex flex-wrap gap-1">
                        {quarter.customMonths.slice(0, 3).map((month) => (
                          <Badge key={month} variant="outline" className="text-xs">
                            {months.find(m => m.value === month)?.label.slice(0, 3)}
                          </Badge>
                        ))}
                        {quarter.customMonths.length > 3 && (
                          <Badge variant="outline" className="text-xs">
                            +{quarter.customMonths.length - 3}
                          </Badge>
                        )}
                      </div>
                    ) : (
                      <span className="text-gray-500 text-sm">Default</span>
                    )}
                  </TableCell>
                  <TableCell>
                    <div className="flex gap-2">
                      <Button
                        variant="outline"
                        size="sm"
                        onClick={() => handleEditMonths(quarter)}
                      >
                        <Edit className="h-3 w-3 mr-1" />
                        Months
                      </Button>
                      {quarter.status === 'UPCOMING' && (
                        <Button
                          variant="outline"
                          size="sm"
                          onClick={() => handleActivateQuarter(quarter)}
                        >
                          Activate
                        </Button>
                      )}
                      {quarter.status === 'ACTIVE' && (
                        <Button
                          variant="outline"
                          size="sm"
                          onClick={() => handleCloseQuarter(quarter)}
                        >
                          Close
                        </Button>
                      )}
                    </div>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </CardContent>
      </Card>

      {/* Month Editor Dialog */}
      <Dialog open={showMonthEditor} onOpenChange={setShowMonthEditor}>
        <DialogContent className="max-w-md">
          <DialogHeader>
            <DialogTitle>Edit Quarter Months</DialogTitle>
            <p className="text-sm text-muted-foreground">
              Select the months for {selectedQuarter?.quarter}
            </p>
          </DialogHeader>
          <div className="space-y-4">
            <div className="grid grid-cols-3 gap-2">
              {months.map((month) => (
                <div key={month.value} className="flex items-center space-x-2">
                  <Checkbox
                    id={`month-${month.value}`}
                    checked={selectedMonths.includes(month.value)}
                    onCheckedChange={(checked) => {
                      if (checked) {
                        setSelectedMonths(prev => [...prev, month.value]);
                      } else {
                        setSelectedMonths(prev => prev.filter(m => m !== month.value));
                      }
                    }}
                  />
                  <Label
                    htmlFor={`month-${month.value}`}
                    className="text-sm font-normal cursor-pointer"
                  >
                    {month.label}
                  </Label>
                </div>
              ))}
            </div>
            <div className="flex justify-end gap-3">
              <Button variant="outline" onClick={() => setShowMonthEditor(false)}>
                Cancel
              </Button>
              <Button
                onClick={handleUpdateMonths}
                disabled={isUpdatingMonths}
              >
                {isUpdatingMonths ? (
                  <>
                    <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                    Updating...
                  </>
                ) : (
                  "Update Months"
                )}
              </Button>
            </div>
          </div>
        </DialogContent>
      </Dialog>
    </div>
  );
}
