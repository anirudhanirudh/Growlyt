'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import * as z from 'zod';
import {
  FileText,
  Home,
  Info,
  Phone,
  Briefcase,
  DollarSign,
  Users,
  BookOpen,
  Loader2,
  Check,
} from 'lucide-react';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Checkbox } from '@/components/ui/checkbox';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { cn } from '@/lib/utils';

const pageTypes = [
  { key: 'HOME', label: 'Home', icon: Home, description: 'Main landing page' },
  { key: 'ABOUT', label: 'About', icon: Info, description: 'About your company' },
  { key: 'CONTACT', label: 'Contact', icon: Phone, description: 'Contact information' },
  { key: 'SERVICES', label: 'Services', icon: Briefcase, description: 'Services offered' },
  { key: 'PRICING', label: 'Pricing', icon: DollarSign, description: 'Pricing plans' },
  { key: 'TEAM', label: 'Team', icon: Users, description: 'Team members' },
  { key: 'BLOG', label: 'Blog', icon: BookOpen, description: 'Blog listing' },
  { key: 'CUSTOM', label: 'Custom', icon: FileText, description: 'Custom page' },
];

const createPageSchema = z.object({
  title: z.string().min(1, 'Title is required').max(100, 'Title is too long'),
  slug: z.string().min(1, 'Slug is required').max(100, 'Slug is too long')
    .regex(/^[a-z0-9]+(?:-[a-z0-9]+)*$/, 'Slug must be lowercase with hyphens only'),
  pageType: z.string().min(1, 'Page type is required'),
  description: z.string().max(500, 'Description is too long').optional(),
  isInNavigation: z.boolean().default(true),
  navigationLabel: z.string().max(50, 'Navigation label is too long').optional(),
  metaTitle: z.string().max(70, 'Meta title should be under 70 characters').optional(),
  metaDescription: z.string().max(160, 'Meta description should be under 160 characters').optional(),
});

type CreatePageForm = z.infer<typeof createPageSchema>;

interface CreatePageModalProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onSubmit: (data: CreatePageForm) => Promise<void>;
  isSubmitting?: boolean;
}

