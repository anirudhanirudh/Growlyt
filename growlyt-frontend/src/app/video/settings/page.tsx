'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Badge } from '@/components/ui/badge';
import { Switch } from '@/components/ui/switch';
import { Skeleton } from '@/components/ui/skeleton';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { PageLayout } from '@/components/layouts/page-layout';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Accordion,
  AccordionContent,
  AccordionItem,
  AccordionTrigger,
} from '@/components/ui/accordion';
import {
  Settings,
  Cpu,
  Cloud,
  DollarSign,
  Server,
  Check,
  X,
  AlertCircle,
  ExternalLink,
  Key,
  RefreshCcw,
  Zap,
  Volume2,
  Users,
  Video,
  Shield,
  Info,
} from 'lucide-react';
import {
  useAiProviders,
  useTestProvider,
  useSetActiveProvider,
} from '@/hooks/useVideo';

const PROVIDER_TIERS = [
  {
    id: 'LOCAL_DEV',
    name: 'Local Development',
    description: 'Run models locally for development and testing',
    icon: Cpu,
    color: 'text-gray-600',
    bgColor: 'bg-gray-100 dark:bg-gray-800',
  },
  {
    id: 'FREE_CLOUD',
    name: 'Free Cloud',
    description: 'Free tier cloud providers with rate limits',
    icon: Cloud,
    color: 'text-blue-600',
    bgColor: 'bg-blue-100 dark:bg-blue-900/30',
  },
  {
    id: 'PAY_PER_USE',
    name: 'Pay Per Use',
    description: 'Commercial APIs charged per generation',
    icon: DollarSign,
    color: 'text-green-600',
    bgColor: 'bg-green-100 dark:bg-green-900/30',
  },
  {
    id: 'SELF_HOSTED',
    name: 'Self Hosted',
    description: 'Deploy models on your own infrastructure',
    icon: Server,
    color: 'text-purple-600',
    bgColor: 'bg-purple-100 dark:bg-purple-900/30',
  },
];

const CAPABILITY_ICONS: Record<string, typeof Video> = {
  TTS: Volume2,
  AVATAR: Users,
  VIDEO_GENERATION: Video,
  LIP_SYNC: Zap,
};

