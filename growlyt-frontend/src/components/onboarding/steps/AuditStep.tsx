'use client';

import { useState, useEffect } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Search,
  Plus,
  Trash2,
  Loader2,
  Check,
  AlertCircle,
  BarChart3,
  ArrowUpRight,
  ExternalLink,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Progress } from '@/components/ui/progress';
import { useMarketingAudit } from '@/hooks/onboarding/useOnboarding';
import { useOnboardingStore } from '@/stores/onboardingStore';
import type { BusinessProfile, MarketingAudit, AuditScores } from '@/types/onboarding';
import { cn, formatNumber } from '@/lib/utils';

interface AuditStepProps {
  profile: BusinessProfile | null | undefined;
  onValidChange: (valid: boolean) => void;
}

const auditCategories = [
  { key: 'seo', label: 'SEO Structure', icon: Search },
  { key: 'technical', label: 'Technical Performance', icon: BarChart3 },
  { key: 'content', label: 'Content Analysis', icon: Check },
  { key: 'conversion', label: 'Conversion Elements', icon: ArrowUpRight },
];

export function AuditStep({ profile, onValidChange }: AuditStepProps) {
  const [url, setUrl] = useState(profile?.websiteUrl || '');
  const [competitorUrls, setCompetitorUrls] = useState<string[]>([]);
  const [newCompetitor, setNewCompetitor] = useState('');

  const { startAudit, isStarting, pollAudit } = useMarketingAudit();
  const { currentAudit } = useOnboardingStore();

  const isRunning =
    currentAudit?.status === 'PENDING' || currentAudit?.status === 'IN_PROGRESS';
  const isComplete = currentAudit?.status === 'COMPLETED';
  const isFailed = currentAudit?.status === 'FAILED';

  // This step is optional, so always valid unless currently running
  useEffect(() => {
    onValidChange(!isRunning);
  }, [isRunning, onValidChange]);

  // Validate URL
  const isValidUrl = (urlStr: string) => {
    try {
      new URL(urlStr.startsWith('http') ? urlStr : `https://${urlStr}`);
      return true;
    } catch {
      return false;
    }
  };

  // Handle start audit
  const handleStartAudit = async () => {
    const fullUrl = url.startsWith('http') ? url : `https://${url}`;
    startAudit(
      {
        url: fullUrl,
        auditType: 'FULL',
        includeCompetitors: competitorUrls.length > 0,
        competitorUrls,
      },
      {
        onSuccess: (audit) => {
          pollAudit(audit.id);
        },
      }
    );
  };

  // Add competitor
  const handleAddCompetitor = () => {
    if (newCompetitor && isValidUrl(newCompetitor) && competitorUrls.length < 5) {
      const fullUrl = newCompetitor.startsWith('http')
        ? newCompetitor
        : `https://${newCompetitor}`;
      setCompetitorUrls([...competitorUrls, fullUrl]);
      setNewCompetitor('');
    }
  };

  // Remove competitor
  const handleRemoveCompetitor = (index: number) => {
    setCompetitorUrls(competitorUrls.filter((_, i) => i !== index));
  };

  // Get score color
  const getScoreColor = (score: number) => {
    if (score >= 80) return 'text-green-600';
    if (score >= 60) return 'text-yellow-600';
    if (score >= 40) return 'text-orange-500';
    return 'text-red-500';
  };

  const getScoreBarColor = (score: number) => {
    if (score >= 80) return 'bg-green-500';
    if (score >= 60) return 'bg-yellow-500';
    if (score >= 40) return 'bg-orange-500';
    return 'bg-red-500';
  };

  return (
    <div className="max-w-2xl mx-auto">
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
      >
        <h1 className="text-2xl md:text-3xl font-bold mb-2">
          Audit Your Current Marketing
        </h1>
        <p className="text-muted-foreground mb-8">
          Let&apos;s see how your current website stacks up. This step is optional.
        </p>
      </motion.div>

      <AnimatePresence mode="wait">
        {/* Pre-audit form */}
        {!isRunning && !isComplete && (
          <motion.div
            key="form"
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0, y: -20 }}
          >
            <Card className="p-6">
              <div className="space-y-6">
                {/* Website URL */}
                <div>
                  <Label>Website URL</Label>
                  <Input
                    value={url}
                    onChange={(e) => setUrl(e.target.value)}
                    placeholder="https://yourwebsite.com"
                    className="mt-1"
                  />
                  {url && !isValidUrl(url) && (
                    <p className="text-xs text-destructive mt-1">
                      Please enter a valid URL
                    </p>
                  )}
                </div>

                {/* Competitor URLs */}
                <div>
                  <Label>Include competitor analysis (optional)</Label>
                  <div className="space-y-2 mt-2">
                    {competitorUrls.map((compUrl, index) => (
                      <div
                        key={index}
                        className="flex items-center gap-2 p-2 bg-muted rounded-md"
                      >
                        <ExternalLink className="w-4 h-4 text-muted-foreground shrink-0" />
                        <span className="flex-1 text-sm truncate">{compUrl}</span>
                        <Button
                          variant="ghost"
                          size="sm"
                          onClick={() => handleRemoveCompetitor(index)}
                        >
                          <Trash2 className="w-4 h-4" />
                        </Button>
                      </div>
                    ))}
                    {competitorUrls.length < 5 && (
                      <div className="flex gap-2">
                        <Input
                          value={newCompetitor}
                          onChange={(e) => setNewCompetitor(e.target.value)}
                          placeholder="https://competitor.com"
                          onKeyDown={(e) => {
                            if (e.key === 'Enter') {
                              e.preventDefault();
                              handleAddCompetitor();
                            }
                          }}
                        />
                        <Button
                          variant="outline"
                          onClick={handleAddCompetitor}
                          disabled={!newCompetitor || !isValidUrl(newCompetitor)}
                        >
                          <Plus className="w-4 h-4" />
                        </Button>
                      </div>
                    )}
                    <p className="text-xs text-muted-foreground">
                      Add up to 5 competitor URLs for comparison
                    </p>
                  </div>
                </div>

                {/* Failed message */}
                {isFailed && (
                  <div className="p-3 bg-destructive/10 border border-destructive/20 rounded-md flex items-center gap-2 text-sm text-destructive">
                    <AlertCircle className="w-4 h-4" />
                    {currentAudit?.errorMessage || 'Audit failed. Please try again.'}
                  </div>
                )}

                {/* Actions */}
                <div className="flex gap-3">
                  <Button
                    onClick={handleStartAudit}
                    disabled={!url || !isValidUrl(url) || isStarting}
                    className="flex-1"
                  >
                    {isStarting ? (
                      <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                    ) : (
                      <Search className="w-4 h-4 mr-2" />
                    )}
                    Run Audit
                  </Button>
                </div>
              </div>
            </Card>
          </motion.div>
        )}

        {/* Running audit */}
        {isRunning && currentAudit && (
          <motion.div
            key="running"
            initial={{ opacity: 0, scale: 0.95 }}
            animate={{ opacity: 1, scale: 1 }}
            exit={{ opacity: 0, scale: 0.95 }}
          >
            <Card className="p-8 text-center">
              <motion.div
                className="w-20 h-20 mx-auto mb-6 relative"
                animate={{ rotate: 360 }}
                transition={{ duration: 2, repeat: Infinity, ease: 'linear' }}
              >
                <div className="absolute inset-0 rounded-full border-4 border-muted" />
                <div className="absolute inset-0 rounded-full border-4 border-primary border-t-transparent" />
                <Search className="w-8 h-8 text-primary absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2" />
              </motion.div>

              <h3 className="text-lg font-semibold mb-2">Analyzing your website...</h3>
              <p className="text-sm text-muted-foreground mb-6">
                This usually takes about 1-2 minutes
              </p>

              {/* Progress steps */}
              <div className="space-y-3 max-w-xs mx-auto text-left">
                {auditCategories.map((cat, index) => {
                  const isChecking = index === 2; // Simulate which one is being checked
                  const isChecked = index < 2;

                  return (
                    <motion.div
                      key={cat.key}
                      className="flex items-center gap-3"
                      initial={{ opacity: 0, x: -20 }}
                      animate={{ opacity: 1, x: 0 }}
                      transition={{ delay: index * 0.1 }}
                    >
                      <div
                        className={cn(
                          'w-6 h-6 rounded-full flex items-center justify-center',
                          isChecked && 'bg-primary text-primary-foreground',
                          isChecking && 'bg-primary/20',
                          !isChecked && !isChecking && 'bg-muted'
                        )}
                      >
                        {isChecked ? (
                          <Check className="w-4 h-4" />
                        ) : isChecking ? (
                          <Loader2 className="w-4 h-4 animate-spin text-primary" />
                        ) : (
                          <span className="w-2 h-2 rounded-full bg-muted-foreground" />
                        )}
                      </div>
                      <span
                        className={cn(
                          'text-sm',
                          isChecked && 'text-primary font-medium',
                          isChecking && 'text-foreground',
                          !isChecked && !isChecking && 'text-muted-foreground'
                        )}
                      >
                        {cat.label}
                      </span>
                    </motion.div>
                  );
                })}
              </div>
            </Card>
          </motion.div>
        )}

        {/* Completed audit */}
        {isComplete && currentAudit && (
          <motion.div
            key="complete"
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
          >
            <AuditResults audit={currentAudit} />
          </motion.div>
        )}
      </AnimatePresence>
    </div>
  );
}

