'use client';

import { useState, useEffect } from 'react';
import Link from 'next/link';
import { motion, AnimatePresence } from 'framer-motion';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import {
  UserPlus,
  Search,
  MoreHorizontal,
  Mail,
  Shield,
  Trash2,
  RefreshCw,
  XCircle,
  Crown,
  Check,
  Settings2,
} from 'lucide-react';
import { toast } from 'sonner';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { PageLayout } from '@/components/layouts/page-layout';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '@/components/ui/alert-dialog';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { UserAvatar } from '@/components/ui/avatar';
import { useAuthStore } from '@/stores/authStore';
import { organizationApi, type OrganizationMember } from '@/lib/api/organization';
import { inviteMemberSchema, type InviteMemberFormData } from '@/lib/validations/auth';
import type { ApiError } from '@/types/api';

const rolePermissions: Record<string, string[]> = {
  ADMIN: [
    'Manage team members',
    'Access billing settings',
    'Create and edit all content',
    'Manage sites and integrations',
  ],
  EDITOR: [
    'Create and edit content',
    'View analytics and reports',
    'Manage leads',
  ],
  VIEWER: [
    'View content and reports',
    'View leads',
  ],
};

const roleBadgeVariants: Record<string, 'default' | 'secondary' | 'outline'> = {
  OWNER: 'default',
  ADMIN: 'secondary',
  EDITOR: 'outline',
  VIEWER: 'outline',
};

