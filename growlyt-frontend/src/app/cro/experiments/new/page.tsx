'use client';

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { motion, AnimatePresence } from 'framer-motion';
import {
  ArrowLeft,
  ArrowRight,
  FlaskConical,
  Target,
  Layers,
  Code,
  Link as LinkIcon,
  Plus,
  Trash2,
  GripVertical,
  Eye,
  CheckCircle2,
  Info,
  Percent,
} from 'lucide-react';
import { useForm, useFieldArray } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Textarea } from '@/components/ui/textarea';
import { Label } from '@/components/ui/label';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Slider } from '@/components/ui/slider';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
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
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from '@/components/ui/tooltip';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Switch } from '@/components/ui/switch';
import { useCreateExperiment } from '@/hooks/useCro';
import { useCroStore } from '@/stores/croStore';
import { useAllWebsites } from '@/hooks/website';
import { cn } from '@/lib/utils';
import { Alert, AlertDescription } from '@/components/ui/alert';
import type { ExperimentType, VariantChange } from '@/types/cro';

// Form schema
const variantChangeSchema = z.object({
  selector: z.string().min(1, 'Selector is required'),
  changeType: z.enum(['text', 'html', 'attribute', 'style', 'remove', 'insert']),
  value: z.string(),
  attributeName: z.string().optional(),
});

const variantSchema = z.object({
  name: z.string().min(1, 'Name is required'),
  isControl: z.boolean().default(false),
  trafficWeight: z.number().min(0).max(100).default(50),
  changes: z.array(variantChangeSchema).optional(),
  redirectUrl: z.string().optional(),
});

const experimentFormSchema = z.object({
  name: z.string().min(1, 'Name is required').max(100),
  description: z.string().optional(),
  hypothesis: z.string().optional(),
  experimentType: z.enum(['AB', 'MULTIVARIATE', 'REDIRECT']),
  targetPages: z.array(z.string()).min(1, 'At least one target page is required'),
  trafficAllocation: z.number().min(1).max(100).default(100),
  primaryMetric: z.string().optional(),
  secondaryMetrics: z.array(z.string()).optional(),
  variants: z.array(variantSchema).min(2, 'At least 2 variants are required'),
}).refine((data) => {
  // Validate that at least one page URL is provided
  const validPages = data.targetPages.filter(page => page.trim().length > 0);
  return validPages.length > 0;
}, {
  message: 'At least one target page is required',
  path: ['targetPages'],
});

type ExperimentFormValues = z.infer<typeof experimentFormSchema>;

const STEPS = [
  { id: 'basics', title: 'Basics', description: 'Name and hypothesis' },
  { id: 'targeting', title: 'Targeting', description: 'URLs and traffic' },
  { id: 'variants', title: 'Variants', description: 'Test variations' },
  { id: 'goals', title: 'Goals', description: 'Success metrics' },
  { id: 'review', title: 'Review', description: 'Launch experiment' },
];

const EXPERIMENT_TYPES: { value: ExperimentType; label: string; description: string; icon: React.ReactNode }[] = [
  {
    value: 'AB',
    label: 'A/B Test',
    description: 'Test two or more variations of a single element',
    icon: <FlaskConical className="h-5 w-5" />,
  },
  {
    value: 'MULTIVARIATE',
    label: 'Multivariate',
    description: 'Test multiple combinations of elements',
    icon: <Layers className="h-5 w-5" />,
  },
  {
    value: 'REDIRECT',
    label: 'Redirect Test',
    description: 'Redirect traffic to different page versions',
    icon: <LinkIcon className="h-5 w-5" />,
  },
];

const CHANGE_TYPES = [
  { value: 'text', label: 'Change Text' },
  { value: 'html', label: 'Change HTML' },
  { value: 'attribute', label: 'Change Attribute' },
  { value: 'style', label: 'Change Style' },
  { value: 'remove', label: 'Remove Element' },
  { value: 'insert', label: 'Insert Element' },
];

