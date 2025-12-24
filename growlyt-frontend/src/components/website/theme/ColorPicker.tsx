'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import { Check, Copy, Pipette } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from '@/components/ui/popover';
import { cn } from '@/lib/utils';
import { toast } from 'sonner';

interface ColorPickerProps {
  label: string;
  value: string;
  onChange: (color: string) => void;
  presets?: string[];
  description?: string;
}

const defaultPresets = [
  '#0ea5e9', // Sky blue
  '#3b82f6', // Blue
  '#6366f1', // Indigo
  '#8b5cf6', // Violet
  '#a855f7', // Purple
  '#d946ef', // Fuchsia
  '#ec4899', // Pink
  '#f43f5e', // Rose
  '#ef4444', // Red
  '#f97316', // Orange
  '#f59e0b', // Amber
  '#eab308', // Yellow
  '#84cc16', // Lime
  '#22c55e', // Green
  '#10b981', // Emerald
  '#14b8a6', // Teal
  '#06b6d4', // Cyan
  '#64748b', // Slate
  '#1e293b', // Dark slate
  '#ffffff', // White
];

export function ColorPicker({
  label,
  value,
  onChange,
  presets = defaultPresets,
  description,
}: ColorPickerProps) {
  const [localValue, setLocalValue] = React.useState(value);
  const [copied, setCopied] = React.useState(false);

  React.useEffect(() => {
    setLocalValue(value);
  }, [value]);

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const newValue = e.target.value;
    setLocalValue(newValue);

    // Validate hex color
    if (/^#([0-9A-Fa-f]{3}){1,2}$/.test(newValue)) {
      onChange(newValue);
    }
  };

  const handlePresetClick = (preset: string) => {
    setLocalValue(preset);
    onChange(preset);
  };

  const handleCopy = async () => {
    await navigator.clipboard.writeText(value);
    setCopied(true);
    toast.success('Color copied to clipboard');
    setTimeout(() => setCopied(false), 2000);
  };

  // Convert hex to RGB for display
  const hexToRgb = (hex: string): string => {
    const result = /^#?([a-f\d]{2})([a-f\d]{2})([a-f\d]{2})$/i.exec(hex);
    if (result) {
      const r = parseInt(result[1], 16);
      const g = parseInt(result[2], 16);
      const b = parseInt(result[3], 16);
      return `rgb(${r}, ${g}, ${b})`;
    }
    return 'rgb(0, 0, 0)';
  };

  return (
    <div className="space-y-2">
      <Label>{label}</Label>
      {description && (
        <p className="text-xs text-muted-foreground">{description}</p>
      )}
      <Popover>
        <PopoverTrigger asChild>
          <Button
            variant="outline"
            className="w-full justify-start text-left font-normal"
          >
            <div
              className="h-5 w-5 rounded border mr-3 flex-shrink-0"
              style={{ backgroundColor: value }}
            />
            <span className="flex-1 font-mono text-sm">{value}</span>
            <Pipette className="h-4 w-4 text-muted-foreground" />
          </Button>
        </PopoverTrigger>
        <PopoverContent className="w-64" align="start">
          <div className="space-y-4">
            {/* Color preview */}
            <div
              className="h-24 rounded-lg border relative overflow-hidden"
              style={{ backgroundColor: value }}
            >
              <div className="absolute inset-0 bg-gradient-to-br from-white/20 to-black/20" />
            </div>

            {/* Hex input */}
            <div className="flex gap-2">
              <div className="relative flex-1">
                <div
                  className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 rounded border"
                  style={{ backgroundColor: value }}
                />
                <Input
                  value={localValue}
                  onChange={handleInputChange}
                  className="pl-9 font-mono text-sm"
                  placeholder="#000000"
                />
              </div>
              <Button
                variant="outline"
                size="icon"
                onClick={handleCopy}
              >
                {copied ? (
                  <Check className="h-4 w-4 text-green-500" />
                ) : (
                  <Copy className="h-4 w-4" />
                )}
              </Button>
            </div>

            {/* RGB display */}
            <p className="text-xs text-muted-foreground text-center">
              {hexToRgb(value)}
            </p>

            {/* Presets */}
            <div className="space-y-2">
              <p className="text-xs font-medium text-muted-foreground">Presets</p>
              <div className="grid grid-cols-10 gap-1">
                {presets.map((preset) => (
                  <motion.button
                    key={preset}
                    type="button"
                    className={cn(
                      'h-5 w-5 rounded border transition-transform',
                      value === preset && 'ring-2 ring-primary ring-offset-2'
                    )}
                    style={{ backgroundColor: preset }}
                    onClick={() => handlePresetClick(preset)}
                    whileHover={{ scale: 1.2 }}
                    whileTap={{ scale: 0.9 }}
                  />
                ))}
              </div>
            </div>

            {/* Native color picker */}
            <div className="flex items-center gap-2">
              <input
                type="color"
                value={value}
                onChange={(e) => {
                  setLocalValue(e.target.value);
                  onChange(e.target.value);
                }}
                className="h-8 w-full cursor-pointer rounded border"
              />
            </div>
          </div>
        </PopoverContent>
      </Popover>
    </div>
  );
}
