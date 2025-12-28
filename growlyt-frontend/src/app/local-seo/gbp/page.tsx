'use client';

import * as React from 'react';
import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import Link from 'next/link';
import {
  Building2,
  ArrowLeft,
  Plus,
  RefreshCw,
  CheckCircle2,
  AlertCircle,
  Clock,
  MapPin,
  Phone,
  Globe,
  Calendar,
  Image as ImageIcon,
  Edit,
  Trash2,
  Eye,
  Send,
  MoreVertical,
  ChevronDown,
  ChevronUp,
  Sparkles,
  ExternalLink,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Separator } from '@/components/ui/separator';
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
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import {
  Collapsible,
  CollapsibleContent,
  CollapsibleTrigger,
} from '@/components/ui/collapsible';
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
  useGbpProfiles,
  useGbpProfile,
  useCreateGbpProfile,
  useUpdateGbpProfile,
  useSyncGbpProfile,
  useGbpPosts,
  useCreateGbpPost,
  usePublishGbpPost,
  useDeleteGbpPost,
  useGbpPostStats,
} from '@/hooks/local-seo/useLocalSeo';
import { cn, formatNumber } from '@/lib/utils';
import type {
  GbpProfile,
  GbpPost,
  OptimizationIssue,
  PostType,
  CtaType,
  PostStatus,
  CreateGbpPostRequest,
} from '@/types/local-seo';

const POST_TYPES: { value: PostType; label: string }[] = [
  { value: 'update', label: 'Update' },
  { value: 'offer', label: 'Offer' },
  { value: 'event', label: 'Event' },
  { value: 'product', label: 'Product' },
];

const CTA_TYPES: { value: CtaType; label: string }[] = [
  { value: 'learn_more', label: 'Learn More' },
  { value: 'book', label: 'Book' },
  { value: 'order', label: 'Order' },
  { value: 'shop', label: 'Shop' },
  { value: 'sign_up', label: 'Sign Up' },
  { value: 'call', label: 'Call' },
];

