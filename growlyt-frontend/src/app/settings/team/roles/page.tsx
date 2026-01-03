'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  Shield,
  Plus,
  Edit2,
  Trash2,
  Users,
  Check,
  X,
  AlertTriangle,
  ChevronDown,
  ChevronRight,
  Lock,
  Eye,
  Settings,
  FileText,
  BarChart3,
  Megaphone,
  Globe,
  CreditCard,
  Search,
} from 'lucide-react';
import { useForm, Controller } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { toast } from 'sonner';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { PageLayout } from '@/components/layouts/page-layout';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Switch } from '@/components/ui/switch';
import { Checkbox } from '@/components/ui/checkbox';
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
} from '@/components/ui/dialog';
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
import {
  Collapsible,
  CollapsibleContent,
  CollapsibleTrigger,
} from '@/components/ui/collapsible';
import { rolesApi, type CustomRole, type PermissionCategory } from '@/lib/api/enterprise';

const categoryIcons: Record<string, React.ReactNode> = {
  organization: <Settings className="h-4 w-4" />,
  team: <Users className="h-4 w-4" />,
  content: <FileText className="h-4 w-4" />,
  analytics: <BarChart3 className="h-4 w-4" />,
  campaigns: <Megaphone className="h-4 w-4" />,
  sites: <Globe className="h-4 w-4" />,
  billing: <CreditCard className="h-4 w-4" />,
  security: <Lock className="h-4 w-4" />,
};

const roleSchema = z.object({
  name: z.string().min(2, 'Name must be at least 2 characters'),
  description: z.string().optional(),
  baseRole: z.string().optional(),
  permissions: z.record(z.boolean()),
});

type RoleFormData = z.infer<typeof roleSchema>;

