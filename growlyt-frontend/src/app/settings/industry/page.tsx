'use client';

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { motion, AnimatePresence } from 'framer-motion';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  Building2,
  ArrowRight,
  ArrowLeft,
  CheckCircle2,
  Sparkles,
  Search,
  FileText,
  Target,
  TrendingUp,
  Loader2,
  ChevronRight,
  Star,
  Clock,
  BarChart3,
} from 'lucide-react';
import { toast } from 'sonner';

import { Card, CardContent, CardDescription, CardHeader, CardTitle, CardFooter } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Input } from '@/components/ui/input';
import { Progress } from '@/components/ui/progress';
import { Skeleton } from '@/components/ui/skeleton';
import { Separator } from '@/components/ui/separator';
import { PageLayout } from '@/components/layouts/page-layout';

import { differentiationApi } from '@/lib/api/differentiation';
import type { IndustryVertical, IndustryTemplate, IndustryKeyword } from '@/lib/api/differentiation';

// Industry icons mapping
const industryIcons: Record<string, string> = {
  accounting: 'calculator',
  legal: 'scale',
  real_estate: 'home',
  saas: 'cloud',
  ecommerce: 'shopping-cart',
  healthcare: 'heart-pulse',
  finance: 'dollar-sign',
  marketing_agency: 'megaphone',
  consulting: 'briefcase',
  manufacturing: 'factory',
  education: 'graduation-cap',
  nonprofit: 'hand-heart',
  other: 'building',
};

interface WizardStepProps {
  step: number;
  totalSteps: number;
  title: string;
  description: string;
}

function WizardStep({ step, totalSteps, title, description }: WizardStepProps) {
  const progress = (step / totalSteps) * 100;

  return (
    <div className="mb-8">
      <div className="flex items-center justify-between mb-2">
        <span className="text-sm text-muted-foreground">
          Step {step} of {totalSteps}
        </span>
        <span className="text-sm font-medium">{Math.round(progress)}%</span>
      </div>
      <Progress value={progress} className="h-2 mb-4" />
      <h2 className="text-2xl font-bold">{title}</h2>
      <p className="text-muted-foreground">{description}</p>
    </div>
  );
}

interface IndustryCardProps {
  industry: IndustryVertical;
  isSelected: boolean;
  onClick: () => void;
}

