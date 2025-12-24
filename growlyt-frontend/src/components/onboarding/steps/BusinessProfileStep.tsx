'use client';

import { useState, useEffect } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Edit2, RefreshCw, Check, X, Sparkles, Building2, Target, MessageSquare } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Badge } from '@/components/ui/badge';
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogFooter,
} from '@/components/ui/dialog';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { useBusinessProfile, useProfileGeneration } from '@/hooks/onboarding/useOnboarding';
import { useOnboardingStore } from '@/stores/onboardingStore';
import type { BusinessProfile, Industry, BusinessModel, CompanyStage } from '@/types/onboarding';
import { cn } from '@/lib/utils';

interface BusinessProfileStepProps {
  profile: BusinessProfile | null | undefined;
  industries: Industry[];
  onValidChange: (valid: boolean) => void;
}

type EditSection = 'classification' | 'value' | 'brand' | null;

export function BusinessProfileStep({
  profile,
  industries,
  onValidChange,
}: BusinessProfileStepProps) {
  const [editSection, setEditSection] = useState<EditSection>(null);
  const { updateProfile, isUpdating } = useBusinessProfile();
  const { generate, isStarting, pollTask } = useProfileGeneration();
  const { isGenerating } = useOnboardingStore();

  // Form states for each section
  const [classificationForm, setClassificationForm] = useState({
    industryId: profile?.industry?.id || '',
    niche: profile?.niche || '',
    businessModel: profile?.businessModel || '',
    companyStage: profile?.companyStage || '',
  });

  const [valueForm, setValueForm] = useState({
    valueProposition: profile?.valueProposition || '',
    uniqueSellingPoints: profile?.uniqueSellingPoints || [],
    keyDifferentiators: profile?.keyDifferentiators || [],
  });

  const [brandForm, setBrandForm] = useState({
    tone: profile?.brandVoice?.tone || '',
    personality: profile?.brandVoice?.personality || '',
    adjectives: profile?.brandVoice?.adjectives || [],
    avoidWords: profile?.brandVoice?.avoidWords || [],
  });

  // Sync form state when profile changes
  useEffect(() => {
    if (profile) {
      setClassificationForm({
        industryId: profile.industry?.id || '',
        niche: profile.niche || '',
        businessModel: profile.businessModel || '',
        companyStage: profile.companyStage || '',
      });
      setValueForm({
        valueProposition: profile.valueProposition || '',
        uniqueSellingPoints: profile.uniqueSellingPoints || [],
        keyDifferentiators: profile.keyDifferentiators || [],
      });
      setBrandForm({
        tone: profile.brandVoice?.tone || '',
        personality: profile.brandVoice?.personality || '',
        adjectives: profile.brandVoice?.adjectives || [],
        avoidWords: profile.brandVoice?.avoidWords || [],
      });
    }
  }, [profile]);

  // Validate step
  useEffect(() => {
    const hasProfile = !!profile;
    const hasBasicInfo = !!profile?.businessName;
    onValidChange(hasProfile && hasBasicInfo && !isUpdating && !isGenerating);
  }, [profile, isUpdating, isGenerating, onValidChange]);

  // Handle save for each section
  const handleSaveClassification = () => {
    if (!profile) return;
    updateProfile({
      ...profile,
      industryId: classificationForm.industryId,
      niche: classificationForm.niche,
      businessModel: classificationForm.businessModel as BusinessModel,
      companyStage: classificationForm.companyStage as CompanyStage,
    });
    setEditSection(null);
  };

  const handleSaveValue = () => {
    if (!profile) return;
    updateProfile({
      ...profile,
      valueProposition: valueForm.valueProposition,
      uniqueSellingPoints: valueForm.uniqueSellingPoints,
      keyDifferentiators: valueForm.keyDifferentiators,
    });
    setEditSection(null);
  };

  const handleSaveBrand = () => {
    if (!profile) return;
    updateProfile({
      ...profile,
      brandVoice: {
        tone: brandForm.tone,
        personality: brandForm.personality,
        adjectives: brandForm.adjectives,
        avoidWords: brandForm.avoidWords,
      },
    });
    setEditSection(null);
  };

  // Handle regenerate
  const handleRegenerate = () => {
    if (!profile?.businessDescription) return;
    generate(
      {
        inputType: 'DESCRIPTION',
        input: profile.businessDescription,
        generatePersonas: true,
        generateCompetitors: false,
      },
      {
        onSuccess: (task) => {
          pollTask(task.taskId);
        },
      }
    );
  };

  // Add/remove list items
  const handleAddToList = (
    setter: React.Dispatch<React.SetStateAction<string[]>>,
    value: string
  ) => {
    if (value.trim()) {
      setter((prev) => [...prev, value.trim()]);
    }
  };

  const handleRemoveFromList = (
    setter: React.Dispatch<React.SetStateAction<string[]>>,
    index: number
  ) => {
    setter((prev) => prev.filter((_, i) => i !== index));
  };

  if (!profile) {
    return (
      <div className="text-center py-12">
        <p className="text-muted-foreground">
          No business profile found. Please go back and enter your business information.
        </p>
      </div>
    );
  }

  return (
    <div className="max-w-2xl mx-auto">
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
      >
        <h1 className="text-2xl md:text-3xl font-bold mb-2">
          We&apos;ve analyzed your business
        </h1>
        <p className="text-muted-foreground mb-8">
          Review and edit the profile we&apos;ve created for you.
        </p>
      </motion.div>

      {/* Loading overlay during regeneration */}
      <AnimatePresence>
        {isGenerating && (
          <motion.div
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            className="fixed inset-0 bg-background/80 backdrop-blur-sm z-50 flex items-center justify-center"
          >
            <Card className="p-8 text-center">
              <Sparkles className="w-12 h-12 text-primary mx-auto mb-4 animate-pulse" />
              <h3 className="text-lg font-semibold mb-2">Regenerating profile...</h3>
              <p className="text-sm text-muted-foreground">This may take a moment</p>
            </Card>
          </motion.div>
        )}
      </AnimatePresence>

      {/* Profile sections */}
      <div className="space-y-4">
        {/* Classification Section */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.1 }}
        >
          <ProfileSection
            icon={Building2}
            title="Business Classification"
            onEdit={() => setEditSection('classification')}
          >
            <div className="grid grid-cols-2 gap-4 text-sm">
              <div>
                <span className="text-muted-foreground">Industry:</span>{' '}
                <span className="font-medium">
                  {profile.industry?.name || 'Not set'}
                </span>
              </div>
              <div>
                <span className="text-muted-foreground">Niche:</span>{' '}
                <span className="font-medium">{profile.niche || 'Not set'}</span>
              </div>
              <div>
                <span className="text-muted-foreground">Business Model:</span>{' '}
                <span className="font-medium">
                  {profile.businessModel || 'Not set'}
                </span>
              </div>
              <div>
                <span className="text-muted-foreground">Stage:</span>{' '}
                <span className="font-medium">
                  {profile.companyStage || 'Not set'}
                </span>
              </div>
            </div>
          </ProfileSection>
        </motion.div>

        {/* Value Proposition Section */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.2 }}
        >
          <ProfileSection
            icon={Target}
            title="Value Proposition"
            onEdit={() => setEditSection('value')}
          >
            {profile.valueProposition && (
              <p className="text-sm mb-3 italic">
                &ldquo;{profile.valueProposition}&rdquo;
              </p>
            )}
            {profile.uniqueSellingPoints && profile.uniqueSellingPoints.length > 0 && (
              <div>
                <span className="text-xs text-muted-foreground uppercase tracking-wider">
                  Key Differentiators:
                </span>
                <ul className="mt-2 space-y-1">
                  {profile.uniqueSellingPoints.map((usp, i) => (
                    <li key={i} className="text-sm flex items-start gap-2">
                      <Check className="w-4 h-4 text-primary shrink-0 mt-0.5" />
                      {usp}
                    </li>
                  ))}
                </ul>
              </div>
            )}
          </ProfileSection>
        </motion.div>

        {/* Brand Voice Section */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.3 }}
        >
          <ProfileSection
            icon={MessageSquare}
            title="Brand Voice"
            onEdit={() => setEditSection('brand')}
          >
            <div className="space-y-2 text-sm">
              {profile.brandVoice?.tone && (
                <div>
                  <span className="text-muted-foreground">Tone:</span>{' '}
                  <span className="font-medium">{profile.brandVoice.tone}</span>
                </div>
              )}
              {profile.brandVoice?.personality && (
                <div>
                  <span className="text-muted-foreground">Personality:</span>{' '}
                  <span className="font-medium">{profile.brandVoice.personality}</span>
                </div>
              )}
              {profile.brandVoice?.adjectives && profile.brandVoice.adjectives.length > 0 && (
                <div className="flex flex-wrap gap-1 mt-2">
                  {profile.brandVoice.adjectives.map((adj, i) => (
                    <Badge key={i} variant="secondary">
                      {adj}
                    </Badge>
                  ))}
                </div>
              )}
            </div>
          </ProfileSection>
        </motion.div>

        {/* AI Confidence */}
        {profile.aiConfidenceScore && (
          <motion.div
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            transition={{ delay: 0.4 }}
            className="flex items-center justify-between text-sm text-muted-foreground"
          >
            <span>AI Confidence: {Math.round(profile.aiConfidenceScore * 100)}%</span>
            <Button
              variant="outline"
              size="sm"
              onClick={handleRegenerate}
              disabled={isStarting || isGenerating}
            >
              <RefreshCw
                className={cn('w-4 h-4 mr-2', isStarting && 'animate-spin')}
              />
              Regenerate Profile
            </Button>
          </motion.div>
        )}
      </div>

      {/* Edit Dialogs */}
      <EditClassificationDialog
        open={editSection === 'classification'}
        onClose={() => setEditSection(null)}
        form={classificationForm}
        setForm={setClassificationForm}
        industries={industries}
        onSave={handleSaveClassification}
        isSaving={isUpdating}
      />

      <EditValueDialog
        open={editSection === 'value'}
        onClose={() => setEditSection(null)}
        form={valueForm}
        setValueProposition={(v) =>
          setValueForm((prev) => ({ ...prev, valueProposition: v }))
        }
        setUniqueSellingPoints={(v) =>
          setValueForm((prev) => ({ ...prev, uniqueSellingPoints: v }))
        }
        onSave={handleSaveValue}
        isSaving={isUpdating}
      />

      <EditBrandDialog
        open={editSection === 'brand'}
        onClose={() => setEditSection(null)}
        form={brandForm}
        setForm={setBrandForm}
        onSave={handleSaveBrand}
        isSaving={isUpdating}
      />
    </div>
  );
}

