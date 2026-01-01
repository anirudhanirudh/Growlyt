'use client';

import { useState, useCallback, useEffect } from 'react';
import { useRouter, useParams } from 'next/navigation';
import { motion } from 'framer-motion';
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
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Skeleton } from '@/components/ui/skeleton';
import {
  ArrowLeft,
  Save,
  Eye,
  Settings,
  Layers,
} from 'lucide-react';
import Link from 'next/link';
import { toast } from 'sonner';
import { v4 as uuidv4 } from 'uuid';
import {
  FormFieldItem,
  FieldPalette,
  FieldPresets,
  FormPreview,
  FormSettings,
} from '@/components/leads/form-builder';
import {
  useCaptureForm,
  useUpdateCaptureForm,
  useActiveNurtureSequences,
} from '@/hooks/useLeads';
import type { FormField, FormType, CaptureForm } from '@/types/lead';

const formTypes: { value: FormType; label: string; description: string }[] = [
  { value: 'CONTACT', label: 'Contact Form', description: 'General contact or inquiry form' },
  { value: 'NEWSLETTER', label: 'Newsletter', description: 'Email newsletter signup form' },
  { value: 'LEAD_MAGNET', label: 'Lead Magnet', description: 'Download or resource access form' },
  { value: 'BOOKING', label: 'Booking', description: 'Appointment or demo booking form' },
  { value: 'SURVEY', label: 'Survey', description: 'Feedback or survey form' },
  { value: 'CUSTOM', label: 'Custom', description: 'Custom purpose form' },
];

