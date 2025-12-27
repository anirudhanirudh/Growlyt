'use client';

import { Card, CardContent, CardHeader, CardTitle, CardDescription } from '@/components/ui/card';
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
import type { TriggerType, NurtureSequence } from '@/types/lead';

interface SequenceSettingsProps {
  triggerType: TriggerType;
  triggerConfig: Record<string, unknown>;
  sendWindow: NurtureSequence['sendWindow'];
  timezone: string;
  fromEmail: string;
  fromName: string;
  replyToEmail: string;
  onTriggerTypeChange: (type: TriggerType) => void;
  onTriggerConfigChange: (config: Record<string, unknown>) => void;
  onSendWindowChange: (window: NurtureSequence['sendWindow']) => void;
  onTimezoneChange: (tz: string) => void;
  onFromEmailChange: (email: string) => void;
  onFromNameChange: (name: string) => void;
  onReplyToEmailChange: (email: string) => void;
}

const triggerTypes: { type: TriggerType; label: string; description: string }[] = [
  { type: 'MANUAL', label: 'Manual Enrollment', description: 'Manually add leads to this sequence' },
  { type: 'FORM_SUBMISSION', label: 'Form Submission', description: 'When a lead submits a form' },
  { type: 'TAG_ADDED', label: 'Tag Added', description: 'When a specific tag is added to a lead' },
  { type: 'SCORE_REACHED', label: 'Score Reached', description: 'When lead score reaches a threshold' },
  { type: 'STATUS_CHANGE', label: 'Status Change', description: 'When lead status changes' },
  { type: 'WEBHOOK', label: 'Webhook', description: 'Triggered by external webhook' },
];

const daysOfWeek = [
  { value: 'MON', label: 'Mon' },
  { value: 'TUE', label: 'Tue' },
  { value: 'WED', label: 'Wed' },
  { value: 'THU', label: 'Thu' },
  { value: 'FRI', label: 'Fri' },
  { value: 'SAT', label: 'Sat' },
  { value: 'SUN', label: 'Sun' },
];

const timezones = [
  { value: 'America/New_York', label: 'Eastern Time (ET)' },
  { value: 'America/Chicago', label: 'Central Time (CT)' },
  { value: 'America/Denver', label: 'Mountain Time (MT)' },
  { value: 'America/Los_Angeles', label: 'Pacific Time (PT)' },
  { value: 'UTC', label: 'UTC' },
  { value: 'Europe/London', label: 'London (GMT)' },
  { value: 'Europe/Paris', label: 'Paris (CET)' },
  { value: 'Asia/Tokyo', label: 'Tokyo (JST)' },
];

