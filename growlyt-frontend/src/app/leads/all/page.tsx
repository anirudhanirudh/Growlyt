'use client';

import { useState, useEffect, useCallback } from 'react';
import { useSearchParams, useRouter } from 'next/navigation';
import { motion } from 'framer-motion';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '@/components/ui/alert-dialog';
import {
  UserPlus,
  Download,
  Upload,
  Trash2,
  Tag,
  Mail,
  Users,
} from 'lucide-react';
import { useDeleteLead, useUpdateLeadStatus } from '@/hooks/useLeads';
import { useLeadsWithSeedData } from '@/hooks/useLeadsWithSeedData';
import { LeadTable } from '@/components/leads/LeadTable';
import { LeadFilters, type LeadFiltersState } from '@/components/leads/LeadFilters';
import { CreateLeadDialog } from '@/components/leads/CreateLeadDialog';
import { Alert, AlertDescription } from '@/components/ui/alert';
import { AlertTriangle } from 'lucide-react';
import type { LeadStatus } from '@/types/lead';

export default function AllLeadsPage() {
  const router = useRouter();
  const searchParams = useSearchParams();

  const [showCreateDialog, setShowCreateDialog] = useState(false);
  const [selectedLeads, setSelectedLeads] = useState<string[]>([]);
  const [deleteLeadId, setDeleteLeadId] = useState<string | null>(null);
  const [page, setPage] = useState(0);
  const [sortField, setSortField] = useState<string>('createdAt');
  const [sortDirection, setSortDirection] = useState<'asc' | 'desc'>('desc');
  const [filters, setFilters] = useState<LeadFiltersState>({ search: '' });

  const deleteLead = useDeleteLead();
  const updateStatus = useUpdateLeadStatus();

  // Check for action param to open create dialog
  useEffect(() => {
    if (searchParams.get('action') === 'create') {
      setShowCreateDialog(true);
      // Remove the action param from URL
      router.replace('/leads/all');
    }
  }, [searchParams, router]);

  // Build query params
  const queryParams = {
    page,
    size: 20,
    sort: sortField,
    direction: sortDirection,
    search: filters.search || undefined,
    status: filters.status,
    source: filters.source,
    temperature: filters.temperature,
    nurtureStatus: filters.nurtureStatus,
    tag: filters.tag,
    dateFrom: filters.dateFrom,
    dateTo: filters.dateTo,
  };

  const { data: leadsResult, isLoading } = useLeadsWithSeedData(queryParams);
  const leads = leadsResult?.data?.content || [];
  const totalPages = Math.ceil((leadsResult?.data?.totalElements || 0) / 20);
  const totalElements = leadsResult?.data?.totalElements || 0;
  const isFromSeedData = leadsResult?.isFromSeedData;

  const handleSort = (field: string, direction: 'asc' | 'desc') => {
    setSortField(field);
    setSortDirection(direction);
    setPage(0);
  };

  const handleFiltersChange = (newFilters: LeadFiltersState) => {
    setFilters(newFilters);
    setPage(0);
  };

  const handleSelectLead = (leadId: string) => {
    setSelectedLeads((prev) =>
      prev.includes(leadId)
        ? prev.filter((id) => id !== leadId)
        : [...prev, leadId]
    );
  };

  const handleSelectAll = (selected: boolean) => {
    if (selected) {
      setSelectedLeads(leads.map((l) => l.id));
    } else {
      setSelectedLeads([]);
    }
  };

  const handleDeleteLead = useCallback((leadId: string) => {
    setDeleteLeadId(leadId);
  }, []);

  const confirmDelete = async () => {
    if (deleteLeadId) {
      await deleteLead.mutateAsync(deleteLeadId);
      setDeleteLeadId(null);
      setSelectedLeads((prev) => prev.filter((id) => id !== deleteLeadId));
    }
  };

  const handleUpdateStatus = useCallback(async (leadId: string, status: LeadStatus) => {
    await updateStatus.mutateAsync({ leadId, status });
  }, [updateStatus]);

  const handleBulkDelete = async () => {
    // For now, delete one by one
    for (const leadId of selectedLeads) {
      await deleteLead.mutateAsync(leadId);
    }
    setSelectedLeads([]);
  };

  return (
    <div className="space-y-6">
      {/* Seed Data Indicator */}
      {isFromSeedData && (
        <Alert variant="default" className="border-amber-500/50 bg-amber-50 dark:bg-amber-950/20">
          <AlertTriangle className="h-4 w-4 text-amber-600" />
          <AlertDescription className="text-amber-700 dark:text-amber-400">
            Showing sample data for visualization. Connect to backend for real lead data.
          </AlertDescription>
        </Alert>
      )}

      {/* Page Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between"
      >
        <div>
          <h1 className="text-2xl font-bold tracking-tight">All Leads</h1>
          <p className="text-muted-foreground">
            {totalElements} total leads in your database
          </p>
        </div>
        <div className="flex items-center gap-2">
          <Button variant="outline" size="sm" className="gap-2">
            <Upload className="h-4 w-4" />
            Import
          </Button>
          <Button variant="outline" size="sm" className="gap-2">
            <Download className="h-4 w-4" />
            Export
          </Button>
          <Button onClick={() => setShowCreateDialog(true)} className="gap-2">
            <UserPlus className="h-4 w-4" />
            Add Lead
          </Button>
        </div>
      </motion.div>

      {/* Bulk Actions */}
      {selectedLeads.length > 0 && (
        <motion.div
          initial={{ opacity: 0, y: -10 }}
          animate={{ opacity: 1, y: 0 }}
        >
          <Card>
            <CardContent className="py-3">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <Users className="h-4 w-4 text-muted-foreground" />
                  <span className="text-sm font-medium">
                    {selectedLeads.length} lead{selectedLeads.length > 1 ? 's' : ''} selected
                  </span>
                </div>
                <div className="flex items-center gap-2">
                  <Button variant="outline" size="sm" className="gap-2">
                    <Tag className="h-4 w-4" />
                    Add Tags
                  </Button>
                  <Button variant="outline" size="sm" className="gap-2">
                    <Mail className="h-4 w-4" />
                    Send Email
                  </Button>
                  <Button
                    variant="outline"
                    size="sm"
                    className="gap-2 text-destructive hover:bg-destructive hover:text-destructive-foreground"
                    onClick={handleBulkDelete}
                  >
                    <Trash2 className="h-4 w-4" />
                    Delete
                  </Button>
                  <Button
                    variant="ghost"
                    size="sm"
                    onClick={() => setSelectedLeads([])}
                  >
                    Clear Selection
                  </Button>
                </div>
              </div>
            </CardContent>
          </Card>
        </motion.div>
      )}

      {/* Filters */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
      >
        <LeadFilters
          filters={filters}
          onFiltersChange={handleFiltersChange}
        />
      </motion.div>

      {/* Lead Table */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        <LeadTable
          leads={leads}
          isLoading={isLoading}
          totalPages={totalPages}
          currentPage={page}
          totalElements={totalElements}
          onPageChange={setPage}
          onSort={handleSort}
          sortField={sortField}
          sortDirection={sortDirection}
          selectedLeads={selectedLeads}
          onSelectLead={handleSelectLead}
          onSelectAll={handleSelectAll}
          onDeleteLead={handleDeleteLead}
          onUpdateStatus={handleUpdateStatus}
        />
      </motion.div>

      {/* Create Lead Dialog */}
      <CreateLeadDialog
        open={showCreateDialog}
        onOpenChange={setShowCreateDialog}
      />

      {/* Delete Confirmation Dialog */}
      <AlertDialog open={!!deleteLeadId} onOpenChange={() => setDeleteLeadId(null)}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Lead</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete this lead? This action cannot be undone.
              All associated activities, notes, and enrollment data will be permanently removed.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={confirmDelete}
              className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
            >
              Delete
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </div>
  );
}
