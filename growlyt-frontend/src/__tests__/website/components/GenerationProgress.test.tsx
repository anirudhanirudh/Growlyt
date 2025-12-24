import { describe, it, expect, vi } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { GenerationProgress, GenerationProgressInline } from '@/components/website/generation/GenerationProgress';
import type { GenerationTask } from '@/types/models';

// Mock framer-motion
vi.mock('framer-motion', () => ({
  motion: {
    div: ({ children, ...props }: React.HTMLAttributes<HTMLDivElement>) => (
      <div {...props}>{children}</div>
    ),
  },
  AnimatePresence: ({ children }: { children: React.ReactNode }) => <>{children}</>,
}));

describe('GenerationProgress', () => {
  const mockCompletedTask: GenerationTask = {
    id: 'task-123',
    websiteId: 'web-456',
    organizationId: 'org-789',
    websiteType: 'COMPANY',
    status: 'COMPLETED',
    progressPercent: 100,
    stepsCompleted: ['Step 1', 'Step 2', 'Step 3'],
    totalSteps: 3,
    createdAt: new Date().toISOString(),
    completedAt: new Date().toISOString(),
    resultWebsite: {
      id: 'web-456',
      name: 'Test Website',
      type: 'COMPANY',
      status: 'DRAFT',
      pageCount: 5,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
    },
  };

  const mockInProgressTask: GenerationTask = {
    id: 'task-123',
    websiteId: 'web-456',
    organizationId: 'org-789',
    websiteType: 'COMPANY',
    status: 'IN_PROGRESS',
    progressPercent: 45,
    currentStep: 'Creating homepage content',
    stepsCompleted: ['Analyzing business profile', 'Generating website structure'],
    totalSteps: 5,
    estimatedTimeRemaining: 120,
    createdAt: new Date().toISOString(),
  };

  const mockFailedTask: GenerationTask = {
    id: 'task-123',
    websiteId: 'web-456',
    organizationId: 'org-789',
    websiteType: 'COMPANY',
    status: 'FAILED',
    progressPercent: 30,
    errorMessage: 'Failed to generate content due to AI error',
    stepsCompleted: ['Step 1'],
    totalSteps: 5,
    createdAt: new Date().toISOString(),
  };

  it('renders loading skeleton when isLoading is true', () => {
    const { container } = render(<GenerationProgress task={null} isLoading={true} />);

    // Skeleton elements should be present (checking for Skeleton component class)
    // The Skeleton component from shadcn/ui uses specific classes
    const skeletons = container.querySelectorAll('[class*="animate-pulse"], [class*="Skeleton"]');
    expect(skeletons.length > 0 || container.innerHTML.includes('skeleton')).toBe(true);
  });

  it('renders empty state when no task provided', () => {
    render(<GenerationProgress task={null} />);

    expect(screen.getByText('No generation task found')).toBeInTheDocument();
  });

  it('renders completed state correctly', () => {
    render(<GenerationProgress task={mockCompletedTask} />);

    expect(screen.getByText('Website Generated!')).toBeInTheDocument();
    expect(screen.getByText('Your website is ready to edit and publish')).toBeInTheDocument();
    expect(screen.getByText('Test Website')).toBeInTheDocument();
    expect(screen.getByText('5 pages created')).toBeInTheDocument();
  });

  it('renders in-progress state correctly', () => {
    render(<GenerationProgress task={mockInProgressTask} />);

    expect(screen.getByText('Generating Your Website')).toBeInTheDocument();
    // Current step appears in both header description and active step indicator
    expect(screen.getAllByText('Creating homepage content').length).toBeGreaterThan(0);
    expect(screen.getByText('45%')).toBeInTheDocument();
  });

  it('renders failed state correctly', () => {
    render(<GenerationProgress task={mockFailedTask} />);

    // Use getAllByText since the error message appears in both the header and error box
    expect(screen.getAllByText('Generation Failed').length).toBeGreaterThan(0);
    expect(screen.getAllByText('Failed to generate content due to AI error').length).toBeGreaterThan(0);
  });

  it('renders completed steps', () => {
    render(<GenerationProgress task={mockInProgressTask} />);

    expect(screen.getByText('Analyzing business profile')).toBeInTheDocument();
    expect(screen.getByText('Generating website structure')).toBeInTheDocument();
  });

  it('calls onComplete when Edit Website button is clicked', () => {
    const onComplete = vi.fn();
    render(<GenerationProgress task={mockCompletedTask} onComplete={onComplete} />);

    fireEvent.click(screen.getByText('Edit Website'));

    expect(onComplete).toHaveBeenCalled();
  });

  it('calls onRetry when Try Again button is clicked', () => {
    const onRetry = vi.fn();
    render(<GenerationProgress task={mockFailedTask} onRetry={onRetry} />);

    fireEvent.click(screen.getByText('Try Again'));

    expect(onRetry).toHaveBeenCalled();
  });

  it('calls onCancel when Cancel button is clicked during generation', () => {
    const onCancel = vi.fn();
    render(<GenerationProgress task={mockInProgressTask} onCancel={onCancel} />);

    fireEvent.click(screen.getByText('Cancel'));

    expect(onCancel).toHaveBeenCalled();
  });

  it('does not render action buttons when showActions is false', () => {
    render(
      <GenerationProgress
        task={mockCompletedTask}
        showActions={false}
        onComplete={vi.fn()}
      />
    );

    expect(screen.queryByText('Edit Website')).not.toBeInTheDocument();
  });

  it('shows estimated time remaining for in-progress tasks', () => {
    render(<GenerationProgress task={mockInProgressTask} />);

    expect(screen.getByText(/~2min remaining/)).toBeInTheDocument();
  });
});

describe('GenerationProgressInline', () => {
  const mockInProgressTask: GenerationTask = {
    id: 'task-123',
    websiteId: 'web-456',
    organizationId: 'org-789',
    websiteType: 'COMPANY',
    status: 'IN_PROGRESS',
    progressPercent: 50,
    currentStep: 'Creating pages',
    stepsCompleted: [],
    totalSteps: 5,
    createdAt: new Date().toISOString(),
  };

  const mockFailedTask: GenerationTask = {
    ...mockInProgressTask,
    status: 'FAILED',
    errorMessage: 'Generation failed',
  };

  it('renders nothing when task is null', () => {
    const { container } = render(<GenerationProgressInline task={null} />);
    expect(container.firstChild).toBeNull();
  });

  it('renders nothing when task is completed', () => {
    const completedTask: GenerationTask = {
      ...mockInProgressTask,
      status: 'COMPLETED',
      progressPercent: 100,
    };

    const { container } = render(<GenerationProgressInline task={completedTask} />);
    expect(container.firstChild).toBeNull();
  });

  it('renders progress for in-progress task', () => {
    render(<GenerationProgressInline task={mockInProgressTask} />);

    expect(screen.getByText('Creating pages')).toBeInTheDocument();
  });

  it('renders failed state', () => {
    render(<GenerationProgressInline task={mockFailedTask} />);

    expect(screen.getByText('Generation failed')).toBeInTheDocument();
  });
});
