import React, { useState, useEffect } from "react";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import {
  Eye,
  CheckCircle,
  XCircle,
  Upload,
  Search,
  Filter,
} from "lucide-react";
import { recordsService } from "@/services/records.service";
import {
  QuarterPackageResponse,
  PackageStatus,
  Quarter,
  RecordApprovalResponse,
} from "@/types/api";

export function MonitorRecordsComponent() {
  const [packages, setPackages] = useState<QuarterPackageResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // Filters
  const [searchTerm, setSearchTerm] = useState("");
  const [statusFilter, setStatusFilter] = useState<PackageStatus | "ALL">("ALL");
  const [quarterFilter, setQuarterFilter] = useState<Quarter | "ALL">("ALL");

  // Modals
  const [selectedPackage, setSelectedPackage] = useState<QuarterPackageResponse | null>(null);
  const [showDetailsModal, setShowDetailsModal] = useState(false);
  const [showRemarksModal, setShowRemarksModal] = useState(false);
  const [showPublishModal, setShowPublishModal] = useState(false);
  const [remarks, setRemarks] = useState("");
  const [actionType, setActionType] = useState<"approve" | "return" | null>(null);

  // Load packages
  const loadPackages = async () => {
    try {
      setLoading(true);
      const data = await recordsService.getPendingPackages();
      setPackages(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to load packages");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadPackages();
  }, []);

  // Filter packages
  const filteredPackages = packages.filter((pkg) => {
    const matchesSearch =
      pkg.section.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
      pkg.adviser.fullName.toLowerCase().includes(searchTerm.toLowerCase());

    const matchesStatus = statusFilter === "ALL" || pkg.status === statusFilter;
    const matchesQuarter = quarterFilter === "ALL" || pkg.quarter === quarterFilter;

    return matchesSearch && matchesStatus && matchesQuarter;
  });

  // Status badge colors
  const getStatusBadgeVariant = (status: PackageStatus) => {
    switch (status) {
      case PackageStatus.PENDING:
        return "secondary"; // yellow
      case PackageStatus.APPROVED:
        return "default"; // green
      case PackageStatus.RETURNED:
        return "destructive"; // red
      case PackageStatus.PUBLISHED:
        return "outline"; // blue
      default:
        return "secondary";
    }
  };

  // Handle actions
  const handleViewDetails = (pkg: QuarterPackageResponse) => {
    setSelectedPackage(pkg);
    setShowDetailsModal(true);
  };

  const handleApprove = (pkg: QuarterPackageResponse) => {
    setSelectedPackage(pkg);
    setActionType("approve");
    setRemarks("");
    setShowRemarksModal(true);
  };

  const handleReturn = (pkg: QuarterPackageResponse) => {
    setSelectedPackage(pkg);
    setActionType("return");
    setRemarks("");
    setShowRemarksModal(true);
  };

  const handlePublish = (pkg: QuarterPackageResponse) => {
    setSelectedPackage(pkg);
    setShowPublishModal(true);
  };

  const confirmAction = async () => {
    if (!selectedPackage || !actionType) return;

    try {
      if (actionType === "approve") {
        await recordsService.approvePackage(selectedPackage.id);
      } else if (actionType === "return") {
        await recordsService.returnPackage(selectedPackage.id, remarks);
      }
      await loadPackages(); // Refresh data
      setShowRemarksModal(false);
      setSelectedPackage(null);
      setActionType(null);
      setRemarks("");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Action failed");
    }
  };

  const confirmPublish = async () => {
    if (!selectedPackage) return;

    try {
      await recordsService.publishPackage(selectedPackage.id);
      await loadPackages(); // Refresh data
      setShowPublishModal(false);
      setSelectedPackage(null);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Publish failed");
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center p-8">
        <div className="text-center">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary mx-auto"></div>
          <p className="mt-2 text-sm text-muted-foreground">Loading packages...</p>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="flex items-center justify-center p-8">
        <div className="text-center">
          <XCircle className="h-8 w-8 text-destructive mx-auto" />
          <p className="mt-2 text-sm text-destructive">{error}</p>
          <Button onClick={loadPackages} variant="outline" className="mt-4">
            Retry
          </Button>
        </div>
      </div>
    );
  }

  return (
    <div className="flex flex-1 flex-col gap-4 p-4 pt-0">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold">Monitor Records</h1>
          <p className="text-muted-foreground">
            Review and approve quarter packages
          </p>
        </div>
        <Button onClick={loadPackages} variant="outline">
          <Upload className="h-4 w-4 mr-2" />
          Refresh
        </Button>
      </div>

      {/* Filters */}
      <div className="flex flex-col sm:flex-row gap-4">
        <div className="relative flex-1">
          <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 h-4 w-4 text-muted-foreground" />
          <Input
            placeholder="Search by section or adviser..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="pl-10"
          />
        </div>
        <Select value={statusFilter} onValueChange={(value: PackageStatus | "ALL") => setStatusFilter(value)}>
          <SelectTrigger className="w-[150px]">
            <Filter className="h-4 w-4 mr-2" />
            <SelectValue placeholder="Status" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="ALL">All Status</SelectItem>
            <SelectItem value={PackageStatus.PENDING}>Pending</SelectItem>
            <SelectItem value={PackageStatus.APPROVED}>Approved</SelectItem>
            <SelectItem value={PackageStatus.RETURNED}>Returned</SelectItem>
            <SelectItem value={PackageStatus.PUBLISHED}>Published</SelectItem>
          </SelectContent>
        </Select>
        <Select value={quarterFilter} onValueChange={(value: Quarter | "ALL") => setQuarterFilter(value)}>
          <SelectTrigger className="w-[120px]">
            <SelectValue placeholder="Quarter" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="ALL">All Quarters</SelectItem>
            <SelectItem value={Quarter.Q1}>Q1</SelectItem>
            <SelectItem value={Quarter.Q2}>Q2</SelectItem>
            <SelectItem value={Quarter.Q3}>Q3</SelectItem>
            <SelectItem value={Quarter.Q4}>Q4</SelectItem>
          </SelectContent>
        </Select>
      </div>

      {/* Table */}
      <div className="border rounded-lg">
        <Table>
          <TableHeader>
            <TableRow>
              <TableHead>Section</TableHead>
              <TableHead>Adviser</TableHead>
              <TableHead>Quarter</TableHead>
              <TableHead>Date Submitted</TableHead>
              <TableHead>Status</TableHead>
              <TableHead className="text-right">Actions</TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            {filteredPackages.length === 0 ? (
              <TableRow>
                <TableCell colSpan={6} className="text-center py-8">
                  <div className="text-muted-foreground">
                    {packages.length === 0 ? "No packages found" : "No packages match your filters"}
                  </div>
                </TableCell>
              </TableRow>
            ) : (
              filteredPackages.map((pkg) => (
                <TableRow key={pkg.id}>
                  <TableCell className="font-medium">{pkg.section.name}</TableCell>
                  <TableCell>{pkg.adviser.fullName}</TableCell>
                  <TableCell>{pkg.quarter}</TableCell>
                  <TableCell>
                    {pkg.submittedAt
                      ? new Date(pkg.submittedAt).toLocaleDateString()
                      : "Not submitted"}
                  </TableCell>
                  <TableCell>
                    <Badge variant={getStatusBadgeVariant(pkg.status)}>
                      {pkg.status}
                    </Badge>
                  </TableCell>
                  <TableCell className="text-right">
                    <div className="flex justify-end gap-2">
                      <Button
                        variant="outline"
                        size="sm"
                        onClick={() => handleViewDetails(pkg)}
                      >
                        <Eye className="h-4 w-4" />
                      </Button>
                      {pkg.status === PackageStatus.PENDING && (
                        <>
                          <Button
                            variant="outline"
                            size="sm"
                            onClick={() => handleApprove(pkg)}
                          >
                            <CheckCircle className="h-4 w-4" />
                          </Button>
                          <Button
                            variant="outline"
                            size="sm"
                            onClick={() => handleReturn(pkg)}
                          >
                            <XCircle className="h-4 w-4" />
                          </Button>
                        </>
                      )}
                      {pkg.status === PackageStatus.APPROVED && (
                        <Button
                          variant="default"
                          size="sm"
                          onClick={() => handlePublish(pkg)}
                        >
                          <Upload className="h-4 w-4 mr-1" />
                          Publish
                        </Button>
                      )}
                    </div>
                  </TableCell>
                </TableRow>
              ))
            )}
          </TableBody>
        </Table>
      </div>

      {/* Details Modal */}
      <Dialog open={showDetailsModal} onOpenChange={setShowDetailsModal}>
        <DialogContent className="max-w-2xl">
          <DialogHeader>
            <DialogTitle>Package Details</DialogTitle>
            <DialogDescription>
              Review the contents of this quarter package
            </DialogDescription>
          </DialogHeader>
          {selectedPackage && (
            <div className="space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <Label>Section</Label>
                  <p className="text-sm text-muted-foreground">{selectedPackage.section.name}</p>
                </div>
                <div>
                  <Label>Adviser</Label>
                  <p className="text-sm text-muted-foreground">{selectedPackage.adviser.fullName}</p>
                </div>
                <div>
                  <Label>Quarter</Label>
                  <p className="text-sm text-muted-foreground">{selectedPackage.quarter}</p>
                </div>
                <div>
                  <Label>Status</Label>
                  <Badge variant={getStatusBadgeVariant(selectedPackage.status)}>
                    {selectedPackage.status}
                  </Badge>
                </div>
              </div>
              <div>
                <Label>Package Contents</Label>
                <div className="mt-2 p-4 bg-muted rounded-lg">
                  <p className="text-sm">
                    This package contains grades, attendance records, and teacher feedback for the quarter.
                    Full details would be displayed here including student performance data.
                  </p>
                </div>
              </div>
            </div>
          )}
        </DialogContent>
      </Dialog>

      {/* Remarks Modal */}
      <Dialog open={showRemarksModal} onOpenChange={setShowRemarksModal}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>
              {actionType === "approve" ? "Confirm Approval" : "Return with Remarks"}
            </DialogTitle>
            <DialogDescription>
              {actionType === "approve"
                ? "Are you sure you want to approve this package?"
                : "Please provide remarks for returning this package."}
            </DialogDescription>
          </DialogHeader>
          {actionType === "return" && (
            <div className="space-y-2">
              <Label htmlFor="remarks">Remarks</Label>
              <Input
                id="remarks"
                placeholder="Enter remarks for the teacher..."
                value={remarks}
                onChange={(e) => setRemarks(e.target.value)}
              />
            </div>
          )}
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowRemarksModal(false)}>
              Cancel
            </Button>
            <Button onClick={confirmAction} disabled={actionType === "return" && !remarks.trim()}>
              {actionType === "approve" ? "Approve" : "Return"}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Publish Modal */}
      <Dialog open={showPublishModal} onOpenChange={setShowPublishModal}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Publish Package</DialogTitle>
            <DialogDescription>
              Publishing this package will make the records official and prevent further edits.
              This action cannot be undone.
            </DialogDescription>
          </DialogHeader>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowPublishModal(false)}>
              Cancel
            </Button>
            <Button onClick={confirmPublish}>
              Publish
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}
