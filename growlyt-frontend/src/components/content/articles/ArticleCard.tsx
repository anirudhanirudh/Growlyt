'use client';

import { motion } from 'framer-motion';
import Image from 'next/image';
import { Card, CardContent, CardHeader } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import { ContentStatusBadge } from '../shared/ContentStatusBadge';
import { SEOScoreRing } from '../shared/SEOScoreRing';
import {
  FileText,
  MoreHorizontal,
  Edit,
  Eye,
  Globe,
  Trash2,
  Clock,
  BarChart3,
  Copy,
  ExternalLink,
  Calendar,
  Send,
} from 'lucide-react';
import { formatRelativeTime, formatNumber, truncate } from '@/lib/utils';
import type { Article } from '@/types/content';

interface ArticleCardProps {
  article: Article;
  onClick?: () => void;
  onEdit?: () => void;
  onView?: () => void;
  onPublish?: () => void;
  onUnpublish?: () => void;
  onDelete?: () => void;
  onDuplicate?: () => void;
  index?: number;
}

const contentTypeLabels: Record<string, string> = {
  BLOG_POST: 'Blog Post',
  LANDING_PAGE: 'Landing Page',
  GUIDE: 'Guide',
  LISTICLE: 'Listicle',
  COMPARISON: 'Comparison',
  HOW_TO: 'How-To',
  NEWS: 'News',
  CASE_STUDY: 'Case Study',
  FAQ: 'FAQ',
};

