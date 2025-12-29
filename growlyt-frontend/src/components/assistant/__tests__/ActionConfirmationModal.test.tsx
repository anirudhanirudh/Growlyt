import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { ActionConfirmationModal } from '../ActionConfirmationModal';
import type { PendingAction } from '@/types/assistant';

// Mock framer-motion
jest.mock('framer-motion', () => ({
  motion: {
    div: ({ children, ...props }: any) => <div {...props}>{children}</div>,
  },
  AnimatePresence: ({ children }: any) => <>{children}</>,
}));

describe('ActionConfirmationModal', () => {
  const mockAction: PendingAction = {
    id: 'action-1',
    actionType: 'publish_content',
    description: 'Publish the blog post "SEO Best Practices 2024"',
    riskLevel: 'high',
    status: 'pending',
    parameters: {
      contentId: 'content-123',
      title: 'SEO Best Practices 2024',
      scheduledTime: '2024-01-15T10:00:00Z',
    },
    createdAt: '2024-01-10T12:00:00Z',
    conversationId: 'conv-1',
    messageId: 'msg-1',
  };

  const defaultProps = {
    action: mockAction,
    isOpen: true,
    onConfirm: jest.fn(),
    onCancel: jest.fn(),
    onClose: jest.fn(),
    isConfirming: false,
    isCancelling: false,
  };

  beforeEach(() => {
    jest.clearAllMocks();
  });

  describe('Rendering', () => {
    it('should render modal when open', () => {
      render(<ActionConfirmationModal {...defaultProps} />);

      expect(screen.getByText('Confirm Action')).toBeInTheDocument();
      expect(screen.getByText(/publish_content/i)).toBeInTheDocument();
    });

    it('should display action description', () => {
      render(<ActionConfirmationModal {...defaultProps} />);

      expect(screen.getByText(/Publish the blog post/)).toBeInTheDocument();
    });

    it('should display risk level badge for high risk', () => {
      render(<ActionConfirmationModal {...defaultProps} />);

      expect(screen.getByText('high risk')).toBeInTheDocument();
    });

    it('should display medium risk badge', () => {
      const mediumRiskAction = { ...mockAction, riskLevel: 'medium' as const };
      render(<ActionConfirmationModal {...defaultProps} action={mediumRiskAction} />);

      expect(screen.getByText('medium risk')).toBeInTheDocument();
    });

    it('should display low risk badge', () => {
      const lowRiskAction = { ...mockAction, riskLevel: 'low' as const };
      render(<ActionConfirmationModal {...defaultProps} action={lowRiskAction} />);

      expect(screen.getByText('low risk')).toBeInTheDocument();
    });

    it('should display action parameters', () => {
      render(<ActionConfirmationModal {...defaultProps} />);

      expect(screen.getByText('contentId')).toBeInTheDocument();
      expect(screen.getByText('title')).toBeInTheDocument();
    });

    it('should not render when closed', () => {
      render(<ActionConfirmationModal {...defaultProps} isOpen={false} />);

      expect(screen.queryByText('Confirm Action')).not.toBeInTheDocument();
    });

    it('should not render when no action provided', () => {
      render(<ActionConfirmationModal {...defaultProps} action={null as any} isOpen={true} />);

      expect(screen.queryByText('Confirm Action')).not.toBeInTheDocument();
    });
  });

  describe('User Interactions', () => {
    it('should call onConfirm when confirm button clicked', async () => {
      const user = userEvent.setup();
      render(<ActionConfirmationModal {...defaultProps} />);

      const confirmButton = screen.getByRole('button', { name: /confirm/i });
      await user.click(confirmButton);

      expect(defaultProps.onConfirm).toHaveBeenCalledWith(mockAction.parameters);
    });

    it('should call onCancel when cancel button clicked', async () => {
      const user = userEvent.setup();
      render(<ActionConfirmationModal {...defaultProps} />);

      const cancelButton = screen.getByRole('button', { name: /cancel action/i });
      await user.click(cancelButton);

      expect(defaultProps.onCancel).toHaveBeenCalled();
    });

    it('should call onClose when X button clicked', async () => {
      const user = userEvent.setup();
      render(<ActionConfirmationModal {...defaultProps} />);

      const closeButton = screen.getByRole('button', { name: /close/i });
      await user.click(closeButton);

      expect(defaultProps.onClose).toHaveBeenCalled();
    });

    it('should allow parameter editing', async () => {
      const user = userEvent.setup();
      render(<ActionConfirmationModal {...defaultProps} />);

      // Find the title input
      const titleInput = screen.getByDisplayValue('SEO Best Practices 2024');
      await user.clear(titleInput);
      await user.type(titleInput, 'Updated Title');

      // Confirm with modified parameters
      const confirmButton = screen.getByRole('button', { name: /confirm/i });
      await user.click(confirmButton);

      expect(defaultProps.onConfirm).toHaveBeenCalledWith(
        expect.objectContaining({
          title: 'Updated Title',
        })
      );
    });
  });

  describe('Loading States', () => {
    it('should show loading spinner when confirming', () => {
      render(<ActionConfirmationModal {...defaultProps} isConfirming={true} />);

      expect(screen.getByText(/confirming/i)).toBeInTheDocument();
    });

    it('should show loading spinner when cancelling', () => {
      render(<ActionConfirmationModal {...defaultProps} isCancelling={true} />);

      expect(screen.getByText(/cancelling/i)).toBeInTheDocument();
    });

    it('should disable buttons when confirming', () => {
      render(<ActionConfirmationModal {...defaultProps} isConfirming={true} />);

      const confirmButton = screen.getByRole('button', { name: /confirming/i });
      expect(confirmButton).toBeDisabled();
    });

    it('should disable buttons when cancelling', () => {
      render(<ActionConfirmationModal {...defaultProps} isCancelling={true} />);

      const cancelButton = screen.getByRole('button', { name: /cancelling/i });
      expect(cancelButton).toBeDisabled();
    });
  });

  describe('Risk Level Styling', () => {
    it('should apply warning styling for high risk actions', () => {
      render(<ActionConfirmationModal {...defaultProps} />);

      const riskBadge = screen.getByText('high risk');
      expect(riskBadge).toHaveClass('bg-red-100');
    });

    it('should show warning message for high risk actions', () => {
      render(<ActionConfirmationModal {...defaultProps} />);

      expect(screen.getByText(/this action cannot be undone/i)).toBeInTheDocument();
    });
  });

  describe('Accessibility', () => {
    it('should have proper dialog role', () => {
      render(<ActionConfirmationModal {...defaultProps} />);

      expect(screen.getByRole('dialog')).toBeInTheDocument();
    });

    it('should have accessible button labels', () => {
      render(<ActionConfirmationModal {...defaultProps} />);

      expect(screen.getByRole('button', { name: /confirm/i })).toBeInTheDocument();
      expect(screen.getByRole('button', { name: /cancel/i })).toBeInTheDocument();
    });
  });
});