export default function TeamSettingsPage() {
  const { organization, user } = useAuthStore();
  const [members, setMembers] = useState<OrganizationMember[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [searchQuery, setSearchQuery] = useState('');
  const [roleFilter, setRoleFilter] = useState<string>('all');
  const [isInviteModalOpen, setIsInviteModalOpen] = useState(false);
  const [memberToRemove, setMemberToRemove] = useState<OrganizationMember | null>(null);
  const [memberToChangeRole, setMemberToChangeRole] = useState<OrganizationMember | null>(null);
  const [newRole, setNewRole] = useState<string>('');

  const loadMembers = async () => {
    if (!organization) return;

    setIsLoading(true);
    try {
      const response = await organizationApi.getMembers(organization.id);
      setMembers(response.content);
    } catch {
      toast.error('Failed to load team members');
    } finally {
      setIsLoading(false);
    }
  };

  // Load members
  useEffect(() => {
    if (organization) {
      loadMembers();
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [organization]);

  // Filter members
  const filteredMembers = members.filter((member) => {
    const searchLower = searchQuery.toLowerCase();
    const matchesSearch =
      (member.fullName?.toLowerCase() || '').includes(searchLower) ||
      (member.email?.toLowerCase() || '').includes(searchLower);
    const matchesRole = roleFilter === 'all' || member.role === roleFilter;
    return matchesSearch && matchesRole;
  });

  // Separate active members and pending invitations
  const activeMembers = filteredMembers.filter((m) => m.status === 'ACTIVE');
  const pendingInvites = filteredMembers.filter((m) => m.status === 'INVITED');

  const handleInviteMember = async (data: InviteMemberFormData) => {
    if (!organization) return;

    try {
      const newMember = await organizationApi.inviteMember(organization.id, data);
      setMembers((prev) => [...prev, newMember]);
      setIsInviteModalOpen(false);
      toast.success('Invitation sent', {
        description: `An invitation has been sent to ${data.email}.`,
      });
    } catch (error) {
      const apiError = error as ApiError;
      if (apiError.code === 'MEMBER_ALREADY_EXISTS') {
        toast.error('Already a member', {
          description: 'This user is already a member of your organization.',
        });
      } else if (apiError.code === 'INVITATION_ALREADY_SENT') {
        toast.error('Invitation pending', {
          description: 'An invitation has already been sent to this email.',
        });
      } else if (apiError.code === 'MEMBER_LIMIT_REACHED') {
        toast.error('Member limit reached', {
          description: 'Upgrade your plan to invite more team members.',
        });
      } else {
        toast.error('Failed to send invitation', {
          description: apiError.message || 'Please try again.',
        });
      }
    }
  };

  const handleRemoveMember = async () => {
    if (!organization || !memberToRemove) return;

    try {
      await organizationApi.removeMember(organization.id, memberToRemove.userId);
      setMembers((prev) => prev.filter((m) => m.userId !== memberToRemove.userId));
      toast.success('Member removed', {
        description: `${memberToRemove.fullName} has been removed from the team.`,
      });
    } catch (error) {
      const apiError = error as ApiError;
      toast.error('Failed to remove member', {
        description: apiError.message || 'Please try again.',
      });
    } finally {
      setMemberToRemove(null);
    }
  };

  const handleChangeRole = async () => {
    if (!organization || !memberToChangeRole || !newRole) return;

    try {
      const updatedMember = await organizationApi.updateMemberRole(
        organization.id,
        memberToChangeRole.userId,
        { role: newRole as 'ADMIN' | 'EDITOR' | 'VIEWER' }
      );
      setMembers((prev) =>
        prev.map((m) => (m.userId === memberToChangeRole.userId ? updatedMember : m))
      );
      toast.success('Role updated', {
        description: `${memberToChangeRole.fullName} is now ${newRole.toLowerCase()}.`,
      });
    } catch (error) {
      const apiError = error as ApiError;
      toast.error('Failed to update role', {
        description: apiError.message || 'Please try again.',
      });
    } finally {
      setMemberToChangeRole(null);
      setNewRole('');
    }
  };

  const handleResendInvitation = async (member: OrganizationMember) => {
    if (!organization) return;

    try {
      await organizationApi.resendInvitation(organization.id, member.email);
      toast.success('Invitation resent', {
        description: `A new invitation has been sent to ${member.email}.`,
      });
    } catch (error) {
      const apiError = error as ApiError;
      toast.error('Failed to resend invitation', {
        description: apiError.message || 'Please try again.',
      });
    }
  };

  const handleCancelInvitation = async (member: OrganizationMember) => {
    if (!organization) return;

    try {
      await organizationApi.cancelInvitation(organization.id, member.email);
      setMembers((prev) => prev.filter((m) => m.email !== member.email));
      toast.success('Invitation cancelled', {
        description: `The invitation to ${member.email} has been cancelled.`,
      });
    } catch (error) {
      const apiError = error as ApiError;
      toast.error('Failed to cancel invitation', {
        description: apiError.message || 'Please try again.',
      });
    }
  };

  const isOwner = user?.id === members.find((m) => m.role === 'OWNER')?.userId;
  const isAdmin = isOwner || members.find((m) => m.userId === user?.id)?.role === 'ADMIN';

  if (isLoading) {
    return <TeamSkeleton />;
  }

  return (
    <PageLayout
      title="Team Settings"
      description="Manage team members and permissions"
    >
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h2 className="text-xl font-semibold">Team Members</h2>
          <p className="text-sm text-muted-foreground">
            {members.length} member{members.length !== 1 ? 's' : ''} in your organization
          </p>
        </div>
        {isAdmin && (
          <div className="flex items-center gap-2">
            <Link href="/settings/team/roles">
              <Button variant="outline">
                <Settings2 className="mr-2 h-4 w-4" />
                Manage Roles
              </Button>
            </Link>
            <Dialog open={isInviteModalOpen} onOpenChange={setIsInviteModalOpen}>
              <DialogTrigger asChild>
                <Button>
                  <UserPlus className="mr-2 h-4 w-4" />
                  Invite Member
                </Button>
              </DialogTrigger>
              <InviteMemberModal
                onInvite={handleInviteMember}
                onClose={() => setIsInviteModalOpen(false)}
              />
            </Dialog>
          </div>
        )}
      </div>

      {/* Filters */}
      <div className="flex flex-col sm:flex-row gap-4">
        <div className="relative flex-1">
          <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            placeholder="Search members..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="pl-9"
          />
        </div>
        <Select value={roleFilter} onValueChange={setRoleFilter}>
          <SelectTrigger className="w-[180px]">
            <SelectValue placeholder="Filter by role" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="all">All roles</SelectItem>
            <SelectItem value="OWNER">Owner</SelectItem>
            <SelectItem value="ADMIN">Admin</SelectItem>
            <SelectItem value="EDITOR">Editor</SelectItem>
            <SelectItem value="VIEWER">Viewer</SelectItem>
          </SelectContent>
        </Select>
      </div>

      {/* Active members */}
      <Card>
        <CardHeader className="pb-3">
          <CardTitle className="text-base">Active Members</CardTitle>
        </CardHeader>
        <CardContent className="p-0">
          <AnimatePresence>
            {activeMembers.length > 0 ? (
              <div className="divide-y">
                {activeMembers.map((member, index) => (
                  <motion.div
                    key={member.userId}
                    initial={{ opacity: 0, y: 10 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, y: -10 }}
                    transition={{ delay: index * 0.05 }}
                    className="flex items-center justify-between p-4"
                  >
                    <div className="flex items-center gap-3">
                      <UserAvatar
                        user={{
                          name: member.fullName || member.email || 'Unknown',
                          avatarUrl: member.avatarUrl,
                        }}
                      />
                      <div>
                        <div className="flex items-center gap-2">
                          <p className="font-medium">{member.fullName || member.email || 'Unknown'}</p>
                          {member.role === 'OWNER' && (
                            <Crown className="h-4 w-4 text-yellow-500" />
                          )}
                        </div>
                        <p className="text-sm text-muted-foreground">{member.email || ''}</p>
                      </div>
                    </div>

                    <div className="flex items-center gap-3">
                      <Badge variant={roleBadgeVariants[member.role] || 'secondary'}>
                        {member.role ? member.role.charAt(0) + member.role.slice(1).toLowerCase() : 'Unknown'}
                      </Badge>

                      {isAdmin && member.role !== 'OWNER' && member.userId !== user?.id && (
                        <DropdownMenu>
                          <DropdownMenuTrigger asChild>
                            <Button variant="ghost" size="icon-sm">
                              <MoreHorizontal className="h-4 w-4" />
                            </Button>
                          </DropdownMenuTrigger>
                          <DropdownMenuContent align="end">
                            <DropdownMenuItem
                              onClick={() => {
                                setMemberToChangeRole(member);
                                setNewRole(member.role);
                              }}
                            >
                              <Shield className="mr-2 h-4 w-4" />
                              Change role
                            </DropdownMenuItem>
                            <DropdownMenuSeparator />
                            <DropdownMenuItem
                              className="text-destructive"
                              onClick={() => setMemberToRemove(member)}
                            >
                              <Trash2 className="mr-2 h-4 w-4" />
                              Remove member
                            </DropdownMenuItem>
                          </DropdownMenuContent>
                        </DropdownMenu>
                      )}
                    </div>
                  </motion.div>
                ))}
              </div>
            ) : (
              <div className="p-8 text-center text-muted-foreground">
                No members found matching your search.
              </div>
            )}
          </AnimatePresence>
        </CardContent>
      </Card>

      {/* Pending invitations */}
      {pendingInvites.length > 0 && (
        <Card>
          <CardHeader className="pb-3">
            <CardTitle className="text-base">Pending Invitations</CardTitle>
          </CardHeader>
          <CardContent className="p-0">
            <div className="divide-y">
              {pendingInvites.map((member) => (
                <div
                  key={member.email || member.id}
                  className="flex items-center justify-between p-4"
                >
                  <div className="flex items-center gap-3">
                    <div className="h-10 w-10 rounded-full bg-muted flex items-center justify-center">
                      <Mail className="h-4 w-4 text-muted-foreground" />
                    </div>
                    <div>
                      <p className="font-medium">{member.email || 'Unknown'}</p>
                      <p className="text-sm text-muted-foreground">
                        Invited {member.invitedAt ? new Date(member.invitedAt).toLocaleDateString() : 'recently'}
                      </p>
                    </div>
                  </div>

                  <div className="flex items-center gap-2">
                    <Badge variant="outline">{member.role}</Badge>
                    {isAdmin && (
                      <>
                        <Button
                          variant="ghost"
                          size="sm"
                          onClick={() => handleResendInvitation(member)}
                        >
                          <RefreshCw className="mr-2 h-4 w-4" />
                          Resend
                        </Button>
                        <Button
                          variant="ghost"
                          size="sm"
                          onClick={() => handleCancelInvitation(member)}
                        >
                          <XCircle className="mr-2 h-4 w-4" />
                          Cancel
                        </Button>
                      </>
                    )}
                  </div>
                </div>
              ))}
            </div>
          </CardContent>
        </Card>
      )}

      {/* Remove member dialog */}
      <AlertDialog open={!!memberToRemove} onOpenChange={() => setMemberToRemove(null)}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Remove Team Member?</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to remove <strong>{memberToRemove?.fullName}</strong> from
              your organization? They will lose access to all resources.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={handleRemoveMember}
              className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
            >
              Remove Member
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>

      {/* Change role dialog */}
      <Dialog open={!!memberToChangeRole} onOpenChange={() => setMemberToChangeRole(null)}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Change Role</DialogTitle>
            <DialogDescription>
              Change the role for {memberToChangeRole?.fullName}
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4">
            <div className="space-y-2">
              <Label>New Role</Label>
              <Select value={newRole} onValueChange={setNewRole}>
                <SelectTrigger>
                  <SelectValue placeholder="Select role" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="ADMIN">Admin</SelectItem>
                  <SelectItem value="EDITOR">Editor</SelectItem>
                  <SelectItem value="VIEWER">Viewer</SelectItem>
                </SelectContent>
              </Select>
            </div>
            {newRole && (
              <div className="rounded-lg bg-muted p-3">
                <p className="text-sm font-medium mb-2">Permissions:</p>
                <ul className="text-sm text-muted-foreground space-y-1">
                  {rolePermissions[newRole]?.map((permission) => (
                    <li key={permission} className="flex items-center gap-2">
                      <Check className="h-3 w-3 text-green-500" />
                      {permission}
                    </li>
                  ))}
                </ul>
              </div>
            )}
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setMemberToChangeRole(null)}>
              Cancel
            </Button>
            <Button onClick={handleChangeRole} disabled={!newRole || newRole === memberToChangeRole?.role}>
              Update Role
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </PageLayout>
  );
}

function InviteMemberModal({
  onInvite,
  onClose,
}: {
  onInvite: (data: InviteMemberFormData) => Promise<void>;
  onClose: () => void;
}) {
  const [isLoading, setIsLoading] = useState(false);

  const {
    register,
    handleSubmit,
    watch,
    setValue,
    formState: { errors },
    reset,
  } = useForm<InviteMemberFormData>({
    resolver: zodResolver(inviteMemberSchema),
    defaultValues: {
      email: '',
      role: 'EDITOR',
    },
  });

  const selectedRole = watch('role');

  const onSubmit = async (data: InviteMemberFormData) => {
    setIsLoading(true);
    try {
      await onInvite(data);
      reset();
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <DialogContent>
      <DialogHeader>
        <DialogTitle>Invite Team Member</DialogTitle>
        <DialogDescription>
          Send an invitation to join your organization
        </DialogDescription>
      </DialogHeader>

      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
        <div className="space-y-2">
          <Label htmlFor="email" required>
            Email address
          </Label>
          <Input
            id="email"
            type="email"
            placeholder="colleague@company.com"
            leftIcon={<Mail className="h-4 w-4" />}
            error={!!errors.email}
            {...register('email')}
          />
          {errors.email && (
            <p className="text-xs text-destructive">{errors.email.message}</p>
          )}
        </div>

        <div className="space-y-2">
          <Label htmlFor="role" required>
            Role
          </Label>
          <Select
            value={selectedRole}
            onValueChange={(value) => setValue('role', value as 'ADMIN' | 'EDITOR' | 'VIEWER')}
          >
            <SelectTrigger id="role" error={!!errors.role}>
              <SelectValue placeholder="Select role" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="ADMIN">Admin</SelectItem>
              <SelectItem value="EDITOR">Editor</SelectItem>
              <SelectItem value="VIEWER">Viewer</SelectItem>
            </SelectContent>
          </Select>
          {errors.role && (
            <p className="text-xs text-destructive">{errors.role.message}</p>
          )}
        </div>

        {selectedRole && (
          <div className="rounded-lg bg-muted p-3">
            <p className="text-sm font-medium mb-2">Role permissions:</p>
            <ul className="text-sm text-muted-foreground space-y-1">
              {rolePermissions[selectedRole]?.map((permission) => (
                <li key={permission} className="flex items-center gap-2">
                  <Check className="h-3 w-3 text-green-500" />
                  {permission}
                </li>
              ))}
            </ul>
          </div>
        )}

        <DialogFooter>
          <Button type="button" variant="outline" onClick={onClose}>
            Cancel
          </Button>
          <Button type="submit" loading={isLoading}>
            <Mail className="mr-2 h-4 w-4" />
            Send Invitation
          </Button>
        </DialogFooter>
      </form>
    </DialogContent>
  );
}

function TeamSkeleton() {
  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <div className="space-y-2">
          <Skeleton className="h-6 w-32" />
          <Skeleton className="h-4 w-48" />
        </div>
        <Skeleton className="h-10 w-32" />
      </div>

      <div className="flex gap-4">
        <Skeleton className="h-10 flex-1" />
        <Skeleton className="h-10 w-[180px]" />
      </div>

      <Card>
        <CardHeader className="pb-3">
          <Skeleton className="h-5 w-32" />
        </CardHeader>
        <CardContent className="p-0">
          {[1, 2, 3].map((i) => (
            <div key={i} className="flex items-center justify-between p-4 border-b last:border-0">
              <div className="flex items-center gap-3">
                <Skeleton className="h-10 w-10 rounded-full" />
                <div className="space-y-2">
                  <Skeleton className="h-4 w-32" />
                  <Skeleton className="h-3 w-48" />
                </div>
              </div>
              <Skeleton className="h-6 w-16" />
            </div>
          ))}
        </CardContent>
      </Card>
    </div>
  );
}