export default function RolesPage() {
  const queryClient = useQueryClient();
  const [showCreateDialog, setShowCreateDialog] = useState(false);
  const [editingRole, setEditingRole] = useState<CustomRole | null>(null);
  const [roleToDelete, setRoleToDelete] = useState<CustomRole | null>(null);
  const [searchQuery, setSearchQuery] = useState('');

  // Fetch roles
  const { data: roles, isLoading: isRolesLoading } = useQuery({
    queryKey: ['custom-roles'],
    queryFn: () => rolesApi.getRoles(),
  });

  // Fetch permissions
  const { data: permissionCategories, isLoading: isPermissionsLoading } = useQuery({
    queryKey: ['permissions'],
    queryFn: () => rolesApi.getPermissions(),
  });

  // Create role mutation
  const createMutation = useMutation({
    mutationFn: (data: RoleFormData) =>
      rolesApi.createRole({
        name: data.name,
        description: data.description,
        baseRole: data.baseRole,
        permissions: data.permissions,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['custom-roles'] });
      toast.success('Role created successfully');
      setShowCreateDialog(false);
    },
    onError: () => {
      toast.error('Failed to create role');
    },
  });

  // Update role mutation
  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: string; data: RoleFormData }) =>
      rolesApi.updateRole(id, {
        name: data.name,
        description: data.description,
        baseRole: data.baseRole,
        permissions: data.permissions,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['custom-roles'] });
      toast.success('Role updated successfully');
      setEditingRole(null);
    },
    onError: () => {
      toast.error('Failed to update role');
    },
  });

  // Delete role mutation
  const deleteMutation = useMutation({
    mutationFn: (id: string) => rolesApi.deleteRole(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['custom-roles'] });
      toast.success('Role deleted successfully');
      setRoleToDelete(null);
    },
    onError: () => {
      toast.error('Failed to delete role');
    },
  });

  const filteredRoles = (roles || []).filter(
    (role) =>
      role.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
      role.description?.toLowerCase().includes(searchQuery.toLowerCase())
  );

  const isLoading = isRolesLoading || isPermissionsLoading;

  if (isLoading) {
    return <RolesSkeleton />;
  }

  return (
    <PageLayout
      title="Custom Roles"
      description="Create and manage custom permission roles for your team"
      breadcrumbs={[
        { label: 'Settings', href: '/settings' },
        { label: 'Team', href: '/settings/team' },
        { label: 'Roles' },
      ]}
    >
      {/* Header Actions */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div className="relative flex-1 max-w-sm">
          <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            placeholder="Search roles..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="pl-9"
          />
        </div>
        <Button onClick={() => setShowCreateDialog(true)}>
          <Plus className="h-4 w-4 mr-2" />
          Create Role
        </Button>
      </div>

      {/* Built-in Roles Info */}
      <Card className="bg-muted/50">
        <CardContent className="p-4">
          <div className="flex items-start gap-3">
            <Shield className="h-5 w-5 text-muted-foreground mt-0.5" />
            <div>
              <p className="font-medium">Built-in Roles</p>
              <p className="text-sm text-muted-foreground mt-1">
                Your organization has built-in roles (Owner, Admin, Editor, Viewer) that cannot be modified.
                Create custom roles to define specific permission sets for your team.
              </p>
            </div>
          </div>
        </CardContent>
      </Card>

      {/* Roles List */}
      <div className="space-y-4">
        {filteredRoles.length > 0 ? (
          filteredRoles.map((role, index) => (
            <motion.div
              key={role.id}
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: index * 0.05 }}
            >
              <Card>
                <CardHeader className="pb-3">
                  <div className="flex items-start justify-between">
                    <div className="flex items-start gap-3">
                      <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-primary/10">
                        <Shield className="h-5 w-5 text-primary" />
                      </div>
                      <div>
                        <div className="flex items-center gap-2">
                          <CardTitle className="text-lg">{role.name}</CardTitle>
                          {!role.isActive && (
                            <Badge variant="secondary">Inactive</Badge>
                          )}
                        </div>
                        {role.description && (
                          <CardDescription className="mt-1">
                            {role.description}
                          </CardDescription>
                        )}
                      </div>
                    </div>
                    <div className="flex items-center gap-2">
                      <Button
                        variant="ghost"
                        size="sm"
                        onClick={() => setEditingRole(role)}
                      >
                        <Edit2 className="h-4 w-4" />
                      </Button>
                      <Button
                        variant="ghost"
                        size="sm"
                        onClick={() => setRoleToDelete(role)}
                        disabled={(role.memberCount ?? 0) > 0}
                      >
                        <Trash2 className="h-4 w-4" />
                      </Button>
                    </div>
                  </div>
                </CardHeader>
                <CardContent>
                  <div className="flex flex-wrap items-center gap-4 text-sm">
                    <div className="flex items-center gap-2 text-muted-foreground">
                      <Users className="h-4 w-4" />
                      <span>{role.memberCount || 0} members</span>
                    </div>
                    <div className="flex items-center gap-2 text-muted-foreground">
                      <Lock className="h-4 w-4" />
                      <span>{role.permissionCount} permissions</span>
                    </div>
                    {role.baseRole && (
                      <Badge variant="outline">Based on {role.baseRole}</Badge>
                    )}
                  </div>

                  {/* Permission Preview */}
                  {role.permissions && role.permissions.length > 0 && (
                    <div className="mt-4 pt-4 border-t">
                      <p className="text-sm font-medium text-muted-foreground mb-2">
                        Key Permissions
                      </p>
                      <div className="flex flex-wrap gap-2">
                        {role.permissions.slice(0, 6).map((perm) => (
                          <Badge key={perm} variant="secondary" className="text-xs">
                            {perm.replace(/_/g, ' ')}
                          </Badge>
                        ))}
                        {role.permissions.length > 6 && (
                          <Badge variant="outline" className="text-xs">
                            +{role.permissions.length - 6} more
                          </Badge>
                        )}
                      </div>
                    </div>
                  )}
                </CardContent>
              </Card>
            </motion.div>
          ))
        ) : (
          <Card>
            <CardContent className="p-12 text-center">
              <Shield className="h-12 w-12 mx-auto text-muted-foreground/50 mb-4" />
              <h3 className="text-lg font-medium mb-2">No custom roles</h3>
              <p className="text-sm text-muted-foreground mb-4">
                Create custom roles to define specific permission sets for your team members.
              </p>
              <Button onClick={() => setShowCreateDialog(true)}>
                <Plus className="h-4 w-4 mr-2" />
                Create Your First Role
              </Button>
            </CardContent>
          </Card>
        )}
      </div>

      {/* Create Role Dialog */}
      <Dialog open={showCreateDialog} onOpenChange={setShowCreateDialog}>
        <DialogContent className="max-w-2xl max-h-[90vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>Create Custom Role</DialogTitle>
            <DialogDescription>
              Define a new role with specific permissions for your team
            </DialogDescription>
          </DialogHeader>
          <RoleForm
            permissionCategories={permissionCategories || []}
            onSubmit={(data) => createMutation.mutate(data)}
            isLoading={createMutation.isPending}
            onCancel={() => setShowCreateDialog(false)}
          />
        </DialogContent>
      </Dialog>

      {/* Edit Role Dialog */}
      <Dialog open={!!editingRole} onOpenChange={() => setEditingRole(null)}>
        <DialogContent className="max-w-2xl max-h-[90vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>Edit Role</DialogTitle>
            <DialogDescription>
              Modify the permissions for {editingRole?.name}
            </DialogDescription>
          </DialogHeader>
          {editingRole && (
            <RoleForm
              permissionCategories={permissionCategories || []}
              initialData={{
                name: editingRole.name,
                description: editingRole.description || '',
                baseRole: editingRole.baseRole,
                permissions: editingRole.permissionMap || {},
              }}
              onSubmit={(data) =>
                updateMutation.mutate({ id: editingRole.id, data })
              }
              isLoading={updateMutation.isPending}
              onCancel={() => setEditingRole(null)}
            />
          )}
        </DialogContent>
      </Dialog>

      {/* Delete Confirmation Dialog */}
      <AlertDialog open={!!roleToDelete} onOpenChange={() => setRoleToDelete(null)}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Role?</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete the role &quot;{roleToDelete?.name}&quot;?
              This action cannot be undone.
              {roleToDelete?.memberCount && roleToDelete.memberCount > 0 && (
                <span className="block mt-2 text-red-600">
                  <AlertTriangle className="h-4 w-4 inline mr-1" />
                  This role has {roleToDelete.memberCount} member(s) assigned.
                  You must reassign them first.
                </span>
              )}
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={() => roleToDelete && deleteMutation.mutate(roleToDelete.id)}
              className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
              disabled={(roleToDelete?.memberCount ?? 0) > 0}
            >
              Delete Role
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </PageLayout>
  );
}

