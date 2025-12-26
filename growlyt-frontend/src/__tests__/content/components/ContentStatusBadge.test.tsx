/**
 * ContentStatusBadge Component Tests
 */
import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { ContentStatusBadge } from '@/components/content/shared/ContentStatusBadge';

describe('ContentStatusBadge', () => {
  it('should render DRAFT status correctly', () => {
    render(<ContentStatusBadge status="DRAFT" />);
    expect(screen.getByText('Draft')).toBeInTheDocument();
  });

  it('should render PUBLISHED status correctly', () => {
    render(<ContentStatusBadge status="PUBLISHED" />);
    expect(screen.getByText('Published')).toBeInTheDocument();
  });

  it('should render SCHEDULED status correctly', () => {
    render(<ContentStatusBadge status="SCHEDULED" />);
    expect(screen.getByText('Scheduled')).toBeInTheDocument();
  });

  it('should render REVIEW status correctly', () => {
    render(<ContentStatusBadge status="REVIEW" />);
    // The actual label is "Review", not "In Review"
    expect(screen.getByText('Review')).toBeInTheDocument();
  });

  it('should render PENDING status correctly', () => {
    render(<ContentStatusBadge status="PENDING" />);
    expect(screen.getByText('Pending')).toBeInTheDocument();
  });

  it('should render ARCHIVED status correctly', () => {
    render(<ContentStatusBadge status="ARCHIVED" />);
    expect(screen.getByText('Archived')).toBeInTheDocument();
  });

  it('should render unknown status with the raw value', () => {
    render(<ContentStatusBadge status="UNKNOWN_STATUS" />);
    expect(screen.getByText('UNKNOWN_STATUS')).toBeInTheDocument();
  });

  it('should apply small size class when size is sm', () => {
    const { container } = render(<ContentStatusBadge status="DRAFT" size="sm" />);
    const badge = container.querySelector('[class*="text-xs"]');
    expect(badge).toBeInTheDocument();
  });

  it('should apply correct color class for DRAFT', () => {
    const { container } = render(<ContentStatusBadge status="DRAFT" />);
    const badge = container.querySelector('[class*="bg-amber-100"]');
    expect(badge).toBeInTheDocument();
  });

  it('should apply correct color class for PUBLISHED', () => {
    const { container } = render(<ContentStatusBadge status="PUBLISHED" />);
    const badge = container.querySelector('[class*="bg-emerald-100"]');
    expect(badge).toBeInTheDocument();
  });

  it('should apply correct color class for SCHEDULED', () => {
    const { container } = render(<ContentStatusBadge status="SCHEDULED" />);
    const badge = container.querySelector('[class*="bg-cyan-100"]');
    expect(badge).toBeInTheDocument();
  });

  it('should apply correct color class for REVIEW', () => {
    const { container } = render(<ContentStatusBadge status="REVIEW" />);
    const badge = container.querySelector('[class*="bg-blue-100"]');
    expect(badge).toBeInTheDocument();
  });

  it('should apply correct color class for IN_PROGRESS', () => {
    const { container } = render(<ContentStatusBadge status="IN_PROGRESS" />);
    const badge = container.querySelector('[class*="bg-blue-100"]');
    expect(badge).toBeInTheDocument();
  });

  it('should apply correct color class for FAILED', () => {
    const { container } = render(<ContentStatusBadge status="FAILED" />);
    const badge = container.querySelector('[class*="bg-red-100"]');
    expect(badge).toBeInTheDocument();
  });
});
