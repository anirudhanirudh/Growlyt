/**
 * EmptyContentState Component Tests
 */
import { describe, it, expect, vi } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { EmptyContentState } from '@/components/content/shared/EmptyContentState';
import { FileText, Search, Plus } from 'lucide-react';

describe('EmptyContentState', () => {
  it('should render title correctly', () => {
    render(
      <EmptyContentState
        icon={FileText}
        title="No articles yet"
        description="Create your first article"
      />
    );

    expect(screen.getByText('No articles yet')).toBeInTheDocument();
  });

  it('should render description correctly', () => {
    render(
      <EmptyContentState
        icon={Search}
        title="No results"
        description="Try searching with different keywords"
      />
    );

    expect(screen.getByText('Try searching with different keywords')).toBeInTheDocument();
  });

  it('should render the icon', () => {
    const { container } = render(
      <EmptyContentState
        icon={FileText}
        title="No articles"
        description="Description"
      />
    );

    const svg = container.querySelector('svg');
    expect(svg).toBeInTheDocument();
  });

  it('should render action button when action is provided', () => {
    const handleClick = vi.fn();

    render(
      <EmptyContentState
        icon={FileText}
        title="No articles"
        description="Description"
        action={{
          label: 'Create Article',
          onClick: handleClick,
        }}
      />
    );

    const button = screen.getByRole('button', { name: /create article/i });
    expect(button).toBeInTheDocument();
  });

  it('should call onClick when action button is clicked', () => {
    const handleClick = vi.fn();

    render(
      <EmptyContentState
        icon={FileText}
        title="No articles"
        description="Description"
        action={{
          label: 'Create Article',
          onClick: handleClick,
        }}
      />
    );

    const button = screen.getByRole('button', { name: /create article/i });
    fireEvent.click(button);

    expect(handleClick).toHaveBeenCalledTimes(1);
  });

  it('should render action button with icon when provided', () => {
    const handleClick = vi.fn();

    const { container } = render(
      <EmptyContentState
        icon={FileText}
        title="No articles"
        description="Description"
        action={{
          label: 'Create Article',
          onClick: handleClick,
          icon: Plus,
        }}
      />
    );

    const button = screen.getByRole('button', { name: /create article/i });
    const buttonSvg = button.querySelector('svg');
    expect(buttonSvg).toBeInTheDocument();
  });

  it('should not render action button when action is not provided', () => {
    render(
      <EmptyContentState
        icon={FileText}
        title="No articles"
        description="Description"
      />
    );

    expect(screen.queryByRole('button')).not.toBeInTheDocument();
  });

  it('should apply custom className when provided', () => {
    const { container } = render(
      <EmptyContentState
        icon={FileText}
        title="No articles"
        description="Description"
        className="custom-class"
      />
    );

    expect(container.firstChild).toHaveClass('custom-class');
  });

  it('should render secondary action when provided', () => {
    const handlePrimary = vi.fn();
    const handleSecondary = vi.fn();

    render(
      <EmptyContentState
        icon={FileText}
        title="No articles"
        description="Description"
        action={{
          label: 'Primary Action',
          onClick: handlePrimary,
        }}
        secondaryAction={{
          label: 'Secondary Action',
          onClick: handleSecondary,
        }}
      />
    );

    expect(screen.getByRole('button', { name: /primary action/i })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /secondary action/i })).toBeInTheDocument();
  });

  it('should call secondary onClick when secondary button is clicked', () => {
    const handlePrimary = vi.fn();
    const handleSecondary = vi.fn();

    render(
      <EmptyContentState
        icon={FileText}
        title="No articles"
        description="Description"
        action={{
          label: 'Primary Action',
          onClick: handlePrimary,
        }}
        secondaryAction={{
          label: 'Secondary Action',
          onClick: handleSecondary,
        }}
      />
    );

    const secondaryButton = screen.getByRole('button', { name: /secondary action/i });
    fireEvent.click(secondaryButton);

    expect(handleSecondary).toHaveBeenCalledTimes(1);
    expect(handlePrimary).not.toHaveBeenCalled();
  });
});
