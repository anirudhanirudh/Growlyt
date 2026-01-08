'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { PageLayout } from '@/components/layouts/page-layout';
import { Skeleton } from '@/components/ui/skeleton';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Checkbox } from '@/components/ui/checkbox';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Textarea } from '@/components/ui/textarea';
import {
  Calendar,
  Plus,
  Sparkles,
  Clock,
  TrendingUp,
  AlertCircle,
  CheckCircle2,
  FileText,
  Target,
  Loader2,
} from 'lucide-react';
import { CalendarView } from '@/components/content/calendar/CalendarView';
import { EmptyContentState } from '@/components/content/shared/EmptyContentState';
import {
  useCalendarView,
  useArticles,
  useBriefs,
  useCreateCalendarEntry,
} from '@/hooks/useContent';
import { useContentStore } from '@/stores/contentStore';
import type { ContentCalendarEntry, Article, ContentBrief } from '@/types/content';
import { InlineSiteSelector } from '@/components/sites';
import { useSelectedSite } from '@/lib/hooks/useSelectedSite';

export default function ContentCalendarPage() {
  const calendarMonth = useContentStore((s) => s.calendarMonth);
  const setCalendarMonth = useContentStore((s) => s.setCalendarMonth);

  const { selectedSiteId, selectedSite, setSelectedSite, isAllSites } = useSelectedSite({
    showAllSitesOption: true,
  });

  const [showScheduleModal, setShowScheduleModal] = useState(false);
  const [selectedDate, setSelectedDate] = useState<string>('');
  const [selectedEntry, setSelectedEntry] = useState<ContentCalendarEntry | null>(null);
  const [scheduleType, setScheduleType] = useState<'article' | 'brief'>('article');
  const [selectedArticleId, setSelectedArticleId] = useState<string>('');
  const [selectedBriefId, setSelectedBriefId] = useState<string>('');
  const [scheduledTime, setScheduledTime] = useState('09:00');
  const [autoPublish, setAutoPublish] = useState(true);
  const [notes, setNotes] = useState('');

  const { data: calendarData, isLoading } = useCalendarView(calendarMonth);
  const { data: articlesData } = useArticles({ status: 'DRAFT', size: 50 });
  const { data: briefsData } = useBriefs({ status: 'APPROVED' });
  const createEntry = useCreateCalendarEntry();

  const entries = calendarData?.entries || [];
  const recommendations = calendarData?.recommendations || [];
  const stats = calendarData?.stats;

  const draftArticles = articlesData?.content || [];
  const approvedBriefs = briefsData?.content || [];

  const handleDateClick = (date: string) => {
    setSelectedDate(date);
    setShowScheduleModal(true);
  };

  const handleAddClick = (date: string) => {
    setSelectedDate(date);
    setShowScheduleModal(true);
  };

  const handleEntryClick = (entry: ContentCalendarEntry) => {
    setSelectedEntry(entry);
    // Could open a detail/edit modal
  };

  const handleSchedule = async () => {
    try {
      await createEntry.mutateAsync({
        articleId: scheduleType === 'article' ? selectedArticleId : undefined,
        briefId: scheduleType === 'brief' ? selectedBriefId : undefined,
        scheduledDate: selectedDate,
        scheduledTime,
        autoPublish,
        autoGenerate: scheduleType === 'brief',
        notes: notes || undefined,
      });
      setShowScheduleModal(false);
      resetScheduleForm();
    } catch (error) {
      console.error('Failed to schedule:', error);
    }
  };

  const resetScheduleForm = () => {
    setSelectedArticleId('');
    setSelectedBriefId('');
    setScheduledTime('09:00');
    setAutoPublish(true);
    setNotes('');
  };

  return (
    <PageLayout
      title="Content Calendar"
      description="Plan and schedule your content publishing"
      actions={
        <div className="flex items-center gap-2">
          <InlineSiteSelector
            selectedSiteId={selectedSiteId}
            onSiteChange={setSelectedSite}
            showAllSitesOption={true}
          />
          <Button variant="outline" className="gap-2">
            <Sparkles className="h-4 w-4" />
            AI Optimize
          </Button>
          <Button onClick={() => setShowScheduleModal(true)} className="gap-2">
            <Plus className="h-4 w-4" />
            Schedule Content
          </Button>
        </div>
      }
    >

      {/* Stats */}
      {stats && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.05 }}
          className="grid gap-4 md:grid-cols-4"
        >
          <Card>
            <CardContent className="p-4 flex items-center gap-3">
              <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-cyan-100">
                <Calendar className="h-5 w-5 text-cyan-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">{stats.scheduledThisMonth}</p>
                <p className="text-xs text-muted-foreground">Scheduled this month</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="p-4 flex items-center gap-3">
              <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-emerald-100">
                <CheckCircle2 className="h-5 w-5 text-emerald-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">{stats.publishedThisMonth}</p>
                <p className="text-xs text-muted-foreground">Published this month</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="p-4 flex items-center gap-3">
              <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-amber-100">
                <Clock className="h-5 w-5 text-amber-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">{stats.draftsDue}</p>
                <p className="text-xs text-muted-foreground">Drafts due soon</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="p-4 flex items-center gap-3">
              <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-red-100">
                <AlertCircle className="h-5 w-5 text-red-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">{stats.overdue}</p>
                <p className="text-xs text-muted-foreground">Overdue</p>
              </div>
            </CardContent>
          </Card>
        </motion.div>
      )}

      {/* Recommendations */}
      {recommendations.length > 0 && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.1 }}
        >
          <Card className="border-blue-200 bg-blue-50">
            <CardContent className="p-4">
              <div className="flex items-start gap-3">
                <TrendingUp className="h-5 w-5 text-blue-600 mt-0.5" />
                <div className="space-y-2">
                  <p className="font-medium text-blue-900">Publishing Recommendations</p>
                  <ul className="space-y-1 text-sm text-blue-700">
                    {recommendations.slice(0, 3).map((rec, i) => (
                      <li key={i}>{rec.message}</li>
                    ))}
                  </ul>
                </div>
              </div>
            </CardContent>
          </Card>
        </motion.div>
      )}

      {/* Calendar */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.15 }}
      >
        {isLoading ? (
          <Card>
            <CardContent className="p-6">
              <Skeleton className="h-96 w-full" />
            </CardContent>
          </Card>
        ) : entries.length === 0 ? (
          <Card>
            <CardContent className="py-0">
              <CalendarView
                entries={[]}
                currentMonth={calendarMonth}
                onMonthChange={setCalendarMonth}
                onDateClick={handleDateClick}
                onAddClick={handleAddClick}
              />
            </CardContent>
          </Card>
        ) : (
          <CalendarView
            entries={entries}
            currentMonth={calendarMonth}
            onMonthChange={setCalendarMonth}
            onEntryClick={handleEntryClick}
            onDateClick={handleDateClick}
            onAddClick={handleAddClick}
          />
        )}
      </motion.div>

      {/* Schedule Modal */}
      <Dialog open={showScheduleModal} onOpenChange={setShowScheduleModal}>
        <DialogContent className="sm:max-w-md">
          <DialogHeader>
            <DialogTitle className="flex items-center gap-2">
              <Calendar className="h-5 w-5" />
              Schedule Content
            </DialogTitle>
            <DialogDescription>
              Schedule content for {selectedDate ? new Date(selectedDate).toLocaleDateString('en-US', { weekday: 'long', month: 'long', day: 'numeric' }) : 'the selected date'}
            </DialogDescription>
          </DialogHeader>

          <div className="space-y-4">
            {/* Content Type */}
            <div className="grid grid-cols-2 gap-2">
              <Button
                variant={scheduleType === 'article' ? 'default' : 'outline'}
                className="gap-2"
                onClick={() => setScheduleType('article')}
              >
                <FileText className="h-4 w-4" />
                Existing Article
              </Button>
              <Button
                variant={scheduleType === 'brief' ? 'default' : 'outline'}
                className="gap-2"
                onClick={() => setScheduleType('brief')}
              >
                <Target className="h-4 w-4" />
                From Brief
              </Button>
            </div>

            {/* Article/Brief Selection */}
            {scheduleType === 'article' ? (
              <div className="space-y-2">
                <Label>Select Article</Label>
                <Select value={selectedArticleId} onValueChange={setSelectedArticleId}>
                  <SelectTrigger>
                    <SelectValue placeholder="Choose an article to schedule" />
                  </SelectTrigger>
                  <SelectContent>
                    {draftArticles.map((article) => (
                      <SelectItem key={article.id} value={article.id}>
                        {article.title}
                      </SelectItem>
                    ))}
                    {draftArticles.length === 0 && (
                      <SelectItem value="__empty__" disabled>
                        No draft articles available
                      </SelectItem>
                    )}
                  </SelectContent>
                </Select>
              </div>
            ) : (
              <div className="space-y-2">
                <Label>Select Brief</Label>
                <Select value={selectedBriefId} onValueChange={setSelectedBriefId}>
                  <SelectTrigger>
                    <SelectValue placeholder="Choose a brief to generate & schedule" />
                  </SelectTrigger>
                  <SelectContent>
                    {approvedBriefs.map((brief) => (
                      <SelectItem key={brief.id} value={brief.id}>
                        {brief.title}
                      </SelectItem>
                    ))}
                    {approvedBriefs.length === 0 && (
                      <SelectItem value="__empty__" disabled>
                        No approved briefs available
                      </SelectItem>
                    )}
                  </SelectContent>
                </Select>
                {scheduleType === 'brief' && (
                  <p className="text-xs text-muted-foreground">
                    Article will be auto-generated before the scheduled time
                  </p>
                )}
              </div>
            )}

            {/* Time */}
            <div className="space-y-2">
              <Label>Publish Time</Label>
              <Input
                type="time"
                value={scheduledTime}
                onChange={(e) => setScheduledTime(e.target.value)}
              />
            </div>

            {/* Auto Publish */}
            <div className="flex items-center gap-3">
              <Checkbox
                id="autoPublish"
                checked={autoPublish}
                onCheckedChange={(checked) => setAutoPublish(!!checked)}
              />
              <Label htmlFor="autoPublish" className="cursor-pointer">
                Auto-publish at scheduled time
              </Label>
            </div>

            {/* Notes */}
            <div className="space-y-2">
              <Label>Notes (Optional)</Label>
              <Textarea
                value={notes}
                onChange={(e) => setNotes(e.target.value)}
                placeholder="Add any notes about this scheduled content..."
                rows={2}
              />
            </div>

            {/* Actions */}
            <div className="flex justify-end gap-3">
              <Button variant="outline" onClick={() => setShowScheduleModal(false)}>
                Cancel
              </Button>
              <Button
                onClick={handleSchedule}
                disabled={
                  (scheduleType === 'article' && !selectedArticleId) ||
                  (scheduleType === 'brief' && !selectedBriefId) ||
                  createEntry.isPending
                }
              >
                {createEntry.isPending ? (
                  <>
                    <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                    Scheduling...
                  </>
                ) : (
                  'Schedule'
                )}
              </Button>
            </div>
          </div>
        </DialogContent>
      </Dialog>
    </PageLayout>
  );
}