export default function GbpManagementPage() {
  const orgId = 'demo-org';
  const [selectedProfileId, setSelectedProfileId] = useState<string | null>(null);
  const [activeTab, setActiveTab] = useState('profile');
  const [isCreatePostOpen, setIsCreatePostOpen] = useState(false);

  const { data: profiles, isLoading: profilesLoading } = useGbpProfiles(orgId);
  const profile = profiles?.[0]; // Get first profile for now
  const profileId = selectedProfileId || profile?.id;

  const { data: fullProfile, isLoading: profileLoading } = useGbpProfile(
    orgId,
    profileId ?? '',
    { enabled: !!profileId }
  );
  const { data: postsData, isLoading: postsLoading } = useGbpPosts(
    orgId,
    profileId ?? '',
    { enabled: !!profileId }
  );
  const { data: postStats } = useGbpPostStats(orgId, profileId ?? '', { enabled: !!profileId });

  const syncProfile = useSyncGbpProfile(orgId);
  const createPost = useCreateGbpPost(orgId, profileId ?? '');
  const publishPost = usePublishGbpPost(orgId, profileId ?? '');
  const deletePost = useDeleteGbpPost(orgId, profileId ?? '');

  const isLoading = profilesLoading || profileLoading;

  if (isLoading) {
    return <GbpManagementSkeleton />;
  }

  if (!profile) {
    return <NoProfileState orgId={orgId} />;
  }

  const posts = postsData?.content ?? [];

  return (
    <div className="flex-1 space-y-6 p-6">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex items-center justify-between"
      >
        <div className="flex items-center gap-4">
          <Button variant="ghost" size="icon" asChild>
            <Link href="/local-seo">
              <ArrowLeft className="h-4 w-4" />
            </Link>
          </Button>
          <div>
            <h1 className="text-2xl font-bold tracking-tight flex items-center gap-2">
              <Building2 className="h-6 w-6" />
              Google Business Profile
            </h1>
            <p className="text-muted-foreground">
              Manage your business profile, posts, and optimization
            </p>
          </div>
        </div>
        <div className="flex items-center gap-3">
          <Button
            variant="outline"
            onClick={() => syncProfile.mutate(profile.id)}
            disabled={syncProfile.isPending}
          >
            <RefreshCw className={cn("h-4 w-4 mr-2", syncProfile.isPending && "animate-spin")} />
            Sync Profile
          </Button>
          {fullProfile?.website && (
            <Button variant="outline" asChild>
              <a href={fullProfile.website} target="_blank" rel="noopener noreferrer">
                <ExternalLink className="h-4 w-4 mr-2" />
                View on Google
              </a>
            </Button>
          )}
        </div>
      </motion.div>

      {/* Tabs */}
      <Tabs value={activeTab} onValueChange={setActiveTab}>
        <TabsList>
          <TabsTrigger value="profile">Profile</TabsTrigger>
          <TabsTrigger value="posts">Posts</TabsTrigger>
          <TabsTrigger value="optimization">Optimization</TabsTrigger>
        </TabsList>

        {/* Profile Tab */}
        <TabsContent value="profile" className="space-y-6 mt-6">
          <div className="grid gap-6 lg:grid-cols-3">
            {/* Main Profile Info */}
            <motion.div
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              className="lg:col-span-2"
            >
              <ProfileDetailsCard profile={fullProfile || profile} />
            </motion.div>

            {/* Status & Score */}
            <motion.div
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: 0.1 }}
              className="space-y-6"
            >
              <ProfileStatusCard profile={fullProfile || profile} />
              <ProfileHoursCard profile={fullProfile || profile} />
            </motion.div>
          </div>
        </TabsContent>

        {/* Posts Tab */}
        <TabsContent value="posts" className="space-y-6 mt-6">
          {/* Post Stats */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            className="grid gap-4 md:grid-cols-3"
          >
            <Card>
              <CardHeader className="pb-2">
                <CardTitle className="text-sm font-medium">Published Posts</CardTitle>
              </CardHeader>
              <CardContent>
                <div className="text-2xl font-bold">{postStats?.publishedPosts ?? 0}</div>
              </CardContent>
            </Card>
            <Card>
              <CardHeader className="pb-2">
                <CardTitle className="text-sm font-medium">Total Views</CardTitle>
              </CardHeader>
              <CardContent>
                <div className="text-2xl font-bold">{formatNumber(postStats?.totalViews ?? 0)}</div>
              </CardContent>
            </Card>
            <Card>
              <CardHeader className="pb-2">
                <CardTitle className="text-sm font-medium">Total Clicks</CardTitle>
              </CardHeader>
              <CardContent>
                <div className="text-2xl font-bold">{formatNumber(postStats?.totalClicks ?? 0)}</div>
              </CardContent>
            </Card>
          </motion.div>

          {/* Posts List */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 }}
          >
            <Card>
              <CardHeader className="flex flex-row items-center justify-between">
                <div>
                  <CardTitle>Posts</CardTitle>
                  <CardDescription>Manage your Google Business Profile posts</CardDescription>
                </div>
                <Dialog open={isCreatePostOpen} onOpenChange={setIsCreatePostOpen}>
                  <DialogTrigger asChild>
                    <Button>
                      <Plus className="h-4 w-4 mr-2" />
                      Create Post
                    </Button>
                  </DialogTrigger>
                  <CreatePostDialog
                    onSubmit={(data) => {
                      createPost.mutate(data, {
                        onSuccess: () => setIsCreatePostOpen(false),
                      });
                    }}
                    isLoading={createPost.isPending}
                  />
                </Dialog>
              </CardHeader>
              <CardContent>
                {postsLoading ? (
                  <div className="space-y-4">
                    {Array.from({ length: 3 }).map((_, i) => (
                      <Skeleton key={i} className="h-24 w-full" />
                    ))}
                  </div>
                ) : posts.length === 0 ? (
                  <EmptyState
                    icon={ImageIcon}
                    title="No posts yet"
                    description="Create your first post to engage with customers"
                    action={
                      <Button onClick={() => setIsCreatePostOpen(true)}>
                        <Plus className="h-4 w-4 mr-2" />
                        Create First Post
                      </Button>
                    }
                  />
                ) : (
                  <div className="space-y-4">
                    <AnimatePresence mode="popLayout">
                      {posts.map((post, index) => (
                        <motion.div
                          key={post.id}
                          initial={{ opacity: 0, y: 10 }}
                          animate={{ opacity: 1, y: 0 }}
                          exit={{ opacity: 0, x: -10 }}
                          transition={{ delay: index * 0.05 }}
                        >
                          <PostCard
                            post={post}
                            onPublish={() => publishPost.mutate(post.id)}
                            onDelete={() => deletePost.mutate(post.id)}
                            isPublishing={publishPost.isPending}
                          />
                        </motion.div>
                      ))}
                    </AnimatePresence>
                  </div>
                )}
              </CardContent>
            </Card>
          </motion.div>
        </TabsContent>

        {/* Optimization Tab */}
        <TabsContent value="optimization" className="space-y-6 mt-6">
          <OptimizationTab profile={fullProfile || profile} />
        </TabsContent>
      </Tabs>
    </div>
  );
}

