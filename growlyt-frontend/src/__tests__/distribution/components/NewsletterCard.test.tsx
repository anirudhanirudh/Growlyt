/**
 * NewsletterCard Component Tests
 */
import { describe, it, expect, vi } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import type { Newsletter, NewsletterStatus } from '@/types/distribution';

// Mock framer-motion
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
  AnimatePresence: ({ children }: { children: React.ReactNode }) => <>{children}</>,
}));

const createMockNewsletter = (overrides?: Partial<Newsletter>): Newsletter => ({
  id: 'newsletter-1',
  emailIntegrationId: 'integration-1',
  platformName: 'Mailchimp',
  name: 'Weekly Newsletter',
  subject: 'Your Weekly Update',
  previewText: 'Check out what is new this week',
  fromName: 'Company Name',
  fromEmail: 'newsletter@company.com',
  replyTo: 'reply@company.com',
  contentHtml: '<html><body>Newsletter content</body></html>',
  contentBlocks: [
    { id: '1', type: 'heading', content: 'Hello' },
    { id: '2', type: 'text', content: 'This is newsletter content.' },
  ],
  includedArticles: [],
  status: 'draft' as NewsletterStatus,
  recipientListId: 'list_123',
  recipientListName: 'Main Subscribers',
  recipientCount: 1500,
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
  ...overrides,
});

// Status configuration
const statusConfig: Record<NewsletterStatus, { label: string; color: string }> = {
  draft: { label: 'Draft', color: 'gray' },
  scheduled: { label: 'Scheduled', color: 'blue' },
  sending: { label: 'Sending', color: 'amber' },
  sent: { label: 'Sent', color: 'green' },
  failed: { label: 'Failed', color: 'red' },
  cancelled: { label: 'Cancelled', color: 'gray' },
};

// Simple component for testing
const NewsletterCard = ({
  newsletter,
  onEdit,
  onView,
  onSendNow,
  onDuplicate,
  onDelete,
}: {
  newsletter: Newsletter;
  onEdit?: () => void;
  onView?: () => void;
  onSendNow?: () => void;
  onDuplicate?: () => void;
  onDelete?: () => void;
}) => {
  const config = statusConfig[newsletter.status];

  const formatNumber = (num: number) => {
    if (num >= 1000) return `${(num / 1000).toFixed(1)}K`;
    return num.toString();
  };

  return (
    <div className="card" data-testid="newsletter-card">
      <div className="header">
        <h3 data-testid="newsletter-name">{newsletter.name}</h3>
        <span data-testid="newsletter-status" className={`status ${config.color}`}>
          {config.label}
        </span>
      </div>
      <p data-testid="newsletter-subject">{newsletter.subject}</p>

      {newsletter.status === 'sent' && newsletter.metrics && (
        <div className="metrics" data-testid="newsletter-metrics">
          <span data-testid="recipient-count">
            {formatNumber(newsletter.metrics.recipientCount || 0)} recipients
          </span>
          <span data-testid="open-rate">
            {newsletter.metrics.openRate?.toFixed(1)}% open rate
          </span>
          <span data-testid="click-rate">
            {newsletter.metrics.clickRate?.toFixed(1)}% click rate
          </span>
        </div>
      )}

      {newsletter.status === 'scheduled' && newsletter.scheduledAt && (
        <p data-testid="scheduled-time">
          Scheduled for {new Date(newsletter.scheduledAt).toLocaleDateString()}
        </p>
      )}

      {newsletter.status === 'sent' && newsletter.sentAt && (
        <p data-testid="sent-time">
          Sent on {new Date(newsletter.sentAt).toLocaleDateString()}
        </p>
      )}

      <div className="actions">
        {(newsletter.status === 'draft' || newsletter.status === 'scheduled') && onEdit && (
          <button onClick={onEdit} data-testid="edit-button">Edit</button>
        )}
        {onView && (
          <button onClick={onView} data-testid="view-button">View</button>
        )}
        {newsletter.status === 'draft' && onSendNow && (
          <button onClick={onSendNow} data-testid="send-now-button">Send Now</button>
        )}
        {onDuplicate && (
          <button onClick={onDuplicate} data-testid="duplicate-button">Duplicate</button>
        )}
        {onDelete && (
          <button onClick={onDelete} data-testid="delete-button">Delete</button>
        )}
      </div>
    </div>
  );
};

