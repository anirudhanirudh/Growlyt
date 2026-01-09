'use client';

import * as React from 'react';
import { useForm, useFieldArray } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { motion, AnimatePresence, Reorder } from 'framer-motion';
import {
  Plus,
  Trash2,
  GripVertical,
  Eye,
  Code,
  Copy,
  Check,
  Settings,
  Palette,
  Mail,
  Phone,
  Type,
  Hash,
  List,
  CheckSquare,
  AlignLeft,
  ChevronDown,
  Save,
  X,
  ExternalLink,
} from 'lucide-react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Switch } from '@/components/ui/switch';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Badge } from '@/components/ui/badge';
import { Separator } from '@/components/ui/separator';
import { Skeleton } from '@/components/ui/skeleton';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import {
  useCreateEmbedForm,
  useUpdateEmbedForm,
  useEmbedForm,
  useEmbedCode,
} from '@/lib/hooks/useUnifiedSites';
import type {
  EmbedForm,
  EmbedFormField,
  EmbedFormStyling,
  EmbedFormSettings,
} from '@/types/unified-sites';
import { cn } from '@/lib/utils';
import { toast } from 'sonner';

// Form field types
const fieldTypes = [
  { value: 'text', label: 'Text', icon: Type },
  { value: 'email', label: 'Email', icon: Mail },
  { value: 'phone', label: 'Phone', icon: Phone },
  { value: 'number', label: 'Number', icon: Hash },
  { value: 'textarea', label: 'Long Text', icon: AlignLeft },
  { value: 'select', label: 'Dropdown', icon: List },
  { value: 'checkbox', label: 'Checkbox', icon: CheckSquare },
  { value: 'radio', label: 'Radio', icon: List },
] as const;

// Validation schema
const embedFormSchema = z.object({
  name: z.string().min(1, 'Form name is required').max(100),
  formType: z.enum(['LEAD_CAPTURE', 'NEWSLETTER', 'CONTACT', 'SURVEY']),
  fields: z
    .array(
      z.object({
        name: z.string().min(1, 'Field name is required'),
        type: z.enum(['text', 'email', 'phone', 'number', 'textarea', 'select', 'checkbox', 'radio']),
        label: z.string().min(1, 'Label is required'),
        required: z.boolean(),
        placeholder: z.string().optional(),
        options: z.array(z.string()).optional(),
      })
    )
    .min(1, 'At least one field is required'),
  styling: z.object({
    theme: z.enum(['light', 'dark', 'auto']),
    primaryColor: z.string(),
    borderRadius: z.string().optional(),
    fontFamily: z.string().optional(),
    backgroundColor: z.string().optional(),
    textColor: z.string().optional(),
  }),
  settings: z.object({
    submitButtonText: z.string().min(1),
    successMessage: z.string().min(1),
    redirectUrl: z.string().optional(),
    honeypot: z.boolean(),
    recaptcha: z.boolean(),
    doubleOptIn: z.boolean().optional(),
  }),
  allowedDomains: z.array(z.string()).optional(),
  webhookUrl: z.string().optional(),
  emailNotification: z.boolean(),
  notificationEmails: z.array(z.string()).optional(),
});

type FormData = z.infer<typeof embedFormSchema>;

interface EmbedFormBuilderProps {
  formId?: string;
  externalSiteId?: string;
  onSave?: (form: EmbedForm) => void;
  onCancel?: () => void;
}

