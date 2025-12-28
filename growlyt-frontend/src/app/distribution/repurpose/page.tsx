'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { Badge } from '@/components/ui/badge';
import { Textarea } from '@/components/ui/textarea';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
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
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Repeat2,
  Sparkles,
  Wand2,
  Check,
  X,
  Edit3,
  RefreshCw,
  Linkedin,
  Twitter,
  Facebook,
  Instagram,
  Mail,
  FileText,
  ArrowRight,
  Clock,
  CheckCircle2,
  XCircle,
  Eye,
  Send,
  Calendar,
} from 'lucide-react';
import {
  useRepurposingSuggestions,
  useRepurposingSummary,
  useGenerateRepurposedContent,
  useApproveSuggestion,
  useRejectSuggestion,
  useRegenerateSuggestion,
  useContentTypes,
} from '@/hooks/useDistribution';
import { cn, formatNumber } from '@/lib/utils';
import type { RepurposedContent, RepurposedContentStatus, ContentTypeForRepurpose, SocialPlatform } from '@/types/distribution';

const platformIcons: Record<string, React.ComponentType<{ className?: string }>> = {
  linkedin: Linkedin,
  twitter: Twitter,
  facebook: Facebook,
  instagram: Instagram,
  newsletter: Mail,
};

const platformColors: Record<string, string> = {
  linkedin: 'text-[#0A66C2]',
  twitter: 'text-[#1DA1F2]',
  facebook: 'text-[#1877F2]',
  instagram: 'text-[#E4405F]',
  newsletter: 'text-amber-600',
};

const statusConfig: Record<RepurposedContentStatus, {
  label: string;
  color: string;
  bg: string;
  icon: React.ComponentType<{ className?: string }>;
}> = {
  suggested: { label: 'Pending', color: 'text-blue-600', bg: 'bg-blue-100', icon: Clock },
  approved: { label: 'Approved', color: 'text-emerald-600', bg: 'bg-emerald-100', icon: CheckCircle2 },
  rejected: { label: 'Rejected', color: 'text-gray-600', bg: 'bg-gray-100', icon: XCircle },
  scheduled: { label: 'Scheduled', color: 'text-purple-600', bg: 'bg-purple-100', icon: Calendar },
  published: { label: 'Published', color: 'text-emerald-600', bg: 'bg-emerald-100', icon: CheckCircle2 },
};

const contentTypeLabels: Record<ContentTypeForRepurpose, string> = {
  twitter_thread: 'Twitter Thread',
  linkedin_post: 'LinkedIn Post',
  instagram_carousel: 'Instagram Carousel',
  facebook_post: 'Facebook Post',
  newsletter_section: 'Newsletter Section',
  email_snippet: 'Email Snippet',
};

