/**
 * IntentBadge Component Tests
 */
import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { IntentBadge } from '@/components/content/shared/IntentBadge';

describe('IntentBadge', () => {
  it('should render INFORMATIONAL intent correctly', () => {
    render(<IntentBadge intent="INFORMATIONAL" />);
    expect(screen.getByText('Informational')).toBeInTheDocument();
  });

  it('should render NAVIGATIONAL intent correctly', () => {
    render(<IntentBadge intent="NAVIGATIONAL" />);
    expect(screen.getByText('Navigational')).toBeInTheDocument();
  });

  it('should render COMMERCIAL intent correctly', () => {
    render(<IntentBadge intent="COMMERCIAL" />);
    expect(screen.getByText('Commercial')).toBeInTheDocument();
  });

  it('should render TRANSACTIONAL intent correctly', () => {
    render(<IntentBadge intent="TRANSACTIONAL" />);
    expect(screen.getByText('Transactional')).toBeInTheDocument();
  });

  it('should apply small size class when size is sm', () => {
    const { container } = render(<IntentBadge intent="COMMERCIAL" size="sm" />);
    const badge = container.querySelector('[class*="text-xs"]');
    expect(badge).toBeInTheDocument();
  });

  it('should render with correct color for INFORMATIONAL', () => {
    const { container } = render(<IntentBadge intent="INFORMATIONAL" />);
    const badge = container.querySelector('[class*="bg-blue-100"]');
    expect(badge).toBeInTheDocument();
  });

  it('should render with correct color for COMMERCIAL', () => {
    const { container } = render(<IntentBadge intent="COMMERCIAL" />);
    const badge = container.querySelector('[class*="bg-purple-100"]');
    expect(badge).toBeInTheDocument();
  });

  it('should render with correct color for TRANSACTIONAL', () => {
    const { container } = render(<IntentBadge intent="TRANSACTIONAL" />);
    const badge = container.querySelector('[class*="bg-green-100"]');
    expect(badge).toBeInTheDocument();
  });

  it('should render with correct color for NAVIGATIONAL', () => {
    const { container } = render(<IntentBadge intent="NAVIGATIONAL" />);
    const badge = container.querySelector('[class*="bg-amber-100"]');
    expect(badge).toBeInTheDocument();
  });

  it('should include icon when showIcon is true (default)', () => {
    const { container } = render(<IntentBadge intent="INFORMATIONAL" showIcon />);
    const svg = container.querySelector('svg');
    expect(svg).toBeInTheDocument();
  });

  it('should not include icon when showIcon is false', () => {
    const { container } = render(<IntentBadge intent="INFORMATIONAL" showIcon={false} />);
    const svg = container.querySelector('svg');
    expect(svg).not.toBeInTheDocument();
  });
});