export default function VideoSettingsPage() {
  const [activeTab, setActiveTab] = useState('providers');
  const [selectedProvider, setSelectedProvider] = useState<string | null>(null);
  const [showConfigModal, setShowConfigModal] = useState(false);
  const [configValues, setConfigValues] = useState<Record<string, string>>({});

  const { data: providers, isLoading } = useAiProviders();
  const testProvider = useTestProvider();
  const setActiveProvider = useSetActiveProvider();

  const providersByTier = providers?.reduce(
    (acc, provider) => {
      const tier = provider.tier || 'FREE_CLOUD';
      if (!acc[tier]) acc[tier] = [];
      acc[tier].push(provider);
      return acc;
    },
    {} as Record<string, typeof providers>
  );

  const handleTestProvider = async (providerId: string) => {
    await testProvider.mutateAsync(providerId);
  };

  const handleSetActive = async (providerId: string, capability: string) => {
    await setActiveProvider.mutateAsync({ providerId, capability });
  };

  const getStatusBadge = (status: string) => {
    switch (status) {
      case 'ACTIVE':
        return <Badge className="bg-green-500">Active</Badge>;
      case 'INACTIVE':
        return <Badge variant="secondary">Inactive</Badge>;
      case 'ERROR':
        return <Badge variant="destructive">Error</Badge>;
      case 'RATE_LIMITED':
        return <Badge className="bg-yellow-500">Rate Limited</Badge>;
      default:
        return <Badge variant="outline">{status}</Badge>;
    }
  };

  return (
    <PageLayout
      title="Video Settings"
      description="Configure AI providers and video generation settings"
    >
      <Tabs value={activeTab} onValueChange={setActiveTab}>
        <TabsList>
          <TabsTrigger value="providers" className="gap-2">
            <Cpu className="h-4 w-4" />
            AI Providers
          </TabsTrigger>
          <TabsTrigger value="defaults" className="gap-2">
            <Settings className="h-4 w-4" />
            Defaults
          </TabsTrigger>
          <TabsTrigger value="security" className="gap-2">
            <Shield className="h-4 w-4" />
            Security
          </TabsTrigger>
        </TabsList>

        <TabsContent value="providers" className="space-y-6 mt-6">
          {/* Provider Tier Overview */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            className="grid gap-4 md:grid-cols-4"
          >
            {PROVIDER_TIERS.map((tier) => {
              const tierProviders = providersByTier?.[tier.id] || [];
              const activeCount = tierProviders.filter((p) => p.status === 'ACTIVE').length;
              return (
                <Card key={tier.id} className={`${tier.bgColor} border-0`}>
                  <CardContent className="p-4">
                    <div className="flex items-center gap-3">
                      <tier.icon className={`h-5 w-5 ${tier.color}`} />
                      <div>
                        <p className="font-medium">{tier.name}</p>
                        <p className="text-xs text-muted-foreground">
                          {activeCount}/{tierProviders.length} active
                        </p>
                      </div>
                    </div>
                  </CardContent>
                </Card>
              );
            })}
          </motion.div>

          {/* Provider List by Tier */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 }}
          >
            {isLoading ? (
              <div className="space-y-4">
                {Array.from({ length: 3 }).map((_, i) => (
                  <Card key={i}>
                    <CardContent className="p-6">
                      <Skeleton className="h-6 w-48 mb-4" />
                      <div className="space-y-3">
                        <Skeleton className="h-20 w-full" />
                        <Skeleton className="h-20 w-full" />
                      </div>
                    </CardContent>
                  </Card>
                ))}
              </div>
            ) : (
              <Accordion type="multiple" className="space-y-4" defaultValue={['FREE_CLOUD', 'PAY_PER_USE']}>
                {PROVIDER_TIERS.map((tier) => {
                  const tierProviders = providersByTier?.[tier.id] || [];
                  if (tierProviders.length === 0) return null;

                  return (
                    <AccordionItem key={tier.id} value={tier.id} className="border rounded-lg">
                      <AccordionTrigger className="px-6 hover:no-underline">
                        <div className="flex items-center gap-3">
                          <tier.icon className={`h-5 w-5 ${tier.color}`} />
                          <div className="text-left">
                            <p className="font-medium">{tier.name}</p>
                            <p className="text-xs text-muted-foreground font-normal">
                              {tier.description}
                            </p>
                          </div>
                        </div>
                      </AccordionTrigger>
                      <AccordionContent className="px-6 pb-4">
                        <div className="space-y-3">
                          {tierProviders.map((provider) => (
                            <Card key={provider.id} className="border">
                              <CardContent className="p-4">
                                <div className="flex items-start justify-between">
                                  <div className="flex-1">
                                    <div className="flex items-center gap-2 mb-2">
                                      <h4 className="font-medium">{provider.name}</h4>
                                      {getStatusBadge(provider.status || 'INACTIVE')}
                                      {provider.isDefault && (
                                        <Badge variant="outline" className="text-xs">
                                          Default
                                        </Badge>
                                      )}
                                    </div>
                                    <p className="text-sm text-muted-foreground mb-3">
                                      {provider.description || `${provider.name} AI provider`}
                                    </p>
                                    <div className="flex items-center gap-2 flex-wrap">
                                      {provider.capabilities?.map((cap) => {
                                        const Icon = CAPABILITY_ICONS[cap] || Zap;
                                        return (
                                          <Badge
                                            key={cap}
                                            variant="secondary"
                                            className="gap-1 text-xs"
                                          >
                                            <Icon className="h-3 w-3" />
                                            {cap.replace('_', ' ')}
                                          </Badge>
                                        );
                                      })}
                                    </div>
                                    {provider.rateLimitInfo && (
                                      <p className="text-xs text-muted-foreground mt-2">
                                        Rate limit: {provider.rateLimitInfo}
                                      </p>
                                    )}
                                  </div>
                                  <div className="flex items-center gap-2">
                                    <Button
                                      variant="outline"
                                      size="sm"
                                      onClick={() => handleTestProvider(provider.id)}
                                      disabled={testProvider.isPending}
                                    >
                                      <RefreshCcw
                                        className={`h-3 w-3 mr-1 ${testProvider.isPending ? 'animate-spin' : ''}`}
                                      />
                                      Test
                                    </Button>
                                    <Dialog>
                                      <DialogTrigger asChild>
                                        <Button variant="outline" size="sm">
                                          <Key className="h-3 w-3 mr-1" />
                                          Configure
                                        </Button>
                                      </DialogTrigger>
                                      <DialogContent>
                                        <DialogHeader>
                                          <DialogTitle>Configure {provider.name}</DialogTitle>
                                          <DialogDescription>
                                            Enter API credentials and settings
                                          </DialogDescription>
                                        </DialogHeader>
                                        <div className="space-y-4 py-4">
                                          <div className="space-y-2">
                                            <Label htmlFor="api-key">API Key</Label>
                                            <Input
                                              id="api-key"
                                              type="password"
                                              placeholder="Enter your API key"
                                              value={configValues.apiKey || ''}
                                              onChange={(e) =>
                                                setConfigValues({
                                                  ...configValues,
                                                  apiKey: e.target.value,
                                                })
                                              }
                                            />
                                          </div>
                                          {provider.tier === 'SELF_HOSTED' && (
                                            <div className="space-y-2">
                                              <Label htmlFor="endpoint">Endpoint URL</Label>
                                              <Input
                                                id="endpoint"
                                                placeholder="https://your-server.com/api"
                                                value={configValues.endpoint || ''}
                                                onChange={(e) =>
                                                  setConfigValues({
                                                    ...configValues,
                                                    endpoint: e.target.value,
                                                  })
                                                }
                                              />
                                            </div>
                                          )}
                                          <div className="flex items-center justify-between">
                                            <Label htmlFor="enabled">Enable Provider</Label>
                                            <Switch id="enabled" defaultChecked />
                                          </div>
                                        </div>
                                        <DialogFooter>
                                          <Button variant="outline">Cancel</Button>
                                          <Button>Save Configuration</Button>
                                        </DialogFooter>
                                      </DialogContent>
                                    </Dialog>
                                  </div>
                                </div>
                              </CardContent>
                            </Card>
                          ))}
                        </div>
                      </AccordionContent>
                    </AccordionItem>
                  );
                })}
              </Accordion>
            )}
          </motion.div>

          {/* Provider Priority Info */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.2 }}
          >
            <Card className="bg-gradient-to-br from-blue-50 to-indigo-50 dark:from-blue-950/30 dark:to-indigo-950/30 border-0">
              <CardContent className="p-6">
                <div className="flex items-start gap-4">
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-blue-500 text-white flex-shrink-0">
                    <Info className="h-5 w-5" />
                  </div>
                  <div>
                    <h3 className="font-semibold mb-2">Provider Priority System</h3>
                    <p className="text-sm text-muted-foreground mb-3">
                      Growlyt automatically selects the best available provider based on your
                      preferences and availability. The system will fallback through tiers in this
                      order:
                    </p>
                    <div className="flex items-center gap-2 text-sm">
                      <Badge>1. Your Default</Badge>
                      <span>→</span>
                      <Badge variant="secondary">2. Free Cloud</Badge>
                      <span>→</span>
                      <Badge variant="secondary">3. Pay Per Use</Badge>
                      <span>→</span>
                      <Badge variant="secondary">4. Self Hosted</Badge>
                    </div>
                  </div>
                </div>
              </CardContent>
            </Card>
          </motion.div>
        </TabsContent>

        <TabsContent value="defaults" className="space-y-6 mt-6">
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
          >
            <Card>
              <CardHeader>
                <CardTitle>Default Video Settings</CardTitle>
                <CardDescription>
                  Configure default settings for new video projects
                </CardDescription>
              </CardHeader>
              <CardContent className="space-y-6">
                <div className="grid gap-6 md:grid-cols-2">
                  <div className="space-y-2">
                    <Label>Default Video Format</Label>
                    <Select defaultValue="LANDSCAPE">
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="LANDSCAPE">Landscape (16:9)</SelectItem>
                        <SelectItem value="PORTRAIT">Portrait (9:16)</SelectItem>
                        <SelectItem value="SQUARE">Square (1:1)</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                  <div className="space-y-2">
                    <Label>Default Resolution</Label>
                    <Select defaultValue="1080p">
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="720p">720p (HD)</SelectItem>
                        <SelectItem value="1080p">1080p (Full HD)</SelectItem>
                        <SelectItem value="4k">4K (Ultra HD)</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                  <div className="space-y-2">
                    <Label>Default TTS Voice</Label>
                    <Select defaultValue="default">
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="default">System Default</SelectItem>
                        <SelectItem value="male_1">Professional Male</SelectItem>
                        <SelectItem value="female_1">Professional Female</SelectItem>
                        <SelectItem value="custom">Custom Voice</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                  <div className="space-y-2">
                    <Label>Default Avatar</Label>
                    <Select defaultValue="none">
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="none">No Avatar</SelectItem>
                        <SelectItem value="stock_1">Stock Avatar 1</SelectItem>
                        <SelectItem value="stock_2">Stock Avatar 2</SelectItem>
                        <SelectItem value="custom">Custom Avatar</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                </div>

                <div className="border-t pt-6 space-y-4">
                  <h4 className="font-medium">Generation Settings</h4>
                  <div className="space-y-4">
                    <div className="flex items-center justify-between">
                      <div>
                        <Label>Auto-generate Captions</Label>
                        <p className="text-sm text-muted-foreground">
                          Automatically add captions to generated videos
                        </p>
                      </div>
                      <Switch defaultChecked />
                    </div>
                    <div className="flex items-center justify-between">
                      <div>
                        <Label>Enable Background Music</Label>
                        <p className="text-sm text-muted-foreground">
                          Add royalty-free background music by default
                        </p>
                      </div>
                      <Switch />
                    </div>
                    <div className="flex items-center justify-between">
                      <div>
                        <Label>Auto-optimize for Platforms</Label>
                        <p className="text-sm text-muted-foreground">
                          Automatically adjust settings based on target platform
                        </p>
                      </div>
                      <Switch defaultChecked />
                    </div>
                  </div>
                </div>

                <div className="flex justify-end">
                  <Button>Save Defaults</Button>
                </div>
              </CardContent>
            </Card>
          </motion.div>

          {/* Short-Form Defaults */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 }}
          >
            <Card>
              <CardHeader>
                <CardTitle>Short-Form Video Defaults</CardTitle>
                <CardDescription>
                  Settings for TikTok, Reels, and Shorts generation
                </CardDescription>
              </CardHeader>
              <CardContent className="space-y-6">
                <div className="grid gap-6 md:grid-cols-2">
                  <div className="space-y-2">
                    <Label>Default Duration</Label>
                    <Select defaultValue="30">
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="15">15 seconds</SelectItem>
                        <SelectItem value="30">30 seconds</SelectItem>
                        <SelectItem value="60">60 seconds</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                  <div className="space-y-2">
                    <Label>Default Platforms</Label>
                    <Select defaultValue="all">
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="all">All Platforms</SelectItem>
                        <SelectItem value="tiktok">TikTok Only</SelectItem>
                        <SelectItem value="reels">Instagram Reels Only</SelectItem>
                        <SelectItem value="shorts">YouTube Shorts Only</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                </div>

                <div className="space-y-4">
                  <div className="flex items-center justify-between">
                    <div>
                      <Label>Auto-add Trending Sounds</Label>
                      <p className="text-sm text-muted-foreground">
                        Suggest trending audio for short-form content
                      </p>
                    </div>
                    <Switch />
                  </div>
                  <div className="flex items-center justify-between">
                    <div>
                      <Label>Hook Optimization</Label>
                      <p className="text-sm text-muted-foreground">
                        AI-optimize hooks for better engagement
                      </p>
                    </div>
                    <Switch defaultChecked />
                  </div>
                </div>

                <div className="flex justify-end">
                  <Button>Save Settings</Button>
                </div>
              </CardContent>
            </Card>
          </motion.div>
        </TabsContent>

        <TabsContent value="security" className="space-y-6 mt-6">
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
          >
            <Card>
              <CardHeader>
                <CardTitle>API Key Management</CardTitle>
                <CardDescription>
                  Manage API keys for third-party integrations
                </CardDescription>
              </CardHeader>
              <CardContent className="space-y-4">
                <div className="flex items-center justify-between p-4 border rounded-lg">
                  <div className="flex items-center gap-3">
                    <Key className="h-5 w-5 text-muted-foreground" />
                    <div>
                      <p className="font-medium">ElevenLabs API</p>
                      <p className="text-sm text-muted-foreground">
                        Connected on Jan 10, 2025
                      </p>
                    </div>
                  </div>
                  <div className="flex items-center gap-2">
                    <Badge className="bg-green-500">Connected</Badge>
                    <Button variant="outline" size="sm">
                      Update
                    </Button>
                  </div>
                </div>
                <div className="flex items-center justify-between p-4 border rounded-lg">
                  <div className="flex items-center gap-3">
                    <Key className="h-5 w-5 text-muted-foreground" />
                    <div>
                      <p className="font-medium">HeyGen API</p>
                      <p className="text-sm text-muted-foreground">Not configured</p>
                    </div>
                  </div>
                  <div className="flex items-center gap-2">
                    <Badge variant="secondary">Not Connected</Badge>
                    <Button variant="outline" size="sm">
                      Connect
                    </Button>
                  </div>
                </div>
                <div className="flex items-center justify-between p-4 border rounded-lg">
                  <div className="flex items-center gap-3">
                    <Key className="h-5 w-5 text-muted-foreground" />
                    <div>
                      <p className="font-medium">RunwayML API</p>
                      <p className="text-sm text-muted-foreground">Not configured</p>
                    </div>
                  </div>
                  <div className="flex items-center gap-2">
                    <Badge variant="secondary">Not Connected</Badge>
                    <Button variant="outline" size="sm">
                      Connect
                    </Button>
                  </div>
                </div>
              </CardContent>
            </Card>
          </motion.div>

          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 }}
          >
            <Card>
              <CardHeader>
                <CardTitle>Data & Privacy</CardTitle>
                <CardDescription>Control how your data is processed and stored</CardDescription>
              </CardHeader>
              <CardContent className="space-y-4">
                <div className="flex items-center justify-between">
                  <div>
                    <Label>Store Generated Videos</Label>
                    <p className="text-sm text-muted-foreground">
                      Keep copies of generated videos on Growlyt servers
                    </p>
                  </div>
                  <Switch defaultChecked />
                </div>
                <div className="flex items-center justify-between">
                  <div>
                    <Label>Analytics Data Collection</Label>
                    <p className="text-sm text-muted-foreground">
                      Collect anonymous usage data to improve the service
                    </p>
                  </div>
                  <Switch defaultChecked />
                </div>
                <div className="flex items-center justify-between">
                  <div>
                    <Label>Voice Data Retention</Label>
                    <p className="text-sm text-muted-foreground">
                      Store voice samples for faster future generation
                    </p>
                  </div>
                  <Switch defaultChecked />
                </div>
                <div className="border-t pt-4 mt-4">
                  <Button variant="destructive" size="sm">
                    Delete All My Data
                  </Button>
                </div>
              </CardContent>
            </Card>
          </motion.div>
        </TabsContent>
      </Tabs>
    </PageLayout>
  );
}
