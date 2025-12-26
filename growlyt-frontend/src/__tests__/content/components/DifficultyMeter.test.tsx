/**
 * DifficultyMeter Component Tests
 */
import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { DifficultyMeter } from '@/components/content/shared/DifficultyMeter';

describe('DifficultyMeter', () => {
  it('should render the difficulty value', () => {
    render(<DifficultyMeter value={45} />);
    expect(screen.getByText('45')).toBeInTheDocument();
  });

  it('should show Easy label for low difficulty (0-30)', () => {
    render(<DifficultyMeter value={25} showLabel />);
    expect(screen.getByText('Easy')).toBeInTheDocument();
  });

  it('should show Medium label for medium difficulty (31-50)', () => {
    render(<DifficultyMeter value={40} showLabel />);
    expect(screen.getByText('Medium')).toBeInTheDocument();
  });

  it('should show Hard label for high difficulty (51-70)', () => {
    render(<DifficultyMeter value={65} showLabel />);
    expect(screen.getByText('Hard')).toBeInTheDocument();
  });

  it('should show Very Hard label for very high difficulty (71+)', () => {
    render(<DifficultyMeter value={85} showLabel />);
    expect(screen.getByText('Very Hard')).toBeInTheDocument();
  });

  it('should render with green color for easy difficulty', () => {
    const { container } = render(<DifficultyMeter value={20} />);
    const progressBar = container.querySelector('.bg-emerald-500');
    expect(progressBar).toBeInTheDocument();
  });

  it('should render with amber color for medium difficulty', () => {
    const { container } = render(<DifficultyMeter value={40} />);
    const progressBar = container.querySelector('.bg-amber-500');
    expect(progressBar).toBeInTheDocument();
  });

  it('should render with orange color for hard difficulty', () => {
    const { container } = render(<DifficultyMeter value={65} />);
    const progressBar = container.querySelector('.bg-orange-500');
    expect(progressBar).toBeInTheDocument();
  });

  it('should render with red color for very hard difficulty', () => {
    const { container } = render(<DifficultyMeter value={85} />);
    const progressBar = container.querySelector('.bg-red-500');
    expect(progressBar).toBeInTheDocument();
  });

  it('should not show label when showLabel is false (default)', () => {
    render(<DifficultyMeter value={50} />);
    expect(screen.queryByText('Medium')).not.toBeInTheDocument();
  });

  it('should handle edge case of 0 difficulty', () => {
    render(<DifficultyMeter value={0} showLabel />);
    expect(screen.getByText('0')).toBeInTheDocument();
    expect(screen.getByText('Easy')).toBeInTheDocument();
  });

  it('should handle edge case of 100 difficulty', () => {
    render(<DifficultyMeter value={100} showLabel />);
    expect(screen.getByText('100')).toBeInTheDocument();
    expect(screen.getByText('Very Hard')).toBeInTheDocument();
  });

  it('should apply correct width percentage to progress bar', () => {
    const { container } = render(<DifficultyMeter value={50} />);
    const progressBar = container.querySelector('[style*="width"]');
    expect(progressBar).toHaveStyle({ width: '50%' });
  });

  it('should render with small size when size is sm', () => {
    const { container } = render(<DifficultyMeter value={50} size="sm" />);
    const bar = container.querySelector('.h-1');
    expect(bar).toBeInTheDocument();
  });

  it('should render with default size when size is default', () => {
    const { container } = render(<DifficultyMeter value={50} size="default" />);
    // Default uses h-1.5 class (the .5 becomes escaped in selector)
    const bar = container.querySelector('[class*="h-1.5"]');
    expect(bar).toBeInTheDocument();
  });

  it('should render with large size when size is lg', () => {
    const { container } = render(<DifficultyMeter value={50} size="lg" />);
    const bar = container.querySelector('.h-2');
    expect(bar).toBeInTheDocument();
  });
});
