import { describe, it, expect, beforeEach, vi } from 'vitest';
import { act, renderHook } from '@testing-library/react';
import { useAnalyticsStore } from '@/stores/analyticsStore';
import type { DashboardResponse, GoalResponse, TransparencyLogResponse, RevenueAttributionResponse } from '@/types/analytics';
import { GoalType, GoalStatus, ActionType, OutcomeStatus, AttributionModel } from '@/types/analytics';

describe('analyticsStore', () => {
  beforeEach(() => {
    // Reset store state before each test
    const { result } = renderHook(() => useAnalyticsStore());
    act(() => {
      result.current.resetStore();
    });
  });

  describe('Dashboard State', () => {
    it('should set dashboard data', () => {
      const { result } = renderHook(() => useAnalyticsStore());

      const mockDashboard: DashboardResponse = {
        period: { start: '2024-01-01', end: '2024-01-31', label: 'January 2024' },
        summary: {
          overallHealthScore: 82,
          healthScoreChange: 5,
          healthTrend: 'improving',
        },
        traffic: {
          totalVisitors: 45000,
          change: 2500,
          changePercent: 5.9,
          trend: 'up',
          bySource: {
            organic: { value: 32000, percent: 71.1, change: 8.2 },
            direct: { value: 8000, percent: 17.8, change: 2.1 },
          },
          sparkline: [1200, 1350, 1420],
        },
        seo: {
          totalKeywords: 2100,
          change: 150,
          top3Keywords: 45,
          top3Change: 8,
          top10Keywords: 180,
          avgPosition: 18.5,
          avgPositionChange: -2.3,
          impressions: 850000,
          clicks: 32000,
          ctr: 0.0376,
        },
        content: {
          articlesPublished: 12,
          totalArticles: 145,
          avgContentScore: 78,
          topPerforming: [],
        },
        leads: {
          totalLeads: 145,
          change: 28,
          changePercent: 23.9,
          conversionRate: 0.032,
          bySource: { organic: 95, direct: 30 },
          hotLeads: 12,
          warmLeads: 45,
        },
        revenue: {
          attributedRevenue: 125000,
          change: 15000,
          dealsClosed: 8,
          avgDealValue: 15625,
          topContentByRevenue: [],
        },
        goals: {
          active: 5,
          onTrack: 4,
          atRisk: 1,
          achieved: 2,
        },
        aiInsights: [],
      };

      act(() => {
        result.current.setDashboard(mockDashboard);
      });

      expect(result.current.dashboard).toEqual(mockDashboard);
    });

    it('should set dashboard loading state', () => {
      const { result } = renderHook(() => useAnalyticsStore());

      act(() => {
        result.current.setDashboardLoading(true);
      });

      expect(result.current.dashboardLoading).toBe(true);

      act(() => {
        result.current.setDashboardLoading(false);
      });

      expect(result.current.dashboardLoading).toBe(false);
    });

    it('should set selected date range', () => {
      const { result } = renderHook(() => useAnalyticsStore());
      const dateRange = { start: '2024-01-01', end: '2024-01-31' };

      act(() => {
        result.current.setSelectedDateRange(dateRange);
      });

      expect(result.current.selectedDateRange).toEqual(dateRange);
    });
  });

  describe('Goals State', () => {
    const mockGoal: GoalResponse = {
      id: '123e4567-e89b-12d3-a456-426614174000',
      organizationId: '123e4567-e89b-12d3-a456-426614174001',
      name: 'Q1 Traffic Goal',
      description: 'Increase traffic by 25%',
      goalType: GoalType.TRAFFIC,
      metric: 'organic_visitors',
      targetValue: 50000,
      baselineValue: 40000,
      currentValue: 45000,
      progressPercentage: 50,
      startDate: '2024-01-01',
      endDate: '2024-03-31',
      status: GoalStatus.ACTIVE,
      isOnTrack: true,
      createdAt: '2024-01-01T00:00:00Z',
      updatedAt: '2024-01-15T00:00:00Z',
    };

    it('should set goals', () => {
      const { result } = renderHook(() => useAnalyticsStore());

      act(() => {
        result.current.setGoals([mockGoal]);
      });

      expect(result.current.goals).toHaveLength(1);
      expect(result.current.goals[0].name).toBe('Q1 Traffic Goal');
    });

    it('should add a goal', () => {
      const { result } = renderHook(() => useAnalyticsStore());

      act(() => {
        result.current.addGoal(mockGoal);
      });

      expect(result.current.goals).toHaveLength(1);
    });

    it('should update a goal', () => {
      const { result } = renderHook(() => useAnalyticsStore());

      act(() => {
        result.current.setGoals([mockGoal]);
      });

      const updatedGoal = { ...mockGoal, currentValue: 47000, progressPercentage: 70 };

      act(() => {
        result.current.updateGoal(updatedGoal);
      });

      expect(result.current.goals[0].currentValue).toBe(47000);
      expect(result.current.goals[0].progressPercentage).toBe(70);
    });

    it('should remove a goal', () => {
      const { result } = renderHook(() => useAnalyticsStore());

      act(() => {
        result.current.setGoals([mockGoal]);
      });

      expect(result.current.goals).toHaveLength(1);

      act(() => {
        result.current.removeGoal(mockGoal.id);
      });

      expect(result.current.goals).toHaveLength(0);
    });
  });

  describe('Transparency Log State', () => {
    const mockLog: TransparencyLogResponse = {
      id: '123e4567-e89b-12d3-a456-426614174002',
      organizationId: '123e4567-e89b-12d3-a456-426614174001',
      actionType: ActionType.SEO_FIX,
      actionTitle: 'Fixed missing meta descriptions',
      actionDescription: 'Added meta descriptions to 15 pages',
      reasoning: 'GSC reported missing meta descriptions',
      expectedOutcome: 'Improve CTR by 0.5%',
      outcomeStatus: OutcomeStatus.PENDING,
      performedAt: '2024-01-15T10:00:00Z',
      createdBy: 'system',
      dataPoints: { pagesFixed: 15 },
      createdAt: '2024-01-15T10:00:00Z',
    };

    it('should set transparency logs', () => {
      const { result } = renderHook(() => useAnalyticsStore());

      act(() => {
        result.current.setTransparencyLogs([mockLog]);
      });

      expect(result.current.transparencyLogs).toHaveLength(1);
      expect(result.current.transparencyLogs[0].actionType).toBe(ActionType.SEO_FIX);
    });

    it('should update log outcome', () => {
      const { result } = renderHook(() => useAnalyticsStore());

      act(() => {
        result.current.setTransparencyLogs([mockLog]);
      });

      act(() => {
        result.current.updateLogOutcome(mockLog.id, {
          outcomeStatus: OutcomeStatus.SUCCESS,
          actualOutcome: 'CTR improved by 0.7%',
        });
      });

      expect(result.current.transparencyLogs[0].outcomeStatus).toBe(OutcomeStatus.SUCCESS);
      expect(result.current.transparencyLogs[0].actualOutcome).toBe('CTR improved by 0.7%');
    });
  });

  describe('Revenue Attribution State', () => {
    const mockAttribution: RevenueAttributionResponse = {
      id: '123e4567-e89b-12d3-a456-426614174003',
      organizationId: '123e4567-e89b-12d3-a456-426614174001',
      leadId: '123e4567-e89b-12d3-a456-426614174004',
      dealId: 'deal-123',
      dealValue: 10000,
      dealClosedAt: '2024-01-20T00:00:00Z',
      attributionModel: AttributionModel.LINEAR,
      firstTouchContentId: '123e4567-e89b-12d3-a456-426614174005',
      lastTouchContentId: '123e4567-e89b-12d3-a456-426614174006',
      createdAt: '2024-01-20T00:00:00Z',
    };

    it('should set revenue attributions', () => {
      const { result } = renderHook(() => useAnalyticsStore());

      act(() => {
        result.current.setRevenueAttributions([mockAttribution]);
      });

      expect(result.current.revenueAttributions).toHaveLength(1);
      expect(result.current.revenueAttributions[0].dealValue).toBe(10000);
    });

    it('should set selected attribution model', () => {
      const { result } = renderHook(() => useAnalyticsStore());

      act(() => {
        result.current.setSelectedAttributionModel(AttributionModel.FIRST_TOUCH);
      });

      expect(result.current.selectedAttributionModel).toBe(AttributionModel.FIRST_TOUCH);
    });
  });

  describe('Selectors', () => {
    it('should return active goals', () => {
      const { result } = renderHook(() => useAnalyticsStore());

      const activeGoal: GoalResponse = {
        id: '1',
        organizationId: 'org1',
        name: 'Active Goal',
        goalType: GoalType.TRAFFIC,
        metric: 'visitors',
        targetValue: 1000,
        currentValue: 500,
        progressPercentage: 50,
        startDate: '2024-01-01',
        endDate: '2024-03-31',
        status: GoalStatus.ACTIVE,
        isOnTrack: true,
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-01T00:00:00Z',
      };

      const achievedGoal: GoalResponse = {
        ...activeGoal,
        id: '2',
        name: 'Achieved Goal',
        status: GoalStatus.ACHIEVED,
      };

      act(() => {
        result.current.setGoals([activeGoal, achievedGoal]);
      });

      const activeGoals = result.current.getActiveGoals();
      expect(activeGoals).toHaveLength(1);
      expect(activeGoals[0].name).toBe('Active Goal');
    });

    it('should return at-risk goals', () => {
      const { result } = renderHook(() => useAnalyticsStore());

      const onTrackGoal: GoalResponse = {
        id: '1',
        organizationId: 'org1',
        name: 'On Track Goal',
        goalType: GoalType.TRAFFIC,
        metric: 'visitors',
        targetValue: 1000,
        currentValue: 800,
        progressPercentage: 80,
        startDate: '2024-01-01',
        endDate: '2024-03-31',
        status: GoalStatus.ACTIVE,
        isOnTrack: true,
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-01T00:00:00Z',
      };

      const atRiskGoal: GoalResponse = {
        ...onTrackGoal,
        id: '2',
        name: 'At Risk Goal',
        currentValue: 200,
        progressPercentage: 20,
        isOnTrack: false,
      };

      act(() => {
        result.current.setGoals([onTrackGoal, atRiskGoal]);
      });

      const atRiskGoals = result.current.getAtRiskGoals();
      expect(atRiskGoals).toHaveLength(1);
      expect(atRiskGoals[0].name).toBe('At Risk Goal');
    });

    it('should return pending transparency logs', () => {
      const { result } = renderHook(() => useAnalyticsStore());

      const pendingLog: TransparencyLogResponse = {
        id: '1',
        organizationId: 'org1',
        actionType: ActionType.SEO_FIX,
        actionTitle: 'Pending Action',
        actionDescription: 'Description',
        reasoning: 'Reason',
        outcomeStatus: OutcomeStatus.PENDING,
        performedAt: '2024-01-15T10:00:00Z',
        createdBy: 'system',
        createdAt: '2024-01-15T10:00:00Z',
      };

      const successLog: TransparencyLogResponse = {
        ...pendingLog,
        id: '2',
        actionTitle: 'Success Action',
        outcomeStatus: OutcomeStatus.SUCCESS,
      };

      act(() => {
        result.current.setTransparencyLogs([pendingLog, successLog]);
      });

      const pendingLogs = result.current.getPendingLogs();
      expect(pendingLogs).toHaveLength(1);
      expect(pendingLogs[0].actionTitle).toBe('Pending Action');
    });
  });

  describe('Reset', () => {
    it('should reset all store state', () => {
      const { result } = renderHook(() => useAnalyticsStore());

      // Set some state
      act(() => {
        result.current.setDashboardLoading(true);
        result.current.setGoals([{
          id: '1',
          organizationId: 'org1',
          name: 'Test Goal',
          goalType: GoalType.TRAFFIC,
          metric: 'visitors',
          targetValue: 1000,
          currentValue: 500,
          progressPercentage: 50,
          startDate: '2024-01-01',
          endDate: '2024-03-31',
          status: GoalStatus.ACTIVE,
          isOnTrack: true,
          createdAt: '2024-01-01T00:00:00Z',
          updatedAt: '2024-01-01T00:00:00Z',
        }]);
      });

      expect(result.current.dashboardLoading).toBe(true);
      expect(result.current.goals).toHaveLength(1);

      // Reset store
      act(() => {
        result.current.resetStore();
      });

      expect(result.current.dashboardLoading).toBe(false);
      expect(result.current.goals).toHaveLength(0);
      expect(result.current.dashboard).toBeNull();
    });
  });
});
