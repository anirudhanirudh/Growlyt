'use client';

import { useSortable } from '@dnd-kit/sortable';
import { CSS } from '@dnd-kit/utilities';
import { motion } from 'framer-motion';
import { Card } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Checkbox } from '@/components/ui/checkbox';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Collapsible,
  CollapsibleContent,
  CollapsibleTrigger,
} from '@/components/ui/collapsible';
import {
  GripVertical,
  Trash2,
  ChevronDown,
  Type,
  Mail,
  Phone,
  Hash,
  Calendar,
  Link,
  AlignLeft,
  CheckSquare,
  ListChecks,
  CircleDot,
  Eye,
  EyeOff,
} from 'lucide-react';
import { cn } from '@/lib/utils';
import type { FormField } from '@/types/lead';
import { useState } from 'react';

const fieldTypeIcons: Record<FormField['type'], typeof Type> = {
  text: Type,
  email: Mail,
  phone: Phone,
  number: Hash,
  date: Calendar,
  url: Link,
  textarea: AlignLeft,
  checkbox: CheckSquare,
  select: ListChecks,
  radio: CircleDot,
  hidden: EyeOff,
};

const fieldTypeLabels: Record<FormField['type'], string> = {
  text: 'Text',
  email: 'Email',
  phone: 'Phone',
  number: 'Number',
  date: 'Date',
  url: 'URL',
  textarea: 'Textarea',
  checkbox: 'Checkbox',
  select: 'Select',
  radio: 'Radio',
  hidden: 'Hidden',
};

interface FormFieldItemProps {
  field: FormField;
  onUpdate: (field: FormField) => void;
  onRemove: (id: string) => void;
  isExpanded: boolean;
  onToggleExpand: () => void;
}

