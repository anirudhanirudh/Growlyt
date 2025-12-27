'use client';

import { useState, useEffect } from 'react';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Checkbox } from '@/components/ui/checkbox';
import { Mail, Clock, GitBranch, Zap } from 'lucide-react';
import type { NurtureStep, StepType, ConditionType, ActionType, EmailTemplate } from '@/types/lead';

interface StepEditorProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  step: Partial<NurtureStep> | null;
  onSave: (step: Partial<NurtureStep>) => void;
  emailTemplates?: EmailTemplate[];
  isNew?: boolean;
}

const stepTypes: { type: StepType; label: string; icon: typeof Mail; description: string }[] = [
  { type: 'EMAIL', label: 'Send Email', icon: Mail, description: 'Send an email to the lead' },
  { type: 'WAIT', label: 'Wait', icon: Clock, description: 'Wait for a specified time' },
  { type: 'CONDITION', label: 'Condition', icon: GitBranch, description: 'Branch based on conditions' },
  { type: 'ACTION', label: 'Action', icon: Zap, description: 'Perform an action' },
];

const conditionTypes: { type: ConditionType; label: string }[] = [
  { type: 'EMAIL_OPENED', label: 'Email Opened' },
  { type: 'EMAIL_CLICKED', label: 'Email Clicked' },
  { type: 'SCORE_ABOVE', label: 'Score Above' },
  { type: 'SCORE_BELOW', label: 'Score Below' },
  { type: 'TAG_EXISTS', label: 'Has Tag' },
  { type: 'STATUS_EQUALS', label: 'Status Equals' },
];

const actionTypes: { type: ActionType; label: string }[] = [
  { type: 'ADD_TAG', label: 'Add Tag' },
  { type: 'REMOVE_TAG', label: 'Remove Tag' },
  { type: 'UPDATE_SCORE', label: 'Update Score' },
  { type: 'UPDATE_STATUS', label: 'Update Status' },
  { type: 'NOTIFY_USER', label: 'Notify User' },
  { type: 'WEBHOOK', label: 'Call Webhook' },
];

