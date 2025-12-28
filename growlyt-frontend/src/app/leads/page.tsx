'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { Badge } from '@/components/ui/badge';
import {
  Users,
  Flame,
  Thermometer,
  Snowflake,
  TrendingUp,
  UserPlus,
  ArrowRight,
  FormInput,
  Workflow,
  Mail,
  Settings,
  Target,
  Activity,
  Clock,
  CheckCircle2,
} from 'lucide-react';
import { useLeadStatsWithSeedData, useLeadsWithSeedData } from '@/hooks/useLeadsWithSeedData';
import { formatNumber, formatDistanceToNow } from '@/lib/utils';
import Link from 'next/link';
import { AlertTriangle } from 'lucide-react';
import { Alert, AlertDescription } from '@/components/ui/alert';
import type { LeadListItem, LeadTemperature } from '@/types/lead';

const quickActions = [
  {
    name: 'Add Lead',
    description: 'Create a new lead manually',
    href: '/leads/all?action=create',
    icon: UserPlus,
    color: 'bg-gradient-to-br from-violet-500 to-purple-600',
  },
  {
    name: 'Create Form',
    description: 'Build a capture form',
    href: '/leads/forms/new',
    icon: FormInput,
    color: 'bg-gradient-to-br from-blue-500 to-cyan-600',
  },
  {
    name: 'New Sequence',
    description: 'Set up email nurturing',
    href: '/leads/sequences/new',
    icon: Workflow,
    color: 'bg-gradient-to-br from-emerald-500 to-teal-600',
  },
  {
    name: 'Email Template',
    description: 'Design email templates',
    href: '/leads/templates/new',
    icon: Mail,
    color: 'bg-gradient-to-br from-amber-500 to-orange-600',
  },
];

const leadSections = [
  {
    name: 'All Leads',
    description: 'View and manage all your captured leads',
    href: '/leads/all',
    icon: Users,
    stats: 'lead database',
  },
  {
    name: 'Capture Forms',
    description: 'Create and manage lead capture forms',
    href: '/leads/forms',
    icon: FormInput,
    stats: 'lead generation',
  },
  {
    name: 'Nurture Sequences',
    description: 'Automated email workflows for lead nurturing',
    href: '/leads/sequences',
    icon: Workflow,
    stats: 'automation',
  },
  {
    name: 'Email Templates',
    description: 'Design and manage email templates',
    href: '/leads/templates',
    icon: Mail,
    stats: 'email design',
  },
  {
    name: 'Lead Scoring',
    description: 'Configure scoring rules and criteria',
    href: '/leads/scoring',
    icon: Settings,
    stats: 'prioritization',
  },
];

function TemperatureBadge({ temperature }: { temperature: LeadTemperature }) {
  const config = {
    HOT: { icon: Flame, color: 'bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-400' },
    WARM: { icon: Thermometer, color: 'bg-amber-100 text-amber-700 dark:bg-amber-900/30 dark:text-amber-400' },
    COLD: { icon: Snowflake, color: 'bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-400' },
  };
  const { icon: Icon, color } = config[temperature];
  return (
    <Badge variant="secondary" className={color}>
      <Icon className="h-3 w-3 mr-1" />
      {temperature}
    </Badge>
  );
}

function RecentLeadItem({ lead }: { lead: LeadListItem }) {
  return (
    <Link href={`/leads/${lead.id}`}>
      <motion.div
        whileHover={{ x: 4 }}
        className="flex items-center justify-between p-3 rounded-lg hover:bg-muted/50 transition-colors cursor-pointer"
      >
        <div className="flex items-center gap-3">
          <div className="h-10 w-10 rounded-full bg-primary/10 flex items-center justify-center">
            <span className="text-sm font-medium text-primary">
              {(lead.firstName?.[0] || lead.email[0]).toUpperCase()}
            </span>
          </div>
          <div>
            <p className="font-medium text-sm">
              {lead.firstName && lead.lastName
                ? `${lead.firstName} ${lead.lastName}`
                : lead.email}
            </p>
            {lead.company && (
              <p className="text-xs text-muted-foreground">{lead.company}</p>
            )}
          </div>
        </div>
        <div className="flex items-center gap-2">
          <TemperatureBadge temperature={lead.temperature} />
          <span className="text-xs text-muted-foreground">
            {formatDistanceToNow(new Date(lead.createdAt))}
          </span>
        </div>
      </motion.div>
    </Link>
  );
}

