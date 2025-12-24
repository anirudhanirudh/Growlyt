'use client';

import { useState, useEffect } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  ChevronDown,
  ChevronUp,
  Edit2,
  Trash2,
  Plus,
  User,
  Target,
  AlertCircle,
  Sparkles,
  Loader2,
  X,
} from 'lucide-react';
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
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '@/components/ui/alert-dialog';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { usePersonas } from '@/hooks/onboarding/useOnboarding';
import type { TargetPersona, TargetPersonaRequest } from '@/types/onboarding';
import { cn } from '@/lib/utils';

interface PersonasStepProps {
  onValidChange: (valid: boolean) => void;
}

export function PersonasStep({ onValidChange }: PersonasStepProps) {
  const {
    personas,
    isLoading,
    createPersona,
    isCreating,
    updatePersona,
    isUpdating,
    deletePersona,
    isDeleting,
    generatePersonas,
    isGenerating,
  } = usePersonas();

  const [expandedId, setExpandedId] = useState<string | null>(null);
  const [editingPersona, setEditingPersona] = useState<TargetPersona | null>(null);
  const [isCreatingNew, setIsCreatingNew] = useState(false);
  const [deleteConfirmId, setDeleteConfirmId] = useState<string | null>(null);

  // Validate step - need at least one persona
  useEffect(() => {
    onValidChange(personas.length > 0 && !isLoading && !isCreating && !isUpdating);
  }, [personas.length, isLoading, isCreating, isUpdating, onValidChange]);

  // Toggle expand/collapse
  const toggleExpand = (id: string) => {
    setExpandedId(expandedId === id ? null : id);
  };

  // Handle create
  const handleCreate = (data: TargetPersonaRequest) => {
    createPersona(data);
    setIsCreatingNew(false);
  };

  // Handle update
  const handleUpdate = (data: TargetPersonaRequest) => {
    if (editingPersona) {
      updatePersona(editingPersona.id, data);
      setEditingPersona(null);
    }
  };

  // Handle delete
  const handleDelete = () => {
    if (deleteConfirmId) {
      deletePersona(deleteConfirmId);
      setDeleteConfirmId(null);
    }
  };

  // Handle generate
  const handleGenerate = () => {
    generatePersonas({ count: 3, includeB2B: true, includeB2C: true });
  };

  if (isLoading) {
    return (
      <div className="max-w-2xl mx-auto">
        <div className="text-center py-12">
          <Loader2 className="w-8 h-8 animate-spin text-primary mx-auto mb-4" />
          <p className="text-muted-foreground">Loading personas...</p>
        </div>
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
          Your Target Audience
        </h1>
        <p className="text-muted-foreground mb-8">
          {personas.length > 0
            ? `We've identified ${personas.length} key customer persona${personas.length > 1 ? 's' : ''}. Review and adjust as needed.`
            : 'Define your ideal customers to help us create targeted content.'}
        </p>
      </motion.div>

      {/* Empty state */}
      {personas.length === 0 && (
        <motion.div
          initial={{ opacity: 0, scale: 0.95 }}
          animate={{ opacity: 1, scale: 1 }}
        >
          <Card className="p-8 text-center">
            <div className="w-16 h-16 bg-muted rounded-full flex items-center justify-center mx-auto mb-4">
              <Target className="w-8 h-8 text-muted-foreground" />
            </div>
            <h3 className="text-lg font-semibold mb-2">No personas yet</h3>
            <p className="text-sm text-muted-foreground mb-6">
              Create your first persona or let AI generate them for you.
            </p>
            <div className="flex flex-col sm:flex-row gap-3 justify-center">
              <Button onClick={() => setIsCreatingNew(true)}>
                <Plus className="w-4 h-4 mr-2" />
                Create Persona
              </Button>
              <Button variant="outline" onClick={handleGenerate} disabled={isGenerating}>
                {isGenerating ? (
                  <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                ) : (
                  <Sparkles className="w-4 h-4 mr-2" />
                )}
                Generate with AI
              </Button>
            </div>
          </Card>
        </motion.div>
      )}

      {/* Persona list */}
      <div className="space-y-4">
        {personas.map((persona, index) => (
          <motion.div
            key={persona.id}
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: index * 0.1 }}
          >
            <PersonaCard
              persona={persona}
              isExpanded={expandedId === persona.id}
              onToggle={() => toggleExpand(persona.id)}
              onEdit={() => setEditingPersona(persona)}
              onDelete={() => setDeleteConfirmId(persona.id)}
            />
          </motion.div>
        ))}
      </div>

      {/* Add persona button */}
      {personas.length > 0 && personas.length < 10 && (
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ delay: 0.3 }}
          className="mt-6"
        >
          <Button
            variant="outline"
            className="w-full"
            onClick={() => setIsCreatingNew(true)}
          >
            <Plus className="w-4 h-4 mr-2" />
            Add Another Persona
          </Button>
        </motion.div>
      )}

      {/* Max personas warning */}
      {personas.length >= 10 && (
        <div className="mt-4 p-3 bg-amber-50 dark:bg-amber-900/20 rounded-lg flex items-center gap-2 text-sm text-amber-700 dark:text-amber-400">
          <AlertCircle className="w-4 h-4" />
          Maximum of 10 personas reached
        </div>
      )}

      {/* Create/Edit Dialog */}
      <PersonaDialog
        open={isCreatingNew || !!editingPersona}
        onClose={() => {
          setIsCreatingNew(false);
          setEditingPersona(null);
        }}
        persona={editingPersona}
        onSave={editingPersona ? handleUpdate : handleCreate}
        isSaving={isCreating || isUpdating}
        existingCount={personas.length}
      />

      {/* Delete Confirmation */}
      <AlertDialog
        open={!!deleteConfirmId}
        onOpenChange={() => setDeleteConfirmId(null)}
      >
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Persona?</AlertDialogTitle>
            <AlertDialogDescription>
              This action cannot be undone. The persona will be permanently removed.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={handleDelete}
              className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
            >
              {isDeleting ? (
                <Loader2 className="w-4 h-4 animate-spin" />
              ) : (
                'Delete'
              )}
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </div>
  );
}