export function StepEditor({
  open,
  onOpenChange,
  step,
  onSave,
  emailTemplates = [],
  isNew = false,
}: StepEditorProps) {
  const [formData, setFormData] = useState<Partial<NurtureStep>>({
    stepType: 'EMAIL',
    name: '',
    delayDays: 0,
    delayHours: 0,
    delayMinutes: 0,
    isActive: true,
  });

  useEffect(() => {
    if (step) {
      setFormData({
        ...step,
        stepType: step.stepType || 'EMAIL',
        name: step.name || '',
        delayDays: step.delayDays || 0,
        delayHours: step.delayHours || 0,
        delayMinutes: step.delayMinutes || 0,
        isActive: step.isActive ?? true,
      });
    } else {
      setFormData({
        stepType: 'EMAIL',
        name: '',
        delayDays: 0,
        delayHours: 0,
        delayMinutes: 0,
        isActive: true,
      });
    }
  }, [step, open]);

  const handleSave = () => {
    onSave(formData);
    onOpenChange(false);
  };

  const updateField = <K extends keyof NurtureStep>(key: K, value: NurtureStep[K]) => {
    setFormData((prev) => ({ ...prev, [key]: value }));
  };

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-w-2xl max-h-[90vh] overflow-y-auto">
        <DialogHeader>
          <DialogTitle>{isNew ? 'Add Step' : 'Edit Step'}</DialogTitle>
          <DialogDescription>
            Configure the step settings for your nurture sequence
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-6 py-4">
          {/* Step Type Selection (only for new steps) */}
          {isNew && (
            <div className="space-y-3">
              <Label>Step Type</Label>
              <div className="grid grid-cols-2 gap-3">
                {stepTypes.map((type) => (
                  <button
                    key={type.type}
                    onClick={() => updateField('stepType', type.type)}
                    className={`p-4 border-2 rounded-lg text-left transition-all ${
                      formData.stepType === type.type
                        ? 'border-primary bg-primary/5'
                        : 'border-muted hover:border-muted-foreground/30'
                    }`}
                  >
                    <div className="flex items-center gap-3">
                      <type.icon className="h-5 w-5 text-primary" />
                      <div>
                        <p className="font-medium">{type.label}</p>
                        <p className="text-xs text-muted-foreground">{type.description}</p>
                      </div>
                    </div>
                  </button>
                ))}
              </div>
            </div>
          )}

          {/* Step Name */}
          <div className="space-y-2">
            <Label htmlFor="stepName">Step Name (optional)</Label>
            <Input
              id="stepName"
              value={formData.name || ''}
              onChange={(e) => updateField('name', e.target.value)}
              placeholder={`${stepTypes.find((t) => t.type === formData.stepType)?.label} step`}
            />
          </div>

          {/* Delay Settings (not for WAIT type which uses delay as main config) */}
          {formData.stepType !== 'WAIT' && (
            <div className="space-y-3">
              <Label>Delay from Previous Step</Label>
              <div className="grid grid-cols-3 gap-4">
                <div className="space-y-2">
                  <Label htmlFor="delayDays" className="text-sm text-muted-foreground">Days</Label>
                  <Input
                    id="delayDays"
                    type="number"
                    min="0"
                    value={formData.delayDays || 0}
                    onChange={(e) => updateField('delayDays', parseInt(e.target.value) || 0)}
                  />
                </div>
                <div className="space-y-2">
                  <Label htmlFor="delayHours" className="text-sm text-muted-foreground">Hours</Label>
                  <Input
                    id="delayHours"
                    type="number"
                    min="0"
                    max="23"
                    value={formData.delayHours || 0}
                    onChange={(e) => updateField('delayHours', parseInt(e.target.value) || 0)}
                  />
                </div>
                <div className="space-y-2">
                  <Label htmlFor="delayMinutes" className="text-sm text-muted-foreground">Minutes</Label>
                  <Input
                    id="delayMinutes"
                    type="number"
                    min="0"
                    max="59"
                    value={formData.delayMinutes || 0}
                    onChange={(e) => updateField('delayMinutes', parseInt(e.target.value) || 0)}
                  />
                </div>
              </div>
            </div>
          )}

          {/* Email Step Config */}
          {formData.stepType === 'EMAIL' && (
            <div className="space-y-4 border-t pt-4">
              <Label className="text-base font-semibold">Email Settings</Label>

              <div className="space-y-2">
                <Label htmlFor="emailTemplate">Email Template</Label>
                <Select
                  value={formData.emailTemplateId || ''}
                  onValueChange={(v) => updateField('emailTemplateId', v)}
                >
                  <SelectTrigger id="emailTemplate">
                    <SelectValue placeholder="Select a template" />
                  </SelectTrigger>
                  <SelectContent>
                    {emailTemplates.map((template) => (
                      <SelectItem key={template.id} value={template.id}>
                        {template.name}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>

              <div className="space-y-2">
                <Label htmlFor="emailSubject">Subject Line (override)</Label>
                <Input
                  id="emailSubject"
                  value={formData.emailSubject || ''}
                  onChange={(e) => updateField('emailSubject', e.target.value)}
                  placeholder="Uses template subject if empty"
                />
              </div>

              <div className="space-y-2">
                <Label htmlFor="emailContent">Custom Content (optional)</Label>
                <Textarea
                  id="emailContent"
                  value={formData.emailContent || ''}
                  onChange={(e) => updateField('emailContent', e.target.value)}
                  placeholder="Override template content or leave empty"
                  rows={4}
                />
              </div>
            </div>
          )}

          {/* Wait Step Config */}
          {formData.stepType === 'WAIT' && (
            <div className="space-y-4 border-t pt-4">
              <Label className="text-base font-semibold">Wait Duration</Label>
              <div className="grid grid-cols-3 gap-4">
                <div className="space-y-2">
                  <Label htmlFor="waitDays" className="text-sm text-muted-foreground">Days</Label>
                  <Input
                    id="waitDays"
                    type="number"
                    min="0"
                    value={formData.delayDays || 0}
                    onChange={(e) => updateField('delayDays', parseInt(e.target.value) || 0)}
                  />
                </div>
                <div className="space-y-2">
                  <Label htmlFor="waitHours" className="text-sm text-muted-foreground">Hours</Label>
                  <Input
                    id="waitHours"
                    type="number"
                    min="0"
                    max="23"
                    value={formData.delayHours || 0}
                    onChange={(e) => updateField('delayHours', parseInt(e.target.value) || 0)}
                  />
                </div>
                <div className="space-y-2">
                  <Label htmlFor="waitMinutes" className="text-sm text-muted-foreground">Minutes</Label>
                  <Input
                    id="waitMinutes"
                    type="number"
                    min="0"
                    max="59"
                    value={formData.delayMinutes || 0}
                    onChange={(e) => updateField('delayMinutes', parseInt(e.target.value) || 0)}
                  />
                </div>
              </div>
            </div>
          )}

          {/* Condition Step Config */}
          {formData.stepType === 'CONDITION' && (
            <div className="space-y-4 border-t pt-4">
              <Label className="text-base font-semibold">Condition Settings</Label>

              <div className="space-y-2">
                <Label htmlFor="conditionType">Condition Type</Label>
                <Select
                  value={formData.conditionType || ''}
                  onValueChange={(v) => updateField('conditionType', v as ConditionType)}
                >
                  <SelectTrigger id="conditionType">
                    <SelectValue placeholder="Select condition" />
                  </SelectTrigger>
                  <SelectContent>
                    {conditionTypes.map((condition) => (
                      <SelectItem key={condition.type} value={condition.type}>
                        {condition.label}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>

              {(formData.conditionType === 'SCORE_ABOVE' || formData.conditionType === 'SCORE_BELOW') && (
                <div className="space-y-2">
                  <Label htmlFor="scoreThreshold">Score Threshold</Label>
                  <Input
                    id="scoreThreshold"
                    type="number"
                    placeholder="Enter score value"
                    value={(formData.conditionConfig as { threshold?: number })?.threshold || ''}
                    onChange={(e) =>
                      updateField('conditionConfig', { threshold: parseInt(e.target.value) || 0 })
                    }
                  />
                </div>
              )}

              {formData.conditionType === 'TAG_EXISTS' && (
                <div className="space-y-2">
                  <Label htmlFor="tagName">Tag Name</Label>
                  <Input
                    id="tagName"
                    placeholder="Enter tag name"
                    value={(formData.conditionConfig as { tag?: string })?.tag || ''}
                    onChange={(e) =>
                      updateField('conditionConfig', { tag: e.target.value })
                    }
                  />
                </div>
              )}

              <div className="grid grid-cols-2 gap-4">
                <div className="space-y-2">
                  <Label htmlFor="trueStep">If True, Go To Step #</Label>
                  <Input
                    id="trueStep"
                    type="number"
                    min="1"
                    value={formData.trueNextStep || ''}
                    onChange={(e) => updateField('trueNextStep', parseInt(e.target.value) || undefined)}
                    placeholder="Next step"
                  />
                </div>
                <div className="space-y-2">
                  <Label htmlFor="falseStep">If False, Go To Step #</Label>
                  <Input
                    id="falseStep"
                    type="number"
                    min="1"
                    value={formData.falseNextStep || ''}
                    onChange={(e) => updateField('falseNextStep', parseInt(e.target.value) || undefined)}
                    placeholder="Skip to step"
                  />
                </div>
              </div>
            </div>
          )}

          {/* Action Step Config */}
          {formData.stepType === 'ACTION' && (
            <div className="space-y-4 border-t pt-4">
              <Label className="text-base font-semibold">Action Settings</Label>

              <div className="space-y-2">
                <Label htmlFor="actionType">Action Type</Label>
                <Select
                  value={formData.actionType || ''}
                  onValueChange={(v) => updateField('actionType', v as ActionType)}
                >
                  <SelectTrigger id="actionType">
                    <SelectValue placeholder="Select action" />
                  </SelectTrigger>
                  <SelectContent>
                    {actionTypes.map((action) => (
                      <SelectItem key={action.type} value={action.type}>
                        {action.label}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>

              {(formData.actionType === 'ADD_TAG' || formData.actionType === 'REMOVE_TAG') && (
                <div className="space-y-2">
                  <Label htmlFor="actionTag">Tag</Label>
                  <Input
                    id="actionTag"
                    placeholder="Enter tag name"
                    value={(formData.actionConfig as { tag?: string })?.tag || ''}
                    onChange={(e) =>
                      updateField('actionConfig', { tag: e.target.value })
                    }
                  />
                </div>
              )}

              {formData.actionType === 'UPDATE_SCORE' && (
                <div className="space-y-2">
                  <Label htmlFor="scoreChange">Score Change</Label>
                  <Input
                    id="scoreChange"
                    type="number"
                    placeholder="e.g., 10 or -5"
                    value={(formData.actionConfig as { points?: number })?.points || ''}
                    onChange={(e) =>
                      updateField('actionConfig', { points: parseInt(e.target.value) || 0 })
                    }
                  />
                </div>
              )}

              {formData.actionType === 'UPDATE_STATUS' && (
                <div className="space-y-2">
                  <Label htmlFor="newStatus">New Status</Label>
                  <Select
                    value={(formData.actionConfig as { status?: string })?.status || ''}
                    onValueChange={(v) => updateField('actionConfig', { status: v })}
                  >
                    <SelectTrigger id="newStatus">
                      <SelectValue placeholder="Select status" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="NEW">New</SelectItem>
                      <SelectItem value="CONTACTED">Contacted</SelectItem>
                      <SelectItem value="ENGAGED">Engaged</SelectItem>
                      <SelectItem value="QUALIFIED">Qualified</SelectItem>
                      <SelectItem value="CONVERTED">Converted</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
              )}

              {formData.actionType === 'WEBHOOK' && (
                <div className="space-y-2">
                  <Label htmlFor="webhookUrl">Webhook URL</Label>
                  <Input
                    id="webhookUrl"
                    type="url"
                    placeholder="https://..."
                    value={(formData.actionConfig as { url?: string })?.url || ''}
                    onChange={(e) =>
                      updateField('actionConfig', { url: e.target.value })
                    }
                  />
                </div>
              )}

              {formData.actionType === 'NOTIFY_USER' && (
                <div className="space-y-2">
                  <Label htmlFor="notificationMessage">Notification Message</Label>
                  <Textarea
                    id="notificationMessage"
                    placeholder="Enter notification message"
                    value={(formData.actionConfig as { message?: string })?.message || ''}
                    onChange={(e) =>
                      updateField('actionConfig', { message: e.target.value })
                    }
                    rows={2}
                  />
                </div>
              )}
            </div>
          )}

          {/* Active Toggle */}
          <div className="flex items-center gap-2 pt-2">
            <Checkbox
              id="stepActive"
              checked={formData.isActive}
              onCheckedChange={(checked) => updateField('isActive', checked as boolean)}
            />
            <Label htmlFor="stepActive" className="font-normal">
              Step is active
            </Label>
          </div>
        </div>

        <DialogFooter>
          <Button variant="outline" onClick={() => onOpenChange(false)}>
            Cancel
          </Button>
          <Button onClick={handleSave}>
            {isNew ? 'Add Step' : 'Save Changes'}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