export default function NewExperimentPage() {
  const router = useRouter();
  const [currentStep, setCurrentStep] = useState(0);
  const createExperiment = useCreateExperiment();
  const { selectedWebsiteId, setSelectedWebsiteId } = useCroStore();
  const { data: websites, isLoading: websitesLoading } = useAllWebsites();

  // Auto-select first website if none selected
  const availableWebsites = websites || [];
  const currentWebsiteId = selectedWebsiteId || (availableWebsites.length > 0 ? availableWebsites[0].id : null);

  const form = useForm<ExperimentFormValues>({
    resolver: zodResolver(experimentFormSchema),
    defaultValues: {
      name: '',
      description: '',
      hypothesis: '',
      experimentType: 'AB',
      targetPages: [''],
      trafficAllocation: 100,
      primaryMetric: 'conversions',
      secondaryMetrics: [],
      variants: [
        { name: 'Control', isControl: true, trafficWeight: 50, changes: [] },
        { name: 'Variation A', isControl: false, trafficWeight: 50, changes: [] },
      ],
    },
  });

  const { fields: urlFields, append: appendUrl, remove: removeUrl } = useFieldArray({
    control: form.control,
    name: 'targetPages' as never,
  });

  const { fields: variantFields, append: appendVariant, remove: removeVariant } = useFieldArray({
    control: form.control,
    name: 'variants',
  });

  const experimentType = form.watch('experimentType');
  const variants = form.watch('variants');

  const handleNext = async () => {
    // Validate current step fields
    const stepFields: Record<number, (keyof ExperimentFormValues)[]> = {
      0: ['name', 'experimentType'],
      1: ['targetPages', 'trafficAllocation'],
      2: ['variants'],
      3: ['primaryMetric'],
      4: [],
    };

    const fieldsToValidate = stepFields[currentStep];
    const isValid = await form.trigger(fieldsToValidate);

    if (isValid) {
      if (currentStep < STEPS.length - 1) {
        setCurrentStep(currentStep + 1);
      }
    }
  };

  const handleBack = () => {
    if (currentStep > 0) {
      setCurrentStep(currentStep - 1);
    }
  };

  const onSubmit = async (data: ExperimentFormValues) => {
    if (!currentWebsiteId) {
      form.setError('root', { message: 'Please select a website first' });
      return;
    }

    try {
      await createExperiment.mutateAsync({
        websiteId: currentWebsiteId,
        name: data.name,
        description: data.description,
        hypothesis: data.hypothesis,
        experimentType: data.experimentType,
        targetPages: data.targetPages.filter(page => page.trim().length > 0),
        trafficAllocation: data.trafficAllocation,
        primaryMetric: data.primaryMetric || 'conversions',
        secondaryMetrics: data.secondaryMetrics?.filter(m => m.length > 0),
        variants: data.variants.map(v => ({
          name: v.name,
          isControl: v.isControl,
          trafficWeight: v.trafficWeight,
          changes: v.changes,
          redirectUrl: v.redirectUrl,
        })),
      });
      router.push('/cro');
    } catch (error) {
      // Error handled by mutation
    }
  };

  // Balance variant weights
  const balanceWeights = () => {
    const equalWeight = Math.floor(100 / variants.length);
    const remainder = 100 - equalWeight * variants.length;

    variants.forEach((_, index) => {
      const weight = index === 0 ? equalWeight + remainder : equalWeight;
      form.setValue(`variants.${index}.trafficWeight`, weight);
    });
  };

  return (
    <div className="min-h-screen bg-background">
      {/* Header */}
      <div className="border-b bg-card/50 backdrop-blur-sm sticky top-0 z-10">
        <div className="max-w-5xl mx-auto px-6 py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-4">
              <Button variant="ghost" size="icon" onClick={() => router.push('/cro')}>
                <ArrowLeft className="h-4 w-4" />
              </Button>
              <div>
                <h1 className="text-xl font-semibold">Create Experiment</h1>
                <p className="text-sm text-muted-foreground">
                  Step {currentStep + 1} of {STEPS.length}: {STEPS[currentStep].title}
                </p>
              </div>
            </div>
            <div className="flex items-center gap-2">
              <Button variant="outline" onClick={() => router.push('/cro')}>
                Cancel
              </Button>
              {currentStep === STEPS.length - 1 ? (
                <Button
                  onClick={form.handleSubmit(onSubmit)}
                  disabled={createExperiment.isPending}
                >
                  {createExperiment.isPending ? 'Creating...' : 'Launch Experiment'}
                </Button>
              ) : (
                <Button onClick={handleNext}>
                  Continue
                  <ArrowRight className="h-4 w-4 ml-2" />
                </Button>
              )}
            </div>
          </div>

          {/* Progress Steps */}
          <div className="flex items-center gap-2 mt-6">
            {STEPS.map((step, index) => (
              <div
                key={step.id}
                className={cn(
                  "flex-1 flex items-center",
                  index < STEPS.length - 1 && "gap-2"
                )}
              >
                <button
                  onClick={() => index < currentStep && setCurrentStep(index)}
                  className={cn(
                    "flex items-center gap-2 px-3 py-2 rounded-lg text-sm font-medium transition-colors",
                    index === currentStep && "bg-primary text-primary-foreground",
                    index < currentStep && "bg-primary/20 text-primary cursor-pointer hover:bg-primary/30",
                    index > currentStep && "bg-muted text-muted-foreground"
                  )}
                >
                  {index < currentStep ? (
                    <CheckCircle2 className="h-4 w-4" />
                  ) : (
                    <span className="flex items-center justify-center h-5 w-5 rounded-full border-2 border-current text-xs">
                      {index + 1}
                    </span>
                  )}
                  <span className="hidden sm:inline">{step.title}</span>
                </button>
                {index < STEPS.length - 1 && (
                  <div className={cn(
                    "flex-1 h-0.5",
                    index < currentStep ? "bg-primary" : "bg-muted"
                  )} />
                )}
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Content */}
      <div className="max-w-3xl mx-auto px-6 py-8">
        <Form {...form}>
          <form onSubmit={form.handleSubmit(onSubmit)}>
            <AnimatePresence mode="wait">
              <motion.div
                key={currentStep}
                initial={{ opacity: 0, x: 20 }}
                animate={{ opacity: 1, x: 0 }}
                exit={{ opacity: 0, x: -20 }}
                transition={{ duration: 0.2 }}
              >
                {/* Step 1: Basics */}
                {currentStep === 0 && (
                  <div className="space-y-6">
                    <div>
                      <h2 className="text-lg font-semibold">Experiment Basics</h2>
                      <p className="text-muted-foreground">
                        Define your experiment and what you want to test
                      </p>
                    </div>

                    {/* Website Selector */}
                    {!websitesLoading && availableWebsites.length === 0 ? (
                      <Alert variant="destructive">
                        <AlertDescription>
                          No websites found. Please create a website first before creating an experiment.
                        </AlertDescription>
                      </Alert>
                    ) : (
                      <div className="space-y-2">
                        <Label>Website</Label>
                        <Select
                          value={currentWebsiteId || ''}
                          onValueChange={(value) => setSelectedWebsiteId(value)}
                        >
                          <SelectTrigger>
                            <SelectValue placeholder="Select a website" />
                          </SelectTrigger>
                          <SelectContent>
                            {availableWebsites.map((website) => (
                              <SelectItem key={website.id} value={website.id}>
                                {website.name || website.customDomain || website.subdomain || website.id}
                              </SelectItem>
                            ))}
                          </SelectContent>
                        </Select>
                        <p className="text-sm text-muted-foreground">
                          Select the website where this experiment will run
                        </p>
                      </div>
                    )}

                    {form.formState.errors.root && (
                      <Alert variant="destructive">
                        <AlertDescription>
                          {form.formState.errors.root.message}
                        </AlertDescription>
                      </Alert>
                    )}

                    <FormField
                      control={form.control}
                      name="name"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel>Experiment Name</FormLabel>
                          <FormControl>
                            <Input placeholder="e.g., Hero CTA Button Test" {...field} />
                          </FormControl>
                          <FormMessage />
                        </FormItem>
                      )}
                    />

                    <FormField
                      control={form.control}
                      name="hypothesis"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel>
                            Hypothesis
                            <TooltipProvider>
                              <Tooltip>
                                <TooltipTrigger asChild>
                                  <Info className="h-4 w-4 ml-1 inline text-muted-foreground" />
                                </TooltipTrigger>
                                <TooltipContent>
                                  <p className="max-w-xs">
                                    A good hypothesis follows: "If [change], then [outcome] because [reason]"
                                  </p>
                                </TooltipContent>
                              </Tooltip>
                            </TooltipProvider>
                          </FormLabel>
                          <FormControl>
                            <Textarea
                              placeholder="e.g., If we change the CTA button to green, then conversion rate will increase because green creates a stronger contrast"
                              {...field}
                            />
                          </FormControl>
                          <FormMessage />
                        </FormItem>
                      )}
                    />

                    <FormField
                      control={form.control}
                      name="experimentType"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel>Experiment Type</FormLabel>
                          <div className="grid grid-cols-2 gap-3 mt-2">
                            {EXPERIMENT_TYPES.map((type) => (
                              <Card
                                key={type.value}
                                className={cn(
                                  "cursor-pointer transition-all",
                                  field.value === type.value
                                    ? "border-primary ring-2 ring-primary/20"
                                    : "hover:border-primary/50"
                                )}
                                onClick={() => field.onChange(type.value)}
                              >
                                <CardContent className="p-4">
                                  <div className="flex items-start gap-3">
                                    <div className={cn(
                                      "p-2 rounded-lg",
                                      field.value === type.value
                                        ? "bg-primary text-primary-foreground"
                                        : "bg-muted"
                                    )}>
                                      {type.icon}
                                    </div>
                                    <div>
                                      <p className="font-medium">{type.label}</p>
                                      <p className="text-sm text-muted-foreground">
                                        {type.description}
                                      </p>
                                    </div>
                                  </div>
                                </CardContent>
                              </Card>
                            ))}
                          </div>
                          <FormMessage />
                        </FormItem>
                      )}
                    />

                    <FormField
                      control={form.control}
                      name="description"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel>Description (Optional)</FormLabel>
                          <FormControl>
                            <Textarea
                              placeholder="Additional notes about this experiment..."
                              {...field}
                            />
                          </FormControl>
                          <FormMessage />
                        </FormItem>
                      )}
                    />
                  </div>
                )}

                {/* Step 2: Targeting */}
                {currentStep === 1 && (
                  <div className="space-y-6">
                    <div>
                      <h2 className="text-lg font-semibold">Targeting</h2>
                      <p className="text-muted-foreground">
                        Define where and how much traffic to include
                      </p>
                    </div>

                    <div>
                      <Label>Target URLs</Label>
                      <p className="text-sm text-muted-foreground mb-3">
                        Pages where this experiment will run
                      </p>
                      <div className="space-y-2">
                        {urlFields.map((field, index) => (
                          <div key={field.id} className="flex items-center gap-2">
                            <FormField
                              control={form.control}
                              name={`targetPages.${index}`}
                              render={({ field }) => (
                                <FormItem className="flex-1">
                                  <FormControl>
                                    <Input
                                      placeholder="https://example.com/page"
                                      {...field}
                                    />
                                  </FormControl>
                                  <FormMessage />
                                </FormItem>
                              )}
                            />
                            {urlFields.length > 1 && (
                              <Button
                                type="button"
                                variant="ghost"
                                size="icon"
                                onClick={() => removeUrl(index)}
                              >
                                <Trash2 className="h-4 w-4 text-muted-foreground" />
                              </Button>
                            )}
                          </div>
                        ))}
                        <Button
                          type="button"
                          variant="outline"
                          size="sm"
                          onClick={() => appendUrl('' as never)}
                        >
                          <Plus className="h-4 w-4 mr-2" />
                          Add URL
                        </Button>
                      </div>
                    </div>

                    <FormField
                      control={form.control}
                      name="trafficAllocation"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel>Traffic Allocation</FormLabel>
                          <FormDescription>
                            Percentage of visitors to include in this experiment
                          </FormDescription>
                          <div className="flex items-center gap-4 mt-2">
                            <Slider
                              value={[field.value]}
                              onValueChange={([value]) => field.onChange(value)}
                              max={100}
                              min={1}
                              step={1}
                              className="flex-1"
                            />
                            <div className="flex items-center gap-1 min-w-[80px]">
                              <Input
                                type="number"
                                value={field.value}
                                onChange={(e) => field.onChange(Number(e.target.value))}
                                min={1}
                                max={100}
                                className="w-16 text-center"
                              />
                              <Percent className="h-4 w-4 text-muted-foreground" />
                            </div>
                          </div>
                          <FormMessage />
                        </FormItem>
                      )}
                    />

                    <Card className="bg-muted/50">
                      <CardContent className="p-4">
                        <div className="flex items-start gap-3">
                          <Info className="h-5 w-5 text-primary mt-0.5" />
                          <div>
                            <p className="font-medium">URL Matching</p>
                            <p className="text-sm text-muted-foreground">
                              Exact URLs are matched by default. Use wildcard (*) for pattern matching,
                              e.g., https://example.com/products/*
                            </p>
                          </div>
                        </div>
                      </CardContent>
                    </Card>
                  </div>
                )}

                {/* Step 3: Variants */}
                {currentStep === 2 && (
                  <div className="space-y-6">
                    <div className="flex items-center justify-between">
                      <div>
                        <h2 className="text-lg font-semibold">Variants</h2>
                        <p className="text-muted-foreground">
                          Define the variations you want to test
                        </p>
                      </div>
                      <div className="flex items-center gap-2">
                        <Button
                          type="button"
                          variant="outline"
                          size="sm"
                          onClick={balanceWeights}
                        >
                          Balance Weights
                        </Button>
                        <Button
                          type="button"
                          variant="outline"
                          size="sm"
                          onClick={() => appendVariant({
                            name: `Variation ${String.fromCharCode(65 + variantFields.length - 1)}`,
                            isControl: false,
                            trafficWeight: 0,
                            changes: [],
                          })}
                        >
                          <Plus className="h-4 w-4 mr-2" />
                          Add Variant
                        </Button>
                      </div>
                    </div>

                    <div className="space-y-4">
                      {variantFields.map((field, index) => (
                        <VariantEditor
                          key={field.id}
                          index={index}
                          control={form.control}
                          experimentType={experimentType}
                          onRemove={() => removeVariant(index)}
                          canRemove={variantFields.length > 2}
                        />
                      ))}
                    </div>

                    {/* Weight distribution visualization */}
                    <Card>
                      <CardHeader className="pb-2">
                        <CardTitle className="text-sm">Traffic Distribution</CardTitle>
                      </CardHeader>
                      <CardContent>
                        <div className="flex h-4 rounded-full overflow-hidden bg-muted">
                          {variants.map((variant, index) => (
                            <div
                              key={index}
                              className={cn(
                                "h-full transition-all",
                                variant.isControl ? "bg-muted-foreground" : "bg-primary",
                                index > 0 && "border-l-2 border-background"
                              )}
                              style={{ width: `${variant.trafficWeight}%` }}
                            />
                          ))}
                        </div>
                        <div className="flex justify-between mt-2 text-xs text-muted-foreground">
                          {variants.map((variant, index) => (
                            <span key={index}>{variant.name}: {variant.trafficWeight}%</span>
                          ))}
                        </div>
                      </CardContent>
                    </Card>
                  </div>
                )}

                {/* Step 4: Goals */}
                {currentStep === 3 && (
                  <div className="space-y-6">
                    <div>
                      <h2 className="text-lg font-semibold">Goals</h2>
                      <p className="text-muted-foreground">
                        Define how you will measure success
                      </p>
                    </div>

                    <FormField
                      control={form.control}
                      name="primaryMetric"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel>Primary Goal</FormLabel>
                          <Select onValueChange={field.onChange} value={field.value}>
                            <FormControl>
                              <SelectTrigger>
                                <SelectValue placeholder="Select a primary goal" />
                              </SelectTrigger>
                            </FormControl>
                            <SelectContent>
                              <SelectItem value="conversion">Page Conversion</SelectItem>
                              <SelectItem value="click">Click on Element</SelectItem>
                              <SelectItem value="form_submit">Form Submission</SelectItem>
                              <SelectItem value="page_view">Page View</SelectItem>
                              <SelectItem value="revenue">Revenue</SelectItem>
                              <SelectItem value="engagement">Engagement Time</SelectItem>
                              <SelectItem value="custom">Custom Event</SelectItem>
                            </SelectContent>
                          </Select>
                          <FormDescription>
                            The main metric used to determine the winner
                          </FormDescription>
                          <FormMessage />
                        </FormItem>
                      )}
                    />

                    <div>
                      <Label>Secondary Goals (Optional)</Label>
                      <p className="text-sm text-muted-foreground mb-3">
                        Additional metrics to track alongside the primary goal
                      </p>
                      <div className="flex flex-wrap gap-2">
                        {['Bounce Rate', 'Time on Page', 'Scroll Depth', 'Clicks'].map((goal) => (
                          <Badge
                            key={goal}
                            variant="outline"
                            className="cursor-pointer hover:bg-accent"
                          >
                            {goal}
                          </Badge>
                        ))}
                        <Badge variant="outline" className="cursor-pointer hover:bg-accent">
                          <Plus className="h-3 w-3 mr-1" />
                          Add Goal
                        </Badge>
                      </div>
                    </div>

                    <Card className="bg-muted/50">
                      <CardContent className="p-4">
                        <div className="flex items-start gap-3">
                          <Target className="h-5 w-5 text-primary mt-0.5" />
                          <div>
                            <p className="font-medium">Statistical Significance</p>
                            <p className="text-sm text-muted-foreground">
                              The experiment will automatically calculate statistical significance
                              at 95% confidence level. You will be notified when results are significant.
                            </p>
                          </div>
                        </div>
                      </CardContent>
                    </Card>
                  </div>
                )}

                {/* Step 5: Review */}
                {currentStep === 4 && (
                  <div className="space-y-6">
                    <div>
                      <h2 className="text-lg font-semibold">Review & Launch</h2>
                      <p className="text-muted-foreground">
                        Review your experiment settings before launching
                      </p>
                    </div>

                    <Card>
                      <CardHeader>
                        <CardTitle>{form.getValues('name')}</CardTitle>
                        <CardDescription>
                          {EXPERIMENT_TYPES.find(t => t.value === experimentType)?.label}
                        </CardDescription>
                      </CardHeader>
                      <CardContent className="space-y-4">
                        {form.getValues('hypothesis') && (
                          <div>
                            <Label className="text-xs text-muted-foreground">HYPOTHESIS</Label>
                            <p className="text-sm">{form.getValues('hypothesis')}</p>
                          </div>
                        )}

                        <div>
                          <Label className="text-xs text-muted-foreground">TARGET URLS</Label>
                          <div className="flex flex-wrap gap-2 mt-1">
                            {form.getValues('targetPages').filter(u => u).map((url, i) => (
                              <Badge key={i} variant="secondary">{url}</Badge>
                            ))}
                          </div>
                        </div>

                        <div>
                          <Label className="text-xs text-muted-foreground">TRAFFIC ALLOCATION</Label>
                          <p className="text-sm">{form.getValues('trafficAllocation')}% of visitors</p>
                        </div>

                        <div>
                          <Label className="text-xs text-muted-foreground">VARIANTS</Label>
                          <div className="space-y-2 mt-1">
                            {variants.map((variant, i) => (
                              <div key={i} className="flex items-center justify-between p-2 rounded-lg bg-muted">
                                <div className="flex items-center gap-2">
                                  <div className={cn(
                                    "h-3 w-3 rounded-full",
                                    variant.isControl ? "bg-muted-foreground" : "bg-primary"
                                  )} />
                                  <span className="font-medium">{variant.name}</span>
                                  {variant.isControl && (
                                    <Badge variant="outline" className="text-xs">Control</Badge>
                                  )}
                                </div>
                                <span className="text-sm text-muted-foreground">
                                  {variant.trafficWeight}%
                                </span>
                              </div>
                            ))}
                          </div>
                        </div>

                        {form.getValues('primaryMetric') && (
                          <div>
                            <Label className="text-xs text-muted-foreground">PRIMARY METRIC</Label>
                            <p className="text-sm capitalize">
                              {form.getValues('primaryMetric')?.replace('_', ' ')}
                            </p>
                          </div>
                        )}
                      </CardContent>
                    </Card>

                    {/* Show form errors */}
                    {Object.keys(form.formState.errors).length > 0 && (
                      <Alert variant="destructive">
                        <AlertDescription>
                          <p className="font-medium mb-2">Please fix the following errors:</p>
                          <ul className="list-disc list-inside text-sm">
                            {form.formState.errors.name && <li>Name: {form.formState.errors.name.message}</li>}
                            {form.formState.errors.targetPages && <li>Target Pages: {form.formState.errors.targetPages.message}</li>}
                            {form.formState.errors.variants && <li>Variants: {form.formState.errors.variants.message}</li>}
                            {form.formState.errors.root && <li>{form.formState.errors.root.message}</li>}
                          </ul>
                        </AlertDescription>
                      </Alert>
                    )}

                    {!currentWebsiteId && (
                      <Alert variant="destructive">
                        <AlertDescription>
                          Please select a website in Step 1 before launching the experiment.
                        </AlertDescription>
                      </Alert>
                    )}

                    {Object.keys(form.formState.errors).length === 0 && currentWebsiteId && (
                      <Card className="border-primary bg-primary/5">
                        <CardContent className="p-4">
                          <div className="flex items-start gap-3">
                            <CheckCircle2 className="h-5 w-5 text-primary mt-0.5" />
                            <div>
                              <p className="font-medium">Ready to Launch</p>
                              <p className="text-sm text-muted-foreground">
                                Your experiment is ready. Once launched, it will start collecting
                                data immediately. You can pause or stop it at any time.
                              </p>
                            </div>
                          </div>
                        </CardContent>
                      </Card>
                    )}
                  </div>
                )}
              </motion.div>
            </AnimatePresence>

            {/* Navigation */}
            <div className="flex items-center justify-between mt-8 pt-6 border-t">
              <Button
                type="button"
                variant="outline"
                onClick={handleBack}
                disabled={currentStep === 0}
              >
                <ArrowLeft className="h-4 w-4 mr-2" />
                Back
              </Button>
              {currentStep === STEPS.length - 1 ? (
                <Button
                  type="submit"
                  disabled={createExperiment.isPending}
                >
                  {createExperiment.isPending ? 'Creating...' : 'Launch Experiment'}
                </Button>
              ) : (
                <Button type="button" onClick={handleNext}>
                  Continue
                  <ArrowRight className="h-4 w-4 ml-2" />
                </Button>
              )}
            </div>
          </form>
        </Form>
      </div>
    </div>
  );
}

