'use client';

import { useState, useEffect } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { motion, AnimatePresence } from 'framer-motion';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import {
  Eye,
  EyeOff,
  Mail,
  Lock,
  User,
  Building,
  ArrowRight,
  ArrowLeft,
  AlertCircle,
  Check,
} from 'lucide-react';
import { toast } from 'sonner';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Checkbox } from '@/components/ui/checkbox';
import { Progress } from '@/components/ui/progress';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { useAuthStore } from '@/stores/authStore';
import { authApi } from '@/lib/api/auth';
import {
  registerStep1Schema,
  registerStep2Schema,
  getPasswordStrength,
  type RegisterStep1FormData,
  type RegisterStep2FormData,
} from '@/lib/validations/auth';
import type { ApiError } from '@/types/api';

const industries = [
  { value: 'technology', label: 'Technology' },
  { value: 'healthcare', label: 'Healthcare' },
  { value: 'finance', label: 'Finance & Banking' },
  { value: 'retail', label: 'Retail & E-commerce' },
  { value: 'manufacturing', label: 'Manufacturing' },
  { value: 'education', label: 'Education' },
  { value: 'real_estate', label: 'Real Estate' },
  { value: 'hospitality', label: 'Hospitality & Travel' },
  { value: 'professional_services', label: 'Professional Services' },
  { value: 'media', label: 'Media & Entertainment' },
  { value: 'nonprofit', label: 'Non-profit' },
  { value: 'other', label: 'Other' },
];

const companySizes = [
  { value: '1', label: 'Just me' },
  { value: '2-10', label: '2-10 employees' },
  { value: '11-50', label: '11-50 employees' },
  { value: '51-200', label: '51-200 employees' },
  { value: '201-500', label: '201-500 employees' },
  { value: '501+', label: '500+ employees' },
];

