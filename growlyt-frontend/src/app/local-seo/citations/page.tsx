'use client';

import * as React from 'react';
import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import Link from 'next/link';
import {
  Globe,
  ArrowLeft,
  Plus,
  Search,
  Filter,
  RefreshCw,
  CheckCircle2,
  AlertCircle,
  Clock,
  ExternalLink,
  MoreVertical,
  Trash2,
  Edit,
  Send,
  Shield,
  AlertTriangle,
  TrendingUp,
  Building2,
  Phone,
  MapPin,
  Link2,
  FileSearch,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Separator } from '@/components/ui/separator';
import { Avatar, AvatarFallback, AvatarImage } from '@/components/ui/avatar';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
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
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import {
  useCitations,
  useCitationDirectories,
  useRecommendedDirectories,
  useCreateCitation,
  useDeleteCitation,
  useSubmitCitation,
  useRunNapAudit,
} from '@/hooks/local-seo/useLocalSeo';
import { cn, formatNumber } from '@/lib/utils';
import type {
  Citation,
  CitationDirectory,
  CitationStatus,
  NapIssue,
  CreateCitationRequest,
} from '@/types/local-seo';

const STATUS_CONFIG: Record<CitationStatus, { label: string; variant: 'default' | 'secondary' | 'destructive'; icon: typeof CheckCircle2 }> = {
  pending: { label: 'Pending', variant: 'secondary', icon: Clock },
  submitted: { label: 'Submitted', variant: 'default', icon: Send },
  live: { label: 'Live', variant: 'default', icon: CheckCircle2 },
  error: { label: 'Error', variant: 'destructive', icon: AlertCircle },
  not_found: { label: 'Not Found', variant: 'secondary', icon: AlertTriangle },
  needs_update: { label: 'Needs Update', variant: 'destructive', icon: AlertTriangle },
};

