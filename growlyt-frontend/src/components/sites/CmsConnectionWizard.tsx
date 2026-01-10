'use client';

/**
 * CMS Connection Wizard Component
 *
 * This wizard guides users through connecting their external CMS platforms to Growlyt.
 *
 * IMPORTANT: Authentication Architecture
 * =====================================
 *
 * There are TWO types of authentication depending on the platform:
 *
 * 1. OAuth 2.0 (Wix, Shopify, etc.):
 *    - User clicks "Connect with [Platform]"
 *    - Browser redirects to the EXTERNAL PLATFORM'S website (e.g., wix.com)
 *    - User logs in with THEIR OWN credentials ON THE EXTERNAL PLATFORM
 *    - User grants Growlyt permission to access their account
 *    - Platform redirects back to Growlyt with an authorization code
 *    - Growlyt exchanges the code for access tokens
 *    - Growlyt NEVER sees or stores the user's platform password
 *
 * 2. Application Password (WordPress):
 *    - User generates an Application Password in their WordPress admin panel
 *    - This is NOT the user's WordPress login password
 *    - It's a special API-specific credential that can be revoked separately
 *    - User enters this Application Password in Growlyt
 *
 * The credentials-template.yml file in the backend contains GROWLYT'S OAuth app
 * credentials (client_id, client_secret), not user credentials. Those are
 * configured once by platform administrators.
 */

import * as React from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Plug2,
  Loader2,
  CheckCircle2,
  AlertCircle,
  ExternalLink,
  ArrowRight,
  ArrowLeft,
  Key,
  Globe,
  Shield,
  Copy,
  Check,
  RefreshCw,
  X,
  HelpCircle,
  Lock,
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
import { Badge } from '@/components/ui/badge';
import { Progress } from '@/components/ui/progress';
import {
  Accordion,
  AccordionContent,
  AccordionItem,
  AccordionTrigger,
} from '@/components/ui/accordion';
import { Tooltip, TooltipContent, TooltipTrigger, TooltipProvider } from '@/components/ui/tooltip';
import { HostingTypeBadge } from './HostingTypeBadge';
import {
  useConnectCmsCredentials,
  useInitiateOAuthCms,
  useVerifyCmsConnection,
  useDisconnectCms,
  useCmsConnection,
} from '@/lib/hooks/useUnifiedSites';
import type { PlatformType, UnifiedSite, CmsConnectionStatus } from '@/types/unified-sites';
import { cn } from '@/lib/utils';
import { toast } from 'sonner';

// WordPress connection schema
const wordPressSchema = z.object({
  username: z.string().min(1, 'Username is required'),
  applicationPassword: z.string().min(1, 'Application Password is required'),
});

type WordPressFormData = z.infer<typeof wordPressSchema>;

interface CmsConnectionWizardProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  site: UnifiedSite | null;
  onSuccess?: () => void;
}

type Step = 'intro' | 'credentials' | 'connecting' | 'verifying' | 'success' | 'error';

/**
 * Platform-specific connection information
 *
 * authMethod determines how users authenticate:
 * - 'oauth': User is redirected to the platform's website to log in (credentials never touch Growlyt)
 * - 'credentials': User enters an API key or Application Password (NOT their main login password)
 */
const platformInfo: Record<
  PlatformType,
  {
    authMethod: 'credentials' | 'oauth';
    title: string;
    description: string;
    instructions: string[];
    helpUrl?: string;
    securityNote?: string;
  }
