'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { PageLayout } from '@/components/layouts/page-layout';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
  DialogFooter,
} from '@/components/ui/dialog';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '@/components/ui/alert-dialog';
import {
  Users,
  Plus,
  Search,
  MoreVertical,
  Trash2,
  Edit,
  Copy,
  Sparkles,
  Target,
  UserPlus,
  Lightbulb,
  Loader2,
  Globe,
  Calendar,
  Tag,
  TrendingUp,
  RefreshCw,
} from 'lucide-react';
import { useRouter } from 'next/navigation';
import {
  useAdAudiences,
  useCreateAdAudience,
  useDeleteAdAudience,
  useCreateLookalikeAudience,
  useSuggestAudiences,
} from '@/hooks/useAds';
import type { AdAudience, CreateAudienceRequest, AudienceType } from '@/types/ads';

export default function AudiencesPage() {
  const router = useRouter();
  const [search, setSearch] = useState('');
  const [typeFilter, setTypeFilter] = useState<string>('all');
  const [createDialogOpen, setCreateDialogOpen] = useState(false);
  const [suggestDialogOpen, setSuggestDialogOpen] = useState(false);
  const [deleteDialogOpen, setDeleteDialogOpen] = useState(false);
  const [lookalikeDialogOpen, setLookalikeDialogOpen] = useState(false);
  const [selectedAudience, setSelectedAudience] = useState<AdAudience | null>(null);

  const [createForm, setCreateForm] = useState<CreateAudienceRequest>({
    name: '',
    description: '',
    type: 'CUSTOM',
    definition: {
      locations: [],
      ageMin: 18,
      ageMax: 65,
      genders: [],
      interests: [],
    },
    tags: [],
  });

  const [suggestForm, setSuggestForm] = useState({
    businessType: '',
    targetMarket: '',
  });

  const { data: audiencesData, isLoading } = useAdAudiences({
    type: typeFilter !== 'all' ? typeFilter : undefined,
    search: search || undefined,
    size: 20,
  });

  const createMutation = useCreateAdAudience();
  const deleteMutation = useDeleteAdAudience();
  const lookalikeMutation = useCreateLookalikeAudience();
  const suggestMutation = useSuggestAudiences();

  const audiences = audiencesData?.content || [];

  const typeColors: Record<string, string> = {
    CUSTOM: 'bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-400',
    LOOKALIKE: 'bg-purple-100 text-purple-700 dark:bg-purple-900/30 dark:text-purple-400',
    SAVED: 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400',
    INTEREST: 'bg-orange-100 text-orange-700 dark:bg-orange-900/30 dark:text-orange-400',
    RETARGETING: 'bg-rose-100 text-rose-700 dark:bg-rose-900/30 dark:text-rose-400',
  };

  const formatSize = (size?: number) => {
    if (!size) return 'N/A';
    if (size >= 1000000) return `${(size / 1000000).toFixed(1)}M`;
    if (size >= 1000) return `${(size / 1000).toFixed(0)}K`;
    return size.toLocaleString();
  };

  const handleCreate = async () => {
    await createMutation.mutateAsync(createForm);
    setCreateDialogOpen(false);
    setCreateForm({
      name: '',
      description: '',
      type: 'CUSTOM',
      definition: { locations: [], ageMin: 18, ageMax: 65, genders: [], interests: [] },
      tags: [],
    });
  };

  const handleDelete = async () => {
    if (selectedAudience) {
      await deleteMutation.mutateAsync(selectedAudience.id);
      setDeleteDialogOpen(false);
      setSelectedAudience(null);
    }
  };

  const handleCreateLookalike = async () => {
    if (selectedAudience) {
      await lookalikeMutation.mutateAsync({
        audienceId: selectedAudience.id,
        percentage: 1,
      });
      setLookalikeDialogOpen(false);
      setSelectedAudience(null);
    }
  };

  const handleSuggest = async () => {
    await suggestMutation.mutateAsync(suggestForm);
  };

  return (
    <PageLayout
      title="Audience Builder"
      description="Create and manage target audiences for your ad campaigns"
      actions={
        <div className="flex gap-2">
          <Dialog open={suggestDialogOpen} onOpenChange={setSuggestDialogOpen}>
            <DialogTrigger asChild>
              <Button variant="outline" className="gap-2">
                <Lightbulb className="h-4 w-4" />
                AI Suggestions
              </Button>
            </DialogTrigger>
            <DialogContent>
              <DialogHeader>
                <DialogTitle className="flex items-center gap-2">
                  <Sparkles className="h-5 w-5 text-yellow-500" />
                  AI Audience Suggestions
                </DialogTitle>
                <DialogDescription>
                  Let AI suggest optimal audiences based on your business
                </DialogDescription>
              </DialogHeader>
              <div className="space-y-4 py-4">
                <div className="space-y-2">
                  <Label>Business Type</Label>
                  <Input
                    placeholder="e.g., SaaS, E-commerce, B2B Services..."
                    value={suggestForm.businessType}
                    onChange={(e) =>
                      setSuggestForm({ ...suggestForm, businessType: e.target.value })
                    }
                  />
                </div>
                <div className="space-y-2">
                  <Label>Target Market</Label>
                  <Input
                    placeholder="e.g., Small businesses, Enterprise, Consumers..."
                    value={suggestForm.targetMarket}
                    onChange={(e) =>
                      setSuggestForm({ ...suggestForm, targetMarket: e.target.value })
                    }
                  />
                </div>

                {suggestMutation.data && suggestMutation.data.length > 0 && (
                  <div className="space-y-2 pt-4 border-t">
                    <Label>Suggested Audiences</Label>
                    <div className="space-y-2">
                      {suggestMutation.data.map((audience) => (
                        <div
                          key={audience.id}
                          className="p-3 rounded-lg bg-muted flex items-center justify-between"
                        >
                          <div>
                            <p className="font-medium">{audience.name}</p>
                            <p className="text-sm text-muted-foreground">
                              {formatSize(audience.estimatedSize)} potential reach
                            </p>
                          </div>
                          <Button size="sm" variant="outline">
                            <Plus className="h-4 w-4 mr-1" />
                            Use
                          </Button>
                        </div>
                      ))}
                    </div>
                  </div>
                )}
              </div>
              <DialogFooter>
                <Button variant="outline" onClick={() => setSuggestDialogOpen(false)}>
                  Close
                </Button>
                <Button
                  onClick={handleSuggest}
                  disabled={suggestMutation.isPending || !suggestForm.businessType}
                  className="gap-2"
                >
                  {suggestMutation.isPending ? (
                    <>
                      <Loader2 className="h-4 w-4 animate-spin" />
                      Generating...
                    </>
                  ) : (
                    <>
                      <Sparkles className="h-4 w-4" />
                      Get Suggestions
                    </>
                  )}
                </Button>
              </DialogFooter>
            </DialogContent>
          </Dialog>

          <Dialog open={createDialogOpen} onOpenChange={setCreateDialogOpen}>
            <DialogTrigger asChild>
              <Button className="gap-2 bg-gradient-to-r from-emerald-500 to-teal-500 hover:from-emerald-600 hover:to-teal-600">
                <Plus className="h-4 w-4" />
                Create Audience
              </Button>
            </DialogTrigger>
            <DialogContent className="max-w-2xl">
              <DialogHeader>
                <DialogTitle>Create New Audience</DialogTitle>
                <DialogDescription>
                  Define a target audience for your ad campaigns
                </DialogDescription>
              </DialogHeader>
              <div className="space-y-4 py-4">
                <div className="grid gap-4 md:grid-cols-2">
                  <div className="space-y-2">
                    <Label>Audience Name</Label>
                    <Input
                      placeholder="e.g., High-intent buyers"
                      value={createForm.name}
                      onChange={(e) => setCreateForm({ ...createForm, name: e.target.value })}
                    />
                  </div>
                  <div className="space-y-2">
                    <Label>Type</Label>
                    <Select
                      value={createForm.type}
                      onValueChange={(v) =>
                        setCreateForm({ ...createForm, type: v as AudienceType })
                      }
                    >
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="CUSTOM">Custom Audience</SelectItem>
                        <SelectItem value="INTEREST">Interest-Based</SelectItem>
                        <SelectItem value="RETARGETING">Retargeting</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                </div>

                <div className="space-y-2">
                  <Label>Description</Label>
                  <Textarea
                    placeholder="Describe this audience segment..."
                    value={createForm.description}
                    onChange={(e) => setCreateForm({ ...createForm, description: e.target.value })}
                    rows={2}
                  />
                </div>

                <div className="grid gap-4 md:grid-cols-2">
                  <div className="space-y-2">
                    <Label>Age Range</Label>
                    <div className="flex items-center gap-2">
                      <Input
                        type="number"
                        placeholder="Min"
                        value={createForm.definition?.ageMin || 18}
                        onChange={(e) =>
                          setCreateForm({
                            ...createForm,
                            definition: {
                              ...createForm.definition,
                              ageMin: parseInt(e.target.value),
                            },
                          })
                        }
                        className="w-20"
                      />
                      <span className="text-muted-foreground">to</span>
                      <Input
                        type="number"
                        placeholder="Max"
                        value={createForm.definition?.ageMax || 65}
                        onChange={(e) =>
                          setCreateForm({
                            ...createForm,
                            definition: {
                              ...createForm.definition,
                              ageMax: parseInt(e.target.value),
                            },
                          })
                        }
                        className="w-20"
                      />
                    </div>
                  </div>
                  <div className="space-y-2">
                    <Label>Genders</Label>
                    <Select
                      value={createForm.definition?.genders?.join(',') || 'all'}
                      onValueChange={(v) =>
                        setCreateForm({
                          ...createForm,
                          definition: {
                            ...createForm.definition,
                            genders: v === 'all' ? [] : [v],
                          },
                        })
                      }
                    >
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="all">All Genders</SelectItem>
                        <SelectItem value="male">Male</SelectItem>
                        <SelectItem value="female">Female</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                </div>

                <div className="space-y-2">
                  <Label>Interests (comma-separated)</Label>
                  <Input
                    placeholder="e.g., technology, entrepreneurship, marketing"
                    value={createForm.definition?.interests?.join(', ') || ''}
                    onChange={(e) =>
                      setCreateForm({
                        ...createForm,
                        definition: {
                          ...createForm.definition,
                          interests: e.target.value.split(',').map((s) => s.trim()).filter(Boolean),
                        },
                      })
                    }
                  />
                </div>

                <div className="space-y-2">
                  <Label>Locations (comma-separated)</Label>
                  <Input
                    placeholder="e.g., United States, Canada, United Kingdom"
                    value={createForm.definition?.locations?.join(', ') || ''}
                    onChange={(e) =>
                      setCreateForm({
                        ...createForm,
                        definition: {
                          ...createForm.definition,
                          locations: e.target.value.split(',').map((s) => s.trim()).filter(Boolean),
                        },
                      })
                    }
                  />
                </div>
              </div>
              <DialogFooter>
                <Button variant="outline" onClick={() => setCreateDialogOpen(false)}>
                  Cancel
                </Button>
                <Button
                  onClick={handleCreate}
                  disabled={createMutation.isPending || !createForm.name}
                >
                  {createMutation.isPending ? (
                    <Loader2 className="h-4 w-4 animate-spin mr-2" />
                  ) : null}
                  Create Audience
                </Button>
              </DialogFooter>
            </DialogContent>
          </Dialog>
        </div>
      }
    >
      {/* Filters */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col sm:flex-row gap-4"
      >
        <div className="relative flex-1">
          <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            placeholder="Search audiences..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="pl-9"
          />
        </div>
        <Select value={typeFilter} onValueChange={setTypeFilter}>
          <SelectTrigger className="w-full sm:w-40">
            <SelectValue placeholder="Type" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="all">All Types</SelectItem>
            <SelectItem value="CUSTOM">Custom</SelectItem>
            <SelectItem value="LOOKALIKE">Lookalike</SelectItem>
            <SelectItem value="INTEREST">Interest</SelectItem>
            <SelectItem value="RETARGETING">Retargeting</SelectItem>
          </SelectContent>
        </Select>
      </motion.div>

      {/* Audiences Grid */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        {isLoading ? (
          <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
            {Array.from({ length: 6 }).map((_, i) => (
              <Card key={i}>
                <CardContent className="p-6">
                  <Skeleton className="h-6 w-32 mb-2" />
                  <Skeleton className="h-4 w-48 mb-4" />
                  <Skeleton className="h-8 w-24" />
                </CardContent>
              </Card>
            ))}
          </div>
        ) : audiences.length > 0 ? (
          <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
            {audiences.map((audience, index) => (
              <motion.div
                key={audience.id}
                initial={{ opacity: 0, scale: 0.95 }}
                animate={{ opacity: 1, scale: 1 }}
                transition={{ delay: index * 0.05 }}
              >
                <Card className="group hover:shadow-lg transition-all">
                  <CardContent className="p-6">
                    <div className="flex items-start justify-between mb-4">
                      <div className="flex items-center gap-3">
                        <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-gradient-to-br from-emerald-500 to-teal-500 text-white">
                          <Users className="h-5 w-5" />
                        </div>
                        <div>
                          <h3 className="font-semibold">{audience.name}</h3>
                          <Badge className={typeColors[audience.type]}>{audience.type}</Badge>
                        </div>
                      </div>
                      <DropdownMenu>
                        <DropdownMenuTrigger asChild>
                          <Button variant="ghost" size="icon-sm">
                            <MoreVertical className="h-4 w-4" />
                          </Button>
                        </DropdownMenuTrigger>
                        <DropdownMenuContent align="end">
                          <DropdownMenuItem>
                            <Edit className="h-4 w-4 mr-2" />
                            Edit
                          </DropdownMenuItem>
                          <DropdownMenuItem>
                            <Copy className="h-4 w-4 mr-2" />
                            Duplicate
                          </DropdownMenuItem>
                          <DropdownMenuItem
                            onClick={() => {
                              setSelectedAudience(audience);
                              setLookalikeDialogOpen(true);
                            }}
                          >
                            <UserPlus className="h-4 w-4 mr-2" />
                            Create Lookalike
                          </DropdownMenuItem>
                          <DropdownMenuSeparator />
                          <DropdownMenuItem
                            className="text-destructive"
                            onClick={() => {
                              setSelectedAudience(audience);
                              setDeleteDialogOpen(true);
                            }}
                          >
                            <Trash2 className="h-4 w-4 mr-2" />
                            Delete
                          </DropdownMenuItem>
                        </DropdownMenuContent>
                      </DropdownMenu>
                    </div>

                    {audience.description && (
                      <p className="text-sm text-muted-foreground mb-4 line-clamp-2">
                        {audience.description}
                      </p>
                    )}

                    <div className="flex items-center justify-between text-sm">
                      <div className="flex items-center gap-4">
                        <div className="flex items-center gap-1 text-muted-foreground">
                          <Target className="h-3 w-3" />
                          <span>{formatSize(audience.estimatedSize)} reach</span>
                        </div>
                        {audience.usedInCampaigns !== undefined && (
                          <div className="flex items-center gap-1 text-muted-foreground">
                            <TrendingUp className="h-3 w-3" />
                            <span>{audience.usedInCampaigns} campaigns</span>
                          </div>
                        )}
                      </div>
                      <Badge
                        variant={audience.isActive ? 'default' : 'secondary'}
                        className="text-xs"
                      >
                        {audience.isActive ? 'Active' : 'Inactive'}
                      </Badge>
                    </div>

                    {audience.definition?.interests && audience.definition.interests.length > 0 && (
                      <div className="flex flex-wrap gap-1 mt-3">
                        {audience.definition.interests.slice(0, 3).map((interest) => (
                          <Badge key={interest} variant="outline" className="text-xs">
                            {interest}
                          </Badge>
                        ))}
                        {audience.definition.interests.length > 3 && (
                          <Badge variant="outline" className="text-xs">
                            +{audience.definition.interests.length - 3} more
                          </Badge>
                        )}
                      </div>
                    )}
                  </CardContent>
                </Card>
              </motion.div>
            ))}
          </div>
        ) : (
          <Card>
            <CardContent className="py-16 text-center">
              <Users className="h-16 w-16 text-muted-foreground mx-auto mb-4" />
              <h3 className="text-lg font-semibold mb-2">No audiences yet</h3>
              <p className="text-muted-foreground mb-6">
                Create target audiences to improve your ad targeting
              </p>
              <div className="flex justify-center gap-2">
                <Button variant="outline" onClick={() => setSuggestDialogOpen(true)}>
                  <Lightbulb className="h-4 w-4 mr-2" />
                  Get AI Suggestions
                </Button>
                <Button onClick={() => setCreateDialogOpen(true)}>
                  <Plus className="h-4 w-4 mr-2" />
                  Create Audience
                </Button>
              </div>
            </CardContent>
          </Card>
        )}
      </motion.div>

      {/* Delete Dialog */}
      <AlertDialog open={deleteDialogOpen} onOpenChange={setDeleteDialogOpen}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Audience</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete "{selectedAudience?.name}"? Campaigns using this
              audience will need to be updated.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={handleDelete}
              className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
            >
              Delete
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>

      {/* Lookalike Dialog */}
      <AlertDialog open={lookalikeDialogOpen} onOpenChange={setLookalikeDialogOpen}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Create Lookalike Audience</AlertDialogTitle>
            <AlertDialogDescription>
              Create a lookalike audience based on "{selectedAudience?.name}" to find similar users
              who are likely to be interested in your products.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction onClick={handleCreateLookalike}>
              {lookalikeMutation.isPending && <Loader2 className="h-4 w-4 animate-spin mr-2" />}
              Create Lookalike
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </PageLayout>
  );
}
