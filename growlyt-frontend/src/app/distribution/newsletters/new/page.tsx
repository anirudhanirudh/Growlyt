'use client';

import { useState, useCallback } from 'react';
import { useRouter } from 'next/navigation';
import { motion } from 'framer-motion';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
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
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import { Calendar } from '@/components/ui/calendar';
import { Popover, PopoverContent, PopoverTrigger } from '@/components/ui/popover';
import {
  ArrowLeft,
  Mail,
  Plus,
  Trash2,
  MoveUp,
  MoveDown,
  Type,
  AlignLeft,
  Image,
  MousePointerClick,
  Minus,
  List,
  Quote,
  Code,
  Save,
  Send,
  Calendar as CalendarIcon,
  Eye,
  Clock,
  AlertCircle,
} from 'lucide-react';
import {
  useEmailIntegrations,
  useCreateNewsletter,
  useScheduleNewsletter,
  useSendNewsletterNow,
} from '@/hooks/useDistribution';
import { cn } from '@/lib/utils';
import type {
  NewsletterBlock,
  NewsletterBlockType,
  EmailIntegration,
} from '@/types/distribution';
import Link from 'next/link';
import { format } from 'date-fns';

const blockTypeConfig: Record<NewsletterBlockType, {
  label: string;
  icon: React.ComponentType<{ className?: string }>;
  description: string;
}> = {
  heading: { label: 'Heading', icon: Type, description: 'Add a title or section heading' },
  paragraph: { label: 'Paragraph', icon: AlignLeft, description: 'Add body text' },
  image: { label: 'Image', icon: Image, description: 'Add an image' },
  button: { label: 'Button', icon: MousePointerClick, description: 'Add a call-to-action button' },
  divider: { label: 'Divider', icon: Minus, description: 'Add a horizontal line' },
  list: { label: 'List', icon: List, description: 'Add a bulleted or numbered list' },
  quote: { label: 'Quote', icon: Quote, description: 'Add a blockquote' },
  html: { label: 'HTML', icon: Code, description: 'Add custom HTML code' },
};

function generateBlockId(): string {
  return `block-${Date.now()}-${Math.random().toString(36).substring(2, 9)}`;
}

