"use client";

import { useState, useEffect } from "react";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Alert, AlertDescription } from "@/components/ui/alert";
import { Loader2, Clock, Users, BookOpen, CheckCircle } from "lucide-react";
import { useAuth } from "@/contexts/auth.context";
import { schedulesService } from "@/services/schedules.service";
import { ScheduleResponse } from "@/types/api";

interface SelectClassSubjectComponentProps {
  onScheduleSelect?: (schedule: ScheduleResponse | null) => void;
  selectedSchedule?: ScheduleResponse | null;
  selectedQuarter?: string;
}

export default function SelectClassSubjectComponent({
  onScheduleSelect,
  selectedSchedule,
  selectedQuarter
}: SelectClassSubjectComponentProps) {
  const { user } = useAuth();
  const [schedules, setSchedules] = useState<ScheduleResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [localSelectedSchedule, setLocalSelectedSchedule] = useState<ScheduleResponse | null>(
    selectedSchedule || null
  );

  useEffect(() => {
    fetchTeacherSchedules();
  }, [selectedQuarter]);

  const fetchTeacherSchedules = async () => {
    try {
      setLoading(true);
      setError(null);

      if (user?.id) {
        const teacherSchedules = await schedulesService.getTeacherSchedulesByQuarter(
          user.id,
          selectedQuarter
        );

        // Sort by day and time
        const sortedSchedules = teacherSchedules.sort((a, b) => {
          const dayOrder = ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday'];
          const dayA = dayOrder.indexOf(a.days);
          const dayB = dayOrder.indexOf(b.days);

          if (dayA !== dayB) return dayA - dayB;
          return a.startTime.localeCompare(b.startTime);
        });

        setSchedules(sortedSchedules);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to load schedules");
    } finally {
      setLoading(false);
    }
  };

  const handleScheduleSelect = (schedule: ScheduleResponse) => {
    const newSelection = localSelectedSchedule?.id === schedule.id ? null : schedule;
    setLocalSelectedSchedule(newSelection);
    onScheduleSelect?.(newSelection);
  };

  const formatTime = (timeString: string) => {
    return new Date(timeString).toLocaleTimeString('en-US', {
      hour: 'numeric',
      minute: '2-digit',
      hour12: true
    });
  };

  const getDayColor = (day: string) => {
    const colors = {
      'Monday': 'bg-blue-100 text-blue-800',
      'Tuesday': 'bg-green-100 text-green-800',
      'Wednesday': 'bg-purple-100 text-purple-800',
      'Thursday': 'bg-orange-100 text-orange-800',
      'Friday': 'bg-red-100 text-red-800',
      'Saturday': 'bg-indigo-100 text-indigo-800',
      'Sunday': 'bg-gray-100 text-gray-800'
    };
    return colors[day as keyof typeof colors] || 'bg-gray-100 text-gray-800';
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center p-8">
        <Loader2 className="h-8 w-8 animate-spin" />
        <span className="ml-2">Loading your schedule...</span>
      </div>
    );
  }

  if (error) {
    return (
      <Alert className="m-4">
        <AlertDescription>
          {error}
          <Button
            variant="outline"
            size="sm"
            className="ml-2"
            onClick={fetchTeacherSchedules}
          >
            Retry
          </Button>
        </AlertDescription>
      </Alert>
    );
  }

  if (schedules.length === 0) {
    return (
      <div className="text-center p-8">
        <BookOpen className="h-12 w-12 mx-auto text-gray-400 mb-4" />
        <h3 className="text-lg font-medium text-gray-900 mb-2">No Schedules Found</h3>
        <p className="text-gray-500">
          You don&apos;t have any assigned classes yet. Please contact your administrator.
        </p>
      </div>
    );
  }

  return (
    <div className="flex flex-1 flex-col gap-4 py-4 md:gap:6 md:py-6">
      <div className="px-4 lg:px-6">
        <div className="flex items-center justify-between">
          <div>
            <h2 className="text-2xl font-bold">Select Class/Subject</h2>
            <p className="text-gray-600">Choose a class from your timetable to proceed</p>
          </div>
          {localSelectedSchedule && (
            <Badge variant="secondary" className="flex items-center gap-1">
              <CheckCircle className="h-3 w-3" />
              Selected
            </Badge>
          )}
        </div>
      </div>

      {localSelectedSchedule && (
        <div className="px-4 lg:px-6">
          <Card className="border-green-200 bg-green-50">
            <CardHeader className="pb-3">
              <CardTitle className="text-green-800 flex items-center gap-2">
                <CheckCircle className="h-5 w-5" />
                Currently Selected
              </CardTitle>
            </CardHeader>
            <CardContent>
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4 text-sm">
                <div>
                  <span className="font-medium">Subject:</span>
                  <p className="text-green-700">{localSelectedSchedule.subject.name}</p>
                </div>
                <div>
                  <span className="font-medium">Section:</span>
                  <p className="text-green-700">{localSelectedSchedule.section.name}</p>
                </div>
                <div>
                  <span className="font-medium">Day:</span>
                  <p className="text-green-700">{localSelectedSchedule.days}</p>
                </div>
                <div>
                  <span className="font-medium">Time:</span>
                  <p className="text-green-700">
                    {formatTime(localSelectedSchedule.startTime)} - {formatTime(localSelectedSchedule.endTime)}
                  </p>
                </div>
              </div>
            </CardContent>
          </Card>
        </div>
      )}

      <div className="px-4 lg:px-6">
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {schedules.map((schedule) => (
            <Card
              key={schedule.id}
              className={`cursor-pointer transition-all ${
                localSelectedSchedule?.id === schedule.id
                  ? 'ring-2 ring-blue-500 bg-blue-50'
                  : 'hover:bg-gray-50'
              }`}
              onClick={() => handleScheduleSelect(schedule)}
            >
              <CardHeader className="pb-3">
                <div className="flex items-center justify-between">
                  <CardTitle className="text-lg">{schedule.subject.name}</CardTitle>
                  <Badge className={getDayColor(schedule.days)}>
                    {schedule.days}
                  </Badge>
                </div>
              </CardHeader>
              <CardContent className="space-y-3">
                <div className="flex items-center gap-2 text-sm text-gray-600">
                  <Users className="h-4 w-4" />
                  <span>{schedule.section.name} ({schedule.section.gradeLevel})</span>
                </div>

                <div className="flex items-center gap-2 text-sm text-gray-600">
                  <Clock className="h-4 w-4" />
                  <span>
                    {formatTime(schedule.startTime)} - {formatTime(schedule.endTime)}
                  </span>
                </div>

                <div className="flex items-center gap-2 text-sm text-gray-600">
                  <BookOpen className="h-4 w-4" />
                  <span>{schedule.subject.subjectCode}</span>
                </div>

                {localSelectedSchedule?.id === schedule.id && (
                  <div className="flex items-center gap-2 text-blue-600 font-medium">
                    <CheckCircle className="h-4 w-4" />
                    <span>Selected</span>
                  </div>
                )}
              </CardContent>
            </Card>
          ))}
        </div>
      </div>

      {schedules.length > 0 && (
        <div className="px-4 lg:px-6">
          <div className="text-center text-sm text-gray-500">
            Click on a class card to select it. Click again to deselect.
          </div>
        </div>
      )}
    </div>
  );
}
