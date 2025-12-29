'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import {
  Plug,
  RefreshCw,
  Settings,
  CheckCircle,
  AlertCircle,
  ArrowRight,
  Zap,
  Crown,
  Search,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Badge } from '@/components/ui/badge';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Skeleton } from '@/components/ui/skeleton';
import { toast } from 'sonner';
import {
  useIntegrationCatalog,
  useConnectedIntegrations,
  useDisconnectIntegration,
  useTriggerSync,
} from '@/hooks/integrations';
import { IntegrationConfigModal } from '@/components/integrations/IntegrationConfigModal';
import { ConnectIntegrationModal } from '@/components/integrations/ConnectIntegrationModal';
import type { Integration, IntegrationInfo } from '@/types/integrations';

const container = {
  hidden: { opacity: 0 },
  show: {
    opacity: 1,
    transition: { staggerChildren: 0.1 },
  },
};

const item = {
  hidden: { opacity: 0, y: 20 },
  show: { opacity: 1, y: 0 },
};

export default function IntegrationsPage() {
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('all');
  const [configModalOpen, setConfigModalOpen] = useState(false);
  const [connectModalOpen, setConnectModalOpen] = useState(false);
  const [selectedIntegration, setSelectedIntegration] = useState<Integration | null>(null);
  const [selectedProvider, setSelectedProvider] = useState<IntegrationInfo | null>(null);

  const { data: catalog, isLoading: catalogLoading } = useIntegrationCatalog();
  const { data: connected, isLoading: connectedLoading } = useConnectedIntegrations();
  const disconnectMutation = useDisconnectIntegration();
  const syncMutation = useTriggerSync();

  const handleConnect = (integration: IntegrationInfo) => {
    setSelectedProvider(integration);
    setConnectModalOpen(true);
  };

  const handleConfigure = (integration: Integration) => {
    setSelectedIntegration(integration);
    setConfigModalOpen(true);
  };

  const handleSync = (integrationId: string) => {
    syncMutation.mutate({ id: integrationId });
  };

  const handleDisconnect = (integrationId: string) => {
    if (confirm('Are you sure you want to disconnect this integration?')) {
      disconnectMutation.mutate(integrationId);
    }
  };

  // Filter integrations based on search and category
  const filteredCategories = catalog?.categories.filter((cat) => {
    if (selectedCategory !== 'all' && cat.key !== selectedCategory) {
      return false;
    }
    return true;
  });

  const filteredIntegrations = filteredCategories?.flatMap((cat) =>
    cat.integrations.filter((int) =>
      int.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
      int.description.toLowerCase().includes(searchQuery.toLowerCase())
    )
  );

  const isLoading = catalogLoading || connectedLoading;

  return (
    <div className="container mx-auto py-8 px-4 max-w-7xl">
      <motion.div initial="hidden" animate="show" variants={container}>
        {/* Header */}
        <motion.div variants={item} className="mb-8">
          <div className="flex items-center gap-3 mb-2">
            <div className="p-2 bg-primary/10 rounded-lg">
              <Plug className="h-6 w-6 text-primary" />
            </div>
            <h1 className="text-3xl font-bold">Integrations</h1>
          </div>
          <p className="text-muted-foreground">
            Connect Growlyt with your favorite tools and services
          </p>
        </motion.div>

        {/* Connected Integrations Summary */}
        {connected && connected.length > 0 && (
          <motion.div variants={item} className="mb-8">
            <Card>
              <CardHeader>
                <div className="flex items-center justify-between">
                  <div>
                    <CardTitle className="text-lg">Connected Integrations</CardTitle>
                    <CardDescription>
                      {connected.length} integration{connected.length !== 1 ? 's' : ''} connected
                    </CardDescription>
                  </div>
                  <Badge variant="secondary" className="text-sm">
                    <CheckCircle className="h-3 w-3 mr-1" />
                    Active
                  </Badge>
                </div>
              </CardHeader>
              <CardContent>
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                  {connected.map((integration) => (
                    <motion.div
                      key={integration.id}
                      className="flex items-center justify-between p-4 border rounded-lg hover:border-primary/50 transition-colors"
                      whileHover={{ scale: 1.01 }}
                    >
                      <div className="flex items-center gap-3">
                        <div className="w-10 h-10 bg-muted rounded-lg flex items-center justify-center">
                          <Plug className="h-5 w-5" />
                        </div>
                        <div>
                          <p className="font-medium">{integration.name}</p>
                          <div className="flex items-center gap-2 text-sm text-muted-foreground">
                            {integration.status === 'active' ? (
                              <span className="flex items-center text-green-600">
                                <CheckCircle className="h-3 w-3 mr-1" /> Active
                              </span>
                            ) : (
                              <span className="flex items-center text-amber-600">
                                <AlertCircle className="h-3 w-3 mr-1" /> {integration.status}
                              </span>
                            )}
                          </div>
                        </div>
                      </div>
                      <div className="flex items-center gap-2">
                        <Button
                          variant="ghost"
                          size="icon"
                          onClick={() => handleSync(integration.id)}
                          disabled={syncMutation.isPending}
                        >
                          <RefreshCw
                            className={`h-4 w-4 ${syncMutation.isPending ? 'animate-spin' : ''}`}
                          />
                        </Button>
                        <Button
                          variant="ghost"
                          size="icon"
                          onClick={() => handleConfigure(integration)}
                        >
                          <Settings className="h-4 w-4" />
                        </Button>
                      </div>
                    </motion.div>
                  ))}
                </div>
              </CardContent>
            </Card>
          </motion.div>
        )}

        {/* Search and Filter */}
        <motion.div variants={item} className="mb-6 flex flex-col md:flex-row gap-4">
          <div className="relative flex-1">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
            <Input
              placeholder="Search integrations..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className="pl-10"
            />
          </div>
          <Tabs value={selectedCategory} onValueChange={setSelectedCategory}>
            <TabsList>
              <TabsTrigger value="all">All</TabsTrigger>
              {catalog?.categories.map((cat) => (
                <TabsTrigger key={cat.key} value={cat.key}>
                  {cat.name}
                </TabsTrigger>
              ))}
            </TabsList>
          </Tabs>
        </motion.div>

        {/* Integration Grid */}
        {isLoading ? (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {[...Array(6)].map((_, i) => (
              <Card key={i}>
                <CardContent className="p-6">
                  <Skeleton className="h-12 w-12 rounded-lg mb-4" />
                  <Skeleton className="h-6 w-3/4 mb-2" />
                  <Skeleton className="h-4 w-full mb-4" />
                  <Skeleton className="h-10 w-full" />
                </CardContent>
              </Card>
            ))}
          </div>
        ) : (
          <motion.div
            variants={container}
            initial="hidden"
            animate="show"
            className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6"
          >
            {filteredIntegrations?.map((integration) => (
              <motion.div key={integration.provider} variants={item}>
                <Card className="h-full hover:shadow-lg transition-shadow">
                  <CardContent className="p-6">
                    <div className="flex items-start justify-between mb-4">
                      <div className="w-12 h-12 bg-gradient-to-br from-primary/10 to-primary/5 rounded-lg flex items-center justify-center">
                        <Plug className="h-6 w-6 text-primary" />
                      </div>
                      <div className="flex items-center gap-2">
                        {integration.isPremium && (
                          <Badge variant="outline" className="text-amber-600 border-amber-300">
                            <Crown className="h-3 w-3 mr-1" />
                            Premium
                          </Badge>
                        )}
                        {integration.isConnected && (
                          <Badge variant="secondary" className="text-green-600">
                            <CheckCircle className="h-3 w-3 mr-1" />
                            Connected
                          </Badge>
                        )}
                      </div>
                    </div>

                    <h3 className="text-lg font-semibold mb-1">{integration.name}</h3>
                    <p className="text-sm text-muted-foreground mb-4">{integration.description}</p>

                    <div className="flex flex-wrap gap-1 mb-4">
                      {integration.features.slice(0, 3).map((feature) => (
                        <Badge key={feature} variant="outline" className="text-xs">
                          {feature}
                        </Badge>
                      ))}
                      {integration.features.length > 3 && (
                        <Badge variant="outline" className="text-xs">
                          +{integration.features.length - 3} more
                        </Badge>
                      )}
                    </div>

                    {integration.isConnected ? (
                      <div className="flex gap-2">
                        <Button
                          variant="outline"
                          className="flex-1"
                          onClick={() => {
                            const connectedInt = connected?.find(
                              (c) => c.provider === integration.provider
                            );
                            if (connectedInt) handleConfigure(connectedInt);
                          }}
                        >
                          <Settings className="h-4 w-4 mr-2" />
                          Configure
                        </Button>
                        <Button
                          variant="ghost"
                          onClick={() => {
                            const connectedInt = connected?.find(
                              (c) => c.provider === integration.provider
                            );
                            if (connectedInt) handleDisconnect(connectedInt.id);
                          }}
                        >
                          Disconnect
                        </Button>
                      </div>
                    ) : (
                      <Button
                        className="w-full group"
                        onClick={() => handleConnect(integration)}
                        disabled={integration.isPremium}
                      >
                        {integration.isPremium ? (
                          'Upgrade to Connect'
                        ) : (
                          <>
                            Connect
                            <ArrowRight className="ml-2 h-4 w-4 group-hover:translate-x-1 transition-transform" />
                          </>
                        )}
                      </Button>
                    )}
                  </CardContent>
                </Card>
              </motion.div>
            ))}
          </motion.div>
        )}

        {filteredIntegrations?.length === 0 && !isLoading && (
          <Card className="py-12">
            <CardContent className="flex flex-col items-center justify-center text-center">
              <div className="w-16 h-16 bg-muted rounded-full flex items-center justify-center mb-4">
                <Search className="h-8 w-8 text-muted-foreground" />
              </div>
              <h3 className="text-lg font-semibold mb-2">No integrations found</h3>
              <p className="text-muted-foreground mb-4">
                Try adjusting your search or filter criteria
              </p>
              <Button variant="outline" onClick={() => {
                setSearchQuery('');
                setSelectedCategory('all');
              }}>
                Clear filters
              </Button>
            </CardContent>
          </Card>
        )}
      </motion.div>

      {/* Modals */}
      {selectedIntegration && (
        <IntegrationConfigModal
          open={configModalOpen}
          onOpenChange={setConfigModalOpen}
          integration={selectedIntegration}
        />
      )}

      {selectedProvider && (
        <ConnectIntegrationModal
          open={connectModalOpen}
          onOpenChange={setConnectModalOpen}
          provider={selectedProvider}
        />
      )}
    </div>
  );
}