// Profile Section Component
interface ProfileSectionProps {
  icon: React.ElementType;
  title: string;
  onEdit: () => void;
  children: React.ReactNode;
}

function ProfileSection({ icon: Icon, title, onEdit, children }: ProfileSectionProps) {
  return (
    <Card className="p-6">
      <div className="flex items-start justify-between mb-4">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-lg bg-primary/10 flex items-center justify-center">
            <Icon className="w-5 h-5 text-primary" />
          </div>
          <h3 className="font-semibold">{title}</h3>
        </div>
        <Button variant="ghost" size="sm" onClick={onEdit}>
          <Edit2 className="w-4 h-4 mr-1" />
          Edit
        </Button>
      </div>
      {children}
    </Card>
  );
}

// Edit Classification Dialog
interface EditClassificationDialogProps {
  open: boolean;
  onClose: () => void;
  form: {
    industryId: string;
    niche: string;
    businessModel: string;
    companyStage: string;
  };
  setForm: React.Dispatch<
    React.SetStateAction<{
      industryId: string;
      niche: string;
      businessModel: string;
      companyStage: string;
    }>
  >;
  industries: Industry[];
  onSave: () => void;
  isSaving: boolean;
}

function EditClassificationDialog({
  open,
  onClose,
  form,
  setForm,
  industries,
  onSave,
  isSaving,
}: EditClassificationDialogProps) {
  return (
    <Dialog open={open} onOpenChange={onClose}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>Edit Business Classification</DialogTitle>
        </DialogHeader>
        <div className="space-y-4 py-4">
          <div>
            <Label>Industry</Label>
            <Select
              value={form.industryId}
              onValueChange={(v) => setForm((prev) => ({ ...prev, industryId: v }))}
            >
              <SelectTrigger>
                <SelectValue placeholder="Select industry" />
              </SelectTrigger>
              <SelectContent>
                {industries.map((ind) => (
                  <SelectItem key={ind.id} value={ind.id}>
                    {ind.name}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>
          <div>
            <Label>Niche</Label>
            <Input
              value={form.niche}
              onChange={(e) => setForm((prev) => ({ ...prev, niche: e.target.value }))}
              placeholder="e.g., Startup Accounting"
            />
          </div>
          <div>
            <Label>Business Model</Label>
            <Select
              value={form.businessModel}
              onValueChange={(v) =>
                setForm((prev) => ({ ...prev, businessModel: v }))
              }
            >
              <SelectTrigger>
                <SelectValue placeholder="Select model" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="B2B">B2B</SelectItem>
                <SelectItem value="B2C">B2C</SelectItem>
                <SelectItem value="B2B2C">B2B2C</SelectItem>
                <SelectItem value="D2C">D2C</SelectItem>
                <SelectItem value="MARKETPLACE">Marketplace</SelectItem>
                <SelectItem value="HYBRID">Hybrid</SelectItem>
              </SelectContent>
            </Select>
          </div>
          <div>
            <Label>Company Stage</Label>
            <Select
              value={form.companyStage}
              onValueChange={(v) =>
                setForm((prev) => ({ ...prev, companyStage: v }))
              }
            >
              <SelectTrigger>
                <SelectValue placeholder="Select stage" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="IDEA">Idea Stage</SelectItem>
                <SelectItem value="STARTUP">Startup</SelectItem>
                <SelectItem value="GROWTH">Growth</SelectItem>
                <SelectItem value="ESTABLISHED">Established</SelectItem>
                <SelectItem value="ENTERPRISE">Enterprise</SelectItem>
              </SelectContent>
            </Select>
          </div>
        </div>
        <DialogFooter>
          <Button variant="outline" onClick={onClose}>
            Cancel
          </Button>
          <Button onClick={onSave} disabled={isSaving}>
            Save
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}

// Edit Value Dialog
interface EditValueDialogProps {
  open: boolean;
  onClose: () => void;
  form: {
    valueProposition: string;
    uniqueSellingPoints: string[];
    keyDifferentiators: string[];
  };
  setValueProposition: (v: string) => void;
  setUniqueSellingPoints: (v: string[]) => void;
  onSave: () => void;
  isSaving: boolean;
}

function EditValueDialog({
  open,
  onClose,
  form,
  setValueProposition,
  setUniqueSellingPoints,
  onSave,
  isSaving,
}: EditValueDialogProps) {
  const [newUsp, setNewUsp] = useState('');

  return (
    <Dialog open={open} onOpenChange={onClose}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>Edit Value Proposition</DialogTitle>
        </DialogHeader>
        <div className="space-y-4 py-4">
          <div>
            <Label>Main Value Proposition</Label>
            <Textarea
              value={form.valueProposition}
              onChange={(e) => setValueProposition(e.target.value)}
              placeholder="What makes your business unique?"
              rows={3}
            />
          </div>
          <div>
            <Label>Key Differentiators</Label>
            <div className="space-y-2 mt-2">
              {form.uniqueSellingPoints.map((usp, i) => (
                <div
                  key={i}
                  className="flex items-center gap-2 p-2 bg-muted rounded-md"
                >
                  <Check className="w-4 h-4 text-primary shrink-0" />
                  <span className="flex-1 text-sm">{usp}</span>
                  <Button
                    variant="ghost"
                    size="sm"
                    onClick={() =>
                      setUniqueSellingPoints(
                        form.uniqueSellingPoints.filter((_, idx) => idx !== i)
                      )
                    }
                  >
                    <X className="w-4 h-4" />
                  </Button>
                </div>
              ))}
              <div className="flex gap-2">
                <Input
                  value={newUsp}
                  onChange={(e) => setNewUsp(e.target.value)}
                  placeholder="Add a differentiator"
                  onKeyDown={(e) => {
                    if (e.key === 'Enter' && newUsp.trim()) {
                      setUniqueSellingPoints([...form.uniqueSellingPoints, newUsp.trim()]);
                      setNewUsp('');
                    }
                  }}
                />
                <Button
                  variant="outline"
                  onClick={() => {
                    if (newUsp.trim()) {
                      setUniqueSellingPoints([...form.uniqueSellingPoints, newUsp.trim()]);
                      setNewUsp('');
                    }
                  }}
                >
                  Add
                </Button>
              </div>
            </div>
          </div>
        </div>
        <DialogFooter>
          <Button variant="outline" onClick={onClose}>
            Cancel
          </Button>
          <Button onClick={onSave} disabled={isSaving}>
            Save
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}

// Edit Brand Dialog
interface EditBrandDialogProps {
  open: boolean;
  onClose: () => void;
  form: {
    tone: string;
    personality: string;
    adjectives: string[];
    avoidWords: string[];
  };
  setForm: React.Dispatch<
    React.SetStateAction<{
      tone: string;
      personality: string;
      adjectives: string[];
      avoidWords: string[];
    }>
  >;
  onSave: () => void;
  isSaving: boolean;
}

function EditBrandDialog({
  open,
  onClose,
  form,
  setForm,
  onSave,
  isSaving,
}: EditBrandDialogProps) {
  const [newAdj, setNewAdj] = useState('');

  return (
    <Dialog open={open} onOpenChange={onClose}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>Edit Brand Voice</DialogTitle>
        </DialogHeader>
        <div className="space-y-4 py-4">
          <div>
            <Label>Tone</Label>
            <Input
              value={form.tone}
              onChange={(e) => setForm((prev) => ({ ...prev, tone: e.target.value }))}
              placeholder="e.g., Professional but approachable"
            />
          </div>
          <div>
            <Label>Personality</Label>
            <Input
              value={form.personality}
              onChange={(e) =>
                setForm((prev) => ({ ...prev, personality: e.target.value }))
              }
              placeholder="e.g., Knowledgeable, Friendly"
            />
          </div>
          <div>
            <Label>Brand Adjectives</Label>
            <div className="flex flex-wrap gap-1 mt-2 mb-2">
              {form.adjectives.map((adj, i) => (
                <Badge
                  key={i}
                  variant="secondary"
                  className="cursor-pointer"
                  onClick={() =>
                    setForm((prev) => ({
                      ...prev,
                      adjectives: prev.adjectives.filter((_, idx) => idx !== i),
                    }))
                  }
                >
                  {adj}
                  <X className="w-3 h-3 ml-1" />
                </Badge>
              ))}
            </div>
            <div className="flex gap-2">
              <Input
                value={newAdj}
                onChange={(e) => setNewAdj(e.target.value)}
                placeholder="Add adjective"
                onKeyDown={(e) => {
                  if (e.key === 'Enter' && newAdj.trim()) {
                    setForm((prev) => ({
                      ...prev,
                      adjectives: [...prev.adjectives, newAdj.trim()],
                    }));
                    setNewAdj('');
                  }
                }}
              />
              <Button
                variant="outline"
                onClick={() => {
                  if (newAdj.trim()) {
                    setForm((prev) => ({
                      ...prev,
                      adjectives: [...prev.adjectives, newAdj.trim()],
                    }));
                    setNewAdj('');
                  }
                }}
              >
                Add
              </Button>
            </div>
          </div>
        </div>
        <DialogFooter>
          <Button variant="outline" onClick={onClose}>
            Cancel
          </Button>
          <Button onClick={onSave} disabled={isSaving}>
            Save
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
