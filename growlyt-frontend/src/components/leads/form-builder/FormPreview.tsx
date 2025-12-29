'use client';

import { motion, AnimatePresence } from 'framer-motion';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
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
import { cn } from '@/lib/utils';
import type { FormField, FormType, FormDisplayType, CaptureForm } from '@/types/lead';

interface FormPreviewProps {
  fields: FormField[];
  formType: FormType;
  displayType?: FormDisplayType;
  settings: CaptureForm['settings'];
  styling?: Record<string, unknown>;
}

export function FormPreview({ fields, formType, displayType = 'INLINE', settings, styling }: FormPreviewProps) {
  const renderField = (field: FormField) => {
    const baseInputClasses = 'w-full';

    switch (field.type) {
      case 'text':
      case 'email':
      case 'phone':
      case 'number':
      case 'date':
      case 'url':
        return (
          <Input
            type={field.type}
            placeholder={field.placeholder}
            defaultValue={field.defaultValue}
            className={baseInputClasses}
            required={field.required}
            disabled
          />
        );

      case 'textarea':
        return (
          <textarea
            placeholder={field.placeholder}
            defaultValue={field.defaultValue}
            className={cn(
              baseInputClasses,
              'h-24 px-3 py-2 text-sm border rounded-md bg-background resize-none'
            )}
            required={field.required}
            disabled
          />
        );

      case 'select':
        return (
          <Select disabled>
            <SelectTrigger className={baseInputClasses}>
              <SelectValue placeholder={field.placeholder || 'Select an option'} />
            </SelectTrigger>
            <SelectContent>
              {field.options?.map((option) => (
                <SelectItem key={option} value={option}>
                  {option}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
        );

      case 'radio':
        return (
          <div className="space-y-2">
            {field.options?.map((option) => (
              <div key={option} className="flex items-center gap-2">
                <input
                  type="radio"
                  name={field.name}
                  value={option}
                  className="h-4 w-4"
                  disabled
                />
                <Label className="font-normal">{option}</Label>
              </div>
            ))}
          </div>
        );

      case 'checkbox':
        return (
          <div className="flex items-start gap-2">
            <Checkbox id={`preview-${field.id}`} disabled />
            <Label htmlFor={`preview-${field.id}`} className="font-normal text-sm">
              {field.label}
            </Label>
          </div>
        );

      case 'hidden':
        return null;

      default:
        return null;
    }
  };

  const formContent = (
    <div className="space-y-4">
      {fields.length === 0 ? (
        <div className="text-center py-12 text-muted-foreground">
          <p>Add fields to see the preview</p>
        </div>
      ) : (
        <>
          <AnimatePresence mode="popLayout">
            {fields.map((field) => (
              field.type !== 'hidden' && (
                <motion.div
                  key={field.id}
                  initial={{ opacity: 0, y: -10 }}
                  animate={{ opacity: 1, y: 0 }}
                  exit={{ opacity: 0, y: 10 }}
                  layout
                  className="space-y-2"
                >
                  {field.type !== 'checkbox' && (
                    <Label>
                      {field.label}
                      {field.required && <span className="text-destructive ml-1">*</span>}
                    </Label>
                  )}
                  {renderField(field)}
                </motion.div>
              )
            ))}
          </AnimatePresence>

          <Button type="submit" className="w-full mt-4">
            {settings.submitButtonText || 'Submit'}
          </Button>
        </>
      )}
    </div>
  );

  // Render based on display type
  switch (displayType) {
    case 'POPUP':
      return (
        <div className="relative">
          <div className="absolute inset-0 bg-black/50 rounded-lg" />
          <div className="relative p-4">
            <Card className="max-w-md mx-auto">
              <CardHeader>
                <CardTitle className="text-center">Get in Touch</CardTitle>
              </CardHeader>
              <CardContent>{formContent}</CardContent>
            </Card>
          </div>
        </div>
      );

    case 'SLIDE_IN':
      return (
        <div className="relative min-h-[400px] bg-muted/30 rounded-lg overflow-hidden">
          <motion.div
            initial={{ x: '100%' }}
            animate={{ x: 0 }}
            className="absolute right-0 top-0 bottom-0 w-80 bg-background border-l shadow-lg p-4"
          >
            <h3 className="font-semibold mb-4">Contact Us</h3>
            {formContent}
          </motion.div>
        </div>
      );

    case 'FULL_PAGE':
      return (
        <div className="min-h-[500px] bg-gradient-to-br from-primary/10 to-primary/5 rounded-lg p-8 flex items-center justify-center">
          <Card className="w-full max-w-lg">
            <CardHeader>
              <CardTitle>Complete Your Information</CardTitle>
            </CardHeader>
            <CardContent>{formContent}</CardContent>
          </Card>
        </div>
      );

    case 'EMBEDDED':
      return (
        <div className="border-2 border-dashed border-muted-foreground/20 rounded-lg p-4">
          <p className="text-xs text-muted-foreground mb-4 text-center">
            Embedded in your page
          </p>
          {formContent}
        </div>
      );

    case 'INLINE':
    default:
      return (
        <Card>
          <CardContent className="pt-6">{formContent}</CardContent>
        </Card>
      );
  }
}