// Persona Card Component
interface PersonaCardProps {
  persona: TargetPersona;
  isExpanded: boolean;
  onToggle: () => void;
  onEdit: () => void;
  onDelete: () => void;
}

function PersonaCard({
  persona,
  isExpanded,
  onToggle,
  onEdit,
  onDelete,
}: PersonaCardProps) {
  const priorityLabel =
    persona.priority === 1 ? 'PRIMARY' : persona.priority === 2 ? 'SECONDARY' : 'TERTIARY';

  return (
    <Card className="overflow-hidden">
      {/* Header */}
      <div
        className="p-4 flex items-center gap-4 cursor-pointer hover:bg-muted/50 transition-colors"
        onClick={onToggle}
      >
        {/* Avatar */}
        <div className="w-12 h-12 rounded-full bg-gradient-to-br from-primary/20 to-primary/5 flex items-center justify-center shrink-0">
          <User className="w-6 h-6 text-primary" />
        </div>

        {/* Info */}
        <div className="flex-1 min-w-0">
          <div className="flex items-center gap-2">
            <h3 className="font-semibold truncate">{persona.name}</h3>
            <Badge
              variant={persona.priority === 1 ? 'default' : 'secondary'}
              className="shrink-0"
            >
              {priorityLabel}
            </Badge>
            {persona.aiGenerated && (
              <Badge variant="outline" className="shrink-0">
                <Sparkles className="w-3 h-3 mr-1" />
                AI
              </Badge>
            )}
          </div>
          <p className="text-sm text-muted-foreground truncate">
            {persona.roleTitle || persona.ageRange || 'No details'}
          </p>
        </div>

        {/* Actions */}
        <div className="flex items-center gap-1">
          <Button
            variant="ghost"
            size="sm"
            onClick={(e) => {
              e.stopPropagation();
              onEdit();
            }}
          >
            <Edit2 className="w-4 h-4" />
          </Button>
          <Button
            variant="ghost"
            size="sm"
            onClick={(e) => {
              e.stopPropagation();
              onDelete();
            }}
          >
            <Trash2 className="w-4 h-4 text-destructive" />
          </Button>
          {isExpanded ? (
            <ChevronUp className="w-5 h-5 text-muted-foreground" />
          ) : (
            <ChevronDown className="w-5 h-5 text-muted-foreground" />
          )}
        </div>
      </div>

      {/* Expanded content */}
      <AnimatePresence>
        {isExpanded && (
          <motion.div
            initial={{ height: 0, opacity: 0 }}
            animate={{ height: 'auto', opacity: 1 }}
            exit={{ height: 0, opacity: 0 }}
            transition={{ duration: 0.2 }}
          >
            <div className="px-4 pb-4 pt-0 border-t">
              <div className="grid md:grid-cols-2 gap-6 pt-4">
                {/* Goals */}
                {persona.goals && persona.goals.length > 0 && (
                  <div>
                    <h4 className="text-xs font-medium text-muted-foreground uppercase tracking-wider mb-2">
                      Goals
                    </h4>
                    <ul className="space-y-1">
                      {persona.goals.map((goal, i) => (
                        <li key={i} className="text-sm flex items-start gap-2">
                          <span className="text-primary">-</span>
                          {goal}
                        </li>
                      ))}
                    </ul>
                  </div>
                )}

                {/* Pain Points */}
                {persona.painPoints && persona.painPoints.length > 0 && (
                  <div>
                    <h4 className="text-xs font-medium text-muted-foreground uppercase tracking-wider mb-2">
                      Pain Points
                    </h4>
                    <ul className="space-y-1">
                      {persona.painPoints.map((pain, i) => (
                        <li key={i} className="text-sm flex items-start gap-2">
                          <span className="text-destructive">-</span>
                          {pain}
                        </li>
                      ))}
                    </ul>
                  </div>
                )}

                {/* Search Terms */}
                {persona.searchTerms && persona.searchTerms.length > 0 && (
                  <div className="md:col-span-2">
                    <h4 className="text-xs font-medium text-muted-foreground uppercase tracking-wider mb-2">
                      What they search for
                    </h4>
                    <div className="flex flex-wrap gap-1">
                      {persona.searchTerms.map((term, i) => (
                        <Badge key={i} variant="outline">
                          {term}
                        </Badge>
                      ))}
                    </div>
                  </div>
                )}
              </div>
            </div>
          </motion.div>
        )}
      </AnimatePresence>
    </Card>
  );
}