export default function EditFormPage() {
  const router = useRouter();
  const params = useParams();
  const formId = params.formId as string;

  const [activeTab, setActiveTab] = useState('fields');
  const [expandedFieldId, setExpandedFieldId] = useState<string | null>(null);
  const [isInitialized, setIsInitialized] = useState(false);

  // Form state
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [formType, setFormType] = useState<FormType>('CONTACT');
  const [fields, setFields] = useState<FormField[]>([]);
  const [settings, setSettings] = useState<CaptureForm['settings']>({
    submitButtonText: 'Submit',
    successMessage: 'Thank you for your submission!',
    doubleOptIn: false,
    addTags: [],
  });

  const { data: form, isLoading: formLoading } = useCaptureForm(formId);
  const updateForm = useUpdateCaptureForm();
  const { data: sequences, isLoading: sequencesLoading } = useActiveNurtureSequences();

  // Initialize form data when loaded
  useEffect(() => {
    if (form && !isInitialized) {
      setName(form.name);
      setDescription(form.description || '');
      setFormType(form.formType);
      setFields(form.fields);
      setSettings(form.settings);
      setIsInitialized(true);
    }
  }, [form, isInitialized]);

  const sensors = useSensors(
    useSensor(PointerSensor, { activationConstraint: { distance: 8 } }),
    useSensor(KeyboardSensor, { coordinateGetter: sortableKeyboardCoordinates })
  );

  const handleDragEnd = (event: DragEndEvent) => {
    const { active, over } = event;

    if (over && active.id !== over.id) {
      setFields((items) => {
        const oldIndex = items.findIndex((item) => item.id === active.id);
        const newIndex = items.findIndex((item) => item.id === over.id);
        return arrayMove(items, oldIndex, newIndex).map((field, idx) => ({
          ...field,
          sortOrder: idx,
        }));
      });
    }
  };

  const addField = useCallback((type: FormField['type']) => {
    const newField: FormField = {
      id: uuidv4(),
      type,
      name: `field_${Date.now()}`,
      label: type.charAt(0).toUpperCase() + type.slice(1) + ' Field',
      placeholder: '',
      required: false,
      sortOrder: fields.length,
    };
    setFields((prev) => [...prev, newField]);
    setExpandedFieldId(newField.id);
  }, [fields.length]);

  const addPresetFields = useCallback((presetFieldData: Partial<FormField>[]) => {
    const newFields = presetFieldData.map((fieldData, idx) => ({
      id: uuidv4(),
      type: fieldData.type || 'text',
      name: fieldData.name || `field_${Date.now()}_${idx}`,
      label: fieldData.label || 'Untitled',
      placeholder: fieldData.placeholder || '',
      required: fieldData.required || false,
      options: fieldData.options,
      sortOrder: fields.length + idx,
    })) as FormField[];
    setFields((prev) => [...prev, ...newFields]);
  }, [fields.length]);

  const updateField = useCallback((updatedField: FormField) => {
    setFields((prev) =>
      prev.map((field) => (field.id === updatedField.id ? updatedField : field))
    );
  }, []);

  const removeField = useCallback((id: string) => {
    setFields((prev) => prev.filter((field) => field.id !== id));
    if (expandedFieldId === id) {
      setExpandedFieldId(null);
    }
  }, [expandedFieldId]);

  const handleSave = async () => {
    if (!name.trim()) {
      toast.error('Please enter a form name');
      return;
    }

    if (fields.length === 0) {
      toast.error('Please add at least one field');
      return;
    }

    // Validate that email field exists for lead capture
    const hasEmailField = fields.some((f) => f.type === 'email' || f.name === 'email');
    if (!hasEmailField) {
      toast.error('Form must include an email field for lead capture');
      return;
    }

    try {
      // Transform fields to backend format (remove sortOrder, ensure proper structure)
      const formattedFields = fields.map(({ sortOrder, ...field }) => field);

      await updateForm.mutateAsync({
        formId,
        data: {
          name,
          description,
          formType,
          fields: formattedFields,
          submitButtonText: settings.submitButtonText || 'Submit',
          settings: {
            successMessage: settings.successMessage,
            redirectUrl: settings.redirectUrl,
            doubleOptIn: settings.doubleOptIn,
          },
          tagsToAdd: settings.addTags,
          nurtureSequenceId: settings.enrollSequence,
          autoAssignTo: settings.assignTo,
          styling: form?.styling || {},
        },
      });
      router.push('/leads/forms');
    } catch (error) {
      // Error handled by mutation
    }
  };

  if (formLoading) {
    return (
      <div className="space-y-6">
        <Skeleton className="h-12 w-64" />
        <Skeleton className="h-48" />
        <Skeleton className="h-96" />
      </div>
    );
  }

  if (!form) {
    return (
      <div className="text-center py-12">
        <p className="text-muted-foreground">Form not found</p>
        <Link href="/leads/forms">
          <Button variant="link">Back to Forms</Button>
        </Link>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex items-center justify-between"
      >
        <div className="flex items-center gap-4">
          <Link href="/leads/forms">
            <Button variant="ghost" size="icon">
              <ArrowLeft className="h-4 w-4" />
            </Button>
          </Link>
          <div>
            <h1 className="text-2xl font-bold tracking-tight">Edit Form</h1>
            <p className="text-muted-foreground">
              Modify your capture form settings and fields
            </p>
          </div>
        </div>
        <Button onClick={handleSave} disabled={updateForm.isPending}>
          <Save className="h-4 w-4 mr-2" />
          {updateForm.isPending ? 'Saving...' : 'Save Changes'}
        </Button>
      </motion.div>

      {/* Form Details */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        <Card>
          <CardHeader>
            <CardTitle className="text-base">Form Details</CardTitle>
          </CardHeader>
          <CardContent className="grid gap-4 sm:grid-cols-2">
            <div className="space-y-2">
              <Label htmlFor="name">Form Name</Label>
              <Input
                id="name"
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder="e.g., Contact Form, Newsletter Signup"
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="formType">Form Type</Label>
              <Select value={formType} onValueChange={(v) => setFormType(v as FormType)}>
                <SelectTrigger id="formType">
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  {formTypes.map((type) => (
                    <SelectItem key={type.value} value={type.value}>
                      <div>
                        <span>{type.label}</span>
                      </div>
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
            <div className="space-y-2 sm:col-span-2">
              <Label htmlFor="description">Description (optional)</Label>
              <Textarea
                id="description"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                placeholder="Internal description for this form"
                rows={2}
              />
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Builder Tabs */}
      <Tabs value={activeTab} onValueChange={setActiveTab}>
        <TabsList className="grid w-full grid-cols-3">
          <TabsTrigger value="fields" className="gap-2">
            <Layers className="h-4 w-4" />
            Fields
          </TabsTrigger>
          <TabsTrigger value="settings" className="gap-2">
            <Settings className="h-4 w-4" />
            Settings
          </TabsTrigger>
          <TabsTrigger value="preview" className="gap-2">
            <Eye className="h-4 w-4" />
            Preview
          </TabsTrigger>
        </TabsList>

        <motion.div
          key={activeTab}
          initial={{ opacity: 0, x: 10 }}
          animate={{ opacity: 1, x: 0 }}
          transition={{ duration: 0.2 }}
        >
          <TabsContent value="fields" className="mt-6">
            <div className="grid gap-6 lg:grid-cols-[300px_1fr]">
              {/* Sidebar - Field Palette */}
              <div>
                <FieldPalette onAddField={addField} />
                <FieldPresets onAddPreset={addPresetFields} />
              </div>

              {/* Main - Field List */}
              <Card>
                <CardHeader className="pb-3">
                  <div className="flex items-center justify-between">
                    <CardTitle className="text-base">Form Fields</CardTitle>
                    <span className="text-sm text-muted-foreground">
                      {fields.length} field{fields.length !== 1 ? 's' : ''}
                    </span>
                  </div>
                </CardHeader>
                <CardContent>
                  {fields.length === 0 ? (
                    <div className="text-center py-12 border-2 border-dashed rounded-lg">
                      <Layers className="h-10 w-10 text-muted-foreground/50 mx-auto mb-3" />
                      <p className="text-muted-foreground mb-2">No fields added yet</p>
                      <p className="text-sm text-muted-foreground">
                        Click a field type on the left or use a preset
                      </p>
                    </div>
                  ) : (
                    <DndContext
                      sensors={sensors}
                      collisionDetection={closestCenter}
                      onDragEnd={handleDragEnd}
                    >
                      <SortableContext
                        items={fields.map((f) => f.id)}
                        strategy={verticalListSortingStrategy}
                      >
                        <div className="space-y-3">
                          {fields.map((field) => (
                            <FormFieldItem
                              key={field.id}
                              field={field}
                              onUpdate={updateField}
                              onRemove={removeField}
                              isExpanded={expandedFieldId === field.id}
                              onToggleExpand={() =>
                                setExpandedFieldId(
                                  expandedFieldId === field.id ? null : field.id
                                )
                              }
                            />
                          ))}
                        </div>
                      </SortableContext>
                    </DndContext>
                  )}
                </CardContent>
              </Card>
            </div>
          </TabsContent>

          <TabsContent value="settings" className="mt-6">
            <div className="max-w-2xl">
              {sequencesLoading ? (
                <div className="space-y-4">
                  <Skeleton className="h-48" />
                  <Skeleton className="h-48" />
                </div>
              ) : (
                <FormSettings
                  settings={settings}
                  onSettingsChange={setSettings}
                  sequences={sequences || []}
                />
              )}
            </div>
          </TabsContent>

          <TabsContent value="preview" className="mt-6">
            <Card>
              <CardHeader>
                <CardTitle className="text-base">Form Preview</CardTitle>
                <p className="text-sm text-muted-foreground">
                  Preview how your form will appear - {formTypes.find((t) => t.value === formType)?.label}
                </p>
              </CardHeader>
              <CardContent>
                <div className="max-w-xl mx-auto">
                  <FormPreview
                    fields={fields}
                    formType={formType}
                    settings={settings}
                  />
                </div>
              </CardContent>
            </Card>
          </TabsContent>
        </motion.div>
      </Tabs>
    </div>
  );
}