// ============================================
// Sub-components
// ============================================

function ProfileDetailsCard({ profile }: { profile: GbpProfile }) {
  return (
    <Card>
      <CardHeader>
        <CardTitle>Business Information</CardTitle>
        <CardDescription>Your public business details</CardDescription>
      </CardHeader>
      <CardContent className="space-y-6">
        {/* Business Name & Category */}
        <div className="grid gap-4 md:grid-cols-2">
          <div>
            <Label className="text-muted-foreground">Business Name</Label>
            <p className="font-medium mt-1">{profile.businessName}</p>
          </div>
          <div>
            <Label className="text-muted-foreground">Primary Category</Label>
            <p className="font-medium mt-1">{profile.categoryPrimary || 'Not set'}</p>
          </div>
        </div>

        <Separator />

        {/* Address */}
        <div>
          <Label className="text-muted-foreground flex items-center gap-2">
            <MapPin className="h-4 w-4" />
            Address
          </Label>
          <p className="font-medium mt-1">
            {profile.address ? (
              Object.values(profile.address).filter(Boolean).join(', ')
            ) : (
              'No address set'
            )}
          </p>
        </div>

        {/* Contact Info */}
        <div className="grid gap-4 md:grid-cols-2">
          <div>
            <Label className="text-muted-foreground flex items-center gap-2">
              <Phone className="h-4 w-4" />
              Phone
            </Label>
            <p className="font-medium mt-1">{profile.phone || 'Not set'}</p>
          </div>
          <div>
            <Label className="text-muted-foreground flex items-center gap-2">
              <Globe className="h-4 w-4" />
              Website
            </Label>
            <p className="font-medium mt-1">{profile.website || 'Not set'}</p>
          </div>
        </div>

        <Separator />

        {/* Description */}
        <div>
          <Label className="text-muted-foreground">Description</Label>
          <p className="text-sm mt-1 text-muted-foreground">
            {profile.description || profile.shortDescription || 'No description set'}
          </p>
        </div>

        {/* Secondary Categories */}
        {profile.categoriesSecondary && profile.categoriesSecondary.length > 0 && (
          <div>
            <Label className="text-muted-foreground">Additional Categories</Label>
            <div className="flex flex-wrap gap-2 mt-2">
              {profile.categoriesSecondary.map((cat, i) => (
                <Badge key={i} variant="outline">{cat}</Badge>
              ))}
            </div>
          </div>
        )}
      </CardContent>
    </Card>
  );
}

