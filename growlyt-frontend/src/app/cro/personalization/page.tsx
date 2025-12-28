'use client';

import { useState } from 'react';
import { motion, AnimatePresence, Reorder } from 'framer-motion';
import {
  Wand2,
  Plus,
  Search,
  Filter,
  GripVertical,
  MoreVertical,
  Play,
  Pause,
  Edit,
  Copy,
  Trash2,
  Eye,
  Target,
  Users,
  TrendingUp,
  Calendar,
  Globe,
  Smartphone,
  Monitor,
  MapPin,
  Clock,
  Tag,
  Layers,
  CheckCircle2,
  XCircle,
  ChevronRight,
  Info,
  Settings,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Switch } from '@/components/ui/switch';
import { Progress } from '@/components/ui/progress';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetHeader,
  SheetTitle,
  SheetTrigger,
} from '@/components/ui/sheet';
import { Alert, AlertDescription } from '@/components/ui/alert';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { useCroStore } from '@/stores/croStore';
import {
  usePersonalizationRules,
  useTogglePersonalizationRule,
  useDeletePersonalizationRule,
  useReorderPersonalizationRules,
  usePersonalizationSegments,
} from '@/hooks/useCro';
import { cn, formatNumber, formatPercent, formatDate } from '@/lib/utils';
import type { PersonalizationRule, RuleCondition, PersonalizationChange } from '@/types/cro';

// Seed data
const SEED_RULES: PersonalizationRule[] = [
  {
    id: 'rule-1',
    organizationId: 'org-1',
    websiteId: 'website-1',
    name: 'VIP Customer Welcome',
    description: 'Show personalized welcome message for returning high-value customers',
    isEnabled: true,
    priority: 100,
    conditions: [
      { type: 'visitor_type', operator: 'equals', value: 'returning' },
      { type: 'total_purchases', operator: 'greater_than', value: 5 },
    ],
    targetPages: ['/', '/dashboard'],
    changes: [
      { changeType: 'text', selector: '.hero-title', value: 'Welcome back, valued customer!' },
      { changeType: 'visibility', selector: '.vip-banner', value: 'show' },
    ],
    impressions: 12450,
    conversions: 892,
    conversionRate: 0.0716,
    createdAt: new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString(),
    updatedAt: new Date().toISOString(),
  },
  {
    id: 'rule-2',
    organizationId: 'org-1',
    websiteId: 'website-1',
    name: 'Mobile User Optimization',
    description: 'Simplified layout and larger CTAs for mobile visitors',
    isEnabled: true,
    priority: 90,
    conditions: [
      { type: 'device_type', operator: 'equals', value: 'mobile' },
    ],
    targetPages: ['*'],
    changes: [
      { changeType: 'style', selector: '.cta-button', value: 'padding: 16px 32px; font-size: 18px;' },
      { changeType: 'visibility', selector: '.sidebar', value: 'hide' },
    ],
    impressions: 8920,
    conversions: 534,
    conversionRate: 0.0599,
    createdAt: new Date(Date.now() - 45 * 24 * 60 * 60 * 1000).toISOString(),
    updatedAt: new Date().toISOString(),
  },
  {
    id: 'rule-3',
    organizationId: 'org-1',
    websiteId: 'website-1',
    name: 'Exit Intent Discount',
    description: 'Show discount popup when user shows exit intent',
    isEnabled: false,
    priority: 80,
    conditions: [
      { type: 'exit_intent', operator: 'equals', value: true },
      { type: 'has_cart', operator: 'equals', value: true },
    ],
    targetPages: ['/products/*', '/cart'],
    changes: [
      { changeType: 'visibility', selector: '#exit-popup', value: 'show' },
    ],
    impressions: 3420,
    conversions: 156,
    conversionRate: 0.0456,
    createdAt: new Date(Date.now() - 60 * 24 * 60 * 60 * 1000).toISOString(),
    updatedAt: new Date().toISOString(),
  },
  {
    id: 'rule-4',
    organizationId: 'org-1',
    websiteId: 'website-1',
    name: 'Geo-targeted Pricing',
    description: 'Show localized pricing for EU visitors',
    isEnabled: true,
    priority: 70,
    conditions: [
      { type: 'country', operator: 'in', value: ['DE', 'FR', 'ES', 'IT', 'NL'] },
    ],
    targetPages: ['/pricing'],
    changes: [
      { changeType: 'text', selector: '.currency-symbol', value: 'EUR' },
      { changeType: 'attribute', selector: '.price', value: 'data-currency="EUR"', attributeName: 'data-currency' },
    ],
    impressions: 5670,
    conversions: 423,
    conversionRate: 0.0746,
    createdAt: new Date(Date.now() - 20 * 24 * 60 * 60 * 1000).toISOString(),
    updatedAt: new Date().toISOString(),
  },
  {
    id: 'rule-5',
    organizationId: 'org-1',
    websiteId: 'website-1',
    name: 'Campaign Landing Personalization',
    description: 'Personalize content based on UTM source',
    isEnabled: true,
    priority: 60,
    conditions: [
      { type: 'utm_source', operator: 'equals', value: 'google' },
      { type: 'utm_campaign', operator: 'contains', value: 'summer' },
    ],
    targetPages: ['/landing/*'],
    changes: [
      { changeType: 'text', selector: '.hero-subtitle', value: 'Exclusive offer for Google visitors!' },
    ],
    impressions: 2340,
    conversions: 187,
    conversionRate: 0.0799,
    createdAt: new Date(Date.now() - 10 * 24 * 60 * 60 * 1000).toISOString(),
    updatedAt: new Date().toISOString(),
  },
];

