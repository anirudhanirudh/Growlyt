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
import { Textarea } from '@/components/ui/textarea';
import { Calendar as CalendarComponent } from '@/components/ui/calendar';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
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
  Calendar,
  Plus,
  Search,
  MoreVertical,
  Clock,
  Users,
  Video,
  Phone,
  MapPin,
  Link2,
  CheckCircle,
  XCircle,
  AlertCircle,
  RefreshCw,
  Edit,
  Trash2,
  CalendarDays,
  CalendarClock,
  CalendarCheck,
  CalendarX,
  Mail,
  Bell,
  ExternalLink,
  Copy,
  ChevronRight,
} from 'lucide-react';
import { useRouter, useSearchParams } from 'next/navigation';
import {
  useSalesMeetings,
  useUpcomingMeetings,
  useTodaysMeetings,
  useMeetingAvailability,
  useCreateMeeting,
  useRescheduleMeeting,
  useCancelMeeting,
  useCompleteMeeting,
  useHotLeads,
} from '@/hooks/useSales';
import type { SalesMeeting } from '@/types/sales';

export default function MeetingSchedulerPage() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const preSelectedLeadId = searchParams.get('leadId');

  const [activeTab, setActiveTab] = useState('upcoming');
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedDate, setSelectedDate] = useState<Date | undefined>(new Date());
  const [showCreateDialog, setShowCreateDialog] = useState(!!searchParams.get('new'));
  const [showRescheduleDialog, setShowRescheduleDialog] = useState(false);
  const [showCancelDialog, setShowCancelDialog] = useState(false);
  const [showCompleteDialog, setShowCompleteDialog] = useState(false);
  const [selectedMeeting, setSelectedMeeting] = useState<SalesMeeting | null>(null);

  // Queries
  const { data: meetingsResponse, isLoading: meetingsLoading, refetch: refetchMeetings } = useSalesMeetings({ size: 100 });
  const { data: upcomingMeetings, isLoading: upcomingLoading } = useUpcomingMeetings(14);
  const { data: todayMeetings, isLoading: todayLoading } = useTodaysMeetings();
  const { data: availability, isLoading: availabilityLoading } = useMeetingAvailability(
    selectedDate?.toISOString().split('T')[0] || '',
    30
  );
  const { data: hotLeads } = useHotLeads(50);

  // Mutations
  const createMeeting = useCreateMeeting();
  const rescheduleMeeting = useRescheduleMeeting();
  const cancelMeeting = useCancelMeeting();
  const completeMeeting = useCompleteMeeting();

  const meetings = meetingsResponse?.content || [];

  // Form states
  const [newMeeting, setNewMeeting] = useState<{
    leadId: number | undefined;
    title: string;
    description: string;
    meetingType: 'VIDEO_CALL' | 'PHONE_CALL' | 'IN_PERSON';
    scheduledAt: string;
    durationMinutes: number;
    timezone: string;
    location: string;
    meetingUrl: string;
    sendReminders: boolean;
    reminderMinutes: number[];
    notes: string;
  }>({
    leadId: preSelectedLeadId ? parseInt(preSelectedLeadId) : undefined,
    title: '',
    description: '',
    meetingType: 'VIDEO_CALL',
    scheduledAt: '',
    durationMinutes: 30,
    timezone: Intl.DateTimeFormat().resolvedOptions().timeZone,
    location: '',
    meetingUrl: '',
    sendReminders: true,
    reminderMinutes: [60, 15],
    notes: '',
  });

  const [rescheduleForm, setRescheduleForm] = useState({
    newScheduledAt: '',
    reason: '',
    notifyLead: true,
  });

  const [cancelForm, setCancelForm] = useState({
    reason: '',
    notifyLead: true,
  });

  const [completeForm, setCompleteForm] = useState({
    outcome: 'COMPLETED',
    notes: '',
    nextSteps: '',
  });

  const meetingTypeConfig: Record<string, { icon: typeof Video; color: string; bgColor: string }> = {
    VIDEO_CALL: { icon: Video, color: 'text-blue-600', bgColor: 'bg-blue-100 dark:bg-blue-900/30' },
    PHONE_CALL: { icon: Phone, color: 'text-green-600', bgColor: 'bg-green-100 dark:bg-green-900/30' },
    IN_PERSON: { icon: MapPin, color: 'text-purple-600', bgColor: 'bg-purple-100 dark:bg-purple-900/30' },
  };

  const statusConfig: Record<string, { color: string; bgColor: string; icon: typeof Calendar }> = {
    SCHEDULED: { color: 'text-blue-700', bgColor: 'bg-blue-100 dark:bg-blue-900/30', icon: CalendarClock },
    CONFIRMED: { color: 'text-green-700', bgColor: 'bg-green-100 dark:bg-green-900/30', icon: CalendarCheck },
    COMPLETED: { color: 'text-emerald-700', bgColor: 'bg-emerald-100 dark:bg-emerald-900/30', icon: CheckCircle },
    CANCELLED: { color: 'text-red-700', bgColor: 'bg-red-100 dark:bg-red-900/30', icon: CalendarX },
    NO_SHOW: { color: 'text-orange-700', bgColor: 'bg-orange-100 dark:bg-orange-900/30', icon: AlertCircle },
    RESCHEDULED: { color: 'text-amber-700', bgColor: 'bg-amber-100 dark:bg-amber-900/30', icon: RefreshCw },
  };

  const handleCreateMeeting = async () => {
    if (!newMeeting.leadId || !newMeeting.title || !newMeeting.scheduledAt) return;

    await createMeeting.mutateAsync(newMeeting);
    setShowCreateDialog(false);
    setNewMeeting({
      leadId: undefined,
      title: '',
      description: '',
      meetingType: 'VIDEO_CALL',
      scheduledAt: '',
      durationMinutes: 30,
      timezone: Intl.DateTimeFormat().resolvedOptions().timeZone,
      location: '',
      meetingUrl: '',
      sendReminders: true,
      reminderMinutes: [60, 15],
      notes: '',
    });
  };

  const handleReschedule = async () => {
    if (!selectedMeeting || !rescheduleForm.newScheduledAt) return;

    await rescheduleMeeting.mutateAsync({
      id: selectedMeeting.id,
      data: {
        newStartTime: rescheduleForm.newScheduledAt,
        reason: rescheduleForm.reason || null,
        newScheduledAt: rescheduleForm.newScheduledAt,
        notifyLead: rescheduleForm.notifyLead,
      },
    });
    setShowRescheduleDialog(false);
    setRescheduleForm({ newScheduledAt: '', reason: '', notifyLead: true });
  };

  const handleCancel = async () => {
    if (!selectedMeeting) return;

    await cancelMeeting.mutateAsync({
      id: selectedMeeting.id,
      data: cancelForm,
    });
    setShowCancelDialog(false);
    setCancelForm({ reason: '', notifyLead: true });
  };

  const handleComplete = async () => {
    if (!selectedMeeting) return;

    await completeMeeting.mutateAsync({
      id: selectedMeeting.id,
      ...completeForm,
    });
    setShowCompleteDialog(false);
    setCompleteForm({ outcome: 'COMPLETED', notes: '', nextSteps: '' });
  };

  const formatDateTime = (dateStr?: string) => {
    if (!dateStr) return '--';
    const date = new Date(dateStr);
    return date.toLocaleString(undefined, {
      weekday: 'short',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  const formatTime = (dateStr?: string) => {
    if (!dateStr) return '--:--';
    const date = new Date(dateStr);
    return date.toLocaleTimeString(undefined, { hour: '2-digit', minute: '2-digit' });
  };

  const MeetingCard = ({ meeting }: { meeting: SalesMeeting }) => {
    const meetingType = meeting.meetingType || meeting.type || 'DISCOVERY';
    const typeConfig = meetingTypeConfig[meetingType as keyof typeof meetingTypeConfig] || meetingTypeConfig.DISCOVERY;
    const statusInfo = statusConfig[meeting.status] || statusConfig.SCHEDULED;
    const TypeIcon = typeConfig.icon;
    const StatusIcon = statusInfo.icon;
    const scheduledAt = meeting.scheduledAt || meeting.scheduling?.startTime;
    const isPast = scheduledAt && new Date(scheduledAt) < new Date();
    const canComplete = meeting.status === 'CONFIRMED' || meeting.status === 'SCHEDULED';

    return (
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        exit={{ opacity: 0, y: -10 }}
        layout
      >
        <Card className={`hover:shadow-md transition-all ${isPast && meeting.status !== 'COMPLETED' ? 'opacity-60' : ''}`}>
          <CardContent className="p-4">
            <div className="flex items-start gap-4">
              {/* Meeting Type Icon */}
              <div className={`h-12 w-12 rounded-xl ${typeConfig.bgColor} flex items-center justify-center shrink-0`}>
                <TypeIcon className={`h-6 w-6 ${typeConfig.color}`} />
              </div>

              {/* Main Info */}
              <div className="flex-1 min-w-0">
                <div className="flex items-center gap-2 mb-1">
                  <h4 className="font-semibold truncate">{meeting.title}</h4>
                  <Badge className={`${statusInfo.bgColor} ${statusInfo.color} border-0`}>
                    <StatusIcon className="h-3 w-3 mr-1" />
                    {meeting.status?.replace(/_/g, ' ')}
                  </Badge>
                </div>
                <div className="flex items-center gap-3 text-sm text-muted-foreground mb-2">
                  <span className="flex items-center gap-1">
                    <Users className="h-3.5 w-3.5" />
                    {meeting.lead?.firstName} {meeting.lead?.lastName}
                  </span>
                  <span className="flex items-center gap-1">
                    <Clock className="h-3.5 w-3.5" />
                    {meeting.durationMinutes || meeting.scheduling?.durationMinutes || 30} min
                  </span>
                </div>
                <div className="flex items-center gap-2 text-sm">
                  <CalendarDays className="h-3.5 w-3.5 text-muted-foreground" />
                  <span className="font-medium">{formatDateTime(scheduledAt)}</span>
                  {(meeting.meetingUrl || meeting.location?.meetingUrl) && (
                    <a
                      href={meeting.meetingUrl || meeting.location?.meetingUrl || '#'}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="flex items-center gap-1 text-primary hover:underline"
                      onClick={(e) => e.stopPropagation()}
                    >
                      <Link2 className="h-3.5 w-3.5" />
                      Join
                    </a>
                  )}
                </div>
              </div>

              {/* Actions */}
              <div className="flex items-center gap-1 shrink-0">
                {canComplete && (
                  <Button
                    variant="outline"
                    size="sm"
                    onClick={() => {
                      setSelectedMeeting(meeting);
                      setShowCompleteDialog(true);
                    }}
                  >
                    <CheckCircle className="h-4 w-4 mr-1" />
                    Complete
                  </Button>
                )}
                <DropdownMenu>
                  <DropdownMenuTrigger asChild>
                    <Button variant="ghost" size="icon" className="h-8 w-8">
                      <MoreVertical className="h-4 w-4" />
                    </Button>
                  </DropdownMenuTrigger>
                  <DropdownMenuContent align="end">
                    <DropdownMenuLabel>Actions</DropdownMenuLabel>
                    <DropdownMenuSeparator />
                    {(meeting.meetingUrl || meeting.location?.meetingUrl) && (
                      <DropdownMenuItem onClick={() => window.open(meeting.meetingUrl || meeting.location?.meetingUrl || '#', '_blank')}>
                        <ExternalLink className="h-4 w-4 mr-2" />
                        Join Meeting
                      </DropdownMenuItem>
                    )}
                    <DropdownMenuItem onClick={() => {
                      if (meeting.meetingUrl) {
                        navigator.clipboard.writeText(meeting.meetingUrl);
                      }
                    }}>
                      <Copy className="h-4 w-4 mr-2" />
                      Copy Meeting Link
                    </DropdownMenuItem>
                    <DropdownMenuSeparator />
                    <DropdownMenuItem onClick={() => {
                      setSelectedMeeting(meeting);
                      setShowRescheduleDialog(true);
                    }}>
                      <RefreshCw className="h-4 w-4 mr-2" />
                      Reschedule
                    </DropdownMenuItem>
                    {canComplete && (
                      <DropdownMenuItem onClick={() => {
                        setSelectedMeeting(meeting);
                        setShowCompleteDialog(true);
                      }}>
                        <CheckCircle className="h-4 w-4 mr-2" />
                        Mark Complete
                      </DropdownMenuItem>
                    )}
                    <DropdownMenuSeparator />
                    <DropdownMenuItem
                      className="text-red-600"
                      onClick={() => {
                        setSelectedMeeting(meeting);
                        setShowCancelDialog(true);
                      }}
                    >
                      <XCircle className="h-4 w-4 mr-2" />
                      Cancel
                    </DropdownMenuItem>
                  </DropdownMenuContent>
                </DropdownMenu>
              </div>
            </div>
          </CardContent>
        </Card>
      </motion.div>
    );
  };

  // Group meetings by date
  const groupedMeetings = useMemo(() => {
    const grouped: Record<string, SalesMeeting[]> = {};
    const filteredMeetings = meetings.filter((m) =>
      searchQuery
        ? (m.title || '').toLowerCase().includes(searchQuery.toLowerCase()) ||
          m.lead?.firstName?.toLowerCase().includes(searchQuery.toLowerCase()) ||
          m.lead?.lastName?.toLowerCase().includes(searchQuery.toLowerCase())
        : true
    );

    filteredMeetings.forEach((meeting) => {
      const meetingDate = meeting.scheduledAt || meeting.scheduling?.startTime;
      if (meetingDate) {
        const date = new Date(meetingDate).toLocaleDateString();
        if (!grouped[date]) grouped[date] = [];
        grouped[date].push(meeting);
      }
    });

    return grouped;
  }, [meetings, searchQuery]);

  return (
    <PageLayout
      title="Meeting Scheduler"
      description="Schedule and manage sales meetings with leads"
      actions={
        <div className="flex items-center gap-2">
          <Button variant="outline" onClick={() => refetchMeetings()}>
            <RefreshCw className="h-4 w-4 mr-2" />
            Refresh
          </Button>
          <Button
            onClick={() => setShowCreateDialog(true)}
            className="gap-2 bg-gradient-to-r from-purple-500 to-indigo-500 hover:from-purple-600 hover:to-indigo-600"
          >
            <Plus className="h-4 w-4" />
            Schedule Meeting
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
              <CalendarClock className="h-5 w-5 text-blue-600 dark:text-blue-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">{todayMeetings?.length || 0}</p>
              <p className="text-sm text-muted-foreground">Today</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-purple-100 dark:bg-purple-900/30">
              <CalendarDays className="h-5 w-5 text-purple-600 dark:text-purple-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">{upcomingMeetings?.length || 0}</p>
              <p className="text-sm text-muted-foreground">Upcoming (14d)</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-green-100 dark:bg-green-900/30">
              <CalendarCheck className="h-5 w-5 text-green-600 dark:text-green-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">
                {meetings.filter((m) => m.status === 'COMPLETED').length}
              </p>
              <p className="text-sm text-muted-foreground">Completed</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-orange-100 dark:bg-orange-900/30">
              <AlertCircle className="h-5 w-5 text-orange-600 dark:text-orange-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">
                {meetings.filter((m) => m.status === 'NO_SHOW').length}
              </p>
              <p className="text-sm text-muted-foreground">No Shows</p>
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Main Content */}
      <div className="grid gap-6 lg:grid-cols-4">
        {/* Calendar */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.1 }}
        >
          <Card>
            <CardHeader className="pb-2">
              <CardTitle className="text-base">Calendar</CardTitle>
            </CardHeader>
            <CardContent>
              <CalendarComponent
                mode="single"
                selected={selectedDate}
                onSelect={setSelectedDate}
                className="rounded-md border"
              />
              {selectedDate && (
                <div className="mt-4">
                  <h4 className="text-sm font-medium mb-2">
                    Available Slots - {selectedDate.toLocaleDateString()}
                  </h4>
                  {availabilityLoading ? (
                    <div className="space-y-2">
                      {Array.from({ length: 3 }).map((_, i) => (
                        <Skeleton key={i} className="h-8 w-full" />
                      ))}
                    </div>
                  ) : availability?.slots && availability.slots.length > 0 ? (
                    <div className="space-y-1.5 max-h-32 overflow-y-auto">
                      {availability.slots.slice(0, 6).map((slot, index) => (
                        <Button
                          key={index}
                          variant="outline"
                          size="sm"
                          className="w-full justify-start"
                          onClick={() => {
                            setNewMeeting({
                              ...newMeeting,
                              scheduledAt: slot.startTime,
                            });
                            setShowCreateDialog(true);
                          }}
                        >
                          <Clock className="h-3.5 w-3.5 mr-2" />
                          {formatTime(slot.startTime)} - {formatTime(slot.endTime)}
                        </Button>
                      ))}
                    </div>
                  ) : (
                    <p className="text-sm text-muted-foreground">No available slots</p>
                  )}
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>

        {/* Meetings List */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.2 }}
          className="lg:col-span-3"
        >
          <Card>
            <CardHeader className="pb-3">
              <div className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between">
                <Tabs value={activeTab} onValueChange={setActiveTab}>
                  <TabsList>
                    <TabsTrigger value="today" className="gap-1">
                      <CalendarClock className="h-4 w-4" />
                      Today
                    </TabsTrigger>
                    <TabsTrigger value="upcoming" className="gap-1">
                      <CalendarDays className="h-4 w-4" />
                      Upcoming
                    </TabsTrigger>
                    <TabsTrigger value="all" className="gap-1">
                      <Calendar className="h-4 w-4" />
                      All
                    </TabsTrigger>
                  </TabsList>
                </Tabs>
                <div className="relative md:w-64">
                  <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
                  <Input
                    placeholder="Search meetings..."
                    value={searchQuery}
                    onChange={(e) => setSearchQuery(e.target.value)}
                    className="pl-9"
                  />
                </div>
              </div>
            </CardHeader>
            <CardContent>
              {activeTab === 'today' && (
                <>
                  {todayLoading ? (
                    <div className="space-y-3">
                      {Array.from({ length: 3 }).map((_, i) => (
                        <Card key={i}>
                          <CardContent className="p-4 flex items-center gap-4">
                            <Skeleton className="h-12 w-12 rounded-xl" />
                            <div className="flex-1 space-y-2">
                              <Skeleton className="h-4 w-48" />
                              <Skeleton className="h-3 w-32" />
                            </div>
                          </CardContent>
                        </Card>
                      ))}
                    </div>
                  ) : todayMeetings && todayMeetings.length > 0 ? (
                    <div className="space-y-3">
                      <AnimatePresence mode="popLayout">
                        {todayMeetings.map((meeting) => (
                          <MeetingCard key={meeting.id} meeting={meeting} />
                        ))}
                      </AnimatePresence>
                    </div>
                  ) : (
                    <div className="text-center py-12">
                      <CalendarClock className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
                      <p className="text-muted-foreground mb-4">No meetings scheduled for today</p>
                      <Button onClick={() => setShowCreateDialog(true)}>
                        <Plus className="h-4 w-4 mr-2" />
                        Schedule a Meeting
                      </Button>
                    </div>
                  )}
                </>
              )}

              {activeTab === 'upcoming' && (
                <>
                  {upcomingLoading ? (
                    <div className="space-y-3">
                      {Array.from({ length: 5 }).map((_, i) => (
                        <Card key={i}>
                          <CardContent className="p-4 flex items-center gap-4">
                            <Skeleton className="h-12 w-12 rounded-xl" />
                            <div className="flex-1 space-y-2">
                              <Skeleton className="h-4 w-48" />
                              <Skeleton className="h-3 w-32" />
                            </div>
                          </CardContent>
                        </Card>
                      ))}
                    </div>
                  ) : upcomingMeetings && upcomingMeetings.length > 0 ? (
                    <div className="space-y-3">
                      <AnimatePresence mode="popLayout">
                        {upcomingMeetings.map((meeting) => (
                          <MeetingCard key={meeting.id} meeting={meeting} />
                        ))}
                      </AnimatePresence>
                    </div>
                  ) : (
                    <div className="text-center py-12">
                      <CalendarDays className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
                      <p className="text-muted-foreground mb-4">No upcoming meetings</p>
                      <Button onClick={() => setShowCreateDialog(true)}>
                        <Plus className="h-4 w-4 mr-2" />
                        Schedule a Meeting
                      </Button>
                    </div>
                  )}
                </>
              )}

              {activeTab === 'all' && (
                <>
                  {meetingsLoading ? (
                    <div className="space-y-3">
                      {Array.from({ length: 5 }).map((_, i) => (
                        <Card key={i}>
                          <CardContent className="p-4 flex items-center gap-4">
                            <Skeleton className="h-12 w-12 rounded-xl" />
                            <div className="flex-1 space-y-2">
                              <Skeleton className="h-4 w-48" />
                              <Skeleton className="h-3 w-32" />
                            </div>
                          </CardContent>
                        </Card>
                      ))}
                    </div>
                  ) : Object.keys(groupedMeetings).length > 0 ? (
                    <div className="space-y-6">
                      {Object.entries(groupedMeetings).map(([date, dateMeetings]) => (
                        <div key={date}>
                          <h4 className="text-sm font-medium text-muted-foreground mb-3">{date}</h4>
                          <div className="space-y-3">
                            <AnimatePresence mode="popLayout">
                              {dateMeetings.map((meeting) => (
                                <MeetingCard key={meeting.id} meeting={meeting} />
                              ))}
                            </AnimatePresence>
                          </div>
                        </div>
                      ))}
                    </div>
                  ) : (
                    <div className="text-center py-12">
                      <Calendar className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
                      <p className="text-muted-foreground mb-4">No meetings found</p>
                      <Button onClick={() => setShowCreateDialog(true)}>
                        <Plus className="h-4 w-4 mr-2" />
                        Schedule Your First Meeting
                      </Button>
                    </div>
                  )}
                </>
              )}
            </CardContent>
          </Card>
        </motion.div>
      </div>

      {/* Create Meeting Dialog */}
      <Dialog open={showCreateDialog} onOpenChange={setShowCreateDialog}>
        <DialogContent className="sm:max-w-[500px]">
          <DialogHeader>
            <DialogTitle>Schedule Meeting</DialogTitle>
            <DialogDescription>
              Set up a meeting with a lead.
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div className="space-y-2">
              <Label>Lead *</Label>
              <Select
                value={newMeeting.leadId?.toString() || ''}
                onValueChange={(value) => setNewMeeting({ ...newMeeting, leadId: parseInt(value) })}
              >
                <SelectTrigger>
                  <SelectValue placeholder="Select a lead..." />
                </SelectTrigger>
                <SelectContent>
                  {hotLeads?.map((lead) => (
                    <SelectItem key={lead.id} value={lead.id.toString()}>
                      {lead.firstName} {lead.lastName} ({lead.company || lead.email})
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
            <div className="space-y-2">
              <Label htmlFor="title">Meeting Title *</Label>
              <Input
                id="title"
                value={newMeeting.title}
                onChange={(e) => setNewMeeting({ ...newMeeting, title: e.target.value })}
                placeholder="Product Demo"
              />
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label>Meeting Type</Label>
                <Select
                  value={newMeeting.meetingType}
                  onValueChange={(value: 'VIDEO_CALL' | 'PHONE_CALL' | 'IN_PERSON') =>
                    setNewMeeting({ ...newMeeting, meetingType: value })
                  }
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="VIDEO_CALL">
                      <span className="flex items-center gap-2">
                        <Video className="h-4 w-4" />
                        Video Call
                      </span>
                    </SelectItem>
                    <SelectItem value="PHONE_CALL">
                      <span className="flex items-center gap-2">
                        <Phone className="h-4 w-4" />
                        Phone Call
                      </span>
                    </SelectItem>
                    <SelectItem value="IN_PERSON">
                      <span className="flex items-center gap-2">
                        <MapPin className="h-4 w-4" />
                        In Person
                      </span>
                    </SelectItem>
                  </SelectContent>
                </Select>
              </div>
              <div className="space-y-2">
                <Label>Duration</Label>
                <Select
                  value={newMeeting.durationMinutes.toString()}
                  onValueChange={(value) => setNewMeeting({ ...newMeeting, durationMinutes: parseInt(value) })}
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="15">15 minutes</SelectItem>
                    <SelectItem value="30">30 minutes</SelectItem>
                    <SelectItem value="45">45 minutes</SelectItem>
                    <SelectItem value="60">1 hour</SelectItem>
                    <SelectItem value="90">1.5 hours</SelectItem>
                  </SelectContent>
                </Select>
              </div>
            </div>
            <div className="space-y-2">
              <Label htmlFor="scheduledAt">Date & Time *</Label>
              <Input
                id="scheduledAt"
                type="datetime-local"
                value={newMeeting.scheduledAt}
                onChange={(e) => setNewMeeting({ ...newMeeting, scheduledAt: e.target.value })}
              />
            </div>
            {newMeeting.meetingType === 'VIDEO_CALL' && (
              <div className="space-y-2">
                <Label htmlFor="meetingUrl">Meeting URL</Label>
                <Input
                  id="meetingUrl"
                  value={newMeeting.meetingUrl}
                  onChange={(e) => setNewMeeting({ ...newMeeting, meetingUrl: e.target.value })}
                  placeholder="https://meet.google.com/..."
                />
              </div>
            )}
            {newMeeting.meetingType === 'IN_PERSON' && (
              <div className="space-y-2">
                <Label htmlFor="location">Location</Label>
                <Input
                  id="location"
                  value={newMeeting.location}
                  onChange={(e) => setNewMeeting({ ...newMeeting, location: e.target.value })}
                  placeholder="123 Main St, City"
                />
              </div>
            )}
            <div className="space-y-2">
              <Label htmlFor="notes">Notes</Label>
              <Textarea
                id="notes"
                value={newMeeting.notes}
                onChange={(e) => setNewMeeting({ ...newMeeting, notes: e.target.value })}
                placeholder="Meeting agenda, talking points..."
                rows={3}
              />
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowCreateDialog(false)}>
              Cancel
            </Button>
            <Button
              onClick={handleCreateMeeting}
              disabled={!newMeeting.leadId || !newMeeting.title || !newMeeting.scheduledAt || createMeeting.isPending}
              className="bg-gradient-to-r from-purple-500 to-indigo-500 hover:from-purple-600 hover:to-indigo-600"
            >
              <Plus className="h-4 w-4 mr-2" />
              Schedule Meeting
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Reschedule Dialog */}
      <Dialog open={showRescheduleDialog} onOpenChange={setShowRescheduleDialog}>
        <DialogContent className="sm:max-w-[400px]">
          <DialogHeader>
            <DialogTitle>Reschedule Meeting</DialogTitle>
            <DialogDescription>
              {selectedMeeting?.title}
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div className="space-y-2">
              <Label htmlFor="newScheduledAt">New Date & Time *</Label>
              <Input
                id="newScheduledAt"
                type="datetime-local"
                value={rescheduleForm.newScheduledAt}
                onChange={(e) => setRescheduleForm({ ...rescheduleForm, newScheduledAt: e.target.value })}
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="reason">Reason</Label>
              <Textarea
                id="reason"
                value={rescheduleForm.reason}
                onChange={(e) => setRescheduleForm({ ...rescheduleForm, reason: e.target.value })}
                placeholder="Optional reason for rescheduling..."
                rows={2}
              />
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowRescheduleDialog(false)}>
              Cancel
            </Button>
            <Button
              onClick={handleReschedule}
              disabled={!rescheduleForm.newScheduledAt || rescheduleMeeting.isPending}
            >
              <RefreshCw className="h-4 w-4 mr-2" />
              Reschedule
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Cancel Dialog */}
      <Dialog open={showCancelDialog} onOpenChange={setShowCancelDialog}>
        <DialogContent className="sm:max-w-[400px]">
          <DialogHeader>
            <DialogTitle>Cancel Meeting</DialogTitle>
            <DialogDescription>
              Are you sure you want to cancel this meeting?
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div className="space-y-2">
              <Label htmlFor="cancelReason">Reason</Label>
              <Textarea
                id="cancelReason"
                value={cancelForm.reason}
                onChange={(e) => setCancelForm({ ...cancelForm, reason: e.target.value })}
                placeholder="Optional reason for cancellation..."
                rows={2}
              />
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowCancelDialog(false)}>
              Keep Meeting
            </Button>
            <Button
              variant="destructive"
              onClick={handleCancel}
              disabled={cancelMeeting.isPending}
            >
              <XCircle className="h-4 w-4 mr-2" />
              Cancel Meeting
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Complete Dialog */}
      <Dialog open={showCompleteDialog} onOpenChange={setShowCompleteDialog}>
        <DialogContent className="sm:max-w-[400px]">
          <DialogHeader>
            <DialogTitle>Complete Meeting</DialogTitle>
            <DialogDescription>
              Record the outcome of this meeting.
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div className="space-y-2">
              <Label>Outcome</Label>
              <Select
                value={completeForm.outcome}
                onValueChange={(value) => setCompleteForm({ ...completeForm, outcome: value })}
              >
                <SelectTrigger>
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="COMPLETED">Completed Successfully</SelectItem>
                  <SelectItem value="INTERESTED">Lead Interested</SelectItem>
                  <SelectItem value="FOLLOW_UP_NEEDED">Follow Up Needed</SelectItem>
                  <SelectItem value="NOT_INTERESTED">Not Interested</SelectItem>
                  <SelectItem value="NO_SHOW">No Show</SelectItem>
                </SelectContent>
              </Select>
            </div>
            <div className="space-y-2">
              <Label htmlFor="completeNotes">Notes</Label>
              <Textarea
                id="completeNotes"
                value={completeForm.notes}
                onChange={(e) => setCompleteForm({ ...completeForm, notes: e.target.value })}
                placeholder="Key takeaways, discussion points..."
                rows={3}
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="nextSteps">Next Steps</Label>
              <Textarea
                id="nextSteps"
                value={completeForm.nextSteps}
                onChange={(e) => setCompleteForm({ ...completeForm, nextSteps: e.target.value })}
                placeholder="Follow-up actions..."
                rows={2}
              />
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowCompleteDialog(false)}>
              Cancel
            </Button>
            <Button
              onClick={handleComplete}
              disabled={completeMeeting.isPending}
              className="bg-gradient-to-r from-green-500 to-emerald-500 hover:from-green-600 hover:to-emerald-600"
            >
              <CheckCircle className="h-4 w-4 mr-2" />
              Complete
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </PageLayout>
  );
}
