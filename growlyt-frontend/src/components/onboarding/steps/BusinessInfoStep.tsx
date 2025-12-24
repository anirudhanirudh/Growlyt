'use client';

import { useState, useEffect } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Globe, PenLine, ChevronDown, Loader2, Sparkles, Building2 } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Checkbox } from '@/components/ui/checkbox';
import { useProfileGeneration, useBusinessProfile } from '@/hooks/onboarding/useOnboarding';
import { useOnboardingStore } from '@/stores/onboardingStore';
import type { BusinessProfile, Industry } from '@/types/onboarding';
import { cn } from '@/lib/utils';

interface BusinessInfoStepProps {
  profile: BusinessProfile | null | undefined;
  industries: Industry[];
  onValidChange: (valid: boolean) => void;
}

type InputMethod = 'url' | 'description' | 'manual';

export function BusinessInfoStep({
  profile,
  industries,
  onValidChange,
}: BusinessInfoStepProps) {
  const [inputMethod, setInputMethod] = useState<InputMethod | null>(null);
  const [websiteUrl, setWebsiteUrl] = useState(profile?.websiteUrl || '');
  const [description, setDescription] = useState(profile?.businessDescription || '');
  const [showManualForm, setShowManualForm] = useState(false);

  // Manual form fields
  const [businessName, setBusinessName] = useState(profile?.businessName || '');
  const [selectedIndustry, setSelectedIndustry] = useState(profile?.industry?.id || '');
  const [services, setServices] = useState(profile?.businessDescription || '');
  const [city, setCity] = useState(profile?.headquartersCity || '');
  const [country, setCountry] = useState(profile?.headquartersCountry || '');
  const [isLocalBusiness, setIsLocalBusiness] = useState(profile?.isLocalBusiness || false);

  const { generate, isStarting, pollTask } = useProfileGeneration();
  const { createProfile, isCreating } = useBusinessProfile();
  const { generationTask, isGenerating } = useOnboardingStore();

  // URL validation
  const isValidUrl = (url: string) => {
    try {
      new URL(url.startsWith('http') ? url : `https://${url}`);
      return true;
    } catch {
      return false;
    }
  };

  // Validate based on input method
  useEffect(() => {
    if (inputMethod === 'url') {
      onValidChange(isValidUrl(websiteUrl) && !isGenerating);
    } else if (inputMethod === 'description') {
      onValidChange(description.length >= 20 && !isGenerating);
    } else if (inputMethod === 'manual') {
      onValidChange(
        businessName.length > 0 &&
          selectedIndustry.length > 0 &&
          services.length > 0 &&
          !isCreating
      );
    } else {
      onValidChange(false);
    }
  }, [
    inputMethod,
    websiteUrl,
    description,
    businessName,
    selectedIndustry,
    services,
    isGenerating,
    isCreating,
    onValidChange,
  ]);

  // Handle URL analysis
  const handleAnalyzeUrl = async () => {
    const fullUrl = websiteUrl.startsWith('http') ? websiteUrl : `https://${websiteUrl}`;
    generate(
      { inputType: 'URL', input: fullUrl, generatePersonas: true, generateCompetitors: true },
      {
        onSuccess: (task) => {
          pollTask(task.taskId);
        },
      }
    );
  };

  // Handle description generation
  const handleGenerateFromDescription = async () => {
    generate(
      { inputType: 'DESCRIPTION', input: description, generatePersonas: true, generateCompetitors: true },
      {
        onSuccess: (task) => {
          pollTask(task.taskId);
        },
      }
    );
  };

  // Handle manual form submit
  const handleManualSubmit = () => {
    createProfile({
      businessName,
      businessDescription: services,
      industryId: selectedIndustry,
      headquartersCity: city,
      headquartersCountry: country,
      isLocalBusiness,
    });
  };

  const isProcessing = isStarting || isGenerating || isCreating;

  return (
    <div className="max-w-2xl mx-auto">
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
      >
        <h1 className="text-2xl md:text-3xl font-bold mb-2">
          Tell us about your business
        </h1>
        <p className="text-muted-foreground mb-8">
          Choose how you&apos;d like to start - we&apos;ll help fill in the details.
        </p>
      </motion.div>

      {/* AI generation in progress */}
      <AnimatePresence>
        {isGenerating && generationTask && (
          <motion.div
            initial={{ opacity: 0, scale: 0.95 }}
            animate={{ opacity: 1, scale: 1 }}
            exit={{ opacity: 0, scale: 0.95 }}
          >
            <Card className="p-8 text-center mb-6">
              <div className="w-16 h-16 mx-auto mb-4 bg-primary/10 rounded-full flex items-center justify-center">
                <Sparkles className="w-8 h-8 text-primary animate-pulse" />
              </div>
              <h3 className="text-lg font-semibold mb-2">Analyzing your business...</h3>
              <p className="text-sm text-muted-foreground mb-4">
                {generationTask.message || 'This usually takes about 30 seconds'}
              </p>
              <div className="w-full max-w-xs mx-auto h-2 bg-muted rounded-full overflow-hidden">
                <motion.div
                  className="h-full bg-primary"
                  initial={{ width: '0%' }}
                  animate={{ width: `${generationTask.progress || 0}%` }}
                  transition={{ duration: 0.5 }}
                />
              </div>
            </Card>
          </motion.div>
        )}
      </AnimatePresence>

      {/* Input method selection */}
      {!isGenerating && (
        <div className="space-y-4">
          {/* URL Option */}
          <motion.div
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 }}
          >
            <Card
              className={cn(
                'p-6 cursor-pointer transition-all hover:shadow-md',
                inputMethod === 'url' && 'ring-2 ring-primary'
              )}
              onClick={() => setInputMethod('url')}
            >
              <div className="flex items-start gap-4">
                <div className="w-12 h-12 rounded-lg bg-primary/10 flex items-center justify-center shrink-0">
                  <Globe className="w-6 h-6 text-primary" />
                </div>
                <div className="flex-1">
                  <h3 className="font-semibold mb-1">Enter your website URL</h3>
                  <p className="text-sm text-muted-foreground mb-4">
                    We&apos;ll analyze your site and pre-fill information
                  </p>

                  <AnimatePresence>
                    {inputMethod === 'url' && (
                      <motion.div
                        initial={{ opacity: 0, height: 0 }}
                        animate={{ opacity: 1, height: 'auto' }}
                        exit={{ opacity: 0, height: 0 }}
                        className="space-y-3"
                      >
                        <div className="flex gap-2">
                          <Input
                            placeholder="https://yourwebsite.com"
                            value={websiteUrl}
                            onChange={(e) => setWebsiteUrl(e.target.value)}
                            onClick={(e) => e.stopPropagation()}
                          />
                          <Button
                            onClick={(e) => {
                              e.stopPropagation();
                              handleAnalyzeUrl();
                            }}
                            disabled={!isValidUrl(websiteUrl) || isProcessing}
                          >
                            {isStarting ? (
                              <Loader2 className="w-4 h-4 animate-spin" />
                            ) : (
                              'Analyze'
                            )}
                          </Button>
                        </div>
                        {websiteUrl && !isValidUrl(websiteUrl) && (
                          <p className="text-xs text-destructive">
                            Please enter a valid URL
                          </p>
                        )}
                      </motion.div>
                    )}
                  </AnimatePresence>
                </div>
              </div>
            </Card>
          </motion.div>

          {/* Description Option */}
          <motion.div
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.2 }}
          >
            <Card
              className={cn(
                'p-6 cursor-pointer transition-all hover:shadow-md',
                inputMethod === 'description' && 'ring-2 ring-primary'
              )}
              onClick={() => setInputMethod('description')}
            >
              <div className="flex items-start gap-4">
                <div className="w-12 h-12 rounded-lg bg-primary/10 flex items-center justify-center shrink-0">
                  <PenLine className="w-6 h-6 text-primary" />
                </div>
                <div className="flex-1">
                  <h3 className="font-semibold mb-1">Describe your business</h3>
                  <p className="text-sm text-muted-foreground mb-4">
                    Tell us in a few sentences what you do
                  </p>

                  <AnimatePresence>
                    {inputMethod === 'description' && (
                      <motion.div
                        initial={{ opacity: 0, height: 0 }}
                        animate={{ opacity: 1, height: 'auto' }}
                        exit={{ opacity: 0, height: 0 }}
                        className="space-y-3"
                      >
                        <Textarea
                          placeholder="We run a boutique accounting firm in Austin specializing in startups and e-commerce businesses..."
                          value={description}
                          onChange={(e) => setDescription(e.target.value)}
                          onClick={(e) => e.stopPropagation()}
                          rows={4}
                          maxLength={500}
                        />
                        <div className="flex items-center justify-between">
                          <span className="text-xs text-muted-foreground">
                            {description.length}/500 characters
                          </span>
                          <Button
                            onClick={(e) => {
                              e.stopPropagation();
                              handleGenerateFromDescription();
                            }}
                            disabled={description.length < 20 || isProcessing}
                          >
                            {isStarting ? (
                              <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                            ) : (
                              <Sparkles className="w-4 h-4 mr-2" />
                            )}
                            Generate Profile
                          </Button>
                        </div>
                      </motion.div>
                    )}
                  </AnimatePresence>
                </div>
              </div>
            </Card>
          </motion.div>

          {/* Manual Option */}
          <motion.div
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.3 }}
          >
            <button
              type="button"
              className="flex items-center gap-2 text-sm text-muted-foreground hover:text-foreground transition-colors mx-auto"
              onClick={() => {
                setInputMethod('manual');
                setShowManualForm(!showManualForm);
              }}
            >
              <Building2 className="w-4 h-4" />
              Or fill in manually
              <ChevronDown
                className={cn(
                  'w-4 h-4 transition-transform',
                  showManualForm && 'rotate-180'
                )}
              />
            </button>

            <AnimatePresence>
              {inputMethod === 'manual' && showManualForm && (
                <motion.div
                  initial={{ opacity: 0, height: 0 }}
                  animate={{ opacity: 1, height: 'auto' }}
                  exit={{ opacity: 0, height: 0 }}
                >
                  <Card className="mt-4 p-6">
                    <h3 className="font-semibold mb-4">Business Details</h3>
                    <div className="space-y-4">
                      <div>
                        <Label htmlFor="businessName">Business Name *</Label>
                        <Input
                          id="businessName"
                          value={businessName}
                          onChange={(e) => setBusinessName(e.target.value)}
                          placeholder="Your Business Name"
                        />
                      </div>

                      <div>
                        <Label htmlFor="industry">Industry *</Label>
                        <Select
                          value={selectedIndustry}
                          onValueChange={setSelectedIndustry}
                        >
                          <SelectTrigger>
                            <SelectValue placeholder="Select an industry" />
                          </SelectTrigger>
                          <SelectContent>
                            {industries.map((industry) => (
                              <SelectItem key={industry.id} value={industry.id}>
                                {industry.name}
                              </SelectItem>
                            ))}
                          </SelectContent>
                        </Select>
                      </div>

                      <div>
                        <Label htmlFor="services">What do you offer? *</Label>
                        <Textarea
                          id="services"
                          value={services}
                          onChange={(e) => setServices(e.target.value)}
                          placeholder="Describe your products or services..."
                          rows={3}
                        />
                      </div>

                      <div className="grid grid-cols-2 gap-4">
                        <div>
                          <Label htmlFor="city">City</Label>
                          <Input
                            id="city"
                            value={city}
                            onChange={(e) => setCity(e.target.value)}
                            placeholder="City"
                          />
                        </div>
                        <div>
                          <Label htmlFor="country">Country</Label>
                          <Input
                            id="country"
                            value={country}
                            onChange={(e) => setCountry(e.target.value)}
                            placeholder="Country"
                          />
                        </div>
                      </div>

                      <div className="flex items-center gap-2">
                        <Checkbox
                          id="localBusiness"
                          checked={isLocalBusiness}
                          onCheckedChange={(checked) =>
                            setIsLocalBusiness(checked as boolean)
                          }
                        />
                        <Label htmlFor="localBusiness" className="font-normal">
                          This is a local business (serves specific geographic area)
                        </Label>
                      </div>

                      <Button
                        onClick={handleManualSubmit}
                        disabled={
                          !businessName ||
                          !selectedIndustry ||
                          !services ||
                          isProcessing
                        }
                        className="w-full"
                      >
                        {isCreating ? (
                          <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                        ) : null}
                        Save & Continue
                      </Button>
                    </div>
                  </Card>
                </motion.div>
              )}
            </AnimatePresence>
          </motion.div>
        </div>
      )}
    </div>
  );
}