const SEED_SEGMENTS = [
  { id: 'seg-1', name: 'VIP Customers', type: 'BEHAVIOR', estimatedSize: 2340 },
  { id: 'seg-2', name: 'Mobile Users', type: 'TECHNOGRAPHIC', estimatedSize: 12500 },
  { id: 'seg-3', name: 'EU Visitors', type: 'DEMOGRAPHIC', estimatedSize: 5670 },
  { id: 'seg-4', name: 'Cart Abandoners', type: 'BEHAVIOR', estimatedSize: 890 },
];

const CONDITION_TYPES = [
  { value: 'visitor_type', label: 'Visitor Type', icon: Users },
  { value: 'device_type', label: 'Device Type', icon: Smartphone },
  { value: 'country', label: 'Country', icon: MapPin },
  { value: 'referrer', label: 'Referrer', icon: Globe },
  { value: 'utm_source', label: 'UTM Source', icon: Tag },
  { value: 'utm_campaign', label: 'UTM Campaign', icon: Tag },
  { value: 'time_on_site', label: 'Time on Site', icon: Clock },
  { value: 'page_views', label: 'Page Views', icon: Layers },
  { value: 'exit_intent', label: 'Exit Intent', icon: XCircle },
  { value: 'has_cart', label: 'Has Items in Cart', icon: Target },
];

