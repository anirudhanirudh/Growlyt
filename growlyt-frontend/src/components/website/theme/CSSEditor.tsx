'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import { Copy, Check, Code2, AlertTriangle } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { toast } from 'sonner';
import { cn } from '@/lib/utils';

interface CSSEditorProps {
  value: string;
  onChange: (css: string) => void;
  label?: string;
  description?: string;
  maxHeight?: string;
}

// Basic CSS syntax highlighting (simplified version)
function highlightCSS(css: string): React.ReactNode[] {
  const tokens: React.ReactNode[] = [];
  let remaining = css;
  let key = 0;

  // Pattern for basic CSS tokens
  const patterns = [
    { regex: /^(\/\*[\s\S]*?\*\/)/, className: 'text-muted-foreground italic' }, // Comments
    { regex: /^([.#]?[a-zA-Z_-][a-zA-Z0-9_-]*)(?=\s*\{)/, className: 'text-blue-500' }, // Selectors
    { regex: /^(\{|\})/, className: 'text-foreground' }, // Braces
    { regex: /^([a-zA-Z-]+)(?=\s*:)/, className: 'text-purple-500' }, // Properties
    { regex: /^(:)/, className: 'text-foreground' }, // Colon
    { regex: /^([^;{}]+)(?=;)/, className: 'text-emerald-500' }, // Values
    { regex: /^(;)/, className: 'text-foreground' }, // Semicolon
    { regex: /^(\s+)/, className: '' }, // Whitespace
    { regex: /^(.)/, className: 'text-foreground' }, // Fallback
  ];

  while (remaining.length > 0) {
    let matched = false;

    for (const pattern of patterns) {
      const match = remaining.match(pattern.regex);
      if (match) {
        tokens.push(
          <span key={key++} className={pattern.className}>
            {match[1]}
          </span>
        );
        remaining = remaining.slice(match[0].length);
        matched = true;
        break;
      }
    }

    if (!matched) {
      tokens.push(remaining[0]);
      remaining = remaining.slice(1);
    }
  }

  return tokens;
}

// Validate CSS (basic validation)
function validateCSS(css: string): { valid: boolean; error?: string } {
  if (!css.trim()) return { valid: true };

  // Count braces
  const openBraces = (css.match(/{/g) || []).length;
  const closeBraces = (css.match(/}/g) || []).length;

  if (openBraces !== closeBraces) {
    return {
      valid: false,
      error: `Mismatched braces: ${openBraces} open, ${closeBraces} close`,
    };
  }

  // Check for common errors
  if (css.includes(';;')) {
    return { valid: false, error: 'Double semicolon detected' };
  }

  return { valid: true };
}

export function CSSEditor({
  value,
  onChange,
  label = 'Custom CSS',
  description,
  maxHeight = '400px',
}: CSSEditorProps) {
  const [copied, setCopied] = React.useState(false);
  const [showPreview, setShowPreview] = React.useState(false);
  const textareaRef = React.useRef<HTMLTextAreaElement>(null);

  const validation = React.useMemo(() => validateCSS(value), [value]);

  const handleCopy = async () => {
    await navigator.clipboard.writeText(value);
    setCopied(true);
    toast.success('CSS copied to clipboard');
    setTimeout(() => setCopied(false), 2000);
  };

  const handleFormat = () => {
    // Basic CSS formatting
    let formatted = value
      .replace(/\s*{\s*/g, ' {\n  ')
      .replace(/\s*}\s*/g, '\n}\n\n')
      .replace(/;\s*/g, ';\n  ')
      .replace(/\n  \n}/g, '\n}')
      .replace(/\n\n\n+/g, '\n\n')
      .trim();

    onChange(formatted);
    toast.success('CSS formatted');
  };

  // Insert snippet helpers
  const insertSnippet = (snippet: string) => {
    const textarea = textareaRef.current;
    if (!textarea) return;

    const start = textarea.selectionStart;
    const end = textarea.selectionEnd;
    const newValue = value.slice(0, start) + snippet + value.slice(end);
    onChange(newValue);

    // Focus and set cursor position
    setTimeout(() => {
      textarea.focus();
      textarea.setSelectionRange(start + snippet.length, start + snippet.length);
    }, 0);
  };

  const snippets = [
    { label: 'Class', value: '.class-name {\n  \n}' },
    { label: 'ID', value: '#element-id {\n  \n}' },
    { label: 'Media Query', value: '@media (max-width: 768px) {\n  \n}' },
    { label: 'Animation', value: '@keyframes name {\n  0% { }\n  100% { }\n}' },
  ];

  return (
    <div className="space-y-3">
      <div className="flex items-center justify-between">
        <div>
          <Label>{label}</Label>
          {description && (
            <p className="text-xs text-muted-foreground mt-1">{description}</p>
          )}
        </div>
        <div className="flex items-center gap-2">
          <Button
            variant="ghost"
            size="sm"
            onClick={() => setShowPreview(!showPreview)}
          >
            <Code2 className="h-4 w-4 mr-1" />
            {showPreview ? 'Edit' : 'Preview'}
          </Button>
          <Button variant="ghost" size="sm" onClick={handleFormat}>
            Format
          </Button>
          <Button variant="ghost" size="icon" className="h-8 w-8" onClick={handleCopy}>
            {copied ? (
              <Check className="h-4 w-4 text-green-500" />
            ) : (
              <Copy className="h-4 w-4" />
            )}
          </Button>
        </div>
      </div>

      {/* Snippet buttons */}
      <div className="flex items-center gap-2 flex-wrap">
        <span className="text-xs text-muted-foreground">Insert:</span>
        {snippets.map((snippet) => (
          <Button
            key={snippet.label}
            variant="outline"
            size="sm"
            className="h-6 text-xs"
            onClick={() => insertSnippet(snippet.value)}
          >
            {snippet.label}
          </Button>
        ))}
      </div>

      {/* Editor */}
      <div className="relative">
        {showPreview ? (
          <motion.div
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            className={cn(
              'font-mono text-sm p-4 rounded-lg border bg-muted/30 overflow-auto whitespace-pre',
              'scrollbar-thin scrollbar-thumb-muted scrollbar-track-transparent'
            )}
            style={{ maxHeight }}
          >
            {value ? highlightCSS(value) : (
              <span className="text-muted-foreground">No custom CSS</span>
            )}
          </motion.div>
        ) : (
          <Textarea
            ref={textareaRef}
            value={value}
            onChange={(e) => onChange(e.target.value)}
            placeholder={`/* Add your custom CSS here */

.hero-section {
  padding-top: 100px;
}

.custom-button {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}`}
            className={cn(
              'font-mono text-sm resize-none',
              !validation.valid && 'border-destructive focus-visible:ring-destructive'
            )}
            style={{ minHeight: '200px', maxHeight }}
          />
        )}
      </div>

      {/* Validation error */}
      {!validation.valid && (
        <motion.div
          initial={{ opacity: 0, y: -5 }}
          animate={{ opacity: 1, y: 0 }}
          className="flex items-center gap-2 text-sm text-destructive"
        >
          <AlertTriangle className="h-4 w-4" />
          {validation.error}
        </motion.div>
      )}

      {/* Stats */}
      <div className="flex items-center justify-between text-xs text-muted-foreground">
        <span>{value.length} characters</span>
        <span>{value.split('\n').length} lines</span>
      </div>
    </div>
  );
}