function SuggestionCard({
  suggestion,
  onApprove,
  onReject,
  onRegenerate,
  onEdit,
}: {
  suggestion: RepurposedContent;
  onApprove: () => void;
  onReject: () => void;
  onRegenerate: () => void;
  onEdit: () => void;
}) {
  const [showFullContent, setShowFullContent] = useState(false);
  const platformKey = suggestion.targetPlatform;
  const Icon = platformIcons[platformKey] || FileText;
  const config = statusConfig[suggestion.status];
  const StatusIcon = config.icon;

  const isThread = suggestion.threadParts && suggestion.threadParts.length > 0;
  const displayContent = isThread
    ? suggestion.threadParts?.join('\n\n---\n\n')
    : suggestion.generatedContent;

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, y: -10 }}
    >
      <Card className="hover:shadow-md transition-shadow">
        <CardHeader className="pb-2">
          <div className="flex items-start justify-between gap-4">
            <div className="flex items-center gap-3">
              <div className={cn('flex h-10 w-10 items-center justify-center rounded-lg bg-muted')}>
                <Icon className={cn('h-5 w-5', platformColors[platformKey])} />
              </div>
              <div>
                <CardTitle className="text-base">{suggestion.sourceTitle || 'Untitled'}</CardTitle>
                <div className="flex items-center gap-2 mt-1">
                  <Badge variant="secondary" className="text-xs">
                    {contentTypeLabels[suggestion.targetContentType]}
                  </Badge>
                  <Badge variant="outline" className={cn('text-xs', config.bg, config.color)}>
                    <StatusIcon className="h-3 w-3 mr-1" />
                    {config.label}
                  </Badge>
                </div>
              </div>
            </div>
          </div>
        </CardHeader>
        <CardContent>
          <div className="space-y-4">
            {/* Content Preview */}
            <div className="rounded-lg border bg-muted/30 p-3">
              <p className={cn('text-sm whitespace-pre-wrap', !showFullContent && 'line-clamp-4')}>
                {displayContent}
              </p>
              {displayContent && displayContent.length > 200 && (
                <Button
                  variant="link"
                  size="sm"
                  className="h-auto p-0 mt-1 text-xs"
                  onClick={() => setShowFullContent(!showFullContent)}
                >
                  {showFullContent ? 'Show less' : 'Show more'}
                </Button>
              )}
            </div>

            {/* Thread parts indicator */}
            {isThread && (
              <div className="flex items-center gap-2 text-xs text-muted-foreground">
                <Repeat2 className="h-3 w-3" />
                <span>{suggestion.threadParts?.length} thread parts</span>
              </div>
            )}

            {/* Hashtags */}
            {suggestion.suggestedHashtags && suggestion.suggestedHashtags.length > 0 && (
              <div className="flex flex-wrap gap-1">
                {suggestion.suggestedHashtags.map((tag, i) => (
                  <span key={i} className="text-xs text-primary">
                    #{tag}
                  </span>
                ))}
              </div>
            )}

            {/* Actions */}
            {suggestion.status === 'suggested' && (
              <div className="flex items-center justify-end gap-2 pt-2 border-t">
                <Button variant="ghost" size="sm" onClick={onRegenerate}>
                  <RefreshCw className="h-4 w-4 mr-1" />
                  Regenerate
                </Button>
                <Button variant="ghost" size="sm" onClick={onEdit}>
                  <Edit3 className="h-4 w-4 mr-1" />
                  Edit
                </Button>
                <Button
                  variant="outline"
                  size="sm"
                  className="text-destructive hover:text-destructive"
                  onClick={onReject}
                >
                  <X className="h-4 w-4 mr-1" />
                  Reject
                </Button>
                <Button size="sm" onClick={onApprove}>
                  <Check className="h-4 w-4 mr-1" />
                  Approve
                </Button>
              </div>
            )}
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}

