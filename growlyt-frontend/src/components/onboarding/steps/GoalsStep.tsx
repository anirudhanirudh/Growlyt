'use client';

import { useState, useEffect } from 'react';
import { motion } from 'framer-motion';
import {
  Target,
  TrendingUp,
  Users,
  DollarSign,
  Megaphone,
  Search,
  FileText,
  BarChart3,
  Check,
} from 'lucide-react';
import { Card } from '@/components/ui/card';
import { Checkbox } from '@/components/ui/checkbox';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { useBusinessProfile } from '@/hooks/onboarding/useOnboarding';
import type { BusinessProfile } from '@/types/onboarding';
import { cn } from '@/lib/utils';

interface GoalsStepProps {
  profile: BusinessProfile | null | undefined;
  onValidChange: (valid: boolean) => void;
}

const goalOptions = [
  {
    id: 'traffic',
    icon: TrendingUp,
    label: 'Increase website traffic',
    description: 'Drive more organic visitors through SEO and content',
  },
  {
    id: 'leads',
    icon: Users,
    label: 'Generate more leads',
    description: 'Capture and nurture potential customers',
  },
  {
    id: 'revenue',
    icon: DollarSign,
    label: 'Grow revenue',
    description: 'Increase sales and customer value',
  },
  {
    id: 'awareness',
    icon: Megaphone,
    label: 'Build brand awareness',
    description: 'Get your name out there and build trust',
  },
  {
    id: 'seo',
    icon: Search,
    label: 'Improve SEO rankings',
    description: 'Rank higher for important keywords',
  },
  {
    id: 'content',
    icon: FileText,
    label: 'Create consistent content',
    description: 'Publish regular, high-quality content',
  },
];

export function GoalsStep({ profile, onValidChange }: GoalsStepProps) {
  const [selectedGoals, setSelectedGoals] = useState<string[]>([]);
  const [customGoal, setCustomGoal] = useState('');
  const { updateProfile, isUpdating } = useBusinessProfile();

  // Validate - need at least one goal
  useEffect(() => {
    onValidChange(selectedGoals.length > 0 && !isUpdating);
  }, [selectedGoals.length, isUpdating, onValidChange]);

  // Toggle goal selection
  const toggleGoal = (goalId: string) => {
    setSelectedGoals((prev) =>
      prev.includes(goalId)
        ? prev.filter((id) => id !== goalId)
        : [...prev, goalId]
    );
  };

  return (
    <div className="max-w-2xl mx-auto">
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
      >
        <h1 className="text-2xl md:text-3xl font-bold mb-2">
          What are your marketing goals?
        </h1>
        <p className="text-muted-foreground mb-8">
          Select all that apply - this helps us prioritize recommendations for you.
        </p>
      </motion.div>

      {/* Goal Grid */}
      <div className="grid sm:grid-cols-2 gap-4 mb-8">
        {goalOptions.map((goal, index) => {
          const isSelected = selectedGoals.includes(goal.id);
          return (
            <motion.div
              key={goal.id}
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: index * 0.05 }}
            >
              <Card
                className={cn(
                  'p-4 cursor-pointer transition-all hover:shadow-md',
                  isSelected && 'ring-2 ring-primary bg-primary/5'
                )}
                onClick={() => toggleGoal(goal.id)}
              >
                <div className="flex items-start gap-3">
                  <div
                    className={cn(
                      'w-10 h-10 rounded-lg flex items-center justify-center shrink-0 transition-colors',
                      isSelected ? 'bg-primary text-primary-foreground' : 'bg-muted'
                    )}
                  >
                    <goal.icon className="w-5 h-5" />
                  </div>
                  <div className="flex-1 min-w-0">
                    <div className="flex items-center gap-2">
                      <h3 className="font-medium text-sm">{goal.label}</h3>
                      {isSelected && (
                        <motion.div
                          initial={{ scale: 0 }}
                          animate={{ scale: 1 }}
                          transition={{ type: 'spring', stiffness: 300 }}
                        >
                          <Check className="w-4 h-4 text-primary" />
                        </motion.div>
                      )}
                    </div>
                    <p className="text-xs text-muted-foreground mt-0.5">
                      {goal.description}
                    </p>
                  </div>
                </div>
              </Card>
            </motion.div>
          );
        })}
      </div>

      {/* Custom Goal */}
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.3 }}
      >
        <Card className="p-6">
          <div className="flex items-start gap-3 mb-4">
            <div className="w-10 h-10 rounded-lg bg-muted flex items-center justify-center shrink-0">
              <Target className="w-5 h-5" />
            </div>
            <div>
              <h3 className="font-medium">Other goals</h3>
              <p className="text-xs text-muted-foreground mt-0.5">
                Anything else you want to achieve?
              </p>
            </div>
          </div>
          <Textarea
            value={customGoal}
            onChange={(e) => setCustomGoal(e.target.value)}
            placeholder="e.g., Launch in a new market, establish thought leadership, reduce marketing costs..."
            rows={3}
          />
        </Card>
      </motion.div>

      {/* Selected Summary */}
      {selectedGoals.length > 0 && (
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ delay: 0.4 }}
          className="mt-6 p-4 bg-primary/5 rounded-lg"
        >
          <p className="text-sm">
            <span className="font-medium">{selectedGoals.length} goal{selectedGoals.length > 1 ? 's' : ''} selected.</span>{' '}
            We&apos;ll customize your Growlyt experience to focus on:{' '}
            <span className="text-primary">
              {selectedGoals
                .map((id) => goalOptions.find((g) => g.id === id)?.label.toLowerCase())
                .join(', ')}
            </span>
          </p>
        </motion.div>
      )}
    </div>
  );
}
