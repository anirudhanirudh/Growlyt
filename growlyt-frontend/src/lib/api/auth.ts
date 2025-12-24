import { api, apiClient } from './client';
import type { User, Organization } from '@/types/models';

/**
 * Auth response types
 */
export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  user: User;
  organization: Organization | null;
}

export interface LoginRequest {
  email: string;
  password: string;
  rememberMe?: boolean;
}

export interface RegisterRequest {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  organizationName?: string;
  industry?: string;
  companySize?: string;
  agreedToTerms: boolean;
}

export interface RegisterResponse {
  user: User;
  message: string;
}

export interface ForgotPasswordRequest {
  email: string;
}

export interface ResetPasswordRequest {
  token: string;
  password: string;
}

export interface VerifyEmailRequest {
  token: string;
}

export interface ResendVerificationRequest {
  email: string;
}

export interface ChangePasswordRequest {
  currentPassword: string;
  newPassword: string;
}

export interface UpdateProfileRequest {
  firstName?: string;
  lastName?: string;
  phone?: string;
  timezone?: string;
  language?: string;
}

/**
 * Authentication API service
 */
export const authApi = {
  /**
   * Login user with email and password
   */
  login: async (data: LoginRequest): Promise<LoginResponse> => {
    const response = await apiClient.post<{ data: LoginResponse }>('/auth/login', data);
    return response.data.data;
  },

  /**
   * Register new user
   */
  register: async (data: RegisterRequest): Promise<RegisterResponse> => {
    const response = await apiClient.post<{ data: RegisterResponse }>('/auth/register', data);
    return response.data.data;
  },

  /**
   * Logout current user
   */
  logout: async (): Promise<void> => {
    await api.post('/auth/logout');
  },

  /**
   * Logout from all devices
   */
  logoutAll: async (): Promise<void> => {
    await api.post('/auth/logout-all');
  },

  /**
   * Refresh access token
   */
  refresh: async (refreshToken: string): Promise<{ accessToken: string; refreshToken: string }> => {
    const response = await apiClient.post<{ data: { accessToken: string; refreshToken: string } }>('/auth/refresh', {
      refreshToken,
    });
    return response.data.data;
  },

  /**
   * Request password reset email
   */
  forgotPassword: async (data: ForgotPasswordRequest): Promise<void> => {
    await apiClient.post('/auth/forgot-password', data);
  },

  /**
   * Reset password with token
   */
  resetPassword: async (data: ResetPasswordRequest): Promise<void> => {
    await apiClient.post('/auth/reset-password', data);
  },

  /**
   * Verify email address with token
   */
  verifyEmail: async (data: VerifyEmailRequest): Promise<void> => {
    await apiClient.post('/auth/verify-email', data);
  },

  /**
   * Resend verification email
   */
  resendVerification: async (data: ResendVerificationRequest): Promise<void> => {
    await apiClient.post('/auth/resend-verification', data);
  },

  /**
   * Get current user profile
   */
  getProfile: async (): Promise<User> => {
    return api.get<User>('/users/me');
  },

  /**
   * Update user profile
   */
  updateProfile: async (data: UpdateProfileRequest): Promise<User> => {
    return api.put<User>('/users/me', data);
  },

  /**
   * Change password
   */
  changePassword: async (data: ChangePasswordRequest): Promise<void> => {
    await api.put('/users/me/password', data);
  },

  /**
   * Upload avatar
   */
  uploadAvatar: async (file: File): Promise<{ avatarUrl: string }> => {
    const formData = new FormData();
    formData.append('file', file);
    return api.post<{ avatarUrl: string }>('/users/me/avatar', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
  },

  /**
   * Delete avatar
   */
  deleteAvatar: async (): Promise<void> => {
    await api.delete('/users/me/avatar');
  },

  /**
   * Check if email is available for registration
   */
  checkEmailAvailability: async (email: string): Promise<{ available: boolean }> => {
    const response = await apiClient.get<{ data: { available: boolean } }>(`/auth/check-email?email=${encodeURIComponent(email)}`);
    return response.data.data;
  },
};

export default authApi;
