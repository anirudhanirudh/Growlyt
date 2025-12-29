'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import {
  Settings,
  MessageSquare,
  Bell,
  Sliders,
  RotateCcw,
  Loader2,
  ChevronLeft,
  Save,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Label } from '@/components/ui/label';
import { Switch } from '@/components/ui/switch';
import { Checkbox } from '@/components/ui/checkbox';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Skeleton } from '@/components/ui/skeleton';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Separator } from '@/components/ui/separator';
import { usePreferences } from '@/hooks/assistant';
import Link from 'next/link';
import type { PreferencesRequest } from '@/types/assistant';

const RESPONSE_STYLES = [
  { value: 'concise', label: 'Concise', description: 'Brief, bullet-point responses' },
  { value: 'balanced', label: 'Balanced', description: 'Clear explanations with key details' },
  { value: 'detailed', label: 'Detailed', description: 'Comprehensive analysis with examples' },
];

const TONES = [
  { value: 'casual', label: 'Casual', description: 'Friendly and conversational' },
  { value: 'professional', label: 'Professional', description: 'Business-appropriate but approachable' },
  { value: 'formal', label: 'Formal', description: 'Executive-level communication' },
];

const METRICS = [
  { value: 'organic_traffic', label: 'Organic Traffic' },
  { value: 'keyword_rankings', label: 'Keyword Rankings' },
  { value: 'leads', label: 'Leads Generated' },
  { value: 'conversion_rate', label: 'Conversion Rate' },
  { value: 'content_performance', label: 'Content Performance' },
  { value: 'backlinks', label: 'Backlinks' },
  { value: 'page_speed', label: 'Page Speed' },
];

const NOTIFICATION_TRIGGERS = [
  { value: 'ranking_change', label: 'Significant ranking changes' },
  { value: 'competitor_activity', label: 'Competitor activity detected' },
  { value: 'goal_progress', label: 'Goal progress updates' },
  { value: 'content_opportunities', label: 'Content opportunities' },
  { value: 'traffic_anomalies', label: 'Traffic anomalies' },
  { value: 'lead_alerts', label: 'Hot lead alerts' },
];

const DATE_RANGES = [
  { value: 'last_7_days', label: 'Last 7 days' },
  { value: 'last_30_days', label: 'Last 30 days' },
  { value: 'last_90_days', label: 'Last 90 days' },
  { value: 'last_year', label: 'Last year' },
];

/**
 * AI Assistant Preferences Settings Page
 */
