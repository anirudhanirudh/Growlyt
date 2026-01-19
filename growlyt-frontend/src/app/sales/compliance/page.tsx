'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle, CardFooter } from '@/components/ui/card';
import { PageLayout } from '@/components/layouts/page-layout';
import { Badge } from '@/components/ui/badge';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Textarea } from '@/components/ui/textarea';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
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
  ShieldCheck,
  ShieldAlert,
  ShieldX,
  Plus,
  Search,
  Phone,
  Mail,
  Users,
  CheckCircle,
  XCircle,
  AlertTriangle,
  RefreshCw,
  Download,
  Upload,
  Trash2,
  FileText,
  Clock,
  Calendar,
  Globe,
  Scale,
  PhoneOff,
  MailX,
  Ban,
} from 'lucide-react';
import { useRouter } from 'next/navigation';
import {
  useComplianceCheck,
  useComplianceStats,
  useDncList,
  useAddToDnc,
  useRemoveFromDnc,
  useRecordConsent,
} from '@/hooks/useSales';

export default function ComplianceCenterPage() {
  const router = useRouter();
  const [activeTab, setActiveTab] = useState('check');
  const [searchQuery, setSearchQuery] = useState('');
  const [dncTypeFilter, setDncTypeFilter] = useState<string>('');
  const [showAddDialog, setShowAddDialog] = useState(false);
  const [showConsentDialog, setShowConsentDialog] = useState(false);
  const [page, setPage] = useState(0);

  // Check form state
  const [checkPhone, setCheckPhone] = useState('');
  const [checkEmail, setCheckEmail] = useState('');

  // Queries
  const { data: complianceCheck, isLoading: checkLoading, refetch: refetchCheck } = useComplianceCheck(
    checkPhone || undefined,
    checkEmail || undefined
  );
  const { data: stats, isLoading: statsLoading } = useComplianceStats();
  const { data: dncResponse, isLoading: dncLoading, refetch: refetchDnc } = useDncList({
    type: dncTypeFilter || undefined,
    page,
    size: 20,
  });

  // Mutations
  const addToDnc = useAddToDnc();
  const removeFromDnc = useRemoveFromDnc();
  const recordConsent = useRecordConsent();

  const dncList = dncResponse?.content || [];
  const totalDnc = dncResponse?.totalElements || 0;

  // Add to DNC form
  const [newDnc, setNewDnc] = useState({
    type: 'PHONE' as 'PHONE' | 'EMAIL',
    value: '',
    reason: '',
    source: 'MANUAL' as const,
  });

  // Record consent form
  const [consentForm, setConsentForm] = useState({
    contactType: 'PHONE' as 'PHONE' | 'EMAIL',
    contactValue: '',
    channel: 'CALL' as 'CALL' | 'EMAIL' | 'SMS',
    consentGiven: true,
    consentMethod: 'VERBAL' as 'VERBAL' | 'WRITTEN' | 'ELECTRONIC',
    notes: '',
  });

  const handleCheck = () => {
    if (checkPhone || checkEmail) {
      refetchCheck();
    }
  };

  const handleAddToDnc = async () => {
    if (!newDnc.value) return;

    await addToDnc.mutateAsync(newDnc);
    setShowAddDialog(false);
    setNewDnc({ type: 'PHONE', value: '', reason: '', source: 'MANUAL' });
  };

  const handleRecordConsent = async () => {
    if (!consentForm.contactValue) return;

    await recordConsent.mutateAsync(consentForm);
    setShowConsentDialog(false);
    setConsentForm({
      contactType: 'PHONE',
      contactValue: '',
      channel: 'CALL',
      consentGiven: true,
      consentMethod: 'VERBAL',
      notes: '',
    });
  };

  return (
    <PageLayout
      title="Compliance Center"
      description="Manage DNC lists, consent records, and ensure TCPA/GDPR/CAN-SPAM compliance"
      actions={
        <div className="flex items-center gap-2">
          <Button variant="outline" onClick={() => setShowConsentDialog(true)}>
            <FileText className="h-4 w-4 mr-2" />
            Record Consent
          </Button>
          <Button
            onClick={() => setShowAddDialog(true)}
            className="gap-2 bg-gradient-to-r from-red-500 to-rose-500 hover:from-red-600 hover:to-rose-600"
          >
            <Plus className="h-4 w-4" />
            Add to DNC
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
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-green-100 dark:bg-green-900/30">
              <ShieldCheck className="h-5 w-5 text-green-600 dark:text-green-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">
                {statsLoading ? '-' : stats?.totalCompliant || 0}
              </p>
              <p className="text-sm text-muted-foreground">Compliant Contacts</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-red-100 dark:bg-red-900/30">
              <PhoneOff className="h-5 w-5 text-red-600 dark:text-red-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">
                {statsLoading ? '-' : stats?.totalPhoneDnc || 0}
              </p>
              <p className="text-sm text-muted-foreground">Phone DNC</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-orange-100 dark:bg-orange-900/30">
              <MailX className="h-5 w-5 text-orange-600 dark:text-orange-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">
                {statsLoading ? '-' : stats?.totalEmailDnc || 0}
              </p>
              <p className="text-sm text-muted-foreground">Email Unsubscribed</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-blue-100 dark:bg-blue-900/30">
              <FileText className="h-5 w-5 text-blue-600 dark:text-blue-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">
                {statsLoading ? '-' : stats?.totalConsentRecords || 0}
              </p>
              <p className="text-sm text-muted-foreground">Consent Records</p>
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Compliance Regulations Info */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="grid gap-4 md:grid-cols-3"
      >
        <Card className="bg-gradient-to-br from-blue-50 to-cyan-50 dark:from-blue-950/30 dark:to-cyan-950/30 border-blue-200 dark:border-blue-800">
          <CardContent className="p-4">
            <div className="flex items-center gap-3 mb-2">
              <div className="h-8 w-8 rounded-lg bg-blue-100 dark:bg-blue-900/30 flex items-center justify-center">
                <Phone className="h-4 w-4 text-blue-600 dark:text-blue-400" />
              </div>
              <h4 className="font-semibold">TCPA Compliance</h4>
            </div>
            <p className="text-sm text-muted-foreground">
              Telephone Consumer Protection Act - Requires express written consent before making automated calls or texts.
            </p>
          </CardContent>
        </Card>
        <Card className="bg-gradient-to-br from-purple-50 to-indigo-50 dark:from-purple-950/30 dark:to-indigo-950/30 border-purple-200 dark:border-purple-800">
          <CardContent className="p-4">
            <div className="flex items-center gap-3 mb-2">
              <div className="h-8 w-8 rounded-lg bg-purple-100 dark:bg-purple-900/30 flex items-center justify-center">
                <Globe className="h-4 w-4 text-purple-600 dark:text-purple-400" />
              </div>
              <h4 className="font-semibold">GDPR Compliance</h4>
            </div>
            <p className="text-sm text-muted-foreground">
              General Data Protection Regulation - EU regulation for data protection and privacy. Requires explicit consent.
            </p>
          </CardContent>
        </Card>
        <Card className="bg-gradient-to-br from-amber-50 to-orange-50 dark:from-amber-950/30 dark:to-orange-950/30 border-amber-200 dark:border-amber-800">
          <CardContent className="p-4">
            <div className="flex items-center gap-3 mb-2">
              <div className="h-8 w-8 rounded-lg bg-amber-100 dark:bg-amber-900/30 flex items-center justify-center">
                <Mail className="h-4 w-4 text-amber-600 dark:text-amber-400" />
              </div>
              <h4 className="font-semibold">CAN-SPAM Compliance</h4>
            </div>
            <p className="text-sm text-muted-foreground">
              Controls commercial email. Requires accurate headers, clear opt-out, and honoring unsubscribe requests.
            </p>
          </CardContent>
        </Card>
      </motion.div>

      {/* Main Content */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.2 }}
      >
        <Card>
          <CardHeader className="pb-3">
            <Tabs value={activeTab} onValueChange={setActiveTab}>
              <TabsList>
                <TabsTrigger value="check" className="gap-1">
                  <ShieldCheck className="h-4 w-4" />
                  Compliance Check
                </TabsTrigger>
                <TabsTrigger value="dnc" className="gap-1">
                  <Ban className="h-4 w-4" />
                  DNC List
                </TabsTrigger>
              </TabsList>
            </Tabs>
          </CardHeader>
          <CardContent>
            {activeTab === 'check' && (
              <div className="space-y-6">
                {/* Check Form */}
                <div className="p-6 rounded-lg border bg-muted/30">
                  <h4 className="font-medium mb-4">Check Compliance Status</h4>
                  <div className="grid gap-4 md:grid-cols-3">
                    <div className="space-y-2">
                      <Label htmlFor="checkPhone">Phone Number</Label>
                      <Input
                        id="checkPhone"
                        type="tel"
                        value={checkPhone}
                        onChange={(e) => setCheckPhone(e.target.value)}
                        placeholder="+1 (555) 123-4567"
                      />
                    </div>
                    <div className="space-y-2">
                      <Label htmlFor="checkEmail">Email Address</Label>
                      <Input
                        id="checkEmail"
                        type="email"
                        value={checkEmail}
                        onChange={(e) => setCheckEmail(e.target.value)}
                        placeholder="contact@example.com"
                      />
                    </div>
                    <div className="flex items-end">
                      <Button
                        onClick={handleCheck}
                        disabled={(!checkPhone && !checkEmail) || checkLoading}
                        className="w-full"
                      >
                        <Search className="h-4 w-4 mr-2" />
                        Check Compliance
                      </Button>
                    </div>
                  </div>
                </div>

                {/* Results */}
                {complianceCheck && (
                  <motion.div
                    initial={{ opacity: 0, y: 10 }}
                    animate={{ opacity: 1, y: 0 }}
                    className="space-y-4"
                  >
                    <h4 className="font-medium">Compliance Check Results</h4>
                    <div className="grid gap-4 md:grid-cols-2">
                      {/* Phone Compliance */}
                      {checkPhone && (
                        <Card className={complianceCheck.canCall
                          ? 'border-green-200 dark:border-green-800'
                          : 'border-red-200 dark:border-red-800'
                        }>
                          <CardContent className="p-4">
                            <div className="flex items-center gap-3 mb-3">
                              {complianceCheck.canCall ? (
                                <div className="h-10 w-10 rounded-full bg-green-100 dark:bg-green-900/30 flex items-center justify-center">
                                  <CheckCircle className="h-5 w-5 text-green-600 dark:text-green-400" />
                                </div>
                              ) : (
                                <div className="h-10 w-10 rounded-full bg-red-100 dark:bg-red-900/30 flex items-center justify-center">
                                  <XCircle className="h-5 w-5 text-red-600 dark:text-red-400" />
                                </div>
                              )}
                              <div>
                                <h5 className="font-semibold">
                                  {complianceCheck.canCall ? 'Can Call' : 'Cannot Call'}
                                </h5>
                                <p className="text-sm text-muted-foreground">{checkPhone}</p>
                              </div>
                            </div>
                            <div className="space-y-2 text-sm">
                              <div className="flex items-center justify-between">
                                <span>On DNC List</span>
                                <Badge variant={complianceCheck.isOnDnc ? 'destructive' : 'outline'}>
                                  {complianceCheck.isOnDnc ? 'Yes' : 'No'}
                                </Badge>
                              </div>
                              <div className="flex items-center justify-between">
                                <span>TCPA Compliant</span>
                                <Badge variant={complianceCheck.tcpaCompliant ? 'default' : 'destructive'}>
                                  {complianceCheck.tcpaCompliant ? 'Yes' : 'No'}
                                </Badge>
                              </div>
                              <div className="flex items-center justify-between">
                                <span>Has Consent</span>
                                <Badge variant={complianceCheck.hasConsent ? 'default' : 'outline'}>
                                  {complianceCheck.hasConsent ? 'Yes' : 'Unknown'}
                                </Badge>
                              </div>
                            </div>
                          </CardContent>
                        </Card>
                      )}

                      {/* Email Compliance */}
                      {checkEmail && (
                        <Card className={complianceCheck.canEmail
                          ? 'border-green-200 dark:border-green-800'
                          : 'border-red-200 dark:border-red-800'
                        }>
                          <CardContent className="p-4">
                            <div className="flex items-center gap-3 mb-3">
                              {complianceCheck.canEmail ? (
                                <div className="h-10 w-10 rounded-full bg-green-100 dark:bg-green-900/30 flex items-center justify-center">
                                  <CheckCircle className="h-5 w-5 text-green-600 dark:text-green-400" />
                                </div>
                              ) : (
                                <div className="h-10 w-10 rounded-full bg-red-100 dark:bg-red-900/30 flex items-center justify-center">
                                  <XCircle className="h-5 w-5 text-red-600 dark:text-red-400" />
                                </div>
                              )}
                              <div>
                                <h5 className="font-semibold">
                                  {complianceCheck.canEmail ? 'Can Email' : 'Cannot Email'}
                                </h5>
                                <p className="text-sm text-muted-foreground">{checkEmail}</p>
                              </div>
                            </div>
                            <div className="space-y-2 text-sm">
                              <div className="flex items-center justify-between">
                                <span>Unsubscribed</span>
                                <Badge variant={complianceCheck.isUnsubscribed ? 'destructive' : 'outline'}>
                                  {complianceCheck.isUnsubscribed ? 'Yes' : 'No'}
                                </Badge>
                              </div>
                              <div className="flex items-center justify-between">
                                <span>GDPR Compliant</span>
                                <Badge variant={complianceCheck.gdprCompliant ? 'default' : 'destructive'}>
                                  {complianceCheck.gdprCompliant ? 'Yes' : 'No'}
                                </Badge>
                              </div>
                              <div className="flex items-center justify-between">
                                <span>Has Consent</span>
                                <Badge variant={complianceCheck.hasEmailConsent ? 'default' : 'outline'}>
                                  {complianceCheck.hasEmailConsent ? 'Yes' : 'Unknown'}
                                </Badge>
                              </div>
                            </div>
                          </CardContent>
                        </Card>
                      )}
                    </div>

                    {complianceCheck.restrictions && complianceCheck.restrictions.length > 0 && (
                      <Card className="border-amber-200 dark:border-amber-800">
                        <CardContent className="p-4">
                          <div className="flex items-center gap-2 mb-2">
                            <AlertTriangle className="h-5 w-5 text-amber-600" />
                            <h5 className="font-semibold">Restrictions</h5>
                          </div>
                          <ul className="space-y-1">
                            {complianceCheck.restrictions.map((restriction, index) => (
                              <li key={index} className="text-sm text-muted-foreground flex items-center gap-2">
                                <span className="h-1.5 w-1.5 rounded-full bg-amber-500" />
                                {restriction}
                              </li>
                            ))}
                          </ul>
                        </CardContent>
                      </Card>
                    )}
                  </motion.div>
                )}
              </div>
            )}

            {activeTab === 'dnc' && (
              <div className="space-y-4">
                {/* Filters */}
                <div className="flex items-center gap-4">
                  <div className="relative flex-1 max-w-sm">
                    <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
                    <Input
                      placeholder="Search DNC list..."
                      value={searchQuery}
                      onChange={(e) => setSearchQuery(e.target.value)}
                      className="pl-9"
                    />
                  </div>
                  <Select value={dncTypeFilter} onValueChange={setDncTypeFilter}>
                    <SelectTrigger className="w-[140px]">
                      <SelectValue placeholder="All Types" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="">All Types</SelectItem>
                      <SelectItem value="PHONE">Phone</SelectItem>
                      <SelectItem value="EMAIL">Email</SelectItem>
                    </SelectContent>
                  </Select>
                  <Button variant="outline" size="icon" onClick={() => refetchDnc()}>
                    <RefreshCw className="h-4 w-4" />
                  </Button>
                </div>

                {/* DNC Table */}
                {dncLoading ? (
                  <div className="space-y-2">
                    {Array.from({ length: 5 }).map((_, i) => (
                      <Skeleton key={i} className="h-12 w-full" />
                    ))}
                  </div>
                ) : dncList.length > 0 ? (
                  <>
                    <div className="rounded-md border">
                      <Table>
                        <TableHeader>
                          <TableRow>
                            <TableHead>Type</TableHead>
                            <TableHead>Value</TableHead>
                            <TableHead>Reason</TableHead>
                            <TableHead>Source</TableHead>
                            <TableHead>Added</TableHead>
                            <TableHead className="w-[80px]">Actions</TableHead>
                          </TableRow>
                        </TableHeader>
                        <TableBody>
                          {dncList
                            .filter((item) =>
                              searchQuery
                                ? item.value?.toLowerCase().includes(searchQuery.toLowerCase())
                                : true
                            )
                            .map((item) => (
                              <TableRow key={item.id}>
                                <TableCell>
                                  <Badge variant="outline" className="gap-1">
                                    {item.type === 'PHONE' ? (
                                      <Phone className="h-3 w-3" />
                                    ) : (
                                      <Mail className="h-3 w-3" />
                                    )}
                                    {item.type}
                                  </Badge>
                                </TableCell>
                                <TableCell className="font-mono text-sm">{item.value}</TableCell>
                                <TableCell className="max-w-[200px] truncate">
                                  {item.reason || '-'}
                                </TableCell>
                                <TableCell>
                                  <Badge variant="secondary">{item.source || 'MANUAL'}</Badge>
                                </TableCell>
                                <TableCell className="text-sm text-muted-foreground">
                                  {item.createdAt
                                    ? new Date(item.createdAt).toLocaleDateString()
                                    : '-'}
                                </TableCell>
                                <TableCell>
                                  <Button
                                    variant="ghost"
                                    size="icon"
                                    className="h-8 w-8 text-red-500 hover:text-red-600 hover:bg-red-50"
                                    onClick={() =>
                                      removeFromDnc.mutate({ type: item.type || item.contactType, value: item.value || item.contactValue })
                                    }
                                  >
                                    <Trash2 className="h-4 w-4" />
                                  </Button>
                                </TableCell>
                              </TableRow>
                            ))}
                        </TableBody>
                      </Table>
                    </div>
                    <div className="flex items-center justify-between">
                      <p className="text-sm text-muted-foreground">
                        Showing {dncList.length} of {totalDnc} entries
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
                          disabled={dncList.length < 20}
                        >
                          Next
                        </Button>
                      </div>
                    </div>
                  </>
                ) : (
                  <div className="text-center py-12">
                    <ShieldCheck className="h-12 w-12 text-green-500 mx-auto mb-3" />
                    <p className="text-muted-foreground mb-4">No entries in DNC list</p>
                    <p className="text-sm text-muted-foreground">
                      This is good! Your contact list is compliant.
                    </p>
                  </div>
                )}
              </div>
            )}
          </CardContent>
        </Card>
      </motion.div>

      {/* Add to DNC Dialog */}
      <Dialog open={showAddDialog} onOpenChange={setShowAddDialog}>
        <DialogContent className="sm:max-w-[400px]">
          <DialogHeader>
            <DialogTitle>Add to DNC List</DialogTitle>
            <DialogDescription>
              Add a phone number or email to the Do Not Contact list.
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div className="space-y-2">
              <Label>Type</Label>
              <Select
                value={newDnc.type}
                onValueChange={(value: 'PHONE' | 'EMAIL') => setNewDnc({ ...newDnc, type: value })}
              >
                <SelectTrigger>
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="PHONE">
                    <span className="flex items-center gap-2">
                      <Phone className="h-4 w-4" />
                      Phone Number
                    </span>
                  </SelectItem>
                  <SelectItem value="EMAIL">
                    <span className="flex items-center gap-2">
                      <Mail className="h-4 w-4" />
                      Email Address
                    </span>
                  </SelectItem>
                </SelectContent>
              </Select>
            </div>
            <div className="space-y-2">
              <Label htmlFor="dncValue">
                {newDnc.type === 'PHONE' ? 'Phone Number' : 'Email Address'} *
              </Label>
              <Input
                id="dncValue"
                type={newDnc.type === 'PHONE' ? 'tel' : 'email'}
                value={newDnc.value}
                onChange={(e) => setNewDnc({ ...newDnc, value: e.target.value })}
                placeholder={newDnc.type === 'PHONE' ? '+1 (555) 123-4567' : 'contact@example.com'}
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="dncReason">Reason</Label>
              <Textarea
                id="dncReason"
                value={newDnc.reason}
                onChange={(e) => setNewDnc({ ...newDnc, reason: e.target.value })}
                placeholder="Optional reason for adding to DNC..."
                rows={2}
              />
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowAddDialog(false)}>
              Cancel
            </Button>
            <Button
              onClick={handleAddToDnc}
              disabled={!newDnc.value || addToDnc.isPending}
              className="bg-gradient-to-r from-red-500 to-rose-500 hover:from-red-600 hover:to-rose-600"
            >
              <Ban className="h-4 w-4 mr-2" />
              Add to DNC
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Record Consent Dialog */}
      <Dialog open={showConsentDialog} onOpenChange={setShowConsentDialog}>
        <DialogContent className="sm:max-w-[400px]">
          <DialogHeader>
            <DialogTitle>Record Consent</DialogTitle>
            <DialogDescription>
              Document consent received from a contact.
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label>Contact Type</Label>
                <Select
                  value={consentForm.contactType}
                  onValueChange={(value: 'PHONE' | 'EMAIL') =>
                    setConsentForm({ ...consentForm, contactType: value })
                  }
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="PHONE">Phone</SelectItem>
                    <SelectItem value="EMAIL">Email</SelectItem>
                  </SelectContent>
                </Select>
              </div>
              <div className="space-y-2">
                <Label>Channel</Label>
                <Select
                  value={consentForm.channel}
                  onValueChange={(value: 'CALL' | 'EMAIL' | 'SMS') =>
                    setConsentForm({ ...consentForm, channel: value })
                  }
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="CALL">Call</SelectItem>
                    <SelectItem value="EMAIL">Email</SelectItem>
                    <SelectItem value="SMS">SMS</SelectItem>
                  </SelectContent>
                </Select>
              </div>
            </div>
            <div className="space-y-2">
              <Label htmlFor="contactValue">
                {consentForm.contactType === 'PHONE' ? 'Phone Number' : 'Email Address'} *
              </Label>
              <Input
                id="contactValue"
                type={consentForm.contactType === 'PHONE' ? 'tel' : 'email'}
                value={consentForm.contactValue}
                onChange={(e) => setConsentForm({ ...consentForm, contactValue: e.target.value })}
                placeholder={consentForm.contactType === 'PHONE' ? '+1 (555) 123-4567' : 'contact@example.com'}
              />
            </div>
            <div className="space-y-2">
              <Label>Consent Method</Label>
              <Select
                value={consentForm.consentMethod}
                onValueChange={(value: 'VERBAL' | 'WRITTEN' | 'ELECTRONIC') =>
                  setConsentForm({ ...consentForm, consentMethod: value })
                }
              >
                <SelectTrigger>
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="VERBAL">Verbal (Phone Call)</SelectItem>
                  <SelectItem value="WRITTEN">Written (Signature)</SelectItem>
                  <SelectItem value="ELECTRONIC">Electronic (Form/Checkbox)</SelectItem>
                </SelectContent>
              </Select>
            </div>
            <div className="space-y-2">
              <Label htmlFor="consentNotes">Notes</Label>
              <Textarea
                id="consentNotes"
                value={consentForm.notes}
                onChange={(e) => setConsentForm({ ...consentForm, notes: e.target.value })}
                placeholder="Details about when and how consent was obtained..."
                rows={2}
              />
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowConsentDialog(false)}>
              Cancel
            </Button>
            <Button
              onClick={handleRecordConsent}
              disabled={!consentForm.contactValue || recordConsent.isPending}
              className="bg-gradient-to-r from-green-500 to-emerald-500 hover:from-green-600 hover:to-emerald-600"
            >
              <CheckCircle className="h-4 w-4 mr-2" />
              Record Consent
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </PageLayout>
  );
}