// Audit Results Component
function AuditResults({ audit }: { audit: MarketingAudit }) {
  const getScoreColor = (score: number) => {
    if (score >= 80) return 'text-green-600';
    if (score >= 60) return 'text-yellow-600';
    if (score >= 40) return 'text-orange-500';
    return 'text-red-500';
  };

  const getScoreBarColor = (score: number) => {
    if (score >= 80) return 'bg-green-500';
    if (score >= 60) return 'bg-yellow-500';
    if (score >= 40) return 'bg-orange-500';
    return 'bg-red-500';
  };

  const scores: { key: keyof AuditScores; label: string }[] = [
    { key: 'seo', label: 'SEO' },
    { key: 'content', label: 'Content' },
    { key: 'technical', label: 'Technical' },
    { key: 'mobile', label: 'Mobile' },
    { key: 'performance', label: 'Performance' },
    { key: 'conversion', label: 'Conversion' },
  ];

  return (
    <div className="space-y-6">
      {/* Overall Score */}
      <Card className="p-6 text-center">
        <h3 className="text-sm font-medium text-muted-foreground uppercase tracking-wider mb-4">
          Your Marketing Scorecard
        </h3>
        <div className="relative w-32 h-32 mx-auto mb-4">
          <svg className="w-full h-full" viewBox="0 0 100 100">
            <circle
              cx="50"
              cy="50"
              r="45"
              fill="none"
              stroke="currentColor"
              strokeWidth="8"
              className="text-muted"
            />
            <circle
              cx="50"
              cy="50"
              r="45"
              fill="none"
              stroke="currentColor"
              strokeWidth="8"
              strokeLinecap="round"
              strokeDasharray={`${(audit.overallScore || 0) * 2.83} 283`}
              transform="rotate(-90 50 50)"
              className={getScoreColor(audit.overallScore || 0)}
            />
          </svg>
          <div className="absolute inset-0 flex flex-col items-center justify-center">
            <span className={cn('text-4xl font-bold', getScoreColor(audit.overallScore || 0))}>
              {audit.overallScore || 0}
            </span>
            <span className="text-sm text-muted-foreground">/100</span>
          </div>
        </div>
        <p className="text-sm text-muted-foreground">Overall Score</p>
      </Card>

      {/* Category Scores */}
      <Card className="p-6">
        <h3 className="text-sm font-medium text-muted-foreground uppercase tracking-wider mb-4">
          Category Scores
        </h3>
        <div className="space-y-4">
          {scores.map(({ key, label }) => {
            const score = audit.scores?.[key] || 0;
            return (
              <div key={key} className="space-y-1">
                <div className="flex items-center justify-between text-sm">
                  <span>{label}</span>
                  <span className={cn('font-medium', getScoreColor(score))}>{score}</span>
                </div>
                <div className="h-2 bg-muted rounded-full overflow-hidden">
                  <motion.div
                    className={cn('h-full rounded-full', getScoreBarColor(score))}
                    initial={{ width: 0 }}
                    animate={{ width: `${score}%` }}
                    transition={{ duration: 0.5, delay: 0.1 }}
                  />
                </div>
              </div>
            );
          })}
        </div>
      </Card>

      {/* Top Issues */}
      {audit.recommendations && audit.recommendations.length > 0 && (
        <Card className="p-6">
          <h3 className="text-sm font-medium text-muted-foreground uppercase tracking-wider mb-4">
            Top Issues to Fix
          </h3>
          <div className="space-y-3">
            {audit.recommendations.slice(0, 4).map((rec, i) => (
              <div
                key={i}
                className="flex items-start gap-3 p-3 bg-muted/50 rounded-lg"
              >
                <AlertCircle
                  className={cn(
                    'w-5 h-5 shrink-0 mt-0.5',
                    rec.impact === 'HIGH'
                      ? 'text-red-500'
                      : rec.impact === 'MEDIUM'
                        ? 'text-yellow-500'
                        : 'text-blue-500'
                  )}
                />
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-medium">{rec.issue}</p>
                  <p className="text-xs text-muted-foreground mt-1">{rec.recommendation}</p>
                </div>
                <span
                  className={cn(
                    'text-xs font-medium px-2 py-0.5 rounded shrink-0',
                    rec.impact === 'HIGH'
                      ? 'bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-400'
                      : rec.impact === 'MEDIUM'
                        ? 'bg-yellow-100 text-yellow-700 dark:bg-yellow-900/30 dark:text-yellow-400'
                        : 'bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-400'
                  )}
                >
                  {rec.impact}
                </span>
              </div>
            ))}
          </div>
        </Card>
      )}

      {/* Quick Wins */}
      {audit.quickWins && audit.quickWins.length > 0 && (
        <Card className="p-6">
          <h3 className="text-sm font-medium text-muted-foreground uppercase tracking-wider mb-4">
            Quick Wins (can fix in &lt; 1 day)
          </h3>
          <div className="space-y-2">
            {audit.quickWins.map((win, i) => (
              <div
                key={i}
                className="flex items-center gap-2 text-sm"
              >
                <Check className="w-4 h-4 text-green-500 shrink-0" />
                {win}
              </div>
            ))}
          </div>
        </Card>
      )}
    </div>
  );
}
