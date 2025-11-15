import { apiClient } from "@/lib/api-client";
import { ApiError } from "@/lib/api-client";
import { CreateScheduleRequest, CreateScheduleByIdRequest, Schedule, UpdateScheduleByIdRequest, ScheduleResponse } from "@/types/api";

class SchedulesService {
  private getErrorMessage(error: ApiError): string {
    if (error.status === 409) { // Conflict status
      // For schedule conflicts, return the detailed message
      return error.message || "Schedule conflict detected";
    }

    // Check for detailed error message in the response
    if (error.details && typeof error.details === "object") {
      const detailsObj = error.details as Record<string, unknown>;
      if (typeof detailsObj["message"] === "string") {
        return detailsObj["message"] as string;
      }
      if (typeof detailsObj["error"] === "string") {
        return detailsObj["error"] as string;
      }
    }

    // If no detailed message found, use the main error message
    return error.message || "An unexpected error occurred";
  }

  async createSchedule(scheduleData: CreateScheduleRequest): Promise<string> {
    try {
      const response = await apiClient.post<{ message: string }>(
        "/api/schedules",
        scheduleData
      );
      return response.data.message;
    } catch (error) {
      if (error instanceof ApiError) {
        throw new Error(this.getErrorMessage(error));
      }
      throw new Error("Failed to create schedule");
    }
  }

  async createScheduleByIds(scheduleData: CreateScheduleByIdRequest): Promise<string> {
    try {
      const response = await apiClient.post<{ message: string }>(
        "/api/schedules/create-by-ids",
        scheduleData
      );
      return response.data.message;
    } catch (error) {
      if (error instanceof ApiError) {
        throw new Error(this.getErrorMessage(error));
      }
      throw new Error("Failed to create schedule");
    }
  }

  async getAllSchedules(): Promise<Schedule[]> {
    try {
      const response = await apiClient.get<Schedule[]>("/api/schedules");
      return response.data;
    } catch (error) {
      if (error instanceof ApiError) {
        throw new Error(this.getErrorMessage(error));
      }
      throw new Error("Failed to fetch schedules");
    }
  }

  async updateSchedule(
    id: string,
    scheduleData: Partial<CreateScheduleRequest>
  ): Promise<string> {
    try {
      const response = await apiClient.put<{ message: string }>(
        `/api/schedules/${id}`,
        scheduleData
      );
      return response.data.message;
    } catch (error) {
      if (error instanceof ApiError) {
        throw new Error(this.getErrorMessage(error));
      }
      throw new Error("Failed to update schedule");
    }
  }

  async updateScheduleByIds(
    id: string,
    scheduleData: UpdateScheduleByIdRequest
  ): Promise<ScheduleResponse> {
    try {
      const response = await apiClient.put<ScheduleResponse>(
        `/api/schedules/${id}/update-by-ids`,
        scheduleData
      );
      return response.data;
    } catch (error) {
      if (error instanceof ApiError) {
        throw new Error(this.getErrorMessage(error));
      }
      throw new Error("Failed to update schedule");
    }
  }

  async deleteSchedule(id: string): Promise<string> {
    try {
      const response = await apiClient.delete<{ message: string }>(
        `/api/schedules/${id}`
      );
      return response.data.message;
    } catch (error) {
      if (error instanceof ApiError) {
        throw new Error(this.getErrorMessage(error));
      }
      throw new Error("Failed to delete schedule");
    }
  }

  async getTeacherSchedulesByQuarter(teacherId: string, quarter?: string): Promise<ScheduleResponse[]> {
    try {
      const params = new URLSearchParams();
      if (quarter) {
        params.append("quarter", quarter);
      }
      const response = await apiClient.get<ScheduleResponse[]>(
        `/api/schedules/teacher/${teacherId}/quarter?${params}`,
        {}
      );
      return response.data;
    } catch (error) {
      if (error instanceof ApiError) {
        throw new Error(this.getErrorMessage(error));
      }
      throw new Error("Failed to fetch teacher schedules by quarter");
    }
  }
}

export const schedulesService = new SchedulesService();
