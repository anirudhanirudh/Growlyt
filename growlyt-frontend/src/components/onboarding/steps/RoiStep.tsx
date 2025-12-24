'use client';

import { useState, useEffect } from 'react';
import { motion } from 'framer-motion';
import {
  Calculator,
  TrendingUp,
  DollarSign,
  Users,
  BarChart3,
  ArrowRight,
  Loader2,
  HelpCircle,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from '@/components/ui/tooltip';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { useRoiCalculator } from '@/hooks/onboarding/useOnboarding';
import { useOnboardingStore } from '@/stores/onboardingStore';
import type { BusinessProfile, RoiProjection } from '@/types/onboarding';
import { cn, formatCurrency, formatNumber, formatPercentage } from '@/lib/utils';

interface RoiStepProps {
  profile: BusinessProfile | null | undefined;
  onValidChange: (valid: boolean) => void;
}

export function RoiStep({ profile, onValidChange }: RoiStepProps) {
  const [inputs, setInputs] = useState({
    currentMonthlySpend: profile?.averageCustomerValue ? String(profile.averageCustomerValue * 10) : '',
    currentMonthlyTraffic: profile?.monthlyTrafficEstimate ? String(profile.monthlyTrafficEstimate) : '',
    currentMonthlyLeads: profile?.currentLeadVolume ? String(profile.currentLeadVolume) : '',
    averageCustomerValue: profile?.averageCustomerValue ? String(profile.averageCustomerValue) : '',
  });

  const { calculate, isCalculating, projection, isLoading } = useRoiCalculator();
  const { roiProjection } = useOnboardingStore();

  // This step is always valid - it's informational
  useEffect(() => {
    onValidChange(!isCalculating);
  }, [isCalculating, onValidChange]);

  // Handle input change
  const handleInputChange = (field: string, value: string) => {
    // Only allow numbers
    const numValue = value.replace(/[^0-9]/g, '');
    setInputs((prev) => ({ ...prev, [field]: numValue }));
  };

  // Handle calculate
  const handleCalculate = () => {
    calculate({
      currentMonthlySpend: inputs.currentMonthlySpend ? parseInt(inputs.currentMonthlySpend) : undefined,
      currentMonthlyTraffic: inputs.currentMonthlyTraffic ? parseInt(inputs.currentMonthlyTraffic) : undefined,
      currentMonthlyLeads: inputs.currentMonthlyLeads ? parseInt(inputs.currentMonthlyLeads) : undefined,
      averageCustomerValue: inputs.averageCustomerValue ? parseInt(inputs.averageCustomerValue) : undefined,
      industryId: profile?.industry?.id,
    });
  };

  // Use existing projection or new calculation
  const displayProjection = projection || roiProjection;

  return (
    <div className="max-w-2xl mx-auto">
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
      >
        <h1 className="text-2xl md:text-3xl font-bold mb-2">
          See Your Growth Potential
        </h1>
        <p className="text-muted-foreground mb-8">
          Enter some basic numbers and we&apos;ll show you the ROI you could achieve.
        </p>
      </motion.div>

      {/* Input Form */}
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        <Card className="p-6 mb-6">
          <h3 className="font-semibold mb-4 flex items-center gap-2">
            <Calculator className="w-5 h-5 text-primary" />
            Your Current Numbers
          </h3>
          <p className="text-sm text-muted-foreground mb-6">
            Don&apos;t worry if you don&apos;t know exact numbers - we&apos;ll use industry benchmarks
            to fill in the gaps.
          </p>

          <div className="grid sm:grid-cols-2 gap-4">
            <div>
              <div className="flex items-center gap-1 mb-1">
                <Label>Monthly Marketing Spend</Label>
                <TooltipProvider>
                  <Tooltip>
                    <TooltipTrigger>
                      <HelpCircle className="w-3.5 h-3.5 text-muted-foreground" />
                    </TooltipTrigger>
                    <TooltipContent>
                      <p className="max-w-xs">
                        How much you currently spend on marketing each month (ads, content,
                        agencies, etc.)
                      </p>
                    </TooltipContent>
                  </Tooltip>
                </TooltipProvider>
              </div>
              <div className="relative">
                <DollarSign className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-muted-foreground" />
                <Input
                  value={inputs.currentMonthlySpend}
                  onChange={(e) => handleInputChange('currentMonthlySpend', e.target.value)}
                  placeholder="5,000"
                  className="pl-8"
                />
              </div>
            </div>

            <div>
              <div className="flex items-center gap-1 mb-1">
                <Label>Monthly Website Visitors</Label>
                <TooltipProvider>
                  <Tooltip>
                    <TooltipTrigger>
                      <HelpCircle className="w-3.5 h-3.5 text-muted-foreground" />
                    </TooltipTrigger>
                    <TooltipContent>
                      <p className="max-w-xs">
                        Approximate monthly unique visitors to your website
                      </p>
                    </TooltipContent>
                  </Tooltip>
                </TooltipProvider>
              </div>
              <div className="relative">
                <Users className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-muted-foreground" />
                <Input
                  value={inputs.currentMonthlyTraffic}
                  onChange={(e) => handleInputChange('currentMonthlyTraffic', e.target.value)}
                  placeholder="1,000"
                  className="pl-8"
                />
              </div>
            </div>

            <div>
              <div className="flex items-center gap-1 mb-1">
                <Label>Leads Per Month</Label>
                <TooltipProvider>
                  <Tooltip>
                    <TooltipTrigger>
                      <HelpCircle className="w-3.5 h-3.5 text-muted-foreground" />
                    </TooltipTrigger>
                    <TooltipContent>
                      <p className="max-w-xs">
                        How many qualified leads/inquiries you get each month
                      </p>
                    </TooltipContent>
                  </Tooltip>
                </TooltipProvider>
              </div>
              <div className="relative">
                <BarChart3 className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-muted-foreground" />
                <Input
                  value={inputs.currentMonthlyLeads}
                  onChange={(e) => handleInputChange('currentMonthlyLeads', e.target.value)}
                  placeholder="10"
                  className="pl-8"
                />
              </div>
            </div>

            <div>
              <div className="flex items-center gap-1 mb-1">
                <Label>Average Customer Value</Label>
                <TooltipProvider>
                  <Tooltip>
                    <TooltipTrigger>
                      <HelpCircle className="w-3.5 h-3.5 text-muted-foreground" />
                    </TooltipTrigger>
                    <TooltipContent>
                      <p className="max-w-xs">
                        Average revenue from a new customer (deal size or annual value)
                      </p>
                    </TooltipContent>
                  </Tooltip>
                </TooltipProvider>
              </div>
              <div className="relative">
                <DollarSign className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-muted-foreground" />
                <Input
                  value={inputs.averageCustomerValue}
                  onChange={(e) => handleInputChange('averageCustomerValue', e.target.value)}
                  placeholder="2,000"
                  className="pl-8"
                />
              </div>
            </div>
          </div>

          <Button
            onClick={handleCalculate}
            disabled={isCalculating}
            className="mt-6 w-full"
          >
            {isCalculating ? (
              <Loader2 className="w-4 h-4 mr-2 animate-spin" />
            ) : (
              <Calculator className="w-4 h-4 mr-2" />
            )}
            Calculate ROI
          </Button>
        </Card>
      </motion.div>

      {/* Results */}
      {displayProjection && (
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.2 }}
        >
          <RoiResults projection={displayProjection} />
        </motion.div>
      )}
    </div>
  );
}

