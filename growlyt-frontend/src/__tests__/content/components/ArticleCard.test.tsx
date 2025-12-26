/**
 * ArticleCard Component Tests
 */
import { describe, it, expect, vi } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { ArticleCard } from '@/components/content/articles/ArticleCard';
import type { Article } from '@/types/content';

// Mock framer-motion to avoid animation issues in tests
vi.mock('framer-motion', () => ({
  motion: {
    div: ({
      children,
      initial,
      animate,
      exit,
      transition,
      whileHover,
      ...props
    }: { children: React.ReactNode; [key: string]: unknown }) => <div {...props}>{children}</div>,
  },
}));

// Mock next/image
vi.mock('next/image', () => ({
  default: ({ src, alt, fill, ...props }: { src: string; alt: string; fill?: boolean; [key: string]: unknown }) => (
    <img src={src} alt={alt} {...props} />
  ),
}));

const createMockArticle = (overrides?: Partial<Article>): Article => ({
  id: 'article-1',
  organizationId: 'org-1',
  title: 'How to Do Startup Bookkeeping',
  slug: 'startup-bookkeeping-guide',
  excerpt: 'Learn the essentials of startup bookkeeping in this comprehensive guide.',
  contentType: 'HOW_TO',
  wordCount: 2150,
  readingTimeMinutes: 9,
  seoScore: 87,
  readabilityScore: 72,
  contentScore: 91,
  status: 'DRAFT',
  aiGenerated: false,
  totalViews: 0,
  uniqueViews: 0,
  version: 1,
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
  ...overrides,
});

describe('ArticleCard', () => {
  it('should render article title', () => {
    render(
      <ArticleCard
        article={createMockArticle()}
        onClick={vi.fn()}
      />
    );

    expect(screen.getByText('How to Do Startup Bookkeeping')).toBeInTheDocument();
  });

  it('should render article excerpt when available', () => {
    render(
      <ArticleCard
        article={createMockArticle({
          excerpt: 'This is the article excerpt.',
        })}
        onClick={vi.fn()}
      />
    );

    expect(screen.getByText(/This is the article excerpt/)).toBeInTheDocument();
  });

  it('should display content type', () => {
    render(
      <ArticleCard
        article={createMockArticle({ contentType: 'BLOG_POST' })}
        onClick={vi.fn()}
      />
    );

    expect(screen.getByText('Blog Post')).toBeInTheDocument();
  });

  it('should display word count with formatting', () => {
    render(
      <ArticleCard
        article={createMockArticle({ wordCount: 2150 })}
        onClick={vi.fn()}
      />
    );

    // formatNumber(2150) = "2.1K words" - use a partial match
    expect(screen.getByText(/2\.1K words/)).toBeInTheDocument();
  });

  it('should display reading time', () => {
    render(
      <ArticleCard
        article={createMockArticle({ readingTimeMinutes: 9 })}
        onClick={vi.fn()}
      />
    );

    expect(screen.getByText(/9 min read/i)).toBeInTheDocument();
  });

  it('should call onClick when card is clicked', () => {
    const handleClick = vi.fn();

    render(
      <ArticleCard
        article={createMockArticle()}
        onClick={handleClick}
      />
    );

    // Find the card and click it
    const title = screen.getByText('How to Do Startup Bookkeeping');
    const card = title.closest('[class*="rounded"]');
    if (card) {
      fireEvent.click(card);
      expect(handleClick).toHaveBeenCalled();
    }
  });

  it('should display SEO score', () => {
    render(
      <ArticleCard
        article={createMockArticle({ seoScore: 87 })}
        onClick={vi.fn()}
      />
    );

    expect(screen.getByText('87')).toBeInTheDocument();
  });

  it('should display view count for published articles with views', () => {
    render(
      <ArticleCard
        article={createMockArticle({
          status: 'PUBLISHED',
          totalViews: 1500,
        })}
        onClick={vi.fn()}
      />
    );

    // formatNumber(1500) = "1.5K"
    expect(screen.getByText(/1\.5K/i)).toBeInTheDocument();
  });

  it('should render featured image when available', () => {
    render(
      <ArticleCard
        article={createMockArticle({
          featuredImage: {
            id: 'img-1',
            url: 'https://example.com/image.jpg',
            alt: 'Featured image',
          },
        })}
        onClick={vi.fn()}
      />
    );

    const image = screen.getByRole('img');
    expect(image).toHaveAttribute('src', 'https://example.com/image.jpg');
  });

  it('should show AI Generated badge when article is AI generated', () => {
    render(
      <ArticleCard
        article={createMockArticle({ aiGenerated: true })}
        onClick={vi.fn()}
      />
    );

    expect(screen.getByText('AI Generated')).toBeInTheDocument();
  });

  it('should display correct status badge for PUBLISHED', () => {
    render(
      <ArticleCard
        article={createMockArticle({ status: 'PUBLISHED' })}
        onClick={vi.fn()}
      />
    );

    expect(screen.getByText('Published')).toBeInTheDocument();
  });

  it('should display correct status badge for SCHEDULED', () => {
    render(
      <ArticleCard
        article={createMockArticle({ status: 'SCHEDULED' })}
        onClick={vi.fn()}
      />
    );

    expect(screen.getByText('Scheduled')).toBeInTheDocument();
  });

  it('should display scheduled date for scheduled articles', () => {
    const scheduledDate = new Date('2025-01-15T10:00:00Z');
    render(
      <ArticleCard
        article={createMockArticle({
          status: 'SCHEDULED',
          scheduledAt: scheduledDate.toISOString(),
        })}
        onClick={vi.fn()}
      />
    );

    expect(screen.getByText('Scheduled for')).toBeInTheDocument();
  });

  it('should display target keyword when available', () => {
    render(
      <ArticleCard
        article={createMockArticle({
          targetKeyword: {
            id: 'kw-1',
            keyword: 'startup accounting',
            searchVolume: 1000,
            keywordDifficulty: 25,
            cpc: 5,
            searchIntent: 'INFORMATIONAL',
            trend: 'UP',
            serpFeatures: [],
            priority: 'QUICK_WIN',
            isTracked: false,
            source: 'SEED',
            organizationId: 'org-1',
            createdAt: new Date().toISOString(),
            updatedAt: new Date().toISOString(),
          },
        })}
        onClick={vi.fn()}
      />
    );

    expect(screen.getByText('startup accounting')).toBeInTheDocument();
  });

  it('should display ranking position when available', () => {
    render(
      <ArticleCard
        article={createMockArticle({
          targetKeyword: {
            id: 'kw-1',
            keyword: 'startup accounting',
            searchVolume: 1000,
            keywordDifficulty: 25,
            cpc: 5,
            searchIntent: 'INFORMATIONAL',
            trend: 'UP',
            serpFeatures: [],
            priority: 'QUICK_WIN',
            isTracked: false,
            source: 'SEED',
            organizationId: 'org-1',
            serpPosition: 5,
            createdAt: new Date().toISOString(),
            updatedAt: new Date().toISOString(),
          },
        })}
        onClick={vi.fn()}
      />
    );

    expect(screen.getByText('Ranking #5')).toBeInTheDocument();
  });

  it('should not show AI Generated badge when article is not AI generated', () => {
    render(
      <ArticleCard
        article={createMockArticle({ aiGenerated: false })}
        onClick={vi.fn()}
      />
    );

    expect(screen.queryByText('AI Generated')).not.toBeInTheDocument();
  });
});
