'use client';

import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Plug,
  Key,
  ExternalLink,
  CheckCircle,
  AlertCircle,
  Loader2,
  Eye,
  EyeOff,
  Info,
  ArrowRight,
  Shield,
} from 'lucide-react';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
  DialogFooter,
} from '@/components/ui/dialog';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Badge } from '@/components/ui/badge';
import { Alert, AlertDescription, AlertTitle } from '@/components/ui/alert';
import { Separator } from '@/components/ui/separator';
import {
  Form,
  FormControl,
  FormDescription,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from '@/components/ui/form';
import { toast } from 'sonner';
import { useConnectIntegration } from '@/hooks/integrations';
import type { IntegrationInfo } from '@/types/integrations';

const apiKeySchema = z.object({
  apiKey: z.string().min(1, 'API key is required'),
  apiSecret: z.string().optional(),
  name: z.string().min(1, 'Connection name is required'),
});

type ApiKeyFormValues = z.infer<typeof apiKeySchema>;

interface ConnectIntegrationModalProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  provider: IntegrationInfo;
}

export function ConnectIntegrationModal({
  open,
  onOpenChange,
  provider,
}: ConnectIntegrationModalProps) {
  const [showApiKey, setShowApiKey] = useState(false);
  const [showApiSecret, setShowApiSecret] = useState(false);
  const [step, setStep] = useState<'method' | 'oauth' | 'apikey' | 'success'>('method');

  const connectMutation = useConnectIntegration();

  const form = useForm<ApiKeyFormValues>({
    resolver: zodResolver(apiKeySchema),
    defaultValues: {
      apiKey: '',
      apiSecret: '',
      name: `${provider.name} Integration`,
    },
  });

  const handleOAuthConnect = () => {
    // In production, this would redirect to the OAuth flow
    setStep('oauth');
    // Simulate OAuth redirect
    window.open(
      `/api/integrations/${provider.provider}/oauth/authorize?redirect=${encodeURIComponent(window.location.href)}`,
      '_blank',
      'width=600,height=700'
    );
  };

  const handleApiKeyConnect = (data: ApiKeyFormValues) => {
    connectMutation.mutate(
      {
        type: provider.provider,
        data: {
          provider: provider.provider,
          name: data.name,
          credentials: {
            apiKey: data.apiKey,
            ...(data.apiSecret && { apiSecret: data.apiSecret }),
          },
        },
      },
      {
        onSuccess: () => {
          setStep('success');
          setTimeout(() => {
            onOpenChange(false);
            setStep('method');
            form.reset();
          }, 2000);
        },
      }
    );
  };

  const getProviderHelp = () => {
    switch (provider.provider) {
      case 'hubspot':
        return {
          label: 'HubSpot API Key',
          helpUrl: 'https://knowledge.hubspot.com/integrations/how-do-i-get-my-hubspot-api-key',
          fields: ['apiKey'],
        };
      case 'salesforce':
        return {
          label: 'Salesforce Security Token',
          helpUrl: 'https://help.salesforce.com/s/articleView?id=sf.user_security_token.htm',
          fields: ['apiKey', 'apiSecret'],
        };
      case 'stripe':
        return {
          label: 'Stripe Secret Key',
          helpUrl: 'https://stripe.com/docs/keys',
          fields: ['apiKey'],
        };
      case 'mailchimp':
        return {
          label: 'Mailchimp API Key',
          helpUrl: 'https://mailchimp.com/help/about-api-keys/',
          fields: ['apiKey'],
        };
      default:
        return {
          label: 'API Key',
          helpUrl: null,
          fields: ['apiKey'],
        };
    }
  };

  const providerHelp = getProviderHelp();

  const renderMethodSelection = () => (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, y: -10 }}
      className="space-y-4"
    >
      <div className="text-center mb-6">
        <div className="mx-auto w-16 h-16 bg-gradient-to-br from-primary/20 to-primary/10 rounded-2xl flex items-center justify-center mb-4">
          <Plug className="h-8 w-8 text-primary" />
        </div>
        <h3 className="text-lg font-semibold">Connect {provider.name}</h3>
        <p className="text-sm text-muted-foreground mt-1">
          Choose how you want to connect your {provider.name} account
        </p>
      </div>

      <div className="grid gap-3">
        {provider.authType === 'oauth2' && (
          <motion.button
            type="button"
            onClick={handleOAuthConnect}
            className="flex items-center gap-4 p-4 border rounded-lg hover:border-primary/50 hover:bg-muted/50 transition-all text-left group"
            whileHover={{ scale: 1.01 }}
            whileTap={{ scale: 0.99 }}
          >
            <div className="p-2 bg-blue-100 dark:bg-blue-900/30 rounded-lg">
              <ExternalLink className="h-5 w-5 text-blue-600 dark:text-blue-400" />
            </div>
            <div className="flex-1">
              <p className="font-medium">Connect with OAuth</p>
              <p className="text-sm text-muted-foreground">
                Securely authorize access via {provider.name}
              </p>
            </div>
            <Badge variant="outline" className="text-green-600 border-green-300">
              <Shield className="h-3 w-3 mr-1" />
              Recommended
            </Badge>
            <ArrowRight className="h-4 w-4 text-muted-foreground group-hover:translate-x-1 transition-transform" />
          </motion.button>
        )}

        <motion.button
          type="button"
          onClick={() => setStep('apikey')}
          className="flex items-center gap-4 p-4 border rounded-lg hover:border-primary/50 hover:bg-muted/50 transition-all text-left group"
          whileHover={{ scale: 1.01 }}
          whileTap={{ scale: 0.99 }}
        >
          <div className="p-2 bg-amber-100 dark:bg-amber-900/30 rounded-lg">
            <Key className="h-5 w-5 text-amber-600 dark:text-amber-400" />
          </div>
          <div className="flex-1">
            <p className="font-medium">Connect with API Key</p>
            <p className="text-sm text-muted-foreground">
              Enter your {provider.name} API credentials
            </p>
          </div>
          <ArrowRight className="h-4 w-4 text-muted-foreground group-hover:translate-x-1 transition-transform" />
        </motion.button>
      </div>

      <Alert>
        <Info className="h-4 w-4" />
        <AlertTitle>Secure Connection</AlertTitle>
        <AlertDescription>
          Your credentials are encrypted and stored securely. We only request the minimum permissions needed.
        </AlertDescription>
      </Alert>
    </motion.div>
  );

  const renderOAuthWaiting = () => (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, y: -10 }}
      className="text-center py-8"
    >
      <div className="mx-auto w-16 h-16 bg-blue-100 dark:bg-blue-900/30 rounded-full flex items-center justify-center mb-4">
        <Loader2 className="h-8 w-8 text-blue-600 dark:text-blue-400 animate-spin" />
      </div>
      <h3 className="text-lg font-semibold">Waiting for authorization</h3>
      <p className="text-sm text-muted-foreground mt-2 max-w-sm mx-auto">
        A new window should have opened. Complete the authorization process in that window.
      </p>
      <Button
        variant="outline"
        className="mt-6"
        onClick={() => setStep('method')}
      >
        Cancel and try again
      </Button>
    </motion.div>
  );

  const renderApiKeyForm = () => (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, y: -10 }}
    >
      <Form {...form}>
        <form onSubmit={form.handleSubmit(handleApiKeyConnect)} className="space-y-4">
          <FormField
            control={form.control}
            name="name"
            render={({ field }) => (
              <FormItem>
                <FormLabel>Connection Name</FormLabel>
                <FormControl>
                  <Input placeholder="My HubSpot Account" {...field} />
                </FormControl>
                <FormDescription>
                  A friendly name to identify this connection
                </FormDescription>
                <FormMessage />
              </FormItem>
            )}
          />

          <FormField
            control={form.control}
            name="apiKey"
            render={({ field }) => (
              <FormItem>
                <FormLabel>{providerHelp.label}</FormLabel>
                <FormControl>
                  <div className="relative">
                    <Input
                      type={showApiKey ? 'text' : 'password'}
                      placeholder="Enter your API key"
                      className="pr-10"
                      {...field}
                    />
                    <Button
                      type="button"
                      variant="ghost"
                      size="icon"
                      className="absolute right-0 top-0 h-full px-3 hover:bg-transparent"
                      onClick={() => setShowApiKey(!showApiKey)}
                    >
                      {showApiKey ? (
                        <EyeOff className="h-4 w-4 text-muted-foreground" />
                      ) : (
                        <Eye className="h-4 w-4 text-muted-foreground" />
                      )}
                    </Button>
                  </div>
                </FormControl>
                {providerHelp.helpUrl && (
                  <FormDescription>
                    <a
                      href={providerHelp.helpUrl}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="text-primary hover:underline inline-flex items-center gap-1"
                    >
                      How to find your API key
                      <ExternalLink className="h-3 w-3" />
                    </a>
                  </FormDescription>
                )}
                <FormMessage />
              </FormItem>
            )}
          />

          {providerHelp.fields.includes('apiSecret') && (
            <FormField
              control={form.control}
              name="apiSecret"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>API Secret (optional)</FormLabel>
                  <FormControl>
                    <div className="relative">
                      <Input
                        type={showApiSecret ? 'text' : 'password'}
                        placeholder="Enter your API secret"
                        className="pr-10"
                        {...field}
                      />
                      <Button
                        type="button"
                        variant="ghost"
                        size="icon"
                        className="absolute right-0 top-0 h-full px-3 hover:bg-transparent"
                        onClick={() => setShowApiSecret(!showApiSecret)}
                      >
                        {showApiSecret ? (
                          <EyeOff className="h-4 w-4 text-muted-foreground" />
                        ) : (
                          <Eye className="h-4 w-4 text-muted-foreground" />
                        )}
                      </Button>
                    </div>
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
          )}

          <Alert>
            <Shield className="h-4 w-4" />
            <AlertDescription>
              Your API key is encrypted with AES-256 before storage and is never logged or shared.
            </AlertDescription>
          </Alert>

          <DialogFooter className="gap-2 sm:gap-0">
            <Button type="button" variant="outline" onClick={() => setStep('method')}>
              Back
            </Button>
            <Button type="submit" disabled={connectMutation.isPending}>
              {connectMutation.isPending ? (
                <Loader2 className="h-4 w-4 animate-spin mr-2" />
              ) : (
                <Plug className="h-4 w-4 mr-2" />
              )}
              Connect
            </Button>
          </DialogFooter>
        </form>
      </Form>
    </motion.div>
  );

  const renderSuccess = () => (
    <motion.div
      initial={{ opacity: 0, scale: 0.95 }}
      animate={{ opacity: 1, scale: 1 }}
      className="text-center py-8"
    >
      <motion.div
        initial={{ scale: 0 }}
        animate={{ scale: 1 }}
        transition={{ type: 'spring', duration: 0.5 }}
        className="mx-auto w-16 h-16 bg-green-100 dark:bg-green-900/30 rounded-full flex items-center justify-center mb-4"
      >
        <CheckCircle className="h-8 w-8 text-green-600 dark:text-green-400" />
      </motion.div>
      <h3 className="text-lg font-semibold text-green-600 dark:text-green-400">
        Connected Successfully!
      </h3>
      <p className="text-sm text-muted-foreground mt-2">
        {provider.name} has been connected to your account
      </p>
    </motion.div>
  );

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[500px]">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            <Plug className="h-5 w-5" />
            Connect Integration
          </DialogTitle>
          <DialogDescription>
            Connect {provider.name} to sync your data with Growlyt
          </DialogDescription>
        </DialogHeader>

        <div className="py-4">
          <AnimatePresence mode="wait">
            {step === 'method' && renderMethodSelection()}
            {step === 'oauth' && renderOAuthWaiting()}
            {step === 'apikey' && renderApiKeyForm()}
            {step === 'success' && renderSuccess()}
          </AnimatePresence>
        </div>

        {/* Features preview */}
        {step === 'method' && (
          <>
            <Separator />
            <div className="pt-4">
              <p className="text-sm font-medium mb-2">What you can do with {provider.name}:</p>
              <div className="flex flex-wrap gap-2">
                {provider.features.map((feature) => (
                  <Badge key={feature} variant="secondary" className="text-xs">
                    {feature}
                  </Badge>
                ))}
              </div>
            </div>
          </>
        )}
      </DialogContent>
    </Dialog>
  );
}
