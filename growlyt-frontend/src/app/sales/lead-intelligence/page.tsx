'use client';

import { useState, useMemo } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle, CardFooter } from '@/components/ui/card';
import { PageLayout } from '@/components/layouts/page-layout';
import { Badge } from '@/components/ui/badge';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Skeleton } from '@/components/ui/skeleton';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Target,
  Users,
  Plus,
  Search,
  Filter,
  Upload,
  Download,
  MoreVertical,
  Phone,
  Mail,
  Building2,
  MapPin,
  Globe,
  Linkedin,
  CheckCircle,
  AlertCircle,
  XCircle,
  Flame,
  ThermometerSun,
  Snowflake,
  RefreshCw,
  Sparkles,
  ArrowUpDown,
  Eye,
  Edit,
  Trash2,
  PhoneCall,
  MailPlus,
  Calendar,
  Star,
  TrendingUp,
  Clock,
  BadgeCheck,
  AlertTriangle,
} from 'lucide-react';
import { useRouter } from 'next/navigation';
import {
  useSalesLeads,
  useHotLeads,
  usePendingValidationLeads,
  useCreateSalesLead,
  useImportLeads,
  useValidateLead,
  useEnrichLead,
  useScoreLead,
  useDeleteSalesLead,
} from '@/hooks/useSales';
import type { SalesLead } from '@/types/sales';

