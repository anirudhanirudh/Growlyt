/**
 * Standard API response wrapper
 */
export interface ApiResponse<T> {
  success: boolean;
  data: T;
  message?: string;
  timestamp: string;
}

/**
 * Standard paginated response
 */
export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
  hasNext: boolean;
  hasPrevious: boolean;
}

/**
 * Standard error response
 */
export interface ApiError {
  code: string;
  message: string;
  details: FieldError[];
  traceId: string;
  timestamp: string;
}

/**
 * Field-level validation error
 */
export interface FieldError {
  field: string;
  error: string;
  rejectedValue?: unknown;
}

/**
 * Pagination params
 */
export interface PaginationParams {
  page?: number;
  size?: number;
  sort?: string;
  direction?: 'asc' | 'desc';
}

/**
 * Search/filter params
 */
export interface SearchParams extends PaginationParams {
  query?: string;
  filters?: Record<string, string | string[]>;
}

/**
 * Sort configuration
 */
export interface SortConfig {
  field: string;
  direction: 'asc' | 'desc';
}

/**
 * Date range filter
 */
export interface DateRange {
  from: Date | string;
  to: Date | string;
}