export function EmbedFormBuilder({
  formId,
  externalSiteId,
  onSave,
  onCancel,
}: EmbedFormBuilderProps) {
  const [activeTab, setActiveTab] = React.useState('fields');
  const [showEmbedCode, setShowEmbedCode] = React.useState(false);
  const [copied, setCopied] = React.useState<string | null>(null);

  // Load existing form if editing
  const { data: existingForm, isLoading: isLoadingForm } = useEmbedForm(formId);
  const { data: embedCode, isLoading: isLoadingCode } = useEmbedCode(formId);

  // Mutations
  const createMutation = useCreateEmbedForm();
  const updateMutation = useUpdateEmbedForm(formId || '');

  // Form setup
  const form = useForm<FormData>({
    resolver: zodResolver(embedFormSchema),
    defaultValues: {
      name: '',
      formType: 'LEAD_CAPTURE',
      fields: [
        { name: 'email', type: 'email', label: 'Email', required: true, placeholder: 'your@email.com' },
        { name: 'name', type: 'text', label: 'Name', required: false, placeholder: 'Your name' },
      ],
      styling: {
        theme: 'light',
        primaryColor: '#6366f1',
        borderRadius: '8px',
        fontFamily: 'Inter, sans-serif',
        backgroundColor: '#ffffff',
        textColor: '#1f2937',
      },
      settings: {
        submitButtonText: 'Submit',
        successMessage: 'Thank you! We\'ll be in touch soon.',
        honeypot: true,
        recaptcha: false,
        doubleOptIn: false,
      },
      emailNotification: true,
      notificationEmails: [],
      allowedDomains: [],
    },
  });

  const { fields, append, remove, move } = useFieldArray({
    control: form.control,
    name: 'fields',
  });

  // Populate form when editing
  React.useEffect(() => {
    if (existingForm) {
      form.reset({
        name: existingForm.name,
        formType: existingForm.formType,
        fields: existingForm.fields,
        styling: existingForm.styling,
        settings: existingForm.settings,
        allowedDomains: existingForm.allowedDomains || [],
        webhookUrl: existingForm.webhookUrl || '',
        emailNotification: existingForm.emailNotification,
        notificationEmails: existingForm.notificationEmails || [],
      });
    }
  }, [existingForm, form]);

  // Handle save
  const handleSave = async (data: FormData) => {
    try {
      const payload = {
        ...data,
        externalSiteId,
      };

      let result: EmbedForm;
      if (formId) {
        result = await updateMutation.mutateAsync(payload);
        toast.success('Form updated successfully');
      } else {
        result = await createMutation.mutateAsync(payload);
        toast.success('Form created successfully');
      }

      onSave?.(result);
    } catch (error) {
      toast.error('Failed to save form');
    }
  };

  // Add new field
  const addField = (type: EmbedFormField['type']) => {
    const newField: EmbedFormField = {
      name: `field_${Date.now()}`,
      type,
      label: fieldTypes.find((f) => f.value === type)?.label || 'New Field',
      required: false,
      placeholder: '',
      options: type === 'select' || type === 'radio' ? ['Option 1', 'Option 2'] : undefined,
    };
    append(newField);
  };

  // Copy to clipboard
  const copyToClipboard = (text: string, key: string) => {
    navigator.clipboard.writeText(text);
    setCopied(key);
    setTimeout(() => setCopied(null), 2000);
  };

  if (isLoadingForm && formId) {
    return (
      <div className="space-y-4 p-6">
        <Skeleton className="h-8 w-48" />
        <Skeleton className="h-96 w-full" />
      </div>
    );
  }

  return (
    <div className="flex flex-col lg:flex-row gap-6 h-full">
      {/* Form Builder Panel */}
      <div className="flex-1 space-y-4">
        {/* Header */}
        <div className="flex items-center justify-between">
          <div>
            <Input
              placeholder="Form Name"
              className="text-lg font-semibold border-none px-0 h-auto focus-visible:ring-0"
              {...form.register('name')}
            />
            {form.formState.errors.name && (
              <p className="text-sm text-destructive mt-1">
                {form.formState.errors.name.message}
              </p>
            )}
          </div>
          <div className="flex items-center gap-2">
            {formId && (
              <Button
                variant="outline"
                size="sm"
                onClick={() => setShowEmbedCode(true)}
              >
                <Code className="h-4 w-4 mr-2" />
                Embed Code
              </Button>
            )}
            {onCancel && (
              <Button variant="outline" size="sm" onClick={onCancel}>
                Cancel
              </Button>
            )}
            <Button
              size="sm"
              onClick={form.handleSubmit(handleSave)}
              disabled={createMutation.isPending || updateMutation.isPending}
            >
              <Save className="h-4 w-4 mr-2" />
              {formId ? 'Update' : 'Create'} Form
            </Button>
          </div>
        </div>

        {/* Form Type Select */}
        <div className="flex items-center gap-4">
          <Label>Form Type:</Label>
          <Select
            value={form.watch('formType')}
            onValueChange={(value) =>
              form.setValue('formType', value as FormData['formType'])
            }
          >
            <SelectTrigger className="w-48">
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="LEAD_CAPTURE">Lead Capture</SelectItem>
              <SelectItem value="NEWSLETTER">Newsletter</SelectItem>
              <SelectItem value="CONTACT">Contact</SelectItem>
              <SelectItem value="SURVEY">Survey</SelectItem>
            </SelectContent>
          </Select>
        </div>

        {/* Tabs */}
        <Tabs value={activeTab} onValueChange={setActiveTab}>
          <TabsList>
            <TabsTrigger value="fields" className="gap-2">
              <Type className="h-4 w-4" />
              Fields
            </TabsTrigger>
            <TabsTrigger value="styling" className="gap-2">
              <Palette className="h-4 w-4" />
              Styling
            </TabsTrigger>
            <TabsTrigger value="settings" className="gap-2">
              <Settings className="h-4 w-4" />
              Settings
            </TabsTrigger>
          </TabsList>

          {/* Fields Tab */}
          <TabsContent value="fields" className="space-y-4">
            {/* Field List */}
            <Card>
              <CardHeader className="pb-3">
                <CardTitle className="text-base">Form Fields</CardTitle>
              </CardHeader>
              <CardContent className="space-y-3">
                <AnimatePresence>
                  {fields.map((field, index) => (
                    <motion.div
                      key={field.id}
                      initial={{ opacity: 0, height: 0 }}
                      animate={{ opacity: 1, height: 'auto' }}
                      exit={{ opacity: 0, height: 0 }}
                      className="flex items-start gap-3 p-3 rounded-lg border bg-muted/30"
                    >
                      <div className="cursor-move text-muted-foreground hover:text-foreground">
                        <GripVertical className="h-5 w-5" />
                      </div>
                      <div className="flex-1 grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
                        <div>
                          <Label className="text-xs">Label</Label>
                          <Input
                            className="h-8 mt-1"
                            {...form.register(`fields.${index}.label`)}
                          />
                        </div>
                        <div>
                          <Label className="text-xs">Type</Label>
                          <Select
                            value={form.watch(`fields.${index}.type`)}
                            onValueChange={(value) =>
                              form.setValue(
                                `fields.${index}.type`,
                                value as EmbedFormField['type']
                              )
                            }
                          >
                            <SelectTrigger className="h-8 mt-1">
                              <SelectValue />
                            </SelectTrigger>
                            <SelectContent>
                              {fieldTypes.map((type) => (
                                <SelectItem key={type.value} value={type.value}>
                                  {type.label}
                                </SelectItem>
                              ))}
                            </SelectContent>
                          </Select>
                        </div>
                        <div>
                          <Label className="text-xs">Placeholder</Label>
                          <Input
                            className="h-8 mt-1"
                            {...form.register(`fields.${index}.placeholder`)}
                          />
                        </div>
                        <div className="flex items-end gap-2">
                          <div className="flex items-center gap-2">
                            <Switch
                              id={`required-${index}`}
                              checked={form.watch(`fields.${index}.required`)}
                              onCheckedChange={(checked) =>
                                form.setValue(`fields.${index}.required`, checked)
                              }
                            />
                            <Label htmlFor={`required-${index}`} className="text-xs">
                              Required
                            </Label>
                          </div>
                        </div>
                      </div>
                      <Button
                        variant="ghost"
                        size="icon"
                        className="h-8 w-8 text-muted-foreground hover:text-destructive"
                        onClick={() => remove(index)}
                      >
                        <Trash2 className="h-4 w-4" />
                      </Button>
                    </motion.div>
                  ))}
                </AnimatePresence>

                {/* Add Field Buttons */}
                <div className="flex flex-wrap gap-2 pt-2">
                  {fieldTypes.map((type) => {
                    const Icon = type.icon;
                    return (
                      <Button
                        key={type.value}
                        variant="outline"
                        size="sm"
                        onClick={() => addField(type.value)}
                        className="gap-1.5"
                      >
                        <Icon className="h-3.5 w-3.5" />
                        {type.label}
                      </Button>
                    );
                  })}
                </div>
              </CardContent>
            </Card>
          </TabsContent>

          {/* Styling Tab */}
          <TabsContent value="styling" className="space-y-4">
            <Card>
              <CardHeader className="pb-3">
                <CardTitle className="text-base">Form Appearance</CardTitle>
              </CardHeader>
              <CardContent className="space-y-4">
                <div className="grid gap-4 sm:grid-cols-2">
                  <div>
                    <Label>Theme</Label>
                    <Select
                      value={form.watch('styling.theme')}
                      onValueChange={(value) =>
                        form.setValue('styling.theme', value as 'light' | 'dark' | 'auto')
                      }
                    >
                      <SelectTrigger className="mt-1">
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="light">Light</SelectItem>
                        <SelectItem value="dark">Dark</SelectItem>
                        <SelectItem value="auto">Auto (Match Site)</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                  <div>
                    <Label>Primary Color</Label>
                    <div className="flex gap-2 mt-1">
                      <Input
                        type="color"
                        className="w-12 h-10 p-1 cursor-pointer"
                        {...form.register('styling.primaryColor')}
                      />
                      <Input {...form.register('styling.primaryColor')} />
                    </div>
                  </div>
                  <div>
                    <Label>Border Radius</Label>
                    <Select
                      value={form.watch('styling.borderRadius') || '8px'}
                      onValueChange={(value) =>
                        form.setValue('styling.borderRadius', value)
                      }
                    >
                      <SelectTrigger className="mt-1">
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="0px">None</SelectItem>
                        <SelectItem value="4px">Small</SelectItem>
                        <SelectItem value="8px">Medium</SelectItem>
                        <SelectItem value="12px">Large</SelectItem>
                        <SelectItem value="16px">Extra Large</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                  <div>
                    <Label>Background Color</Label>
                    <div className="flex gap-2 mt-1">
                      <Input
                        type="color"
                        className="w-12 h-10 p-1 cursor-pointer"
                        value={form.watch('styling.backgroundColor') || '#ffffff'}
                        onChange={(e) =>
                          form.setValue('styling.backgroundColor', e.target.value)
                        }
                      />
                      <Input {...form.register('styling.backgroundColor')} />
                    </div>
                  </div>
                </div>
              </CardContent>
            </Card>
          </TabsContent>

          {/* Settings Tab */}
          <TabsContent value="settings" className="space-y-4">
            <Card>
              <CardHeader className="pb-3">
                <CardTitle className="text-base">Form Settings</CardTitle>
              </CardHeader>
              <CardContent className="space-y-4">
                <div className="grid gap-4 sm:grid-cols-2">
                  <div>
                    <Label>Submit Button Text</Label>
                    <Input
                      className="mt-1"
                      {...form.register('settings.submitButtonText')}
                    />
                  </div>
                  <div>
                    <Label>Success Message</Label>
                    <Input
                      className="mt-1"
                      {...form.register('settings.successMessage')}
                    />
                  </div>
                  <div className="sm:col-span-2">
                    <Label>Redirect URL (optional)</Label>
                    <Input
                      className="mt-1"
                      placeholder="https://yoursite.com/thank-you"
                      {...form.register('settings.redirectUrl')}
                    />
                  </div>
                </div>

                <Separator />

                <div className="space-y-3">
                  <h4 className="text-sm font-medium">Security</h4>
                  <div className="flex items-center justify-between">
                    <div>
                      <Label>Honeypot Field</Label>
                      <p className="text-xs text-muted-foreground">
                        Add hidden field to catch spam bots
                      </p>
                    </div>
                    <Switch
                      checked={form.watch('settings.honeypot')}
                      onCheckedChange={(checked) =>
                        form.setValue('settings.honeypot', checked)
                      }
                    />
                  </div>
                  <div className="flex items-center justify-between">
                    <div>
                      <Label>reCAPTCHA</Label>
                      <p className="text-xs text-muted-foreground">
                        Show reCAPTCHA challenge
                      </p>
                    </div>
                    <Switch
                      checked={form.watch('settings.recaptcha')}
                      onCheckedChange={(checked) =>
                        form.setValue('settings.recaptcha', checked)
                      }
                    />
                  </div>
                </div>

                <Separator />

                <div className="space-y-3">
                  <h4 className="text-sm font-medium">Notifications</h4>
                  <div className="flex items-center justify-between">
                    <div>
                      <Label>Email Notifications</Label>
                      <p className="text-xs text-muted-foreground">
                        Receive email when form is submitted
                      </p>
                    </div>
                    <Switch
                      checked={form.watch('emailNotification')}
                      onCheckedChange={(checked) =>
                        form.setValue('emailNotification', checked)
                      }
                    />
                  </div>
                </div>
              </CardContent>
            </Card>
          </TabsContent>
        </Tabs>
      </div>

      {/* Preview Panel */}
      <div className="lg:w-96 lg:sticky lg:top-4 lg:self-start">
        <Card>
          <CardHeader className="pb-3">
            <CardTitle className="text-base flex items-center gap-2">
              <Eye className="h-4 w-4" />
              Preview
            </CardTitle>
          </CardHeader>
          <CardContent>
            <FormPreview
              fields={form.watch('fields')}
              styling={form.watch('styling')}
              settings={form.watch('settings')}
            />
          </CardContent>
        </Card>
      </div>

      {/* Embed Code Dialog */}
      {formId && (
        <Dialog open={showEmbedCode} onOpenChange={setShowEmbedCode}>
          <DialogContent className="max-w-2xl">
            <DialogHeader>
              <DialogTitle>Embed Code</DialogTitle>
              <DialogDescription>
                Copy this code to embed the form on your website.
              </DialogDescription>
            </DialogHeader>
            <div className="space-y-4">
              {isLoadingCode ? (
                <Skeleton className="h-32 w-full" />
              ) : embedCode ? (
                <>
                  {/* HTML Embed */}
                  <div className="space-y-2">
                    <Label>HTML Embed</Label>
                    <div className="relative">
                      <pre className="p-4 rounded-lg bg-muted text-xs overflow-x-auto">
                        {embedCode.embedCode.combined}
                      </pre>
                      <Button
                        size="sm"
                        variant="secondary"
                        className="absolute top-2 right-2"
                        onClick={() =>
                          copyToClipboard(embedCode.embedCode.combined, 'html')
                        }
                      >
                        {copied === 'html' ? (
                          <Check className="h-4 w-4" />
                        ) : (
                          <Copy className="h-4 w-4" />
                        )}
                      </Button>
                    </div>
                  </div>

                  {/* iframe Embed */}
                  <div className="space-y-2">
                    <Label>iframe Embed (Alternative)</Label>
                    <div className="relative">
                      <pre className="p-4 rounded-lg bg-muted text-xs overflow-x-auto">
                        {embedCode.iframeEmbed.html}
                      </pre>
                      <Button
                        size="sm"
                        variant="secondary"
                        className="absolute top-2 right-2"
                        onClick={() =>
                          copyToClipboard(embedCode.iframeEmbed.html, 'iframe')
                        }
                      >
                        {copied === 'iframe' ? (
                          <Check className="h-4 w-4" />
                        ) : (
                          <Copy className="h-4 w-4" />
                        )}
                      </Button>
                    </div>
                  </div>
                </>
              ) : (
                <p className="text-sm text-muted-foreground">
                  Unable to load embed code.
                </p>
              )}
            </div>
            <DialogFooter>
              <Button onClick={() => setShowEmbedCode(false)}>Close</Button>
            </DialogFooter>
          </DialogContent>
        </Dialog>
      )}
    </div>
  );
}