export default function RegisterPage() {
  const router = useRouter();
  const [step, setStep] = useState(1);
  const [showPassword, setShowPassword] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const [apiError, setApiError] = useState<string | null>(null);
  const [isCheckingEmail, setIsCheckingEmail] = useState(false);
  const [emailAvailable, setEmailAvailable] = useState<boolean | null>(null);
  const { isAuthenticated, isLoading: authLoading } = useAuthStore();

  // Store step 1 data when moving to step 2
  const [step1Data, setStep1Data] = useState<RegisterStep1FormData | null>(null);

  // Redirect if already authenticated
  useEffect(() => {
    if (!authLoading && isAuthenticated) {
      router.push('/dashboard');
    }
  }, [isAuthenticated, authLoading, router]);

  // Step 1 form
  const step1Form = useForm<RegisterStep1FormData>({
    resolver: zodResolver(registerStep1Schema),
    defaultValues: {
      firstName: '',
      lastName: '',
      email: '',
      password: '',
    },
    mode: 'onChange',
  });

  // Step 2 form
  const step2Form = useForm<RegisterStep2FormData>({
    resolver: zodResolver(registerStep2Schema),
    defaultValues: {
      organizationName: '',
      industry: '',
      companySize: '',
      acceptTerms: false as unknown as true,
    },
    mode: 'onChange',
  });

  const password = step1Form.watch('password');
  const passwordStrength = getPasswordStrength(password || '');
  const email = step1Form.watch('email');

  // Check email availability on blur
  const checkEmailAvailability = async (email: string) => {
    if (!email || step1Form.formState.errors.email) {
      setEmailAvailable(null);
      return;
    }

    setIsCheckingEmail(true);
    try {
      const result = await authApi.checkEmailAvailability(email);
      setEmailAvailable(result.available);
      if (!result.available) {
        step1Form.setError('email', {
          type: 'manual',
          message: 'This email is already registered',
        });
      }
    } catch {
      // Silently fail - don't block registration for this check
      setEmailAvailable(null);
    } finally {
      setIsCheckingEmail(false);
    }
  };

  const handleStep1Submit = async (data: RegisterStep1FormData) => {
    setApiError(null);

    // Check email availability before proceeding
    if (emailAvailable === false) {
      step1Form.setError('email', {
        type: 'manual',
        message: 'This email is already registered',
      });
      return;
    }

    setStep1Data(data);
    setStep(2);
  };

  const handleStep2Submit = async (data: RegisterStep2FormData) => {
    if (!step1Data) return;

    setIsLoading(true);
    setApiError(null);

    try {
      await authApi.register({
        firstName: step1Data.firstName,
        lastName: step1Data.lastName,
        email: step1Data.email,
        password: step1Data.password,
        organizationName: data.organizationName,
        industry: data.industry,
        companySize: data.companySize,
        agreedToTerms: data.acceptTerms,
      });

      toast.success('Account created successfully!', {
        description: 'Please check your email to verify your account.',
      });

      // Redirect to verification pending page
      router.push(`/verify-email/pending?email=${encodeURIComponent(step1Data.email)}`);
    } catch (error) {
      const apiError = error as ApiError;

      if (apiError.code === 'EMAIL_ALREADY_EXISTS') {
        setApiError('This email is already registered. Please sign in instead.');
        setStep(1);
        step1Form.setError('email', {
          type: 'manual',
          message: 'This email is already registered',
        });
      } else if (apiError.code === 'VALIDATION_ERROR' && apiError.details) {
        apiError.details.forEach((fieldError) => {
          if (fieldError.field in step1Form.getValues()) {
            step1Form.setError(fieldError.field as keyof RegisterStep1FormData, {
              type: 'manual',
              message: fieldError.error,
            });
            setStep(1);
          } else if (fieldError.field in step2Form.getValues()) {
            step2Form.setError(fieldError.field as keyof RegisterStep2FormData, {
              type: 'manual',
              message: fieldError.error,
            });
          }
        });
      } else {
        setApiError(apiError.message || 'Registration failed. Please try again.');
      }

      toast.error('Registration failed', {
        description: 'Please check the form and try again.',
      });
    } finally {
      setIsLoading(false);
    }
  };

  const goBack = () => {
    setStep(1);
    setApiError(null);
  };

  // Analytics event for page view
  useEffect(() => {
    if (typeof window !== 'undefined' && window.gtag) {
      window.gtag('event', 'register_page_viewed', { step });
    }
  }, [step]);

  return (
    <div className="flex min-h-screen">
      {/* Left side - Form */}
      <div className="flex flex-1 flex-col justify-center px-4 py-12 sm:px-6 lg:flex-none lg:px-20 xl:px-24">
        <div className="mx-auto w-full max-w-sm lg:w-96">
          <AnimatePresence mode="wait">
            <motion.div
              key={step}
              initial={{ opacity: 0, x: step === 1 ? -20 : 20 }}
              animate={{ opacity: 1, x: 0 }}
              exit={{ opacity: 0, x: step === 1 ? 20 : -20 }}
              transition={{ duration: 0.3 }}
            >
              {/* Logo */}
              <div className="mb-8">
                <Link href="/" className="flex items-center gap-2">
                  <div className="h-10 w-10 rounded-lg bg-primary flex items-center justify-center">
                    <span className="text-primary-foreground font-bold text-xl">G</span>
                  </div>
                  <span className="text-2xl font-bold">Growlyt</span>
                </Link>
              </div>

              <Card className="border-0 shadow-none">
                <CardHeader className="p-0 mb-6">
                  <CardTitle className="text-2xl">Create your account</CardTitle>
                  <CardDescription>
                    Start your 14-day free trial. No credit card required.
                  </CardDescription>
                </CardHeader>

                <CardContent className="p-0">
                  {/* Progress indicator */}
                  <div className="mb-6">
                    <div className="flex items-center justify-between text-sm mb-2">
                      <span className="font-medium">
                        Step {step} of 2: {step === 1 ? 'Your Details' : 'Your Business'}
                      </span>
                      <span className="text-muted-foreground">{step * 50}%</span>
                    </div>
                    <Progress value={step * 50} className="h-2" />
                  </div>

                  {/* Global error message */}
                  {apiError && (
                    <motion.div
                      initial={{ opacity: 0, height: 0 }}
                      animate={{ opacity: 1, height: 'auto' }}
                      exit={{ opacity: 0, height: 0 }}
                      className="mb-4 rounded-lg bg-destructive/10 border border-destructive/20 p-3"
                    >
                      <div className="flex items-start gap-2">
                        <AlertCircle className="h-4 w-4 text-destructive mt-0.5 flex-shrink-0" />
                        <p className="text-sm text-destructive">{apiError}</p>
                      </div>
                    </motion.div>
                  )}

                  {step === 1 ? (
                    <form onSubmit={step1Form.handleSubmit(handleStep1Submit)} className="space-y-4">
                      {/* Name fields */}
                      <div className="grid grid-cols-2 gap-4">
                        <div className="space-y-2">
                          <Label htmlFor="firstName" required>
                            First name
                          </Label>
                          <Input
                            id="firstName"
                            placeholder="John"
                            autoComplete="given-name"
                            autoFocus
                            leftIcon={<User className="h-4 w-4" />}
                            error={!!step1Form.formState.errors.firstName}
                            {...step1Form.register('firstName')}
                          />
                          {step1Form.formState.errors.firstName && (
                            <p className="text-xs text-destructive">
                              {step1Form.formState.errors.firstName.message}
                            </p>
                          )}
                        </div>
                        <div className="space-y-2">
                          <Label htmlFor="lastName" required>
                            Last name
                          </Label>
                          <Input
                            id="lastName"
                            placeholder="Doe"
                            autoComplete="family-name"
                            error={!!step1Form.formState.errors.lastName}
                            {...step1Form.register('lastName')}
                          />
                          {step1Form.formState.errors.lastName && (
                            <p className="text-xs text-destructive">
                              {step1Form.formState.errors.lastName.message}
                            </p>
                          )}
                        </div>
                      </div>

                      {/* Email */}
                      <div className="space-y-2">
                        <Label htmlFor="email" required>
                          Work email
                        </Label>
                        <div className="relative">
                          <Input
                            id="email"
                            type="email"
                            placeholder="you@company.com"
                            autoComplete="email"
                            leftIcon={<Mail className="h-4 w-4" />}
                            rightIcon={
                              isCheckingEmail ? (
                                <div className="h-4 w-4 animate-spin rounded-full border-2 border-muted-foreground border-t-transparent" />
                              ) : emailAvailable === true ? (
                                <Check className="h-4 w-4 text-green-500" />
                              ) : null
                            }
                            error={!!step1Form.formState.errors.email}
                            {...step1Form.register('email', {
                              onBlur: (e) => checkEmailAvailability(e.target.value),
                            })}
                          />
                        </div>
                        {step1Form.formState.errors.email && (
                          <p className="text-xs text-destructive">
                            {step1Form.formState.errors.email.message}
                          </p>
                        )}
                      </div>

                      {/* Password */}
                      <div className="space-y-2">
                        <Label htmlFor="password" required>
                          Password
                        </Label>
                        <Input
                          id="password"
                          type={showPassword ? 'text' : 'password'}
                          placeholder="Create a strong password"
                          autoComplete="new-password"
                          leftIcon={<Lock className="h-4 w-4" />}
                          rightIcon={
                            <button
                              type="button"
                              onClick={() => setShowPassword(!showPassword)}
                              className="focus:outline-none"
                              tabIndex={-1}
                            >
                              {showPassword ? (
                                <EyeOff className="h-4 w-4" />
                              ) : (
                                <Eye className="h-4 w-4" />
                              )}
                            </button>
                          }
                          error={!!step1Form.formState.errors.password}
                          {...step1Form.register('password')}
                        />
                        {step1Form.formState.errors.password && (
                          <p className="text-xs text-destructive">
                            {step1Form.formState.errors.password.message}
                          </p>
                        )}

                        {/* Password strength meter */}
                        {password && (
                          <div className="space-y-1">
                            <div className="flex items-center gap-2">
                              <div className="h-1.5 flex-1 rounded-full bg-muted overflow-hidden">
                                <motion.div
                                  initial={{ width: 0 }}
                                  animate={{ width: `${passwordStrength.score}%` }}
                                  className={`h-full ${passwordStrength.color}`}
                                />
                              </div>
                              <span className="text-xs text-muted-foreground">
                                {passwordStrength.label}
                              </span>
                            </div>
                          </div>
                        )}
                      </div>

                      {/* Submit */}
                      <Button
                        type="submit"
                        className="w-full"
                        size="lg"
                        disabled={!step1Form.formState.isValid}
                      >
                        Continue
                        <ArrowRight className="ml-2 h-4 w-4" />
                      </Button>
                    </form>
                  ) : (
                    <form onSubmit={step2Form.handleSubmit(handleStep2Submit)} className="space-y-4">
                      {/* Organization name */}
                      <div className="space-y-2">
                        <Label htmlFor="organizationName" required>
                          Company name
                        </Label>
                        <Input
                          id="organizationName"
                          placeholder="Acme Inc."
                          autoFocus
                          leftIcon={<Building className="h-4 w-4" />}
                          error={!!step2Form.formState.errors.organizationName}
                          {...step2Form.register('organizationName')}
                        />
                        {step2Form.formState.errors.organizationName && (
                          <p className="text-xs text-destructive">
                            {step2Form.formState.errors.organizationName.message}
                          </p>
                        )}
                      </div>

                      {/* Industry */}
                      <div className="space-y-2">
                        <Label htmlFor="industry" required>
                          Industry
                        </Label>
                        <Select
                          value={step2Form.watch('industry')}
                          onValueChange={(value) => step2Form.setValue('industry', value, { shouldValidate: true })}
                        >
                          <SelectTrigger
                            id="industry"
                            error={!!step2Form.formState.errors.industry}
                          >
                            <SelectValue placeholder="Select your industry" />
                          </SelectTrigger>
                          <SelectContent>
                            {industries.map((industry) => (
                              <SelectItem key={industry.value} value={industry.value}>
                                {industry.label}
                              </SelectItem>
                            ))}
                          </SelectContent>
                        </Select>
                        {step2Form.formState.errors.industry && (
                          <p className="text-xs text-destructive">
                            {step2Form.formState.errors.industry.message}
                          </p>
                        )}
                      </div>

                      {/* Company size */}
                      <div className="space-y-2">
                        <Label htmlFor="companySize" required>
                          Company size
                        </Label>
                        <Select
                          value={step2Form.watch('companySize')}
                          onValueChange={(value) => step2Form.setValue('companySize', value, { shouldValidate: true })}
                        >
                          <SelectTrigger
                            id="companySize"
                            error={!!step2Form.formState.errors.companySize}
                          >
                            <SelectValue placeholder="Select company size" />
                          </SelectTrigger>
                          <SelectContent>
                            {companySizes.map((size) => (
                              <SelectItem key={size.value} value={size.value}>
                                {size.label}
                              </SelectItem>
                            ))}
                          </SelectContent>
                        </Select>
                        {step2Form.formState.errors.companySize && (
                          <p className="text-xs text-destructive">
                            {step2Form.formState.errors.companySize.message}
                          </p>
                        )}
                      </div>

                      {/* Terms acceptance */}
                      <div className="space-y-2">
                        <div className="flex items-start space-x-2">
                          <Checkbox
                            id="acceptTerms"
                            checked={step2Form.watch('acceptTerms') === true}
                            onCheckedChange={(checked) =>
                              step2Form.setValue('acceptTerms', checked === true ? true : (false as unknown as true), {
                                shouldValidate: true,
                              })
                            }
                          />
                          <div className="grid gap-1.5 leading-none">
                            <label
                              htmlFor="acceptTerms"
                              className="text-sm cursor-pointer"
                            >
                              I agree to the{' '}
                              <Link
                                href="/terms"
                                className="text-primary hover:underline"
                                target="_blank"
                              >
                                Terms of Service
                              </Link>{' '}
                              and{' '}
                              <Link
                                href="/privacy"
                                className="text-primary hover:underline"
                                target="_blank"
                              >
                                Privacy Policy
                              </Link>
                            </label>
                          </div>
                        </div>
                        {step2Form.formState.errors.acceptTerms && (
                          <p className="text-xs text-destructive">
                            {step2Form.formState.errors.acceptTerms.message}
                          </p>
                        )}
                      </div>

                      {/* Buttons */}
                      <div className="flex gap-3">
                        <Button
                          type="button"
                          variant="outline"
                          onClick={goBack}
                          className="flex-1"
                        >
                          <ArrowLeft className="mr-2 h-4 w-4" />
                          Back
                        </Button>
                        <Button
                          type="submit"
                          className="flex-1"
                          size="lg"
                          loading={isLoading}
                          disabled={isLoading || !step2Form.formState.isValid}
                        >
                          Create Account
                        </Button>
                      </div>
                    </form>
                  )}

                  {/* Sign in link */}
                  <p className="mt-8 text-center text-sm text-muted-foreground">
                    Already have an account?{' '}
                    <Link
                      href="/login"
                      className="font-medium text-primary hover:underline"
                    >
                      Sign in
                    </Link>
                  </p>
                </CardContent>
              </Card>
            </motion.div>
          </AnimatePresence>
        </div>
      </div>

      {/* Right side - Hero */}
      <div className="relative hidden w-0 flex-1 lg:block">
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ duration: 0.8 }}
          className="absolute inset-0 bg-gradient-to-br from-primary via-primary/90 to-primary/80"
        >
          <div className="absolute inset-0 bg-[url('/grid-pattern.svg')] opacity-10" />
          <div className="absolute inset-0 flex items-center justify-center p-12">
            <motion.div
              initial={{ opacity: 0, scale: 0.95, y: 20 }}
              animate={{ opacity: 1, scale: 1, y: 0 }}
              transition={{ duration: 0.6, delay: 0.2 }}
              className="max-w-lg text-white"
            >
              <h2 className="text-4xl font-bold mb-6 leading-tight">
                Start Growing Your Business Today
              </h2>
              <p className="text-lg text-white/80 mb-8 leading-relaxed">
                Join thousands of businesses using Growlyt to automate their marketing,
                generate leads, and grow faster than ever before.
              </p>

              {/* Benefits list */}
              <div className="space-y-4 mb-8">
                {[
                  '14-day free trial with full access',
                  'No credit card required',
                  'Cancel anytime, no questions asked',
                  'Dedicated onboarding support',
                ].map((benefit, index) => (
                  <motion.div
                    key={benefit}
                    initial={{ opacity: 0, x: -20 }}
                    animate={{ opacity: 1, x: 0 }}
                    transition={{ duration: 0.4, delay: 0.4 + index * 0.1 }}
                    className="flex items-center gap-3"
                  >
                    <div className="h-5 w-5 rounded-full bg-white/20 flex items-center justify-center">
                      <Check className="h-3 w-3 text-white" />
                    </div>
                    <span className="text-white/90">{benefit}</span>
                  </motion.div>
                ))}
              </div>

              {/* Testimonial */}
              <motion.div
                initial={{ opacity: 0, y: 20 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ duration: 0.4, delay: 0.8 }}
                className="bg-white/10 backdrop-blur-sm rounded-lg p-6"
              >
                <p className="text-white/90 italic mb-4">
                  &ldquo;Growlyt transformed our marketing. We went from struggling to get leads
                  to having a consistent pipeline of qualified prospects.&rdquo;
                </p>
                <div className="flex items-center gap-3">
                  <div className="h-10 w-10 rounded-full bg-white/20 flex items-center justify-center text-sm font-medium">
                    JD
                  </div>
                  <div>
                    <p className="font-medium">Jane Doe</p>
                    <p className="text-sm text-white/70">CEO, TechStart Inc.</p>
                  </div>
                </div>
              </motion.div>
            </motion.div>
          </div>
        </motion.div>
      </div>
    </div>
  );
}

// Declare gtag for TypeScript
declare global {
  interface Window {
    gtag?: (command: string, event: string, params?: Record<string, unknown>) => void;
  }
}
