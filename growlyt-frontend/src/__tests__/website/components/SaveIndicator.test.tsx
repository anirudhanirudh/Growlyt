import { describe, it, expect, vi } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { SaveIndicator, SaveStatusDot } from '@/components/website/editor/SaveIndicator';
import { TooltipProvider } from '@/components/ui/tooltip';

// Mock framer-motion
vi.mock('framer-motion', () => ({
  motion: {
    div: ({ children, ...props }: React.HTMLAttributes<HTMLDivElement>) => (
      <div {...props}>{children}</div>
    ),
  },
  AnimatePresence: ({ children }: { children: React.ReactNode }) => <>{children}</>,
}));

const renderWithTooltip = (component: React.ReactNode) => {
  return render(<TooltipProvider>{component}</TooltipProvider>);
};

describe('SaveIndicator', () => {
  it('renders idle status correctly', () => {
    renderWithTooltip(
      <SaveIndicator
        status="idle"
        lastSavedAt={null}
        hasUnsavedChanges={false}
      />
    );

    expect(screen.getByText('Synced')).toBeInTheDocument();
  });

  it('renders saving status correctly', () => {
    renderWithTooltip(
      <SaveIndicator
        status="saving"
        lastSavedAt={null}
        hasUnsavedChanges={true}
      />
    );

    expect(screen.getByText('Saving...')).toBeInTheDocument();
  });

  it('renders saved status correctly', () => {
    const lastSavedAt = new Date();
    renderWithTooltip(
      <SaveIndicator
        status="saved"
        lastSavedAt={lastSavedAt}
        hasUnsavedChanges={false}
      />
    );

    expect(screen.getByText(/Saved/)).toBeInTheDocument();
  });

  it('renders error status correctly', () => {
    renderWithTooltip(
      <SaveIndicator
        status="error"
        lastSavedAt={null}
        hasUnsavedChanges={true}
      />
    );

    expect(screen.getByText('Save failed')).toBeInTheDocument();
  });

  it('renders conflict status correctly', () => {
    renderWithTooltip(
      <SaveIndicator
        status="conflict"
        lastSavedAt={null}
        hasUnsavedChanges={true}
      />
    );

    expect(screen.getByText('Conflict')).toBeInTheDocument();
  });

  it('shows unsaved changes when idle with changes', () => {
    renderWithTooltip(
      <SaveIndicator
        status="idle"
        lastSavedAt={null}
        hasUnsavedChanges={true}
      />
    );

    expect(screen.getByText('Unsaved changes')).toBeInTheDocument();
  });

  it('shows retry button on error', () => {
    const onSave = vi.fn();
    renderWithTooltip(
      <SaveIndicator
        status="error"
        lastSavedAt={null}
        hasUnsavedChanges={true}
        onSave={onSave}
      />
    );

    const retryButton = screen.getByText('Retry');
    expect(retryButton).toBeInTheDocument();

    fireEvent.click(retryButton);
    expect(onSave).toHaveBeenCalled();
  });

  it('shows formatted time for recent saves', () => {
    // Just saved
    const justNow = new Date();
    renderWithTooltip(
      <SaveIndicator
        status="idle"
        lastSavedAt={justNow}
        hasUnsavedChanges={false}
      />
    );

    expect(screen.getByText(/Saved just now/)).toBeInTheDocument();
  });

  it('shows formatted time for older saves', () => {
    // 5 minutes ago
    const fiveMinutesAgo = new Date(Date.now() - 5 * 60 * 1000);
    renderWithTooltip(
      <SaveIndicator
        status="idle"
        lastSavedAt={fiveMinutesAgo}
        hasUnsavedChanges={false}
      />
    );

    expect(screen.getByText(/Saved 5m ago/)).toBeInTheDocument();
  });

  it('disables retry button while saving', () => {
    renderWithTooltip(
      <SaveIndicator
        status="error"
        lastSavedAt={null}
        hasUnsavedChanges={true}
        onSave={vi.fn()}
        isSaving={true}
      />
    );

    const retryButton = screen.getByText('Retry');
    expect(retryButton).toBeDisabled();
  });
});

describe('SaveStatusDot', () => {
  it('renders with correct color for saving status', () => {
    const { container } = render(
      <SaveStatusDot status="saving" hasUnsavedChanges={true} />
    );

    const dot = container.firstChild as HTMLElement;
    expect(dot.className).toContain('bg-primary');
    expect(dot.className).toContain('animate-pulse');
  });

  it('renders with correct color for saved status', () => {
    const { container } = render(
      <SaveStatusDot status="saved" hasUnsavedChanges={false} />
    );

    const dot = container.firstChild as HTMLElement;
    expect(dot.className).toContain('bg-green-500');
  });

  it('renders with correct color for error status', () => {
    const { container } = render(
      <SaveStatusDot status="error" hasUnsavedChanges={true} />
    );

    const dot = container.firstChild as HTMLElement;
    expect(dot.className).toContain('bg-destructive');
  });

  it('renders with correct color for conflict status', () => {
    const { container } = render(
      <SaveStatusDot status="conflict" hasUnsavedChanges={true} />
    );

    const dot = container.firstChild as HTMLElement;
    expect(dot.className).toContain('bg-yellow-500');
  });

  it('renders pulsing dot for unsaved changes', () => {
    const { container } = render(
      <SaveStatusDot status="idle" hasUnsavedChanges={true} />
    );

    const dot = container.firstChild as HTMLElement;
    expect(dot.className).toContain('bg-yellow-500');
    expect(dot.className).toContain('animate-pulse');
  });

  it('renders muted dot for idle with no changes', () => {
    const { container } = render(
      <SaveStatusDot status="idle" hasUnsavedChanges={false} />
    );

    const dot = container.firstChild as HTMLElement;
    expect(dot.className).toContain('bg-muted-foreground/50');
  });
});