export function SequenceSettings({
  triggerType,
  triggerConfig,
  sendWindow,
  timezone,
  fromEmail,
  fromName,
  replyToEmail,
  onTriggerTypeChange,
  onTriggerConfigChange,
  onSendWindowChange,
  onTimezoneChange,
  onFromEmailChange,
  onFromNameChange,
  onReplyToEmailChange,
}: SequenceSettingsProps) {
  const handleDayToggle = (day: string) => {
    const currentDays = sendWindow?.days || [];
    const newDays = currentDays.includes(day)
      ? currentDays.filter((d) => d !== day)
      : [...currentDays, day];
    onSendWindowChange({ ...sendWindow, days: newDays });
  };

  return (
    <div className="space-y-6">
      {/* Trigger Settings */}
      <Card>
        <CardHeader className="pb-3">
          <CardTitle className="text-base">Enrollment Trigger</CardTitle>
          <CardDescription>How leads enter this sequence</CardDescription>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="space-y-2">
            <Label>Trigger Type</Label>
            <Select value={triggerType} onValueChange={(v) => onTriggerTypeChange(v as TriggerType)}>
              <SelectTrigger>
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                {triggerTypes.map((trigger) => (
                  <SelectItem key={trigger.type} value={trigger.type}>
                    <div>
                      <span>{trigger.label}</span>
                    </div>
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
            <p className="text-xs text-muted-foreground">
              {triggerTypes.find((t) => t.type === triggerType)?.description}
            </p>
          </div>

          {/* Trigger-specific config */}
          {triggerType === 'TAG_ADDED' && (
            <div className="space-y-2">
              <Label htmlFor="triggerTag">Tag Name</Label>
              <Input
                id="triggerTag"
                value={(triggerConfig.tag as string) || ''}
                onChange={(e) => onTriggerConfigChange({ ...triggerConfig, tag: e.target.value })}
                placeholder="Enter tag name"
              />
            </div>
          )}

          {triggerType === 'SCORE_REACHED' && (
            <div className="space-y-2">
              <Label htmlFor="triggerScore">Score Threshold</Label>
              <Input
                id="triggerScore"
                type="number"
                value={(triggerConfig.score as number) || ''}
                onChange={(e) => onTriggerConfigChange({ ...triggerConfig, score: parseInt(e.target.value) || 0 })}
                placeholder="Enter score"
              />
            </div>
          )}

          {triggerType === 'STATUS_CHANGE' && (
            <div className="space-y-2">
              <Label htmlFor="triggerStatus">Target Status</Label>
              <Select
                value={(triggerConfig.status as string) || ''}
                onValueChange={(v) => onTriggerConfigChange({ ...triggerConfig, status: v })}
              >
                <SelectTrigger id="triggerStatus">
                  <SelectValue placeholder="Select status" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="NEW">New</SelectItem>
                  <SelectItem value="CONTACTED">Contacted</SelectItem>
                  <SelectItem value="ENGAGED">Engaged</SelectItem>
                  <SelectItem value="QUALIFIED">Qualified</SelectItem>
                </SelectContent>
              </Select>
            </div>
          )}
        </CardContent>
      </Card>

      {/* Send Window */}
      <Card>
        <CardHeader className="pb-3">
          <CardTitle className="text-base">Send Window</CardTitle>
          <CardDescription>When emails should be sent</CardDescription>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="space-y-2">
            <Label>Active Days</Label>
            <div className="flex flex-wrap gap-2">
              {daysOfWeek.map((day) => (
                <button
                  key={day.value}
                  type="button"
                  onClick={() => handleDayToggle(day.value)}
                  className={`px-3 py-1.5 text-sm rounded-md border transition-colors ${
                    sendWindow?.days?.includes(day.value)
                      ? 'bg-primary text-primary-foreground border-primary'
                      : 'bg-background hover:bg-muted border-input'
                  }`}
                >
                  {day.label}
                </button>
              ))}
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="startHour">Start Time</Label>
              <Select
                value={String(sendWindow?.hours?.start ?? 9)}
                onValueChange={(v) =>
                  onSendWindowChange({
                    ...sendWindow,
                    hours: { ...sendWindow?.hours, start: parseInt(v) },
                  })
                }
              >
                <SelectTrigger id="startHour">
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  {Array.from({ length: 24 }, (_, i) => (
                    <SelectItem key={i} value={String(i)}>
                      {i.toString().padStart(2, '0')}:00
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
            <div className="space-y-2">
              <Label htmlFor="endHour">End Time</Label>
              <Select
                value={String(sendWindow?.hours?.end ?? 17)}
                onValueChange={(v) =>
                  onSendWindowChange({
                    ...sendWindow,
                    hours: { ...sendWindow?.hours, end: parseInt(v) },
                  })
                }
              >
                <SelectTrigger id="endHour">
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  {Array.from({ length: 24 }, (_, i) => (
                    <SelectItem key={i} value={String(i)}>
                      {i.toString().padStart(2, '0')}:00
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
          </div>

          <div className="space-y-2">
            <Label htmlFor="timezone">Timezone</Label>
            <Select value={timezone || 'America/New_York'} onValueChange={onTimezoneChange}>
              <SelectTrigger id="timezone">
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                {timezones.map((tz) => (
                  <SelectItem key={tz.value} value={tz.value}>
                    {tz.label}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>
        </CardContent>
      </Card>

      {/* Email Settings */}
      <Card>
        <CardHeader className="pb-3">
          <CardTitle className="text-base">Email Settings</CardTitle>
          <CardDescription>Default sender information for emails in this sequence</CardDescription>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="grid grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="fromName">From Name</Label>
              <Input
                id="fromName"
                value={fromName}
                onChange={(e) => onFromNameChange(e.target.value)}
                placeholder="Your Company"
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="fromEmail">From Email</Label>
              <Input
                id="fromEmail"
                type="email"
                value={fromEmail}
                onChange={(e) => onFromEmailChange(e.target.value)}
                placeholder="hello@company.com"
              />
            </div>
          </div>
          <div className="space-y-2">
            <Label htmlFor="replyTo">Reply-To Email</Label>
            <Input
              id="replyTo"
              type="email"
              value={replyToEmail}
              onChange={(e) => onReplyToEmailChange(e.target.value)}
              placeholder="support@company.com"
            />
            <p className="text-xs text-muted-foreground">
              Replies will be sent to this address
            </p>
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