> = {
  WORDPRESS: {
    authMethod: 'credentials',
    title: 'Connect WordPress',
    description: 'Connect using Application Passwords for secure API access.',
    instructions: [
      'Go to your WordPress admin dashboard',
      'Navigate to Users > Profile',
      'Scroll to "Application Passwords"',
      'Enter "Growlyt" as the application name',
      'Click "Add New Application Password"',
      'Copy the generated password (shown only once)',
    ],
    helpUrl: 'https://make.wordpress.org/core/2020/11/05/application-passwords-integration-guide/',
    securityNote: 'Application Passwords are special API-only credentials. This is NOT your WordPress login password. You can revoke it anytime without affecting your login.',
  },
  WIX: {
    authMethod: 'oauth',
    title: 'Connect Wix',
    description: 'You will sign in on Wix.com to authorize Growlyt.',
    instructions: [
      'Click "Connect with Wix" button below',
      'You will be redirected to Wix.com',
      'Sign in with YOUR Wix credentials (on wix.com)',
      'Click "Allow" to grant Growlyt access',
      'You\'ll be redirected back automatically',
    ],
    securityNote: 'You will log in on Wix.com directly. Growlyt never sees your Wix password.',
  },
  SHOPIFY: {
    authMethod: 'oauth',
    title: 'Connect Shopify',
    description: 'You will install Growlyt on your Shopify store.',
    instructions: [
      'Click "Connect with Shopify" button below',
      'You will be redirected to your Shopify store',
      'Sign in with YOUR Shopify credentials (on shopify.com)',
      'Review the permissions Growlyt needs',
      'Click "Install app" to authorize',
    ],
    securityNote: 'You will log in on Shopify.com directly. Growlyt never sees your Shopify password.',
  },
  WEBFLOW: {
    authMethod: 'oauth',
    title: 'Connect Webflow',
    description: 'You will sign in on Webflow.com to authorize Growlyt.',
    instructions: [
      'Click "Connect with Webflow" button below',
      'You will be redirected to Webflow.com',
      'Sign in with YOUR Webflow credentials',
      'Select the site to connect',
      'Click "Authorize" to grant access',
    ],
    securityNote: 'You will log in on Webflow.com directly. Growlyt never sees your Webflow password.',
  },
  SQUARESPACE: {
    authMethod: 'oauth',
    title: 'Connect Squarespace',
    description: 'You will sign in on Squarespace.com to authorize Growlyt.',
    instructions: [
      'Click "Connect with Squarespace" button below',
      'You will be redirected to Squarespace.com',
      'Sign in with YOUR Squarespace credentials',
      'Authorize Growlyt access',
    ],
    securityNote: 'You will log in on Squarespace.com directly. Growlyt never sees your Squarespace password.',
  },
  GHOST: {
    authMethod: 'credentials',
    title: 'Connect Ghost',
    description: 'Connect using Ghost Admin API key.',
    instructions: [
      'Go to your Ghost Admin panel',
      'Navigate to Settings > Integrations',
      'Click "Add custom integration"',
      'Name it "Growlyt"',
      'Copy the Admin API key',
    ],
    securityNote: 'The Admin API key is a special credential for API access only. It is not your Ghost login password.',
  },
  CUSTOM: {
    authMethod: 'credentials',
    title: 'Connect Custom CMS',
    description: 'Configure API connection for your custom CMS.',
    instructions: [
      'Provide your API endpoint URL',
      'Enter your API key or token',
      'Configure authentication headers',
    ],
  },
  HEADLESS: {
    authMethod: 'credentials',
    title: 'Connect Headless CMS',
    description: 'Configure API connection for your headless CMS.',
    instructions: [
      'Provide your API endpoint URL',
      'Enter your API token',
      'We support most GraphQL and REST APIs',
    ],
  },
};

