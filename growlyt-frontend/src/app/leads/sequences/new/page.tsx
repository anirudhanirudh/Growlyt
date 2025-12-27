'use client';

import { useState, useCallback } from 'react';
import { useRouter } from 'next/navigation';
import { motion, AnimatePresence } from 'framer-motion';
import {
  DndContext,
  closestCenter,
  KeyboardSensor,
  PointerSensor,
  useSensor,
  useSensors,
  type DragEndEvent,
} from '@dnd-kit/core';
import {
  arrayMove,
  SortableContext,
  sortableKeyboardCoordinates,
  verticalListSortingStrategy,
} from '@dnd-kit/sortable';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Skeleton } from '@/components/ui/skeleton';
import {
  ArrowLeft,
  Save,
  Settings,
  Workflow,
  Play,
} from 'lucide-react';
import Link from 'next/link';
import { toast } from 'sonner';
import { v4 as uuidv4 } from 'uuid';
import {
  StepNode,
  AddStepButton,
  StepEditor,
  SequenceSettings,
} from '@/components/leads/sequence-builder';
import {
  useCreateNurtureSequence,
  useActiveEmailTemplates,
} from '@/hooks/useLeads';
import type { NurtureStep, TriggerType, NurtureSequence } from '@/types/lead';

export default function NewSequencePage() {
  const router = useRouter();
  const [activeTab, setActiveTab] = useState('workflow');
  const [expandedStepId, setExpandedStepId] = useState<string | null>(null);

  // Sequence state
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [steps, setSteps] = useState<NurtureStep[]>([]);
  const [triggerType, setTriggerType] = useState<TriggerType>('MANUAL');
  const [triggerConfig, setTriggerConfig] = useState<Record<string, unknown>>({});
  const [sendWindow, setSendWindow] = useState<NurtureSequence['sendWindow']>({
    days: ['MON', 'TUE', 'WED', 'THU', 'FRI'],
    hours: { start: 9, end: 17 },
  });
  const [timezone, setTimezone] = useState('America/New_York');
  const [fromEmail, setFromEmail] = useState('');
  const [fromName, setFromName] = useState('');
  const [replyToEmail, setReplyToEmail] = useState('');

  // Step editor state
  const [stepEditorOpen, setStepEditorOpen] = useState(false);
  const [editingStep, setEditingStep] = useState<Partial<NurtureStep> | null>(null);
  const [isNewStep, setIsNewStep] = useState(false);

  const createSequence = useCreateNurtureSequence();
  const { data: templates, isLoading: templatesLoading } = useActiveEmailTemplates();

  const sensors = useSensors(
    useSensor(PointerSensor, { activationConstraint: { distance: 8 } }),
    useSensor(KeyboardSensor, { coordinateGetter: sortableKeyboardCoordinates })
  );

  const handleDragEnd = (event: DragEndEvent) => {
    const { active, over } = event;

    if (over && active.id !== over.id) {
      setSteps((items) => {
        const oldIndex = items.findIndex((item) => item.id === active.id);
        const newIndex = items.findIndex((item) => item.id === over.id);
        return arrayMove(items, oldIndex, newIndex).map((step, idx) => ({
          ...step,
          stepNumber: idx + 1,
        }));
      });
    }
  };

  const handleAddStep = () => {
    setEditingStep(null);
    setIsNewStep(true);
    setStepEditorOpen(true);
  };

  const handleEditStep = (step: NurtureStep) => {
    setEditingStep(step);
    setIsNewStep(false);
    setStepEditorOpen(true);
  };

  const handleSaveStep = (stepData: Partial<NurtureStep>) => {
    if (isNewStep) {
      const newStep: NurtureStep = {
        id: uuidv4(),
        sequenceId: '',
        stepNumber: steps.length + 1,
        stepType: stepData.stepType || 'EMAIL',
        name: stepData.name,
        delayDays: stepData.delayDays || 0,
        delayHours: stepData.delayHours || 0,
        delayMinutes: stepData.delayMinutes || 0,
        totalDelayHours:
          (stepData.delayDays || 0) * 24 +
          (stepData.delayHours || 0) +
          (stepData.delayMinutes || 0) / 60,
        emailTemplateId: stepData.emailTemplateId,
        emailSubject: stepData.emailSubject,
        emailContent: stepData.emailContent,
        conditionType: stepData.conditionType,
        conditionConfig: stepData.conditionConfig,
        trueNextStep: stepData.trueNextStep,
        falseNextStep: stepData.falseNextStep,
        actionType: stepData.actionType,
        actionConfig: stepData.actionConfig,
        isActive: stepData.isActive ?? true,
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString(),
      };
      setSteps((prev) => [...prev, newStep]);
    } else if (editingStep?.id) {
      setSteps((prev) =>
        prev.map((step) =>
          step.id === editingStep.id
            ? {
                ...step,
                ...stepData,
                totalDelayHours:
                  (stepData.delayDays || step.delayDays) * 24 +
                  (stepData.delayHours || step.delayHours) +
                  (stepData.delayMinutes || step.delayMinutes) / 60,
                updatedAt: new Date().toISOString(),
              }
            : step
        )
      );
    }
  };

  const handleRemoveStep = (id: string) => {
    setSteps((prev) =>
      prev.filter((step) => step.id !== id).map((step, idx) => ({
        ...step,
        stepNumber: idx + 1,
      }))
    );
  };

  const handleSave = async () => {
    if (!name.trim()) {
      toast.error('Please enter a sequence name');
      return;
    }

    if (steps.length === 0) {
      toast.error('Please add at least one step');
      return;
    }

    try {
      await createSequence.mutateAsync({
        name,
        description,
        triggerType,
        triggerConfig,
        sendWindow,
        timezone,
        fromEmail: fromEmail || undefined,
        fromName: fromName || undefined,
        replyToEmail: replyToEmail || undefined,
        isActive: false, // Start inactive
        steps: steps.map((step) => ({
          stepType: step.stepType,
          name: step.name,
          delayDays: step.delayDays,
          delayHours: step.delayHours,
          delayMinutes: step.delayMinutes,
          emailTemplateId: step.emailTemplateId,
          emailSubject: step.emailSubject,
          emailContent: step.emailContent,
          conditionType: step.conditionType,
          conditionConfig: step.conditionConfig,
          trueNextStep: step.trueNextStep,
          falseNextStep: step.falseNextStep,
          actionType: step.actionType,
          actionConfig: step.actionConfig,
          isActive: step.isActive,
        })),
      });
      router.push('/leads/sequences');
    } catch (error) {
      // Error handled by mutation
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex items-center justify-between"
      >
        <div className="flex items-center gap-4">
          <Link href="/leads/sequences">
            <Button variant="ghost" size="icon">
              <ArrowLeft className="h-4 w-4" />
            </Button>
          </Link>
          <div>
            <h1 className="text-2xl font-bold tracking-tight">Create Nurture Sequence</h1>
            <p className="text-muted-foreground">
              Build an automated email workflow for your leads
            </p>
          </div>
        </div>
        <Button onClick={handleSave} disabled={createSequence.isPending}>
          <Save className="h-4 w-4 mr-2" />
          {createSequence.isPending ? 'Saving...' : 'Save Sequence'}
        </Button>
      </motion.div>

      {/* Sequence Details */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        <Card>
          <CardHeader>
            <CardTitle className="text-base">Sequence Details</CardTitle>
          </CardHeader>
          <CardContent className="grid gap-4 sm:grid-cols-2">
            <div className="space-y-2">
              <Label htmlFor="name">Sequence Name</Label>
              <Input
                id="name"
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder="e.g., Welcome Series, Lead Nurture"
              />
            </div>
            <div className="space-y-2 sm:col-span-2 sm:col-start-1">
              <Label htmlFor="description">Description (optional)</Label>
              <Textarea
                id="description"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                placeholder="Describe this sequence's purpose"
                rows={2}
              />
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Builder Tabs */}
      <Tabs value={activeTab} onValueChange={setActiveTab}>
        <TabsList className="grid w-full grid-cols-2">
          <TabsTrigger value="workflow" className="gap-2">
            <Workflow className="h-4 w-4" />
            Workflow
          </TabsTrigger>
          <TabsTrigger value="settings" className="gap-2">
            <Settings className="h-4 w-4" />
            Settings
          </TabsTrigger>
        </TabsList>

        <motion.div
          key={activeTab}
          initial={{ opacity: 0, x: 10 }}
          animate={{ opacity: 1, x: 0 }}
          transition={{ duration: 0.2 }}
        >
          <TabsContent value="workflow" className="mt-6">
            <Card>
              <CardHeader>
                <div className="flex items-center justify-between">
                  <div>
                    <CardTitle className="text-base">Sequence Steps</CardTitle>
                    <p className="text-sm text-muted-foreground">
                      Drag to reorder steps in your workflow
                    </p>
                  </div>
                  <span className="text-sm text-muted-foreground">
                    {steps.length} step{steps.length !== 1 ? 's' : ''}
                  </span>
                </div>
              </CardHeader>
              <CardContent>
                {/* Start Indicator */}
                <div className="flex justify-center mb-4">
                  <div className="flex items-center gap-2 px-4 py-2 bg-green-500/10 text-green-600 rounded-full text-sm font-medium">
                    <Play className="h-4 w-4" />
                    Sequence Start
                  </div>
                </div>

                {steps.length === 0 ? (
                  <div className="text-center py-12 border-2 border-dashed rounded-lg">
                    <Workflow className="h-10 w-10 text-muted-foreground/50 mx-auto mb-3" />
                    <p className="text-muted-foreground mb-4">No steps added yet</p>
                    <Button onClick={handleAddStep}>
                      Add Your First Step
                    </Button>
                  </div>
                ) : (
                  <DndContext
                    sensors={sensors}
                    collisionDetection={closestCenter}
                    onDragEnd={handleDragEnd}
                  >
                    <SortableContext
                      items={steps.map((s) => s.id)}
                      strategy={verticalListSortingStrategy}
                    >
                      <div className="space-y-0">
                        <AnimatePresence mode="popLayout">
                          {steps.map((step, index) => (
                            <StepNode
                              key={step.id}
                              step={step}
                              stepNumber={index + 1}
                              isExpanded={expandedStepId === step.id}
                              onToggleExpand={() =>
                                setExpandedStepId(
                                  expandedStepId === step.id ? null : step.id
                                )
                              }
                              onEdit={() => handleEditStep(step)}
                              onRemove={() => handleRemoveStep(step.id)}
                            />
                          ))}
                        </AnimatePresence>
                      </div>
                    </SortableContext>
                  </DndContext>
                )}

                {/* Add Step Button */}
                <div className="mt-4">
                  <AddStepButton onClick={handleAddStep} />
                </div>

                {/* End Indicator */}
                <div className="flex justify-center mt-4">
                  <div className="px-4 py-2 bg-muted text-muted-foreground rounded-full text-sm font-medium">
                    Sequence Complete
                  </div>
                </div>
              </CardContent>
            </Card>
          </TabsContent>

          <TabsContent value="settings" className="mt-6">
            <div className="max-w-2xl">
              <SequenceSettings
                triggerType={triggerType}
                triggerConfig={triggerConfig}
                sendWindow={sendWindow}
                timezone={timezone}
                fromEmail={fromEmail}
                fromName={fromName}
                replyToEmail={replyToEmail}
                onTriggerTypeChange={setTriggerType}
                onTriggerConfigChange={setTriggerConfig}
                onSendWindowChange={setSendWindow}
                onTimezoneChange={setTimezone}
                onFromEmailChange={setFromEmail}
                onFromNameChange={setFromName}
                onReplyToEmailChange={setReplyToEmail}
              />
            </div>
          </TabsContent>
        </motion.div>
      </Tabs>

      {/* Step Editor Dialog */}
      <StepEditor
        open={stepEditorOpen}
        onOpenChange={setStepEditorOpen}
        step={editingStep}
        onSave={handleSaveStep}
        emailTemplates={templates || []}
        isNew={isNewStep}
      />
    </div>
  );
}
