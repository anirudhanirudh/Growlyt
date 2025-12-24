'use client';

import * as React from 'react';
import { Copy, ExternalLink, Link as LinkIcon, Check } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { cn } from '@/lib/utils';
import { toast } from 'sonner';

interface PreviewToolbarProps {
  url: string;
  className?: string;
}

export function PreviewToolbar({
  url,
  className,
}: PreviewToolbarProps) {
  const [copied, setCopied] = React.useState(false);

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(url);
      setCopied(true);
      toast.success('URL copied to clipboard');
      setTimeout(() => setCopied(false), 2000);
    } catch (err) {
      toast.error('Failed to copy URL');
    }
  };

  const handleOpenInNewTab = () => {
    window.open(url, '_blank', 'noopener,noreferrer');
  };

  return (
    <div className={cn('flex items-center gap-2', className)}>
      <div className="flex items-center gap-2 flex-1 min-w-0">
        <LinkIcon className="h-4 w-4 text-muted-foreground flex-shrink-0" />
        <Input
          value={url}
          readOnly
          className="font-mono text-sm h-8 bg-muted/50"
        />
      </div>

      <Button
        variant="outline"
        size="sm"
        className="gap-2"
        onClick={handleCopy}
      >
        {copied ? (
          <>
            <Check className="h-4 w-4 text-green-600" />
            <span className="hidden sm:inline">Copied</span>
          </>
        ) : (
          <>
            <Copy className="h-4 w-4" />
            <span className="hidden sm:inline">Copy</span>
          </>
        )}
      </Button>

      <Button
        variant="outline"
        size="sm"
        className="gap-2"
        onClick={handleOpenInNewTab}
      >
        <ExternalLink className="h-4 w-4" />
        <span className="hidden sm:inline">Open</span>
      </Button>
    </div>
  );
}
