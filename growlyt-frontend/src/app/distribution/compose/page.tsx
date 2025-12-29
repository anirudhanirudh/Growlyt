'use client';

import { useState, useEffect } from 'react';
import { motion } from 'framer-motion';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import * as z from 'zod';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { Badge } from '@/components/ui/badge';
import { Textarea } from '@/components/ui/textarea';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Checkbox } from '@/components/ui/checkbox';
import { Calendar } from '@/components/ui/calendar';
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from '@/components/ui/popover';
import {
  Form,
  FormControl,
  FormDescription,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from '@/components/ui/form';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Share2,
  Calendar as CalendarIcon,
  Clock,
  Image as ImageIcon,
  Link2,
  Hash,
  AtSign,
  Sparkles,
  Send,
  Save,
  Eye,
  Linkedin,
  Twitter,
  Facebook,
  Instagram,
  AlertCircle,
  CheckCircle2,
  Wand2,
  X,
} from 'lucide-react';
import {
  useActiveSocialAccounts,
  useCreatePost,
  useCreateBulkPosts,
  useOptimalPostingTimes,
} from '@/hooks/useDistribution';
import { useDistributionStore } from '@/stores/distributionStore';
import { cn, formatNumber } from '@/lib/utils';
import type { SocialPlatform, CreatePostRequest } from '@/types/distribution';
import { format } from 'date-fns';

const platformConfig: Record<SocialPlatform, {
  icon: React.ComponentType<{ className?: string }>;
  color: string;
  bgColor: string;
  label: string;
  characterLimit: number;
}> = {
  linkedin: {
    icon: Linkedin,
    color: 'text-[#0A66C2]',
    bgColor: 'bg-[#0A66C2]',
    label: 'LinkedIn',
    characterLimit: 3000,
  },
  twitter: {
    icon: Twitter,
    color: 'text-[#1DA1F2]',
    bgColor: 'bg-[#1DA1F2]',
    label: 'Twitter / X',
    characterLimit: 280,
  },
  facebook: {
    icon: Facebook,
    color: 'text-[#1877F2]',
    bgColor: 'bg-[#1877F2]',
    label: 'Facebook',
    characterLimit: 63206,
  },
  instagram: {
    icon: Instagram,
    color: 'text-[#E4405F]',
    bgColor: 'bg-gradient-to-br from-[#F58529] via-[#DD2A7B] to-[#8134AF]',
    label: 'Instagram',
    characterLimit: 2200,
  },
};

const postSchema = z.object({
  content: z.string().min(1, 'Content is required'),
  hashtags: z.string().optional(),
  linkUrl: z.string().url().optional().or(z.literal('')),
  firstComment: z.string().optional(),
  scheduledDate: z.date().optional(),
  scheduledTime: z.string().optional(),
});

type PostFormValues = z.infer<typeof postSchema>;

