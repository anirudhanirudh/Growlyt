/**
 * PostComposer Component Tests
 */
import { describe, it, expect, vi } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import type { SocialAccount } from '@/types/distribution';

// Mock framer-motion
vi.mock('framer-motion', () => ({
  motion: {
    div: ({
      children,
      ...props
    }: { children: React.ReactNode; [key: string]: unknown }) => <div {...props}>{children}</div>,
    textarea: ({
      children,
      ...props
    }: { children?: React.ReactNode; [key: string]: unknown }) => <textarea {...props}>{children}</textarea>,
  },
  AnimatePresence: ({ children }: { children: React.ReactNode }) => <>{children}</>,
}));

const createMockAccount = (overrides?: Partial<SocialAccount>): SocialAccount => ({
  id: 'account-1',
  platform: 'linkedin',
  accountType: 'personal',
  accountId: 'linkedin_123',
  accountName: 'Test LinkedIn Account',
  accountHandle: '@testaccount',
  profileImageUrl: 'https://example.com/avatar.jpg',
  isActive: true,
  followerCount: 5000,
  scopes: ['read', 'write'],
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
  ...overrides,
});

// Platform character limits
const PLATFORM_LIMITS: Record<string, number> = {
  twitter: 280,
  linkedin: 3000,
  facebook: 63206,
  instagram: 2200,
};

// Simple PostComposer component for testing
const PostComposer = ({
  accounts,
  selectedAccountId,
  onAccountChange,
  content,
  onContentChange,
  onPublish,
  onSchedule,
  isPublishing = false,
}: {
  accounts: SocialAccount[];
  selectedAccountId?: string;
  onAccountChange?: (accountId: string) => void;
  content: string;
  onContentChange: (content: string) => void;
  onPublish?: () => void;
  onSchedule?: (date: Date) => void;
  isPublishing?: boolean;
}) => {
  const selectedAccount = accounts.find(a => a.id === selectedAccountId);
  const characterLimit = selectedAccount ? PLATFORM_LIMITS[selectedAccount.platform] : 3000;
  const charactersRemaining = characterLimit - content.length;
  const isOverLimit = charactersRemaining < 0;

  return (
    <div className="post-composer" data-testid="post-composer">
      <div className="account-selector">
        <label htmlFor="account-select">Select Account</label>
        <select
          id="account-select"
          data-testid="account-select"
          value={selectedAccountId || ''}
          onChange={(e) => onAccountChange?.(e.target.value)}
        >
          <option value="">Select an account</option>
          {accounts.map((account) => (
            <option key={account.id} value={account.id}>
              {account.accountName} ({account.platform})
            </option>
          ))}
        </select>
      </div>

      <div className="content-editor">
        <textarea
          data-testid="content-textarea"
          value={content}
          onChange={(e) => onContentChange(e.target.value)}
          placeholder="What would you like to share?"
          disabled={isPublishing}
          maxLength={characterLimit + 100} // Allow some overflow to show error
        />
        <div className="character-count" data-testid="character-count">
          <span className={isOverLimit ? 'error' : ''}>
            {charactersRemaining} characters remaining
          </span>
        </div>
        {isOverLimit && (
          <span data-testid="over-limit-warning" className="error">
            Content exceeds {selectedAccount?.platform} character limit
          </span>
        )}
      </div>

      <div className="preview">
        {selectedAccount && (
          <div className="account-preview" data-testid="account-preview">
            <img
              src={selectedAccount.profileImageUrl}
              alt={selectedAccount.accountName}
              data-testid="account-avatar"
            />
            <span data-testid="preview-account-name">{selectedAccount.accountName}</span>
            <span data-testid="preview-platform">{selectedAccount.platform}</span>
          </div>
        )}
        <div className="content-preview" data-testid="content-preview">
          {content || 'Your post preview will appear here'}
        </div>
      </div>

      <div className="actions">
        <button
          onClick={onPublish}
          disabled={isPublishing || !selectedAccountId || !content || isOverLimit}
          data-testid="publish-button"
        >
          {isPublishing ? 'Publishing...' : 'Publish Now'}
        </button>
        <button
          onClick={() => onSchedule?.(new Date())}
          disabled={isPublishing || !selectedAccountId || !content || isOverLimit}
          data-testid="schedule-button"
        >
          Schedule
        </button>
      </div>
    </div>
  );
};

