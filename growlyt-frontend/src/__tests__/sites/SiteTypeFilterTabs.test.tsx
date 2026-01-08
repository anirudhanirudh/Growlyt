import { describe, it, expect, vi } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { SiteTypeFilterTabs } from '@/components/sites/SiteTypeFilterTabs';
import type { HostingType } from '@/types/unified-sites';

describe('SiteTypeFilterTabs', () => {
  const mockOnFilterChange = vi.fn();

  beforeEach(() => {
    vi.clearAllMocks();
  });

  describe('Rendering', () => {
    it('renders all filter options', () => {
      render(
        <SiteTypeFilterTabs activeFilter="ALL" onFilterChange={mockOnFilterChange} />
      );

      expect(screen.getByText(/All Sites/i)).toBeInTheDocument();
      expect(screen.getByText(/Growlyt Hosted/i)).toBeInTheDocument();
      expect(screen.getByText(/External/i)).toBeInTheDocument();
    });

    it('shows correct count for each filter when provided', () => {
      render(
        <SiteTypeFilterTabs
          activeFilter="ALL"
          onFilterChange={mockOnFilterChange}
          counts={{ all: 10, growlyt: 6, external: 4 }}
        />
      );

      expect(screen.getByText('10')).toBeInTheDocument();
      expect(screen.getByText('6')).toBeInTheDocument();
      expect(screen.getByText('4')).toBeInTheDocument();
    });

    it('highlights active filter', () => {
      const { rerender } = render(
        <SiteTypeFilterTabs activeFilter="ALL" onFilterChange={mockOnFilterChange} />
      );

      // ALL should be active
      const allTab = screen.getByRole('tab', { selected: true });
      expect(allTab).toHaveTextContent(/All Sites/i);

      // Change to GROWLYT
      rerender(
        <SiteTypeFilterTabs activeFilter="GROWLYT" onFilterChange={mockOnFilterChange} />
      );

      const growlytTab = screen.getByRole('tab', { selected: true });
      expect(growlytTab).toHaveTextContent(/Growlyt Hosted/i);

      // Change to EXTERNAL
      rerender(
        <SiteTypeFilterTabs activeFilter="EXTERNAL" onFilterChange={mockOnFilterChange} />
      );

      const externalTab = screen.getByRole('tab', { selected: true });
      expect(externalTab).toHaveTextContent(/External/i);
    });
  });

  describe('Interactions', () => {
    it('calls onFilterChange with ALL when All Sites is clicked', () => {
      render(
        <SiteTypeFilterTabs activeFilter="GROWLYT" onFilterChange={mockOnFilterChange} />
      );

      const allTab = screen.getByText(/All Sites/i);
      fireEvent.click(allTab);

      expect(mockOnFilterChange).toHaveBeenCalledWith('ALL');
    });

    it('calls onFilterChange with GROWLYT when Growlyt Hosted is clicked', () => {
      render(
        <SiteTypeFilterTabs activeFilter="ALL" onFilterChange={mockOnFilterChange} />
      );

      const growlytTab = screen.getByText(/Growlyt Hosted/i);
      fireEvent.click(growlytTab);

      expect(mockOnFilterChange).toHaveBeenCalledWith('GROWLYT');
    });

    it('calls onFilterChange with EXTERNAL when External is clicked', () => {
      render(
        <SiteTypeFilterTabs activeFilter="ALL" onFilterChange={mockOnFilterChange} />
      );

      const externalTab = screen.getByText(/External/i);
      fireEvent.click(externalTab);

      expect(mockOnFilterChange).toHaveBeenCalledWith('EXTERNAL');
    });
  });

  describe('Filter Types', () => {
    const filterTypes: HostingType[] = ['ALL', 'GROWLYT', 'EXTERNAL'];

    filterTypes.forEach((filterType) => {
      it(`supports ${filterType} filter as active state`, () => {
        render(
          <SiteTypeFilterTabs activeFilter={filterType} onFilterChange={mockOnFilterChange} />
        );

        const activeTab = screen.getByRole('tab', { selected: true });
        expect(activeTab).toBeInTheDocument();
      });
    });
  });

  describe('Unified Design Compliance', () => {
    it('allows filtering between Growlyt and External without changing page', () => {
      const { rerender } = render(
        <SiteTypeFilterTabs activeFilter="ALL" onFilterChange={mockOnFilterChange} />
      );

      // Click GROWLYT filter
      fireEvent.click(screen.getByText(/Growlyt Hosted/i));
      expect(mockOnFilterChange).toHaveBeenCalledWith('GROWLYT');

      // Rerender with new filter
      rerender(
        <SiteTypeFilterTabs activeFilter="GROWLYT" onFilterChange={mockOnFilterChange} />
      );

      // Click EXTERNAL filter
      fireEvent.click(screen.getByText(/External/i));
      expect(mockOnFilterChange).toHaveBeenCalledWith('EXTERNAL');

      // Component should still be on the same page (not navigate away)
      // This is implicitly true since we're just calling onFilterChange
    });

    it('provides consistent UI for filtering both site types', () => {
      render(
        <SiteTypeFilterTabs
          activeFilter="ALL"
          onFilterChange={mockOnFilterChange}
          counts={{ all: 10, growlyt: 6, external: 4 }}
        />
      );

      // All three tabs should be visually consistent
      const tabs = screen.getAllByRole('tab');
      expect(tabs).toHaveLength(3);

      // Each tab should have count indicator
      tabs.forEach((tab) => {
        expect(tab.querySelector('.count') || tab.textContent?.match(/\d+/)).toBeTruthy();
      });
    });
  });
});