export default function LeadsDashboardPage() {
  const { data: statsResult, isLoading: isLoadingStats } = useLeadStatsWithSeedData();
  const { data: recentLeadsResult, isLoading: isLoadingLeads } = useLeadsWithSeedData({ size: 5, sort: 'createdAt', direction: 'desc' });
  const stats = statsResult?.data;
  const recentLeads = recentLeadsResult?.data?.content || [];
  const isFromSeedData = statsResult?.isFromSeedData || recentLeadsResult?.isFromSeedData;

  return (
    <div className="space-y-8">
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
        className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between"
      >
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Lead Management</h1>
          <p className="text-muted-foreground">
            Capture, nurture, and convert leads with automated workflows
          </p>
        </div>
        <Link href="/leads/all?action=create">
          <Button className="gap-2">
            <UserPlus className="h-4 w-4" />
            Add Lead
          </Button>
        </Link>
      </motion.div>

      {/* Stats Overview */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
        className="grid gap-4 md:grid-cols-2 lg:grid-cols-5"
      >
        {isLoadingStats ? (
          Array.from({ length: 5 }).map((_, i) => (
            <Skeleton key={i} className="h-24" />
          ))
        ) : (
          [
            { label: 'Total Leads', value: stats?.totalLeads || 0, icon: Users, color: 'text-blue-600', bg: 'bg-blue-100' },
            { label: 'Hot Leads', value: stats?.hotLeads || 0, icon: Flame, color: 'text-red-600', bg: 'bg-red-100' },
            { label: 'Warm Leads', value: stats?.warmLeads || 0, icon: Thermometer, color: 'text-amber-600', bg: 'bg-amber-100' },
            { label: 'Conversions', value: stats?.convertedLeads || 0, icon: CheckCircle2, color: 'text-emerald-600', bg: 'bg-emerald-100' },
            { label: 'This Month', value: stats?.leadsThisMonth || 0, icon: TrendingUp, color: 'text-purple-600', bg: 'bg-purple-100' },
          ].map((stat) => (
            <Card key={stat.label}>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className={`flex h-10 w-10 items-center justify-center rounded-lg ${stat.bg}`}>
                    <stat.icon className={`h-5 w-5 ${stat.color}`} />
                  </div>
                  <div>
                    <p className="text-xs text-muted-foreground">{stat.label}</p>
                    <p className="text-2xl font-bold">{formatNumber(stat.value)}</p>
                  </div>
                </div>
              </CardContent>
            </Card>
          ))
        )}
      </motion.div>

      {/* Quick Actions */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        <h2 className="text-lg font-semibold mb-4">Quick Actions</h2>
        <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
          {quickActions.map((action, index) => (
            <motion.div
              key={action.name}
              initial={{ opacity: 0, scale: 0.95 }}
              animate={{ opacity: 1, scale: 1 }}
              transition={{ delay: 0.1 + index * 0.05 }}
            >
              <Link href={action.href}>
                <Card className="group cursor-pointer hover:shadow-lg transition-all duration-300 overflow-hidden">
                  <CardContent className="p-0">
                    <div className={`${action.color} p-4 text-white`}>
                      <action.icon className="h-8 w-8 mb-2" />
                      <h3 className="font-semibold text-lg">{action.name}</h3>
                      <p className="text-white/80 text-sm">{action.description}</p>
                    </div>
                    <div className="p-3 flex items-center justify-between bg-card">
                      <span className="text-sm text-muted-foreground">Get started</span>
                      <ArrowRight className="h-4 w-4 text-muted-foreground group-hover:translate-x-1 transition-transform" />
                    </div>
                  </CardContent>
                </Card>
              </Link>
            </motion.div>
          ))}
        </div>
      </motion.div>

      {/* Recent Leads & Sections Grid */}
      <div className="grid gap-6 lg:grid-cols-2">
        {/* Recent Leads */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.15 }}
        >
          <Card>
            <CardHeader className="pb-3">
              <div className="flex items-center justify-between">
                <div>
                  <CardTitle className="text-base">Recent Leads</CardTitle>
                  <CardDescription>Latest captured leads</CardDescription>
                </div>
                <Link href="/leads/all">
                  <Button variant="ghost" size="sm" className="gap-1">
                    View all
                    <ArrowRight className="h-3 w-3" />
                  </Button>
                </Link>
              </div>
            </CardHeader>
            <CardContent>
              {isLoadingLeads ? (
                <div className="space-y-3">
                  {Array.from({ length: 5 }).map((_, i) => (
                    <Skeleton key={i} className="h-16" />
                  ))}
                </div>
              ) : recentLeads.length === 0 ? (
                <div className="text-center py-8">
                  <Users className="h-12 w-12 mx-auto text-muted-foreground/50 mb-3" />
                  <p className="text-sm text-muted-foreground">No leads captured yet</p>
                  <Link href="/leads/forms/new">
                    <Button variant="outline" size="sm" className="mt-3">
                      Create your first form
                    </Button>
                  </Link>
                </div>
              ) : (
                <div className="space-y-1">
                  {recentLeads.map((lead) => (
                    <RecentLeadItem key={lead.id} lead={lead} />
                  ))}
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>

        {/* Lead Sections */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.2 }}
          className="space-y-4"
        >
          <h2 className="text-lg font-semibold">Lead Sections</h2>
          <div className="grid gap-3">
            {leadSections.map((section, index) => (
              <motion.div
                key={section.name}
                initial={{ opacity: 0, x: 10 }}
                animate={{ opacity: 1, x: 0 }}
                transition={{ delay: 0.2 + index * 0.03 }}
              >
                <Link href={section.href}>
                  <Card className="group cursor-pointer hover:shadow-md hover:border-primary/50 transition-all duration-200">
                    <CardContent className="p-4">
                      <div className="flex items-center gap-3">
                        <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-primary/10 text-primary group-hover:bg-primary group-hover:text-primary-foreground transition-colors">
                          <section.icon className="h-5 w-5" />
                        </div>
                        <div className="flex-1">
                          <h4 className="font-medium text-sm">{section.name}</h4>
                          <p className="text-xs text-muted-foreground">{section.description}</p>
                        </div>
                        <ArrowRight className="h-4 w-4 text-muted-foreground group-hover:translate-x-1 transition-transform" />
                      </div>
                    </CardContent>
                  </Card>
                </Link>
              </motion.div>
            ))}
          </div>
        </motion.div>
      </div>

      {/* Getting Started Tips */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.3 }}
      >
        <Card className="bg-gradient-to-r from-primary/5 to-primary/10 border-primary/20">
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Target className="h-5 w-5 text-primary" />
              Lead Management Workflow
            </CardTitle>
            <CardDescription>Follow these steps to capture and nurture leads</CardDescription>
          </CardHeader>
          <CardContent>
            <div className="grid gap-4 md:grid-cols-4">
              {[
                { step: 1, title: 'Create Forms', description: 'Build capture forms for your website', icon: FormInput },
                { step: 2, title: 'Set Up Scoring', description: 'Configure lead scoring rules', icon: Target },
                { step: 3, title: 'Build Sequences', description: 'Create automated email workflows', icon: Workflow },
                { step: 4, title: 'Track & Convert', description: 'Monitor and close hot leads', icon: Activity },
              ].map((item) => (
                <div key={item.step} className="flex gap-3">
                  <div className="flex h-8 w-8 items-center justify-center rounded-full bg-primary text-primary-foreground font-bold text-sm flex-shrink-0">
                    {item.step}
                  </div>
                  <div>
                    <h4 className="font-medium text-sm flex items-center gap-2">
                      {item.title}
                    </h4>
                    <p className="text-xs text-muted-foreground">{item.description}</p>
                  </div>
                </div>
              ))}
            </div>
          </CardContent>
        </Card>
      </motion.div>
    </div>
  );
}
