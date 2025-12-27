'use client';

import { motion } from 'framer-motion';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import {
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
  EyeOff,
  Plus,
} from 'lucide-react';
import { cn } from '@/lib/utils';
import type { FormField } from '@/types/lead';

interface FieldType {
  type: FormField['type'];
  label: string;
  icon: typeof Type;
  description: string;
}

const fieldTypes: FieldType[] = [
  { type: 'text', label: 'Text', icon: Type, description: 'Single line text input' },
  { type: 'email', label: 'Email', icon: Mail, description: 'Email address field' },
  { type: 'phone', label: 'Phone', icon: Phone, description: 'Phone number input' },
  { type: 'number', label: 'Number', icon: Hash, description: 'Numeric input' },
  { type: 'date', label: 'Date', icon: Calendar, description: 'Date picker' },
  { type: 'url', label: 'URL', icon: Link, description: 'Website URL input' },
  { type: 'textarea', label: 'Textarea', icon: AlignLeft, description: 'Multi-line text area' },
  { type: 'select', label: 'Dropdown', icon: ListChecks, description: 'Single select dropdown' },
  { type: 'radio', label: 'Radio', icon: CircleDot, description: 'Radio button group' },
  { type: 'checkbox', label: 'Checkbox', icon: CheckSquare, description: 'Single checkbox' },
  { type: 'hidden', label: 'Hidden', icon: EyeOff, description: 'Hidden field' },
];

interface FieldPaletteProps {
  onAddField: (type: FormField['type']) => void;
}

export function FieldPalette({ onAddField }: FieldPaletteProps) {
  return (
    <Card className="sticky top-4">
      <CardHeader className="pb-3">
        <CardTitle className="text-base">Field Types</CardTitle>
      </CardHeader>
      <CardContent className="grid grid-cols-2 gap-2">
        {fieldTypes.map((field) => (
          <motion.div
            key={field.type}
            whileHover={{ scale: 1.02 }}
            whileTap={{ scale: 0.98 }}
          >
            <Button
              variant="outline"
              className="w-full h-auto flex flex-col items-center justify-center p-3 gap-1.5"
              onClick={() => onAddField(field.type)}
            >
              <field.icon className="h-5 w-5 text-muted-foreground" />
              <span className="text-xs font-medium">{field.label}</span>
            </Button>
          </motion.div>
        ))}
      </CardContent>
    </Card>
  );
}

// Preset field templates for quick addition
export const presetFields: { name: string; fields: Partial<FormField>[] }[] = [
  {
    name: 'Contact Info',
    fields: [
      { type: 'text', name: 'firstName', label: 'First Name', required: true },
      { type: 'text', name: 'lastName', label: 'Last Name', required: true },
      { type: 'email', name: 'email', label: 'Email Address', required: true },
      { type: 'phone', name: 'phone', label: 'Phone Number', required: false },
    ],
  },
  {
    name: 'Company Info',
    fields: [
      { type: 'text', name: 'company', label: 'Company Name', required: true },
      { type: 'text', name: 'jobTitle', label: 'Job Title', required: false },
      { type: 'url', name: 'website', label: 'Company Website', required: false },
      { type: 'select', name: 'companySize', label: 'Company Size', options: ['1-10', '11-50', '51-200', '201-500', '500+'], required: false },
    ],
  },
  {
    name: 'Newsletter Signup',
    fields: [
      { type: 'email', name: 'email', label: 'Email Address', required: true },
      { type: 'text', name: 'firstName', label: 'First Name', required: false },
      { type: 'checkbox', name: 'marketingConsent', label: 'I agree to receive marketing emails', required: true },
    ],
  },
];

interface FieldPresetsProps {
  onAddPreset: (fields: Partial<FormField>[]) => void;
}

export function FieldPresets({ onAddPreset }: FieldPresetsProps) {
  return (
    <Card className="mt-4">
      <CardHeader className="pb-3">
        <CardTitle className="text-base">Quick Presets</CardTitle>
      </CardHeader>
      <CardContent className="space-y-2">
        {presetFields.map((preset) => (
          <Button
            key={preset.name}
            variant="ghost"
            className="w-full justify-start"
            onClick={() => onAddPreset(preset.fields)}
          >
            <Plus className="h-4 w-4 mr-2" />
            {preset.name}
          </Button>
        ))}
      </CardContent>
    </Card>
  );
}
