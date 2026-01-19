'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { PageLayout } from '@/components/layouts/page-layout';
import { Badge } from '@/components/ui/badge';
import { Progress } from '@/components/ui/progress';
import { Skeleton } from '@/components/ui/skeleton';
import {
  Phone,
  Mail,
  Calendar,
  Users,
  Target,
  TrendingUp,
  ArrowRight,
  Plus,
  Clock,
  CheckCircle,
  AlertCircle,
  Flame,
  Zap,
  BarChart3,
  ShieldCheck,
  Bot,
  FileText,
  Headphones,
  Mic,
  PhoneCall,
  PhoneOff,
  DollarSign,
  UserPlus,
} from 'lucide-react';
import { useRouter } from 'next/navigation';
import {
  useSalesDashboard,
  useSalesFunnel,
  useHotLeads,
  useActiveCalls,
  useTodaysMeetings,
  useTopPerformingAgents,
} from '@/hooks/useSales';

export default function SalesDashboardPage() {
  const router = useRouter();
  const [period, setPeriod] = useState('7d');

  const { data: dashboard, isLoading: dashboardLoading } = useSalesDashboard(period);
  const { data: funnel, isLoading: funnelLoading } = useSalesFunnel(period);
  const { data: hotLeads, isLoading: hotLeadsLoading } = useHotLeads(5);
  const { data: activeCalls, isLoading: activeCallsLoading } = useActiveCalls();
  const { data: todayMeetings, isLoading: meetingsLoading } = useTodaysMeetings();
  const { data: topAgents, isLoading: agentsLoading } = useTopPerformingAgents(3);

  const quickActions = [
    {
      id: 'lead-intelligence',
      title: 'Lead Intelligence',
      description: 'Import, validate, and score leads with AI',
      icon: Target,
      color: 'from-blue-500 to-cyan-500',
      bgColor: 'bg-gradient-to-br from-blue-50 to-cyan-50 dark:from-blue-950/30 dark:to-cyan-950/30',
      href: '/sales/lead-intelligence',
      recommended: true,
    },
    {
      id: 'voice-agents',
      title: 'Voice Agent Studio',
      description: 'Create and manage AI voice agents',
      icon: Bot,
      color: 'from-purple-500 to-indigo-500',
      bgColor: 'bg-gradient-to-br from-purple-50 to-indigo-50 dark:from-purple-950/30 dark:to-indigo-950/30',
      href: '/sales/voice-agents',
    },
    {
      id: 'call-center',
      title: 'Call Center',
      description: 'Monitor calls and manage queue',
      icon: Headphones,
      color: 'from-green-500 to-emerald-500',
      bgColor: 'bg-gradient-to-br from-green-50 to-emerald-50 dark:from-green-950/30 dark:to-emerald-950/30',
      href: '/sales/call-center',
    },
    {
      id: 'email-sequences',
      title: 'Email Sequences',
      description: 'Automated multi-touch campaigns',
      icon: Mail,
      color: 'from-orange-500 to-amber-500',
      bgColor: 'bg-gradient-to-br from-orange-50 to-amber-50 dark:from-orange-950/30 dark:to-amber-950/30',
      href: '/sales/email-sequences',
    },
  ];

  const priorityColors: Record<string, string> = {
    HOT: 'bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-400',
    WARM: 'bg-orange-100 text-orange-700 dark:bg-orange-900/30 dark:text-orange-400',
    COLD: 'bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-400',
  };

  const statusColors: Record<string, string> = {
    NEW: 'bg-purple-100 text-purple-700 dark:bg-purple-900/30 dark:text-purple-400',
    CONTACTED: 'bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-400',
    QUALIFIED: 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400',
    MEETING_SCHEDULED: 'bg-cyan-100 text-cyan-700 dark:bg-cyan-900/30 dark:text-cyan-400',
    NEGOTIATION: 'bg-amber-100 text-amber-700 dark:bg-amber-900/30 dark:text-amber-400',
    WON: 'bg-emerald-100 text-emerald-700 dark:bg-emerald-900/30 dark:text-emerald-400',
    LOST: 'bg-gray-100 text-gray-700 dark:bg-gray-800 dark:text-gray-300',
  };

  const callStatusColors: Record<string, string> = {
    IN_PROGRESS: 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400',
    RINGING: 'bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-400',
    ON_HOLD: 'bg-yellow-100 text-yellow-700 dark:bg-yellow-900/30 dark:text-yellow-400',
    COMPLETED: 'bg-gray-100 text-gray-700 dark:bg-gray-800 dark:text-gray-300',
  };

  return (
    <PageLayout
      title="AI Sales Engine"
      description="Autonomous sales with AI voice agents, smart lead scoring, and intelligent outreach"
      actions={
        <div className="flex items-center gap-2">
          <select
            value={period}
            onChange={(e) => setPeriod(e.target.value)}
            className="h-9 rounded-md border bg-background px-3 text-sm"
          >
            <option value="7d">Last 7 days</option>
            <option value="30d">Last 30 days</option>
            <option value="90d">Last 90 days</option>
          </select>
          <Button
            onClick={() => router.push('/sales/lead-intelligence')}
            className="gap-2 bg-gradient-to-r from-blue-500 to-cyan-500 hover:from-blue-600 hover:to-cyan-600"
          >
            <Plus className="h-4 w-4" />
            Add Leads
          </Button>
        </div>
      }
    >
      {/* Stats Overview */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        className="grid gap-4 md:grid-cols-5"
      >
        {dashboardLoading ? (
          Array.from({ length: 5 }).map((_, i) => (
            <Card key={i}>
              <CardContent className="p-4">
                <Skeleton className="h-8 w-24 mb-2" />
                <Skeleton className="h-4 w-16" />
              </CardContent>
            </Card>
          ))
        ) : (
          <>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-blue-100 dark:bg-blue-900/30">
                    <Users className="h-5 w-5 text-blue-600 dark:text-blue-400" />
                  </div>
                  <div>
                    <p className="text-2xl font-bold">{dashboard?.totalLeads || 0}</p>
                    <p className="text-sm text-muted-foreground">Total Leads</p>
                  </div>
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-red-100 dark:bg-red-900/30">
                    <Flame className="h-5 w-5 text-red-600 dark:text-red-400" />
                  </div>
                  <div>
                    <p className="text-2xl font-bold">{dashboard?.hotLeads || 0}</p>
                    <p className="text-sm text-muted-foreground">Hot Leads</p>
                  </div>
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-green-100 dark:bg-green-900/30">
                    <PhoneCall className="h-5 w-5 text-green-600 dark:text-green-400" />
                  </div>
                  <div>
                    <p className="text-2xl font-bold">{dashboard?.totalCalls || 0}</p>
                    <p className="text-sm text-muted-foreground">Total Calls</p>
                  </div>
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-purple-100 dark:bg-purple-900/30">
                    <Calendar className="h-5 w-5 text-purple-600 dark:text-purple-400" />
                  </div>
                  <div>
                    <p className="text-2xl font-bold">{dashboard?.meetingsBooked || 0}</p>
                    <p className="text-sm text-muted-foreground">Meetings Booked</p>
                  </div>
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-emerald-100 dark:bg-emerald-900/30">
                    <DollarSign className="h-5 w-5 text-emerald-600 dark:text-emerald-400" />
                  </div>
                  <div>
                    <p className="text-2xl font-bold">{dashboard?.dealsWon || 0}</p>
                    <p className="text-sm text-muted-foreground">Deals Won</p>
                  </div>
                </div>
              </CardContent>
            </Card>
          </>
        )}
      </motion.div>

      {/* Quick Actions */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="grid gap-4 md:grid-cols-4"
      >
        {quickActions.map((action, index) => (
          <motion.div
            key={action.id}
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 + index * 0.05 }}
          >
            <Card
              className={`cursor-pointer hover:shadow-lg transition-all duration-300 ${action.bgColor} border-0 group relative`}
              onClick={() => router.push(action.href)}
            >
              {action.recommended && (
                <div className="absolute top-2 right-2">
                  <Badge className="bg-gradient-to-r from-blue-500 to-cyan-500 text-white border-0">
                    <Zap className="h-3 w-3 mr-1" />
                    Start Here
                  </Badge>
                </div>
              )}
              <CardContent className="p-5">
                <div className={`flex h-12 w-12 items-center justify-center rounded-xl bg-gradient-to-br ${action.color} mb-3 shadow-lg shadow-black/10`}>
                  <action.icon className="h-6 w-6 text-white" />
                </div>
                <h3 className="font-semibold text-lg mb-1">{action.title}</h3>
                <p className="text-sm text-muted-foreground">{action.description}</p>
                <div className="flex items-center mt-3 text-sm font-medium text-primary opacity-0 group-hover:opacity-100 transition-opacity">
                  Get started
                  <ArrowRight className="h-4 w-4 ml-1 group-hover:translate-x-1 transition-transform" />
                </div>
              </CardContent>
            </Card>
          </motion.div>
        ))}
      </motion.div>

      {/* Sales Funnel & Hot Leads */}
      <div className="grid gap-6 lg:grid-cols-3">
        {/* Sales Funnel */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.2 }}
          className="lg:col-span-2"
        >
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <TrendingUp className="h-5 w-5" />
                Sales Funnel
              </CardTitle>
              <CardDescription>Lead progression through stages</CardDescription>
            </CardHeader>
            <CardContent>
              {funnelLoading ? (
                <div className="space-y-4">
                  {Array.from({ length: 5 }).map((_, i) => (
                    <div key={i} className="flex items-center gap-4">
                      <Skeleton className="h-4 w-24" />
                      <Skeleton className="h-4 flex-1" />
                      <Skeleton className="h-4 w-16" />
                    </div>
                  ))}
                </div>
              ) : funnel?.stages && funnel.stages.length > 0 ? (
                <div className="space-y-4">
                  {funnel.stages.map((stage, index) => {
                    const maxCount = Math.max(...funnel.stages.map((s) => s.count));
                    const percentage = maxCount > 0 ? (stage.count / maxCount) * 100 : 0;
                    const conversionRate = stage.conversionRate || 0;

                    const stageName = stage.stage || stage.name;

                    return (
                      <div key={stageName} className="space-y-1.5">
                        <div className="flex items-center justify-between text-sm">
                          <span className="font-medium">{(stageName || '').replace(/_/g, ' ')}</span>
                          <div className="flex items-center gap-3">
                            <span className="text-muted-foreground">{stage.count} leads</span>
                            {index > 0 && (
                              <Badge variant="outline" className="text-xs">
                                {conversionRate.toFixed(1)}% conv
                              </Badge>
                            )}
                          </div>
                        </div>
                        <Progress value={percentage} className="h-2" />
                      </div>
                    );
                  })}
                  {funnel.overallConversionRate !== undefined && (
                    <div className="pt-4 border-t flex items-center justify-between">
                      <span className="text-sm font-medium">Overall Conversion Rate</span>
                      <Badge className="bg-gradient-to-r from-green-500 to-emerald-500 text-white border-0">
                        {funnel.overallConversionRate.toFixed(1)}%
                      </Badge>
                    </div>
                  )}
                </div>
              ) : (
                <div className="text-center py-8">
                  <TrendingUp className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
                  <p className="text-muted-foreground mb-4">No funnel data yet</p>
                  <Button onClick={() => router.push('/sales/lead-intelligence')}>
                    <Plus className="h-4 w-4 mr-2" />
                    Import Leads
                  </Button>
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>

        {/* Hot Leads */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.3 }}
        >
          <Card>
            <CardHeader className="flex flex-row items-center justify-between">
              <div>
                <CardTitle className="flex items-center gap-2">
                  <Flame className="h-5 w-5 text-red-500" />
                  Hot Leads
                </CardTitle>
                <CardDescription>High priority prospects</CardDescription>
              </div>
              <Button variant="outline" size="sm" onClick={() => router.push('/sales/lead-intelligence')}>
                View All
              </Button>
            </CardHeader>
            <CardContent>
              {hotLeadsLoading ? (
                <div className="space-y-3">
                  {Array.from({ length: 4 }).map((_, i) => (
                    <div key={i} className="flex items-center gap-3">
                      <Skeleton className="h-10 w-10 rounded-full" />
                      <div className="flex-1 space-y-1">
                        <Skeleton className="h-4 w-32" />
                        <Skeleton className="h-3 w-24" />
                      </div>
                    </div>
                  ))}
                </div>
              ) : hotLeads && hotLeads.length > 0 ? (
                <div className="space-y-3">
                  {hotLeads.map((lead) => (
                    <div
                      key={lead.id}
                      className="flex items-center gap-3 p-2 rounded-lg hover:bg-muted/50 cursor-pointer transition-colors"
                      onClick={() => router.push(`/sales/lead-intelligence/${lead.id}`)}
                    >
                      <div className="h-10 w-10 rounded-full bg-gradient-to-br from-red-500 to-orange-500 flex items-center justify-center text-white font-medium text-sm">
                        {lead.firstName?.[0]}{lead.lastName?.[0]}
                      </div>
                      <div className="flex-1 min-w-0">
                        <div className="flex items-center gap-2">
                          <span className="font-medium truncate">
                            {lead.firstName} {lead.lastName}
                          </span>
                          <Badge className={priorityColors[lead.priority] || priorityColors.COLD}>
                            {lead.priority}
                          </Badge>
                        </div>
                        <p className="text-xs text-muted-foreground truncate">
                          {lead.company || lead.email}
                        </p>
                      </div>
                      <div className="text-right">
                        <p className="text-sm font-medium">{lead.leadScore || 0}</p>
                        <p className="text-xs text-muted-foreground">Score</p>
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="text-center py-6">
                  <Target className="h-8 w-8 text-muted-foreground mx-auto mb-2" />
                  <p className="text-sm text-muted-foreground">No hot leads yet</p>
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>
      </div>

      {/* Active Calls & Today's Meetings */}
      <div className="grid gap-6 lg:grid-cols-2">
        {/* Active Calls */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.4 }}
        >
          <Card>
            <CardHeader className="flex flex-row items-center justify-between">
              <div>
                <CardTitle className="flex items-center gap-2">
                  <Phone className="h-5 w-5 text-green-500" />
                  Active Calls
                </CardTitle>
                <CardDescription>Currently in progress</CardDescription>
              </div>
              <Button variant="outline" size="sm" onClick={() => router.push('/sales/call-center')}>
                Call Center
              </Button>
            </CardHeader>
            <CardContent>
              {activeCallsLoading ? (
                <div className="space-y-3">
                  {Array.from({ length: 2 }).map((_, i) => (
                    <div key={i} className="flex items-center gap-3">
                      <Skeleton className="h-10 w-10 rounded-lg" />
                      <div className="flex-1 space-y-1">
                        <Skeleton className="h-4 w-32" />
                        <Skeleton className="h-3 w-24" />
                      </div>
                    </div>
                  ))}
                </div>
              ) : activeCalls && activeCalls.length > 0 ? (
                <div className="space-y-3">
                  {activeCalls.map((call) => (
                    <div
                      key={call.id}
                      className="flex items-center gap-3 p-3 rounded-lg bg-green-50 dark:bg-green-900/20 border border-green-200 dark:border-green-800"
                    >
                      <div className="h-10 w-10 rounded-lg bg-green-100 dark:bg-green-900/30 flex items-center justify-center">
                        <PhoneCall className="h-5 w-5 text-green-600 dark:text-green-400 animate-pulse" />
                      </div>
                      <div className="flex-1 min-w-0">
                        <div className="flex items-center gap-2">
                          <span className="font-medium">
                            {call.lead?.firstName} {call.lead?.lastName}
                          </span>
                          <Badge className={callStatusColors[call.status] || callStatusColors.IN_PROGRESS}>
                            {call.status?.replace(/_/g, ' ')}
                          </Badge>
                        </div>
                        <p className="text-xs text-muted-foreground">
                          Agent: {call.voiceAgent?.name || 'Unknown'}
                        </p>
                      </div>
                      <div className="text-right">
                        <p className="text-sm font-medium flex items-center gap-1">
                          <Clock className="h-3 w-3" />
                          {call.durationSeconds ? `${Math.floor(call.durationSeconds / 60)}:${(call.durationSeconds % 60).toString().padStart(2, '0')}` : '0:00'}
                        </p>
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="text-center py-6">
                  <PhoneOff className="h-8 w-8 text-muted-foreground mx-auto mb-2" />
                  <p className="text-sm text-muted-foreground">No active calls</p>
                  <Button
                    variant="outline"
                    size="sm"
                    className="mt-3"
                    onClick={() => router.push('/sales/call-center')}
                  >
                    Start Calling
                  </Button>
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>

        {/* Today's Meetings */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.5 }}
        >
          <Card>
            <CardHeader className="flex flex-row items-center justify-between">
              <div>
                <CardTitle className="flex items-center gap-2">
                  <Calendar className="h-5 w-5 text-purple-500" />
                  Today's Meetings
                </CardTitle>
                <CardDescription>Scheduled for today</CardDescription>
              </div>
              <Button variant="outline" size="sm" onClick={() => router.push('/sales/meeting-scheduler')}>
                All Meetings
              </Button>
            </CardHeader>
            <CardContent>
              {meetingsLoading ? (
                <div className="space-y-3">
                  {Array.from({ length: 3 }).map((_, i) => (
                    <div key={i} className="flex items-center gap-3">
                      <Skeleton className="h-10 w-10 rounded-lg" />
                      <div className="flex-1 space-y-1">
                        <Skeleton className="h-4 w-32" />
                        <Skeleton className="h-3 w-24" />
                      </div>
                    </div>
                  ))}
                </div>
              ) : todayMeetings && todayMeetings.length > 0 ? (
                <div className="space-y-3">
                  {todayMeetings.map((meeting) => {
                    const startTime = meeting.scheduledAt ? new Date(meeting.scheduledAt) : null;
                    const timeStr = startTime ? startTime.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }) : '--:--';

                    return (
                      <div
                        key={meeting.id}
                        className="flex items-center gap-3 p-2 rounded-lg hover:bg-muted/50 cursor-pointer transition-colors"
                        onClick={() => router.push(`/sales/meeting-scheduler/${meeting.id}`)}
                      >
                        <div className="h-10 w-10 rounded-lg bg-purple-100 dark:bg-purple-900/30 flex items-center justify-center">
                          <Clock className="h-5 w-5 text-purple-600 dark:text-purple-400" />
                        </div>
                        <div className="flex-1 min-w-0">
                          <div className="flex items-center gap-2">
                            <span className="font-medium truncate">{meeting.title}</span>
                            <Badge variant="outline" className="text-xs">
                              {meeting.meetingType?.replace(/_/g, ' ')}
                            </Badge>
                          </div>
                          <p className="text-xs text-muted-foreground">
                            {meeting.lead?.firstName} {meeting.lead?.lastName}
                          </p>
                        </div>
                        <div className="text-right">
                          <p className="text-sm font-medium">{timeStr}</p>
                          <p className="text-xs text-muted-foreground">
                            {meeting.durationMinutes}min
                          </p>
                        </div>
                      </div>
                    );
                  })}
                </div>
              ) : (
                <div className="text-center py-6">
                  <Calendar className="h-8 w-8 text-muted-foreground mx-auto mb-2" />
                  <p className="text-sm text-muted-foreground">No meetings today</p>
                  <Button
                    variant="outline"
                    size="sm"
                    className="mt-3"
                    onClick={() => router.push('/sales/meeting-scheduler')}
                  >
                    Schedule Meeting
                  </Button>
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>
      </div>

      {/* Bottom Actions */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.6 }}
        className="grid gap-4 md:grid-cols-4"
      >
        <Card
          className="cursor-pointer hover:shadow-md transition-all group"
          onClick={() => router.push('/sales/meeting-scheduler')}
        >
          <CardContent className="p-4 flex items-center gap-4">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-purple-100 dark:bg-purple-900/30">
              <Calendar className="h-5 w-5 text-purple-600 dark:text-purple-400" />
            </div>
            <div className="flex-1">
              <h4 className="font-medium group-hover:text-primary transition-colors">
                Meeting Scheduler
              </h4>
              <p className="text-sm text-muted-foreground">
                Manage appointments
              </p>
            </div>
            <ArrowRight className="h-4 w-4 text-muted-foreground group-hover:translate-x-1 transition-transform" />
          </CardContent>
        </Card>

        <Card
          className="cursor-pointer hover:shadow-md transition-all group"
          onClick={() => router.push('/sales/voice-agents/scripts')}
        >
          <CardContent className="p-4 flex items-center gap-4">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-amber-100 dark:bg-amber-900/30">
              <FileText className="h-5 w-5 text-amber-600 dark:text-amber-400" />
            </div>
            <div className="flex-1">
              <h4 className="font-medium group-hover:text-primary transition-colors">
                Sales Scripts
              </h4>
              <p className="text-sm text-muted-foreground">
                AI-generated talk tracks
              </p>
            </div>
            <ArrowRight className="h-4 w-4 text-muted-foreground group-hover:translate-x-1 transition-transform" />
          </CardContent>
        </Card>

        <Card
          className="cursor-pointer hover:shadow-md transition-all group"
          onClick={() => router.push('/sales/compliance')}
        >
          <CardContent className="p-4 flex items-center gap-4">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-green-100 dark:bg-green-900/30">
              <ShieldCheck className="h-5 w-5 text-green-600 dark:text-green-400" />
            </div>
            <div className="flex-1">
              <h4 className="font-medium group-hover:text-primary transition-colors">
                Compliance Center
              </h4>
              <p className="text-sm text-muted-foreground">
                DNC, TCPA, GDPR
              </p>
            </div>
            <ArrowRight className="h-4 w-4 text-muted-foreground group-hover:translate-x-1 transition-transform" />
          </CardContent>
        </Card>

        <Card
          className="cursor-pointer hover:shadow-md transition-all group"
          onClick={() => router.push('/sales/analytics')}
        >
          <CardContent className="p-4 flex items-center gap-4">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-cyan-100 dark:bg-cyan-900/30">
              <BarChart3 className="h-5 w-5 text-cyan-600 dark:text-cyan-400" />
            </div>
            <div className="flex-1">
              <h4 className="font-medium group-hover:text-primary transition-colors">
                Sales Analytics
              </h4>
              <p className="text-sm text-muted-foreground">
                Performance reports
              </p>
            </div>
            <ArrowRight className="h-4 w-4 text-muted-foreground group-hover:translate-x-1 transition-transform" />
          </CardContent>
        </Card>
      </motion.div>
    </PageLayout>
  );
}