/**
 * Form Preview Component
 */
function FormPreview({
  fields,
  styling,
  settings,
}: {
  fields: EmbedFormField[];
  styling: EmbedFormStyling;
  settings: EmbedFormSettings;
}) {
  return (
    <div
      className="p-4 rounded-lg transition-colors"
      style={{
        backgroundColor: styling.backgroundColor || '#ffffff',
        color: styling.textColor || '#1f2937',
        borderRadius: styling.borderRadius || '8px',
        fontFamily: styling.fontFamily,
      }}
    >
      <form className="space-y-4" onSubmit={(e) => e.preventDefault()}>
        {fields.map((field, index) => (
          <div key={index}>
            <label className="block text-sm font-medium mb-1">
              {field.label}
              {field.required && <span className="text-red-500 ml-1">*</span>}
            </label>
            {field.type === 'textarea' ? (
              <textarea
                placeholder={field.placeholder}
                className="w-full p-2 border rounded-md text-sm"
                style={{ borderRadius: styling.borderRadius }}
                rows={3}
              />
            ) : field.type === 'select' ? (
              <select
                className="w-full p-2 border rounded-md text-sm"
                style={{ borderRadius: styling.borderRadius }}
              >
                <option value="">{field.placeholder || 'Select...'}</option>
                {field.options?.map((opt, i) => (
                  <option key={i} value={opt}>
                    {opt}
                  </option>
                ))}
              </select>
            ) : field.type === 'checkbox' ? (
              <div className="flex items-center gap-2">
                <input type="checkbox" className="rounded" />
                <span className="text-sm">{field.placeholder || 'Yes'}</span>
              </div>
            ) : field.type === 'radio' ? (
              <div className="space-y-1">
                {field.options?.map((opt, i) => (
                  <div key={i} className="flex items-center gap-2">
                    <input type="radio" name={field.name} />
                    <span className="text-sm">{opt}</span>
                  </div>
                ))}
              </div>
            ) : (
              <input
                type={field.type}
                placeholder={field.placeholder}
                className="w-full p-2 border rounded-md text-sm"
                style={{ borderRadius: styling.borderRadius }}
              />
            )}
          </div>
        ))}
        <button
          type="submit"
          className="w-full py-2 px-4 text-white font-medium rounded-md transition-colors hover:opacity-90"
          style={{
            backgroundColor: styling.primaryColor,
            borderRadius: styling.borderRadius,
          }}
        >
          {settings.submitButtonText}
        </button>
      </form>
    </div>
  );
}

export default EmbedFormBuilder;