export function FormFieldItem({
  field,
  onUpdate,
  onRemove,
  isExpanded,
  onToggleExpand,
}: FormFieldItemProps) {
  const {
    attributes,
    listeners,
    setNodeRef,
    transform,
    transition,
    isDragging,
  } = useSortable({ id: field.id });

  const style = {
    transform: CSS.Transform.toString(transform),
    transition,
  };

  const Icon = fieldTypeIcons[field.type];

  const handleOptionsChange = (value: string) => {
    const options = value.split('\n').filter((opt) => opt.trim());
    onUpdate({ ...field, options });
  };

  return (
    <div
      ref={setNodeRef}
      style={style}
      className={cn(
        'transition-opacity',
        isDragging && 'opacity-50'
      )}
    >
      <Collapsible open={isExpanded} onOpenChange={onToggleExpand}>
        <Card className={cn(
          'border-2 transition-all',
          isDragging && 'border-primary shadow-lg',
          isExpanded && 'ring-2 ring-primary/20'
        )}>
          <div className="p-3">
            <div className="flex items-center gap-3">
              {/* Drag Handle */}
              <button
                {...attributes}
                {...listeners}
                className="cursor-grab p-1 hover:bg-muted rounded touch-none"
              >
                <GripVertical className="h-4 w-4 text-muted-foreground" />
              </button>

              {/* Field Type Icon */}
              <div className={cn(
                'h-8 w-8 rounded flex items-center justify-center',
                'bg-primary/10 text-primary'
              )}>
                <Icon className="h-4 w-4" />
              </div>

              {/* Field Info */}
              <div className="flex-1 min-w-0">
                <p className="font-medium text-sm truncate">{field.label || 'Untitled Field'}</p>
                <p className="text-xs text-muted-foreground">
                  {fieldTypeLabels[field.type]}
                  {field.required && ' - Required'}
                </p>
              </div>

              {/* Actions */}
              <CollapsibleTrigger asChild>
                <Button variant="ghost" size="icon-sm">
                  <ChevronDown className={cn(
                    'h-4 w-4 transition-transform',
                    isExpanded && 'rotate-180'
                  )} />
                </Button>
              </CollapsibleTrigger>
              <Button
                variant="ghost"
                size="icon-sm"
                onClick={() => onRemove(field.id)}
                className="text-muted-foreground hover:text-destructive"
              >
                <Trash2 className="h-4 w-4" />
              </Button>
            </div>
          </div>

          <CollapsibleContent>
            <motion.div
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              exit={{ opacity: 0 }}
              className="border-t px-4 py-4 space-y-4"
            >
              {/* Basic Settings */}
              <div className="grid grid-cols-2 gap-4">
                <div className="space-y-2">
                  <Label htmlFor={`${field.id}-label`}>Label</Label>
                  <Input
                    id={`${field.id}-label`}
                    value={field.label}
                    onChange={(e) => onUpdate({ ...field, label: e.target.value })}
                    placeholder="Enter label"
                  />
                </div>
                <div className="space-y-2">
                  <Label htmlFor={`${field.id}-name`}>Field Name</Label>
                  <Input
                    id={`${field.id}-name`}
                    value={field.name}
                    onChange={(e) => onUpdate({ ...field, name: e.target.value })}
                    placeholder="field_name"
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-4">
                <div className="space-y-2">
                  <Label htmlFor={`${field.id}-placeholder`}>Placeholder</Label>
                  <Input
                    id={`${field.id}-placeholder`}
                    value={field.placeholder || ''}
                    onChange={(e) => onUpdate({ ...field, placeholder: e.target.value })}
                    placeholder="Enter placeholder text"
                  />
                </div>
                <div className="space-y-2">
                  <Label htmlFor={`${field.id}-default`}>Default Value</Label>
                  <Input
                    id={`${field.id}-default`}
                    value={field.defaultValue || ''}
                    onChange={(e) => onUpdate({ ...field, defaultValue: e.target.value })}
                    placeholder="Default value"
                  />
                </div>
              </div>

              {/* Options for select/radio */}
              {(field.type === 'select' || field.type === 'radio') && (
                <div className="space-y-2">
                  <Label htmlFor={`${field.id}-options`}>Options (one per line)</Label>
                  <textarea
                    id={`${field.id}-options`}
                    value={field.options?.join('\n') || ''}
                    onChange={(e) => handleOptionsChange(e.target.value)}
                    className="w-full h-24 px-3 py-2 text-sm border rounded-md bg-background resize-none"
                    placeholder="Option 1&#10;Option 2&#10;Option 3"
                  />
                </div>
              )}

              {/* Validation Settings */}
              <div className="space-y-3">
                <Label className="text-sm font-medium">Validation</Label>
                <div className="flex flex-wrap gap-4">
                  <div className="flex items-center gap-2">
                    <Checkbox
                      id={`${field.id}-required`}
                      checked={field.required}
                      onCheckedChange={(checked) =>
                        onUpdate({ ...field, required: checked as boolean })
                      }
                    />
                    <Label htmlFor={`${field.id}-required`} className="text-sm font-normal">
                      Required
                    </Label>
                  </div>
                </div>

                {(field.type === 'text' || field.type === 'textarea') && (
                  <div className="grid grid-cols-2 gap-4">
                    <div className="space-y-2">
                      <Label htmlFor={`${field.id}-minLength`}>Min Length</Label>
                      <Input
                        id={`${field.id}-minLength`}
                        type="number"
                        value={field.validation?.minLength || ''}
                        onChange={(e) =>
                          onUpdate({
                            ...field,
                            validation: {
                              ...field.validation,
                              minLength: e.target.value ? parseInt(e.target.value) : undefined,
                            },
                          })
                        }
                        placeholder="0"
                      />
                    </div>
                    <div className="space-y-2">
                      <Label htmlFor={`${field.id}-maxLength`}>Max Length</Label>
                      <Input
                        id={`${field.id}-maxLength`}
                        type="number"
                        value={field.validation?.maxLength || ''}
                        onChange={(e) =>
                          onUpdate({
                            ...field,
                            validation: {
                              ...field.validation,
                              maxLength: e.target.value ? parseInt(e.target.value) : undefined,
                            },
                          })
                        }
                        placeholder="Unlimited"
                      />
                    </div>
                  </div>
                )}

                {field.type === 'number' && (
                  <div className="grid grid-cols-2 gap-4">
                    <div className="space-y-2">
                      <Label htmlFor={`${field.id}-min`}>Min Value</Label>
                      <Input
                        id={`${field.id}-min`}
                        type="number"
                        value={field.validation?.min ?? ''}
                        onChange={(e) =>
                          onUpdate({
                            ...field,
                            validation: {
                              ...field.validation,
                              min: e.target.value ? parseInt(e.target.value) : undefined,
                            },
                          })
                        }
                        placeholder="No minimum"
                      />
                    </div>
                    <div className="space-y-2">
                      <Label htmlFor={`${field.id}-max`}>Max Value</Label>
                      <Input
                        id={`${field.id}-max`}
                        type="number"
                        value={field.validation?.max ?? ''}
                        onChange={(e) =>
                          onUpdate({
                            ...field,
                            validation: {
                              ...field.validation,
                              max: e.target.value ? parseInt(e.target.value) : undefined,
                            },
                          })
                        }
                        placeholder="No maximum"
                      />
                    </div>
                  </div>
                )}

                {(field.type === 'text' || field.type === 'email' || field.type === 'phone') && (
                  <div className="space-y-2">
                    <Label htmlFor={`${field.id}-pattern`}>Regex Pattern (optional)</Label>
                    <Input
                      id={`${field.id}-pattern`}
                      value={field.validation?.pattern || ''}
                      onChange={(e) =>
                        onUpdate({
                          ...field,
                          validation: {
                            ...field.validation,
                            pattern: e.target.value || undefined,
                          },
                        })
                      }
                      placeholder="^[a-zA-Z]+$"
                    />
                  </div>
                )}
              </div>
            </motion.div>
          </CollapsibleContent>
        </Card>
      </Collapsible>
    </div>
  );
}
