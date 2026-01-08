'use client';

import * as React from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Globe,
  Loader2,
  CheckCircle2,
  AlertCircle,
  ExternalLink,
  ArrowRight,
  RefreshCw,
  Shield,
  Plug2,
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
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Badge } from '@/components/ui/badge';
import { HostingTypeBadge } from './HostingTypeBadge';
import {
  useCreateExternalSite,
  useDetectCms,
} from '@/lib/hooks/useUnifiedSites';
import type { PlatformType, CmsDetectionResponse } from '@/types/unified-sites';
import { cn } from '@/lib/utils';
import { toast } from 'sonner';

// Form validation schema
const addExternalSiteSchema = z.object({
  name: z.string().min(1, 'Site name is required').max(100, 'Name too long'),
  siteUrl: z
    .string()
    .min(1, 'URL is required')
    .refine(
      (url) => {
        try {
          new URL(url.startsWith('http') ? url : `https://${url}`);
          return true;
        } catch {
          return false;
        }
      },
      { message: 'Please enter a valid URL' }
    ),
  siteType: z.enum([
    'WORDPRESS',
    'WIX',
    'SHOPIFY',
    'WEBFLOW',
    'SQUARESPACE',
    'GHOST',
    'CUSTOM',
    'HEADLESS',
  ] as const),
});

type FormData = z.infer<typeof addExternalSiteSchema>;

interface AddExternalSiteModalProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onSuccess?: (siteId: string) => void;
}

type Step = 'url' | 'detecting' | 'configure' | 'creating' | 'success';

const platformOptions: { value: PlatformType; label: string; description: string }[] = [
  { value: 'WORDPRESS', label: 'WordPress', description: 'Most popular CMS' },
  { value: 'WIX', label: 'Wix', description: 'Visual website builder' },
  { value: 'SHOPIFY', label: 'Shopify', description: 'E-commerce platform' },
  { value: 'WEBFLOW', label: 'Webflow', description: 'Visual web design' },
  { value: 'SQUARESPACE', label: 'Squarespace', description: 'Website builder' },
  { value: 'GHOST', label: 'Ghost', description: 'Publishing platform' },
  { value: 'HEADLESS', label: 'Headless CMS', description: 'API-first CMS' },
  { value: 'CUSTOM', label: 'Custom / Other', description: 'Other platforms' },
];