export default function AssistantSettingsPage() {
  const { preferences, isLoading, updatePreferences, resetPreferences, isUpdating, isResetting } =
    usePreferences();

  const [formData, setFormData] = useState<PreferencesRequest>({});
  const [hasChanges, setHasChanges] = useState(false);

  // Initialize form data when preferences load
  if (preferences && Object.keys(formData).length === 0) {
    setFormData({
      responseStyle: preferences.responseStyle,
      tone: preferences.tone,
      autoConfirmLowRisk: preferences.autoConfirmLowRisk,
      showReasoning: preferences.showReasoning,
      showTokenUsage: preferences.showTokenUsage,
      preferredMetrics: preferences.preferredMetrics,
      notificationTriggers: preferences.notificationTriggers,
      defaultDateRange: preferences.defaultDateRange,
    });
  }

  const handleChange = <K extends keyof PreferencesRequest>(
    key: K,
    value: PreferencesRequest[K]
  ) => {
    setFormData((prev) => ({ ...prev, [key]: value }));
    setHasChanges(true);
  };

  const handleMetricToggle = (metric: string) => {
    const current = formData.preferredMetrics || preferences?.preferredMetrics || [];
    const updated = current.includes(metric)
      ? current.filter((m) => m !== metric)
      : [...current, metric];
    handleChange('preferredMetrics', updated);
  };

  const handleTriggerToggle = (trigger: string) => {
    const current = formData.notificationTriggers || preferences?.notificationTriggers || [];
    const updated = current.includes(trigger)
      ? current.filter((t) => t !== trigger)
      : [...current, trigger];
    handleChange('notificationTriggers', updated);
  };

  const handleSave = () => {
    updatePreferences(formData);
    setHasChanges(false);
  };

  const handleReset = () => {
    resetPreferences();
    setFormData({});
    setHasChanges(false);
  };

  if (isLoading) {
    return (
      <div className="max-w-3xl mx-auto py-8 px-4 space-y-6">
        <Skeleton className="h-8 w-64" />
        <div className="space-y-4">
          {[...Array(4)].map((_, i) => (
            <Skeleton key={i} className="h-48 w-full" />
          ))}
        </div>
      </div>
    );
  }

  return (
    <div className="max-w-3xl mx-auto py-8 px-4">
      {/* Header */}
      <div className="flex items-center justify-between mb-8">
        <div className="flex items-center gap-4">
          <Link href="/assistant">
            <Button variant="ghost" size="icon">
              <ChevronLeft className="h-5 w-5" />
            </Button>
          </Link>
          <div>
            <h1 className="text-2xl font-bold flex items-center gap-2">
              <Settings className="h-6 w-6" />
              AI Assistant Preferences
            </h1>
            <p className="text-muted-foreground">
              Customize how the AI assistant communicates with you
            </p>
          </div>
        </div>
        <div className="flex items-center gap-2">
          <Button variant="outline" onClick={handleReset} disabled={isResetting}>
            {isResetting ? (
              <Loader2 className="h-4 w-4 animate-spin mr-2" />
            ) : (
              <RotateCcw className="h-4 w-4 mr-2" />
            )}
            Reset to Defaults
          </Button>
          <Button onClick={handleSave} disabled={!hasChanges || isUpdating}>
            {isUpdating ? (
              <Loader2 className="h-4 w-4 animate-spin mr-2" />
            ) : (
              <Save className="h-4 w-4 mr-2" />
            )}
            Save Changes
          </Button>
        </div>
      </div>

      <div className="space-y-6">
        {/* Response Style */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.1 }}
        >
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <MessageSquare className="h-5 w-5" />
                Response Style
              </CardTitle>
              <CardDescription>Choose how detailed you want responses to be</CardDescription>
            </CardHeader>
            <CardContent className="space-y-6">
              <div className="space-y-3">
                <Label>Verbosity Level</Label>
                <div className="grid gap-3">
                  {RESPONSE_STYLES.map((style) => (
                    <label
                      key={style.value}
                      className={`flex items-start gap-3 p-4 rounded-lg border cursor-pointer transition-colors ${
                        (formData.responseStyle || preferences?.responseStyle) === style.value
                          ? 'border-primary bg-primary/5'
                          : 'hover:border-muted-foreground/50'
                      }`}
                    >
                      <input
                        type="radio"
                        name="responseStyle"
                        value={style.value}
                        checked={
                          (formData.responseStyle || preferences?.responseStyle) === style.value
                        }
                        onChange={(e) =>
                          handleChange('responseStyle', e.target.value as any)
                        }
                        className="mt-1"
                      />
                      <div>
                        <p className="font-medium">{style.label}</p>
                        <p className="text-sm text-muted-foreground">{style.description}</p>
                      </div>
                    </label>
                  ))}
                </div>
              </div>

              <Separator />

              <div className="space-y-3">
                <Label>Tone</Label>
                <Select
                  value={formData.tone || preferences?.tone}
                  onValueChange={(value) => handleChange('tone', value as any)}
                >
                  <SelectTrigger>
                    <SelectValue placeholder="Select tone" />
                  </SelectTrigger>
                  <SelectContent>
                    {TONES.map((tone) => (
                      <SelectItem key={tone.value} value={tone.value}>
                        <div>
                          <span className="font-medium">{tone.label}</span>
                          <span className="text-muted-foreground ml-2">- {tone.description}</span>
                        </div>
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
            </CardContent>
          </Card>
        </motion.div>

        {/* Behavior Settings */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.2 }}
        >
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Sliders className="h-5 w-5" />
                Behavior Settings
              </CardTitle>
              <CardDescription>Configure how the assistant behaves</CardDescription>
            </CardHeader>
            <CardContent className="space-y-6">
              <div className="flex items-center justify-between">
                <div>
                  <Label>Auto-confirm low-risk actions</Label>
                  <p className="text-sm text-muted-foreground">
                    Execute read-only actions without asking for confirmation
                  </p>
                </div>
                <Switch
                  checked={formData.autoConfirmLowRisk ?? preferences?.autoConfirmLowRisk}
                  onCheckedChange={(checked) => handleChange('autoConfirmLowRisk', checked)}
                />
              </div>

              <Separator />

              <div className="flex items-center justify-between">
                <div>
                  <Label>Show reasoning</Label>
                  <p className="text-sm text-muted-foreground">
                    Display the reasoning behind recommendations
                  </p>
                </div>
                <Switch
                  checked={formData.showReasoning ?? preferences?.showReasoning}
                  onCheckedChange={(checked) => handleChange('showReasoning', checked)}
                />
              </div>

              <Separator />

              <div className="flex items-center justify-between">
                <div>
                  <Label>Show token usage</Label>
                  <p className="text-sm text-muted-foreground">
                    Display token count for each response
                  </p>
                </div>
                <Switch
                  checked={formData.showTokenUsage ?? preferences?.showTokenUsage}
                  onCheckedChange={(checked) => handleChange('showTokenUsage', checked)}
                />
              </div>

              <Separator />

              <div className="space-y-3">
                <Label>Default date range</Label>
                <Select
                  value={formData.defaultDateRange || preferences?.defaultDateRange}
                  onValueChange={(value) => handleChange('defaultDateRange', value)}
                >
                  <SelectTrigger className="w-48">
                    <SelectValue placeholder="Select range" />
                  </SelectTrigger>
                  <SelectContent>
                    {DATE_RANGES.map((range) => (
                      <SelectItem key={range.value} value={range.value}>
                        {range.label}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
            </CardContent>
          </Card>
        </motion.div>

        {/* Preferred Metrics */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.3 }}
        >
          <Card>
            <CardHeader>
              <CardTitle>Preferred Metrics</CardTitle>
              <CardDescription>
                Select which metrics you want to see first in reports
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="grid grid-cols-2 gap-4">
                {METRICS.map((metric) => {
                  const isChecked = (
                    formData.preferredMetrics || preferences?.preferredMetrics || []
                  ).includes(metric.value);
                  return (
                    <label
                      key={metric.value}
                      className="flex items-center gap-3 cursor-pointer"
                    >
                      <Checkbox
                        checked={isChecked}
                        onCheckedChange={() => handleMetricToggle(metric.value)}
                      />
                      <span className="text-sm">{metric.label}</span>
                    </label>
                  );
                })}
              </div>
            </CardContent>
          </Card>
        </motion.div>

        {/* Notification Triggers */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.4 }}
        >
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Bell className="h-5 w-5" />
                Notification Triggers
              </CardTitle>
              <CardDescription>
                Choose which events trigger proactive AI suggestions
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="space-y-4">
                {NOTIFICATION_TRIGGERS.map((trigger) => {
                  const isChecked = (
                    formData.notificationTriggers || preferences?.notificationTriggers || []
                  ).includes(trigger.value);
                  return (
                    <label
                      key={trigger.value}
                      className="flex items-center gap-3 cursor-pointer"
                    >
                      <Checkbox
                        checked={isChecked}
                        onCheckedChange={() => handleTriggerToggle(trigger.value)}
                      />
                      <span className="text-sm">{trigger.label}</span>
                    </label>
                  );
                })}
              </div>
            </CardContent>
          </Card>
        </motion.div>
      </div>
    </div>
  );
}
