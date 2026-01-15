'use client';

import * as React from 'react';
import { Check, ChevronsUpDown, Plus, Loader2 } from 'lucide-react';
import { cn } from '@/lib/utils';
import { Button } from '@/components/ui/button';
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
import { Badge } from '@/components/ui/badge';
import { useWordPressCategories } from '@/lib/hooks/useCmsPublish';
import type { WordPressCategory } from '@/types/cms-publish';

interface WordPressCategorySelectProps {
  siteId: string | undefined;
  selectedCategories: string[];
  onChange: (categories: string[]) => void;
  placeholder?: string;
  disabled?: boolean;
}

export function WordPressCategorySelect({
  siteId,
  selectedCategories,
  onChange,
  placeholder = 'Select categories...',
  disabled = false,
}: WordPressCategorySelectProps) {
  const [open, setOpen] = React.useState(false);
  const [inputValue, setInputValue] = React.useState('');

  // Fetch categories from WordPress
  const { data: categories, isLoading } = useWordPressCategories(siteId);

  // Handle category selection/deselection
  const toggleCategory = (categoryName: string) => {
    if (selectedCategories.includes(categoryName)) {
      onChange(selectedCategories.filter((c) => c !== categoryName));
    } else {
      onChange([...selectedCategories, categoryName]);
    }
  };

  // Handle adding a new category (will be created on publish)
  const addNewCategory = () => {
    const trimmed = inputValue.trim();
    if (trimmed && !selectedCategories.includes(trimmed)) {
      onChange([...selectedCategories, trimmed]);
      setInputValue('');
    }
  };

  // Remove a selected category
  const removeCategory = (categoryName: string) => {
    onChange(selectedCategories.filter((c) => c !== categoryName));
  };

  // Check if input matches an existing category
  const matchesExisting = React.useMemo(() => {
    if (!inputValue.trim() || !categories) return false;
    const lower = inputValue.trim().toLowerCase();
    return categories.some(
      (cat: WordPressCategory) =>
        cat.name.toLowerCase() === lower || cat.slug.toLowerCase() === lower
    );
  }, [inputValue, categories]);

  return (
    <div className="space-y-2">
      {/* Selected categories badges */}
      {selectedCategories.length > 0 && (
        <div className="flex flex-wrap gap-1">
          {selectedCategories.map((cat) => (
            <Badge
              key={cat}
              variant="secondary"
              className="cursor-pointer hover:bg-destructive/20"
              onClick={() => removeCategory(cat)}
            >
              {cat}
              <span className="ml-1 text-xs">&times;</span>
            </Badge>
          ))}
        </div>
      )}

      {/* Category selector */}
      <Popover open={open} onOpenChange={setOpen}>
        <PopoverTrigger asChild>
          <Button
            variant="outline"
            role="combobox"
            aria-expanded={open}
            disabled={disabled || !siteId}
            className="w-full justify-between"
          >
            {selectedCategories.length > 0
              ? `${selectedCategories.length} selected`
              : placeholder}
            <ChevronsUpDown className="ml-2 h-4 w-4 shrink-0 opacity-50" />
          </Button>
        </PopoverTrigger>
        <PopoverContent className="w-[300px] p-0" align="start">
          <Command>
            <CommandInput
              placeholder="Search or add category..."
              value={inputValue}
              onValueChange={setInputValue}
            />
            <CommandList>
              {isLoading ? (
                <div className="flex items-center justify-center py-6">
                  <Loader2 className="h-4 w-4 animate-spin mr-2" />
                  <span className="text-sm text-muted-foreground">
                    Loading categories...
                  </span>
                </div>
              ) : (
                <>
                  <CommandEmpty>
                    {inputValue.trim() && !matchesExisting ? (
                      <Button
                        variant="ghost"
                        className="w-full justify-start"
                        onClick={addNewCategory}
                      >
                        <Plus className="mr-2 h-4 w-4" />
                        Create "{inputValue.trim()}"
                      </Button>
                    ) : (
                      'No categories found.'
                    )}
                  </CommandEmpty>
                  <CommandGroup heading="WordPress Categories">
                    {categories?.map((category: WordPressCategory) => (
                      <CommandItem
                        key={category.id}
                        value={category.name}
                        onSelect={() => toggleCategory(category.name)}
                      >
                        <Check
                          className={cn(
                            'mr-2 h-4 w-4',
                            selectedCategories.includes(category.name)
                              ? 'opacity-100'
                              : 'opacity-0'
                          )}
                        />
                        {category.name}
                        <span className="ml-auto text-xs text-muted-foreground">
                          {category.slug}
                        </span>
                      </CommandItem>
                    ))}
                  </CommandGroup>
                  {/* Option to add new category if input doesn't match */}
                  {inputValue.trim() && !matchesExisting && (
                    <CommandGroup heading="Create New">
                      <CommandItem onSelect={addNewCategory}>
                        <Plus className="mr-2 h-4 w-4" />
                        Create "{inputValue.trim()}"
                      </CommandItem>
                    </CommandGroup>
                  )}
                </>
              )}
            </CommandList>
          </Command>
        </PopoverContent>
      </Popover>

      <p className="text-xs text-muted-foreground">
        New categories will be created automatically on publish
      </p>
    </div>
  );
}

export default WordPressCategorySelect;