// Persona Dialog Component
interface PersonaDialogProps {
  open: boolean;
  onClose: () => void;
  persona: TargetPersona | null;
  onSave: (data: TargetPersonaRequest) => void;
  isSaving: boolean;
  existingCount: number;
}

function PersonaDialog({
  open,
  onClose,
  persona,
  onSave,
  isSaving,
  existingCount,
}: PersonaDialogProps) {
  const [form, setForm] = useState<TargetPersonaRequest>({
    name: '',
    roleTitle: '',
    ageRange: '',
    goals: [],
    painPoints: [],
    searchTerms: [],
    priority: existingCount === 0 ? 1 : 2,
  });

  const [newGoal, setNewGoal] = useState('');
  const [newPainPoint, setNewPainPoint] = useState('');
  const [newSearchTerm, setNewSearchTerm] = useState('');

  // Reset form when persona changes
  useEffect(() => {
    if (persona) {
      setForm({
        name: persona.name,
        roleTitle: persona.roleTitle || '',
        ageRange: persona.ageRange || '',
        goals: persona.goals || [],
        painPoints: persona.painPoints || [],
        searchTerms: persona.searchTerms || [],
        priority: persona.priority,
      });
    } else {
      setForm({
        name: '',
        roleTitle: '',
        ageRange: '',
        goals: [],
        painPoints: [],
        searchTerms: [],
        priority: existingCount === 0 ? 1 : 2,
      });
    }
  }, [persona, existingCount]);

  const handleSubmit = () => {
    onSave(form);
  };

  const addItem = (
    key: 'goals' | 'painPoints' | 'searchTerms',
    value: string,
    setter: (v: string) => void
  ) => {
    if (value.trim()) {
      setForm((prev) => ({
        ...prev,
        [key]: [...(prev[key] || []), value.trim()],
      }));
      setter('');
    }
  };

  const removeItem = (key: 'goals' | 'painPoints' | 'searchTerms', index: number) => {
    setForm((prev) => ({
      ...prev,
      [key]: (prev[key] || []).filter((_, i) => i !== index),
    }));
  };

  return (
    <Dialog open={open} onOpenChange={onClose}>
      <DialogContent className="max-w-lg max-h-[90vh] overflow-y-auto">
        <DialogHeader>
          <DialogTitle>{persona ? 'Edit Persona' : 'Create Persona'}</DialogTitle>
        </DialogHeader>

        <div className="space-y-4 py-4">
          {/* Name */}
          <div className="grid grid-cols-2 gap-4">
            <div>
              <Label>Name *</Label>
              <Input
                value={form.name}
                onChange={(e) => setForm((prev) => ({ ...prev, name: e.target.value }))}
                placeholder="e.g., Startup Sam"
              />
            </div>
            <div>
              <Label>Role/Title</Label>
              <Input
                value={form.roleTitle}
                onChange={(e) => setForm((prev) => ({ ...prev, roleTitle: e.target.value }))}
                placeholder="e.g., Founder/CEO"
              />
            </div>
          </div>

          {/* Demographics */}
          <div className="grid grid-cols-2 gap-4">
            <div>
              <Label>Age Range</Label>
              <Input
                value={form.ageRange}
                onChange={(e) => setForm((prev) => ({ ...prev, ageRange: e.target.value }))}
                placeholder="e.g., 25-40"
              />
            </div>
            <div>
              <Label>Priority</Label>
              <Select
                value={String(form.priority)}
                onValueChange={(v) =>
                  setForm((prev) => ({ ...prev, priority: parseInt(v) }))
                }
              >
                <SelectTrigger>
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="1">Primary</SelectItem>
                  <SelectItem value="2">Secondary</SelectItem>
                  <SelectItem value="3">Tertiary</SelectItem>
                </SelectContent>
              </Select>
            </div>
          </div>

          {/* Goals */}
          <div>
            <Label>Goals (what they want to achieve)</Label>
            <div className="space-y-2 mt-2">
              {form.goals?.map((goal, i) => (
                <div key={i} className="flex items-center gap-2 p-2 bg-muted rounded-md text-sm">
                  <span className="flex-1">{goal}</span>
                  <Button
                    type="button"
                    variant="ghost"
                    size="sm"
                    onClick={() => removeItem('goals', i)}
                  >
                    <X className="w-3 h-3" />
                  </Button>
                </div>
              ))}
              <div className="flex gap-2">
                <Input
                  value={newGoal}
                  onChange={(e) => setNewGoal(e.target.value)}
                  placeholder="Add a goal"
                  onKeyDown={(e) => {
                    if (e.key === 'Enter') {
                      e.preventDefault();
                      addItem('goals', newGoal, setNewGoal);
                    }
                  }}
                />
                <Button
                  type="button"
                  variant="outline"
                  size="sm"
                  onClick={() => addItem('goals', newGoal, setNewGoal)}
                >
                  <Plus className="w-4 h-4" />
                </Button>
              </div>
            </div>
          </div>

          {/* Pain Points */}
          <div>
            <Label>Pain Points (what frustrates them)</Label>
            <div className="space-y-2 mt-2">
              {form.painPoints?.map((pain, i) => (
                <div key={i} className="flex items-center gap-2 p-2 bg-muted rounded-md text-sm">
                  <span className="flex-1">{pain}</span>
                  <Button
                    type="button"
                    variant="ghost"
                    size="sm"
                    onClick={() => removeItem('painPoints', i)}
                  >
                    <X className="w-3 h-3" />
                  </Button>
                </div>
              ))}
              <div className="flex gap-2">
                <Input
                  value={newPainPoint}
                  onChange={(e) => setNewPainPoint(e.target.value)}
                  placeholder="Add a pain point"
                  onKeyDown={(e) => {
                    if (e.key === 'Enter') {
                      e.preventDefault();
                      addItem('painPoints', newPainPoint, setNewPainPoint);
                    }
                  }}
                />
                <Button
                  type="button"
                  variant="outline"
                  size="sm"
                  onClick={() => addItem('painPoints', newPainPoint, setNewPainPoint)}
                >
                  <Plus className="w-4 h-4" />
                </Button>
              </div>
            </div>
          </div>

          {/* Search Terms */}
          <div>
            <Label>What they search for online</Label>
            <div className="flex flex-wrap gap-1 mt-2 mb-2">
              {form.searchTerms?.map((term, i) => (
                <Badge
                  key={i}
                  variant="secondary"
                  className="cursor-pointer"
                  onClick={() => removeItem('searchTerms', i)}
                >
                  {term}
                  <X className="w-3 h-3 ml-1" />
                </Badge>
              ))}
            </div>
            <div className="flex gap-2">
              <Input
                value={newSearchTerm}
                onChange={(e) => setNewSearchTerm(e.target.value)}
                placeholder="Add search term"
                onKeyDown={(e) => {
                  if (e.key === 'Enter') {
                    e.preventDefault();
                    addItem('searchTerms', newSearchTerm, setNewSearchTerm);
                  }
                }}
              />
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={() => addItem('searchTerms', newSearchTerm, setNewSearchTerm)}
              >
                <Plus className="w-4 h-4" />
              </Button>
            </div>
          </div>
        </div>

        <DialogFooter>
          <Button variant="outline" onClick={onClose}>
            Cancel
          </Button>
          <Button onClick={handleSubmit} disabled={!form.name || isSaving}>
            {isSaving ? <Loader2 className="w-4 h-4 animate-spin mr-2" /> : null}
            {persona ? 'Save Changes' : 'Create Persona'}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
