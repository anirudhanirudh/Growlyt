/**
 * KeywordStatsCards Component Tests
 */
import { describe, it, expect, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import { KeywordStatsCards } from '@/components/content/keywords/KeywordStatsCards';
import type { Keyword, KeywordCluster } from '@/types/content';

// Mock framer-motion to avoid animation issues in tests
vi.mock('framer-motion', () => ({
  motion: {
    div: ({ children, ...props }: { children: React.ReactNode; [key: string]: unknown }) => {
      const { initial, animate, transition, exit, whileHover, ...rest } = props as { [key: string]: unknown };
      return <div {...rest}>{children}</div>;
    },
  },
}));

// Mock data factories
const createMockKeyword = (overrides?: Partial<Keyword>): Keyword => ({
  id: 'kw-1',
  keyword: 'startup bookkeeping',
  searchVolume: 2400,
  keywordDifficulty: 28,
  cpc: 12.50,
  searchIntent: 'INFORMATIONAL',
  trend: 'UP',
  serpFeatures: [],
  priority: 'QUICK_WIN',
  isTracked: false,
  source: 'SEED',
  organizationId: 'org-1',
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
  ...overrides,
});

const createMockCluster = (overrides?: Partial<KeywordCluster>): KeywordCluster => ({
  id: 'cluster-1',
  name: 'Startup Accounting',
  slug: 'startup-accounting',
  totalSearchVolume: 8500,
  averageDifficulty: 32,
  keywordCount: 15,
  contentCoverage: 60,
  articlesPublished: 9,
  articlesInProgress: 2,
  status: 'ACTIVE',
  organizationId: 'org-1',
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
  ...overrides,
});

describe('KeywordStatsCards', () => {
  it('should render all stat card labels', () => {
    const keywords = [createMockKeyword()];
    const clusters = [createMockCluster()];

    render(
      <KeywordStatsCards
        keywords={keywords}
        clusters={clusters}
        isLoading={false}
      />
    );

    expect(screen.getByText('Total Keywords')).toBeInTheDocument();
    expect(screen.getByText('Total Volume')).toBeInTheDocument();
    expect(screen.getByText('Quick Wins')).toBeInTheDocument();
    expect(screen.getByText('Tracked')).toBeInTheDocument();
    expect(screen.getByText('Clusters')).toBeInTheDocument();
    expect(screen.getByText('Top 10 Rankings')).toBeInTheDocument();
  });

  it('should show loading skeletons when isLoading is true', () => {
    const { container } = render(
      <KeywordStatsCards
        keywords={[]}
        clusters={[]}
        isLoading={true}
      />
    );

    // Should have Skeleton components
    const skeletons = container.querySelectorAll('[class*="animate-pulse"]');
    expect(skeletons.length).toBeGreaterThan(0);
  });

  it('should handle empty data gracefully', () => {
    render(
      <KeywordStatsCards
        keywords={[]}
        clusters={[]}
        isLoading={false}
      />
    );

    // Should show 0 for stats - there are multiple zeros
    const zeros = screen.getAllByText('0');
    expect(zeros.length).toBeGreaterThan(0);
  });

  it('should count clusters correctly', () => {
    const clusters = [
      createMockCluster({ id: 'c-1' }),
      createMockCluster({ id: 'c-2' }),
      createMockCluster({ id: 'c-3' }),
    ];

    render(
      <KeywordStatsCards
        keywords={[]}
        clusters={clusters}
        isLoading={false}
      />
    );

    // Cluster count should be 3
    expect(screen.getByText('3')).toBeInTheDocument();
  });

  it('should count quick win keywords correctly', () => {
    const keywords = [
      createMockKeyword({ id: 'kw-1', priority: 'QUICK_WIN' }),
      createMockKeyword({ id: 'kw-2', priority: 'QUICK_WIN' }),
      createMockKeyword({ id: 'kw-3', priority: 'AUTHORITY_BUILDER' }),
    ];

    render(
      <KeywordStatsCards
        keywords={keywords}
        clusters={[]}
        isLoading={false}
      />
    );

    // Quick wins should be 2
    expect(screen.getByText('2')).toBeInTheDocument();
  });

  it('should count tracked keywords correctly', () => {
    const keywords = [
      createMockKeyword({ id: 'kw-1', isTracked: true }),
      createMockKeyword({ id: 'kw-2', isTracked: false }),
      createMockKeyword({ id: 'kw-3', isTracked: true }),
    ];

    render(
      <KeywordStatsCards
        keywords={keywords}
        clusters={[]}
        isLoading={false}
      />
    );

    // Tracked count should be 2
    expect(screen.getByText('2')).toBeInTheDocument();
  });

  it('should display keywords count', () => {
    const keywords = [
      createMockKeyword({ id: 'kw-1' }),
      createMockKeyword({ id: 'kw-2' }),
      createMockKeyword({ id: 'kw-3' }),
      createMockKeyword({ id: 'kw-4' }),
    ];

    render(
      <KeywordStatsCards
        keywords={keywords}
        clusters={[]}
        isLoading={false}
      />
    );

    // Total keywords should appear somewhere (there may be multiple 4s)
    const fours = screen.getAllByText('4');
    expect(fours.length).toBeGreaterThan(0);
  });

  it('should format large search volumes with K suffix', () => {
    const keywords = [
      createMockKeyword({ searchVolume: 5000 }),
    ];

    render(
      <KeywordStatsCards
        keywords={keywords}
        clusters={[]}
        isLoading={false}
      />
    );

    // Total volume should be 5.0K (formatNumber includes 1 decimal)
    expect(screen.getByText('5.0K')).toBeInTheDocument();
  });

  it('should render six stat cards', () => {
    const { container } = render(
      <KeywordStatsCards
        keywords={[createMockKeyword()]}
        clusters={[createMockCluster()]}
        isLoading={false}
      />
    );

    // Should have 6 cards (using Card component)
    const cards = container.querySelectorAll('[class*="rounded-lg"]');
    expect(cards.length).toBeGreaterThanOrEqual(6);
  });
});
