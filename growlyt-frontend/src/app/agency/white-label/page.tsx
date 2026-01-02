'use client';

import { useEffect, useState, useCallback } from 'react';
import { motion } from 'framer-motion';
import {
  Palette,
  Globe,
  Upload,
  Check,
  X,
  AlertCircle,
  Loader2,
  ExternalLink,
  Copy,
  RefreshCw,
  Shield,
  Mail,
  Eye,
  EyeOff,
} from 'lucide-react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { toast } from 'sonner';

import { PageLayout } from '@/components/layouts/page-layout';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Badge } from '@/components/ui/badge';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Skeleton } from '@/components/ui/skeleton';
import { Separator } from '@/components/ui/separator';
import { Alert, AlertDescription, AlertTitle } from '@/components/ui/alert';
import {
  Form,
  FormControl,
  FormDescription,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from '@/components/ui/form';
import { Switch } from '@/components/ui/switch';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import { Progress } from '@/components/ui/progress';
import {
  agencyApi,
  WhiteLabelSettings,
  UpdateWhiteLabelRequest,
  DomainVerificationResponse,
} from '@/lib/api/agency';
import { cn } from '@/lib/utils';

const brandingSchema = z.object({
  companyName: z.string().min(2, 'Company name must be at least 2 characters'),
  logoUrl: z.string().url('Must be a valid URL').optional().or(z.literal('')),
  faviconUrl: z.string().url('Must be a valid URL').optional().or(z.literal('')),
  primaryColor: z.string().regex(/^#[0-9A-Fa-f]{6}$/, 'Must be a valid hex color'),
  secondaryColor: z.string().regex(/^#[0-9A-Fa-f]{6}$/, 'Must be a valid hex color').optional().or(z.literal('')),
  accentColor: z.string().regex(/^#[0-9A-Fa-f]{6}$/, 'Must be a valid hex color').optional().or(z.literal('')),
});

const domainSchema = z.object({
  customDomain: z.string().min(1, 'Domain is required').regex(/^[a-z0-9]+([\-\.]{1}[a-z0-9]+)*\.[a-z]{2,}$/, 'Invalid domain format'),
});

const emailSchema = z.object({
  supportEmail: z.string().email('Must be a valid email'),
  fromEmailName: z.string().min(1, 'From name is required'),
  fromEmailAddress: z.string().email('Must be a valid email'),
  emailFooterText: z.string().optional(),
});

type BrandingFormValues = z.infer<typeof brandingSchema>;
type DomainFormValues = z.infer<typeof domainSchema>;
type EmailFormValues = z.infer<typeof emailSchema>;

function ColorPicker({ value, onChange, label }: { value: string; onChange: (v: string) => void; label: string }) {
  return (
    <div className="flex items-center gap-3">
      <div
        className="h-10 w-10 rounded-md border cursor-pointer"
        style={{ backgroundColor: value || '#000000' }}
        onClick={() => document.getElementById(`color-${label}`)?.click()}
      />
      <input
        id={`color-${label}`}
        type="color"
        value={value || '#000000'}
        onChange={(e) => onChange(e.target.value)}
        className="sr-only"
      />
      <Input
        value={value || ''}
        onChange={(e) => onChange(e.target.value)}
        placeholder="#000000"
        className="font-mono"
      />
    </div>
  );
}

export default function AgencyWhiteLabelPage() {
  const [settings, setSettings] = useState<WhiteLabelSettings | null>(null);
  const [loading, setLoading] = useState(true);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [isDomainDialogOpen, setIsDomainDialogOpen] = useState(false);
  const [domainVerification, setDomainVerification] = useState<DomainVerificationResponse | null>(null);
  const [isVerifyingDomain, setIsVerifyingDomain] = useState(false);
  const [showPreview, setShowPreview] = useState(false);

  const brandingForm = useForm<BrandingFormValues>({
    resolver: zodResolver(brandingSchema),
    defaultValues: {
      companyName: '',
      primaryColor: '#6366f1',
    },
  });

  const domainForm = useForm<DomainFormValues>({
    resolver: zodResolver(domainSchema),
  });

  const emailForm = useForm<EmailFormValues>({
    resolver: zodResolver(emailSchema),
    defaultValues: {
      supportEmail: '',
      fromEmailName: '',
      fromEmailAddress: '',
      emailFooterText: '',
    },
  });

  const loadSettings = useCallback(async () => {
    try {
      setLoading(true);
      const data = await agencyApi.getWhiteLabelSettings();
      setSettings(data);

      // Populate branding form
      brandingForm.reset({
        companyName: data.companyName || '',
        logoUrl: data.logoUrl || '',
        faviconUrl: data.faviconUrl || '',
        primaryColor: data.primaryColor || '#6366f1',
        secondaryColor: data.secondaryColor || '',
        accentColor: data.accentColor || '',
      });

      // Populate email form
      emailForm.reset({
        supportEmail: data.supportEmail || '',
        fromEmailName: data.fromEmailName || '',
        fromEmailAddress: data.fromEmailAddress || '',
        emailFooterText: data.emailFooterText || '',
      });
    } catch (error) {
      toast.error('Failed to load white-label settings');
      console.error('Error loading settings:', error);
    } finally {
      setLoading(false);
    }
  }, [brandingForm, emailForm]);

  useEffect(() => {
    loadSettings();
  }, [loadSettings]);

  const handleBrandingSubmit = async (data: BrandingFormValues) => {
    try {
      setIsSubmitting(true);
      const request: UpdateWhiteLabelRequest = {
        companyName: data.companyName,
        logoUrl: data.logoUrl || undefined,
        faviconUrl: data.faviconUrl || undefined,
        primaryColor: data.primaryColor,
        secondaryColor: data.secondaryColor || undefined,
        accentColor: data.accentColor || undefined,
      };
      const updated = await agencyApi.updateWhiteLabelSettings(request);
      setSettings(updated);
      toast.success('Branding settings saved');
    } catch (error) {
      toast.error('Failed to save branding settings');
      console.error('Error saving branding:', error);
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleEmailSubmit = async (data: EmailFormValues) => {
    try {
      setIsSubmitting(true);
      const request: UpdateWhiteLabelRequest = {
        supportEmail: data.supportEmail,
        fromEmailName: data.fromEmailName,
        fromEmailAddress: data.fromEmailAddress,
        emailFooterText: data.emailFooterText || undefined,
      };
      const updated = await agencyApi.updateWhiteLabelSettings(request);
      setSettings(updated);
      toast.success('Email settings saved');
    } catch (error) {
      toast.error('Failed to save email settings');
      console.error('Error saving email settings:', error);
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleDomainSubmit = async (data: DomainFormValues) => {
    try {
      setIsSubmitting(true);
      const request: UpdateWhiteLabelRequest = {
        customDomain: data.customDomain,
      };
      const updated = await agencyApi.updateWhiteLabelSettings(request);
      setSettings(updated);
      setIsDomainDialogOpen(false);
      toast.success('Custom domain configured. Please verify DNS settings.');
      loadSettings();
    } catch (error) {
      toast.error('Failed to configure domain');
      console.error('Error configuring domain:', error);
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleVerifyDomain = async () => {
    if (!settings?.customDomain) return;
    try {
      setIsVerifyingDomain(true);
      const result = await agencyApi.verifyDomain({ domain: settings.customDomain });
      setDomainVerification(result);
      if (result.verified) {
        toast.success('Domain verified successfully!');
        loadSettings();
      } else {
        toast.error('Domain verification failed. Please check your DNS records.');
      }
    } catch (error) {
      toast.error('Failed to verify domain');
      console.error('Error verifying domain:', error);
    } finally {
      setIsVerifyingDomain(false);
    }
  };

  const copyToClipboard = (text: string) => {
    navigator.clipboard.writeText(text);
    toast.success('Copied to clipboard');
  };

  if (loading) {
    return (
      <PageLayout title="White-Label Settings" description="Customize your agency's branding">
        <div className="space-y-6">
          {[1, 2, 3].map((i) => (
            <Card key={i}>
              <CardHeader>
                <Skeleton className="h-6 w-48" />
                <Skeleton className="h-4 w-72" />
              </CardHeader>
              <CardContent className="space-y-4">
                <Skeleton className="h-10 w-full" />
                <Skeleton className="h-10 w-full" />
                <Skeleton className="h-10 w-2/3" />
              </CardContent>
            </Card>
          ))}
        </div>
      </PageLayout>
    );
  }

  return (
    <PageLayout
      title="White-Label Settings"
      description="Customize your agency's branding and client portal experience"
      actions={
        <Button variant="outline" onClick={() => setShowPreview(!showPreview)}>
          {showPreview ? <EyeOff className="h-4 w-4 mr-2" /> : <Eye className="h-4 w-4 mr-2" />}
          {showPreview ? 'Hide Preview' : 'Preview'}
        </Button>
      }
    >
      <Tabs defaultValue="branding" className="space-y-6">
        <TabsList>
          <TabsTrigger value="branding">
            <Palette className="h-4 w-4 mr-2" />
            Branding
          </TabsTrigger>
          <TabsTrigger value="domain">
            <Globe className="h-4 w-4 mr-2" />
            Custom Domain
          </TabsTrigger>
          <TabsTrigger value="email">
            <Mail className="h-4 w-4 mr-2" />
            Email Settings
          </TabsTrigger>
        </TabsList>

        {/* Branding Tab */}
        <TabsContent value="branding" className="space-y-6">
          <div className={cn('grid gap-6', showPreview ? 'lg:grid-cols-2' : '')}>
            <Card>
              <CardHeader>
                <CardTitle>Brand Identity</CardTitle>
                <CardDescription>
                  Customize how your agency appears to clients
                </CardDescription>
              </CardHeader>
              <CardContent>
                <Form {...brandingForm}>
                  <form onSubmit={brandingForm.handleSubmit(handleBrandingSubmit)} className="space-y-6">
                    <FormField
                      control={brandingForm.control}
                      name="companyName"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel>Company Name</FormLabel>
                          <FormControl>
                            <Input placeholder="Your Agency Name" {...field} />
                          </FormControl>
                          <FormDescription>
                            This name will appear throughout the client portal
                          </FormDescription>
                          <FormMessage />
                        </FormItem>
                      )}
                    />

                    <FormField
                      control={brandingForm.control}
                      name="logoUrl"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel>Logo URL</FormLabel>
                          <FormControl>
                            <div className="flex gap-2">
                              <Input placeholder="https://example.com/logo.png" {...field} />
                              <Button type="button" variant="outline" size="icon">
                                <Upload className="h-4 w-4" />
                              </Button>
                            </div>
                          </FormControl>
                          <FormDescription>
                            Recommended size: 200x50px, PNG or SVG
                          </FormDescription>
                          <FormMessage />
                        </FormItem>
                      )}
                    />

                    <FormField
                      control={brandingForm.control}
                      name="faviconUrl"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel>Favicon URL</FormLabel>
                          <FormControl>
                            <div className="flex gap-2">
                              <Input placeholder="https://example.com/favicon.ico" {...field} />
                              <Button type="button" variant="outline" size="icon">
                                <Upload className="h-4 w-4" />
                              </Button>
                            </div>
                          </FormControl>
                          <FormDescription>
                            Recommended size: 32x32px, ICO or PNG
                          </FormDescription>
                          <FormMessage />
                        </FormItem>
                      )}
                    />

                    <Separator />

                    <div className="space-y-4">
                      <h4 className="text-sm font-medium">Brand Colors</h4>

                      <FormField
                        control={brandingForm.control}
                        name="primaryColor"
                        render={({ field }) => (
                          <FormItem>
                            <FormLabel>Primary Color</FormLabel>
                            <FormControl>
                              <ColorPicker
                                value={field.value}
                                onChange={field.onChange}
                                label="primary"
                              />
                            </FormControl>
                            <FormDescription>
                              Used for buttons, links, and accents
                            </FormDescription>
                            <FormMessage />
                          </FormItem>
                        )}
                      />

                      <FormField
                        control={brandingForm.control}
                        name="secondaryColor"
                        render={({ field }) => (
                          <FormItem>
                            <FormLabel>Secondary Color (optional)</FormLabel>
                            <FormControl>
                              <ColorPicker
                                value={field.value || ''}
                                onChange={field.onChange}
                                label="secondary"
                              />
                            </FormControl>
                            <FormMessage />
                          </FormItem>
                        )}
                      />

                      <FormField
                        control={brandingForm.control}
                        name="accentColor"
                        render={({ field }) => (
                          <FormItem>
                            <FormLabel>Accent Color (optional)</FormLabel>
                            <FormControl>
                              <ColorPicker
                                value={field.value || ''}
                                onChange={field.onChange}
                                label="accent"
                              />
                            </FormControl>
                            <FormMessage />
                          </FormItem>
                        )}
                      />
                    </div>

                    <div className="flex justify-end">
                      <Button type="submit" disabled={isSubmitting}>
                        {isSubmitting ? (
                          <>
                            <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                            Saving...
                          </>
                        ) : (
                          'Save Branding'
                        )}
                      </Button>
                    </div>
                  </form>
                </Form>
              </CardContent>
            </Card>

            {/* Preview Panel */}
            {showPreview && (
              <motion.div
                initial={{ opacity: 0, x: 20 }}
                animate={{ opacity: 1, x: 0 }}
                className="lg:sticky lg:top-6 h-fit"
              >
                <Card>
                  <CardHeader>
                    <CardTitle>Preview</CardTitle>
                    <CardDescription>How clients will see your branding</CardDescription>
                  </CardHeader>
                  <CardContent>
                    <div
                      className="rounded-lg border p-6 space-y-4"
                      style={{
                        '--preview-primary': brandingForm.watch('primaryColor') || '#6366f1',
                      } as React.CSSProperties}
                    >
                      {/* Header preview */}
                      <div className="flex items-center justify-between pb-4 border-b">
                        {brandingForm.watch('logoUrl') ? (
                          <img
                            src={brandingForm.watch('logoUrl')}
                            alt="Logo preview"
                            className="h-8 object-contain"
                            onError={(e) => {
                              (e.target as HTMLImageElement).style.display = 'none';
                            }}
                          />
                        ) : (
                          <span className="font-bold text-lg">
                            {brandingForm.watch('companyName') || 'Your Agency'}
                          </span>
                        )}
                        <div className="flex gap-2">
                          <div className="h-8 w-8 rounded bg-muted" />
                          <div className="h-8 w-8 rounded bg-muted" />
                        </div>
                      </div>

                      {/* Content preview */}
                      <div className="space-y-3">
                        <div className="h-4 bg-muted rounded w-3/4" />
                        <div className="h-4 bg-muted rounded w-1/2" />
                        <Button
                          size="sm"
                          style={{ backgroundColor: brandingForm.watch('primaryColor') }}
                        >
                          Primary Action
                        </Button>
                      </div>

                      {/* Color swatches */}
                      <div className="pt-4 border-t">
                        <p className="text-xs text-muted-foreground mb-2">Color Palette</p>
                        <div className="flex gap-2">
                          <div
                            className="h-8 w-8 rounded border"
                            style={{ backgroundColor: brandingForm.watch('primaryColor') }}
                            title="Primary"
                          />
                          {brandingForm.watch('secondaryColor') && (
                            <div
                              className="h-8 w-8 rounded border"
                              style={{ backgroundColor: brandingForm.watch('secondaryColor') }}
                              title="Secondary"
                            />
                          )}
                          {brandingForm.watch('accentColor') && (
                            <div
                              className="h-8 w-8 rounded border"
                              style={{ backgroundColor: brandingForm.watch('accentColor') }}
                              title="Accent"
                            />
                          )}
                        </div>
                      </div>
                    </div>
                  </CardContent>
                </Card>
              </motion.div>
            )}
          </div>
        </TabsContent>

        {/* Custom Domain Tab */}
        <TabsContent value="domain" className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle>Custom Domain</CardTitle>
              <CardDescription>
                Use your own domain for the client portal
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-6">
              {settings?.customDomain ? (
                <>
                  <div className="flex items-center justify-between p-4 rounded-lg border">
                    <div className="flex items-center gap-3">
                      <Globe className="h-5 w-5 text-muted-foreground" />
                      <div>
                        <p className="font-medium">{settings.customDomain}</p>
                        <p className="text-sm text-muted-foreground">
                          {settings.domainVerified
                            ? 'Domain verified and active'
                            : 'Pending verification'}
                        </p>
                      </div>
                    </div>
                    <div className="flex items-center gap-2">
                      {settings.domainVerified ? (
                        <Badge className="bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-200">
                          <Check className="h-3 w-3 mr-1" />
                          Verified
                        </Badge>
                      ) : (
                        <>
                          <Badge variant="secondary">
                            <AlertCircle className="h-3 w-3 mr-1" />
                            Pending
                          </Badge>
                          <Button
                            variant="outline"
                            size="sm"
                            onClick={handleVerifyDomain}
                            disabled={isVerifyingDomain}
                          >
                            {isVerifyingDomain ? (
                              <Loader2 className="h-4 w-4 mr-1 animate-spin" />
                            ) : (
                              <RefreshCw className="h-4 w-4 mr-1" />
                            )}
                            Verify
                          </Button>
                        </>
                      )}
                    </div>
                  </div>

                  {!settings.domainVerified && (
                    <Alert>
                      <AlertCircle className="h-4 w-4" />
                      <AlertTitle>DNS Configuration Required</AlertTitle>
                      <AlertDescription className="space-y-4">
                        <p>Add the following DNS records to verify your domain:</p>
                        <div className="space-y-3">
                          <div className="p-3 rounded bg-muted font-mono text-sm">
                            <div className="flex items-center justify-between">
                              <span>Type: CNAME</span>
                              <Button
                                variant="ghost"
                                size="sm"
                                onClick={() => copyToClipboard(`${settings.customDomain}.`)}
                              >
                                <Copy className="h-3 w-3" />
                              </Button>
                            </div>
                            <div>Name: {settings.customDomain}</div>
                            <div>Value: portal.growlyt.com</div>
                          </div>
                          <div className="p-3 rounded bg-muted font-mono text-sm">
                            <div className="flex items-center justify-between">
                              <span>Type: TXT</span>
                              <Button
                                variant="ghost"
                                size="sm"
                                onClick={() => copyToClipboard(`growlyt-verify=${settings.id}`)}
                              >
                                <Copy className="h-3 w-3" />
                              </Button>
                            </div>
                            <div>Name: _growlyt.{settings.customDomain}</div>
                            <div>Value: growlyt-verify={settings.id}</div>
                          </div>
                        </div>
                        <p className="text-xs">
                          DNS changes may take up to 48 hours to propagate.
                        </p>
                      </AlertDescription>
                    </Alert>
                  )}

                  {settings.sslStatus && (
                    <div className="flex items-center gap-3 p-4 rounded-lg border">
                      <Shield className="h-5 w-5 text-green-600" />
                      <div>
                        <p className="font-medium">SSL Certificate</p>
                        <p className="text-sm text-muted-foreground capitalize">
                          Status: {settings.sslStatus}
                        </p>
                      </div>
                    </div>
                  )}

                  <div className="flex justify-end">
                    <Button variant="outline" onClick={() => setIsDomainDialogOpen(true)}>
                      Change Domain
                    </Button>
                  </div>
                </>
              ) : (
                <div className="text-center py-8">
                  <Globe className="h-12 w-12 mx-auto mb-4 text-muted-foreground opacity-50" />
                  <h3 className="font-semibold mb-2">No Custom Domain Configured</h3>
                  <p className="text-sm text-muted-foreground mb-4">
                    Set up a custom domain to provide a branded experience for your clients.
                  </p>
                  <Button onClick={() => setIsDomainDialogOpen(true)}>
                    Configure Domain
                  </Button>
                </div>
              )}
            </CardContent>
          </Card>
        </TabsContent>

        {/* Email Settings Tab */}
        <TabsContent value="email" className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle>Email Configuration</CardTitle>
              <CardDescription>
                Customize email settings for client communications
              </CardDescription>
            </CardHeader>
            <CardContent>
              <Form {...emailForm}>
                <form onSubmit={emailForm.handleSubmit(handleEmailSubmit)} className="space-y-6">
                  <FormField
                    control={emailForm.control}
                    name="supportEmail"
                    render={({ field }) => (
                      <FormItem>
                        <FormLabel>Support Email</FormLabel>
                        <FormControl>
                          <Input type="email" placeholder="support@youragency.com" {...field} />
                        </FormControl>
                        <FormDescription>
                          Clients will use this email for support requests
                        </FormDescription>
                        <FormMessage />
                      </FormItem>
                    )}
                  />

                  <Separator />

                  <div className="space-y-4">
                    <h4 className="text-sm font-medium">Outgoing Email Settings</h4>

                    <div className="grid grid-cols-2 gap-4">
                      <FormField
                        control={emailForm.control}
                        name="fromEmailName"
                        render={({ field }) => (
                          <FormItem>
                            <FormLabel>From Name</FormLabel>
                            <FormControl>
                              <Input placeholder="Your Agency" {...field} />
                            </FormControl>
                            <FormMessage />
                          </FormItem>
                        )}
                      />

                      <FormField
                        control={emailForm.control}
                        name="fromEmailAddress"
                        render={({ field }) => (
                          <FormItem>
                            <FormLabel>From Email</FormLabel>
                            <FormControl>
                              <Input type="email" placeholder="noreply@youragency.com" {...field} />
                            </FormControl>
                            <FormMessage />
                          </FormItem>
                        )}
                      />
                    </div>

                    <FormField
                      control={emailForm.control}
                      name="emailFooterText"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel>Email Footer Text (optional)</FormLabel>
                          <FormControl>
                            <Input
                              placeholder="Powered by Your Agency | Privacy Policy | Unsubscribe"
                              {...field}
                            />
                          </FormControl>
                          <FormDescription>
                            This text will appear at the bottom of all automated emails
                          </FormDescription>
                          <FormMessage />
                        </FormItem>
                      )}
                    />
                  </div>

                  {settings?.customDomain && !settings.domainVerified && (
                    <Alert variant="destructive">
                      <AlertCircle className="h-4 w-4" />
                      <AlertTitle>Domain Not Verified</AlertTitle>
                      <AlertDescription>
                        Custom email addresses require domain verification. Please verify your
                        domain first.
                      </AlertDescription>
                    </Alert>
                  )}

                  <div className="flex justify-end">
                    <Button type="submit" disabled={isSubmitting}>
                      {isSubmitting ? (
                        <>
                          <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                          Saving...
                        </>
                      ) : (
                        'Save Email Settings'
                      )}
                    </Button>
                  </div>
                </form>
              </Form>
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>

      {/* Configure Domain Dialog */}
      <Dialog open={isDomainDialogOpen} onOpenChange={setIsDomainDialogOpen}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Configure Custom Domain</DialogTitle>
            <DialogDescription>
              Enter your custom domain for the client portal. You will need to configure DNS
              records after saving.
            </DialogDescription>
          </DialogHeader>

          <Form {...domainForm}>
            <form onSubmit={domainForm.handleSubmit(handleDomainSubmit)} className="space-y-4">
              <FormField
                control={domainForm.control}
                name="customDomain"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Domain</FormLabel>
                    <FormControl>
                      <Input placeholder="portal.youragency.com" {...field} />
                    </FormControl>
                    <FormDescription>
                      Use a subdomain like portal.yourdomain.com
                    </FormDescription>
                    <FormMessage />
                  </FormItem>
                )}
              />

              <DialogFooter>
                <Button
                  type="button"
                  variant="outline"
                  onClick={() => setIsDomainDialogOpen(false)}
                >
                  Cancel
                </Button>
                <Button type="submit" disabled={isSubmitting}>
                  {isSubmitting ? 'Saving...' : 'Save Domain'}
                </Button>
              </DialogFooter>
            </form>
          </Form>
        </DialogContent>
      </Dialog>
    </PageLayout>
  );
}