export default function CitationManagerPage() {
  const orgId = 'demo-org';
  const [activeTab, setActiveTab] = useState('citations');
  const [statusFilter, setStatusFilter] = useState<string>('');
  const [hasIssuesFilter, setHasIssuesFilter] = useState<boolean | undefined>();
  const [searchQuery, setSearchQuery] = useState('');
  const [isAddCitationOpen, setIsAddCitationOpen] = useState(false);
  const [selectedDirectory, setSelectedDirectory] = useState<CitationDirectory | null>(null);

  const { data: citationsData, isLoading: citationsLoading } = useCitations(orgId, {
    status: statusFilter || undefined,
    hasIssues: hasIssuesFilter,
    page: 0,
    size: 50,
  });
  const { data: directories, isLoading: directoriesLoading } = useCitationDirectories();
  const { data: recommendedDirectories } = useRecommendedDirectories(orgId, 10);

  const runNapAudit = useRunNapAudit(orgId);
  const createCitation = useCreateCitation(orgId);
  const deleteCitation = useDeleteCitation(orgId);
  const submitCitation = useSubmitCitation(orgId);

  const citations = citationsData?.items ?? [];
  const summary = citationsData?.summary;

  const isLoading = citationsLoading || directoriesLoading;

  if (isLoading) {
    return <CitationManagerSkeleton />;
  }

  return (
    <div className="flex-1 space-y-6 p-6">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex items-center justify-between"
      >
        <div className="flex items-center gap-4">
          <Button variant="ghost" size="icon" asChild>
            <Link href="/local-seo">
              <ArrowLeft className="h-4 w-4" />
            </Link>
          </Button>
          <div>
            <h1 className="text-2xl font-bold tracking-tight flex items-center gap-2">
              <Globe className="h-6 w-6" />
              Citation Manager
            </h1>
            <p className="text-muted-foreground">
              Build and maintain NAP consistency across directories
            </p>
          </div>
        </div>
        <div className="flex items-center gap-3">
          <Button
            variant="outline"
            onClick={() => runNapAudit.mutate()}
            disabled={runNapAudit.isPending}
          >
            <Shield className={cn("h-4 w-4 mr-2", runNapAudit.isPending && "animate-spin")} />
            Run NAP Audit
          </Button>
          <Dialog open={isAddCitationOpen} onOpenChange={setIsAddCitationOpen}>
            <DialogTrigger asChild>
              <Button>
                <Plus className="h-4 w-4 mr-2" />
                Add Citation
              </Button>
            </DialogTrigger>
            <AddCitationDialog
              directories={directories ?? []}
              selectedDirectory={selectedDirectory}
              onSelectDirectory={setSelectedDirectory}
              onSubmit={(data) => {
                createCitation.mutate(data, {
                  onSuccess: () => {
                    setIsAddCitationOpen(false);
                    setSelectedDirectory(null);
                  },
                });
              }}
              isLoading={createCitation.isPending}
            />
          </Dialog>
        </div>
      </motion.div>

      {/* NAP Score Overview */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="grid gap-4 md:grid-cols-2 lg:grid-cols-5"
      >
        <Card className="lg:col-span-2">
          <CardHeader className="pb-2">
            <CardTitle className="text-sm font-medium">NAP Consistency Score</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="flex items-center gap-4">
              <div className="relative h-20 w-20">
                <svg className="h-20 w-20 -rotate-90" viewBox="0 0 36 36">
                  <path
                    d="M18 2.0845 a 15.9155 15.9155 0 0 1 0 31.831 a 15.9155 15.9155 0 0 1 0 -31.831"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="3"
                    className="text-muted"
                  />
                  <path
                    d="M18 2.0845 a 15.9155 15.9155 0 0 1 0 31.831 a 15.9155 15.9155 0 0 1 0 -31.831"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="3"
                    strokeDasharray={`${summary?.napScore ?? 0}, 100`}
                    className={cn(
                      (summary?.napScore ?? 0) >= 80 && "text-green-500",
                      (summary?.napScore ?? 0) >= 60 && (summary?.napScore ?? 0) < 80 && "text-yellow-500",
                      (summary?.napScore ?? 0) < 60 && "text-red-500"
                    )}
                  />
                </svg>
                <span className="absolute inset-0 flex items-center justify-center text-xl font-bold">
                  {summary?.napScore ?? 0}%
                </span>
              </div>
              <div className="flex-1 space-y-1">
                <p className="text-sm text-muted-foreground">
                  {(summary?.napScore ?? 0) >= 80
                    ? 'Excellent consistency'
                    : (summary?.napScore ?? 0) >= 60
                    ? 'Needs improvement'
                    : 'Critical issues found'}
                </p>
                <div className="flex items-center gap-2 text-xs">
                  <span className="text-green-600">{summary?.consistentCitations ?? 0} consistent</span>
                  <span className="text-muted-foreground">/</span>
                  <span className="text-red-600">{summary?.inconsistentCitations ?? 0} with issues</span>
                </div>
              </div>
            </div>
          </CardContent>
        </Card>
        <StatsCard
          title="Total Citations"
          value={summary?.totalCitations ?? 0}
          icon={Globe}
        />
        <StatsCard
          title="Live Citations"
          value={summary?.liveCitations ?? 0}
          icon={CheckCircle2}
        />
        <StatsCard
          title="Issues Found"
          value={summary?.inconsistentCitations ?? 0}
          icon={AlertTriangle}
          highlight={(summary?.inconsistentCitations ?? 0) > 0}
        />
      </motion.div>

      {/* Tabs */}
      <Tabs value={activeTab} onValueChange={setActiveTab}>
        <TabsList>
          <TabsTrigger value="citations">Citations</TabsTrigger>
          <TabsTrigger value="directories">Directory List</TabsTrigger>
          <TabsTrigger value="recommended">
            Recommended
            {recommendedDirectories && recommendedDirectories.length > 0 && (
              <Badge variant="secondary" className="ml-2 h-5 px-1.5">
                {recommendedDirectories.length}
              </Badge>
            )}
          </TabsTrigger>
        </TabsList>

        {/* Citations Tab */}
        <TabsContent value="citations" className="space-y-6 mt-6">
          {/* Filters */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            className="flex flex-wrap items-center gap-4"
          >
            <div className="relative flex-1 max-w-md">
              <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
              <Input
                placeholder="Search citations..."
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                className="pl-9"
              />
            </div>
            <Select value={statusFilter || 'all'} onValueChange={(v) => setStatusFilter(v === 'all' ? '' : v)}>
              <SelectTrigger className="w-[150px]">
                <SelectValue placeholder="All Status" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All Status</SelectItem>
                <SelectItem value="pending">Pending</SelectItem>
                <SelectItem value="submitted">Submitted</SelectItem>
                <SelectItem value="live">Live</SelectItem>
                <SelectItem value="error">Error</SelectItem>
                <SelectItem value="needs_update">Needs Update</SelectItem>
              </SelectContent>
            </Select>
            <Button
              variant={hasIssuesFilter ? 'default' : 'outline'}
              size="sm"
              onClick={() => setHasIssuesFilter(hasIssuesFilter ? undefined : true)}
            >
              <AlertTriangle className="h-4 w-4 mr-2" />
              With Issues
            </Button>
          </motion.div>

          {/* Citations Table */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 }}
          >
            <Card>
              <CardContent className="p-0">
                {citations.length === 0 ? (
                  <EmptyState
                    icon={Globe}
                    title="No citations yet"
                    description="Add your business to directories to build local presence"
                    action={
                      <Button onClick={() => setIsAddCitationOpen(true)}>
                        <Plus className="h-4 w-4 mr-2" />
                        Add First Citation
                      </Button>
                    }
                  />
                ) : (
                  <Table>
                    <TableHeader>
                      <TableRow>
                        <TableHead>Directory</TableHead>
                        <TableHead>Business Info</TableHead>
                        <TableHead>NAP Score</TableHead>
                        <TableHead>Status</TableHead>
                        <TableHead className="text-right">Actions</TableHead>
                      </TableRow>
                    </TableHeader>
                    <TableBody>
                      <AnimatePresence mode="popLayout">
                        {citations.map((citation, index) => (
                          <CitationRow
                            key={citation.id}
                            citation={citation}
                            index={index}
                            onSubmit={() => submitCitation.mutate(citation.id)}
                            onDelete={() => deleteCitation.mutate(citation.id)}
                          />
                        ))}
                      </AnimatePresence>
                    </TableBody>
                  </Table>
                )}
              </CardContent>
            </Card>
          </motion.div>
        </TabsContent>

        {/* Directories Tab */}
        <TabsContent value="directories" className="space-y-6 mt-6">
          <DirectoriesList
            directories={directories ?? []}
            onAddCitation={(dir) => {
              setSelectedDirectory(dir);
              setIsAddCitationOpen(true);
            }}
          />
        </TabsContent>

        {/* Recommended Tab */}
        <TabsContent value="recommended" className="space-y-6 mt-6">
          <Card>
            <CardHeader>
              <CardTitle>Recommended Directories</CardTitle>
              <CardDescription>
                These directories are important for your industry but you haven't added citations yet
              </CardDescription>
            </CardHeader>
            <CardContent>
              {recommendedDirectories && recommendedDirectories.length > 0 ? (
                <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                  {recommendedDirectories.map((dir, index) => (
                    <motion.div
                      key={dir.id}
                      initial={{ opacity: 0, y: 10 }}
                      animate={{ opacity: 1, y: 0 }}
                      transition={{ delay: index * 0.05 }}
                    >
                      <DirectoryCard
                        directory={dir}
                        onAdd={() => {
                          setSelectedDirectory(dir);
                          setIsAddCitationOpen(true);
                        }}
                        isRecommended
                      />
                    </motion.div>
                  ))}
                </div>
              ) : (
                <EmptyState
                  icon={CheckCircle2}
                  title="All covered!"
                  description="You have citations in all recommended directories"
                />
              )}
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>
    </div>
  );
}

// ============================================
// Sub-components
// ============================================

interface StatsCardProps {
  title: string;
  value: number;
  icon: React.ComponentType<{ className?: string }>;
  highlight?: boolean;
}

function StatsCard({ title, value, icon: Icon, highlight }: StatsCardProps) {
  return (
    <Card className={cn(highlight && 'border-destructive bg-destructive/5')}>
      <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
        <CardTitle className="text-sm font-medium">{title}</CardTitle>
        <Icon className={cn("h-4 w-4 text-muted-foreground", highlight && "text-destructive")} />
      </CardHeader>
      <CardContent>
        <div className="text-2xl font-bold">{formatNumber(value)}</div>
      </CardContent>
    </Card>
  );
}

interface CitationRowProps {
  citation: Citation;
  index: number;
  onSubmit: () => void;
  onDelete: () => void;
}

function CitationRow({ citation, index, onSubmit, onDelete }: CitationRowProps) {
  const statusConfig = STATUS_CONFIG[citation.status] || STATUS_CONFIG.pending;
  const StatusIcon = statusConfig.icon;

  return (
    <motion.tr
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, x: -10 }}
      transition={{ delay: index * 0.02 }}
      className="hover:bg-muted/50"
    >
      <TableCell>
        <div className="flex items-center gap-3">
          <Avatar className="h-8 w-8">
            {citation.directoryLogoUrl ? (
              <AvatarImage src={citation.directoryLogoUrl} />
            ) : null}
            <AvatarFallback>
              {citation.directoryName.charAt(0).toUpperCase()}
            </AvatarFallback>
          </Avatar>
          <div>
            <p className="font-medium">{citation.directoryName}</p>
            <p className="text-xs text-muted-foreground">{citation.directoryDomain}</p>
          </div>
        </div>
      </TableCell>
      <TableCell>
        <div className="space-y-1 text-sm">
          <div className="flex items-center gap-1">
            <Building2 className="h-3 w-3 text-muted-foreground" />
            <span>{citation.businessName}</span>
          </div>
          {citation.phone && (
            <div className="flex items-center gap-1 text-muted-foreground">
              <Phone className="h-3 w-3" />
              <span>{citation.phone}</span>
            </div>
          )}
          {citation.city && (
            <div className="flex items-center gap-1 text-muted-foreground">
              <MapPin className="h-3 w-3" />
              <span>{citation.city}, {citation.state}</span>
            </div>
          )}
        </div>
      </TableCell>
      <TableCell>
        <div className="flex items-center gap-2">
          {citation.napMatchScore !== null ? (
            <>
              <div className={cn(
                "h-2 w-16 rounded-full overflow-hidden bg-muted"
              )}>
                <div
                  className={cn(
                    "h-full",
                    citation.napMatchScore >= 80 && "bg-green-500",
                    citation.napMatchScore >= 60 && citation.napMatchScore < 80 && "bg-yellow-500",
                    citation.napMatchScore < 60 && "bg-red-500"
                  )}
                  style={{ width: `${citation.napMatchScore}%` }}
                />
              </div>
              <span className="text-sm font-medium">{citation.napMatchScore}%</span>
            </>
          ) : (
            <span className="text-sm text-muted-foreground">N/A</span>
          )}
          {citation.napIssues && citation.napIssues.length > 0 && (
            <Badge variant="destructive" className="text-xs">
              {citation.napIssues.length} issues
            </Badge>
          )}
        </div>
      </TableCell>
      <TableCell>
        <Badge variant={statusConfig.variant} className={cn(
          statusConfig.variant === 'default' && citation.status === 'live' && 'bg-green-500 hover:bg-green-600'
        )}>
          <StatusIcon className="h-3 w-3 mr-1" />
          {statusConfig.label}
        </Badge>
      </TableCell>
      <TableCell className="text-right">
        <DropdownMenu>
          <DropdownMenuTrigger asChild>
            <Button variant="ghost" size="icon" className="h-8 w-8">
              <MoreVertical className="h-4 w-4" />
            </Button>
          </DropdownMenuTrigger>
          <DropdownMenuContent align="end">
            {citation.listingUrl && (
              <DropdownMenuItem asChild>
                <a href={citation.listingUrl} target="_blank" rel="noopener noreferrer">
                  <ExternalLink className="h-4 w-4 mr-2" />
                  View Listing
                </a>
              </DropdownMenuItem>
            )}
            {citation.status === 'pending' && (
              <DropdownMenuItem onClick={onSubmit}>
                <Send className="h-4 w-4 mr-2" />
                Mark Submitted
              </DropdownMenuItem>
            )}
            <DropdownMenuItem>
              <Edit className="h-4 w-4 mr-2" />
              Edit Citation
            </DropdownMenuItem>
            <DropdownMenuSeparator />
            <DropdownMenuItem onClick={onDelete} className="text-destructive">
              <Trash2 className="h-4 w-4 mr-2" />
              Delete
            </DropdownMenuItem>
          </DropdownMenuContent>
        </DropdownMenu>
      </TableCell>
    </motion.tr>
  );
}