// ============================================
// Variant Editor Component
// ============================================

interface VariantEditorProps {
  index: number;
  control: any;
  experimentType: ExperimentType;
  onRemove: () => void;
  canRemove: boolean;
}

function VariantEditor({ index, control, experimentType, onRemove, canRemove }: VariantEditorProps) {
  const [isExpanded, setIsExpanded] = useState(false);

  const { fields: changeFields, append: appendChange, remove: removeChange } = useFieldArray({
    control,
    name: `variants.${index}.changes`,
  });

  return (
    <Card>
      <CardHeader className="pb-3">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-3">
            <GripVertical className="h-4 w-4 text-muted-foreground cursor-grab" />
            <FormField
              control={control}
              name={`variants.${index}.name`}
              render={({ field }) => (
                <FormItem>
                  <FormControl>
                    <Input
                      {...field}
                      className="font-medium border-0 bg-transparent p-0 h-auto focus-visible:ring-0"
                      placeholder="Variant name"
                    />
                  </FormControl>
                </FormItem>
              )}
            />
            <FormField
              control={control}
              name={`variants.${index}.isControl`}
              render={({ field }) => (
                <Badge
                  variant={field.value ? 'default' : 'outline'}
                  className="cursor-pointer"
                  onClick={() => field.onChange(!field.value)}
                >
                  {field.value ? 'Control' : 'Variation'}
                </Badge>
              )}
            />
          </div>
          <div className="flex items-center gap-2">
            <FormField
              control={control}
              name={`variants.${index}.trafficWeight`}
              render={({ field }) => (
                <div className="flex items-center gap-1">
                  <Input
                    type="number"
                    value={field.value}
                    onChange={(e) => field.onChange(Number(e.target.value))}
                    min={0}
                    max={100}
                    className="w-16 text-center h-8"
                  />
                  <span className="text-sm text-muted-foreground">%</span>
                </div>
              )}
            />
            {canRemove && (
              <Button
                type="button"
                variant="ghost"
                size="icon"
                onClick={onRemove}
              >
                <Trash2 className="h-4 w-4 text-muted-foreground" />
              </Button>
            )}
          </div>
        </div>
      </CardHeader>

      {experimentType === 'REDIRECT' ? (
        <CardContent>
          <FormField
            control={control}
            name={`variants.${index}.redirectUrl`}
            render={({ field }) => (
              <FormItem>
                <FormLabel>Redirect URL</FormLabel>
                <FormControl>
                  <Input placeholder="https://example.com/variant-page" {...field} />
                </FormControl>
                <FormMessage />
              </FormItem>
            )}
          />
        </CardContent>
      ) : (
        <CardContent className="pt-0">
          <Button
            type="button"
            variant="ghost"
            size="sm"
            className="w-full justify-start text-muted-foreground"
            onClick={() => setIsExpanded(!isExpanded)}
          >
            <Code className="h-4 w-4 mr-2" />
            {isExpanded ? 'Hide' : 'Show'} Changes ({changeFields.length})
          </Button>

          <AnimatePresence>
            {isExpanded && (
              <motion.div
                initial={{ height: 0, opacity: 0 }}
                animate={{ height: 'auto', opacity: 1 }}
                exit={{ height: 0, opacity: 0 }}
                className="overflow-hidden"
              >
                <div className="space-y-3 mt-3 pt-3 border-t">
                  {changeFields.map((field, changeIndex) => (
                    <div key={field.id} className="flex items-start gap-2 p-3 rounded-lg bg-muted">
                      <div className="flex-1 grid grid-cols-2 gap-2">
                        <FormField
                          control={control}
                          name={`variants.${index}.changes.${changeIndex}.selector`}
                          render={({ field }) => (
                            <FormItem>
                              <FormControl>
                                <Input placeholder="CSS Selector" {...field} />
                              </FormControl>
                            </FormItem>
                          )}
                        />
                        <FormField
                          control={control}
                          name={`variants.${index}.changes.${changeIndex}.changeType`}
                          render={({ field }) => (
                            <Select onValueChange={field.onChange} value={field.value}>
                              <FormControl>
                                <SelectTrigger>
                                  <SelectValue />
                                </SelectTrigger>
                              </FormControl>
                              <SelectContent>
                                {CHANGE_TYPES.map((type) => (
                                  <SelectItem key={type.value} value={type.value}>
                                    {type.label}
                                  </SelectItem>
                                ))}
                              </SelectContent>
                            </Select>
                          )}
                        />
                        <FormField
                          control={control}
                          name={`variants.${index}.changes.${changeIndex}.value`}
                          render={({ field }) => (
                            <FormItem className="col-span-2">
                              <FormControl>
                                <Input placeholder="New value" {...field} />
                              </FormControl>
                            </FormItem>
                          )}
                        />
                      </div>
                      <Button
                        type="button"
                        variant="ghost"
                        size="icon"
                        onClick={() => removeChange(changeIndex)}
                      >
                        <Trash2 className="h-4 w-4" />
                      </Button>
                    </div>
                  ))}
                  <Button
                    type="button"
                    variant="outline"
                    size="sm"
                    onClick={() => appendChange({
                      selector: '',
                      changeType: 'text',
                      value: '',
                    })}
                  >
                    <Plus className="h-4 w-4 mr-2" />
                    Add Change
                  </Button>
                </div>
              </motion.div>
            )}
          </AnimatePresence>
        </CardContent>
      )}
    </Card>
  );
}