export default function PersonalizationPage() {
  const { setRuleEditorOpen, setEditingRuleId } = useCroStore();
  const [searchQuery, setSearchQuery] = useState('');
  const [statusFilter, setStatusFilter] = useState<'all' | 'enabled' | 'disabled'>('all');
  const [rules, setRules] = useState(SEED_RULES);
  const [showDeleteDialog, setShowDeleteDialog] = useState(false);
  const [deletingRuleId, setDeletingRuleId] = useState<string | null>(null);
  const [showRuleEditor, setShowRuleEditor] = useState(false);
  const [editingRule, setEditingRule] = useState<PersonalizationRule | null>(null);

  // Mutations (using seed data handlers)
  const toggleRule = (ruleId: string) => {
    setRules(prev => prev.map(r =>
      r.id === ruleId ? { ...r, isEnabled: !r.isEnabled } : r
    ));
  };

  const deleteRule = (ruleId: string) => {
    setRules(prev => prev.filter(r => r.id !== ruleId));
    setShowDeleteDialog(false);
    setDeletingRuleId(null);
  };

  const handleReorder = (newOrder: PersonalizationRule[]) => {
    setRules(newOrder.map((r, i) => ({ ...r, priority: 100 - i * 10 })));
  };

  // Filter rules
  const filteredRules = rules.filter(rule => {
    const matchesSearch = rule.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
      rule.description?.toLowerCase().includes(searchQuery.toLowerCase());
    const matchesStatus = statusFilter === 'all' ||
      (statusFilter === 'enabled' && rule.isEnabled) ||
      (statusFilter === 'disabled' && !rule.isEnabled);
    return matchesSearch && matchesStatus;
  });

  // Calculate summary stats
  const stats = {
    totalRules: rules.length,
    activeRules: rules.filter(r => r.isEnabled).length,
    totalImpressions: rules.reduce((sum, r) => sum + r.impressions, 0),
    avgConversionRate: rules.reduce((sum, r) => sum + r.conversionRate, 0) / rules.length,
  };

  return (
    <div className="flex-1 space-y-6 p-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Personalization Rules</h1>
          <p className="text-muted-foreground">
            Create targeted experiences for different visitor segments
          </p>
        </div>
        <div className="flex items-center gap-2">
          <Sheet>
            <SheetTrigger asChild>
              <Button variant="outline">
                <Users className="h-4 w-4 mr-2" />
                Segments
              </Button>
            </SheetTrigger>
            <SheetContent>
              <SheetHeader>
                <SheetTitle>Visitor Segments</SheetTitle>
                <SheetDescription>Pre-defined segments for targeting</SheetDescription>
              </SheetHeader>
              <div className="mt-4 space-y-3">
                {SEED_SEGMENTS.map((segment) => (
                  <div
                    key={segment.id}
                    className="p-3 rounded-lg border hover:border-primary/50 transition-colors"
                  >
                    <div className="flex items-center justify-between">
                      <span className="font-medium">{segment.name}</span>
                      <Badge variant="outline">{segment.type}</Badge>
                    </div>
                    <p className="text-sm text-muted-foreground mt-1">
                      ~{formatNumber(segment.estimatedSize)} visitors
                    </p>
                  </div>
                ))}
                <Button variant="outline" className="w-full">
                  <Plus className="h-4 w-4 mr-2" />
                  Create Segment
                </Button>
              </div>
            </SheetContent>
          </Sheet>
          <Button onClick={() => {
            setEditingRule(null);
            setShowRuleEditor(true);
          }}>
            <Plus className="h-4 w-4 mr-2" />
            New Rule
          </Button>
        </div>
      </div>

      {/* Stats */}
      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
        <StatsCard
          title="Total Rules"
          value={stats.totalRules}
          subtitle={`${stats.activeRules} active`}
          icon={Layers}
        />
        <StatsCard
          title="Active Rules"
          value={stats.activeRules}
          icon={Play}
        />
        <StatsCard
          title="Total Impressions"
          value={formatNumber(stats.totalImpressions)}
          icon={Eye}
        />
        <StatsCard
          title="Avg Conversion Rate"
          value={`${(stats.avgConversionRate * 100).toFixed(2)}%`}
          icon={Target}
        />
      </div>

      {/* Controls */}
      <div className="flex items-center gap-4">
        <div className="relative flex-1 max-w-md">
          <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            placeholder="Search rules..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="pl-9"
          />
        </div>
        <Select value={statusFilter} onValueChange={(v) => setStatusFilter(v as typeof statusFilter)}>
          <SelectTrigger className="w-[140px]">
            <Filter className="h-4 w-4 mr-2" />
            <SelectValue />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="all">All Rules</SelectItem>
            <SelectItem value="enabled">Enabled</SelectItem>
            <SelectItem value="disabled">Disabled</SelectItem>
          </SelectContent>
        </Select>
      </div>

      {/* Info Alert */}
      <Alert>
        <Info className="h-4 w-4" />
        <AlertDescription>
          Rules are evaluated in priority order (highest first). The first matching rule's changes are applied.
          Drag to reorder rules.
        </AlertDescription>
      </Alert>

      {/* Rules List */}
      <Card>
        <CardContent className="p-0">
          {filteredRules.length === 0 ? (
            <div className="flex flex-col items-center justify-center py-12">
              <Wand2 className="h-12 w-12 text-muted-foreground mb-4" />
              <h3 className="text-lg font-medium">No personalization rules</h3>
              <p className="text-muted-foreground mt-1 mb-4">
                Create rules to personalize content for different visitor segments
              </p>
              <Button onClick={() => {
                setEditingRule(null);
                setShowRuleEditor(true);
              }}>
                <Plus className="h-4 w-4 mr-2" />
                Create Your First Rule
              </Button>
            </div>
          ) : (
            <Reorder.Group
              axis="y"
              values={filteredRules}
              onReorder={handleReorder}
              className="divide-y"
            >
              {filteredRules.map((rule) => (
                <Reorder.Item key={rule.id} value={rule}>
                  <RuleCard
                    rule={rule}
                    onToggle={() => toggleRule(rule.id)}
                    onEdit={() => {
                      setEditingRule(rule);
                      setShowRuleEditor(true);
                    }}
                    onDelete={() => {
                      setDeletingRuleId(rule.id);
                      setShowDeleteDialog(true);
                    }}
                    onDuplicate={() => {
                      const newRule = {
                        ...rule,
                        id: `rule-${Date.now()}`,
                        name: `${rule.name} (Copy)`,
                        isEnabled: false,
                        impressions: 0,
                        conversions: 0,
                        conversionRate: 0,
                        createdAt: new Date().toISOString(),
                      };
                      setRules(prev => [newRule, ...prev]);
                    }}
                  />
                </Reorder.Item>
              ))}
            </Reorder.Group>
          )}
        </CardContent>
      </Card>

      {/* Delete Confirmation Dialog */}
      <Dialog open={showDeleteDialog} onOpenChange={setShowDeleteDialog}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Delete Rule</DialogTitle>
            <DialogDescription>
              Are you sure you want to delete this personalization rule? This action cannot be undone.
            </DialogDescription>
          </DialogHeader>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowDeleteDialog(false)}>
              Cancel
            </Button>
            <Button
              variant="destructive"
              onClick={() => deletingRuleId && deleteRule(deletingRuleId)}
            >
              Delete
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Rule Editor Sheet */}
      <Sheet open={showRuleEditor} onOpenChange={setShowRuleEditor}>
        <SheetContent className="sm:max-w-xl overflow-y-auto">
          <SheetHeader>
            <SheetTitle>{editingRule ? 'Edit Rule' : 'Create Rule'}</SheetTitle>
            <SheetDescription>
              Define conditions and changes for this personalization rule
            </SheetDescription>
          </SheetHeader>
          <RuleEditorForm
            rule={editingRule}
            onSave={(rule) => {
              if (editingRule) {
                setRules(prev => prev.map(r => r.id === rule.id ? rule : r));
              } else {
                setRules(prev => [rule, ...prev]);
              }
              setShowRuleEditor(false);
            }}
            onCancel={() => setShowRuleEditor(false)}
          />
        </SheetContent>
      </Sheet>
    </div>
  );
}