function BlockEditor({
  block,
  onUpdate,
  onDelete,
  onMoveUp,
  onMoveDown,
  isFirst,
  isLast,
}: {
  block: NewsletterBlock;
  onUpdate: (block: NewsletterBlock) => void;
  onDelete: () => void;
  onMoveUp: () => void;
  onMoveDown: () => void;
  isFirst: boolean;
  isLast: boolean;
}) {
  const config = blockTypeConfig[block.type];
  const Icon = config.icon;

  return (
    <Card className="relative group">
      <CardContent className="p-4">
        <div className="flex items-start gap-3">
          <div className="flex h-8 w-8 items-center justify-center rounded bg-muted text-muted-foreground flex-shrink-0">
            <Icon className="h-4 w-4" />
          </div>
          <div className="flex-1 min-w-0">
            <div className="flex items-center justify-between mb-2">
              <span className="text-sm font-medium">{config.label}</span>
              <div className="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
                <Button
                  variant="ghost"
                  size="icon"
                  className="h-7 w-7"
                  onClick={onMoveUp}
                  disabled={isFirst}
                >
                  <MoveUp className="h-3.5 w-3.5" />
                </Button>
                <Button
                  variant="ghost"
                  size="icon"
                  className="h-7 w-7"
                  onClick={onMoveDown}
                  disabled={isLast}
                >
                  <MoveDown className="h-3.5 w-3.5" />
                </Button>
                <Button
                  variant="ghost"
                  size="icon"
                  className="h-7 w-7 text-destructive hover:text-destructive"
                  onClick={onDelete}
                >
                  <Trash2 className="h-3.5 w-3.5" />
                </Button>
              </div>
            </div>

            {block.type === 'heading' && (
              <div className="space-y-2">
                <Input
                  placeholder="Enter heading text..."
                  value={block.content}
                  onChange={(e) => onUpdate({ ...block, content: e.target.value })}
                />
                <Select
                  value={String(block.settings?.level || 1)}
                  onValueChange={(v) =>
                    onUpdate({ ...block, settings: { ...block.settings, level: Number(v) } })
                  }
                >
                  <SelectTrigger className="w-32">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="1">H1</SelectItem>
                    <SelectItem value="2">H2</SelectItem>
                    <SelectItem value="3">H3</SelectItem>
                  </SelectContent>
                </Select>
              </div>
            )}

            {block.type === 'paragraph' && (
              <Textarea
                placeholder="Enter paragraph text..."
                value={block.content}
                onChange={(e) => onUpdate({ ...block, content: e.target.value })}
                rows={3}
              />
            )}

            {block.type === 'image' && (
              <div className="space-y-2">
                <Input
                  placeholder="Image URL..."
                  value={block.settings?.imageUrl || ''}
                  onChange={(e) =>
                    onUpdate({ ...block, settings: { ...block.settings, imageUrl: e.target.value } })
                  }
                />
                <Input
                  placeholder="Alt text..."
                  value={block.settings?.imageAlt || ''}
                  onChange={(e) =>
                    onUpdate({ ...block, settings: { ...block.settings, imageAlt: e.target.value } })
                  }
                />
              </div>
            )}

            {block.type === 'button' && (
              <div className="space-y-2">
                <Input
                  placeholder="Button text..."
                  value={block.settings?.buttonText || ''}
                  onChange={(e) =>
                    onUpdate({ ...block, settings: { ...block.settings, buttonText: e.target.value } })
                  }
                />
                <Input
                  placeholder="Button URL..."
                  value={block.settings?.buttonUrl || ''}
                  onChange={(e) =>
                    onUpdate({ ...block, settings: { ...block.settings, buttonUrl: e.target.value } })
                  }
                />
              </div>
            )}

            {block.type === 'divider' && (
              <div className="py-2">
                <hr className="border-muted-foreground/20" />
              </div>
            )}

            {block.type === 'list' && (
              <div className="space-y-2">
                <Select
                  value={block.settings?.listStyle || 'bullet'}
                  onValueChange={(v) =>
                    onUpdate({ ...block, settings: { ...block.settings, listStyle: v as 'bullet' | 'numbered' } })
                  }
                >
                  <SelectTrigger className="w-32">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="bullet">Bullet</SelectItem>
                    <SelectItem value="numbered">Numbered</SelectItem>
                  </SelectContent>
                </Select>
                <Textarea
                  placeholder="Enter list items (one per line)..."
                  value={block.content}
                  onChange={(e) => onUpdate({ ...block, content: e.target.value })}
                  rows={4}
                />
              </div>
            )}

            {block.type === 'quote' && (
              <Textarea
                placeholder="Enter quote text..."
                value={block.content}
                onChange={(e) => onUpdate({ ...block, content: e.target.value })}
                rows={2}
                className="border-l-4 border-primary"
              />
            )}

            {block.type === 'html' && (
              <Textarea
                placeholder="Enter custom HTML..."
                value={block.content}
                onChange={(e) => onUpdate({ ...block, content: e.target.value })}
                rows={4}
                className="font-mono text-sm"
              />
            )}
          </div>
        </div>
      </CardContent>
    </Card>
  );
}