function RoleForm({
  permissionCategories,
  initialData,
  onSubmit,
  isLoading,
  onCancel,
}: {
  permissionCategories: PermissionCategory[];
  initialData?: Partial<RoleFormData>;
  onSubmit: (data: RoleFormData) => void;
  isLoading: boolean;
  onCancel: () => void;
}) {
  const [expandedCategories, setExpandedCategories] = useState<Set<string>>(new Set());

  // Build default permissions from categories
  const defaultPermissions: Record<string, boolean> = {};
  permissionCategories.forEach((cat) => {
    cat.permissions.forEach((perm) => {
      defaultPermissions[perm.code] = false;
    });
  });

  const {
    register,
    handleSubmit,
    control,
    watch,
    setValue,
    formState: { errors },
  } = useForm<RoleFormData>({
    resolver: zodResolver(roleSchema),
    defaultValues: {
      name: initialData?.name || '',
      description: initialData?.description || '',
      baseRole: initialData?.baseRole || '',
      permissions: initialData?.permissions || defaultPermissions,
    },
  });

  const permissions = watch('permissions');

  const toggleCategory = (categoryId: string) => {
    setExpandedCategories((prev) => {
      const next = new Set(prev);
      if (next.has(categoryId)) {
        next.delete(categoryId);
      } else {
        next.add(categoryId);
      }
      return next;
    });
  };

  const toggleAllInCategory = (category: PermissionCategory, checked: boolean) => {
    const newPermissions = { ...permissions };
    category.permissions.forEach((perm) => {
      newPermissions[perm.code] = checked;
    });
    setValue('permissions', newPermissions);
  };

  const getCategoryPermissionCount = (category: PermissionCategory) => {
    return category.permissions.filter((p) => permissions[p.code]).length;
  };

  const totalSelectedPermissions = Object.values(permissions).filter(Boolean).length;

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
      {/* Basic Info */}
      <div className="space-y-4">
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div className="space-y-2">
            <Label htmlFor="name" required>
              Role Name
            </Label>
            <Input
              id="name"
              placeholder="e.g., Marketing Manager"
              error={!!errors.name}
              {...register('name')}
            />
            {errors.name && (
              <p className="text-xs text-destructive">{errors.name.message}</p>
            )}
          </div>

          <div className="space-y-2">
            <Label htmlFor="baseRole">Base Role (optional)</Label>
            <Controller
              name="baseRole"
              control={control}
              render={({ field }) => (
                <Select value={field.value} onValueChange={field.onChange}>
                  <SelectTrigger>
                    <SelectValue placeholder="Select base role" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="">None</SelectItem>
                    <SelectItem value="ADMIN">Admin</SelectItem>
                    <SelectItem value="EDITOR">Editor</SelectItem>
                    <SelectItem value="VIEWER">Viewer</SelectItem>
                  </SelectContent>
                </Select>
              )}
            />
          </div>
        </div>

        <div className="space-y-2">
          <Label htmlFor="description">Description</Label>
          <Textarea
            id="description"
            placeholder="Describe what this role is for..."
            {...register('description')}
          />
        </div>
      </div>

      {/* Permissions */}
      <div className="space-y-4">
        <div className="flex items-center justify-between">
          <div>
            <h3 className="font-medium">Permissions</h3>
            <p className="text-sm text-muted-foreground">
              {totalSelectedPermissions} permissions selected
            </p>
          </div>
        </div>

        <div className="border rounded-lg divide-y">
          {permissionCategories.map((category) => {
            const isExpanded = expandedCategories.has(category.id);
            const selectedCount = getCategoryPermissionCount(category);
            const allSelected = selectedCount === category.permissions.length;
            const someSelected = selectedCount > 0 && !allSelected;

            return (
              <Collapsible
                key={category.id}
                open={isExpanded}
                onOpenChange={() => toggleCategory(category.id)}
              >
                <CollapsibleTrigger asChild>
                  <div className="flex items-center justify-between p-4 cursor-pointer hover:bg-muted/50 transition-colors">
                    <div className="flex items-center gap-3">
                      {isExpanded ? (
                        <ChevronDown className="h-4 w-4" />
                      ) : (
                        <ChevronRight className="h-4 w-4" />
                      )}
                      <div className="flex h-8 w-8 items-center justify-center rounded bg-muted">
                        {categoryIcons[category.category] || <Lock className="h-4 w-4" />}
                      </div>
                      <div>
                        <p className="font-medium">{category.displayName}</p>
                        {category.description && (
                          <p className="text-xs text-muted-foreground">
                            {category.description}
                          </p>
                        )}
                      </div>
                    </div>
                    <div className="flex items-center gap-3">
                      <Badge variant="secondary">
                        {selectedCount}/{category.permissions.length}
                      </Badge>
                      <Checkbox
                        checked={allSelected}
                        ref={(el) => {
                          if (el) {
                            (el as HTMLButtonElement & { indeterminate?: boolean }).indeterminate = someSelected;
                          }
                        }}
                        onCheckedChange={(checked) => {
                          toggleAllInCategory(category, !!checked);
                        }}
                        onClick={(e) => e.stopPropagation()}
                      />
                    </div>
                  </div>
                </CollapsibleTrigger>
                <CollapsibleContent>
                  <div className="px-4 pb-4 space-y-2">
                    {category.permissions.map((perm) => (
                      <div
                        key={perm.code}
                        className="flex items-center justify-between p-3 rounded-lg bg-muted/30 hover:bg-muted/50 transition-colors"
                      >
                        <div className="flex-1">
                          <div className="flex items-center gap-2">
                            <p className="text-sm font-medium">{perm.displayName}</p>
                            {perm.isSensitive && (
                              <Badge variant="outline" className="text-xs text-orange-600 border-orange-300">
                                <AlertTriangle className="h-3 w-3 mr-1" />
                                Sensitive
                              </Badge>
                            )}
                          </div>
                          {perm.description && (
                            <p className="text-xs text-muted-foreground mt-0.5">
                              {perm.description}
                            </p>
                          )}
                        </div>
                        <Controller
                          name={`permissions.${perm.code}`}
                          control={control}
                          render={({ field }) => (
                            <Switch
                              checked={field.value}
                              onCheckedChange={field.onChange}
                            />
                          )}
                        />
                      </div>
                    ))}
                  </div>
                </CollapsibleContent>
              </Collapsible>
            );
          })}
        </div>
      </div>

      <DialogFooter>
        <Button type="button" variant="outline" onClick={onCancel}>
          Cancel
        </Button>
        <Button type="submit" loading={isLoading}>
          {initialData ? 'Save Changes' : 'Create Role'}
        </Button>
      </DialogFooter>
    </form>
  );
}

function RolesSkeleton() {
  return (
    <PageLayout
      title="Custom Roles"
      description="Create and manage custom permission roles for your team"
    >
      <div className="space-y-6">
        <div className="flex justify-between items-center">
          <Skeleton className="h-10 w-64" />
          <Skeleton className="h-10 w-32" />
        </div>

        <Skeleton className="h-20 w-full" />

        {[1, 2, 3].map((i) => (
          <Card key={i}>
            <CardHeader>
              <div className="flex items-center gap-3">
                <Skeleton className="h-10 w-10 rounded-lg" />
                <div className="space-y-2">
                  <Skeleton className="h-5 w-32" />
                  <Skeleton className="h-4 w-48" />
                </div>
              </div>
            </CardHeader>
            <CardContent>
              <div className="flex gap-4">
                <Skeleton className="h-4 w-24" />
                <Skeleton className="h-4 w-32" />
              </div>
            </CardContent>
          </Card>
        ))}
      </div>
    </PageLayout>
  );
}