// ROI Results Component
function RoiResults({ projection }: { projection: RoiProjection }) {
  const [selectedPeriod, setSelectedPeriod] = useState<'month3' | 'month6' | 'month12'>('month12');

  const periodData = projection.projections?.[selectedPeriod];
  const roi = projection.roi;

  return (
    <div className="space-y-6">
      {/* ROI Headline */}
      <Card className="p-6 text-center bg-gradient-to-br from-primary/5 to-primary/10">
        <TrendingUp className="w-10 h-10 text-primary mx-auto mb-4" />
        <h3 className="text-sm font-medium text-muted-foreground uppercase tracking-wider mb-2">
          Projected ROI with Growlyt
        </h3>
        <p className="text-5xl font-bold text-primary mb-2">
          {roi?.estimatedRoiPercent ? formatPercentage(roi.estimatedRoiPercent) : 'N/A'}
        </p>
        <p className="text-sm text-muted-foreground">
          Payback period:{' '}
          <span className="font-medium text-foreground">
            {roi?.paybackPeriodMonths ? `${Math.round(roi.paybackPeriodMonths)} months` : 'N/A'}
          </span>
        </p>
      </Card>

      {/* Projections by Period */}
      <Card className="p-6">
        <h3 className="font-semibold mb-4">Growth Projections</h3>
        <Tabs value={selectedPeriod} onValueChange={(v) => setSelectedPeriod(v as typeof selectedPeriod)}>
          <TabsList className="grid grid-cols-3 mb-4">
            <TabsTrigger value="month3">3 Months</TabsTrigger>
            <TabsTrigger value="month6">6 Months</TabsTrigger>
            <TabsTrigger value="month12">12 Months</TabsTrigger>
          </TabsList>

          {periodData && (
            <div className="grid sm:grid-cols-3 gap-4 text-center">
              <motion.div
                key={`traffic-${selectedPeriod}`}
                initial={{ opacity: 0, y: 10 }}
                animate={{ opacity: 1, y: 0 }}
                className="p-4 bg-muted/50 rounded-lg"
              >
                <Users className="w-6 h-6 text-blue-500 mx-auto mb-2" />
                <p className="text-2xl font-bold">{formatNumber(periodData.traffic)}</p>
                <p className="text-xs text-muted-foreground">Monthly Visitors</p>
                <p className="text-xs text-green-600 mt-1">
                  +{formatPercentage(periodData.trafficGrowth)}
                </p>
              </motion.div>

              <motion.div
                key={`leads-${selectedPeriod}`}
                initial={{ opacity: 0, y: 10 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ delay: 0.1 }}
                className="p-4 bg-muted/50 rounded-lg"
              >
                <BarChart3 className="w-6 h-6 text-purple-500 mx-auto mb-2" />
                <p className="text-2xl font-bold">{formatNumber(periodData.leads)}</p>
                <p className="text-xs text-muted-foreground">Monthly Leads</p>
                <p className="text-xs text-green-600 mt-1">
                  +{formatPercentage(periodData.leadGrowth)}
                </p>
              </motion.div>

              <motion.div
                key={`revenue-${selectedPeriod}`}
                initial={{ opacity: 0, y: 10 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ delay: 0.2 }}
                className="p-4 bg-muted/50 rounded-lg"
              >
                <DollarSign className="w-6 h-6 text-green-500 mx-auto mb-2" />
                <p className="text-2xl font-bold">{formatCurrency(periodData.estimatedRevenue)}</p>
                <p className="text-xs text-muted-foreground">Monthly Revenue</p>
                <p className="text-xs text-green-600 mt-1">
                  +{formatPercentage(periodData.revenueGrowth)}
                </p>
              </motion.div>
            </div>
          )}
        </Tabs>
      </Card>

      {/* Cost Comparison */}
      {projection.costComparison && (
        <Card className="p-6">
          <h3 className="font-semibold mb-4">Cost Comparison: Agencies vs Growlyt</h3>

          <div className="grid sm:grid-cols-2 gap-6">
            {/* Traditional Approach */}
            <div className="p-4 border rounded-lg">
              <h4 className="text-sm font-medium text-muted-foreground mb-3">
                Traditional Agency Approach
              </h4>
              <div className="space-y-2 text-sm">
                {projection.costComparison.agencies?.webAgency && (
                  <div className="flex justify-between">
                    <span>Web/Design Agency</span>
                    <span>
                      {formatCurrency(projection.costComparison.agencies.webAgency.low)} -{' '}
                      {formatCurrency(projection.costComparison.agencies.webAgency.high)}/mo
                    </span>
                  </div>
                )}
                {projection.costComparison.agencies?.seoAgency && (
                  <div className="flex justify-between">
                    <span>SEO Agency</span>
                    <span>
                      {formatCurrency(projection.costComparison.agencies.seoAgency.low)} -{' '}
                      {formatCurrency(projection.costComparison.agencies.seoAgency.high)}/mo
                    </span>
                  </div>
                )}
                {projection.costComparison.agencies?.contentWriters && (
                  <div className="flex justify-between">
                    <span>Content Writers</span>
                    <span>
                      {formatCurrency(projection.costComparison.agencies.contentWriters.low)} -{' '}
                      {formatCurrency(projection.costComparison.agencies.contentWriters.high)}/mo
                    </span>
                  </div>
                )}
                <div className="pt-2 mt-2 border-t font-medium flex justify-between">
                  <span>Total Monthly</span>
                  <span>
                    {formatCurrency(projection.costComparison.agencies?.totalMonthly?.low || 0)} -{' '}
                    {formatCurrency(projection.costComparison.agencies?.totalMonthly?.high || 0)}
                  </span>
                </div>
              </div>
            </div>

            {/* Growlyt */}
            <div className="p-4 border-2 border-primary rounded-lg bg-primary/5">
              <h4 className="text-sm font-medium text-primary mb-3">With Growlyt</h4>
              <div className="space-y-2 text-sm">
                <div className="flex justify-between">
                  <span>{projection.costComparison.growlyt?.plan || 'Growth Plan'}</span>
                  <span className="font-bold">
                    {formatCurrency(projection.costComparison.growlyt?.monthlyPrice || 99)}/mo
                  </span>
                </div>
                <p className="text-xs text-muted-foreground mt-2">
                  Includes content creation, SEO optimization, lead generation, and more
                </p>
              </div>

              {projection.costComparison.savings && (
                <div className="mt-4 pt-4 border-t">
                  <div className="flex items-center justify-between">
                    <span className="text-sm font-medium">You Save</span>
                    <span className="text-lg font-bold text-green-600">
                      Up to {formatCurrency(projection.costComparison.savings.annualHigh)}/year
                    </span>
                  </div>
                </div>
              )}
            </div>
          </div>
        </Card>
      )}

      {/* Net Value */}
      {roi && (
        <Card className="p-6 bg-green-50 dark:bg-green-900/20 border-green-200 dark:border-green-800">
          <div className="flex items-center justify-between">
            <div>
              <h3 className="font-semibold text-green-800 dark:text-green-300">
                Year 1 Net Value
              </h3>
              <p className="text-sm text-green-600 dark:text-green-400">
                Projected revenue increase minus Growlyt cost
              </p>
            </div>
            <p className="text-3xl font-bold text-green-700 dark:text-green-400">
              {formatCurrency(roi.netGain)}
            </p>
          </div>
        </Card>
      )}
    </div>
  );
}