function ProfileStatusCard({ profile }: { profile: GbpProfile }) {
  return (
    <Card>
      <CardHeader>
        <CardTitle className="text-base">Profile Status</CardTitle>
      </CardHeader>
      <CardContent className="space-y-4">
        {/* Verification Status */}
        <div className="flex items-center justify-between">
          <span className="text-sm text-muted-foreground">Verification</span>
          <Badge
            variant={profile.verificationStatus === 'verified' ? 'default' : 'secondary'}
            className={cn(
              profile.verificationStatus === 'verified' && 'bg-green-500 hover:bg-green-600',
              profile.verificationStatus === 'pending' && 'bg-yellow-500 hover:bg-yellow-600',
              profile.verificationStatus === 'suspended' && 'bg-red-500 hover:bg-red-600'
            )}
          >
            {profile.verificationStatus === 'verified' && <CheckCircle2 className="h-3 w-3 mr-1" />}
            {profile.verificationStatus === 'pending' && <Clock className="h-3 w-3 mr-1" />}
            {profile.verificationStatus === 'suspended' && <AlertCircle className="h-3 w-3 mr-1" />}
            {profile.verificationStatus.charAt(0).toUpperCase() + profile.verificationStatus.slice(1)}
          </Badge>
        </div>

        {/* Connection Status */}
        <div className="flex items-center justify-between">
          <span className="text-sm text-muted-foreground">Connection</span>
          <Badge variant={profile.isConnected ? 'default' : 'secondary'}>
            {profile.isConnected ? 'Connected' : 'Not Connected'}
          </Badge>
        </div>

        {/* Last Sync */}
        <div className="flex items-center justify-between">
          <span className="text-sm text-muted-foreground">Last Sync</span>
          <span className="text-sm">
            {profile.lastSyncedAt
              ? new Date(profile.lastSyncedAt).toLocaleDateString()
              : 'Never'
            }
          </span>
        </div>

        <Separator />

        {/* Optimization Score */}
        <div className="space-y-2">
          <div className="flex items-center justify-between text-sm">
            <span className="text-muted-foreground">Optimization</span>
            <span className="font-medium">{profile.optimizationScore}%</span>
          </div>
          <Progress value={profile.optimizationScore} className="h-2" />
        </div>
      </CardContent>
    </Card>
  );
}

function ProfileHoursCard({ profile }: { profile: GbpProfile }) {
  const [isOpen, setIsOpen] = useState(false);
  const days = ['monday', 'tuesday', 'wednesday', 'thursday', 'friday', 'saturday', 'sunday'];

  return (
    <Card>
      <Collapsible open={isOpen} onOpenChange={setIsOpen}>
        <CardHeader className="pb-3">
          <CollapsibleTrigger asChild>
            <div className="flex items-center justify-between cursor-pointer">
              <CardTitle className="text-base flex items-center gap-2">
                <Calendar className="h-4 w-4" />
                Business Hours
              </CardTitle>
              {isOpen ? (
                <ChevronUp className="h-4 w-4 text-muted-foreground" />
              ) : (
                <ChevronDown className="h-4 w-4 text-muted-foreground" />
              )}
            </div>
          </CollapsibleTrigger>
        </CardHeader>
        <CollapsibleContent>
          <CardContent className="pt-0">
            <div className="space-y-2">
              {days.map((day) => {
                const hours = profile.hours?.[day];
                return (
                  <div key={day} className="flex items-center justify-between text-sm">
                    <span className="capitalize text-muted-foreground">{day}</span>
                    <span>
                      {hours ? `${hours.open} - ${hours.close}` : 'Closed'}
                    </span>
                  </div>
                );
              })}
            </div>
          </CardContent>
        </CollapsibleContent>
      </Collapsible>
    </Card>
  );
}