interface DirectoriesListProps {
  directories: CitationDirectory[];
  onAddCitation: (directory: CitationDirectory) => void;
}

function DirectoriesList({ directories, onAddCitation }: DirectoriesListProps) {
  const [categoryFilter, setCategoryFilter] = useState<string>('');

  const filteredDirectories = directories.filter((dir) =>
    !categoryFilter || dir.category === categoryFilter
  );

  const categories = Array.from(new Set(directories.map((d) => d.category)));

  return (
    <div className="space-y-6">
      {/* Filters */}
      <div className="flex items-center gap-4">
        <Select value={categoryFilter || 'all'} onValueChange={(v) => setCategoryFilter(v === 'all' ? '' : v)}>
          <SelectTrigger className="w-[180px]">
            <SelectValue placeholder="All Categories" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="all">All Categories</SelectItem>
            {categories.map((cat) => (
              <SelectItem key={cat} value={cat} className="capitalize">
                {cat.replace('_', ' ')}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>
        <p className="text-sm text-muted-foreground">
          {filteredDirectories.length} directories
        </p>
      </div>

      {/* Directory Grid */}
      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
        {filteredDirectories.map((dir, index) => (
          <motion.div
            key={dir.id}
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: index * 0.02 }}
          >
            <DirectoryCard directory={dir} onAdd={() => onAddCitation(dir)} />
          </motion.div>
        ))}
      </div>
    </div>
  );
}

interface DirectoryCardProps {
  directory: CitationDirectory;
  onAdd: () => void;
  isRecommended?: boolean;
}

function DirectoryCard({ directory, onAdd, isRecommended }: DirectoryCardProps) {
  return (
    <Card className={cn(
      "h-full hover:shadow-md transition-all",
      isRecommended && "border-primary/50"
    )}>
      <CardHeader className="pb-3">
        <div className="flex items-start justify-between">
          <div className="flex items-center gap-3">
            <Avatar className="h-10 w-10">
              {directory.logoUrl ? (
                <AvatarImage src={directory.logoUrl} />
              ) : null}
              <AvatarFallback>
                {directory.name.charAt(0).toUpperCase()}
              </AvatarFallback>
            </Avatar>
            <div>
              <CardTitle className="text-base">{directory.name}</CardTitle>
              <CardDescription className="text-xs">{directory.domain}</CardDescription>
            </div>
          </div>
          {isRecommended && (
            <Badge variant="secondary" className="text-xs">
              Recommended
            </Badge>
          )}
        </div>
      </CardHeader>
      <CardContent className="space-y-3">
        <div className="flex flex-wrap gap-2">
          <Badge variant="outline" className="text-xs capitalize">
            {directory.category.replace('_', ' ')}
          </Badge>
          {directory.isFree ? (
            <Badge variant="secondary" className="text-xs">Free</Badge>
          ) : (
            <Badge variant="outline" className="text-xs">Paid</Badge>
          )}
          <Badge variant="outline" className="text-xs">
            DA {directory.domainAuthority}
          </Badge>
        </div>

        {directory.description && (
          <p className="text-sm text-muted-foreground line-clamp-2">
            {directory.description}
          </p>
        )}

        <div className="flex items-center gap-2 text-xs text-muted-foreground">
          {directory.supportsImages && <span>Images</span>}
          {directory.supportsHours && <span>Hours</span>}
          {directory.supportsDescription && <span>Description</span>}
        </div>

        <Button
          variant={isRecommended ? 'default' : 'outline'}
          size="sm"
          className="w-full"
          onClick={onAdd}
        >
          <Plus className="h-4 w-4 mr-2" />
          Add Citation
        </Button>
      </CardContent>
    </Card>
  );
}

interface AddCitationDialogProps {
  directories: CitationDirectory[];
  selectedDirectory: CitationDirectory | null;
  onSelectDirectory: (dir: CitationDirectory | null) => void;
  onSubmit: (data: CreateCitationRequest) => void;
  isLoading: boolean;
}

function AddCitationDialog({
  directories,
  selectedDirectory,
  onSelectDirectory,
  onSubmit,
  isLoading,
}: AddCitationDialogProps) {
  const [businessName, setBusinessName] = useState('');
  const [phone, setPhone] = useState('');
  const [addressLine1, setAddressLine1] = useState('');
  const [city, setCity] = useState('');
  const [state, setState] = useState('');
  const [zip, setZip] = useState('');
  const [website, setWebsite] = useState('');

  const handleSubmit = () => {
    if (!selectedDirectory) return;

    onSubmit({
      directoryId: selectedDirectory.id,
      businessName,
      phone: phone || undefined,
      addressLine1: addressLine1 || undefined,
      city: city || undefined,
      state: state || undefined,
      zip: zip || undefined,
      website: website || undefined,
    });
  };

  return (
    <DialogContent className="sm:max-w-[600px]">
      <DialogHeader>
        <DialogTitle>Add Citation</DialogTitle>
        <DialogDescription>
          Add your business to a directory
        </DialogDescription>
      </DialogHeader>
      <div className="space-y-4 py-4">
        {/* Directory Selection */}
        <div className="space-y-2">
          <Label>Directory</Label>
          {selectedDirectory ? (
            <div className="flex items-center justify-between p-3 rounded-lg border bg-muted/30">
              <div className="flex items-center gap-3">
                <Avatar className="h-8 w-8">
                  {selectedDirectory.logoUrl ? (
                    <AvatarImage src={selectedDirectory.logoUrl} />
                  ) : null}
                  <AvatarFallback>
                    {selectedDirectory.name.charAt(0)}
                  </AvatarFallback>
                </Avatar>
                <div>
                  <p className="font-medium">{selectedDirectory.name}</p>
                  <p className="text-xs text-muted-foreground">{selectedDirectory.domain}</p>
                </div>
              </div>
              <Button variant="ghost" size="sm" onClick={() => onSelectDirectory(null)}>
                Change
              </Button>
            </div>
          ) : (
            <Select onValueChange={(id) => {
              const dir = directories.find((d) => d.id === id);
              if (dir) onSelectDirectory(dir);
            }}>
              <SelectTrigger>
                <SelectValue placeholder="Select a directory" />
              </SelectTrigger>
              <SelectContent>
                {directories.map((dir) => (
                  <SelectItem key={dir.id} value={dir.id}>
                    {dir.name} - {dir.domain}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
          )}
        </div>

        <Separator />

        {/* Business Info */}
        <div className="space-y-2">
          <Label htmlFor="businessName">Business Name *</Label>
          <Input
            id="businessName"
            value={businessName}
            onChange={(e) => setBusinessName(e.target.value)}
            placeholder="Your Business Name"
          />
        </div>

        <div className="grid gap-4 md:grid-cols-2">
          <div className="space-y-2">
            <Label htmlFor="phone">Phone</Label>
            <Input
              id="phone"
              value={phone}
              onChange={(e) => setPhone(e.target.value)}
              placeholder="(555) 123-4567"
            />
          </div>
          <div className="space-y-2">
            <Label htmlFor="website">Website</Label>
            <Input
              id="website"
              value={website}
              onChange={(e) => setWebsite(e.target.value)}
              placeholder="https://..."
            />
          </div>
        </div>

        <div className="space-y-2">
          <Label htmlFor="address">Street Address</Label>
          <Input
            id="address"
            value={addressLine1}
            onChange={(e) => setAddressLine1(e.target.value)}
            placeholder="123 Main St"
          />
        </div>

        <div className="grid gap-4 md:grid-cols-3">
          <div className="space-y-2">
            <Label htmlFor="city">City</Label>
            <Input
              id="city"
              value={city}
              onChange={(e) => setCity(e.target.value)}
              placeholder="City"
            />
          </div>
          <div className="space-y-2">
            <Label htmlFor="state">State</Label>
            <Input
              id="state"
              value={state}
              onChange={(e) => setState(e.target.value)}
              placeholder="State"
            />
          </div>
          <div className="space-y-2">
            <Label htmlFor="zip">ZIP</Label>
            <Input
              id="zip"
              value={zip}
              onChange={(e) => setZip(e.target.value)}
              placeholder="12345"
            />
          </div>
        </div>
      </div>
      <DialogFooter>
        <Button
          onClick={handleSubmit}
          disabled={!selectedDirectory || !businessName || isLoading}
        >
          {isLoading ? (
            <>
              <RefreshCw className="h-4 w-4 mr-2 animate-spin" />
              Adding...
            </>
          ) : (
            <>
              <Plus className="h-4 w-4 mr-2" />
              Add Citation
            </>
          )}
        </Button>
      </DialogFooter>
    </DialogContent>
  );
}

interface EmptyStateProps {
  icon: React.ComponentType<{ className?: string }>;
  title: string;
  description: string;
  action?: React.ReactNode;
}

function EmptyState({ icon: Icon, title, description, action }: EmptyStateProps) {
  return (
    <div className="flex flex-col items-center justify-center text-center py-12">
      <div className="h-12 w-12 rounded-full bg-muted flex items-center justify-center mb-4">
        <Icon className="h-6 w-6 text-muted-foreground" />
      </div>
      <h3 className="text-lg font-semibold mb-1">{title}</h3>
      <p className="text-sm text-muted-foreground mb-4 max-w-sm">{description}</p>
      {action}
    </div>
  );
}

function CitationManagerSkeleton() {
  return (
    <div className="flex-1 space-y-6 p-6">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          <Skeleton className="h-10 w-10" />
          <div>
            <Skeleton className="h-8 w-48 mb-2" />
            <Skeleton className="h-4 w-64" />
          </div>
        </div>
        <div className="flex gap-3">
          <Skeleton className="h-9 w-32" />
          <Skeleton className="h-9 w-32" />
        </div>
      </div>
      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-5">
        {Array.from({ length: 5 }).map((_, i) => (
          <Card key={i}>
            <CardHeader className="pb-2">
              <Skeleton className="h-4 w-24" />
            </CardHeader>
            <CardContent>
              <Skeleton className="h-8 w-16" />
            </CardContent>
          </Card>
        ))}
      </div>
      <Skeleton className="h-10 w-64" />
      <Card>
        <CardContent className="p-0">
          <div className="space-y-4 p-6">
            {Array.from({ length: 5 }).map((_, i) => (
              <Skeleton key={i} className="h-16 w-full" />
            ))}
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
