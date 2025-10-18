/**
 * Quarter Packages service for handling all quarter package-related API calls
 */

import { apiClient, ApiError } from "@/lib/api-client";
import {
  QuarterPackageResponse,
  Quarter,
  PackageStatus,
} from "@/types/api";

/**
 * Quarter Packages service class
 */
class QuarterPackagesService {
  /**
   * Get all quarter packages
   */
  async getAllQuarterPackages(): Promise<QuarterPackageResponse[]> {
    try {
      const response = await apiClient.get<QuarterPackageResponse[]>(
        "/api/quarter-packages"
      );
      return response.data;
    } catch (error) {
      if (error instanceof ApiError) {
        throw new Error(this.getErrorMessage(error));
      }
      throw new Error("Failed to get quarter packages");
    }
  }

  /**
   * Get quarter package by ID
   */
  async getQuarterPackageById(id: string): Promise<QuarterPackageResponse> {
    try {
      const response = await apiClient.get<QuarterPackageResponse>(
        `/api/quarter-packages/${id}`
      );
      return response.data;
    } catch (error) {
      if (error instanceof ApiError) {
        throw new Error(this.getErrorMessage(error));
      }
      throw new Error("Failed to get quarter package");
    }
  }

  /**
   * Get quarter packages by section ID
   */
  async getQuarterPackagesBySectionId(sectionId: string): Promise<QuarterPackageResponse[]> {
    try {
      const response = await apiClient.get<QuarterPackageResponse[]>(
        `/api/quarter-packages/section/${sectionId}`
      );
      return response.data;
    } catch (error) {
      if (error instanceof ApiError) {
        throw new Error(this.getErrorMessage(error));
      }
      throw new Error("Failed to get quarter packages by section");
    }
  }

  /**
   * Get quarter packages by adviser ID
   */
  async getQuarterPackagesByAdviserId(adviserId: string): Promise<QuarterPackageResponse[]> {
    try {
      const response = await apiClient.get<QuarterPackageResponse[]>(
        `/api/quarter-packages/adviser/${adviserId}`
      );
      return response.data;
    } catch (error) {
      if (error instanceof ApiError) {
        throw new Error(this.getErrorMessage(error));
      }
      throw new Error("Failed to get quarter packages by adviser");
    }
  }

  /**
   * Get quarter packages by status
   */
  async getQuarterPackagesByStatus(status: PackageStatus): Promise<QuarterPackageResponse[]> {
    try {
      const response = await apiClient.get<QuarterPackageResponse[]>(
        `/api/quarter-packages/status/${status}`
      );
      return response.data;
    } catch (error) {
      if (error instanceof ApiError) {
        throw new Error(this.getErrorMessage(error));
      }
      throw new Error("Failed to get quarter packages by status");
    }
  }

  /**
   * Create a new quarter package
   */
  async createQuarterPackage(
    sectionId: string,
    quarter: Quarter
  ): Promise<QuarterPackageResponse> {
    try {
      const response = await apiClient.post<QuarterPackageResponse>(
        `/api/quarter-packages?sectionId=${sectionId}&quarter=${quarter}`
      );
      return response.data;
    } catch (error) {
      if (error instanceof ApiError) {
        throw new Error(this.getErrorMessage(error));
      }
      throw new Error("Failed to create quarter package");
    }
  }

  /**
   * Submit a quarter package for review
   */
  async submitQuarterPackage(packageId: string): Promise<QuarterPackageResponse> {
    try {
      const response = await apiClient.post<QuarterPackageResponse>(
        `/api/quarter-packages/${packageId}/submit`
      );
      return response.data;
    } catch (error) {
      if (error instanceof ApiError) {
        throw new Error(this.getErrorMessage(error));
      }
      throw new Error("Failed to submit quarter package");
    }
  }

  /**
   * Update quarter package status
   */
  async updateQuarterPackageStatus(
    packageId: string,
    status: PackageStatus
  ): Promise<QuarterPackageResponse> {
    try {
      const response = await apiClient.put<QuarterPackageResponse>(
        `/api/quarter-packages/${packageId}/status?status=${status}`
      );
      return response.data;
    } catch (error) {
      if (error instanceof ApiError) {
        throw new Error(this.getErrorMessage(error));
      }
      throw new Error("Failed to update quarter package status");
    }
  }

  /**
   * Delete a quarter package
   */
  async deleteQuarterPackage(packageId: string): Promise<void> {
    try {
      await apiClient.delete(`/api/quarter-packages/${packageId}`);
    } catch (error) {
      if (error instanceof ApiError) {
        throw new Error(this.getErrorMessage(error));
      }
      throw new Error("Failed to delete quarter package");
    }
  }

  /**
   * Extract error message from ApiError
   */
  private getErrorMessage(error: ApiError): string {
    // Use the actual error message from the backend if available
    if (error.message && error.message.trim() !== "") {
      return error.message;
    }

    // Fallback to status-based messages for backward compatibility
    switch (error.status) {
      case 400:
        return "Invalid quarter package data. Please check your input.";
      case 404:
        return "Quarter package not found.";
      case 409:
        return "Quarter package already exists for this section and quarter.";
      case 500:
        return "Server error. Please try again later.";
      default:
        return "An unexpected error occurred.";
    }
  }
}

// Create and export singleton instance
export const quarterPackagesService = new QuarterPackagesService();

// Export the class for testing
export { QuarterPackagesService };