describe('PostComposer', () => {
  const mockAccounts = [
    createMockAccount({ id: 'account-1', platform: 'linkedin' }),
    createMockAccount({ id: 'account-2', platform: 'twitter', accountName: 'Test Twitter' }),
    createMockAccount({ id: 'account-3', platform: 'facebook', accountName: 'Test Facebook' }),
  ];

  it('should render account selector with available accounts', () => {
    render(
      <PostComposer
        accounts={mockAccounts}
        content=""
        onContentChange={vi.fn()}
      />
    );

    const select = screen.getByTestId('account-select');
    expect(select).toBeInTheDocument();

    // Check options
    expect(screen.getByText('Test LinkedIn Account (linkedin)')).toBeInTheDocument();
    expect(screen.getByText('Test Twitter (twitter)')).toBeInTheDocument();
  });

  it('should call onAccountChange when account selected', () => {
    const handleAccountChange = vi.fn();
    render(
      <PostComposer
        accounts={mockAccounts}
        content=""
        onContentChange={vi.fn()}
        onAccountChange={handleAccountChange}
      />
    );

    fireEvent.change(screen.getByTestId('account-select'), { target: { value: 'account-2' } });
    expect(handleAccountChange).toHaveBeenCalledWith('account-2');
  });

  it('should render content textarea', () => {
    render(
      <PostComposer
        accounts={mockAccounts}
        content="Test content"
        onContentChange={vi.fn()}
      />
    );

    const textarea = screen.getByTestId('content-textarea');
    expect(textarea).toHaveValue('Test content');
  });

  it('should call onContentChange when typing', () => {
    const handleContentChange = vi.fn();
    render(
      <PostComposer
        accounts={mockAccounts}
        content=""
        onContentChange={handleContentChange}
      />
    );

    fireEvent.change(screen.getByTestId('content-textarea'), { target: { value: 'New content' } });
    expect(handleContentChange).toHaveBeenCalledWith('New content');
  });

  it('should display character count for LinkedIn', () => {
    render(
      <PostComposer
        accounts={mockAccounts}
        selectedAccountId="account-1"
        content="Hello world"
        onContentChange={vi.fn()}
      />
    );

    // LinkedIn limit is 3000
    expect(screen.getByTestId('character-count')).toHaveTextContent('2989 characters remaining');
  });

  it('should display character count for Twitter', () => {
    render(
      <PostComposer
        accounts={mockAccounts}
        selectedAccountId="account-2"
        content="Hello world"
        onContentChange={vi.fn()}
      />
    );

    // Twitter limit is 280
    expect(screen.getByTestId('character-count')).toHaveTextContent('269 characters remaining');
  });

  it('should show warning when content exceeds Twitter limit', () => {
    const longContent = 'A'.repeat(300); // Exceeds 280 limit
    render(
      <PostComposer
        accounts={mockAccounts}
        selectedAccountId="account-2"
        content={longContent}
        onContentChange={vi.fn()}
      />
    );

    expect(screen.getByTestId('over-limit-warning')).toBeInTheDocument();
    expect(screen.getByTestId('over-limit-warning')).toHaveTextContent('exceeds twitter character limit');
  });

  it('should show account preview when account selected', () => {
    render(
      <PostComposer
        accounts={mockAccounts}
        selectedAccountId="account-1"
        content="Test"
        onContentChange={vi.fn()}
      />
    );

    expect(screen.getByTestId('account-preview')).toBeInTheDocument();
    expect(screen.getByTestId('preview-account-name')).toHaveTextContent('Test LinkedIn Account');
    expect(screen.getByTestId('preview-platform')).toHaveTextContent('linkedin');
  });

  it('should show content in preview', () => {
    render(
      <PostComposer
        accounts={mockAccounts}
        selectedAccountId="account-1"
        content="This is my post content"
        onContentChange={vi.fn()}
      />
    );

    expect(screen.getByTestId('content-preview')).toHaveTextContent('This is my post content');
  });

  it('should disable publish button when no account selected', () => {
    render(
      <PostComposer
        accounts={mockAccounts}
        content="Test"
        onContentChange={vi.fn()}
        onPublish={vi.fn()}
      />
    );

    expect(screen.getByTestId('publish-button')).toBeDisabled();
  });

  it('should disable publish button when content is empty', () => {
    render(
      <PostComposer
        accounts={mockAccounts}
        selectedAccountId="account-1"
        content=""
        onContentChange={vi.fn()}
        onPublish={vi.fn()}
      />
    );

    expect(screen.getByTestId('publish-button')).toBeDisabled();
  });

  it('should disable publish button when over character limit', () => {
    const longContent = 'A'.repeat(300);
    render(
      <PostComposer
        accounts={mockAccounts}
        selectedAccountId="account-2"
        content={longContent}
        onContentChange={vi.fn()}
        onPublish={vi.fn()}
      />
    );

    expect(screen.getByTestId('publish-button')).toBeDisabled();
  });

  it('should enable publish button when valid', () => {
    render(
      <PostComposer
        accounts={mockAccounts}
        selectedAccountId="account-1"
        content="Valid content"
        onContentChange={vi.fn()}
        onPublish={vi.fn()}
      />
    );

    expect(screen.getByTestId('publish-button')).not.toBeDisabled();
  });

  it('should call onPublish when publish button clicked', () => {
    const handlePublish = vi.fn();
    render(
      <PostComposer
        accounts={mockAccounts}
        selectedAccountId="account-1"
        content="Valid content"
        onContentChange={vi.fn()}
        onPublish={handlePublish}
      />
    );

    fireEvent.click(screen.getByTestId('publish-button'));
    expect(handlePublish).toHaveBeenCalled();
  });

  it('should call onSchedule when schedule button clicked', () => {
    const handleSchedule = vi.fn();
    render(
      <PostComposer
        accounts={mockAccounts}
        selectedAccountId="account-1"
        content="Valid content"
        onContentChange={vi.fn()}
        onSchedule={handleSchedule}
      />
    );

    fireEvent.click(screen.getByTestId('schedule-button'));
    expect(handleSchedule).toHaveBeenCalled();
  });

  it('should show loading state when publishing', () => {
    render(
      <PostComposer
        accounts={mockAccounts}
        selectedAccountId="account-1"
        content="Valid content"
        onContentChange={vi.fn()}
        onPublish={vi.fn()}
        isPublishing={true}
      />
    );

    expect(screen.getByTestId('publish-button')).toHaveTextContent('Publishing...');
    expect(screen.getByTestId('publish-button')).toBeDisabled();
  });

  it('should disable textarea when publishing', () => {
    render(
      <PostComposer
        accounts={mockAccounts}
        selectedAccountId="account-1"
        content="Valid content"
        onContentChange={vi.fn()}
        isPublishing={true}
      />
    );

    expect(screen.getByTestId('content-textarea')).toBeDisabled();
  });
});