function PostCard({
  post,
  onPublish,
  onDelete,
  isPublishing,
}: {
  post: GbpPost;
  onPublish: () => void;
  onDelete: () => void;
  isPublishing: boolean;
}) {
  return (
    <div className="flex items-start gap-4 p-4 rounded-lg border bg-card hover:bg-accent/50 transition-colors">
      {/* Post Image */}
      {post.mediaUrl ? (
        <div className="h-20 w-20 rounded-lg bg-muted overflow-hidden flex-shrink-0">
          <img
            src={post.mediaUrl}
            alt=""
            className="h-full w-full object-cover"
          />
        </div>
      ) : (
        <div className="h-20 w-20 rounded-lg bg-muted flex items-center justify-center flex-shrink-0">
          <ImageIcon className="h-8 w-8 text-muted-foreground" />
        </div>
      )}

      {/* Post Content */}
      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-2 mb-1">
          <Badge variant="outline" className="capitalize">
            {post.postType}
          </Badge>
          <PostStatusBadge status={post.status} />
        </div>
        {post.title && (
          <h4 className="font-medium truncate">{post.title}</h4>
        )}
        <p className="text-sm text-muted-foreground line-clamp-2 mt-1">
          {post.content}
        </p>
        <div className="flex items-center gap-4 mt-2 text-xs text-muted-foreground">
          {post.views > 0 && <span>{formatNumber(post.views)} views</span>}
          {post.clicks > 0 && <span>{formatNumber(post.clicks)} clicks</span>}
          {post.publishedAt && (
            <span>Published {new Date(post.publishedAt).toLocaleDateString()}</span>
          )}
          {post.scheduledAt && post.status === 'scheduled' && (
            <span>Scheduled for {new Date(post.scheduledAt).toLocaleDateString()}</span>
          )}
        </div>
      </div>

      {/* Actions */}
      <DropdownMenu>
        <DropdownMenuTrigger asChild>
          <Button variant="ghost" size="icon" className="h-8 w-8">
            <MoreVertical className="h-4 w-4" />
          </Button>
        </DropdownMenuTrigger>
        <DropdownMenuContent align="end">
          {post.status === 'draft' && (
            <DropdownMenuItem onClick={onPublish} disabled={isPublishing}>
              <Send className="h-4 w-4 mr-2" />
              Publish Now
            </DropdownMenuItem>
          )}
          <DropdownMenuItem>
            <Edit className="h-4 w-4 mr-2" />
            Edit
          </DropdownMenuItem>
          <DropdownMenuSeparator />
          <DropdownMenuItem onClick={onDelete} className="text-destructive">
            <Trash2 className="h-4 w-4 mr-2" />
            Delete
          </DropdownMenuItem>
        </DropdownMenuContent>
      </DropdownMenu>
    </div>
  );
}

function PostStatusBadge({ status }: { status: PostStatus }) {
  const variants: Record<PostStatus, { variant: 'default' | 'secondary' | 'destructive'; label: string }> = {
    draft: { variant: 'secondary', label: 'Draft' },
    scheduled: { variant: 'default', label: 'Scheduled' },
    published: { variant: 'default', label: 'Published' },
    expired: { variant: 'secondary', label: 'Expired' },
    failed: { variant: 'destructive', label: 'Failed' },
  };

  const { variant, label } = variants[status] || { variant: 'secondary', label: status };

  return (
    <Badge variant={variant} className={cn(
      status === 'published' && 'bg-green-500 hover:bg-green-600'
    )}>
      {label}
    </Badge>
  );
}