export function CmsConnectionWizard({
  open,
  onOpenChange,
  site,
  onSuccess,
}: CmsConnectionWizardProps) {
  const [step, setStep] = React.useState<Step>('intro');
  const [copied, setCopied] = React.useState(false);
  const [error, setError] = React.useState<string | null>(null);

  const platform = site?.platformType || 'WORDPRESS';
  const info = platformInfo[platform];

  // Mutations
  const connectCredentialsMutation = useConnectCmsCredentials(site?.id || '');
  const initiateOAuthMutation = useInitiateOAuthCms(site?.id || '');
  const verifyMutation = useVerifyCmsConnection(site?.id || '');

  const form = useForm<WordPressFormData>({
    resolver: zodResolver(wordPressSchema),
    defaultValues: {
      username: '',
      applicationPassword: '',
    },
  });

  // Reset on close
  React.useEffect(() => {
    if (!open) {
      setTimeout(() => {
        setStep('intro');
        setError(null);
        form.reset();
      }, 200);
    }
  }, [open, form]);

  // Handle credentials submission (WordPress, Ghost)
  const handleCredentialsSubmit = async (data: WordPressFormData) => {
    if (!site) return;

    setStep('connecting');
    setError(null);

    try {
      // Create the connection - backend will verify automatically
      const connectionResult = await connectCredentialsMutation.mutateAsync({
        cmsType: 'WORDPRESS',
        username: data.username,
        applicationPassword: data.applicationPassword,
        // Let backend use default: site.url + /wp-json/wp/v2
      });

      // Check if connection was actually successful (status is CONNECTED, not ERROR)
      if (connectionResult?.status === 'ERROR') {
        throw new Error(connectionResult?.errorMessage || 'WordPress rejected the credentials. Please verify your username and Application Password.');
      }

      setStep('verifying');

      // Additional verification
      const verifyResult = await verifyMutation.mutateAsync();

      // Check verification result
      if (!verifyResult?.valid) {
        throw new Error(verifyResult?.message || 'Connection verification failed');
      }

      setStep('success');
      toast.success('CMS connected successfully!');
    } catch (err: any) {
      setError(err?.message || 'Failed to connect to CMS');
      setStep('error');
    }
  };

  // Handle OAuth flow
  const handleOAuthConnect = async () => {
    if (!site) return;

    try {
      const result = await initiateOAuthMutation.mutateAsync({
        cmsType: site.platformType as PlatformType,
        authType: 'oauth2',
        redirectUrl: `${window.location.origin}/sites/${site.id}/connect/callback`,
      });

      // Redirect to OAuth provider
      window.location.href = result.authorizationUrl;
    } catch (err: any) {
      toast.error(err?.message || 'Failed to initiate OAuth');
    }
  };

  // Copy to clipboard
  const copyToClipboard = (text: string) => {
    navigator.clipboard.writeText(text);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  // Handle completion
  const handleComplete = () => {
    onSuccess?.();
    onOpenChange(false);
  };

  if (!site) return null;

  return (
    <TooltipProvider>
      <Dialog open={open} onOpenChange={onOpenChange}>
        <DialogContent className="sm:max-w-lg">
          <DialogHeader>
            <DialogTitle className="flex items-center gap-2">
              <Plug2 className="h-5 w-5 text-primary" />
              {info.title}
            </DialogTitle>
            <DialogDescription>{info.description}</DialogDescription>
          </DialogHeader>

          <AnimatePresence mode="wait">
            {/* Step: Intro */}
            {step === 'intro' && (
              <motion.div
                key="intro"
                initial={{ opacity: 0, x: 20 }}
                animate={{ opacity: 1, x: 0 }}
                exit={{ opacity: 0, x: -20 }}
                className="space-y-4 py-4"
              >
                {/* Site Info */}
                <div className="flex items-center gap-3 rounded-lg border bg-muted/30 p-3">
                  <HostingTypeBadge
                    type="EXTERNAL"
                    platform={platform}
                    size="lg"
                    showLabel
                  />
                  <div className="min-w-0 flex-1">
                    <p className="font-medium truncate">{site.name}</p>
                    <p className="text-sm text-muted-foreground truncate">{site.url}</p>
                  </div>
                </div>

                {/* Instructions */}
                <div className="space-y-3">
                  <h4 className="font-medium flex items-center gap-2">
                    <HelpCircle className="h-4 w-4" />
                    Setup Instructions
                  </h4>
                  <ol className="space-y-2">
                    {info.instructions.map((instruction, i) => (
                      <li key={i} className="flex gap-2 text-sm">
                        <span className="flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-primary/10 text-xs font-medium text-primary">
                          {i + 1}
                        </span>
                        <span className="text-muted-foreground">{instruction}</span>
                      </li>
                    ))}
                  </ol>
                </div>

                {/* Security Note */}
                {info.securityNote && (
                  <div className="flex items-start gap-2 rounded-lg bg-blue-50 dark:bg-blue-900/20 border border-blue-200 dark:border-blue-800 p-3 text-sm">
                    <Shield className="h-4 w-4 text-blue-600 dark:text-blue-400 flex-shrink-0 mt-0.5" />
                    <span className="text-blue-800 dark:text-blue-200">
                      {info.securityNote}
                    </span>
                  </div>
                )}

                {/* Help link */}
                {info.helpUrl && (
                  <a
                    href={info.helpUrl}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="flex items-center gap-1 text-sm text-primary hover:underline"
                  >
                    Learn more about Application Passwords
                    <ExternalLink className="h-3 w-3" />
                  </a>
                )}

                <div className="flex justify-end gap-3 pt-2">
                  <Button variant="outline" onClick={() => onOpenChange(false)}>
                    Cancel
                  </Button>
                  {info.authMethod === 'oauth' ? (
                    <Button onClick={handleOAuthConnect} className="gap-2">
                      Connect with {platformInfo[platform].title.replace('Connect ', '')}
                      <ArrowRight className="h-4 w-4" />
                    </Button>
                  ) : (
                    <Button onClick={() => setStep('credentials')} className="gap-2">
                      I have my credentials
                      <ArrowRight className="h-4 w-4" />
                    </Button>
                  )}
                </div>
              </motion.div>
            )}

            {/* Step: Credentials (WordPress) */}
            {step === 'credentials' && info.authMethod === 'credentials' && (
              <motion.div
                key="credentials"
                initial={{ opacity: 0, x: 20 }}
                animate={{ opacity: 1, x: 0 }}
                exit={{ opacity: 0, x: -20 }}
                className="space-y-4 py-4"
              >
                <form onSubmit={form.handleSubmit(handleCredentialsSubmit)} className="space-y-4">
                  <div className="space-y-2">
                    <Label htmlFor="username">WordPress Username</Label>
                    <Input
                      id="username"
                      placeholder="your-username"
                      {...form.register('username')}
                    />
                    {form.formState.errors.username && (
                      <p className="text-sm text-destructive">
                        {form.formState.errors.username.message}
                      </p>
                    )}
                  </div>

                  <div className="space-y-2">
                    <Label htmlFor="applicationPassword">Application Password</Label>
                    <Input
                      id="applicationPassword"
                      type="password"
                      placeholder="xxxx xxxx xxxx xxxx xxxx xxxx"
                      {...form.register('applicationPassword')}
                    />
                    {form.formState.errors.applicationPassword && (
                      <p className="text-sm text-destructive">
                        {form.formState.errors.applicationPassword.message}
                      </p>
                    )}
                    <p className="text-xs text-muted-foreground">
                      This is the application password generated in your WordPress profile, not your
                      regular login password.
                    </p>
                  </div>

                  <div className="flex items-center gap-2 rounded-lg bg-amber-50 dark:bg-amber-900/20 border border-amber-200 dark:border-amber-800 p-3 text-sm">
                    <Lock className="h-4 w-4 text-amber-600 dark:text-amber-400 flex-shrink-0" />
                    <span className="text-amber-800 dark:text-amber-200">
                      Your credentials are encrypted and never stored in plain text.
                    </span>
                  </div>

                  <div className="flex justify-end gap-3 pt-2">
                    <Button
                      type="button"
                      variant="outline"
                      onClick={() => setStep('intro')}
                    >
                      <ArrowLeft className="h-4 w-4 mr-2" />
                      Back
                    </Button>
                    <Button
                      type="submit"
                      disabled={connectCredentialsMutation.isPending}
                      className="gap-2"
                    >
                      {connectCredentialsMutation.isPending && (
                        <Loader2 className="h-4 w-4 animate-spin" />
                      )}
                      Connect
                    </Button>
                  </div>
                </form>
              </motion.div>
            )}

            {/* Step: Connecting */}
            {step === 'connecting' && (
              <motion.div
                key="connecting"
                initial={{ opacity: 0, scale: 0.95 }}
                animate={{ opacity: 1, scale: 1 }}
                exit={{ opacity: 0, scale: 0.95 }}
                className="flex flex-col items-center py-12"
              >
                <Loader2 className="h-12 w-12 animate-spin text-primary" />
                <h3 className="mt-4 font-medium">Connecting to your CMS...</h3>
                <p className="text-sm text-muted-foreground mt-1">
                  Establishing secure connection
                </p>
              </motion.div>
            )}

            {/* Step: Verifying */}
            {step === 'verifying' && (
              <motion.div
                key="verifying"
                initial={{ opacity: 0, scale: 0.95 }}
                animate={{ opacity: 1, scale: 1 }}
                exit={{ opacity: 0, scale: 0.95 }}
                className="flex flex-col items-center py-12"
              >
                <div className="relative">
                  <Shield className="h-12 w-12 text-primary" />
                  <motion.div
                    className="absolute -inset-2 rounded-full border-2 border-primary/30"
                    animate={{ scale: [1, 1.2, 1], opacity: [1, 0, 1] }}
                    transition={{ duration: 1.5, repeat: Infinity }}
                  />
                </div>
                <h3 className="mt-4 font-medium">Verifying connection...</h3>
                <p className="text-sm text-muted-foreground mt-1">
                  Testing API access and permissions
                </p>
              </motion.div>
            )}

            {/* Step: Success */}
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
                <h3 className="mt-4 text-lg font-semibold">Connection Successful!</h3>
                <p className="text-sm text-muted-foreground mt-1 text-center max-w-sm">
                  Your {platformInfo[platform].title.replace('Connect ', '')} site is now connected.
                  You can publish content directly from Growlyt.
                </p>

                {/* Capabilities */}
                <div className="mt-6 w-full max-w-xs space-y-2">
                  <h4 className="text-sm font-medium text-center">Available Features</h4>
                  <div className="grid grid-cols-2 gap-2">
                    <FeatureBadge icon={CheckCircle2} label="Publish Posts" />
                    <FeatureBadge icon={CheckCircle2} label="Publish Pages" />
                    <FeatureBadge icon={CheckCircle2} label="Upload Media" />
                    <FeatureBadge icon={CheckCircle2} label="Manage Categories" />
                  </div>
                </div>

                <Button onClick={handleComplete} className="mt-6">
                  Done
                </Button>
              </motion.div>
            )}

            {/* Step: Error */}
            {step === 'error' && (
              <motion.div
                key="error"
                initial={{ opacity: 0, scale: 0.95 }}
                animate={{ opacity: 1, scale: 1 }}
                exit={{ opacity: 0, scale: 0.95 }}
                className="flex flex-col items-center py-8"
              >
                <div className="h-16 w-16 rounded-full bg-red-100 dark:bg-red-900/30 flex items-center justify-center">
                  <AlertCircle className="h-8 w-8 text-red-600 dark:text-red-400" />
                </div>
                <h3 className="mt-4 text-lg font-semibold">Connection Failed</h3>
                <p className="text-sm text-muted-foreground mt-1 text-center max-w-sm">
                  {error || 'Unable to connect to your CMS. Please check your credentials and try again.'}
                </p>

                {/* Common issues */}
                <Accordion type="single" collapsible className="w-full mt-4">
                  <AccordionItem value="troubleshoot">
                    <AccordionTrigger className="text-sm">
                      Troubleshooting tips
                    </AccordionTrigger>
                    <AccordionContent className="text-sm text-muted-foreground space-y-2">
                      <p>1. Verify your WordPress username is correct</p>
                      <p>2. Make sure you copied the full Application Password</p>
                      <p>3. Check that the REST API is enabled on your site</p>
                      <p>4. Ensure your site is publicly accessible</p>
                    </AccordionContent>
                  </AccordionItem>
                </Accordion>

                <div className="mt-6 flex gap-3">
                  <Button variant="outline" onClick={() => setStep('credentials')}>
                    Try Again
                  </Button>
                  <Button onClick={() => onOpenChange(false)}>Close</Button>
                </div>
              </motion.div>
            )}
          </AnimatePresence>
        </DialogContent>
      </Dialog>
    </TooltipProvider>
  );
}

function FeatureBadge({
  icon: Icon,
  label,
}: {
  icon: React.ElementType;
  label: string;
}) {
  return (
    <div className="flex items-center gap-1.5 rounded-md bg-green-50 dark:bg-green-900/20 px-2 py-1.5 text-xs text-green-700 dark:text-green-400">
      <Icon className="h-3 w-3" />
      {label}
    </div>
  );
}

export default CmsConnectionWizard;