// ============================================
// Sub-components
// ============================================

interface StatsCardProps {
  title: string;
  value: string | number;
  subtitle?: string;
  icon: React.ComponentType<{ className?: string }>;
}

function StatsCard({ title, value, subtitle, icon: Icon }: StatsCardProps) {
  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
        <CardTitle className="text-sm font-medium">{title}</CardTitle>
        <Icon className="h-4 w-4 text-muted-foreground" />
      </CardHeader>
      <CardContent>
        <div className="text-2xl font-bold">{value}</div>
        {subtitle && (
          <p className="text-xs text-muted-foreground mt-1">{subtitle}</p>
        )}
      </CardContent>
    </Card>
  );
}

interface RuleCardProps {
  rule: PersonalizationRule;
  onToggle: () => void;
  onEdit: () => void;
  onDelete: () => void;
  onDuplicate: () => void;
}

function RuleCard({ rule, onToggle, onEdit, onDelete, onDuplicate }: RuleCardProps) {
  return (
    <div className="p-4 hover:bg-muted/50 transition-colors">
      <div className="flex items-start gap-4">
        <div className="cursor-grab pt-1">
          <GripVertical className="h-5 w-5 text-muted-foreground" />
        </div>

        <div className="flex-1 min-w-0">
          <div className="flex items-center gap-3 mb-1">
            <h3 className="font-medium truncate">{rule.name}</h3>
            <Badge variant="outline" className="text-xs">
              Priority: {rule.priority}
            </Badge>
            {!rule.isEnabled && (
              <Badge variant="secondary" className="text-xs">
                Paused
              </Badge>
            )}
          </div>

          {rule.description && (
            <p className="text-sm text-muted-foreground mb-2">{rule.description}</p>
          )}

          {/* Conditions */}
          <div className="flex flex-wrap gap-2 mb-3">
            {rule.conditions.map((condition, i) => (
              <Badge key={i} variant="outline" className="text-xs">
                {condition.type}: {condition.operator} {String(condition.value)}
              </Badge>
            ))}
          </div>

          {/* Target Pages */}
          <div className="flex items-center gap-2 text-xs text-muted-foreground mb-3">
            <Globe className="h-3 w-3" />
            <span>Targets: {rule.targetPages.join(', ')}</span>
          </div>

          {/* Stats */}
          <div className="flex items-center gap-6 text-sm">
            <div>
              <span className="text-muted-foreground">Impressions: </span>
              <span className="font-medium">{formatNumber(rule.impressions)}</span>
            </div>
            <div>
              <span className="text-muted-foreground">Conversions: </span>
              <span className="font-medium">{formatNumber(rule.conversions)}</span>
            </div>
            <div>
              <span className="text-muted-foreground">Rate: </span>
              <span className="font-medium">{(rule.conversionRate * 100).toFixed(2)}%</span>
            </div>
          </div>
        </div>

        <div className="flex items-center gap-2">
          <Switch
            checked={rule.isEnabled}
            onCheckedChange={onToggle}
          />
          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button variant="ghost" size="icon">
                <MoreVertical className="h-4 w-4" />
              </Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end">
              <DropdownMenuItem onClick={onEdit}>
                <Edit className="h-4 w-4 mr-2" />
                Edit
              </DropdownMenuItem>
              <DropdownMenuItem onClick={onDuplicate}>
                <Copy className="h-4 w-4 mr-2" />
                Duplicate
              </DropdownMenuItem>
              <DropdownMenuSeparator />
              <DropdownMenuItem onClick={onDelete} className="text-destructive">
                <Trash2 className="h-4 w-4 mr-2" />
                Delete
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
        </div>
      </div>
    </div>
  );
}