function CreatePostDialog({
  onSubmit,
  isLoading,
}: {
  onSubmit: (data: CreateGbpPostRequest) => void;
  isLoading: boolean;
}) {
  const [postType, setPostType] = useState<PostType>('update');
  const [content, setContent] = useState('');
  const [title, setTitle] = useState('');
  const [ctaType, setCtaType] = useState<CtaType | ''>('');
  const [ctaUrl, setCtaUrl] = useState('');

  const handleSubmit = () => {
    onSubmit({
      postType,
      content,
      title: title || undefined,
      ctaType: ctaType || undefined,
      ctaUrl: ctaUrl || undefined,
      publishImmediately: true,
    });
  };

  return (
    <DialogContent className="sm:max-w-[500px]">
      <DialogHeader>
        <DialogTitle>Create Post</DialogTitle>
        <DialogDescription>
          Create a new post for your Google Business Profile
        </DialogDescription>
      </DialogHeader>
      <div className="space-y-4 py-4">
        <div className="space-y-2">
          <Label htmlFor="postType">Post Type</Label>
          <Select value={postType} onValueChange={(v) => setPostType(v as PostType)}>
            <SelectTrigger>
              <SelectValue placeholder="Select post type" />
            </SelectTrigger>
            <SelectContent>
              {POST_TYPES.map((type) => (
                <SelectItem key={type.value} value={type.value}>
                  {type.label}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
        </div>

        <div className="space-y-2">
          <Label htmlFor="title">Title (optional)</Label>
          <Input
            id="title"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder="Post title"
          />
        </div>

        <div className="space-y-2">
          <Label htmlFor="content">Content</Label>
          <Textarea
            id="content"
            value={content}
            onChange={(e) => setContent(e.target.value)}
            placeholder="Write your post content..."
            rows={4}
          />
        </div>

        <div className="grid gap-4 md:grid-cols-2">
          <div className="space-y-2">
            <Label htmlFor="ctaType">Call to Action</Label>
            <Select value={ctaType || 'none'} onValueChange={(v) => setCtaType(v === 'none' ? '' : v as CtaType)}>
              <SelectTrigger>
                <SelectValue placeholder="None" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="none">None</SelectItem>
                {CTA_TYPES.map((type) => (
                  <SelectItem key={type.value} value={type.value}>
                    {type.label}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>
          {ctaType && (
            <div className="space-y-2">
              <Label htmlFor="ctaUrl">CTA URL</Label>
              <Input
                id="ctaUrl"
                value={ctaUrl}
                onChange={(e) => setCtaUrl(e.target.value)}
                placeholder="https://..."
              />
            </div>
          )}
        </div>
      </div>
      <DialogFooter>
        <Button
          onClick={handleSubmit}
          disabled={!content || isLoading}
        >
          {isLoading ? (
            <>
              <RefreshCw className="h-4 w-4 mr-2 animate-spin" />
              Creating...
            </>
          ) : (
            <>
              <Send className="h-4 w-4 mr-2" />
              Create & Publish
            </>
          )}
        </Button>
      </DialogFooter>
    </DialogContent>
  );
}

function OptimizationTab({ profile }: { profile: GbpProfile }) {
  const issues = profile.optimizationIssues || [];
  const highIssues = issues.filter((i) => i.severity === 'high');
  const mediumIssues = issues.filter((i) => i.severity === 'medium');
  const lowIssues = issues.filter((i) => i.severity === 'low');

  return (
    <div className="space-y-6">
      {/* Score Overview */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
      >
        <Card>
          <CardContent className="pt-6">
            <div className="flex items-center justify-center gap-8">
              <div className="text-center">
                <div className="inline-flex items-center justify-center h-24 w-24 rounded-full bg-gradient-to-br from-primary/20 to-primary/5 mb-3">
                  <span className="text-3xl font-bold text-primary">
                    {profile.optimizationScore}%
                  </span>
                </div>
                <p className="text-sm text-muted-foreground">Optimization Score</p>
              </div>
              <div className="text-left space-y-2">
                <div className="flex items-center gap-2">
                  <div className="h-3 w-3 rounded-full bg-red-500" />
                  <span className="text-sm">{highIssues.length} High Priority</span>
                </div>
                <div className="flex items-center gap-2">
                  <div className="h-3 w-3 rounded-full bg-yellow-500" />
                  <span className="text-sm">{mediumIssues.length} Medium Priority</span>
                </div>
                <div className="flex items-center gap-2">
                  <div className="h-3 w-3 rounded-full bg-blue-500" />
                  <span className="text-sm">{lowIssues.length} Low Priority</span>
                </div>
              </div>
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Issues List */}
      {issues.length === 0 ? (
        <Card>
          <CardContent className="py-12">
            <EmptyState
              icon={CheckCircle2}
              title="Fully Optimized!"
              description="Your Google Business Profile is fully optimized. Great job!"
            />
          </CardContent>
        </Card>
      ) : (
        <div className="space-y-4">
          {highIssues.length > 0 && (
            <IssueSection title="High Priority" issues={highIssues} severity="high" />
          )}
          {mediumIssues.length > 0 && (
            <IssueSection title="Medium Priority" issues={mediumIssues} severity="medium" />
          )}
          {lowIssues.length > 0 && (
            <IssueSection title="Low Priority" issues={lowIssues} severity="low" />
          )}
        </div>
      )}
    </div>
  );
}

function IssueSection({
  title,
  issues,
  severity,
}: {
  title: string;
  issues: OptimizationIssue[];
  severity: 'high' | 'medium' | 'low';
}) {
  const severityColors = {
    high: 'border-red-500/50 bg-red-50 dark:bg-red-950/20',
    medium: 'border-yellow-500/50 bg-yellow-50 dark:bg-yellow-950/20',
    low: 'border-blue-500/50 bg-blue-50 dark:bg-blue-950/20',
  };

  return (
    <Card className={cn(severityColors[severity])}>
      <CardHeader className="pb-3">
        <CardTitle className="text-base">{title}</CardTitle>
      </CardHeader>
      <CardContent className="space-y-3">
        {issues.map((issue, index) => (
          <motion.div
            key={index}
            initial={{ opacity: 0, x: -10 }}
            animate={{ opacity: 1, x: 0 }}
            transition={{ delay: index * 0.05 }}
            className="p-3 rounded-lg bg-background border"
          >
            <div className="flex items-start justify-between gap-4">
              <div>
                <p className="font-medium text-sm">{issue.issue}</p>
                <p className="text-sm text-muted-foreground mt-1">
                  <Sparkles className="h-3 w-3 inline mr-1" />
                  {issue.recommendation}
                </p>
              </div>
              <Badge variant="outline" className="text-xs capitalize">
                {issue.field}
              </Badge>
            </div>
          </motion.div>
        ))}
      </CardContent>
    </Card>
  );
}

function NoProfileState({ orgId }: { orgId: string }) {
  const createProfile = useCreateGbpProfile(orgId);
  const [isOpen, setIsOpen] = useState(false);
  const [businessName, setBusinessName] = useState('');

  const handleCreate = () => {
    createProfile.mutate({ businessName }, {
      onSuccess: () => setIsOpen(false),
    });
  };

  return (
    <div className="flex-1 p-6">
      <Card className="max-w-lg mx-auto mt-12">
        <CardContent className="py-12">
          <div className="flex flex-col items-center text-center">
            <div className="h-16 w-16 rounded-full bg-primary/10 flex items-center justify-center mb-4">
              <Building2 className="h-8 w-8 text-primary" />
            </div>
            <h2 className="text-xl font-semibold mb-2">No Google Business Profile</h2>
            <p className="text-muted-foreground mb-6 max-w-sm">
              Connect or create a Google Business Profile to manage your local presence
            </p>
            <Dialog open={isOpen} onOpenChange={setIsOpen}>
              <DialogTrigger asChild>
                <Button>
                  <Plus className="h-4 w-4 mr-2" />
                  Create Profile
                </Button>
              </DialogTrigger>
              <DialogContent>
                <DialogHeader>
                  <DialogTitle>Create GBP Profile</DialogTitle>
                  <DialogDescription>
                    Enter your business name to get started
                  </DialogDescription>
                </DialogHeader>
                <div className="py-4">
                  <Label htmlFor="businessName">Business Name</Label>
                  <Input
                    id="businessName"
                    value={businessName}
                    onChange={(e) => setBusinessName(e.target.value)}
                    placeholder="Your Business Name"
                    className="mt-2"
                  />
                </div>
                <DialogFooter>
                  <Button
                    onClick={handleCreate}
                    disabled={!businessName || createProfile.isPending}
                  >
                    {createProfile.isPending ? 'Creating...' : 'Create Profile'}
                  </Button>
                </DialogFooter>
              </DialogContent>
            </Dialog>
          </div>
        </CardContent>
      </Card>
    </div>
  );
}

interface EmptyStateProps {
  icon: React.ComponentType<{ className?: string }>;
  title: string;
  description: string;
  action?: React.ReactNode;
}

function EmptyState({ icon: Icon, title, description, action }: EmptyStateProps) {
  return (
    <div className="flex flex-col items-center justify-center text-center py-12">
      <div className="h-12 w-12 rounded-full bg-muted flex items-center justify-center mb-4">
        <Icon className="h-6 w-6 text-muted-foreground" />
      </div>
      <h3 className="text-lg font-semibold mb-1">{title}</h3>
      <p className="text-sm text-muted-foreground mb-4 max-w-sm">{description}</p>
      {action}
    </div>
  );
}

function GbpManagementSkeleton() {
  return (
    <div className="flex-1 space-y-6 p-6">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          <Skeleton className="h-10 w-10" />
          <div>
            <Skeleton className="h-8 w-64 mb-2" />
            <Skeleton className="h-4 w-48" />
          </div>
        </div>
        <div className="flex gap-3">
          <Skeleton className="h-9 w-32" />
          <Skeleton className="h-9 w-32" />
        </div>
      </div>
      <Skeleton className="h-10 w-64" />
      <div className="grid gap-6 lg:grid-cols-3">
        <div className="lg:col-span-2">
          <Skeleton className="h-96" />
        </div>
        <div className="space-y-6">
          <Skeleton className="h-48" />
          <Skeleton className="h-48" />
        </div>
      </div>
    </div>
  );
}