export function ArticleCard({
  article,
  onClick,
  onEdit,
  onView,
  onPublish,
  onUnpublish,
  onDelete,
  onDuplicate,
  index = 0,
}: ArticleCardProps) {
  const isPublished = article.status === 'PUBLISHED';
  const isScheduled = article.status === 'SCHEDULED';

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ delay: index * 0.05 }}
    >
      <Card
        className="hover:shadow-md transition-all cursor-pointer group overflow-hidden"
        onClick={onClick}
      >
        {/* Featured Image */}
        {article.featuredImage && (
          <div className="relative h-40 w-full overflow-hidden bg-muted">
            <Image
              src={article.featuredImage.url}
              alt={article.featuredImage.alt || article.title}
              fill
              className="object-cover group-hover:scale-105 transition-transform duration-300"
            />
            <div className="absolute inset-0 bg-gradient-to-t from-black/50 to-transparent" />
            <div className="absolute bottom-3 left-3 right-3 flex items-center justify-between">
              <ContentStatusBadge status={article.status} />
              <SEOScoreRing score={article.seoScore} size="sm" />
            </div>
          </div>
        )}

        <CardHeader className={article.featuredImage ? 'pt-4 pb-2' : 'pb-2'}>
          <div className="flex items-start justify-between gap-3">
            <div className="flex-1 min-w-0">
              {!article.featuredImage && (
                <div className="flex items-center gap-2 mb-2">
                  <ContentStatusBadge status={article.status} size="sm" />
                  <Badge variant="outline" className="text-xs">
                    {contentTypeLabels[article.contentType] || article.contentType}
                  </Badge>
                </div>
              )}
              <h3 className="font-semibold text-lg line-clamp-2 group-hover:text-primary transition-colors">
                {article.title}
              </h3>
              {article.excerpt && (
                <p className="text-sm text-muted-foreground line-clamp-2 mt-1">
                  {truncate(article.excerpt, 120)}
                </p>
              )}
            </div>
            <DropdownMenu>
              <DropdownMenuTrigger asChild onClick={(e) => e.stopPropagation()}>
                <Button variant="ghost" size="icon" className="opacity-0 group-hover:opacity-100 flex-shrink-0">
                  <MoreHorizontal className="h-4 w-4" />
                </Button>
              </DropdownMenuTrigger>
              <DropdownMenuContent align="end">
                <DropdownMenuItem onClick={(e) => { e.stopPropagation(); onEdit?.(); }}>
                  <Edit className="mr-2 h-4 w-4" />
                  Edit
                </DropdownMenuItem>
                {article.url && (
                  <DropdownMenuItem onClick={(e) => { e.stopPropagation(); window.open(article.url, '_blank'); }}>
                    <ExternalLink className="mr-2 h-4 w-4" />
                    View Live
                  </DropdownMenuItem>
                )}
                <DropdownMenuItem onClick={(e) => { e.stopPropagation(); onDuplicate?.(); }}>
                  <Copy className="mr-2 h-4 w-4" />
                  Duplicate
                </DropdownMenuItem>
                <DropdownMenuSeparator />
                {!isPublished && !isScheduled && (
                  <DropdownMenuItem onClick={(e) => { e.stopPropagation(); onPublish?.(); }}>
                    <Send className="mr-2 h-4 w-4" />
                    Publish
                  </DropdownMenuItem>
                )}
                {isPublished && (
                  <DropdownMenuItem onClick={(e) => { e.stopPropagation(); onUnpublish?.(); }}>
                    <Globe className="mr-2 h-4 w-4" />
                    Unpublish
                  </DropdownMenuItem>
                )}
                <DropdownMenuSeparator />
                <DropdownMenuItem
                  className="text-destructive focus:text-destructive"
                  onClick={(e) => { e.stopPropagation(); onDelete?.(); }}
                >
                  <Trash2 className="mr-2 h-4 w-4" />
                  Delete
                </DropdownMenuItem>
              </DropdownMenuContent>
            </DropdownMenu>
          </div>
        </CardHeader>

        <CardContent className="space-y-3">
          {/* Article Stats */}
          <div className="flex items-center gap-4 text-sm text-muted-foreground">
            <div className="flex items-center gap-1">
              <FileText className="h-4 w-4" />
              <span>{formatNumber(article.wordCount)} words</span>
            </div>
            <div className="flex items-center gap-1">
              <Clock className="h-4 w-4" />
              <span>{article.readingTimeMinutes} min read</span>
            </div>
            {!article.featuredImage && (
              <SEOScoreRing score={article.seoScore} size="sm" />
            )}
          </div>

          {/* Target Keyword */}
          {article.targetKeyword && (
            <div className="flex items-center gap-2">
              <Badge variant="secondary" className="text-xs">
                {article.targetKeyword.keyword}
              </Badge>
              {article.targetKeyword.serpPosition && (
                <span className="text-xs text-muted-foreground">
                  Ranking #{article.targetKeyword.serpPosition}
                </span>
              )}
            </div>
          )}

          {/* Performance Stats (for published articles) */}
          {isPublished && (article.totalViews > 0 || article.uniqueViews > 0) && (
            <div className="flex items-center gap-4 pt-2 border-t text-sm">
              <div className="flex items-center gap-1">
                <Eye className="h-4 w-4 text-muted-foreground" />
                <span className="font-medium">{formatNumber(article.totalViews)}</span>
                <span className="text-muted-foreground">views</span>
              </div>
              {article.avgTimeOnPage && (
                <div className="flex items-center gap-1">
                  <BarChart3 className="h-4 w-4 text-muted-foreground" />
                  <span className="font-medium">{Math.round(article.avgTimeOnPage / 60)}m</span>
                  <span className="text-muted-foreground">avg time</span>
                </div>
              )}
            </div>
          )}

          {/* Scheduled Date */}
          {isScheduled && article.scheduledAt && (
            <div className="flex items-center gap-2 pt-2 border-t text-sm">
              <Calendar className="h-4 w-4 text-cyan-500" />
              <span className="text-muted-foreground">Scheduled for</span>
              <span className="font-medium">
                {new Date(article.scheduledAt).toLocaleDateString('en-US', {
                  month: 'short',
                  day: 'numeric',
                  hour: '2-digit',
                  minute: '2-digit',
                })}
              </span>
            </div>
          )}

          {/* Footer */}
          <div className="flex items-center justify-between pt-2 border-t">
            <div className="flex items-center gap-1 text-xs text-muted-foreground">
              <Clock className="h-3 w-3" />
              {formatRelativeTime(article.updatedAt)}
            </div>
            {article.aiGenerated && (
              <Badge variant="outline" className="text-xs">
                AI Generated
              </Badge>
            )}
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}
