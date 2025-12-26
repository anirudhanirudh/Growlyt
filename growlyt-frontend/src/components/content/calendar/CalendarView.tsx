'use client';

import { useState, useMemo } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from '@/components/ui/tooltip';
import { ContentStatusBadge } from '../shared/ContentStatusBadge';
import {
  ChevronLeft,
  ChevronRight,
  Plus,
  FileText,
  Clock,
  Send,
  Edit3,
  Calendar as CalendarIcon,
} from 'lucide-react';
import { cn } from '@/lib/utils';
import type { ContentCalendarEntry } from '@/types/content';

interface CalendarViewProps {
  entries: ContentCalendarEntry[];
  currentMonth: string;
  onMonthChange: (month: string) => void;
  onEntryClick?: (entry: ContentCalendarEntry) => void;
  onDateClick?: (date: string) => void;
  onAddClick?: (date: string) => void;
}

const WEEKDAYS = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];

export function CalendarView({
  entries,
  currentMonth,
  onMonthChange,
  onEntryClick,
  onDateClick,
  onAddClick,
}: CalendarViewProps) {
  const [hoveredDate, setHoveredDate] = useState<string | null>(null);

  // Parse current month
  const [year, month] = currentMonth.split('-').map(Number);
  const firstDayOfMonth = new Date(year, month - 1, 1);
  const lastDayOfMonth = new Date(year, month, 0);
  const startingDayOfWeek = firstDayOfMonth.getDay();
  const daysInMonth = lastDayOfMonth.getDate();

  // Generate calendar days
  const calendarDays = useMemo(() => {
    const days: { date: string; day: number; isCurrentMonth: boolean }[] = [];

    // Previous month days
    const prevMonth = new Date(year, month - 2, 1);
    const daysInPrevMonth = new Date(year, month - 1, 0).getDate();
    for (let i = startingDayOfWeek - 1; i >= 0; i--) {
      const day = daysInPrevMonth - i;
      const dateStr = `${prevMonth.getFullYear()}-${String(prevMonth.getMonth() + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
      days.push({ date: dateStr, day, isCurrentMonth: false });
    }

    // Current month days
    for (let day = 1; day <= daysInMonth; day++) {
      const dateStr = `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
      days.push({ date: dateStr, day, isCurrentMonth: true });
    }

    // Next month days
    const remainingDays = 42 - days.length; // 6 weeks
    for (let day = 1; day <= remainingDays; day++) {
      const nextMonth = new Date(year, month, 1);
      const dateStr = `${nextMonth.getFullYear()}-${String(nextMonth.getMonth() + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
      days.push({ date: dateStr, day, isCurrentMonth: false });
    }

    return days;
  }, [year, month, startingDayOfWeek, daysInMonth]);

  // Group entries by date
  const entriesByDate = useMemo(() => {
    const grouped: Record<string, ContentCalendarEntry[]> = {};
    entries.forEach((entry) => {
      const date = entry.scheduledDate.split('T')[0];
      if (!grouped[date]) grouped[date] = [];
      grouped[date].push(entry);
    });
    return grouped;
  }, [entries]);

  const navigateMonth = (direction: 'prev' | 'next') => {
    const newDate = new Date(year, direction === 'prev' ? month - 2 : month, 1);
    onMonthChange(`${newDate.getFullYear()}-${String(newDate.getMonth() + 1).padStart(2, '0')}`);
  };

  const today = new Date().toISOString().split('T')[0];

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'PUBLISHED':
        return 'bg-emerald-500';
      case 'SCHEDULED':
        return 'bg-cyan-500';
      case 'DRAFT_DUE':
        return 'bg-amber-500';
      case 'REVIEW_DUE':
        return 'bg-blue-500';
      case 'MISSED':
        return 'bg-red-500';
      default:
        return 'bg-gray-500';
    }
  };

  return (
    <div className="space-y-4">
      {/* Calendar Header */}
      <div className="flex items-center justify-between">
        <h2 className="text-xl font-semibold">
          {firstDayOfMonth.toLocaleDateString('en-US', { month: 'long', year: 'numeric' })}
        </h2>
        <div className="flex items-center gap-2">
          <Button variant="outline" size="icon" onClick={() => navigateMonth('prev')}>
            <ChevronLeft className="h-4 w-4" />
          </Button>
          <Button
            variant="outline"
            size="sm"
            onClick={() => onMonthChange(new Date().toISOString().slice(0, 7))}
          >
            Today
          </Button>
          <Button variant="outline" size="icon" onClick={() => navigateMonth('next')}>
            <ChevronRight className="h-4 w-4" />
          </Button>
        </div>
      </div>

      {/* Calendar Grid */}
      <Card>
        <CardContent className="p-0">
          {/* Weekday Headers */}
          <div className="grid grid-cols-7 border-b">
            {WEEKDAYS.map((day) => (
              <div
                key={day}
                className="py-3 text-center text-sm font-medium text-muted-foreground"
              >
                {day}
              </div>
            ))}
          </div>

          {/* Calendar Days */}
          <div className="grid grid-cols-7">
            {calendarDays.map((dayInfo, index) => {
              const dayEntries = entriesByDate[dayInfo.date] || [];
              const isToday = dayInfo.date === today;
              const isHovered = hoveredDate === dayInfo.date;

              return (
                <motion.div
                  key={dayInfo.date}
                  className={cn(
                    'min-h-28 border-b border-r p-2 relative group transition-colors cursor-pointer',
                    !dayInfo.isCurrentMonth && 'bg-muted/30',
                    isToday && 'bg-primary/5',
                    isHovered && 'bg-muted/50'
                  )}
                  onMouseEnter={() => setHoveredDate(dayInfo.date)}
                  onMouseLeave={() => setHoveredDate(null)}
                  onClick={() => onDateClick?.(dayInfo.date)}
                >
                  {/* Day Number */}
                  <div className="flex items-center justify-between mb-1">
                    <span
                      className={cn(
                        'flex h-6 w-6 items-center justify-center rounded-full text-sm',
                        isToday && 'bg-primary text-primary-foreground font-bold',
                        !dayInfo.isCurrentMonth && 'text-muted-foreground'
                      )}
                    >
                      {dayInfo.day}
                    </span>
                    <Button
                      variant="ghost"
                      size="icon"
                      className={cn(
                        'h-6 w-6 opacity-0 group-hover:opacity-100 transition-opacity',
                        !dayInfo.isCurrentMonth && 'hidden'
                      )}
                      onClick={(e) => {
                        e.stopPropagation();
                        onAddClick?.(dayInfo.date);
                      }}
                    >
                      <Plus className="h-3 w-3" />
                    </Button>
                  </div>

                  {/* Entries */}
                  <div className="space-y-1">
                    <AnimatePresence>
                      {dayEntries.slice(0, 3).map((entry, i) => (
                        <TooltipProvider key={entry.id}>
                          <Tooltip>
                            <TooltipTrigger asChild>
                              <motion.div
                                initial={{ opacity: 0, y: 5 }}
                                animate={{ opacity: 1, y: 0 }}
                                exit={{ opacity: 0, scale: 0.9 }}
                                transition={{ delay: i * 0.05 }}
                                className={cn(
                                  'px-1.5 py-0.5 rounded text-xs truncate cursor-pointer',
                                  'hover:ring-2 hover:ring-offset-1 hover:ring-primary/50 transition-all',
                                  getStatusColor(entry.status),
                                  'text-white'
                                )}
                                onClick={(e) => {
                                  e.stopPropagation();
                                  onEntryClick?.(entry);
                                }}
                              >
                                {entry.article?.title || entry.brief?.title || 'Untitled'}
                              </motion.div>
                            </TooltipTrigger>
                            <TooltipContent side="right" className="max-w-xs">
                              <div className="space-y-2">
                                <p className="font-medium">
                                  {entry.article?.title || entry.brief?.title}
                                </p>
                                <div className="flex items-center gap-2">
                                  <ContentStatusBadge status={entry.status} size="sm" />
                                  {entry.scheduledTime && (
                                    <span className="text-xs text-muted-foreground">
                                      {entry.scheduledTime}
                                    </span>
                                  )}
                                </div>
                                {entry.notes && (
                                  <p className="text-xs text-muted-foreground">{entry.notes}</p>
                                )}
                              </div>
                            </TooltipContent>
                          </Tooltip>
                        </TooltipProvider>
                      ))}
                    </AnimatePresence>
                    {dayEntries.length > 3 && (
                      <div className="text-xs text-muted-foreground px-1.5">
                        +{dayEntries.length - 3} more
                      </div>
                    )}
                  </div>
                </motion.div>
              );
            })}
          </div>
        </CardContent>
      </Card>

      {/* Legend */}
      <div className="flex items-center justify-center gap-6 text-sm">
        {[
          { status: 'SCHEDULED', label: 'Scheduled', color: 'bg-cyan-500' },
          { status: 'PUBLISHED', label: 'Published', color: 'bg-emerald-500' },
          { status: 'DRAFT_DUE', label: 'Draft Due', color: 'bg-amber-500' },
          { status: 'REVIEW_DUE', label: 'Review Due', color: 'bg-blue-500' },
          { status: 'MISSED', label: 'Missed', color: 'bg-red-500' },
        ].map((item) => (
          <div key={item.status} className="flex items-center gap-2">
            <div className={cn('h-3 w-3 rounded-full', item.color)} />
            <span className="text-muted-foreground">{item.label}</span>
          </div>
        ))}
      </div>
    </div>
  );
}
