'use client';

import * as React from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Globe,
  ArrowRight,
  ArrowLeft,
  Copy,
  CheckCircle2,
  XCircle,
  Clock,
  Loader2,
  RefreshCcw,
  AlertCircle,
} from 'lucide-react';
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogDescription,
} from '@/components/ui/dialog';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Checkbox } from '@/components/ui/checkbox';
import { cn } from '@/lib/utils';
import { toast } from 'sonner';

interface AddDomainModalProps {
  isOpen: boolean;
  onClose: () => void;
  onAddDomain: (domain: string, isPrimary: boolean) => Promise<{
    success: boolean;
    domain?: {
      id: string;
      dnsRecords: { type: string; name: string; value: string; status: string }[];
    };
    error?: string
  }>;
  onVerifyDns: (domainId: string) => Promise<{ verified: boolean }>;
}

type Step = 'enter' | 'dns' | 'success';

export function AddDomainModal({
  isOpen,
  onClose,
  onAddDomain,
  onVerifyDns,
}: AddDomainModalProps) {
  const [step, setStep] = React.useState<Step>('enter');
  const [domain, setDomain] = React.useState('');
  const [isPrimary, setIsPrimary] = React.useState(false);
  const [isLoading, setIsLoading] = React.useState(false);
  const [isVerifying, setIsVerifying] = React.useState(false);
  const [domainId, setDomainId] = React.useState<string | null>(null);
  const [dnsRecords, setDnsRecords] = React.useState<
    { type: string; name: string; value: string; status: string }[]
  >([]);
  const [error, setError] = React.useState<string | null>(null);
  const [verificationAttempts, setVerificationAttempts] = React.useState(0);

  const resetState = () => {
    setStep('enter');
    setDomain('');
    setIsPrimary(false);
    setIsLoading(false);
    setIsVerifying(false);
    setDomainId(null);
    setDnsRecords([]);
    setError(null);
    setVerificationAttempts(0);
  };

  const handleClose = () => {
    resetState();
    onClose();
  };

  const handleContinue = async () => {
    if (!domain.trim()) {
      setError('Please enter a domain');
      return;
    }

    // Basic domain validation
    const domainRegex = /^[a-zA-Z0-9][a-zA-Z0-9-_.]*\.[a-zA-Z]{2,}$/;
    if (!domainRegex.test(domain.trim())) {
      setError('Please enter a valid domain (e.g., www.example.com)');
      return;
    }

    setError(null);
    setIsLoading(true);

    try {
      const result = await onAddDomain(domain.trim(), isPrimary);

      if (result.success && result.domain) {
        setDomainId(result.domain.id);
        setDnsRecords(result.domain.dnsRecords);
        setStep('dns');
      } else {
        setError(result.error || 'Failed to add domain');
      }
    } catch (err) {
      setError('Failed to add domain. Please try again.');
    } finally {
      setIsLoading(false);
    }
  };

  const handleVerifyDns = async () => {
    if (!domainId) return;

    setIsVerifying(true);
    setVerificationAttempts((prev) => prev + 1);

    try {
      const result = await onVerifyDns(domainId);

      if (result.verified) {
        setStep('success');
      } else {
        toast.error('DNS not verified yet. Please ensure the records are configured and try again.');
      }
    } catch (err) {
      toast.error('Failed to verify DNS. Please try again.');
    } finally {
      setIsVerifying(false);
    }
  };

  const handleCopyValue = (value: string) => {
    navigator.clipboard.writeText(value);
    toast.success('Copied to clipboard');
  };

  return (
    <Dialog open={isOpen} onOpenChange={handleClose}>
      <DialogContent className="max-w-lg">
        <DialogHeader>
          <DialogTitle>
            {step === 'enter' && 'Add Custom Domain'}
            {step === 'dns' && 'Configure DNS'}
            {step === 'success' && 'Domain Added'}
          </DialogTitle>
          <DialogDescription>
            {step === 'enter' && 'Connect your custom domain to your website.'}
            {step === 'dns' && 'Add these DNS records at your domain registrar.'}
            {step === 'success' && 'Your domain has been configured successfully.'}
          </DialogDescription>
        </DialogHeader>

        <AnimatePresence mode="wait">
          {step === 'enter' && (
            <motion.div
              key="enter"
              initial={{ opacity: 0, x: -20 }}
              animate={{ opacity: 1, x: 0 }}
              exit={{ opacity: 0, x: 20 }}
              className="space-y-4 pt-4"
            >
              <div className="space-y-2">
                <Label htmlFor="domain">Domain</Label>
                <div className="relative">
                  <Globe className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
                  <Input
                    id="domain"
                    placeholder="www.example.com"
                    value={domain}
                    onChange={(e) => {
                      setDomain(e.target.value);
                      setError(null);
                    }}
                    className="pl-9"
                  />
                </div>
                {error && (
                  <p className="text-sm text-destructive flex items-center gap-1">
                    <AlertCircle className="h-4 w-4" />
                    {error}
                  </p>
                )}
              </div>

              <div className="flex items-center gap-2">
                <Checkbox
                  id="primary"
                  checked={isPrimary}
                  onCheckedChange={(checked) => setIsPrimary(checked as boolean)}
                />
                <Label htmlFor="primary" className="text-sm font-normal cursor-pointer">
                  Set as primary domain
                </Label>
              </div>

              <div className="flex justify-end gap-2 pt-4">
                <Button variant="outline" onClick={handleClose}>
                  Cancel
                </Button>
                <Button onClick={handleContinue} disabled={isLoading}>
                  {isLoading ? (
                    <>
                      <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                      Adding...
                    </>
                  ) : (
                    <>
                      Continue
                      <ArrowRight className="h-4 w-4 ml-2" />
                    </>
                  )}
                </Button>
              </div>
            </motion.div>
          )}

          {step === 'dns' && (
            <motion.div
              key="dns"
              initial={{ opacity: 0, x: -20 }}
              animate={{ opacity: 1, x: 0 }}
              exit={{ opacity: 0, x: 20 }}
              className="space-y-4 pt-4"
            >
              <div className="space-y-3">
                {dnsRecords.map((record, index) => (
                  <div
                    key={index}
                    className="p-4 rounded-lg border bg-muted/30"
                  >
                    <div className="grid grid-cols-2 gap-4 text-sm">
                      <div>
                        <span className="text-xs text-muted-foreground block mb-1">Type</span>
                        <span className="font-mono font-medium">{record.type}</span>
                      </div>
                      <div>
                        <span className="text-xs text-muted-foreground block mb-1">Name</span>
                        <span className="font-mono font-medium">{record.name}</span>
                      </div>
                      <div className="col-span-2">
                        <span className="text-xs text-muted-foreground block mb-1">Value</span>
                        <div className="flex items-center gap-2">
                          <code className="flex-1 p-2 bg-background rounded border text-xs break-all">
                            {record.value}
                          </code>
                          <Button
                            variant="outline"
                            size="sm"
                            onClick={() => handleCopyValue(record.value)}
                          >
                            <Copy className="h-4 w-4" />
                          </Button>
                        </div>
                      </div>
                    </div>
                  </div>
                ))}
              </div>

              <div className="p-3 rounded-lg bg-yellow-50 dark:bg-yellow-950/30 border border-yellow-200 dark:border-yellow-900">
                <p className="text-sm text-yellow-800 dark:text-yellow-200">
                  DNS changes can take up to 48 hours to propagate, but usually happen within minutes.
                </p>
              </div>

              <div className="flex items-center justify-between pt-4">
                <Button
                  variant="ghost"
                  onClick={() => setStep('enter')}
                >
                  <ArrowLeft className="h-4 w-4 mr-2" />
                  Back
                </Button>

                <div className="flex items-center gap-2">
                  {verificationAttempts > 0 && (
                    <span className="text-sm text-muted-foreground">
                      {verificationAttempts} attempt{verificationAttempts > 1 ? 's' : ''}
                    </span>
                  )}
                  <Button onClick={handleVerifyDns} disabled={isVerifying}>
                    {isVerifying ? (
                      <>
                        <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                        Verifying...
                      </>
                    ) : (
                      <>
                        <RefreshCcw className="h-4 w-4 mr-2" />
                        Verify DNS
                      </>
                    )}
                  </Button>
                </div>
              </div>
            </motion.div>
          )}

          {step === 'success' && (
            <motion.div
              key="success"
              initial={{ opacity: 0, scale: 0.95 }}
              animate={{ opacity: 1, scale: 1 }}
              exit={{ opacity: 0 }}
              className="py-8 text-center"
            >
              <motion.div
                initial={{ scale: 0 }}
                animate={{ scale: 1 }}
                transition={{ delay: 0.2, type: 'spring' }}
                className="h-16 w-16 rounded-full bg-green-100 dark:bg-green-900/30 flex items-center justify-center mx-auto mb-4"
              >
                <CheckCircle2 className="h-8 w-8 text-green-600" />
              </motion.div>
              <h3 className="text-lg font-semibold mb-2">Domain Configured!</h3>
              <p className="text-sm text-muted-foreground mb-6">
                <strong>{domain}</strong> has been added to your website.
                SSL certificate will be provisioned automatically.
              </p>
              <Button onClick={handleClose}>Done</Button>
            </motion.div>
          )}
        </AnimatePresence>
      </DialogContent>
    </Dialog>
  );
}
