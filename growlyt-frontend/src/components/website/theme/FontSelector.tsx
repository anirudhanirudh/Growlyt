'use client';

import * as React from 'react';
import { Check, ChevronsUpDown } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Label } from '@/components/ui/label';
import {
  Command,
  CommandEmpty,
  CommandGroup,
  CommandInput,
  CommandItem,
  CommandList,
} from '@/components/ui/command';
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from '@/components/ui/popover';
import { cn } from '@/lib/utils';

interface FontOption {
  value: string;
  label: string;
  category: 'sans' | 'serif' | 'mono' | 'display';
}

interface FontSelectorProps {
  label: string;
  value: string;
  onChange: (font: string) => void;
  description?: string;
}

const fonts: FontOption[] = [
  // Sans-serif
  { value: 'Inter', label: 'Inter', category: 'sans' },
  { value: 'Plus Jakarta Sans', label: 'Plus Jakarta Sans', category: 'sans' },
  { value: 'DM Sans', label: 'DM Sans', category: 'sans' },
  { value: 'Nunito Sans', label: 'Nunito Sans', category: 'sans' },
  { value: 'Open Sans', label: 'Open Sans', category: 'sans' },
  { value: 'Lato', label: 'Lato', category: 'sans' },
  { value: 'Poppins', label: 'Poppins', category: 'sans' },
  { value: 'Roboto', label: 'Roboto', category: 'sans' },
  { value: 'Montserrat', label: 'Montserrat', category: 'sans' },
  { value: 'Source Sans Pro', label: 'Source Sans Pro', category: 'sans' },
  { value: 'Work Sans', label: 'Work Sans', category: 'sans' },
  { value: 'Outfit', label: 'Outfit', category: 'sans' },
  { value: 'Figtree', label: 'Figtree', category: 'sans' },

  // Serif
  { value: 'Merriweather', label: 'Merriweather', category: 'serif' },
  { value: 'Lora', label: 'Lora', category: 'serif' },
  { value: 'Playfair Display', label: 'Playfair Display', category: 'serif' },
  { value: 'Source Serif Pro', label: 'Source Serif Pro', category: 'serif' },
  { value: 'Crimson Text', label: 'Crimson Text', category: 'serif' },
  { value: 'Libre Baskerville', label: 'Libre Baskerville', category: 'serif' },
  { value: 'EB Garamond', label: 'EB Garamond', category: 'serif' },

  // Monospace
  { value: 'JetBrains Mono', label: 'JetBrains Mono', category: 'mono' },
  { value: 'Fira Code', label: 'Fira Code', category: 'mono' },
  { value: 'Source Code Pro', label: 'Source Code Pro', category: 'mono' },
  { value: 'IBM Plex Mono', label: 'IBM Plex Mono', category: 'mono' },

  // Display
  { value: 'Sora', label: 'Sora', category: 'display' },
  { value: 'Space Grotesk', label: 'Space Grotesk', category: 'display' },
  { value: 'Manrope', label: 'Manrope', category: 'display' },
  { value: 'Lexend', label: 'Lexend', category: 'display' },
  { value: 'Albert Sans', label: 'Albert Sans', category: 'display' },
];

const categoryLabels: Record<FontOption['category'], string> = {
  sans: 'Sans-Serif',
  serif: 'Serif',
  mono: 'Monospace',
  display: 'Display',
};

export function FontSelector({
  label,
  value,
  onChange,
  description,
}: FontSelectorProps) {
  const [open, setOpen] = React.useState(false);

  const selectedFont = fonts.find((f) => f.value === value);

  const groupedFonts = fonts.reduce((acc, font) => {
    if (!acc[font.category]) {
      acc[font.category] = [];
    }
    acc[font.category].push(font);
    return acc;
  }, {} as Record<FontOption['category'], FontOption[]>);

  return (
    <div className="space-y-2">
      <Label>{label}</Label>
      {description && (
        <p className="text-xs text-muted-foreground">{description}</p>
      )}
      <Popover open={open} onOpenChange={setOpen}>
        <PopoverTrigger asChild>
          <Button
            variant="outline"
            role="combobox"
            aria-expanded={open}
            className="w-full justify-between"
          >
            <span style={{ fontFamily: value }} className="truncate">
              {selectedFont?.label || value || 'Select font...'}
            </span>
            <ChevronsUpDown className="ml-2 h-4 w-4 shrink-0 opacity-50" />
          </Button>
        </PopoverTrigger>
        <PopoverContent className="w-[300px] p-0" align="start">
          <Command>
            <CommandInput placeholder="Search fonts..." />
            <CommandList>
              <CommandEmpty>No font found.</CommandEmpty>
              {(Object.keys(groupedFonts) as FontOption['category'][]).map((category) => (
                <CommandGroup key={category} heading={categoryLabels[category]}>
                  {groupedFonts[category].map((font) => (
                    <CommandItem
                      key={font.value}
                      value={font.value}
                      onSelect={() => {
                        onChange(font.value);
                        setOpen(false);
                      }}
                      className="cursor-pointer"
                    >
                      <Check
                        className={cn(
                          'mr-2 h-4 w-4',
                          value === font.value ? 'opacity-100' : 'opacity-0'
                        )}
                      />
                      <span style={{ fontFamily: font.value }}>{font.label}</span>
                    </CommandItem>
                  ))}
                </CommandGroup>
              ))}
            </CommandList>
          </Command>
        </PopoverContent>
      </Popover>

      {/* Preview */}
      {value && (
        <div
          className="p-4 rounded-lg border bg-muted/30"
          style={{ fontFamily: value }}
        >
          <p className="text-2xl font-bold mb-1">The quick brown fox</p>
          <p className="text-sm text-muted-foreground">
            jumps over the lazy dog. 0123456789
          </p>
        </div>
      )}
    </div>
  );
}
