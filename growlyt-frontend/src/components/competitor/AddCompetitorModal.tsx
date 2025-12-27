'use client';

import { useState, useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { motion } from 'framer-motion';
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
import { Switch } from '@/components/ui/switch';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Avatar, AvatarFallback, AvatarImage } from '@/components/ui/avatar';
import { Badge } from '@/components/ui/badge';
import { Alert, AlertDescription } from '@/components/ui/alert';
import { Loader2, Globe, Building2, AlertTriangle, Star, CheckCircle } from 'lucide-react';
import { useCreateCompetitor, useUpdateCompetitor } from '@/hooks/useCompetitor';
import type { Competitor, CompetitorRequest, CompetitorLimits, CompanySizeEstimate } from '@/types/competitor';

// ============================================
// Schema
// ============================================

const competitorSchema = z.object({
  domain: z
    .string()
    .min(1, 'Domain is required')
    .transform((val) => val.replace(/^https?:\/\//, '').replace(/\/$/, '').toLowerCase())
    .refine((val) => /^[a-z0-9]+([\-\.]{1}[a-z0-9]+)*\.[a-z]{2,}$/.test(val), {
      message: 'Please enter a valid domain (e.g., example.com)',
    }),
  name: z.string().optional(),
  description: z.string().max(500, 'Description too long').optional(),
  industry: z.string().optional(),
  estimatedSize: z.enum(['STARTUP', 'SMALL', 'MEDIUM', 'LARGE', 'ENTERPRISE']).optional(),
  isPrimary: z.boolean().optional(),
});

type CompetitorFormData = z.infer<typeof competitorSchema>;

// ============================================
// Props
// ============================================

interface AddCompetitorModalProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  canAdd: boolean;
  limits?: CompetitorLimits;
  editingCompetitor?: Competitor;
}

// ============================================
// Component
// ============================================

export function AddCompetitorModal({
  open,
  onOpenChange,
  canAdd,
  limits,
  editingCompetitor,
}: AddCompetitorModalProps) {
  const [previewLogo, setPreviewLogo] = useState<string | null>(null);
  const [step, setStep] = useState<'form' | 'preview'>('form');

  const createCompetitor = useCreateCompetitor();
  const updateCompetitor = useUpdateCompetitor();

  const isEditing = !!editingCompetitor;
  const isLoading = createCompetitor.isPending || updateCompetitor.isPending;

  const {
    register,
    handleSubmit,
    watch,
    setValue,
    reset,
    formState: { errors, isValid },
  } = useForm<CompetitorFormData>({
    resolver: zodResolver(competitorSchema),
    mode: 'onChange',
    defaultValues: {
      domain: editingCompetitor?.domain || '',
      name: editingCompetitor?.name || '',
      description: editingCompetitor?.description || '',
      industry: editingCompetitor?.industry || '',
      estimatedSize: editingCompetitor?.estimatedSize,
      isPrimary: editingCompetitor?.isPrimary || false,
    },
  });

  const watchedDomain = watch('domain');
  const watchedName = watch('name');
  const watchedIsPrimary = watch('isPrimary');

  // Update logo preview when domain changes
  useEffect(() => {
    if (watchedDomain && watchedDomain.includes('.')) {
      const cleanDomain = watchedDomain.replace(/^https?:\/\//, '').replace(/\/$/, '');
      setPreviewLogo(`https://logo.clearbit.com/${cleanDomain}`);
    } else {
      setPreviewLogo(null);
    }
  }, [watchedDomain]);

  // Reset form when modal closes
  useEffect(() => {
    if (!open) {
      reset();
      setStep('form');
      setPreviewLogo(null);
    }
  }, [open, reset]);

  // Update form when editing competitor changes
  useEffect(() => {
    if (editingCompetitor) {
      reset({
        domain: editingCompetitor.domain,
        name: editingCompetitor.name,
        description: editingCompetitor.description || '',
        industry: editingCompetitor.industry || '',
        estimatedSize: editingCompetitor.estimatedSize,
        isPrimary: editingCompetitor.isPrimary,
      });
      if (editingCompetitor.logoUrl) {
        setPreviewLogo(editingCompetitor.logoUrl);
      }
    }
  }, [editingCompetitor, reset]);

  const onSubmit = async (data: CompetitorFormData) => {
    const request: CompetitorRequest = {
      domain: data.domain,
      name: data.name || undefined,
      description: data.description || undefined,
      industry: data.industry || undefined,
      estimatedSize: data.estimatedSize as CompanySizeEstimate | undefined,
      isPrimary: data.isPrimary,
    };

    try {
      if (isEditing && editingCompetitor) {
        await updateCompetitor.mutateAsync({
          competitorId: editingCompetitor.id,
          data: request,
        });
      } else {
        await createCompetitor.mutateAsync(request);
      }
      onOpenChange(false);
    } catch {
      // Error is handled by the mutation
    }
  };

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[500px]">
        <DialogHeader>
          <DialogTitle>
            {isEditing ? 'Edit Competitor' : 'Add Competitor'}
          </DialogTitle>
          <DialogDescription>
            {isEditing
              ? 'Update competitor information'
              : 'Add a new competitor to track their SEO performance'}
          </DialogDescription>
        </DialogHeader>

        {!canAdd && !isEditing && (
          <Alert variant="destructive" className="mb-4">
            <AlertTriangle className="h-4 w-4" />
            <AlertDescription>
              You&apos;ve reached your competitor limit ({limits?.limit}).{' '}
              <a href="/settings/billing" className="underline font-medium">
                Upgrade your plan
              </a>{' '}
              to add more.
            </AlertDescription>
          </Alert>
        )}

        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
          {/* Domain Input with Logo Preview */}
          <div className="space-y-2">
            <Label htmlFor="domain">
              Competitor Website <span className="text-destructive">*</span>
            </Label>
            <div className="flex gap-3">
              <div className="relative flex-1">
                <Globe className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
                <Input
                  id="domain"
                  placeholder="competitor.com"
                  className="pl-9"
                  {...register('domain')}
                  disabled={isEditing}
                />
              </div>
              <Avatar className="h-10 w-10 border">
                <AvatarImage
                  src={previewLogo || undefined}
                  alt="Logo preview"
                  onError={() => setPreviewLogo(null)}
                />
                <AvatarFallback className="text-xs">
                  {watchedDomain?.charAt(0)?.toUpperCase() || '?'}
                </AvatarFallback>
              </Avatar>
            </div>
            {errors.domain && (
              <p className="text-sm text-destructive">{errors.domain.message}</p>
            )}
          </div>

          {/* Company Name */}
          <div className="space-y-2">
            <Label htmlFor="name">Company Name</Label>
            <div className="relative">
              <Building2 className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
              <Input
                id="name"
                placeholder="Auto-detected from domain"
                className="pl-9"
                {...register('name')}
              />
            </div>
          </div>

          {/* Industry & Size Row */}
          <div className="grid grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="industry">Industry</Label>
              <Input
                id="industry"
                placeholder="e.g., SaaS, E-commerce"
                {...register('industry')}
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="estimatedSize">Company Size</Label>
              <Select
                value={watch('estimatedSize') || ''}
                onValueChange={(value) => setValue('estimatedSize', value as CompanySizeEstimate)}
              >
                <SelectTrigger>
                  <SelectValue placeholder="Select size" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="STARTUP">Startup (1-10)</SelectItem>
                  <SelectItem value="SMALL">Small (11-50)</SelectItem>
                  <SelectItem value="MEDIUM">Medium (51-200)</SelectItem>
                  <SelectItem value="LARGE">Large (201-1000)</SelectItem>
                  <SelectItem value="ENTERPRISE">Enterprise (1000+)</SelectItem>
                </SelectContent>
              </Select>
            </div>
          </div>

          {/* Description */}
          <div className="space-y-2">
            <Label htmlFor="description">Notes</Label>
            <Textarea
              id="description"
              placeholder="Why are you tracking this competitor?"
              className="resize-none"
              rows={2}
              {...register('description')}
            />
            {errors.description && (
              <p className="text-sm text-destructive">{errors.description.message}</p>
            )}
          </div>

          {/* Primary Competitor Toggle */}
          <div className="flex items-center justify-between rounded-lg border p-4">
            <div className="space-y-0.5">
              <Label className="flex items-center gap-2">
                <Star className="h-4 w-4 text-yellow-500" />
                Primary Competitor
              </Label>
              <p className="text-sm text-muted-foreground">
                Set as your main competitor for focused tracking
              </p>
            </div>
            <Switch
              checked={watchedIsPrimary}
              onCheckedChange={(checked) => setValue('isPrimary', checked)}
            />
          </div>

          <DialogFooter className="gap-2 sm:gap-0">
            <Button
              type="button"
              variant="outline"
              onClick={() => onOpenChange(false)}
              disabled={isLoading}
            >
              Cancel
            </Button>
            <Button
              type="submit"
              disabled={!isValid || isLoading || (!canAdd && !isEditing)}
            >
              {isLoading ? (
                <>
                  <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                  {isEditing ? 'Updating...' : 'Adding...'}
                </>
              ) : (
                <>
                  <CheckCircle className="h-4 w-4 mr-2" />
                  {isEditing ? 'Update Competitor' : 'Add Competitor'}
                </>
              )}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}