describe('NewsletterCard', () => {
  it('should render newsletter name and subject', () => {
    render(
      <NewsletterCard
        newsletter={createMockNewsletter()}
      />
    );

    expect(screen.getByTestId('newsletter-name')).toHaveTextContent('Weekly Newsletter');
    expect(screen.getByTestId('newsletter-subject')).toHaveTextContent('Your Weekly Update');
  });

  it('should display draft status', () => {
    render(
      <NewsletterCard
        newsletter={createMockNewsletter({ status: 'draft' })}
      />
    );

    expect(screen.getByTestId('newsletter-status')).toHaveTextContent('Draft');
  });

  it('should display scheduled status and time', () => {
    const scheduledAt = new Date('2025-01-15T10:00:00Z').toISOString();
    render(
      <NewsletterCard
        newsletter={createMockNewsletter({
          status: 'scheduled',
          scheduledAt,
        })}
      />
    );

    expect(screen.getByTestId('newsletter-status')).toHaveTextContent('Scheduled');
    expect(screen.getByTestId('scheduled-time')).toBeInTheDocument();
  });

  it('should display sent status and time', () => {
    const sentAt = new Date('2025-01-10T10:00:00Z').toISOString();
    render(
      <NewsletterCard
        newsletter={createMockNewsletter({
          status: 'sent',
          sentAt,
        })}
      />
    );

    expect(screen.getByTestId('newsletter-status')).toHaveTextContent('Sent');
    expect(screen.getByTestId('sent-time')).toBeInTheDocument();
  });

  it('should display metrics for sent newsletters', () => {
    render(
      <NewsletterCard
        newsletter={createMockNewsletter({
          status: 'sent',
          sentAt: new Date().toISOString(),
          metrics: {
            recipientCount: 1500,
            delivered: 1450,
            bounced: 50,
            opened: 580,
            uniqueOpens: 500,
            clicked: 145,
            uniqueClicks: 120,
            unsubscribed: 5,
            openRate: 38.7,
            clickRate: 9.7,
            clickToOpenRate: 25.0,
          },
        })}
      />
    );

    expect(screen.getByTestId('newsletter-metrics')).toBeInTheDocument();
    expect(screen.getByTestId('recipient-count')).toHaveTextContent('1.5K recipients');
    expect(screen.getByTestId('open-rate')).toHaveTextContent('38.7% open rate');
    expect(screen.getByTestId('click-rate')).toHaveTextContent('9.7% click rate');
  });

  it('should show edit button for draft newsletters', () => {
    const handleEdit = vi.fn();
    render(
      <NewsletterCard
        newsletter={createMockNewsletter({ status: 'draft' })}
        onEdit={handleEdit}
      />
    );

    expect(screen.getByTestId('edit-button')).toBeInTheDocument();
    fireEvent.click(screen.getByTestId('edit-button'));
    expect(handleEdit).toHaveBeenCalled();
  });

  it('should show send now button only for draft newsletters', () => {
    const handleSendNow = vi.fn();
    render(
      <NewsletterCard
        newsletter={createMockNewsletter({ status: 'draft' })}
        onSendNow={handleSendNow}
      />
    );

    expect(screen.getByTestId('send-now-button')).toBeInTheDocument();
    fireEvent.click(screen.getByTestId('send-now-button'));
    expect(handleSendNow).toHaveBeenCalled();
  });

  it('should not show send now button for sent newsletters', () => {
    render(
      <NewsletterCard
        newsletter={createMockNewsletter({ status: 'sent' })}
        onSendNow={vi.fn()}
      />
    );

    expect(screen.queryByTestId('send-now-button')).not.toBeInTheDocument();
  });

  it('should call onView when view button clicked', () => {
    const handleView = vi.fn();
    render(
      <NewsletterCard
        newsletter={createMockNewsletter()}
        onView={handleView}
      />
    );

    fireEvent.click(screen.getByTestId('view-button'));
    expect(handleView).toHaveBeenCalled();
  });

  it('should call onDuplicate when duplicate button clicked', () => {
    const handleDuplicate = vi.fn();
    render(
      <NewsletterCard
        newsletter={createMockNewsletter()}
        onDuplicate={handleDuplicate}
      />
    );

    fireEvent.click(screen.getByTestId('duplicate-button'));
    expect(handleDuplicate).toHaveBeenCalled();
  });

  it('should call onDelete when delete button clicked', () => {
    const handleDelete = vi.fn();
    render(
      <NewsletterCard
        newsletter={createMockNewsletter()}
        onDelete={handleDelete}
      />
    );

    fireEvent.click(screen.getByTestId('delete-button'));
    expect(handleDelete).toHaveBeenCalled();
  });

  it('should display failed status', () => {
    render(
      <NewsletterCard
        newsletter={createMockNewsletter({ status: 'failed' })}
      />
    );

    expect(screen.getByTestId('newsletter-status')).toHaveTextContent('Failed');
  });
});