interface RuleEditorFormProps {
  rule: PersonalizationRule | null;
  onSave: (rule: PersonalizationRule) => void;
  onCancel: () => void;
}

function RuleEditorForm({ rule, onSave, onCancel }: RuleEditorFormProps) {
  const [name, setName] = useState(rule?.name || '');
  const [description, setDescription] = useState(rule?.description || '');
  const [isEnabled, setIsEnabled] = useState(rule?.isEnabled ?? true);
  const [priority, setPriority] = useState(rule?.priority || 50);
  const [targetPages, setTargetPages] = useState(rule?.targetPages?.join(', ') || '*');
  const [conditions, setConditions] = useState<RuleCondition[]>(rule?.conditions || []);
  const [changes, setChanges] = useState<PersonalizationChange[]>(rule?.changes || []);

  const handleSubmit = () => {
    const newRule: PersonalizationRule = {
      id: rule?.id || `rule-${Date.now()}`,
      organizationId: rule?.organizationId || 'org-1',
      websiteId: rule?.websiteId || 'website-1',
      name,
      description,
      isEnabled,
      priority,
      conditions,
      targetPages: targetPages.split(',').map(p => p.trim()),
      changes,
      impressions: rule?.impressions || 0,
      conversions: rule?.conversions || 0,
      conversionRate: rule?.conversionRate || 0,
      createdAt: rule?.createdAt || new Date().toISOString(),
      updatedAt: new Date().toISOString(),
    };
    onSave(newRule);
  };

  return (
    <div className="mt-6 space-y-6">
      <div className="space-y-4">
        <div>
          <Label>Rule Name</Label>
          <Input
            value={name}
            onChange={(e) => setName(e.target.value)}
            placeholder="e.g., VIP Customer Welcome"
          />
        </div>

        <div>
          <Label>Description</Label>
          <Textarea
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            placeholder="Describe what this rule does..."
          />
        </div>

        <div className="flex items-center justify-between">
          <div>
            <Label>Enabled</Label>
            <p className="text-sm text-muted-foreground">Rule will be active when enabled</p>
          </div>
          <Switch checked={isEnabled} onCheckedChange={setIsEnabled} />
        </div>

        <div>
          <Label>Priority</Label>
          <Input
            type="number"
            value={priority}
            onChange={(e) => setPriority(Number(e.target.value))}
            min={1}
            max={100}
          />
          <p className="text-xs text-muted-foreground mt-1">
            Higher priority rules are evaluated first
          </p>
        </div>

        <div>
          <Label>Target Pages</Label>
          <Input
            value={targetPages}
            onChange={(e) => setTargetPages(e.target.value)}
            placeholder="*, /pricing, /products/*"
          />
          <p className="text-xs text-muted-foreground mt-1">
            Use * for all pages, comma-separated for multiple
          </p>
        </div>
      </div>

      <div>
        <div className="flex items-center justify-between mb-3">
          <Label>Conditions</Label>
          <Button
            variant="outline"
            size="sm"
            onClick={() => setConditions([...conditions, { type: 'visitor_type', operator: 'equals', value: '' }])}
          >
            <Plus className="h-3 w-3 mr-1" />
            Add
          </Button>
        </div>
        <div className="space-y-2">
          {conditions.map((condition, i) => (
            <div key={i} className="flex items-center gap-2 p-3 rounded-lg bg-muted">
              <Select
                value={condition.type}
                onValueChange={(v) => {
                  const newConditions = [...conditions];
                  newConditions[i] = { ...condition, type: v };
                  setConditions(newConditions);
                }}
              >
                <SelectTrigger className="w-[140px]">
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  {CONDITION_TYPES.map((type) => (
                    <SelectItem key={type.value} value={type.value}>
                      {type.label}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
              <Select
                value={condition.operator}
                onValueChange={(v) => {
                  const newConditions = [...conditions];
                  newConditions[i] = { ...condition, operator: v };
                  setConditions(newConditions);
                }}
              >
                <SelectTrigger className="w-[120px]">
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="equals">Equals</SelectItem>
                  <SelectItem value="not_equals">Not Equals</SelectItem>
                  <SelectItem value="contains">Contains</SelectItem>
                  <SelectItem value="greater_than">Greater Than</SelectItem>
                  <SelectItem value="less_than">Less Than</SelectItem>
                  <SelectItem value="in">In List</SelectItem>
                </SelectContent>
              </Select>
              <Input
                className="flex-1"
                value={String(condition.value)}
                onChange={(e) => {
                  const newConditions = [...conditions];
                  newConditions[i] = { ...condition, value: e.target.value };
                  setConditions(newConditions);
                }}
                placeholder="Value"
              />
              <Button
                variant="ghost"
                size="icon"
                onClick={() => setConditions(conditions.filter((_, index) => index !== i))}
              >
                <Trash2 className="h-4 w-4" />
              </Button>
            </div>
          ))}
        </div>
      </div>

      <div>
        <div className="flex items-center justify-between mb-3">
          <Label>Changes</Label>
          <Button
            variant="outline"
            size="sm"
            onClick={() => setChanges([...changes, { changeType: 'text', selector: '', value: '' }])}
          >
            <Plus className="h-3 w-3 mr-1" />
            Add
          </Button>
        </div>
        <div className="space-y-2">
          {changes.map((change, i) => (
            <div key={i} className="flex items-center gap-2 p-3 rounded-lg bg-muted">
              <Select
                value={change.changeType}
                onValueChange={(v) => {
                  const newChanges = [...changes];
                  newChanges[i] = { ...change, changeType: v as PersonalizationChange['changeType'] };
                  setChanges(newChanges);
                }}
              >
                <SelectTrigger className="w-[120px]">
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="text">Text</SelectItem>
                  <SelectItem value="html">HTML</SelectItem>
                  <SelectItem value="style">Style</SelectItem>
                  <SelectItem value="attribute">Attribute</SelectItem>
                  <SelectItem value="visibility">Visibility</SelectItem>
                </SelectContent>
              </Select>
              <Input
                className="w-[140px]"
                value={change.selector || ''}
                onChange={(e) => {
                  const newChanges = [...changes];
                  newChanges[i] = { ...change, selector: e.target.value };
                  setChanges(newChanges);
                }}
                placeholder="Selector"
              />
              <Input
                className="flex-1"
                value={change.value}
                onChange={(e) => {
                  const newChanges = [...changes];
                  newChanges[i] = { ...change, value: e.target.value };
                  setChanges(newChanges);
                }}
                placeholder="Value"
              />
              <Button
                variant="ghost"
                size="icon"
                onClick={() => setChanges(changes.filter((_, index) => index !== i))}
              >
                <Trash2 className="h-4 w-4" />
              </Button>
            </div>
          ))}
        </div>
      </div>

      <div className="flex justify-end gap-2 pt-4 border-t">
        <Button variant="outline" onClick={onCancel}>
          Cancel
        </Button>
        <Button onClick={handleSubmit} disabled={!name}>
          {rule ? 'Save Changes' : 'Create Rule'}
        </Button>
      </div>
    </div>
  );
}
