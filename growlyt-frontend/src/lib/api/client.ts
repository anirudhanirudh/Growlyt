import axios, { AxiosError, AxiosInstance, InternalAxiosRequestConfig } from 'axios';
import type { ApiError, ApiResponse } from '@/types/api';

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080';

/**
 * Create configured axios instance
 */
export const apiClient: AxiosInstance = axios.create({
  baseURL: `${API_BASE_URL}/api/v1`,
  timeout: 30000,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
    Accept: 'application/json',
  },
});

/**
 * Request interceptor - add auth token and trace ID
 */
apiClient.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // Get token from store (avoid circular dependency by using localStorage directly)
    const authStorage = localStorage.getItem('growlyt-auth-storage');
    if (authStorage) {
      try {
        const { state } = JSON.parse(authStorage);
        if (state?.accessToken) {
          config.headers.Authorization = `Bearer ${state.accessToken}`;
        }
      } catch {
        // Ignore parse errors
      }
    }

    // Add trace ID for request correlation
    config.headers['X-Trace-Id'] = generateTraceId();

    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

/**
 * Response interceptor - handle errors and token refresh
 */
apiClient.interceptors.response.use(
  (response) => {
    return response;
  },
  async (error: AxiosError<ApiError>) => {
    const originalRequest = error.config;

    // Handle 401 - try to refresh token
    if (error.response?.status === 401 && originalRequest) {
      const authStorage = localStorage.getItem('growlyt-auth-storage');
      if (authStorage) {
        try {
          const { state } = JSON.parse(authStorage);
          if (state?.refreshToken) {
            const newTokens = await refreshAccessToken(state.refreshToken);
            if (newTokens) {
              // Update stored tokens
              const updatedState = { ...state, ...newTokens };
              localStorage.setItem(
                'growlyt-auth-storage',
                JSON.stringify({ state: updatedState })
              );

              // Retry original request with new token
              originalRequest.headers.Authorization = `Bearer ${newTokens.accessToken}`;
              return apiClient(originalRequest);
            }
          }
        } catch {
          // Refresh failed, clear auth and redirect to login
          localStorage.removeItem('growlyt-auth-storage');
          if (typeof window !== 'undefined') {
            window.location.href = '/login';
          }
        }
      }
    }

    // Transform error response
    const apiError: ApiError = error.response?.data || {
      code: 'NETWORK_ERROR',
      message: error.message || 'Network error occurred',
      details: [],
      traceId: error.config?.headers?.['X-Trace-Id'] as string || 'unknown',
      timestamp: new Date().toISOString(),
    };

    return Promise.reject(apiError);
  }
);

/**
 * Refresh access token using refresh token
 */
async function refreshAccessToken(
  refreshToken: string
): Promise<{ accessToken: string; refreshToken: string } | null> {
  try {
    const response = await axios.post(`${API_BASE_URL}/api/v1/auth/refresh`, {
      refreshToken,
    });
    return response.data.data;
  } catch {
    return null;
  }
}

/**
 * Generate unique trace ID for request correlation
 */
function generateTraceId(): string {
  return Math.random().toString(36).substring(2, 15) +
    Math.random().toString(36).substring(2, 15);
}

// Typed API methods
export const api = {
  get: <T>(url: string, config?: Parameters<typeof apiClient.get>[1]) =>
    apiClient.get<ApiResponse<T>>(url, config).then((res) => res.data.data),

  post: <T>(
    url: string,
    data?: unknown,
    config?: Parameters<typeof apiClient.post>[2]
  ) =>
    apiClient.post<ApiResponse<T>>(url, data, config).then((res) => res.data.data),

  put: <T>(
    url: string,
    data?: unknown,
    config?: Parameters<typeof apiClient.put>[2]
  ) =>
    apiClient.put<ApiResponse<T>>(url, data, config).then((res) => res.data.data),

  patch: <T>(
    url: string,
    data?: unknown,
    config?: Parameters<typeof apiClient.patch>[2]
  ) =>
    apiClient.patch<ApiResponse<T>>(url, data, config).then((res) => res.data.data),

  delete: <T>(url: string, config?: Parameters<typeof apiClient.delete>[1]) =>
    apiClient.delete<ApiResponse<T>>(url, config).then((res) => res.data.data),
};

export default api;