export default function NewNewsletterPage() {
  const router = useRouter();
  const { data: integrations, isLoading: isLoadingIntegrations } = useEmailIntegrations();
  const createNewsletter = useCreateNewsletter();
  const scheduleNewsletter = useScheduleNewsletter();
  const sendNewsletterNow = useSendNewsletterNow();

  // Form state
  const [title, setTitle] = useState('');
  const [subject, setSubject] = useState('');
  const [preheader, setPreheader] = useState('');
  const [fromName, setFromName] = useState('');
  const [fromEmail, setFromEmail] = useState('');
  const [replyTo, setReplyTo] = useState('');
  const [selectedIntegrationId, setSelectedIntegrationId] = useState<string>('');
  const [selectedListIds, setSelectedListIds] = useState<string[]>([]);
  const [blocks, setBlocks] = useState<NewsletterBlock[]>([]);

  // Dialog state
  const [isAddBlockOpen, setIsAddBlockOpen] = useState(false);
  const [isScheduleOpen, setIsScheduleOpen] = useState(false);
  const [isPreviewOpen, setIsPreviewOpen] = useState(false);
  const [scheduleDate, setScheduleDate] = useState<Date>();
  const [scheduleTime, setScheduleTime] = useState('09:00');

  // Validation
  const [errors, setErrors] = useState<Record<string, string>>({});

  const selectedIntegration = integrations?.find((i) => i.id === selectedIntegrationId);

  const validateForm = useCallback((): boolean => {
    const newErrors: Record<string, string> = {};

    if (!title.trim()) newErrors.title = 'Title is required';
    if (!subject.trim()) newErrors.subject = 'Subject is required';
    if (!fromName.trim()) newErrors.fromName = 'From name is required';
    if (!fromEmail.trim()) newErrors.fromEmail = 'From email is required';
    if (selectedListIds.length === 0) newErrors.lists = 'At least one mailing list is required';
    if (blocks.length === 0) newErrors.content = 'At least one content block is required';

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  }, [title, subject, fromName, fromEmail, selectedListIds, blocks]);

  const handleAddBlock = (type: NewsletterBlockType) => {
    const newBlock: NewsletterBlock = {
      id: generateBlockId(),
      type,
      content: '',
      order: blocks.length,
      settings: type === 'heading' ? { level: 2 } : undefined,
    };
    setBlocks([...blocks, newBlock]);
    setIsAddBlockOpen(false);
  };

  const handleUpdateBlock = (index: number, updatedBlock: NewsletterBlock) => {
    const newBlocks = [...blocks];
    newBlocks[index] = updatedBlock;
    setBlocks(newBlocks);
  };

  const handleDeleteBlock = (index: number) => {
    setBlocks(blocks.filter((_, i) => i !== index));
  };

  const handleMoveBlock = (index: number, direction: 'up' | 'down') => {
    const newBlocks = [...blocks];
    const targetIndex = direction === 'up' ? index - 1 : index + 1;
    [newBlocks[index], newBlocks[targetIndex]] = [newBlocks[targetIndex], newBlocks[index]];
    // Update order
    newBlocks.forEach((block, i) => {
      block.order = i;
    });
    setBlocks(newBlocks);
  };

  const handleToggleList = (listId: string) => {
    setSelectedListIds((prev) =>
      prev.includes(listId) ? prev.filter((id) => id !== listId) : [...prev, listId]
    );
  };

  const handleSaveDraft = async () => {
    if (!validateForm()) return;

    try {
      await createNewsletter.mutateAsync({
        integrationId: selectedIntegrationId || undefined,
        title,
        subject,
        preheader: preheader || undefined,
        fromName,
        fromEmail,
        replyTo: replyTo || undefined,
        content: blocks,
        listIds: selectedListIds,
      });
      router.push('/distribution/newsletters');
    } catch {
      // Error handled by mutation
    }
  };

  const handleSchedule = async () => {
    if (!validateForm() || !scheduleDate) return;

    try {
      const newsletter = await createNewsletter.mutateAsync({
        integrationId: selectedIntegrationId || undefined,
        title,
        subject,
        preheader: preheader || undefined,
        fromName,
        fromEmail,
        replyTo: replyTo || undefined,
        content: blocks,
        listIds: selectedListIds,
      });

      const [hours, minutes] = scheduleTime.split(':').map(Number);
      const scheduledAt = new Date(scheduleDate);
      scheduledAt.setHours(hours, minutes, 0, 0);

      await scheduleNewsletter.mutateAsync({
        newsletterId: newsletter.id,
        data: { scheduledAt: scheduledAt.toISOString() },
      });

      setIsScheduleOpen(false);
      router.push('/distribution/newsletters');
    } catch {
      // Error handled by mutation
    }
  };

  const handleSendNow = async () => {
    if (!validateForm()) return;

    try {
      const newsletter = await createNewsletter.mutateAsync({
        integrationId: selectedIntegrationId || undefined,
        title,
        subject,
        preheader: preheader || undefined,
        fromName,
        fromEmail,
        replyTo: replyTo || undefined,
        content: blocks,
        listIds: selectedListIds,
      });

      await sendNewsletterNow.mutateAsync(newsletter.id);
      router.push('/distribution/newsletters');
    } catch {
      // Error handled by mutation
    }
  };

  const isSaving = createNewsletter.isPending || scheduleNewsletter.isPending || sendNewsletterNow.isPending;

  return (
    <div className="space-y-8">
      {/* Page Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between"
      >
        <div className="flex items-center gap-4">
          <Button variant="ghost" size="icon" asChild>
            <Link href="/distribution/newsletters">
              <ArrowLeft className="h-5 w-5" />
            </Link>
          </Button>
          <div>
            <h1 className="text-3xl font-bold tracking-tight">Create Newsletter</h1>
            <p className="text-muted-foreground">
              Compose and send an email newsletter to your subscribers
            </p>
          </div>
        </div>
        <div className="flex items-center gap-2">
          <Button variant="outline" onClick={() => setIsPreviewOpen(true)} disabled={blocks.length === 0}>
            <Eye className="mr-2 h-4 w-4" />
            Preview
          </Button>
          <Button variant="outline" onClick={handleSaveDraft} disabled={isSaving}>
            <Save className="mr-2 h-4 w-4" />
            Save Draft
          </Button>
          <Button variant="outline" onClick={() => setIsScheduleOpen(true)} disabled={isSaving}>
            <Clock className="mr-2 h-4 w-4" />
            Schedule
          </Button>
          <Button onClick={handleSendNow} disabled={isSaving}>
            <Send className="mr-2 h-4 w-4" />
            Send Now
          </Button>
        </div>
      </motion.div>

      <div className="grid gap-8 lg:grid-cols-3">
        {/* Main Content */}
        <div className="lg:col-span-2 space-y-6">
          {/* Basic Info */}
          <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 0.05 }}>
            <Card>
              <CardHeader>
                <CardTitle>Newsletter Details</CardTitle>
                <CardDescription>Basic information about your newsletter</CardDescription>
              </CardHeader>
              <CardContent className="space-y-4">
                <div className="space-y-2">
                  <Label htmlFor="title">Internal Title *</Label>
                  <Input
                    id="title"
                    placeholder="e.g., Monthly Update - January 2025"
                    value={title}
                    onChange={(e) => setTitle(e.target.value)}
                    className={errors.title ? 'border-destructive' : ''}
                  />
                  {errors.title && (
                    <p className="text-sm text-destructive flex items-center gap-1">
                      <AlertCircle className="h-3.5 w-3.5" />
                      {errors.title}
                    </p>
                  )}
                </div>

                <div className="space-y-2">
                  <Label htmlFor="subject">Email Subject *</Label>
                  <Input
                    id="subject"
                    placeholder="e.g., 🚀 Your January Update is Here!"
                    value={subject}
                    onChange={(e) => setSubject(e.target.value)}
                    className={errors.subject ? 'border-destructive' : ''}
                  />
                  {errors.subject && (
                    <p className="text-sm text-destructive flex items-center gap-1">
                      <AlertCircle className="h-3.5 w-3.5" />
                      {errors.subject}
                    </p>
                  )}
                </div>

                <div className="space-y-2">
                  <Label htmlFor="preheader">Preheader Text</Label>
                  <Input
                    id="preheader"
                    placeholder="Preview text shown in inbox (optional)"
                    value={preheader}
                    onChange={(e) => setPreheader(e.target.value)}
                  />
                  <p className="text-xs text-muted-foreground">
                    This text appears after the subject line in most email clients
                  </p>
                </div>
              </CardContent>
            </Card>
          </motion.div>

          {/* Sender Info */}
          <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 0.1 }}>
            <Card>
              <CardHeader>
                <CardTitle>Sender Information</CardTitle>
                <CardDescription>Who this email is from</CardDescription>
              </CardHeader>
              <CardContent className="space-y-4">
                <div className="grid gap-4 sm:grid-cols-2">
                  <div className="space-y-2">
                    <Label htmlFor="fromName">From Name *</Label>
                    <Input
                      id="fromName"
                      placeholder="e.g., John from Acme"
                      value={fromName}
                      onChange={(e) => setFromName(e.target.value)}
                      className={errors.fromName ? 'border-destructive' : ''}
                    />
                    {errors.fromName && (
                      <p className="text-sm text-destructive flex items-center gap-1">
                        <AlertCircle className="h-3.5 w-3.5" />
                        {errors.fromName}
                      </p>
                    )}
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="fromEmail">From Email *</Label>
                    <Input
                      id="fromEmail"
                      type="email"
                      placeholder="e.g., hello@acme.com"
                      value={fromEmail}
                      onChange={(e) => setFromEmail(e.target.value)}
                      className={errors.fromEmail ? 'border-destructive' : ''}
                    />
                    {errors.fromEmail && (
                      <p className="text-sm text-destructive flex items-center gap-1">
                        <AlertCircle className="h-3.5 w-3.5" />
                        {errors.fromEmail}
                      </p>
                    )}
                  </div>
                </div>
                <div className="space-y-2">
                  <Label htmlFor="replyTo">Reply-To Email</Label>
                  <Input
                    id="replyTo"
                    type="email"
                    placeholder="e.g., support@acme.com (optional)"
                    value={replyTo}
                    onChange={(e) => setReplyTo(e.target.value)}
                  />
                </div>
              </CardContent>
            </Card>
          </motion.div>

          {/* Content Blocks */}
          <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 0.15 }}>
            <Card>
              <CardHeader>
                <div className="flex items-center justify-between">
                  <div>
                    <CardTitle>Content</CardTitle>
                    <CardDescription>Build your newsletter content</CardDescription>
                  </div>
                  <Button onClick={() => setIsAddBlockOpen(true)}>
                    <Plus className="mr-2 h-4 w-4" />
                    Add Block
                  </Button>
                </div>
              </CardHeader>
              <CardContent>
                {errors.content && (
                  <div className="mb-4 p-3 rounded-lg bg-destructive/10 text-destructive text-sm flex items-center gap-2">
                    <AlertCircle className="h-4 w-4" />
                    {errors.content}
                  </div>
                )}

                {blocks.length === 0 ? (
                  <div className="border-2 border-dashed rounded-lg p-8 text-center">
                    <Mail className="mx-auto h-12 w-12 text-muted-foreground mb-4" />
                    <h3 className="font-medium mb-1">No content yet</h3>
                    <p className="text-sm text-muted-foreground mb-4">
                      Add blocks to build your newsletter content
                    </p>
                    <Button variant="outline" onClick={() => setIsAddBlockOpen(true)}>
                      <Plus className="mr-2 h-4 w-4" />
                      Add First Block
                    </Button>
                  </div>
                ) : (
                  <div className="space-y-4">
                    {blocks.map((block, index) => (
                      <BlockEditor
                        key={block.id}
                        block={block}
                        onUpdate={(updated) => handleUpdateBlock(index, updated)}
                        onDelete={() => handleDeleteBlock(index)}
                        onMoveUp={() => handleMoveBlock(index, 'up')}
                        onMoveDown={() => handleMoveBlock(index, 'down')}
                        isFirst={index === 0}
                        isLast={index === blocks.length - 1}
                      />
                    ))}
                  </div>
                )}
              </CardContent>
            </Card>
          </motion.div>
        </div>

        {/* Sidebar */}
        <div className="space-y-6">
          {/* Email Platform */}
          <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 0.2 }}>
            <Card>
              <CardHeader>
                <CardTitle>Email Platform</CardTitle>
                <CardDescription>Select connected email service</CardDescription>
              </CardHeader>
              <CardContent>
                {isLoadingIntegrations ? (
                  <Skeleton className="h-10 w-full" />
                ) : integrations && integrations.length > 0 ? (
                  <Select value={selectedIntegrationId} onValueChange={setSelectedIntegrationId}>
                    <SelectTrigger>
                      <SelectValue placeholder="Select platform" />
                    </SelectTrigger>
                    <SelectContent>
                      {integrations.map((integration) => (
                        <SelectItem key={integration.id} value={integration.id}>
                          {integration.platformLabel} - {integration.accountName}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                ) : (
                  <div className="text-center py-4">
                    <p className="text-sm text-muted-foreground mb-2">No email platforms connected</p>
                    <Button variant="outline" size="sm" asChild>
                      <Link href="/distribution/newsletters/integrations">Connect Platform</Link>
                    </Button>
                  </div>
                )}
              </CardContent>
            </Card>
          </motion.div>

          {/* Mailing Lists */}
          <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 0.25 }}>
            <Card>
              <CardHeader>
                <CardTitle>Recipients</CardTitle>
                <CardDescription>Select mailing lists to send to</CardDescription>
              </CardHeader>
              <CardContent>
                {errors.lists && (
                  <div className="mb-3 p-2 rounded bg-destructive/10 text-destructive text-sm flex items-center gap-2">
                    <AlertCircle className="h-3.5 w-3.5" />
                    {errors.lists}
                  </div>
                )}

                {selectedIntegration ? (
                  selectedIntegration.lists.length > 0 ? (
                    <div className="space-y-2">
                      {selectedIntegration.lists.map((list) => (
                        <div
                          key={list.id}
                          className={cn(
                            'flex items-center justify-between p-3 rounded-lg border cursor-pointer transition-colors',
                            selectedListIds.includes(list.id)
                              ? 'border-primary bg-primary/5'
                              : 'hover:bg-muted'
                          )}
                          onClick={() => handleToggleList(list.id)}
                        >
                          <div>
                            <p className="font-medium text-sm">{list.name}</p>
                            <p className="text-xs text-muted-foreground">
                              {list.memberCount.toLocaleString()} subscribers
                            </p>
                          </div>
                          {selectedListIds.includes(list.id) && (
                            <Badge variant="default" className="text-xs">
                              Selected
                            </Badge>
                          )}
                        </div>
                      ))}
                    </div>
                  ) : (
                    <p className="text-sm text-muted-foreground text-center py-4">
                      No mailing lists found
                    </p>
                  )
                ) : (
                  <p className="text-sm text-muted-foreground text-center py-4">
                    Select an email platform first
                  </p>
                )}

                {selectedListIds.length > 0 && (
                  <div className="mt-4 pt-4 border-t">
                    <p className="text-sm font-medium">
                      Total recipients:{' '}
                      <span className="text-primary">
                        {selectedIntegration?.lists
                          .filter((l) => selectedListIds.includes(l.id))
                          .reduce((sum, l) => sum + l.memberCount, 0)
                          .toLocaleString()}
                      </span>
                    </p>
                  </div>
                )}
              </CardContent>
            </Card>
          </motion.div>
        </div>
      </div>

      {/* Add Block Dialog */}
      <Dialog open={isAddBlockOpen} onOpenChange={setIsAddBlockOpen}>
        <DialogContent className="sm:max-w-md">
          <DialogHeader>
            <DialogTitle>Add Content Block</DialogTitle>
            <DialogDescription>Select a block type to add to your newsletter</DialogDescription>
          </DialogHeader>
          <div className="grid grid-cols-2 gap-2 py-4">
            {(Object.entries(blockTypeConfig) as [NewsletterBlockType, typeof blockTypeConfig[NewsletterBlockType]][]).map(
              ([type, config]) => {
                const Icon = config.icon;
                return (
                  <Button
                    key={type}
                    variant="outline"
                    className="h-auto flex-col items-start p-4 justify-start"
                    onClick={() => handleAddBlock(type)}
                  >
                    <Icon className="h-5 w-5 mb-2" />
                    <span className="font-medium">{config.label}</span>
                    <span className="text-xs text-muted-foreground text-left">{config.description}</span>
                  </Button>
                );
              }
            )}
          </div>
        </DialogContent>
      </Dialog>

      {/* Schedule Dialog */}
      <Dialog open={isScheduleOpen} onOpenChange={setIsScheduleOpen}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Schedule Newsletter</DialogTitle>
            <DialogDescription>Choose when to send this newsletter</DialogDescription>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div className="space-y-2">
              <Label>Date</Label>
              <Popover>
                <PopoverTrigger asChild>
                  <Button
                    variant="outline"
                    className={cn(
                      'w-full justify-start text-left font-normal',
                      !scheduleDate && 'text-muted-foreground'
                    )}
                  >
                    <CalendarIcon className="mr-2 h-4 w-4" />
                    {scheduleDate ? format(scheduleDate, 'PPP') : 'Pick a date'}
                  </Button>
                </PopoverTrigger>
                <PopoverContent className="w-auto p-0" align="start">
                  <Calendar
                    mode="single"
                    selected={scheduleDate}
                    onSelect={setScheduleDate}
                    disabled={(date) => date < new Date()}
                    initialFocus
                  />
                </PopoverContent>
              </Popover>
            </div>
            <div className="space-y-2">
              <Label htmlFor="time">Time</Label>
              <Input
                id="time"
                type="time"
                value={scheduleTime}
                onChange={(e) => setScheduleTime(e.target.value)}
              />
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setIsScheduleOpen(false)}>
              Cancel
            </Button>
            <Button onClick={handleSchedule} disabled={!scheduleDate || isSaving}>
              <CalendarIcon className="mr-2 h-4 w-4" />
              Schedule
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Preview Dialog */}
      <Dialog open={isPreviewOpen} onOpenChange={setIsPreviewOpen}>
        <DialogContent className="sm:max-w-2xl max-h-[80vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>Newsletter Preview</DialogTitle>
            <DialogDescription>Preview how your newsletter will look</DialogDescription>
          </DialogHeader>
          <div className="border rounded-lg p-6 bg-white">
            <div className="space-y-4">
              <div className="text-sm text-muted-foreground">
                <p>
                  <strong>From:</strong> {fromName} &lt;{fromEmail}&gt;
                </p>
                <p>
                  <strong>Subject:</strong> {subject}
                </p>
                {preheader && (
                  <p>
                    <strong>Preheader:</strong> {preheader}
                  </p>
                )}
              </div>
              <hr />
              <div className="space-y-4">
                {blocks.map((block) => {
                  switch (block.type) {
                    case 'heading':
                      const HeadingTag = `h${block.settings?.level || 2}` as keyof JSX.IntrinsicElements;
                      return (
                        <HeadingTag
                          key={block.id}
                          className={cn(
                            'font-bold',
                            block.settings?.level === 1 && 'text-3xl',
                            block.settings?.level === 2 && 'text-2xl',
                            block.settings?.level === 3 && 'text-xl'
                          )}
                        >
                          {block.content || 'Heading'}
                        </HeadingTag>
                      );
                    case 'paragraph':
                      return (
                        <p key={block.id} className="text-base">
                          {block.content || 'Paragraph text...'}
                        </p>
                      );
                    case 'image':
                      return block.settings?.imageUrl ? (
                        <img
                          key={block.id}
                          src={block.settings.imageUrl}
                          alt={block.settings.imageAlt || ''}
                          className="max-w-full h-auto rounded"
                        />
                      ) : (
                        <div key={block.id} className="bg-muted rounded p-8 text-center text-muted-foreground">
                          Image placeholder
                        </div>
                      );
                    case 'button':
                      return (
                        <div key={block.id}>
                          <a
                            href={block.settings?.buttonUrl || '#'}
                            className="inline-block px-6 py-3 bg-primary text-primary-foreground rounded-md font-medium"
                          >
                            {block.settings?.buttonText || 'Button'}
                          </a>
                        </div>
                      );
                    case 'divider':
                      return <hr key={block.id} className="my-4" />;
                    case 'list':
                      const ListTag = block.settings?.listStyle === 'numbered' ? 'ol' : 'ul';
                      const items = block.content.split('\n').filter(Boolean);
                      return (
                        <ListTag key={block.id} className={cn('pl-6', ListTag === 'ul' ? 'list-disc' : 'list-decimal')}>
                          {items.map((item, i) => (
                            <li key={i}>{item}</li>
                          ))}
                        </ListTag>
                      );
                    case 'quote':
                      return (
                        <blockquote key={block.id} className="border-l-4 border-primary pl-4 italic">
                          {block.content || 'Quote text...'}
                        </blockquote>
                      );
                    case 'html':
                      return (
                        <div
                          key={block.id}
                          dangerouslySetInnerHTML={{ __html: block.content }}
                        />
                      );
                    default:
                      return null;
                  }
                })}
              </div>
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setIsPreviewOpen(false)}>
              Close
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}