export function AddExternalSiteModal({
  open,
  onOpenChange,
  onSuccess,
}: AddExternalSiteModalProps) {
  const [step, setStep] = React.useState<Step>('url');
  const [detectionResult, setDetectionResult] = React.useState<CmsDetectionResponse | null>(null);
  const [createdSiteId, setCreatedSiteId] = React.useState<string | null>(null);

  const createSiteMutation = useCreateExternalSite();

  const form = useForm<FormData>({
    resolver: zodResolver(addExternalSiteSchema),
    defaultValues: {
      name: '',
      siteUrl: '',
      siteType: 'WORDPRESS',
    },
  });

  // Reset state when modal closes
  React.useEffect(() => {
    if (!open) {
      setTimeout(() => {
        setStep('url');
        setDetectionResult(null);
        setCreatedSiteId(null);
        form.reset();
      }, 200);
    }
  }, [open, form]);

  // URL validation and CMS detection
  const handleUrlSubmit = async () => {
    const url = form.getValues('siteUrl');
    if (!url) {
      form.setError('siteUrl', { message: 'URL is required' });
      return;
    }

    // Normalize URL
    const normalizedUrl = url.startsWith('http') ? url : `https://${url}`;

    try {
      new URL(normalizedUrl);
    } catch {
      form.setError('siteUrl', { message: 'Please enter a valid URL' });
      return;
    }

    form.setValue('siteUrl', normalizedUrl);
    setStep('detecting');

    // Simulate CMS detection (in real app, this would call the API)
    setTimeout(() => {
      // Auto-detect platform based on URL
      let detectedType: PlatformType = 'CUSTOM';
      const urlLower = normalizedUrl.toLowerCase();

      if (urlLower.includes('wordpress') || urlLower.includes('wp-')) {
        detectedType = 'WORDPRESS';
      } else if (urlLower.includes('wix')) {
        detectedType = 'WIX';
      } else if (urlLower.includes('shopify') || urlLower.includes('myshopify')) {
        detectedType = 'SHOPIFY';
      } else if (urlLower.includes('webflow')) {
        detectedType = 'WEBFLOW';
      } else if (urlLower.includes('squarespace')) {
        detectedType = 'SQUARESPACE';
      } else if (urlLower.includes('ghost')) {
        detectedType = 'GHOST';
      }

      form.setValue('siteType', detectedType);

      // Generate suggested name from domain
      try {
        const domain = new URL(normalizedUrl).hostname.replace('www.', '');
        const suggestedName =
          domain.split('.')[0].charAt(0).toUpperCase() +
          domain.split('.')[0].slice(1);
        form.setValue('name', suggestedName);
      } catch {
        // Ignore
      }

      setDetectionResult({
        detectedCms: detectedType,
        capabilities: {
          restApi: detectedType === 'WORDPRESS',
          applicationPasswords: detectedType === 'WORDPRESS',
        },
        recommendations: [
          detectedType === 'WORDPRESS'
            ? 'We detected WordPress. You can connect using Application Passwords.'
            : 'We\'ll help you connect to this platform.',
        ],
      });

      setStep('configure');
    }, 1500);
  };

  // Create site
  const handleCreateSite = async (data: FormData) => {
    setStep('creating');

    try {
      const result = await createSiteMutation.mutateAsync({
        name: data.name,
        siteUrl: data.siteUrl,
        siteType: data.siteType,
      });

      setCreatedSiteId(result.id);
      setStep('success');
      toast.success('External site added successfully!');
    } catch (error) {
      toast.error('Failed to add external site');
      setStep('configure');
    }
  };

  // Handle success completion
  const handleComplete = () => {
    if (createdSiteId && onSuccess) {
      onSuccess(createdSiteId);
    }
    onOpenChange(false);
  };

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-lg">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            <ExternalLink className="h-5 w-5 text-primary" />
            Add External Site
          </DialogTitle>
          <DialogDescription>
            Connect an external website to manage content, track SEO, and capture leads.
          </DialogDescription>
        </DialogHeader>

        <AnimatePresence mode="wait">
          {/* Step 1: Enter URL */}
          {step === 'url' && (
            <motion.div
              key="url"
              initial={{ opacity: 0, x: 20 }}
              animate={{ opacity: 1, x: 0 }}
              exit={{ opacity: 0, x: -20 }}
              className="space-y-4 py-4"
            >
              <div className="space-y-2">
                <Label htmlFor="siteUrl">Website URL</Label>
                <Input
                  id="siteUrl"
                  placeholder="https://yourdomain.com"
                  {...form.register('siteUrl')}
                  onKeyDown={(e) => {
                    if (e.key === 'Enter') {
                      e.preventDefault();
                      handleUrlSubmit();
                    }
                  }}
                />
                {form.formState.errors.siteUrl && (
                  <p className="text-sm text-destructive">
                    {form.formState.errors.siteUrl.message}
                  </p>
                )}
              </div>

              <div className="flex items-center gap-2 rounded-lg bg-muted/50 p-3 text-sm">
                <Shield className="h-4 w-4 text-muted-foreground flex-shrink-0" />
                <span className="text-muted-foreground">
                  We'll analyze your site to detect the CMS and available features.
                </span>
              </div>

              <div className="flex justify-end gap-3 pt-2">
                <Button variant="outline" onClick={() => onOpenChange(false)}>
                  Cancel
                </Button>
                <Button onClick={handleUrlSubmit} className="gap-2">
                  Continue
                  <ArrowRight className="h-4 w-4" />
                </Button>
              </div>
            </motion.div>
          )}

          {/* Step 2: Detecting CMS */}
          {step === 'detecting' && (
            <motion.div
              key="detecting"
              initial={{ opacity: 0, scale: 0.95 }}
              animate={{ opacity: 1, scale: 1 }}
              exit={{ opacity: 0, scale: 0.95 }}
              className="flex flex-col items-center py-12"
            >
              <div className="relative">
                <div className="h-16 w-16 rounded-full bg-primary/10 flex items-center justify-center">
                  <Globe className="h-8 w-8 text-primary" />
                </div>
                <motion.div
                  className="absolute -inset-2 rounded-full border-2 border-primary/30"
                  animate={{ scale: [1, 1.2, 1], opacity: [1, 0, 1] }}
                  transition={{ duration: 1.5, repeat: Infinity }}
                />
              </div>
              <h3 className="mt-4 font-medium">Analyzing your website...</h3>
              <p className="text-sm text-muted-foreground mt-1">
                Detecting CMS and checking features
              </p>
            </motion.div>
          )}

          {/* Step 3: Configure Site */}
          {step === 'configure' && (
            <motion.div
              key="configure"
              initial={{ opacity: 0, x: 20 }}
              animate={{ opacity: 1, x: 0 }}
              exit={{ opacity: 0, x: -20 }}
              className="space-y-4 py-4"
            >
              {detectionResult && (
                <div className="rounded-lg border bg-muted/30 p-3 space-y-2">
                  <div className="flex items-center gap-2">
                    <CheckCircle2 className="h-4 w-4 text-green-500" />
                    <span className="text-sm font-medium">
                      Detected: {platformOptions.find((p) => p.value === detectionResult.detectedCms)?.label || detectionResult.detectedCms}
                    </span>
                  </div>
                  {detectionResult.recommendations?.[0] && (
                    <p className="text-sm text-muted-foreground">
                      {detectionResult.recommendations[0]}
                    </p>
                  )}
                </div>
              )}

              <div className="space-y-2">
                <Label htmlFor="name">Site Name</Label>
                <Input
                  id="name"
                  placeholder="My External Site"
                  {...form.register('name')}
                />
                {form.formState.errors.name && (
                  <p className="text-sm text-destructive">
                    {form.formState.errors.name.message}
                  </p>
                )}
              </div>

              <div className="space-y-2">
                <Label htmlFor="siteType">Platform</Label>
                <Select
                  value={form.watch('siteType')}
                  onValueChange={(value) =>
                    form.setValue('siteType', value as PlatformType)
                  }
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    {platformOptions.map((option) => (
                      <SelectItem key={option.value} value={option.value}>
                        <div className="flex items-center gap-2">
                          <HostingTypeBadge
                            type="EXTERNAL"
                            platform={option.value}
                            size="sm"
                          />
                          <span>{option.label}</span>
                        </div>
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>

              <div className="space-y-2">
                <Label>Website URL</Label>
                <div className="flex items-center gap-2 rounded-md border bg-muted/50 px-3 py-2 text-sm">
                  <Globe className="h-4 w-4 text-muted-foreground" />
                  <span className="truncate">{form.watch('siteUrl')}</span>
                </div>
              </div>

              <div className="flex justify-end gap-3 pt-2">
                <Button variant="outline" onClick={() => setStep('url')}>
                  Back
                </Button>
                <Button
                  onClick={form.handleSubmit(handleCreateSite)}
                  disabled={createSiteMutation.isPending}
                  className="gap-2"
                >
                  {createSiteMutation.isPending && (
                    <Loader2 className="h-4 w-4 animate-spin" />
                  )}
                  Add Site
                </Button>
              </div>
            </motion.div>
          )}

          {/* Step 4: Creating */}
          {step === 'creating' && (
            <motion.div
              key="creating"
              initial={{ opacity: 0, scale: 0.95 }}
              animate={{ opacity: 1, scale: 1 }}
              exit={{ opacity: 0, scale: 0.95 }}
              className="flex flex-col items-center py-12"
            >
              <Loader2 className="h-12 w-12 animate-spin text-primary" />
              <h3 className="mt-4 font-medium">Adding your site...</h3>
              <p className="text-sm text-muted-foreground mt-1">
                This will only take a moment
              </p>
            </motion.div>
          )}

          {/* Step 5: Success */}
          {step === 'success' && (
            <motion.div
              key="success"
              initial={{ opacity: 0, scale: 0.95 }}
              animate={{ opacity: 1, scale: 1 }}
              exit={{ opacity: 0, scale: 0.95 }}
              className="flex flex-col items-center py-8"
            >
              <div className="h-16 w-16 rounded-full bg-green-100 dark:bg-green-900/30 flex items-center justify-center">
                <CheckCircle2 className="h-8 w-8 text-green-600 dark:text-green-400" />
              </div>
              <h3 className="mt-4 text-lg font-semibold">Site Added Successfully!</h3>
              <p className="text-sm text-muted-foreground mt-1 text-center max-w-sm">
                Your external site has been added. Connect your CMS to publish content directly.
              </p>

              <div className="mt-6 flex gap-3">
                <Button variant="outline" onClick={() => onOpenChange(false)}>
                  Add Another
                </Button>
                <Button onClick={handleComplete} className="gap-2">
                  <Plug2 className="h-4 w-4" />
                  Connect CMS
                </Button>
              </div>
            </motion.div>
          )}
        </AnimatePresence>
      </DialogContent>
    </Dialog>
  );
}

export default AddExternalSiteModal;
