import { describe, it, expect, vi, beforeEach } from 'vitest';
import { renderHook, act } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';

// Mock next/navigation
const mockPush = vi.fn();
const mockSearchParams = new URLSearchParams();
vi.mock('next/navigation', () => ({
  useRouter: () => ({
    push: mockPush,
  }),
  usePathname: () => '/test',
  useSearchParams: () => mockSearchParams,
}));

// Mock the unified sites API
vi.mock('@/lib/hooks/useUnifiedSites', () => ({
  useSiteSelectorData: () => ({
    data: {
      growlytSites: [
        {
          id: 'growlyt-1',
          name: 'My Growlyt Site',
          domain: 'mysite.growlyt.site',
          hostingType: 'GROWLYT',
        },
      ],
      externalSites: [
        {
          id: 'external-1',
          name: 'WordPress Blog',
          domain: 'blog.company.com',
          hostingType: 'EXTERNAL',
          platformType: 'WORDPRESS',
        },
      ],
    },
    isLoading: false,
  }),
  useUnifiedSite: () => ({
    data: null,
    isLoading: false,
  }),
}));

// Import after mocks
import { useSelectedSite } from '@/lib/hooks/useSelectedSite';

describe('useSelectedSite Hook', () => {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: {
        retry: false,
      },
    },
  });

  const wrapper = ({ children }: { children: React.ReactNode }) => (
    <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>
  );

  beforeEach(() => {
    vi.clearAllMocks();
    mockSearchParams.delete('siteId');
  });

  describe('Initialization', () => {
    it('returns null selectedSiteId when no site is selected', () => {
      const { result } = renderHook(() => useSelectedSite({ showAllSitesOption: true }), {
        wrapper,
      });

      expect(result.current.selectedSiteId).toBeNull();
    });

    it('returns isAllSites=true when no site is selected and showAllSitesOption is true', () => {
      const { result } = renderHook(() => useSelectedSite({ showAllSitesOption: true }), {
        wrapper,
      });

      expect(result.current.isAllSites).toBe(true);
    });

    it('reads initial siteId from URL search params', () => {
      mockSearchParams.set('siteId', 'growlyt-1');

      const { result } = renderHook(() => useSelectedSite({ showAllSitesOption: true }), {
        wrapper,
      });

      expect(result.current.selectedSiteId).toBe('growlyt-1');
    });
  });

  describe('Site Selection', () => {
    it('updates selectedSiteId when setSelectedSite is called', () => {
      const { result } = renderHook(() => useSelectedSite({ showAllSitesOption: true }), {
        wrapper,
      });

      act(() => {
        result.current.setSelectedSite('growlyt-1');
      });

      expect(result.current.selectedSiteId).toBe('growlyt-1');
    });

    it('updates URL when site is selected', () => {
      const { result } = renderHook(() => useSelectedSite({ showAllSitesOption: true }), {
        wrapper,
      });

      act(() => {
        result.current.setSelectedSite('growlyt-1');
      });

      expect(mockPush).toHaveBeenCalledWith(expect.stringContaining('siteId=growlyt-1'));
    });

    it('clears siteId from URL when "All Sites" is selected', () => {
      mockSearchParams.set('siteId', 'growlyt-1');

      const { result } = renderHook(() => useSelectedSite({ showAllSitesOption: true }), {
        wrapper,
      });

      act(() => {
        result.current.setSelectedSite(null);
      });

      expect(result.current.selectedSiteId).toBeNull();
      expect(result.current.isAllSites).toBe(true);
    });
  });

  describe('Site Data Access', () => {
    it('returns selectedSite object when a site is selected', () => {
      const { result } = renderHook(() => useSelectedSite({ showAllSitesOption: true }), {
        wrapper,
      });

      act(() => {
        result.current.setSelectedSite('growlyt-1');
      });

      expect(result.current.selectedSite).toBeDefined();
      expect(result.current.selectedSite?.name).toBe('My Growlyt Site');
    });

    it('returns growlytSites array', () => {
      const { result } = renderHook(() => useSelectedSite({ showAllSitesOption: true }), {
        wrapper,
      });

      expect(result.current.growlytSites).toHaveLength(1);
      expect(result.current.growlytSites[0].name).toBe('My Growlyt Site');
    });

    it('returns externalSites array', () => {
      const { result } = renderHook(() => useSelectedSite({ showAllSitesOption: true }), {
        wrapper,
      });

      expect(result.current.externalSites).toHaveLength(1);
      expect(result.current.externalSites[0].name).toBe('WordPress Blog');
    });

    it('returns allSites combining both types', () => {
      const { result } = renderHook(() => useSelectedSite({ showAllSitesOption: true }), {
        wrapper,
      });

      expect(result.current.allSites).toHaveLength(2);
    });
  });

  describe('Unified Design Compliance', () => {
    it('treats Growlyt and External sites identically in selection', () => {
      const { result } = renderHook(() => useSelectedSite({ showAllSitesOption: true }), {
        wrapper,
      });

      // Select Growlyt site
      act(() => {
        result.current.setSelectedSite('growlyt-1');
      });
      expect(result.current.selectedSiteId).toBe('growlyt-1');
      expect(result.current.isAllSites).toBe(false);

      // Select External site
      act(() => {
        result.current.setSelectedSite('external-1');
      });
      expect(result.current.selectedSiteId).toBe('external-1');
      expect(result.current.isAllSites).toBe(false);

      // Both should work identically
    });

    it('uses same URL parameter pattern for both site types', () => {
      const { result } = renderHook(() => useSelectedSite({ showAllSitesOption: true }), {
        wrapper,
      });

      // Select Growlyt site
      act(() => {
        result.current.setSelectedSite('growlyt-1');
      });
      expect(mockPush).toHaveBeenCalledWith(expect.stringContaining('siteId=growlyt-1'));

      // Select External site
      act(() => {
        result.current.setSelectedSite('external-1');
      });
      expect(mockPush).toHaveBeenCalledWith(expect.stringContaining('siteId=external-1'));
    });

    it('provides hostingType information for selected site', () => {
      const { result } = renderHook(() => useSelectedSite({ showAllSitesOption: true }), {
        wrapper,
      });

      // Select Growlyt site
      act(() => {
        result.current.setSelectedSite('growlyt-1');
      });
      expect(result.current.selectedSite?.hostingType).toBe('GROWLYT');

      // Select External site
      act(() => {
        result.current.setSelectedSite('external-1');
      });
      expect(result.current.selectedSite?.hostingType).toBe('EXTERNAL');
    });
  });

  describe('Without All Sites Option', () => {
    it('does not show All Sites when showAllSitesOption is false', () => {
      const { result } = renderHook(() => useSelectedSite({ showAllSitesOption: false }), {
        wrapper,
      });

      // Should default to first site when All Sites is not an option
      expect(result.current.isAllSites).toBe(false);
    });
  });
});