export default function ContentRepurposingPage() {
  const [statusFilter, setStatusFilter] = useState<RepurposedContentStatus | 'all'>('suggested');
  const [selectedSuggestion, setSelectedSuggestion] = useState<RepurposedContent | null>(null);
  const [editContent, setEditContent] = useState('');
  const [isEditDialogOpen, setIsEditDialogOpen] = useState(false);
  const [isGenerateDialogOpen, setIsGenerateDialogOpen] = useState(false);
  const [generateSourceType, setGenerateSourceType] = useState<'page' | 'article' | 'manual'>('manual');
  const [generateManualContent, setGenerateManualContent] = useState('');
  const [generateTargetTypes, setGenerateTargetTypes] = useState<ContentTypeForRepurpose[]>(['linkedin_post', 'twitter_thread']);
  const [generateTargetPlatforms, setGenerateTargetPlatforms] = useState<(SocialPlatform | 'newsletter')[]>(['linkedin', 'twitter']);
  const [generateTone, setGenerateTone] = useState('professional');

  const { data: suggestions, isLoading: isLoadingSuggestions } = useRepurposingSuggestions({
    status: statusFilter !== 'all' ? statusFilter : undefined,
  });
  const { data: summary, isLoading: isLoadingSummary } = useRepurposingSummary();
  const { data: contentTypes } = useContentTypes();
  const generateContent = useGenerateRepurposedContent();
  const approveSuggestion = useApproveSuggestion();
  const rejectSuggestion = useRejectSuggestion();
  const regenerateSuggestion = useRegenerateSuggestion();

  const handleGenerateContent = async () => {
    if (generateSourceType === 'manual' && !generateManualContent.trim()) {
      return;
    }

    await generateContent.mutateAsync({
      sourceType: generateSourceType,
      manualContent: generateSourceType === 'manual' ? generateManualContent : undefined,
      targetContentTypes: generateTargetTypes,
      targetPlatforms: generateTargetPlatforms,
      tone: generateTone,
    });

    setIsGenerateDialogOpen(false);
    setGenerateManualContent('');
  };

  const toggleTargetType = (type: ContentTypeForRepurpose) => {
    setGenerateTargetTypes(prev =>
      prev.includes(type)
        ? prev.filter(t => t !== type)
        : [...prev, type]
    );
  };

  const toggleTargetPlatform = (platform: SocialPlatform | 'newsletter') => {
    setGenerateTargetPlatforms(prev =>
      prev.includes(platform)
        ? prev.filter(p => p !== platform)
        : [...prev, platform]
    );
  };

  const handleApprove = async (suggestionId: string) => {
    await approveSuggestion.mutateAsync({ suggestionId, data: {} });
  };

  const handleReject = async (suggestionId: string) => {
    await rejectSuggestion.mutateAsync({ suggestionId });
  };

  const handleRegenerate = async (suggestionId: string) => {
    await regenerateSuggestion.mutateAsync({ suggestionId });
  };

  const handleEdit = (suggestion: RepurposedContent) => {
    setSelectedSuggestion(suggestion);
    setEditContent(suggestion.generatedContent);
    setIsEditDialogOpen(true);
  };

  return (
    <div className="space-y-8">
      {/* Page Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between"
      >
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Content Repurposing</h1>
          <p className="text-muted-foreground">
            Transform your content for multiple platforms with AI
          </p>
        </div>
        <Button className="gap-2" onClick={() => setIsGenerateDialogOpen(true)}>
          <Wand2 className="h-4 w-4" />
          Generate Content
        </Button>
      </motion.div>

      {/* Stats */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
        className="grid gap-4 md:grid-cols-4"
      >
        {isLoadingSummary ? (
          Array.from({ length: 4 }).map((_, i) => (
            <Skeleton key={i} className="h-24" />
          ))
        ) : (
          [
            {
              label: 'Pending Review',
              value: summary?.pendingSuggestions || 0,
              icon: Clock,
              color: 'text-blue-600',
              bg: 'bg-blue-100',
            },
            {
              label: 'Approved This Week',
              value: summary?.approvedThisWeek || 0,
              icon: CheckCircle2,
              color: 'text-emerald-600',
              bg: 'bg-emerald-100',
            },
            {
              label: 'Published This Week',
              value: summary?.publishedThisWeek || 0,
              icon: Send,
              color: 'text-purple-600',
              bg: 'bg-purple-100',
            },
            {
              label: 'Rejected This Week',
              value: summary?.rejectedThisWeek || 0,
              icon: XCircle,
              color: 'text-gray-600',
              bg: 'bg-gray-100',
            },
          ].map((stat) => (
            <Card key={stat.label}>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className={cn('flex h-10 w-10 items-center justify-center rounded-lg', stat.bg)}>
                    <stat.icon className={cn('h-5 w-5', stat.color)} />
                  </div>
                  <div>
                    <p className="text-xs text-muted-foreground">{stat.label}</p>
                    <p className="text-2xl font-bold">{stat.value}</p>
                  </div>
                </div>
              </CardContent>
            </Card>
          ))
        )}
      </motion.div>

      {/* Content Types Distribution */}
      {summary?.byContentType && Object.keys(summary.byContentType).length > 0 && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.1 }}
        >
          <Card>
            <CardHeader className="pb-2">
              <CardTitle className="text-base">Suggestions by Content Type</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="flex flex-wrap gap-2">
                {Object.entries(summary.byContentType).map(([type, count]) => (
                  <Badge key={type} variant="secondary" className="text-sm px-3 py-1">
                    {contentTypeLabels[type as ContentTypeForRepurpose] || type}: {count}
                  </Badge>
                ))}
              </div>
            </CardContent>
          </Card>
        </motion.div>
      )}

      {/* Filter Tabs */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.15 }}
      >
        <Tabs value={statusFilter} onValueChange={(v) => setStatusFilter(v as RepurposedContentStatus | 'all')}>
          <TabsList>
            <TabsTrigger value="suggested">Pending</TabsTrigger>
            <TabsTrigger value="approved">Approved</TabsTrigger>
            <TabsTrigger value="scheduled">Scheduled</TabsTrigger>
            <TabsTrigger value="published">Published</TabsTrigger>
            <TabsTrigger value="rejected">Rejected</TabsTrigger>
            <TabsTrigger value="all">All</TabsTrigger>
          </TabsList>
        </Tabs>
      </motion.div>

      {/* Suggestions List */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.2 }}
      >
        {isLoadingSuggestions ? (
          <div className="grid gap-4 md:grid-cols-2">
            {Array.from({ length: 4 }).map((_, i) => (
              <Skeleton key={i} className="h-64" />
            ))}
          </div>
        ) : suggestions && suggestions.length > 0 ? (
          <div className="grid gap-4 md:grid-cols-2">
            <AnimatePresence mode="popLayout">
              {suggestions.map((suggestion) => (
                <SuggestionCard
                  key={suggestion.id}
                  suggestion={suggestion}
                  onApprove={() => handleApprove(suggestion.id)}
                  onReject={() => handleReject(suggestion.id)}
                  onRegenerate={() => handleRegenerate(suggestion.id)}
                  onEdit={() => handleEdit(suggestion)}
                />
              ))}
            </AnimatePresence>
          </div>
        ) : (
          <Card className="border-dashed">
            <CardContent className="flex flex-col items-center justify-center py-12">
              <Repeat2 className="h-12 w-12 text-muted-foreground mb-4" />
              <h3 className="font-semibold text-lg mb-1">No suggestions found</h3>
              <p className="text-sm text-muted-foreground text-center max-w-sm mb-4">
                {statusFilter === 'suggested'
                  ? 'Generate content from your articles and pages to get AI-powered repurposing suggestions.'
                  : `No ${statusFilter} suggestions at the moment.`}
              </p>
              {statusFilter === 'suggested' && (
                <Button className="gap-2" onClick={() => setIsGenerateDialogOpen(true)}>
                  <Wand2 className="h-4 w-4" />
                  Generate Content
                </Button>
              )}
            </CardContent>
          </Card>
        )}
      </motion.div>

      {/* How it works */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.25 }}
      >
        <Card className="bg-gradient-to-r from-primary/5 to-primary/10 border-primary/20">
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Sparkles className="h-5 w-5 text-primary" />
              How Content Repurposing Works
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="grid gap-4 md:grid-cols-4">
              {[
                { step: 1, title: 'Select Content', description: 'Choose a page or article to repurpose' },
                { step: 2, title: 'AI Generation', description: 'AI creates platform-specific versions' },
                { step: 3, title: 'Review & Edit', description: 'Approve, edit, or regenerate content' },
                { step: 4, title: 'Schedule & Publish', description: 'Post to your connected accounts' },
              ].map((item) => (
                <div key={item.step} className="flex gap-3">
                  <div className="flex h-8 w-8 items-center justify-center rounded-full bg-primary text-primary-foreground font-bold text-sm flex-shrink-0">
                    {item.step}
                  </div>
                  <div>
                    <h4 className="font-medium text-sm">{item.title}</h4>
                    <p className="text-xs text-muted-foreground">{item.description}</p>
                  </div>
                </div>
              ))}
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Generate Content Dialog */}
      <Dialog open={isGenerateDialogOpen} onOpenChange={setIsGenerateDialogOpen}>
        <DialogContent className="max-w-2xl">
          <DialogHeader>
            <DialogTitle className="flex items-center gap-2">
              <Wand2 className="h-5 w-5" />
              Generate Content
            </DialogTitle>
            <DialogDescription>
              Transform your content into platform-specific posts with AI
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-6">
            {/* Source Type */}
            <div className="space-y-2">
              <label className="text-sm font-medium">Content Source</label>
              <Tabs value={generateSourceType} onValueChange={(v) => setGenerateSourceType(v as 'page' | 'article' | 'manual')}>
                <TabsList className="w-full">
                  <TabsTrigger value="manual" className="flex-1">Manual Input</TabsTrigger>
                  <TabsTrigger value="article" className="flex-1">From Article</TabsTrigger>
                  <TabsTrigger value="page" className="flex-1">From Page</TabsTrigger>
                </TabsList>
              </Tabs>
            </div>

            {/* Manual Content Input */}
            {generateSourceType === 'manual' && (
              <div className="space-y-2">
                <label className="text-sm font-medium">Content to Repurpose</label>
                <Textarea
                  value={generateManualContent}
                  onChange={(e) => setGenerateManualContent(e.target.value)}
                  placeholder="Paste your blog post, article, or any content you want to repurpose for social media..."
                  className="min-h-[150px]"
                />
              </div>
            )}

            {generateSourceType !== 'manual' && (
              <div className="rounded-lg border border-dashed p-6 text-center">
                <p className="text-sm text-muted-foreground">
                  {generateSourceType === 'article'
                    ? 'Article selection coming soon. Use manual input for now.'
                    : 'Page selection coming soon. Use manual input for now.'}
                </p>
              </div>
            )}

            {/* Target Content Types */}
            <div className="space-y-2">
              <label className="text-sm font-medium">Target Content Types</label>
              <div className="flex flex-wrap gap-2">
                {(Object.entries(contentTypeLabels) as [ContentTypeForRepurpose, string][]).map(([type, label]) => (
                  <Badge
                    key={type}
                    variant={generateTargetTypes.includes(type) ? 'default' : 'outline'}
                    className="cursor-pointer"
                    onClick={() => toggleTargetType(type)}
                  >
                    {generateTargetTypes.includes(type) && <Check className="h-3 w-3 mr-1" />}
                    {label}
                  </Badge>
                ))}
              </div>
            </div>

            {/* Target Platforms */}
            <div className="space-y-2">
              <label className="text-sm font-medium">Target Platforms</label>
              <div className="flex flex-wrap gap-2">
                {(['linkedin', 'twitter', 'facebook', 'instagram', 'newsletter'] as const).map((platform) => {
                  const Icon = platformIcons[platform] || FileText;
                  return (
                    <Badge
                      key={platform}
                      variant={generateTargetPlatforms.includes(platform) ? 'default' : 'outline'}
                      className="cursor-pointer"
                      onClick={() => toggleTargetPlatform(platform)}
                    >
                      {generateTargetPlatforms.includes(platform) && <Check className="h-3 w-3 mr-1" />}
                      <Icon className="h-3 w-3 mr-1" />
                      {platform.charAt(0).toUpperCase() + platform.slice(1)}
                    </Badge>
                  );
                })}
              </div>
            </div>

            {/* Tone */}
            <div className="space-y-2">
              <label className="text-sm font-medium">Tone</label>
              <Select value={generateTone} onValueChange={setGenerateTone}>
                <SelectTrigger>
                  <SelectValue placeholder="Select tone" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="professional">Professional</SelectItem>
                  <SelectItem value="casual">Casual</SelectItem>
                  <SelectItem value="friendly">Friendly</SelectItem>
                  <SelectItem value="informative">Informative</SelectItem>
                  <SelectItem value="humorous">Humorous</SelectItem>
                </SelectContent>
              </Select>
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setIsGenerateDialogOpen(false)}>
              Cancel
            </Button>
            <Button
              onClick={handleGenerateContent}
              disabled={
                generateContent.isPending ||
                (generateSourceType === 'manual' && !generateManualContent.trim()) ||
                generateTargetTypes.length === 0 ||
                generateTargetPlatforms.length === 0
              }
            >
              {generateContent.isPending ? (
                <>
                  <RefreshCw className="h-4 w-4 mr-2 animate-spin" />
                  Generating...
                </>
              ) : (
                <>
                  <Sparkles className="h-4 w-4 mr-2" />
                  Generate
                </>
              )}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Edit Dialog */}
      <Dialog open={isEditDialogOpen} onOpenChange={setIsEditDialogOpen}>
        <DialogContent className="max-w-2xl">
          <DialogHeader>
            <DialogTitle>Edit Content</DialogTitle>
            <DialogDescription>
              Make changes to the generated content before approving
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4">
            <Textarea
              value={editContent}
              onChange={(e) => setEditContent(e.target.value)}
              className="min-h-[200px]"
            />
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setIsEditDialogOpen(false)}>
              Cancel
            </Button>
            <Button
              onClick={async () => {
                if (selectedSuggestion) {
                  await approveSuggestion.mutateAsync({
                    suggestionId: selectedSuggestion.id,
                    data: { editedContent: editContent },
                  });
                  setIsEditDialogOpen(false);
                }
              }}
            >
              Save & Approve
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}
