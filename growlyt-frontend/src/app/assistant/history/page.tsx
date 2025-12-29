'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  History,
  MessageSquare,
  Star,
  Archive,
  Trash2,
  Search,
  Filter,
  ChevronLeft,
  Calendar,
  Clock,
  MoreVertical,
  Loader2,
  X,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
  DropdownMenuSeparator,
} from '@/components/ui/dropdown-menu';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { cn } from '@/lib/utils';
import { useConversations, useConversationActions } from '@/hooks/assistant';
import { useAssistantStore } from '@/stores/assistantStore';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import type { Conversation } from '@/types/assistant';
import { formatDistanceToNow, format } from 'date-fns';

type FilterType = 'all' | 'starred' | 'archived';

/**
 * Conversation History Page
 */
export default function ConversationHistoryPage() {
  const router = useRouter();
  const [searchQuery, setSearchQuery] = useState('');
  const [filter, setFilter] = useState<FilterType>('all');
  const [page, setPage] = useState(0);

  const { data: conversationsData, isLoading } = useConversations(page, 20);
  const { deleteConversation, toggleStar, archiveConversation, isDeleting } =
    useConversationActions();
  const setCurrentConversation = useAssistantStore((state) => state.setCurrentConversation);

  const conversations = conversationsData?.content || [];
  const totalPages = conversationsData?.totalPages || 0;

  // Filter and search
  const filteredConversations = conversations.filter((conv) => {
    // Apply status filter
    if (filter === 'starred' && !conv.isStarred) return false;
    if (filter === 'archived' && conv.status !== 'archived') return false;
    if (filter === 'all' && conv.status === 'archived') return false;

    // Apply search filter
    if (searchQuery) {
      const query = searchQuery.toLowerCase();
      return conv.title?.toLowerCase().includes(query);
    }

    return true;
  });

  // Group conversations by date
  const groupedConversations = groupByDate(filteredConversations);

  const handleOpenConversation = (conversationId: string) => {
    setCurrentConversation(conversationId);
    router.push('/assistant');
  };

  return (
    <div className="max-w-4xl mx-auto py-8 px-4">
      {/* Header */}
      <div className="flex items-center justify-between mb-8">
        <div className="flex items-center gap-4">
          <Link href="/assistant">
            <Button variant="ghost" size="icon">
              <ChevronLeft className="h-5 w-5" />
            </Button>
          </Link>
          <div>
            <h1 className="text-2xl font-bold flex items-center gap-2">
              <History className="h-6 w-6" />
              Conversation History
            </h1>
            <p className="text-muted-foreground">
              Browse and manage your past conversations
            </p>
          </div>
        </div>
      </div>

      {/* Filters */}
      <div className="flex flex-col sm:flex-row gap-4 mb-6">
        <div className="relative flex-1">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
          <Input
            placeholder="Search conversations..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="pl-9"
          />
          {searchQuery && (
            <button
              onClick={() => setSearchQuery('')}
              className="absolute right-3 top-1/2 -translate-y-1/2"
            >
              <X className="h-4 w-4 text-muted-foreground hover:text-foreground" />
            </button>
          )}
        </div>
        <Select value={filter} onValueChange={(value) => setFilter(value as FilterType)}>
          <SelectTrigger className="w-40">
            <Filter className="h-4 w-4 mr-2" />
            <SelectValue placeholder="Filter" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="all">All Conversations</SelectItem>
            <SelectItem value="starred">Starred</SelectItem>
            <SelectItem value="archived">Archived</SelectItem>
          </SelectContent>
        </Select>
      </div>

      {/* Conversation List */}
      {isLoading ? (
        <div className="space-y-4">
          {[...Array(5)].map((_, i) => (
            <Skeleton key={i} className="h-24 w-full" />
          ))}
        </div>
      ) : filteredConversations.length === 0 ? (
        <div className="text-center py-16">
          <MessageSquare className="h-12 w-12 text-muted-foreground mx-auto mb-4" />
          <h3 className="text-lg font-medium mb-2">No conversations found</h3>
          <p className="text-muted-foreground mb-4">
            {searchQuery
              ? 'Try adjusting your search terms'
              : filter === 'starred'
                ? "You haven't starred any conversations yet"
                : filter === 'archived'
                  ? "You haven't archived any conversations yet"
                  : 'Start a new conversation with the AI assistant'}
          </p>
          <Link href="/assistant">
            <Button>Start New Conversation</Button>
          </Link>
        </div>
      ) : (
        <div className="space-y-8">
          {Object.entries(groupedConversations).map(([dateGroup, convs]) => (
            <div key={dateGroup}>
              <h3 className="text-sm font-medium text-muted-foreground mb-3 flex items-center gap-2">
                <Calendar className="h-4 w-4" />
                {dateGroup}
              </h3>
              <div className="space-y-2">
                <AnimatePresence mode="popLayout">
                  {convs.map((conversation) => (
                    <ConversationRow
                      key={conversation.id}
                      conversation={conversation}
                      onClick={() => handleOpenConversation(conversation.id)}
                      onDelete={() => deleteConversation(conversation.id)}
                      onToggleStar={() => toggleStar(conversation.id)}
                      onArchive={() => archiveConversation(conversation.id)}
                      isDeleting={isDeleting}
                    />
                  ))}
                </AnimatePresence>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Pagination */}
      {totalPages > 1 && (
        <div className="flex items-center justify-center gap-4 mt-8">
          <Button
            variant="outline"
            onClick={() => setPage((p) => Math.max(0, p - 1))}
            disabled={page === 0}
          >
            Previous
          </Button>
          <span className="text-sm text-muted-foreground">
            Page {page + 1} of {totalPages}
          </span>
          <Button
            variant="outline"
            onClick={() => setPage((p) => p + 1)}
            disabled={page >= totalPages - 1}
          >
            Next
          </Button>
        </div>
      )}
    </div>
  );
}

/**
 * Conversation row component
 */
function ConversationRow({
  conversation,
  onClick,
  onDelete,
  onToggleStar,
  onArchive,
  isDeleting,
}: {
  conversation: Conversation;
  onClick: () => void;
  onDelete: () => void;
  onToggleStar: () => void;
  onArchive: () => void;
  isDeleting: boolean;
}) {
  const lastMessageDate = conversation.lastMessageAt
    ? new Date(conversation.lastMessageAt)
    : new Date(conversation.createdAt);

  return (
    <motion.div
      layout
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, x: -100 }}
      className="group flex items-center gap-4 p-4 bg-background border rounded-lg hover:border-primary/50 hover:shadow-sm transition-all cursor-pointer"
      onClick={onClick}
    >
      <div className="flex-shrink-0 w-10 h-10 rounded-full bg-primary/10 flex items-center justify-center">
        <MessageSquare className="h-5 w-5 text-primary" />
      </div>

      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-2">
          <h4 className="font-medium truncate">
            {conversation.title || 'Untitled conversation'}
          </h4>
          {conversation.isStarred && (
            <Star className="h-4 w-4 text-yellow-500 fill-yellow-500 flex-shrink-0" />
          )}
          {conversation.status === 'archived' && (
            <Badge variant="secondary" className="flex-shrink-0">
              Archived
            </Badge>
          )}
        </div>
        <div className="flex items-center gap-4 mt-1">
          <span className="text-sm text-muted-foreground">
            {conversation.messageCount} messages
          </span>
          <span className="text-sm text-muted-foreground flex items-center gap-1">
            <Clock className="h-3 w-3" />
            {formatDistanceToNow(lastMessageDate, { addSuffix: true })}
          </span>
        </div>
      </div>

      <DropdownMenu>
        <DropdownMenuTrigger asChild>
          <Button
            variant="ghost"
            size="icon"
            className="opacity-0 group-hover:opacity-100 transition-opacity"
            onClick={(e) => e.stopPropagation()}
          >
            <MoreVertical className="h-4 w-4" />
          </Button>
        </DropdownMenuTrigger>
        <DropdownMenuContent align="end">
          <DropdownMenuItem onClick={(e) => { e.stopPropagation(); onToggleStar(); }}>
            <Star className={cn(
              "h-4 w-4 mr-2",
              conversation.isStarred && "text-yellow-500 fill-yellow-500"
            )} />
            {conversation.isStarred ? 'Unstar' : 'Star'}
          </DropdownMenuItem>
          {conversation.status !== 'archived' && (
            <DropdownMenuItem onClick={(e) => { e.stopPropagation(); onArchive(); }}>
              <Archive className="h-4 w-4 mr-2" />
              Archive
            </DropdownMenuItem>
          )}
          <DropdownMenuSeparator />
          <DropdownMenuItem
            onClick={(e) => { e.stopPropagation(); onDelete(); }}
            className="text-destructive"
            disabled={isDeleting}
          >
            {isDeleting ? (
              <Loader2 className="h-4 w-4 mr-2 animate-spin" />
            ) : (
              <Trash2 className="h-4 w-4 mr-2" />
            )}
            Delete
          </DropdownMenuItem>
        </DropdownMenuContent>
      </DropdownMenu>
    </motion.div>
  );
}

/**
 * Group conversations by date
 */
function groupByDate(conversations: Conversation[]): Record<string, Conversation[]> {
  const groups: Record<string, Conversation[]> = {};

  conversations.forEach((conv) => {
    const date = new Date(conv.lastMessageAt || conv.createdAt);
    const today = new Date();
    const yesterday = new Date(today);
    yesterday.setDate(yesterday.getDate() - 1);
    const lastWeek = new Date(today);
    lastWeek.setDate(lastWeek.getDate() - 7);

    let group: string;
    if (date.toDateString() === today.toDateString()) {
      group = 'Today';
    } else if (date.toDateString() === yesterday.toDateString()) {
      group = 'Yesterday';
    } else if (date > lastWeek) {
      group = 'This Week';
    } else if (date.getMonth() === today.getMonth() && date.getFullYear() === today.getFullYear()) {
      group = 'This Month';
    } else {
      group = format(date, 'MMMM yyyy');
    }

    if (!groups[group]) {
      groups[group] = [];
    }
    groups[group].push(conv);
  });

  return groups;
}