export default function PostComposerPage() {
  const [selectedAccounts, setSelectedAccounts] = useState<string[]>([]);
  const [showPreview, setShowPreview] = useState(false);

  const { data: accounts, isLoading: isLoadingAccounts } = useActiveSocialAccounts();
  const { data: optimalTimes } = useOptimalPostingTimes();
  const createPost = useCreatePost();
  const createBulkPosts = useCreateBulkPosts();

  const form = useForm<PostFormValues>({
    resolver: zodResolver(postSchema),
    defaultValues: {
      content: '',
      hashtags: '',
      linkUrl: '',
      firstComment: '',
    },
  });

  const content = form.watch('content');
  const hashtags = form.watch('hashtags');
  const scheduledDate = form.watch('scheduledDate');

  const hashtagsArray = hashtags
    ? hashtags.split(/[\s,]+/).filter((tag) => tag.startsWith('#') || tag.length > 0)
    : [];

  const getCharacterCount = (platform: SocialPlatform) => {
    const config = platformConfig[platform];
    const totalContent = content + (hashtagsArray.length > 0 ? ' ' + hashtagsArray.map((t) => t.startsWith('#') ? t : '#' + t).join(' ') : '');
    return {
      current: totalContent.length,
      limit: config.characterLimit,
      isOver: totalContent.length > config.characterLimit,
    };
  };

  const toggleAccount = (accountId: string) => {
    setSelectedAccounts((prev) =>
      prev.includes(accountId)
        ? prev.filter((id) => id !== accountId)
        : [...prev, accountId]
    );
  };

  const onSubmit = async (data: PostFormValues) => {
    if (selectedAccounts.length === 0) {
      return;
    }

    const hashtagsFormatted = hashtagsArray.map((t) =>
      t.startsWith('#') ? t.slice(1) : t
    );

    let scheduledAt: string | undefined;
    if (data.scheduledDate) {
      const date = new Date(data.scheduledDate);
      if (data.scheduledTime) {
        const [hours, minutes] = data.scheduledTime.split(':');
        date.setHours(parseInt(hours), parseInt(minutes));
      }
      scheduledAt = date.toISOString();
    }

    if (selectedAccounts.length === 1) {
      await createPost.mutateAsync({
        accountId: selectedAccounts[0],
        content: data.content,
        hashtags: hashtagsFormatted,
        linkUrl: data.linkUrl || undefined,
        firstComment: data.firstComment || undefined,
        scheduledAt,
      });
    } else {
      await createBulkPosts.mutateAsync({
        accountIds: selectedAccounts,
        content: data.content,
        hashtags: hashtagsFormatted,
        scheduledAt,
        adaptContentPerPlatform: true,
      });
    }

    form.reset();
    setSelectedAccounts([]);
  };

  const handleSaveDraft = async () => {
    const data = form.getValues();
    if (selectedAccounts.length === 0 || !data.content) return;

    await createPost.mutateAsync({
      accountId: selectedAccounts[0],
      content: data.content,
      hashtags: hashtagsArray.map((t) => t.startsWith('#') ? t.slice(1) : t),
    });
  };

  const getSelectedPlatforms = (): SocialPlatform[] => {
    if (!accounts) return [];
    return Array.from(new Set(
      accounts
        .filter((a) => selectedAccounts.includes(a.id))
        .map((a) => a.platform)
    ));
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
          <h1 className="text-3xl font-bold tracking-tight">Create Post</h1>
          <p className="text-muted-foreground">
            Compose and schedule posts for multiple platforms
          </p>
        </div>
        <div className="flex gap-2">
          <Button
            variant="outline"
            onClick={() => setShowPreview(!showPreview)}
            className="gap-2"
          >
            <Eye className="h-4 w-4" />
            {showPreview ? 'Hide Preview' : 'Preview'}
          </Button>
        </div>
      </motion.div>

      <div className="grid gap-6 lg:grid-cols-3">
        {/* Main Composer */}
        <div className="lg:col-span-2 space-y-6">
          {/* Select Accounts */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.05 }}
          >
            <Card>
              <CardHeader className="pb-3">
                <CardTitle className="text-base">Select Accounts</CardTitle>
                <CardDescription>Choose where to publish this post</CardDescription>
              </CardHeader>
              <CardContent>
                {isLoadingAccounts ? (
                  <div className="flex gap-3">
                    {Array.from({ length: 4 }).map((_, i) => (
                      <Skeleton key={i} className="h-14 w-36" />
                    ))}
                  </div>
                ) : accounts && accounts.length > 0 ? (
                  <div className="flex flex-wrap gap-3">
                    {accounts.map((account) => {
                      const config = platformConfig[account.platform];
                      const Icon = config?.icon || Share2;
                      const isSelected = selectedAccounts.includes(account.id);

                      return (
                        <button
                          key={account.id}
                          type="button"
                          onClick={() => toggleAccount(account.id)}
                          className={cn(
                            'flex items-center gap-3 rounded-lg border p-3 transition-all',
                            isSelected
                              ? 'border-primary bg-primary/5 ring-1 ring-primary'
                              : 'hover:border-primary/50 hover:bg-muted/50'
                          )}
                        >
                          <div className={cn(
                            'flex h-10 w-10 items-center justify-center rounded-lg text-white',
                            config?.bgColor || 'bg-gray-500'
                          )}>
                            <Icon className="h-5 w-5" />
                          </div>
                          <div className="text-left">
                            <p className="font-medium text-sm">{account.accountName}</p>
                            <p className="text-xs text-muted-foreground capitalize">
                              {account.platform}
                            </p>
                          </div>
                          {isSelected && (
                            <CheckCircle2 className="h-5 w-5 text-primary ml-2" />
                          )}
                        </button>
                      );
                    })}
                  </div>
                ) : (
                  <div className="text-center py-6">
                    <Share2 className="h-8 w-8 text-muted-foreground mx-auto mb-2" />
                    <p className="text-sm text-muted-foreground">No accounts connected</p>
                    <Button variant="link" size="sm" asChild className="mt-1">
                      <a href="/distribution/accounts">Connect accounts</a>
                    </Button>
                  </div>
                )}
              </CardContent>
            </Card>
          </motion.div>

          {/* Post Content */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 }}
          >
            <Card>
              <CardHeader className="pb-3">
                <CardTitle className="text-base">Post Content</CardTitle>
                <CardDescription>Write your post content</CardDescription>
              </CardHeader>
              <CardContent>
                <Form {...form}>
                  <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-4">
                    <FormField
                      control={form.control}
                      name="content"
                      render={({ field }) => (
                        <FormItem>
                          <FormControl>
                            <Textarea
                              placeholder="What's on your mind? Write your post here..."
                              className="min-h-[150px] resize-none"
                              {...field}
                            />
                          </FormControl>
                          <div className="flex items-center justify-between text-xs text-muted-foreground">
                            <div className="flex gap-4">
                              {getSelectedPlatforms().map((platform) => {
                                const count = getCharacterCount(platform);
                                return (
                                  <span
                                    key={platform}
                                    className={cn(count.isOver && 'text-destructive')}
                                  >
                                    {platform}: {count.current}/{count.limit}
                                  </span>
                                );
                              })}
                            </div>
                            <Button
                              type="button"
                              variant="ghost"
                              size="sm"
                              className="h-7 text-xs gap-1"
                            >
                              <Wand2 className="h-3 w-3" />
                              AI Assist
                            </Button>
                          </div>
                          <FormMessage />
                        </FormItem>
                      )}
                    />

                    <div className="grid gap-4 md:grid-cols-2">
                      <FormField
                        control={form.control}
                        name="hashtags"
                        render={({ field }) => (
                          <FormItem>
                            <FormLabel className="flex items-center gap-2">
                              <Hash className="h-4 w-4" />
                              Hashtags
                            </FormLabel>
                            <FormControl>
                              <Input
                                placeholder="#marketing #growth"
                                {...field}
                              />
                            </FormControl>
                            <FormDescription className="text-xs">
                              Separate with spaces or commas
                            </FormDescription>
                            <FormMessage />
                          </FormItem>
                        )}
                      />

                      <FormField
                        control={form.control}
                        name="linkUrl"
                        render={({ field }) => (
                          <FormItem>
                            <FormLabel className="flex items-center gap-2">
                              <Link2 className="h-4 w-4" />
                              Link URL
                            </FormLabel>
                            <FormControl>
                              <Input
                                placeholder="https://example.com/article"
                                {...field}
                              />
                            </FormControl>
                            <FormMessage />
                          </FormItem>
                        )}
                      />
                    </div>

                    <FormField
                      control={form.control}
                      name="firstComment"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel>First Comment (Optional)</FormLabel>
                          <FormControl>
                            <Textarea
                              placeholder="Add a comment that will be posted immediately after..."
                              className="min-h-[80px] resize-none"
                              {...field}
                            />
                          </FormControl>
                          <FormDescription className="text-xs">
                            Great for adding more hashtags or CTAs on Instagram
                          </FormDescription>
                          <FormMessage />
                        </FormItem>
                      )}
                    />
                  </form>
                </Form>
              </CardContent>
            </Card>
          </motion.div>

          {/* Schedule */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.15 }}
          >
            <Card>
              <CardHeader className="pb-3">
                <CardTitle className="text-base flex items-center gap-2">
                  <CalendarIcon className="h-4 w-4" />
                  Schedule
                </CardTitle>
                <CardDescription>Choose when to publish</CardDescription>
              </CardHeader>
              <CardContent>
                <Form {...form}>
                  <div className="grid gap-4 md:grid-cols-2">
                    <FormField
                      control={form.control}
                      name="scheduledDate"
                      render={({ field }) => (
                        <FormItem className="flex flex-col">
                          <FormLabel>Date</FormLabel>
                          <Popover>
                            <PopoverTrigger asChild>
                              <FormControl>
                                <Button
                                  variant="outline"
                                  className={cn(
                                    'justify-start text-left font-normal',
                                    !field.value && 'text-muted-foreground'
                                  )}
                                >
                                  <CalendarIcon className="mr-2 h-4 w-4" />
                                  {field.value
                                    ? format(field.value, 'PPP')
                                    : 'Pick a date'}
                                </Button>
                              </FormControl>
                            </PopoverTrigger>
                            <PopoverContent className="w-auto p-0" align="start">
                              <Calendar
                                mode="single"
                                selected={field.value}
                                onSelect={field.onChange}
                                disabled={(date) =>
                                  date < new Date(new Date().setHours(0, 0, 0, 0))
                                }
                                initialFocus
                              />
                            </PopoverContent>
                          </Popover>
                          <FormMessage />
                        </FormItem>
                      )}
                    />

                    <FormField
                      control={form.control}
                      name="scheduledTime"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel>Time</FormLabel>
                          <FormControl>
                            <Input
                              type="time"
                              {...field}
                            />
                          </FormControl>
                          <FormMessage />
                        </FormItem>
                      )}
                    />
                  </div>

                  {/* Optimal Times Suggestions */}
                  {optimalTimes && optimalTimes.length > 0 && (
                    <div className="mt-4 p-3 rounded-lg bg-muted/50">
                      <p className="text-sm font-medium mb-2 flex items-center gap-2">
                        <Sparkles className="h-4 w-4 text-primary" />
                        Suggested Times
                      </p>
                      <div className="flex flex-wrap gap-2">
                        {optimalTimes.slice(0, 3).map((time, index) => (
                          <Button
                            key={index}
                            type="button"
                            variant="outline"
                            size="sm"
                            className="text-xs"
                            onClick={() => {
                              const now = new Date();
                              const dayOfWeek = ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'];
                              const targetDayIndex = dayOfWeek.indexOf(time.dayOfWeek);
                              const currentDayIndex = now.getDay();
                              const daysUntilTarget = (targetDayIndex - currentDayIndex + 7) % 7 || 7;
                              const targetDate = new Date(now);
                              targetDate.setDate(now.getDate() + daysUntilTarget);
                              form.setValue('scheduledDate', targetDate);
                              form.setValue('scheduledTime', `${time.hour.toString().padStart(2, '0')}:${time.minute.toString().padStart(2, '0')}`);
                            }}
                          >
                            {time.dayOfWeek} at {time.suggestedTime}
                          </Button>
                        ))}
                      </div>
                    </div>
                  )}
                </Form>
              </CardContent>
            </Card>
          </motion.div>

          {/* Actions */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.2 }}
            className="flex justify-end gap-3"
          >
            <Button
              variant="outline"
              onClick={handleSaveDraft}
              disabled={selectedAccounts.length === 0 || !content}
            >
              <Save className="mr-2 h-4 w-4" />
              Save Draft
            </Button>
            <Button
              onClick={form.handleSubmit(onSubmit)}
              disabled={
                selectedAccounts.length === 0 ||
                !content ||
                createPost.isPending ||
                createBulkPosts.isPending
              }
            >
              {scheduledDate ? (
                <>
                  <CalendarIcon className="mr-2 h-4 w-4" />
                  Schedule Post
                </>
              ) : (
                <>
                  <Send className="mr-2 h-4 w-4" />
                  Post Now
                </>
              )}
            </Button>
          </motion.div>
        </div>

        {/* Preview Panel */}
        <div className="space-y-6">
          {showPreview && getSelectedPlatforms().length > 0 ? (
            <motion.div
              initial={{ opacity: 0, x: 20 }}
              animate={{ opacity: 1, x: 0 }}
              className="space-y-4"
            >
              <h3 className="font-semibold">Preview</h3>
              {getSelectedPlatforms().map((platform) => {
                const config = platformConfig[platform];
                const Icon = config?.icon || Share2;
                const charCount = getCharacterCount(platform);

                return (
                  <Card key={platform}>
                    <CardHeader className="pb-2">
                      <div className="flex items-center gap-2">
                        <Icon className={cn('h-4 w-4', config?.color)} />
                        <span className="text-sm font-medium">{config?.label}</span>
                        <Badge
                          variant={charCount.isOver ? 'destructive' : 'secondary'}
                          className="ml-auto text-xs"
                        >
                          {charCount.current}/{charCount.limit}
                        </Badge>
                      </div>
                    </CardHeader>
                    <CardContent>
                      <div className="rounded-lg border p-3 bg-muted/30">
                        <p className="text-sm whitespace-pre-wrap">
                          {content || 'Your post content will appear here...'}
                        </p>
                        {hashtagsArray.length > 0 && (
                          <div className="flex flex-wrap gap-1 mt-2">
                            {hashtagsArray.map((tag, i) => (
                              <span
                                key={i}
                                className="text-xs text-primary"
                              >
                                {tag.startsWith('#') ? tag : '#' + tag}
                              </span>
                            ))}
                          </div>
                        )}
                      </div>
                      {charCount.isOver && (
                        <p className="text-xs text-destructive mt-2 flex items-center gap-1">
                          <AlertCircle className="h-3 w-3" />
                          Content exceeds character limit
                        </p>
                      )}
                    </CardContent>
                  </Card>
                );
              })}
            </motion.div>
          ) : (
            <Card className="border-dashed">
              <CardContent className="flex flex-col items-center justify-center py-12">
                <Eye className="h-8 w-8 text-muted-foreground mb-2" />
                <p className="text-sm text-muted-foreground text-center">
                  Select accounts and click Preview to see how your post will look
                </p>
              </CardContent>
            </Card>
          )}

          {/* Tips */}
          <Card className="bg-gradient-to-r from-blue-50 to-indigo-50 dark:from-blue-950/20 dark:to-indigo-950/20">
            <CardHeader className="pb-2">
              <CardTitle className="text-base flex items-center gap-2">
                <Sparkles className="h-4 w-4 text-primary" />
                Tips
              </CardTitle>
            </CardHeader>
            <CardContent>
              <ul className="text-sm text-muted-foreground space-y-2">
                <li className="flex items-start gap-2">
                  <CheckCircle2 className="h-4 w-4 text-blue-600 mt-0.5 flex-shrink-0" />
                  <span>Use platform-specific hashtags for better reach</span>
                </li>
                <li className="flex items-start gap-2">
                  <CheckCircle2 className="h-4 w-4 text-blue-600 mt-0.5 flex-shrink-0" />
                  <span>Schedule posts during optimal engagement times</span>
                </li>
                <li className="flex items-start gap-2">
                  <CheckCircle2 className="h-4 w-4 text-blue-600 mt-0.5 flex-shrink-0" />
                  <span>Add first comments to boost initial engagement</span>
                </li>
              </ul>
            </CardContent>
          </Card>
        </div>
      </div>
    </div>
  );
}
