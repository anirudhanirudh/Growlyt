'use client';

import * as React from 'react';
import { X, Loader2 } from 'lucide-react';
import { Badge } from '@/components/ui/badge';
import { Input } from '@/components/ui/input';
import { useWordPressTags } from '@/lib/hooks/useCmsPublish';
import type { WordPressTag } from '@/types/cms-publish';
import { cn } from '@/lib/utils';

interface WordPressTagInputProps {
  siteId: string | undefined;
  selectedTags: string[];
  onChange: (tags: string[]) => void;
  placeholder?: string;
  disabled?: boolean;
}

export function WordPressTagInput({
  siteId,
  selectedTags,
  onChange,
  placeholder = 'Add tags...',
  disabled = false,
}: WordPressTagInputProps) {
  const [inputValue, setInputValue] = React.useState('');
  const [showSuggestions, setShowSuggestions] = React.useState(false);
  const inputRef = React.useRef<HTMLInputElement>(null);
  const containerRef = React.useRef<HTMLDivElement>(null);

  // Fetch tags from WordPress
  const { data: existingTags, isLoading } = useWordPressTags(siteId);

  // Filter suggestions based on input
  const suggestions = React.useMemo(() => {
    if (!inputValue.trim() || !existingTags) return [];
    const lower = inputValue.toLowerCase();
    return existingTags
      .filter(
        (tag: WordPressTag) =>
          (tag.name.toLowerCase().includes(lower) ||
            tag.slug.toLowerCase().includes(lower)) &&
          !selectedTags.includes(tag.name)
      )
      .slice(0, 8);
  }, [inputValue, existingTags, selectedTags]);

  // Handle adding a tag
  const addTag = (tagName: string) => {
    const trimmed = tagName.trim();
    if (trimmed && !selectedTags.includes(trimmed)) {
      onChange([...selectedTags, trimmed]);
    }
    setInputValue('');
    setShowSuggestions(false);
  };

  // Handle removing a tag
  const removeTag = (tagName: string) => {
    onChange(selectedTags.filter((t) => t !== tagName));
  };

  // Handle key down
  const handleKeyDown = (e: React.KeyboardEvent<HTMLInputElement>) => {
    if (e.key === 'Enter' || e.key === ',') {
      e.preventDefault();
      addTag(inputValue);
    } else if (e.key === 'Backspace' && !inputValue && selectedTags.length > 0) {
      removeTag(selectedTags[selectedTags.length - 1]);
    }
  };

  // Handle click outside to close suggestions
  React.useEffect(() => {
    const handleClickOutside = (e: MouseEvent) => {
      if (containerRef.current && !containerRef.current.contains(e.target as Node)) {
        setShowSuggestions(false);
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  return (
    <div ref={containerRef} className="relative space-y-2">
      {/* Tags input area */}
      <div
        className={cn(
          'flex flex-wrap items-center gap-1 p-2 border rounded-md min-h-[42px]',
          disabled ? 'bg-muted cursor-not-allowed' : 'bg-background cursor-text',
          'focus-within:ring-2 focus-within:ring-ring focus-within:ring-offset-2'
        )}
        onClick={() => inputRef.current?.focus()}
      >
        {/* Selected tags */}
        {selectedTags.map((tag) => (
          <Badge key={tag} variant="secondary" className="gap-1">
            {tag}
            {!disabled && (
              <button
                type="button"
                onClick={(e) => {
                  e.stopPropagation();
                  removeTag(tag);
                }}
                className="hover:text-destructive"
              >
                <X className="h-3 w-3" />
              </button>
            )}
          </Badge>
        ))}

        {/* Input */}
        <Input
          ref={inputRef}
          type="text"
          value={inputValue}
          onChange={(e) => {
            setInputValue(e.target.value);
            setShowSuggestions(true);
          }}
          onFocus={() => setShowSuggestions(true)}
          onKeyDown={handleKeyDown}
          placeholder={selectedTags.length === 0 ? placeholder : ''}
          disabled={disabled || !siteId}
          className="flex-1 min-w-[100px] border-0 p-0 h-auto focus-visible:ring-0 focus-visible:ring-offset-0"
        />
      </div>

      {/* Suggestions dropdown */}
      {showSuggestions && inputValue.trim() && (
        <div className="absolute z-50 w-full mt-1 bg-popover border rounded-md shadow-lg">
          {isLoading ? (
            <div className="flex items-center justify-center p-3">
              <Loader2 className="h-4 w-4 animate-spin mr-2" />
              <span className="text-sm text-muted-foreground">Loading...</span>
            </div>
          ) : suggestions.length > 0 ? (
            <ul className="py-1">
              {suggestions.map((tag: WordPressTag) => (
                <li
                  key={tag.id}
                  className="px-3 py-2 cursor-pointer hover:bg-accent text-sm"
                  onClick={() => addTag(tag.name)}
                >
                  {tag.name}
                  <span className="ml-2 text-xs text-muted-foreground">
                    ({tag.slug})
                  </span>
                </li>
              ))}
            </ul>
          ) : (
            <div
              className="px-3 py-2 cursor-pointer hover:bg-accent text-sm"
              onClick={() => addTag(inputValue)}
            >
              Create tag "{inputValue.trim()}"
            </div>
          )}
        </div>
      )}

      <p className="text-xs text-muted-foreground">
        Press Enter or comma to add tags. New tags will be created on publish.
      </p>
    </div>
  );
}

export default WordPressTagInput;