function IndustryCard({ industry, isSelected, onClick }: IndustryCardProps) {
  return (
    <motion.div
      whileHover={{ scale: 1.02 }}
      whileTap={{ scale: 0.98 }}
    >
      <Card
        className={`cursor-pointer transition-all ${
          isSelected
            ? 'border-primary ring-2 ring-primary/20 bg-primary/5'
            : 'hover:border-primary/50'
        }`}
        onClick={onClick}
      >
        <CardContent className="p-4">
          <div className="flex items-start gap-4">
            <div className={`p-3 rounded-lg ${isSelected ? 'bg-primary/10' : 'bg-muted'}`}>
              <Building2 className={`h-6 w-6 ${isSelected ? 'text-primary' : 'text-muted-foreground'}`} />
            </div>
            <div className="flex-1 min-w-0">
              <div className="flex items-center gap-2 mb-1">
                <h3 className="font-semibold">{industry.name}</h3>
                {isSelected && (
                  <CheckCircle2 className="h-4 w-4 text-primary" />
                )}
              </div>
              {industry.description && (
                <p className="text-sm text-muted-foreground line-clamp-2">
                  {industry.description}
                </p>
              )}
              <div className="flex items-center gap-4 mt-2 text-xs text-muted-foreground">
                <span className="flex items-center gap-1">
                  <FileText className="h-3 w-3" />
                  {industry.templateCount} templates
                </span>
                <span className="flex items-center gap-1">
                  <Building2 className="h-3 w-3" />
                  {industry.organizationCount} businesses
                </span>
              </div>
            </div>
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}

interface TemplateCardProps {
  template: IndustryTemplate;
  onUse: () => void;
}

function TemplateCard({ template, onUse }: TemplateCardProps) {
  return (
    <Card className="hover:border-primary/50 transition-colors">
      <CardHeader className="pb-3">
        <div className="flex items-start justify-between">
          <div>
            <CardTitle className="text-base">{template.name}</CardTitle>
            <CardDescription className="text-xs mt-1">
              {template.templateType}
            </CardDescription>
          </div>
          {template.isFeatured && (
            <Badge variant="secondary" className="text-xs">
              <Star className="h-3 w-3 mr-1" />
              Featured
            </Badge>
          )}
        </div>
      </CardHeader>
      <CardContent className="pb-3">
        <p className="text-sm text-muted-foreground line-clamp-2">
          {template.description}
        </p>
        <div className="flex items-center gap-4 mt-3 text-xs text-muted-foreground">
          <span className="flex items-center gap-1">
            <FileText className="h-3 w-3" />
            {template.suggestedWordCount || 1500}+ words
          </span>
          <span className="flex items-center gap-1">
            <BarChart3 className="h-3 w-3" />
            {template.avgSeoScore || 75}% SEO
          </span>
          <span className="flex items-center gap-1">
            <TrendingUp className="h-3 w-3" />
            {template.usageCount} uses
          </span>
        </div>
      </CardContent>
      <CardFooter className="pt-0">
        <Button variant="outline" size="sm" className="w-full" onClick={onUse}>
          Use Template
          <ChevronRight className="h-4 w-4 ml-1" />
        </Button>
      </CardFooter>
    </Card>
  );
}

interface KeywordCardProps {
  keyword: IndustryKeyword;
}

function KeywordCard({ keyword }: KeywordCardProps) {
  const difficultyColor = keyword.keywordDifficulty && keyword.keywordDifficulty <= 30
    ? 'text-green-500'
    : keyword.keywordDifficulty && keyword.keywordDifficulty <= 60
    ? 'text-yellow-500'
    : 'text-red-500';

  return (
    <div className="flex items-center justify-between p-3 rounded-lg border bg-card hover:bg-muted/50 transition-colors">
      <div className="flex-1 min-w-0">
        <p className="font-medium truncate">{keyword.keyword}</p>
        <div className="flex items-center gap-3 text-xs text-muted-foreground mt-1">
          <span>{keyword.intent || 'informational'}</span>
          <span>{keyword.funnelStage || 'awareness'}</span>
        </div>
      </div>
      <div className="flex items-center gap-4 text-right">
        <div>
          <p className="text-sm font-medium">{(keyword.searchVolume || 0).toLocaleString()}</p>
          <p className="text-xs text-muted-foreground">volume</p>
        </div>
        <div>
          <p className={`text-sm font-medium ${difficultyColor}`}>
            {keyword.keywordDifficulty || 50}
          </p>
          <p className="text-xs text-muted-foreground">difficulty</p>
        </div>
      </div>
    </div>
  );
}

export default function IndustrySetupPage() {
  const router = useRouter();
  const queryClient = useQueryClient();

  const [step, setStep] = useState(1);
  const [selectedIndustry, setSelectedIndustry] = useState<IndustryVertical | null>(null);
  const [searchQuery, setSearchQuery] = useState('');

  // Fetch industries
  const { data: industries, isLoading: industriesLoading } = useQuery({
    queryKey: ['industries'],
    queryFn: () => differentiationApi.listIndustries(),
  });

  // Fetch templates when industry is selected
  const { data: templates, isLoading: templatesLoading } = useQuery({
    queryKey: ['industry-templates', selectedIndustry?.id],
    queryFn: () => differentiationApi.listTemplates(selectedIndustry!.id),
    enabled: !!selectedIndustry?.id,
  });

  // Fetch keywords when industry is selected
  const { data: keywords, isLoading: keywordsLoading } = useQuery({
    queryKey: ['industry-keywords', selectedIndustry?.id],
    queryFn: () => differentiationApi.getIndustryKeywords(selectedIndustry!.id),
    enabled: !!selectedIndustry?.id,
  });

  // Filter industries by search
  const filteredIndustries = industries?.filter((ind) =>
    ind.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
    ind.description?.toLowerCase().includes(searchQuery.toLowerCase())
  );

  const handleSelectIndustry = (industry: IndustryVertical) => {
    setSelectedIndustry(industry);
  };

  const handleNext = () => {
    if (step < 3) {
      setStep(step + 1);
    }
  };

  const handleBack = () => {
    if (step > 1) {
      setStep(step - 1);
    }
  };

  const handleComplete = () => {
    toast.success('Industry setup complete!', {
      description: `Your organization is now configured for the ${selectedIndustry?.name} industry.`,
    });
    router.push('/settings');
  };

  const handleUseTemplate = (templateId: string) => {
    router.push(`/content/briefs/new?templateId=${templateId}`);
  };

  return (
    <PageLayout
      title="Industry Setup"
      description="Configure your industry vertical for optimized content and benchmarks"
      actions={
        <Button variant="outline" onClick={() => router.push('/settings')}>
          Skip for Now
        </Button>
      }
    >
      <div className="max-w-4xl mx-auto">
        {/* Step 1: Select Industry */}
        <AnimatePresence mode="wait">
          {step === 1 && (
            <motion.div
              key="step1"
              initial={{ opacity: 0, x: 20 }}
              animate={{ opacity: 1, x: 0 }}
              exit={{ opacity: 0, x: -20 }}
            >
              <WizardStep
                step={1}
                totalSteps={3}
                title="Select Your Industry"
                description="Choose the industry that best matches your business. This helps us provide tailored templates, keywords, and benchmarks."
              />

              <div className="relative mb-6">
                <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
                <Input
                  placeholder="Search industries..."
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                  className="pl-10"
                />
              </div>

              {industriesLoading ? (
                <div className="grid gap-4 md:grid-cols-2">
                  {[...Array(6)].map((_, i) => (
                    <Skeleton key={i} className="h-32" />
                  ))}
                </div>
              ) : (
                <div className="grid gap-4 md:grid-cols-2">
                  {filteredIndustries?.map((industry) => (
                    <IndustryCard
                      key={industry.id}
                      industry={industry}
                      isSelected={selectedIndustry?.id === industry.id}
                      onClick={() => handleSelectIndustry(industry)}
                    />
                  ))}
                </div>
              )}

              <div className="flex justify-end mt-8">
                <Button
                  onClick={handleNext}
                  disabled={!selectedIndustry}
                  size="lg"
                >
                  Continue
                  <ArrowRight className="h-4 w-4 ml-2" />
                </Button>
              </div>
            </motion.div>
          )}

          {/* Step 2: Review Templates */}
          {step === 2 && selectedIndustry && (
            <motion.div
              key="step2"
              initial={{ opacity: 0, x: 20 }}
              animate={{ opacity: 1, x: 0 }}
              exit={{ opacity: 0, x: -20 }}
            >
              <WizardStep
                step={2}
                totalSteps={3}
                title={`${selectedIndustry.name} Templates`}
                description="Browse pre-built content templates optimized for your industry. You can use these to quickly create high-performing content."
              />

              {templatesLoading ? (
                <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                  {[...Array(6)].map((_, i) => (
                    <Skeleton key={i} className="h-48" />
                  ))}
                </div>
              ) : templates && templates.length > 0 ? (
                <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                  {templates.map((template) => (
                    <TemplateCard
                      key={template.id}
                      template={template}
                      onUse={() => handleUseTemplate(template.id)}
                    />
                  ))}
                </div>
              ) : (
                <Card>
                  <CardContent className="flex flex-col items-center justify-center py-12">
                    <FileText className="h-12 w-12 text-muted-foreground/50 mb-4" />
                    <p className="text-muted-foreground text-center">
                      No templates available for this industry yet.<br />
                      We're continuously adding new templates.
                    </p>
                  </CardContent>
                </Card>
              )}

              <div className="flex justify-between mt-8">
                <Button variant="outline" onClick={handleBack} size="lg">
                  <ArrowLeft className="h-4 w-4 mr-2" />
                  Back
                </Button>
                <Button onClick={handleNext} size="lg">
                  Continue
                  <ArrowRight className="h-4 w-4 ml-2" />
                </Button>
              </div>
            </motion.div>
          )}

          {/* Step 3: Seed Keywords */}
          {step === 3 && selectedIndustry && (
            <motion.div
              key="step3"
              initial={{ opacity: 0, x: 20 }}
              animate={{ opacity: 1, x: 0 }}
              exit={{ opacity: 0, x: -20 }}
            >
              <WizardStep
                step={3}
                totalSteps={3}
                title="Seed Keywords"
                description="Here are pre-researched keywords for your industry. These will help you get started with content creation."
              />

              {keywordsLoading ? (
                <div className="space-y-3">
                  {[...Array(8)].map((_, i) => (
                    <Skeleton key={i} className="h-16" />
                  ))}
                </div>
              ) : keywords && keywords.length > 0 ? (
                <div className="space-y-3">
                  {keywords.slice(0, 10).map((keyword) => (
                    <KeywordCard key={keyword.id} keyword={keyword} />
                  ))}
                </div>
              ) : (
                <Card>
                  <CardContent className="flex flex-col items-center justify-center py-12">
                    <Search className="h-12 w-12 text-muted-foreground/50 mb-4" />
                    <p className="text-muted-foreground text-center">
                      No seed keywords available for this industry yet.<br />
                      You can add your own keywords after setup.
                    </p>
                  </CardContent>
                </Card>
              )}

              <Separator className="my-8" />

              {/* Summary Card */}
              <Card className="bg-primary/5 border-primary/20">
                <CardHeader>
                  <div className="flex items-center gap-2">
                    <Sparkles className="h-5 w-5 text-primary" />
                    <CardTitle>Setup Summary</CardTitle>
                  </div>
                </CardHeader>
                <CardContent>
                  <div className="grid gap-4 md:grid-cols-3">
                    <div className="text-center p-4 rounded-lg bg-background">
                      <Building2 className="h-8 w-8 mx-auto text-primary mb-2" />
                      <p className="font-medium">{selectedIndustry.name}</p>
                      <p className="text-sm text-muted-foreground">Industry</p>
                    </div>
                    <div className="text-center p-4 rounded-lg bg-background">
                      <FileText className="h-8 w-8 mx-auto text-primary mb-2" />
                      <p className="font-medium">{templates?.length || 0}</p>
                      <p className="text-sm text-muted-foreground">Templates</p>
                    </div>
                    <div className="text-center p-4 rounded-lg bg-background">
                      <Target className="h-8 w-8 mx-auto text-primary mb-2" />
                      <p className="font-medium">{keywords?.length || 0}</p>
                      <p className="text-sm text-muted-foreground">Seed Keywords</p>
                    </div>
                  </div>
                </CardContent>
              </Card>

              <div className="flex justify-between mt-8">
                <Button variant="outline" onClick={handleBack} size="lg">
                  <ArrowLeft className="h-4 w-4 mr-2" />
                  Back
                </Button>
                <Button onClick={handleComplete} size="lg">
                  <CheckCircle2 className="h-4 w-4 mr-2" />
                  Complete Setup
                </Button>
              </div>
            </motion.div>
          )}
        </AnimatePresence>
      </div>
    </PageLayout>
  );
}
