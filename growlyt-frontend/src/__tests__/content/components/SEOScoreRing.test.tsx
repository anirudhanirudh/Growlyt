/**
 * SEOScoreRing Component Tests
 */
import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { SEOScoreRing } from '@/components/content/shared/SEOScoreRing';

describe('SEOScoreRing', () => {
  it('should render the score number', () => {
    render(<SEOScoreRing score={85} />);
    expect(screen.getByText('85')).toBeInTheDocument();
  });

  it('should render with emerald color for excellent scores (80+)', () => {
    const { container } = render(<SEOScoreRing score={90} />);
    const circle = container.querySelector('[class*="stroke-emerald-500"]');
    expect(circle).toBeInTheDocument();
  });

  it('should render with blue color for good scores (60-79)', () => {
    const { container } = render(<SEOScoreRing score={70} />);
    const circle = container.querySelector('[class*="stroke-blue-500"]');
    expect(circle).toBeInTheDocument();
  });

  it('should render with amber color for needs work scores (40-59)', () => {
    const { container } = render(<SEOScoreRing score={50} />);
    const circle = container.querySelector('[class*="stroke-amber-500"]');
    expect(circle).toBeInTheDocument();
  });

  it('should render with red color for poor scores (<40)', () => {
    const { container } = render(<SEOScoreRing score={30} />);
    const circle = container.querySelector('[class*="stroke-red-500"]');
    expect(circle).toBeInTheDocument();
  });

  it('should handle edge case of 0 score', () => {
    render(<SEOScoreRing score={0} />);
    expect(screen.getByText('0')).toBeInTheDocument();
  });

  it('should handle edge case of 100 score', () => {
    render(<SEOScoreRing score={100} />);
    expect(screen.getByText('100')).toBeInTheDocument();
  });

  it('should render with small size when size is sm', () => {
    const { container } = render(<SEOScoreRing score={85} size="sm" />);
    const svg = container.querySelector('svg');
    expect(svg).toHaveAttribute('width', '32');
    expect(svg).toHaveAttribute('height', '32');
  });

  it('should render with default size when size is default', () => {
    const { container } = render(<SEOScoreRing score={85} size="default" />);
    const svg = container.querySelector('svg');
    expect(svg).toHaveAttribute('width', '48');
    expect(svg).toHaveAttribute('height', '48');
  });

  it('should render with large size when size is lg', () => {
    const { container } = render(<SEOScoreRing score={85} size="lg" />);
    const svg = container.querySelector('svg');
    expect(svg).toHaveAttribute('width', '64');
    expect(svg).toHaveAttribute('height', '64');
  });

  it('should show Excellent label when showLabel is true and score >= 80', () => {
    render(<SEOScoreRing score={85} showLabel />);
    expect(screen.getByText('Excellent')).toBeInTheDocument();
  });

  it('should show Good label when showLabel is true and score 60-79', () => {
    render(<SEOScoreRing score={70} showLabel />);
    expect(screen.getByText('Good')).toBeInTheDocument();
  });

  it('should show Needs Work label when showLabel is true and score 40-59', () => {
    render(<SEOScoreRing score={50} showLabel />);
    expect(screen.getByText('Needs Work')).toBeInTheDocument();
  });

  it('should show Poor label when showLabel is true and score < 40', () => {
    render(<SEOScoreRing score={30} showLabel />);
    expect(screen.getByText('Poor')).toBeInTheDocument();
  });

  it('should not show label when showLabel is false (default)', () => {
    render(<SEOScoreRing score={85} />);
    expect(screen.queryByText('Excellent')).not.toBeInTheDocument();
  });

  it('should have two circles - background and progress', () => {
    const { container } = render(<SEOScoreRing score={50} />);
    const circles = container.querySelectorAll('circle');
    expect(circles).toHaveLength(2);
  });

  it('should apply rotation transform to svg', () => {
    const { container } = render(<SEOScoreRing score={50} />);
    const svg = container.querySelector('svg');
    // The class uses -rotate-90 (negative)
    expect(svg?.className.baseVal || svg?.getAttribute('class')).toContain('rotate');
  });
});