export default function LeadIntelligencePage() {
  const router = useRouter();
  const [activeTab, setActiveTab] = useState('all');
  const [searchQuery, setSearchQuery] = useState('');
  const [statusFilter, setStatusFilter] = useState<string>('');
  const [priorityFilter, setPriorityFilter] = useState<string>('');
  const [showAddDialog, setShowAddDialog] = useState(false);
  const [showImportDialog, setShowImportDialog] = useState(false);
  const [page, setPage] = useState(0);

  // Queries
  const { data: leadsResponse, isLoading: leadsLoading, refetch: refetchLeads } = useSalesLeads({
    status: statusFilter || undefined,
    priority: priorityFilter || undefined,
    search: searchQuery || undefined,
    page,
    size: 20,
  });
  const { data: hotLeads, isLoading: hotLeadsLoading } = useHotLeads(10);
  const { data: pendingLeads, isLoading: pendingLoading } = usePendingValidationLeads();

  // Mutations
  const createLead = useCreateSalesLead();
  const importLeads = useImportLeads();
  const validateLead = useValidateLead();
  const enrichLead = useEnrichLead();
  const scoreLead = useScoreLead();
  const deleteLead = useDeleteSalesLead();

  // New lead form state
  const [newLead, setNewLead] = useState({
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    company: '',
    jobTitle: '',
    website: '',
    linkedinUrl: '',
    source: 'MANUAL',
  });

  // Import form state
  const [importData, setImportData] = useState({
    source: 'CSV',
    data: '',
    fieldMapping: {} as Record<string, string>,
  });

  const leads = leadsResponse?.content || [];
  const totalLeads = leadsResponse?.totalElements || 0;

  const priorityConfig: Record<string, { icon: React.ElementType; color: string; bgColor: string }> = {
    HOT: { icon: Flame, color: 'text-red-600 dark:text-red-400', bgColor: 'bg-red-100 dark:bg-red-900/30' },
    WARM: { icon: ThermometerSun, color: 'text-orange-600 dark:text-orange-400', bgColor: 'bg-orange-100 dark:bg-orange-900/30' },
    COLD: { icon: Snowflake, color: 'text-blue-600 dark:text-blue-400', bgColor: 'bg-blue-100 dark:bg-blue-900/30' },
  };

  const statusConfig: Record<string, { color: string; bgColor: string }> = {
    NEW: { color: 'text-purple-700 dark:text-purple-400', bgColor: 'bg-purple-100 dark:bg-purple-900/30' },
    CONTACTED: { color: 'text-blue-700 dark:text-blue-400', bgColor: 'bg-blue-100 dark:bg-blue-900/30' },
    QUALIFIED: { color: 'text-green-700 dark:text-green-400', bgColor: 'bg-green-100 dark:bg-green-900/30' },
    MEETING_SCHEDULED: { color: 'text-cyan-700 dark:text-cyan-400', bgColor: 'bg-cyan-100 dark:bg-cyan-900/30' },
    NEGOTIATION: { color: 'text-amber-700 dark:text-amber-400', bgColor: 'bg-amber-100 dark:bg-amber-900/30' },
    WON: { color: 'text-emerald-700 dark:text-emerald-400', bgColor: 'bg-emerald-100 dark:bg-emerald-900/30' },
    LOST: { color: 'text-gray-700 dark:text-gray-400', bgColor: 'bg-gray-100 dark:bg-gray-800' },
  };

  const validationStatusConfig: Record<string, { icon: React.ElementType; color: string }> = {
    VALID: { icon: CheckCircle, color: 'text-green-500' },
    INVALID: { icon: XCircle, color: 'text-red-500' },
    PENDING: { icon: AlertCircle, color: 'text-yellow-500' },
  };

  const handleCreateLead = async () => {
    if (!newLead.email && !newLead.phone) {
      return;
    }

    await createLead.mutateAsync(newLead);
    setShowAddDialog(false);
    setNewLead({
      firstName: '',
      lastName: '',
      email: '',
      phone: '',
      company: '',
      jobTitle: '',
      website: '',
      linkedinUrl: '',
      source: 'MANUAL',
    });
  };

  const handleImportLeads = async () => {
    if (!importData.data) return;

    await importLeads.mutateAsync({
      source: importData.source,
      data: importData.data,
      fieldMapping: importData.fieldMapping,
    });
    setShowImportDialog(false);
    setImportData({ source: 'CSV', data: '', fieldMapping: {} });
  };

  const LeadCard = ({ lead }: { lead: SalesLead }) => {
    const priorityInfo = priorityConfig[lead.priority] || priorityConfig.COLD;
    const statusInfo = statusConfig[lead.status] || statusConfig.NEW;
    const PriorityIcon = priorityInfo.icon;

    return (
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        exit={{ opacity: 0, y: -10 }}
        layout
      >
        <Card className="hover:shadow-md transition-all group">
          <CardContent className="p-4">
            <div className="flex items-start gap-4">
              {/* Avatar */}
              <div className={`h-12 w-12 rounded-full ${priorityInfo.bgColor} flex items-center justify-center shrink-0`}>
                <span className={`font-semibold ${priorityInfo.color}`}>
                  {lead.firstName?.[0]}{lead.lastName?.[0]}
                </span>
              </div>

              {/* Main Info */}
              <div className="flex-1 min-w-0">
                <div className="flex items-center gap-2 mb-1">
                  <h4 className="font-semibold truncate">
                    {lead.firstName} {lead.lastName}
                  </h4>
                  <Badge className={`${statusInfo.bgColor} ${statusInfo.color} border-0`}>
                    {lead.status?.replace(/_/g, ' ')}
                  </Badge>
                  <div className={`flex items-center gap-1 ${priorityInfo.color}`}>
                    <PriorityIcon className="h-3.5 w-3.5" />
                    <span className="text-xs font-medium">{lead.priority}</span>
                  </div>
                </div>

                {lead.jobTitle && lead.company && (
                  <p className="text-sm text-muted-foreground mb-2">
                    {lead.jobTitle} at {lead.company}
                  </p>
                )}

                <div className="flex flex-wrap items-center gap-x-4 gap-y-1 text-sm text-muted-foreground">
                  {lead.email && (
                    <span className="flex items-center gap-1">
                      <Mail className="h-3.5 w-3.5" />
                      {lead.email}
                      {lead.emailValid !== undefined && (
                        <span className={validationStatusConfig[lead.emailValid ? 'VALID' : 'INVALID'].color}>
                          {lead.emailValid ? <CheckCircle className="h-3 w-3" /> : <XCircle className="h-3 w-3" />}
                        </span>
                      )}
                    </span>
                  )}
                  {lead.phone && (
                    <span className="flex items-center gap-1">
                      <Phone className="h-3.5 w-3.5" />
                      {lead.phone}
                      {lead.phoneValid !== undefined && (
                        <span className={validationStatusConfig[lead.phoneValid ? 'VALID' : 'INVALID'].color}>
                          {lead.phoneValid ? <CheckCircle className="h-3 w-3" /> : <XCircle className="h-3 w-3" />}
                        </span>
                      )}
                    </span>
                  )}
                  {lead.company && (
                    <span className="flex items-center gap-1">
                      <Building2 className="h-3.5 w-3.5" />
                      {lead.company}
                    </span>
                  )}
                </div>
              </div>

              {/* Score & Actions */}
              <div className="flex flex-col items-end gap-2 shrink-0">
                <div className="text-center">
                  <div className="text-2xl font-bold text-primary">{lead.leadScore || 0}</div>
                  <div className="text-xs text-muted-foreground">Score</div>
                </div>

                <div className="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
                  <Button
                    variant="ghost"
                    size="icon"
                    className="h-8 w-8"
                    onClick={() => router.push(`/sales/lead-intelligence/${lead.id}`)}
                  >
                    <Eye className="h-4 w-4" />
                  </Button>
                  <Button
                    variant="ghost"
                    size="icon"
                    className="h-8 w-8"
                    onClick={() => router.push(`/sales/call-center?leadId=${lead.id}`)}
                  >
                    <PhoneCall className="h-4 w-4" />
                  </Button>
                  <Button
                    variant="ghost"
                    size="icon"
                    className="h-8 w-8"
                    onClick={() => router.push(`/sales/email-sequences?leadId=${lead.id}`)}
                  >
                    <MailPlus className="h-4 w-4" />
                  </Button>
                  <DropdownMenu>
                    <DropdownMenuTrigger asChild>
                      <Button variant="ghost" size="icon" className="h-8 w-8">
                        <MoreVertical className="h-4 w-4" />
                      </Button>
                    </DropdownMenuTrigger>
                    <DropdownMenuContent align="end">
                      <DropdownMenuLabel>Actions</DropdownMenuLabel>
                      <DropdownMenuSeparator />
                      <DropdownMenuItem onClick={() => validateLead.mutate(lead.id)}>
                        <BadgeCheck className="h-4 w-4 mr-2" />
                        Validate
                      </DropdownMenuItem>
                      <DropdownMenuItem onClick={() => enrichLead.mutate(lead.id)}>
                        <Sparkles className="h-4 w-4 mr-2" />
                        Enrich
                      </DropdownMenuItem>
                      <DropdownMenuItem onClick={() => scoreLead.mutate(lead.id)}>
                        <TrendingUp className="h-4 w-4 mr-2" />
                        Re-score
                      </DropdownMenuItem>
                      <DropdownMenuSeparator />
                      <DropdownMenuItem onClick={() => router.push(`/sales/meeting-scheduler/new?leadId=${lead.id}`)}>
                        <Calendar className="h-4 w-4 mr-2" />
                        Schedule Meeting
                      </DropdownMenuItem>
                      <DropdownMenuSeparator />
                      <DropdownMenuItem
                        className="text-red-600"
                        onClick={() => deleteLead.mutate(lead.id)}
                      >
                        <Trash2 className="h-4 w-4 mr-2" />
                        Delete
                      </DropdownMenuItem>
                    </DropdownMenuContent>
                  </DropdownMenu>
                </div>
              </div>
            </div>

            {/* Enrichment Data Preview */}
            {lead.enrichedData && (
              <div className="mt-3 pt-3 border-t flex flex-wrap gap-2">
                {lead.enrichedData.industry && (
                  <Badge variant="outline" className="text-xs">
                    {lead.enrichedData.industry}
                  </Badge>
                )}
                {lead.enrichedData.companySize && (
                  <Badge variant="outline" className="text-xs">
                    {lead.enrichedData.companySize} employees
                  </Badge>
                )}
                {lead.enrichedData.revenue && (
                  <Badge variant="outline" className="text-xs">
                    ${(lead.enrichedData.revenue / 1000000).toFixed(1)}M revenue
                  </Badge>
                )}
                {lead.enrichedData.technologies && lead.enrichedData.technologies.length > 0 && (
                  <Badge variant="outline" className="text-xs">
                    {lead.enrichedData.technologies.slice(0, 2).join(', ')}
                    {lead.enrichedData.technologies.length > 2 && ` +${lead.enrichedData.technologies.length - 2}`}
                  </Badge>
                )}
              </div>
            )}
          </CardContent>
        </Card>
      </motion.div>
    );
  };

  return (
    <PageLayout
      title="Lead Intelligence"
      description="Import, validate, enrich, and score leads with AI-powered insights"
      actions={
        <div className="flex items-center gap-2">
          <Button variant="outline" onClick={() => setShowImportDialog(true)}>
            <Upload className="h-4 w-4 mr-2" />
            Import
          </Button>
          <Button
            onClick={() => setShowAddDialog(true)}
            className="gap-2 bg-gradient-to-r from-blue-500 to-cyan-500 hover:from-blue-600 hover:to-cyan-600"
          >
            <Plus className="h-4 w-4" />
            Add Lead
          </Button>
        </div>
      }
    >
      {/* Stats Row */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        className="grid gap-4 md:grid-cols-4"
      >
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-blue-100 dark:bg-blue-900/30">
              <Users className="h-5 w-5 text-blue-600 dark:text-blue-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">{totalLeads}</p>
              <p className="text-sm text-muted-foreground">Total Leads</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-red-100 dark:bg-red-900/30">
              <Flame className="h-5 w-5 text-red-600 dark:text-red-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">{hotLeads?.length || 0}</p>
              <p className="text-sm text-muted-foreground">Hot Leads</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-yellow-100 dark:bg-yellow-900/30">
              <AlertTriangle className="h-5 w-5 text-yellow-600 dark:text-yellow-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">{pendingLeads?.length || 0}</p>
              <p className="text-sm text-muted-foreground">Pending Validation</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-green-100 dark:bg-green-900/30">
              <CheckCircle className="h-5 w-5 text-green-600 dark:text-green-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">
                {leads.filter((l) => l.status === 'QUALIFIED').length}
              </p>
              <p className="text-sm text-muted-foreground">Qualified</p>
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Tabs & Filters */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        <Card>
          <CardHeader className="pb-3">
            <div className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between">
              <Tabs value={activeTab} onValueChange={setActiveTab} className="w-full md:w-auto">
                <TabsList>
                  <TabsTrigger value="all">All Leads</TabsTrigger>
                  <TabsTrigger value="hot" className="gap-1">
                    <Flame className="h-3.5 w-3.5" />
                    Hot
                  </TabsTrigger>
                  <TabsTrigger value="pending" className="gap-1">
                    <Clock className="h-3.5 w-3.5" />
                    Pending
                  </TabsTrigger>
                </TabsList>
              </Tabs>

              <div className="flex items-center gap-2">
                <div className="relative flex-1 md:w-64">
                  <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
                  <Input
                    placeholder="Search leads..."
                    value={searchQuery}
                    onChange={(e) => setSearchQuery(e.target.value)}
                    className="pl-9"
                  />
                </div>
                <Select value={statusFilter || 'ALL'} onValueChange={(value) => setStatusFilter(value === 'ALL' ? '' : value)}>
                  <SelectTrigger className="w-[140px]">
                    <SelectValue placeholder="Status" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="ALL">All Status</SelectItem>
                    <SelectItem value="NEW">New</SelectItem>
                    <SelectItem value="CONTACTED">Contacted</SelectItem>
                    <SelectItem value="QUALIFIED">Qualified</SelectItem>
                    <SelectItem value="MEETING_SCHEDULED">Meeting Scheduled</SelectItem>
                    <SelectItem value="NEGOTIATION">Negotiation</SelectItem>
                    <SelectItem value="WON">Won</SelectItem>
                    <SelectItem value="LOST">Lost</SelectItem>
                  </SelectContent>
                </Select>
                <Select value={priorityFilter || 'ALL'} onValueChange={(value) => setPriorityFilter(value === 'ALL' ? '' : value)}>
                  <SelectTrigger className="w-[120px]">
                    <SelectValue placeholder="Priority" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="ALL">All Priority</SelectItem>
                    <SelectItem value="HOT">Hot</SelectItem>
                    <SelectItem value="WARM">Warm</SelectItem>
                    <SelectItem value="COLD">Cold</SelectItem>
                  </SelectContent>
                </Select>
                <Button variant="outline" size="icon" onClick={() => refetchLeads()}>
                  <RefreshCw className="h-4 w-4" />
                </Button>
              </div>
            </div>
          </CardHeader>
          <CardContent>
            {leadsLoading ? (
              <div className="space-y-4">
                {Array.from({ length: 5 }).map((_, i) => (
                  <Card key={i}>
                    <CardContent className="p-4 flex items-center gap-4">
                      <Skeleton className="h-12 w-12 rounded-full" />
                      <div className="flex-1 space-y-2">
                        <Skeleton className="h-4 w-48" />
                        <Skeleton className="h-3 w-64" />
                      </div>
                      <Skeleton className="h-8 w-16" />
                    </CardContent>
                  </Card>
                ))}
              </div>
            ) : (
              <AnimatePresence mode="popLayout">
                {activeTab === 'all' && (
                  <div className="space-y-3">
                    {leads.length > 0 ? (
                      leads.map((lead) => <LeadCard key={lead.id} lead={lead} />)
                    ) : (
                      <div className="text-center py-12">
                        <Target className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
                        <p className="text-muted-foreground mb-4">No leads found</p>
                        <Button onClick={() => setShowAddDialog(true)}>
                          <Plus className="h-4 w-4 mr-2" />
                          Add Your First Lead
                        </Button>
                      </div>
                    )}
                  </div>
                )}

                {activeTab === 'hot' && (
                  <div className="space-y-3">
                    {hotLeadsLoading ? (
                      Array.from({ length: 3 }).map((_, i) => (
                        <Card key={i}>
                          <CardContent className="p-4 flex items-center gap-4">
                            <Skeleton className="h-12 w-12 rounded-full" />
                            <div className="flex-1 space-y-2">
                              <Skeleton className="h-4 w-48" />
                              <Skeleton className="h-3 w-64" />
                            </div>
                          </CardContent>
                        </Card>
                      ))
                    ) : hotLeads && hotLeads.length > 0 ? (
                      hotLeads.map((lead) => <LeadCard key={lead.id} lead={lead} />)
                    ) : (
                      <div className="text-center py-12">
                        <Flame className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
                        <p className="text-muted-foreground">No hot leads yet</p>
                        <p className="text-sm text-muted-foreground mt-1">
                          Import and score leads to identify hot prospects
                        </p>
                      </div>
                    )}
                  </div>
                )}

                {activeTab === 'pending' && (
                  <div className="space-y-3">
                    {pendingLoading ? (
                      Array.from({ length: 3 }).map((_, i) => (
                        <Card key={i}>
                          <CardContent className="p-4 flex items-center gap-4">
                            <Skeleton className="h-12 w-12 rounded-full" />
                            <div className="flex-1 space-y-2">
                              <Skeleton className="h-4 w-48" />
                              <Skeleton className="h-3 w-64" />
                            </div>
                          </CardContent>
                        </Card>
                      ))
                    ) : pendingLeads && pendingLeads.length > 0 ? (
                      pendingLeads.map((lead) => <LeadCard key={lead.id} lead={lead} />)
                    ) : (
                      <div className="text-center py-12">
                        <CheckCircle className="h-12 w-12 text-green-500 mx-auto mb-3" />
                        <p className="text-muted-foreground">All leads validated!</p>
                      </div>
                    )}
                  </div>
                )}
              </AnimatePresence>
            )}
          </CardContent>
          {leads.length > 0 && (
            <CardFooter className="flex items-center justify-between border-t pt-4">
              <p className="text-sm text-muted-foreground">
                Showing {leads.length} of {totalLeads} leads
              </p>
              <div className="flex items-center gap-2">
                <Button
                  variant="outline"
                  size="sm"
                  onClick={() => setPage(Math.max(0, page - 1))}
                  disabled={page === 0}
                >
                  Previous
                </Button>
                <Button
                  variant="outline"
                  size="sm"
                  onClick={() => setPage(page + 1)}
                  disabled={leads.length < 20}
                >
                  Next
                </Button>
              </div>
            </CardFooter>
          )}
        </Card>
      </motion.div>

      {/* Add Lead Dialog */}
      <Dialog open={showAddDialog} onOpenChange={setShowAddDialog}>
        <DialogContent className="sm:max-w-[500px]">
          <DialogHeader>
            <DialogTitle>Add New Lead</DialogTitle>
            <DialogDescription>
              Enter lead details. Email or phone is required.
            </DialogDescription>
          </DialogHeader>
          <div className="grid gap-4 py-4">
            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label htmlFor="firstName">First Name</Label>
                <Input
                  id="firstName"
                  value={newLead.firstName}
                  onChange={(e) => setNewLead({ ...newLead, firstName: e.target.value })}
                  placeholder="John"
                />
              </div>
              <div className="space-y-2">
                <Label htmlFor="lastName">Last Name</Label>
                <Input
                  id="lastName"
                  value={newLead.lastName}
                  onChange={(e) => setNewLead({ ...newLead, lastName: e.target.value })}
                  placeholder="Doe"
                />
              </div>
            </div>
            <div className="space-y-2">
              <Label htmlFor="email">Email *</Label>
              <Input
                id="email"
                type="email"
                value={newLead.email}
                onChange={(e) => setNewLead({ ...newLead, email: e.target.value })}
                placeholder="john@company.com"
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="phone">Phone</Label>
              <Input
                id="phone"
                type="tel"
                value={newLead.phone}
                onChange={(e) => setNewLead({ ...newLead, phone: e.target.value })}
                placeholder="+1 (555) 123-4567"
              />
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label htmlFor="company">Company</Label>
                <Input
                  id="company"
                  value={newLead.company}
                  onChange={(e) => setNewLead({ ...newLead, company: e.target.value })}
                  placeholder="Acme Corp"
                />
              </div>
              <div className="space-y-2">
                <Label htmlFor="jobTitle">Job Title</Label>
                <Input
                  id="jobTitle"
                  value={newLead.jobTitle}
                  onChange={(e) => setNewLead({ ...newLead, jobTitle: e.target.value })}
                  placeholder="Marketing Director"
                />
              </div>
            </div>
            <div className="space-y-2">
              <Label htmlFor="website">Website</Label>
              <Input
                id="website"
                type="url"
                value={newLead.website}
                onChange={(e) => setNewLead({ ...newLead, website: e.target.value })}
                placeholder="https://company.com"
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="linkedinUrl">LinkedIn URL</Label>
              <Input
                id="linkedinUrl"
                type="url"
                value={newLead.linkedinUrl}
                onChange={(e) => setNewLead({ ...newLead, linkedinUrl: e.target.value })}
                placeholder="https://linkedin.com/in/johndoe"
              />
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowAddDialog(false)}>
              Cancel
            </Button>
            <Button
              onClick={handleCreateLead}
              disabled={!newLead.email && !newLead.phone}
              className="bg-gradient-to-r from-blue-500 to-cyan-500 hover:from-blue-600 hover:to-cyan-600"
            >
              <Plus className="h-4 w-4 mr-2" />
              Add Lead
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Import Dialog */}
      <Dialog open={showImportDialog} onOpenChange={setShowImportDialog}>
        <DialogContent className="sm:max-w-[600px]">
          <DialogHeader>
            <DialogTitle>Import Leads</DialogTitle>
            <DialogDescription>
              Import leads from CSV, JSON, or paste data directly.
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div className="space-y-2">
              <Label>Import Source</Label>
              <Select
                value={importData.source}
                onValueChange={(value) => setImportData({ ...importData, source: value })}
              >
                <SelectTrigger>
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="CSV">CSV</SelectItem>
                  <SelectItem value="JSON">JSON</SelectItem>
                  <SelectItem value="LINKEDIN">LinkedIn Export</SelectItem>
                  <SelectItem value="HUBSPOT">HubSpot Export</SelectItem>
                  <SelectItem value="SALESFORCE">Salesforce Export</SelectItem>
                </SelectContent>
              </Select>
            </div>
            <div className="space-y-2">
              <Label>Data</Label>
              <textarea
                className="w-full h-48 p-3 text-sm border rounded-md bg-background resize-none font-mono"
                placeholder={
                  importData.source === 'CSV'
                    ? 'firstName,lastName,email,phone,company\nJohn,Doe,john@company.com,+1555123456,Acme Corp'
                    : importData.source === 'JSON'
                      ? '[\n  {\n    "firstName": "John",\n    "lastName": "Doe",\n    "email": "john@company.com"\n  }\n]'
                      : 'Paste your exported data here...'
                }
                value={importData.data}
                onChange={(e) => setImportData({ ...importData, data: e.target.value })}
              />
            </div>
            <div className="flex items-center gap-2 text-sm text-muted-foreground">
              <AlertCircle className="h-4 w-4" />
              Leads will be automatically validated and scored after import.
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowImportDialog(false)}>
              Cancel
            </Button>
            <Button
              onClick={handleImportLeads}
              disabled={!importData.data}
              className="bg-gradient-to-r from-blue-500 to-cyan-500 hover:from-blue-600 hover:to-cyan-600"
            >
              <Upload className="h-4 w-4 mr-2" />
              Import Leads
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </PageLayout>
  );
}
