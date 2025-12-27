'use client';

import { Card, CardContent, CardHeader, CardTitle, CardDescription } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Checkbox } from '@/components/ui/checkbox';
import { Textarea } from '@/components/ui/textarea';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Badge } from '@/components/ui/badge';
import { X } from 'lucide-react';
import type { CaptureForm, NurtureSequence } from '@/types/lead';
import { useState } from 'react';

interface FormSettingsProps {
  settings: CaptureForm['settings'];
  onSettingsChange: (settings: CaptureForm['settings']) => void;
  sequences?: NurtureSequence[];
}

export function FormSettings({ settings, onSettingsChange, sequences = [] }: FormSettingsProps) {
  const [newTag, setNewTag] = useState('');

  const handleAddTag = () => {
    if (newTag.trim() && !settings.addTags?.includes(newTag.trim())) {
      onSettingsChange({
        ...settings,
        addTags: [...(settings.addTags || []), newTag.trim()],
      });
      setNewTag('');
    }
  };

  const handleRemoveTag = (tag: string) => {
    onSettingsChange({
      ...settings,
      addTags: settings.addTags?.filter((t) => t !== tag),
    });
  };

  return (
    <div className="space-y-6">
      {/* Submit Button */}
      <Card>
        <CardHeader className="pb-3">
          <CardTitle className="text-base">Submit Button</CardTitle>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="submitButtonText">Button Text</Label>
            <Input
              id="submitButtonText"
              value={settings.submitButtonText || ''}
              onChange={(e) =>
                onSettingsChange({ ...settings, submitButtonText: e.target.value })
              }
              placeholder="Submit"
            />
          </div>
        </CardContent>
      </Card>

      {/* After Submission */}
      <Card>
        <CardHeader className="pb-3">
          <CardTitle className="text-base">After Submission</CardTitle>
          <CardDescription>What happens when the form is submitted</CardDescription>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="successMessage">Success Message</Label>
            <Textarea
              id="successMessage"
              value={settings.successMessage || ''}
              onChange={(e) =>
                onSettingsChange({ ...settings, successMessage: e.target.value })
              }
              placeholder="Thank you for your submission!"
              rows={2}
            />
          </div>

          <div className="space-y-2">
            <Label htmlFor="redirectUrl">Redirect URL (optional)</Label>
            <Input
              id="redirectUrl"
              type="url"
              value={settings.redirectUrl || ''}
              onChange={(e) =>
                onSettingsChange({ ...settings, redirectUrl: e.target.value })
              }
              placeholder="https://example.com/thank-you"
            />
            <p className="text-xs text-muted-foreground">
              Leave empty to show success message instead
            </p>
          </div>
        </CardContent>
      </Card>

      {/* Lead Processing */}
      <Card>
        <CardHeader className="pb-3">
          <CardTitle className="text-base">Lead Processing</CardTitle>
          <CardDescription>How captured leads should be handled</CardDescription>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="flex items-center gap-2">
            <Checkbox
              id="doubleOptIn"
              checked={settings.doubleOptIn || false}
              onCheckedChange={(checked) =>
                onSettingsChange({ ...settings, doubleOptIn: checked as boolean })
              }
            />
            <Label htmlFor="doubleOptIn" className="font-normal">
              Require double opt-in (sends confirmation email)
            </Label>
          </div>

          <div className="space-y-2">
            <Label>Auto-add Tags</Label>
            <div className="flex gap-2">
              <Input
                value={newTag}
                onChange={(e) => setNewTag(e.target.value)}
                placeholder="Enter tag name"
                onKeyDown={(e) => {
                  if (e.key === 'Enter') {
                    e.preventDefault();
                    handleAddTag();
                  }
                }}
              />
              <button
                type="button"
                onClick={handleAddTag}
                className="px-3 py-2 text-sm bg-primary text-primary-foreground rounded-md hover:bg-primary/90"
              >
                Add
              </button>
            </div>
            {settings.addTags && settings.addTags.length > 0 && (
              <div className="flex flex-wrap gap-2 mt-2">
                {settings.addTags.map((tag) => (
                  <Badge key={tag} variant="secondary" className="gap-1">
                    {tag}
                    <button
                      type="button"
                      onClick={() => handleRemoveTag(tag)}
                      className="ml-1 hover:text-destructive"
                    >
                      <X className="h-3 w-3" />
                    </button>
                  </Badge>
                ))}
              </div>
            )}
          </div>

          <div className="space-y-2">
            <Label htmlFor="enrollSequence">Enroll in Nurture Sequence</Label>
            <Select
              value={settings.enrollSequence || 'none'}
              onValueChange={(value) =>
                onSettingsChange({
                  ...settings,
                  enrollSequence: value === 'none' ? undefined : value,
                })
              }
            >
              <SelectTrigger id="enrollSequence">
                <SelectValue placeholder="Select a sequence (optional)" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="none">No sequence</SelectItem>
                {sequences.map((seq) => (
                  <SelectItem key={seq.id} value={seq.id}>
                    {seq.name}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
            <p className="text-xs text-muted-foreground">
              Automatically enroll new leads in a nurture sequence
            </p>
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
