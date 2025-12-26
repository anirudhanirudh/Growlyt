'use client';

import { motion } from 'framer-motion';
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
import { DifficultyMeter } from '../shared/DifficultyMeter';
import {
  FileText,
  MoreHorizontal,
  Edit,
  Wand2,
  Trash2,
  CheckCircle2,
  ListChecks,
  Target,
  Clock,
} from 'lucide-react';
import { formatRelativeTime, formatNumber } from '@/lib/utils';
import type { ContentBrief } from '@/types/content';

interface BriefCardProps {
  brief: ContentBrief;
  onClick?: () => void;
  onEdit?: () => void;
  onGenerate?: () => void;
  onDelete?: () => void;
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

export function BriefCard({
  brief,
  onClick,
  onEdit,
  onGenerate,
  onDelete,
  index = 0,
}: BriefCardProps) {
  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ delay: index * 0.05 }}
    >
      <Card
        className="hover:shadow-md transition-all cursor-pointer group"
        onClick={onClick}
      >
        <CardHeader className="pb-3">
          <div className="flex items-start justify-between gap-3">
            <div className="flex-1 min-w-0">
              <div className="flex items-center gap-2 mb-1">
                <ContentStatusBadge status={brief.status} size="sm" />
                <Badge variant="outline" className="text-xs">
                  {contentTypeLabels[brief.contentType] || brief.contentType}
                </Badge>
              </div>
              <h3 className="font-semibold text-lg line-clamp-2 group-hover:text-primary transition-colors">
                {brief.title}
              </h3>
            </div>
            <DropdownMenu>
              <DropdownMenuTrigger asChild onClick={(e) => e.stopPropagation()}>
                <Button variant="ghost" size="icon" className="opacity-0 group-hover:opacity-100">
                  <MoreHorizontal className="h-4 w-4" />
                </Button>
              </DropdownMenuTrigger>
              <DropdownMenuContent align="end">
                <DropdownMenuItem onClick={(e) => { e.stopPropagation(); onEdit?.(); }}>
                  <Edit className="mr-2 h-4 w-4" />
                  Edit Brief
                </DropdownMenuItem>
                <DropdownMenuItem onClick={(e) => { e.stopPropagation(); onGenerate?.(); }}>
                  <Wand2 className="mr-2 h-4 w-4" />
                  Generate Article
                </DropdownMenuItem>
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
        <CardContent className="space-y-4">
          {/* Target Keyword */}
          {brief.targetKeyword && (
            <div className="flex items-center gap-2 text-sm">
              <Target className="h-4 w-4 text-muted-foreground" />
              <span className="font-medium">{brief.targetKeyword.keyword}</span>
              <span className="text-muted-foreground">
                ({formatNumber(brief.targetKeyword.searchVolume)} vol)
              </span>
              <DifficultyMeter value={brief.targetKeyword.keywordDifficulty} size="sm" />
            </div>
          )}

          {/* Brief Stats */}
          <div className="grid grid-cols-3 gap-4 text-sm">
            <div className="flex items-center gap-2">
              <FileText className="h-4 w-4 text-muted-foreground" />
              <span>{formatNumber(brief.targetWordCount)} words</span>
            </div>
            <div className="flex items-center gap-2">
              <ListChecks className="h-4 w-4 text-muted-foreground" />
              <span>{brief.outline?.sections?.length || 0} sections</span>
            </div>
            <div className="flex items-center gap-2">
              <CheckCircle2 className="h-4 w-4 text-muted-foreground" />
              <span>{brief.keyPoints?.length || 0} key points</span>
            </div>
          </div>

          {/* Questions to Answer */}
          {brief.questionsToAnswer && brief.questionsToAnswer.length > 0 && (
            <div className="space-y-1">
              <p className="text-xs text-muted-foreground font-medium">Questions to Answer</p>
              <ul className="text-sm space-y-0.5">
                {brief.questionsToAnswer.slice(0, 2).map((q, i) => (
                  <li key={i} className="text-muted-foreground line-clamp-1">
                    {q}
                  </li>
                ))}
                {brief.questionsToAnswer.length > 2 && (
                  <li className="text-primary text-xs">
                    +{brief.questionsToAnswer.length - 2} more questions
                  </li>
                )}
              </ul>
            </div>
          )}

          {/* Footer */}
          <div className="flex items-center justify-between pt-3 border-t">
            <div className="flex items-center gap-1 text-xs text-muted-foreground">
              <Clock className="h-3 w-3" />
              {formatRelativeTime(brief.createdAt)}
            </div>
            <Button
              variant="ghost"
              size="sm"
              className="gap-1"
              onClick={(e) => { e.stopPropagation(); onGenerate?.(); }}
            >
              <Wand2 className="h-4 w-4" />
              Generate
            </Button>
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}