export function CreatePageModal({
  open,
  onOpenChange,
  onSubmit,
  isSubmitting = false,
}: CreatePageModalProps) {
  const [selectedType, setSelectedType] = React.useState<string | null>(null);
  const [step, setStep] = React.useState<'type' | 'details'>('type');

  const form = useForm<CreatePageForm>({
    resolver: zodResolver(createPageSchema),
    defaultValues: {
      title: '',
      slug: '',
      pageType: '',
      description: '',
      isInNavigation: true,
      navigationLabel: '',
      metaTitle: '',
      metaDescription: '',
    },
  });

  // Reset form when modal opens
  React.useEffect(() => {
    if (open) {
      form.reset();
      setSelectedType(null);
      setStep('type');
    }
  }, [open, form]);

  // Auto-generate slug from title
  const watchTitle = form.watch('title');
  React.useEffect(() => {
    if (watchTitle && !form.getValues('slug')) {
      const slug = watchTitle
        .toLowerCase()
        .replace(/[^a-z0-9]+/g, '-')
        .replace(/^-+|-+$/g, '');
      form.setValue('slug', slug);
    }
  }, [watchTitle, form]);

  const handleSelectType = (typeKey: string) => {
    setSelectedType(typeKey);
    form.setValue('pageType', typeKey);

    // Pre-fill title for common page types
    const type = pageTypes.find((t) => t.key === typeKey);
    if (type && typeKey !== 'CUSTOM') {
      form.setValue('title', type.label);
    }

    setStep('details');
  };

  const handleBack = () => {
    setStep('type');
  };

  const handleSubmit = form.handleSubmit(async (data) => {
    await onSubmit(data);
  });

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-w-2xl">
        {step === 'type' ? (
          <motion.div
            key="type"
            initial={{ opacity: 0, x: -20 }}
            animate={{ opacity: 1, x: 0 }}
            exit={{ opacity: 0, x: 20 }}
            transition={{ duration: 0.2 }}
          >
            <DialogHeader className="mb-6">
              <DialogTitle className="text-xl">Create New Page</DialogTitle>
              <DialogDescription>
                Select the type of page you want to create
              </DialogDescription>
            </DialogHeader>

            <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
              {pageTypes.map((type) => {
                const Icon = type.icon;
                const isSelected = selectedType === type.key;

                return (
                  <button
                    key={type.key}
                    onClick={() => handleSelectType(type.key)}
                    className={cn(
                      'flex flex-col items-center p-4 rounded-lg border-2 transition-all',
                      'hover:border-primary/50 hover:bg-accent',
                      isSelected && 'border-primary bg-accent'
                    )}
                  >
                    <div className={cn(
                      'h-10 w-10 rounded-lg flex items-center justify-center mb-2',
                      'bg-muted'
                    )}>
                      <Icon className="h-5 w-5 text-muted-foreground" />
                    </div>
                    <span className="font-medium text-sm">{type.label}</span>
                    <span className="text-xs text-muted-foreground text-center mt-1">
                      {type.description}
                    </span>
                  </button>
                );
              })}
            </div>
          </motion.div>
        ) : (
          <motion.div
            key="details"
            initial={{ opacity: 0, x: 20 }}
            animate={{ opacity: 1, x: 0 }}
            exit={{ opacity: 0, x: -20 }}
            transition={{ duration: 0.2 }}
          >
            <DialogHeader className="mb-6">
              <DialogTitle className="text-xl flex items-center gap-2">
                {(() => {
                  const type = pageTypes.find((t) => t.key === selectedType);
                  if (type) {
                    const Icon = type.icon;
                    return (
                      <>
                        <Icon className="h-5 w-5" />
                        Create {type.label} Page
                      </>
                    );
                  }
                  return 'Create Page';
                })()}
              </DialogTitle>
              <DialogDescription>
                Enter the details for your new page
              </DialogDescription>
            </DialogHeader>

            <form onSubmit={handleSubmit} className="space-y-6">
              {/* Basic Info */}
              <div className="space-y-4">
                <div className="grid gap-4 md:grid-cols-2">
                  <div className="space-y-2">
                    <Label htmlFor="title">Page Title *</Label>
                    <Input
                      id="title"
                      placeholder="e.g., About Us"
                      {...form.register('title')}
                    />
                    {form.formState.errors.title && (
                      <p className="text-sm text-destructive">
                        {form.formState.errors.title.message}
                      </p>
                    )}
                  </div>

                  <div className="space-y-2">
                    <Label htmlFor="slug">URL Slug *</Label>
                    <div className="flex items-center gap-2">
                      <span className="text-sm text-muted-foreground">/</span>
                      <Input
                        id="slug"
                        placeholder="about-us"
                        {...form.register('slug')}
                      />
                    </div>
                    {form.formState.errors.slug && (
                      <p className="text-sm text-destructive">
                        {form.formState.errors.slug.message}
                      </p>
                    )}
                  </div>
                </div>

                <div className="space-y-2">
                  <Label htmlFor="description">Description (Optional)</Label>
                  <Textarea
                    id="description"
                    placeholder="Brief description of the page content..."
                    rows={2}
                    {...form.register('description')}
                  />
                </div>
              </div>

              {/* Navigation Options */}
              <div className="space-y-4 pt-4 border-t">
                <h3 className="text-sm font-semibold">Navigation</h3>

                <div className="flex items-center space-x-3">
                  <Checkbox
                    id="isInNavigation"
                    checked={form.watch('isInNavigation')}
                    onCheckedChange={(checked) =>
                      form.setValue('isInNavigation', checked as boolean)
                    }
                  />
                  <Label htmlFor="isInNavigation" className="cursor-pointer">
                    Show in website navigation
                  </Label>
                </div>

                {form.watch('isInNavigation') && (
                  <div className="space-y-2 ml-7">
                    <Label htmlFor="navigationLabel">Navigation Label (Optional)</Label>
                    <Input
                      id="navigationLabel"
                      placeholder="Leave empty to use page title"
                      {...form.register('navigationLabel')}
                    />
                    <p className="text-xs text-muted-foreground">
                      Custom label to display in the navigation menu
                    </p>
                  </div>
                )}
              </div>

              {/* SEO Options */}
              <div className="space-y-4 pt-4 border-t">
                <h3 className="text-sm font-semibold">SEO Settings (Optional)</h3>

                <div className="space-y-2">
                  <Label htmlFor="metaTitle">Meta Title</Label>
                  <Input
                    id="metaTitle"
                    placeholder="Leave empty to use page title"
                    {...form.register('metaTitle')}
                  />
                  <p className="text-xs text-muted-foreground">
                    {form.watch('metaTitle')?.length || 0}/70 characters
                  </p>
                </div>

                <div className="space-y-2">
                  <Label htmlFor="metaDescription">Meta Description</Label>
                  <Textarea
                    id="metaDescription"
                    placeholder="Brief description for search engines..."
                    rows={2}
                    {...form.register('metaDescription')}
                  />
                  <p className="text-xs text-muted-foreground">
                    {form.watch('metaDescription')?.length || 0}/160 characters
                  </p>
                </div>
              </div>

              {/* Actions */}
              <div className="flex justify-between pt-4">
                <Button type="button" variant="outline" onClick={handleBack}>
                  Back
                </Button>
                <Button type="submit" disabled={isSubmitting}>
                  {isSubmitting ? (
                    <>
                      <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                      Creating...
                    </>
                  ) : (
                    <>
                      <Check className="h-4 w-4 mr-2" />
                      Create Page
                    </>
                  )}
                </Button>
              </div>
            </form>
          </motion.div>
        )}
      </DialogContent>
    </Dialog>
  );
}
