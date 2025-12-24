'use client';

import * as React from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { useForm, useFieldArray, Controller } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import * as z from 'zod';
import {
  X,
  Image as ImageIcon,
  Plus,
  Trash2,
  GripVertical,
  Upload,
  Link as LinkIcon,
  AlignLeft,
  AlignCenter,
  AlignRight,
  Eye,
  EyeOff,
  Settings,
  Palette,
  Type,
  Loader2,
  ChevronDown,
  ChevronUp,
  ExternalLink,
  Star,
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
import { Textarea } from '@/components/ui/textarea';
import { Checkbox } from '@/components/ui/checkbox';
import { Slider } from '@/components/ui/slider';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Separator } from '@/components/ui/separator';
import { Badge } from '@/components/ui/badge';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Collapsible,
  CollapsibleContent,
  CollapsibleTrigger,
} from '@/components/ui/collapsible';
import { cn } from '@/lib/utils';
import type { PageSection } from '@/types/models';

interface SectionEditorModalProps {
  section: PageSection | null;
  isOpen: boolean;
  onClose: () => void;
  onSave: (sectionId: string, content: Record<string, unknown>, settings: Record<string, unknown>) => void;
  isSaving?: boolean;
}

// Section content schemas
const heroContentSchema = z.object({
  headline: z.string().min(1, 'Headline is required'),
  subheadline: z.string().optional(),
  primaryButtonText: z.string().optional(),
  primaryButtonUrl: z.string().optional(),
  secondaryButtonText: z.string().optional(),
  secondaryButtonUrl: z.string().optional(),
  backgroundImage: z.string().optional(),
  overlayOpacity: z.number().min(0).max(100).optional(),
});

const heroSettingsSchema = z.object({
  layout: z.enum(['left', 'center', 'right']).optional(),
  height: z.enum(['auto', 'fullscreen', 'large', 'medium']).optional(),
  showOverlay: z.boolean().optional(),
  textColor: z.enum(['light', 'dark']).optional(),
});

const valuePropContentSchema = z.object({
  headline: z.string().optional(),
  subheadline: z.string().optional(),
  items: z.array(z.object({
    icon: z.string().optional(),
    title: z.string().min(1, 'Title is required'),
    description: z.string().optional(),
  })).optional(),
});

const testimonialContentSchema = z.object({
  headline: z.string().optional(),
  items: z.array(z.object({
    quote: z.string().min(1, 'Quote is required'),
    authorName: z.string().min(1, 'Author name is required'),
    authorTitle: z.string().optional(),
    authorCompany: z.string().optional(),
    authorImage: z.string().optional(),
    rating: z.number().min(1).max(5).optional(),
  })).optional(),
});

const ctaContentSchema = z.object({
  headline: z.string().min(1, 'Headline is required'),
  subheadline: z.string().optional(),
  buttonText: z.string().optional(),
  buttonUrl: z.string().optional(),
  secondaryText: z.string().optional(),
  backgroundImage: z.string().optional(),
});

const textContentSchema = z.object({
  title: z.string().optional(),
  body: z.string().min(1, 'Body content is required'),
});

const featuresContentSchema = z.object({
  headline: z.string().optional(),
  subheadline: z.string().optional(),
  items: z.array(z.object({
    icon: z.string().optional(),
    title: z.string().min(1, 'Title is required'),
    description: z.string().optional(),
    link: z.string().optional(),
  })).optional(),
});

const pricingContentSchema = z.object({
  headline: z.string().optional(),
  subheadline: z.string().optional(),
  plans: z.array(z.object({
    name: z.string().min(1, 'Plan name is required'),
    price: z.string().min(1, 'Price is required'),
    period: z.string().optional(),
    description: z.string().optional(),
    features: z.array(z.string()).optional(),
    buttonText: z.string().optional(),
    buttonUrl: z.string().optional(),
    isPopular: z.boolean().optional(),
  })).optional(),
});

const contactContentSchema = z.object({
  headline: z.string().optional(),
  subheadline: z.string().optional(),
  email: z.string().email().optional().or(z.literal('')),
  phone: z.string().optional(),
  address: z.string().optional(),
  showForm: z.boolean().optional(),
  formFields: z.array(z.object({
    name: z.string(),
    label: z.string(),
    type: z.enum(['text', 'email', 'phone', 'textarea']),
    required: z.boolean().optional(),
  })).optional(),
});

const faqContentSchema = z.object({
  headline: z.string().optional(),
  subheadline: z.string().optional(),
  items: z.array(z.object({
    question: z.string().min(1, 'Question is required'),
    answer: z.string().min(1, 'Answer is required'),
  })).optional(),
});

const teamContentSchema = z.object({
  headline: z.string().optional(),
  subheadline: z.string().optional(),
  members: z.array(z.object({
    name: z.string().min(1, 'Name is required'),
    title: z.string().optional(),
    bio: z.string().optional(),
    image: z.string().optional(),
    email: z.string().optional(),
    linkedin: z.string().optional(),
    twitter: z.string().optional(),
  })).optional(),
});

const statsContentSchema = z.object({
  headline: z.string().optional(),
  items: z.array(z.object({
    value: z.string().min(1, 'Value is required'),
    label: z.string().min(1, 'Label is required'),
    prefix: z.string().optional(),
    suffix: z.string().optional(),
  })).optional(),
});

const logoCloudContentSchema = z.object({
  headline: z.string().optional(),
  logos: z.array(z.object({
    name: z.string().min(1, 'Name is required'),
    imageUrl: z.string().min(1, 'Image URL is required'),
    linkUrl: z.string().optional(),
  })).optional(),
});

type HeroContent = z.infer<typeof heroContentSchema>;
type HeroSettings = z.infer<typeof heroSettingsSchema>;

export function SectionEditorModal({
  section,
  isOpen,
  onClose,
  onSave,
  isSaving = false,
}: SectionEditorModalProps) {
  const [activeTab, setActiveTab] = React.useState<'content' | 'settings'>('content');

  const handleSave = (content: Record<string, unknown>, settings: Record<string, unknown>) => {
    if (section) {
      onSave(section.id, content, settings);
    }
  };

  if (!section) return null;

  return (
    <Dialog open={isOpen} onOpenChange={(open) => !open && onClose()}>
      <DialogContent className="max-w-3xl max-h-[90vh] overflow-hidden flex flex-col">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            Edit {section.name || section.sectionType.replace(/_/g, ' ')} Section
          </DialogTitle>
          <DialogDescription>
            Customize the content and settings for this section.
          </DialogDescription>
        </DialogHeader>

        <Tabs value={activeTab} onValueChange={(v) => setActiveTab(v as typeof activeTab)} className="flex-1 flex flex-col min-h-0">
          <TabsList className="grid w-full grid-cols-2">
            <TabsTrigger value="content" className="flex items-center gap-2">
              <Type className="h-4 w-4" />
              Content
            </TabsTrigger>
            <TabsTrigger value="settings" className="flex items-center gap-2">
              <Settings className="h-4 w-4" />
              Settings
            </TabsTrigger>
          </TabsList>

          <div className="flex-1 overflow-y-auto py-4">
            <SectionEditorContent
              section={section}
              activeTab={activeTab}
              onSave={handleSave}
              isSaving={isSaving}
              onClose={onClose}
            />
          </div>
        </Tabs>
      </DialogContent>
    </Dialog>
  );
}

interface SectionEditorContentProps {
  section: PageSection;
  activeTab: 'content' | 'settings';
  onSave: (content: Record<string, unknown>, settings: Record<string, unknown>) => void;
  isSaving: boolean;
  onClose: () => void;
}

function SectionEditorContent({
  section,
  activeTab,
  onSave,
  isSaving,
  onClose,
}: SectionEditorContentProps) {
  // Render the appropriate editor based on section type
  switch (section.sectionType) {
    case 'HERO':
      return (
        <HeroSectionEditor
          section={section}
          activeTab={activeTab}
          onSave={onSave}
          isSaving={isSaving}
          onClose={onClose}
        />
      );
    case 'VALUE_PROPS':
    case 'FEATURES':
      return (
        <FeaturesSectionEditor
          section={section}
          activeTab={activeTab}
          onSave={onSave}
          isSaving={isSaving}
          onClose={onClose}
        />
      );
    case 'TESTIMONIALS':
      return (
        <TestimonialsSectionEditor
          section={section}
          activeTab={activeTab}
          onSave={onSave}
          isSaving={isSaving}
          onClose={onClose}
        />
      );
    case 'CTA':
      return (
        <CTASectionEditor
          section={section}
          activeTab={activeTab}
          onSave={onSave}
          isSaving={isSaving}
          onClose={onClose}
        />
      );
    case 'TEXT':
      return (
        <TextSectionEditor
          section={section}
          activeTab={activeTab}
          onSave={onSave}
          isSaving={isSaving}
          onClose={onClose}
        />
      );
    case 'PRICING':
      return (
        <PricingSectionEditor
          section={section}
          activeTab={activeTab}
          onSave={onSave}
          isSaving={isSaving}
          onClose={onClose}
        />
      );
    case 'CONTACT':
      return (
        <ContactSectionEditor
          section={section}
          activeTab={activeTab}
          onSave={onSave}
          isSaving={isSaving}
          onClose={onClose}
        />
      );
    case 'FAQ':
      return (
        <FAQSectionEditor
          section={section}
          activeTab={activeTab}
          onSave={onSave}
          isSaving={isSaving}
          onClose={onClose}
        />
      );
    case 'TEAM':
      return (
        <TeamSectionEditor
          section={section}
          activeTab={activeTab}
          onSave={onSave}
          isSaving={isSaving}
          onClose={onClose}
        />
      );
    case 'STATS':
      return (
        <StatsSectionEditor
          section={section}
          activeTab={activeTab}
          onSave={onSave}
          isSaving={isSaving}
          onClose={onClose}
        />
      );
    case 'LOGO_CLOUD':
      return (
        <LogoCloudSectionEditor
          section={section}
          activeTab={activeTab}
          onSave={onSave}
          isSaving={isSaving}
          onClose={onClose}
        />
      );
    default:
      return (
        <GenericSectionEditor
          section={section}
          activeTab={activeTab}
          onSave={onSave}
          isSaving={isSaving}
          onClose={onClose}
        />
      );
  }
}

// ============================================================================
// HERO SECTION EDITOR
// ============================================================================

interface EditorProps {
  section: PageSection;
  activeTab: 'content' | 'settings';
  onSave: (content: Record<string, unknown>, settings: Record<string, unknown>) => void;
  isSaving: boolean;
  onClose: () => void;
}

function HeroSectionEditor({ section, activeTab, onSave, isSaving, onClose }: EditorProps) {
  const content = section.content as HeroContent;
  const settings = section.settings as HeroSettings;

  const form = useForm({
    resolver: zodResolver(heroContentSchema),
    defaultValues: {
      headline: content.headline || '',
      subheadline: content.subheadline || '',
      primaryButtonText: content.primaryButtonText || '',
      primaryButtonUrl: content.primaryButtonUrl || '',
      secondaryButtonText: content.secondaryButtonText || '',
      secondaryButtonUrl: content.secondaryButtonUrl || '',
      backgroundImage: content.backgroundImage || '',
      overlayOpacity: content.overlayOpacity ?? 50,
    },
  });

  const [localSettings, setLocalSettings] = React.useState<HeroSettings>({
    layout: settings.layout || 'center',
    height: settings.height || 'large',
    showOverlay: settings.showOverlay ?? true,
    textColor: settings.textColor || 'light',
  });

  const handleSubmit = form.handleSubmit((data) => {
    onSave(data, localSettings);
  });

  return (
    <form onSubmit={handleSubmit}>
      <TabsContent value="content" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="headline">Headline *</Label>
            <Input
              id="headline"
              {...form.register('headline')}
              placeholder="Your compelling headline"
            />
            {form.formState.errors.headline && (
              <p className="text-sm text-destructive">{form.formState.errors.headline.message}</p>
            )}
          </div>

          <div className="space-y-2">
            <Label htmlFor="subheadline">Subheadline</Label>
            <Textarea
              id="subheadline"
              {...form.register('subheadline')}
              placeholder="Supporting text that elaborates on your headline"
              rows={3}
            />
          </div>

          <Separator />

          <div className="space-y-4">
            <h4 className="font-medium">Primary Button</h4>
            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label htmlFor="primaryButtonText">Button Text</Label>
                <Input
                  id="primaryButtonText"
                  {...form.register('primaryButtonText')}
                  placeholder="Get Started"
                />
              </div>
              <div className="space-y-2">
                <Label htmlFor="primaryButtonUrl">Button Link</Label>
                <div className="relative">
                  <LinkIcon className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
                  <Input
                    id="primaryButtonUrl"
                    {...form.register('primaryButtonUrl')}
                    placeholder="/contact"
                    className="pl-9"
                  />
                </div>
              </div>
            </div>
          </div>

          <div className="space-y-4">
            <h4 className="font-medium">Secondary Button (Optional)</h4>
            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label htmlFor="secondaryButtonText">Button Text</Label>
                <Input
                  id="secondaryButtonText"
                  {...form.register('secondaryButtonText')}
                  placeholder="Learn More"
                />
              </div>
              <div className="space-y-2">
                <Label htmlFor="secondaryButtonUrl">Button Link</Label>
                <div className="relative">
                  <LinkIcon className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
                  <Input
                    id="secondaryButtonUrl"
                    {...form.register('secondaryButtonUrl')}
                    placeholder="/services"
                    className="pl-9"
                  />
                </div>
              </div>
            </div>
          </div>

          <Separator />

          <div className="space-y-4">
            <h4 className="font-medium">Background</h4>
            <div className="space-y-2">
              <Label htmlFor="backgroundImage">Background Image URL</Label>
              <div className="relative">
                <ImageIcon className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
                <Input
                  id="backgroundImage"
                  {...form.register('backgroundImage')}
                  placeholder="https://example.com/image.jpg"
                  className="pl-9"
                />
              </div>
              <p className="text-xs text-muted-foreground">
                Recommended: 1920x1080 pixels or larger
              </p>
            </div>
          </div>
        </div>
      </TabsContent>

      <TabsContent value="settings" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label>Text Alignment</Label>
            <div className="flex gap-2">
              {(['left', 'center', 'right'] as const).map((layout) => (
                <Button
                  key={layout}
                  type="button"
                  variant={localSettings.layout === layout ? 'default' : 'outline'}
                  size="sm"
                  onClick={() => setLocalSettings({ ...localSettings, layout })}
                >
                  {layout === 'left' && <AlignLeft className="h-4 w-4" />}
                  {layout === 'center' && <AlignCenter className="h-4 w-4" />}
                  {layout === 'right' && <AlignRight className="h-4 w-4" />}
                </Button>
              ))}
            </div>
          </div>

          <div className="space-y-2">
            <Label>Section Height</Label>
            <Select
              value={localSettings.height}
              onValueChange={(value) => setLocalSettings({ ...localSettings, height: value as HeroSettings['height'] })}
            >
              <SelectTrigger>
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="auto">Auto</SelectItem>
                <SelectItem value="medium">Medium (60vh)</SelectItem>
                <SelectItem value="large">Large (80vh)</SelectItem>
                <SelectItem value="fullscreen">Full Screen (100vh)</SelectItem>
              </SelectContent>
            </Select>
          </div>

          <div className="space-y-2">
            <Label>Text Color</Label>
            <Select
              value={localSettings.textColor}
              onValueChange={(value) => setLocalSettings({ ...localSettings, textColor: value as HeroSettings['textColor'] })}
            >
              <SelectTrigger>
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="light">Light (for dark backgrounds)</SelectItem>
                <SelectItem value="dark">Dark (for light backgrounds)</SelectItem>
              </SelectContent>
            </Select>
          </div>

          <div className="flex items-center gap-3">
            <Checkbox
              id="showOverlay"
              checked={localSettings.showOverlay}
              onCheckedChange={(checked) => setLocalSettings({ ...localSettings, showOverlay: !!checked })}
            />
            <Label htmlFor="showOverlay" className="cursor-pointer">
              Show dark overlay on background image
            </Label>
          </div>

          {localSettings.showOverlay && (
            <div className="space-y-2 ml-6">
              <Label>Overlay Opacity: {form.watch('overlayOpacity')}%</Label>
              <Controller
                name="overlayOpacity"
                control={form.control}
                render={({ field }) => (
                  <Slider
                    value={[field.value ?? 50]}
                    onValueChange={([value]) => field.onChange(value)}
                    min={0}
                    max={100}
                    step={5}
                  />
                )}
              />
            </div>
          )}
        </div>
      </TabsContent>

      <div className="flex justify-end gap-3 mt-6 pt-4 border-t">
        <Button type="button" variant="outline" onClick={onClose}>
          Cancel
        </Button>
        <Button type="submit" disabled={isSaving}>
          {isSaving && <Loader2 className="h-4 w-4 mr-2 animate-spin" />}
          Apply Changes
        </Button>
      </div>
    </form>
  );
}

// ============================================================================
// FEATURES / VALUE PROPS SECTION EDITOR
// ============================================================================

function FeaturesSectionEditor({ section, activeTab, onSave, isSaving, onClose }: EditorProps) {
  const content = section.content as z.infer<typeof featuresContentSchema>;
  const settings = section.settings as Record<string, unknown>;

  const form = useForm({
    resolver: zodResolver(featuresContentSchema),
    defaultValues: {
      headline: content.headline || '',
      subheadline: content.subheadline || '',
      items: content.items || [
        { icon: '', title: '', description: '', link: '' },
        { icon: '', title: '', description: '', link: '' },
        { icon: '', title: '', description: '', link: '' },
      ],
    },
  });

  const { fields, append, remove, move } = useFieldArray({
    control: form.control,
    name: 'items',
  });

  const [localSettings, setLocalSettings] = React.useState({
    columns: (settings.columns as number) || 3,
    showIcons: settings.showIcons !== false,
    layout: (settings.layout as string) || 'grid',
  });

  const handleSubmit = form.handleSubmit((data) => {
    onSave(data, localSettings);
  });

  return (
    <form onSubmit={handleSubmit}>
      <TabsContent value="content" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="headline">Section Headline</Label>
            <Input
              id="headline"
              {...form.register('headline')}
              placeholder="Why Choose Us?"
            />
          </div>

          <div className="space-y-2">
            <Label htmlFor="subheadline">Subheadline</Label>
            <Textarea
              id="subheadline"
              {...form.register('subheadline')}
              placeholder="Supporting text for this section"
              rows={2}
            />
          </div>

          <Separator />

          <div className="space-y-4">
            <div className="flex items-center justify-between">
              <h4 className="font-medium">Features</h4>
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={() => append({ icon: '', title: '', description: '', link: '' })}
              >
                <Plus className="h-4 w-4 mr-1" />
                Add Feature
              </Button>
            </div>

            <div className="space-y-3">
              {fields.map((field, index) => (
                <motion.div
                  key={field.id}
                  initial={{ opacity: 0, y: -10 }}
                  animate={{ opacity: 1, y: 0 }}
                  exit={{ opacity: 0, y: -10 }}
                  className="border rounded-lg p-4 space-y-3"
                >
                  <div className="flex items-center justify-between">
                    <span className="text-sm font-medium text-muted-foreground">
                      Feature {index + 1}
                    </span>
                    <div className="flex items-center gap-1">
                      <Button
                        type="button"
                        variant="ghost"
                        size="icon"
                        className="h-7 w-7"
                        onClick={() => index > 0 && move(index, index - 1)}
                        disabled={index === 0}
                      >
                        <ChevronUp className="h-4 w-4" />
                      </Button>
                      <Button
                        type="button"
                        variant="ghost"
                        size="icon"
                        className="h-7 w-7"
                        onClick={() => index < fields.length - 1 && move(index, index + 1)}
                        disabled={index === fields.length - 1}
                      >
                        <ChevronDown className="h-4 w-4" />
                      </Button>
                      <Button
                        type="button"
                        variant="ghost"
                        size="icon"
                        className="h-7 w-7 text-destructive"
                        onClick={() => remove(index)}
                        disabled={fields.length <= 1}
                      >
                        <Trash2 className="h-4 w-4" />
                      </Button>
                    </div>
                  </div>

                  <div className="grid grid-cols-2 gap-3">
                    <div className="space-y-2">
                      <Label>Title *</Label>
                      <Input
                        {...form.register(`items.${index}.title`)}
                        placeholder="Feature title"
                      />
                    </div>
                    <div className="space-y-2">
                      <Label>Icon (optional)</Label>
                      <Input
                        {...form.register(`items.${index}.icon`)}
                        placeholder="icon-name"
                      />
                    </div>
                  </div>

                  <div className="space-y-2">
                    <Label>Description</Label>
                    <Textarea
                      {...form.register(`items.${index}.description`)}
                      placeholder="Feature description"
                      rows={2}
                    />
                  </div>

                  <div className="space-y-2">
                    <Label>Link (optional)</Label>
                    <Input
                      {...form.register(`items.${index}.link`)}
                      placeholder="/learn-more"
                    />
                  </div>
                </motion.div>
              ))}
            </div>
          </div>
        </div>
      </TabsContent>

      <TabsContent value="settings" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label>Layout</Label>
            <Select
              value={localSettings.layout}
              onValueChange={(value) => setLocalSettings({ ...localSettings, layout: value })}
            >
              <SelectTrigger>
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="grid">Grid</SelectItem>
                <SelectItem value="list">List</SelectItem>
                <SelectItem value="alternating">Alternating</SelectItem>
              </SelectContent>
            </Select>
          </div>

          <div className="space-y-2">
            <Label>Columns: {localSettings.columns}</Label>
            <Slider
              value={[localSettings.columns]}
              onValueChange={([value]) => setLocalSettings({ ...localSettings, columns: value })}
              min={2}
              max={4}
              step={1}
            />
          </div>

          <div className="flex items-center gap-3">
            <Checkbox
              id="showIcons"
              checked={localSettings.showIcons}
              onCheckedChange={(checked) => setLocalSettings({ ...localSettings, showIcons: !!checked })}
            />
            <Label htmlFor="showIcons" className="cursor-pointer">
              Show icons
            </Label>
          </div>
        </div>
      </TabsContent>

      <div className="flex justify-end gap-3 mt-6 pt-4 border-t">
        <Button type="button" variant="outline" onClick={onClose}>
          Cancel
        </Button>
        <Button type="submit" disabled={isSaving}>
          {isSaving && <Loader2 className="h-4 w-4 mr-2 animate-spin" />}
          Apply Changes
        </Button>
      </div>
    </form>
  );
}

// ============================================================================
// TESTIMONIALS SECTION EDITOR
// ============================================================================

function TestimonialsSectionEditor({ section, activeTab, onSave, isSaving, onClose }: EditorProps) {
  const content = section.content as z.infer<typeof testimonialContentSchema>;
  const settings = section.settings as Record<string, unknown>;

  const form = useForm({
    resolver: zodResolver(testimonialContentSchema),
    defaultValues: {
      headline: content.headline || 'What Our Clients Say',
      items: content.items || [
        { quote: '', authorName: '', authorTitle: '', authorCompany: '', authorImage: '', rating: 5 },
      ],
    },
  });

  const { fields, append, remove } = useFieldArray({
    control: form.control,
    name: 'items',
  });

  const [localSettings, setLocalSettings] = React.useState({
    columns: (settings.columns as number) || 3,
    showRatings: settings.showRatings !== false,
    showPhotos: settings.showPhotos !== false,
    layout: (settings.layout as string) || 'grid',
  });

  const handleSubmit = form.handleSubmit((data) => {
    onSave(data, localSettings);
  });

  return (
    <form onSubmit={handleSubmit}>
      <TabsContent value="content" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="headline">Section Headline</Label>
            <Input
              id="headline"
              {...form.register('headline')}
              placeholder="What Our Clients Say"
            />
          </div>

          <Separator />

          <div className="space-y-4">
            <div className="flex items-center justify-between">
              <h4 className="font-medium">Testimonials</h4>
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={() => append({ quote: '', authorName: '', authorTitle: '', authorCompany: '', authorImage: '', rating: 5 })}
              >
                <Plus className="h-4 w-4 mr-1" />
                Add Testimonial
              </Button>
            </div>

            <div className="space-y-4">
              {fields.map((field, index) => (
                <motion.div
                  key={field.id}
                  initial={{ opacity: 0, y: -10 }}
                  animate={{ opacity: 1, y: 0 }}
                  className="border rounded-lg p-4 space-y-3"
                >
                  <div className="flex items-center justify-between">
                    <span className="text-sm font-medium text-muted-foreground">
                      Testimonial {index + 1}
                    </span>
                    <Button
                      type="button"
                      variant="ghost"
                      size="icon"
                      className="h-7 w-7 text-destructive"
                      onClick={() => remove(index)}
                      disabled={fields.length <= 1}
                    >
                      <Trash2 className="h-4 w-4" />
                    </Button>
                  </div>

                  <div className="space-y-2">
                    <Label>Quote *</Label>
                    <Textarea
                      {...form.register(`items.${index}.quote`)}
                      placeholder="What the client said..."
                      rows={3}
                    />
                  </div>

                  <div className="grid grid-cols-2 gap-3">
                    <div className="space-y-2">
                      <Label>Author Name *</Label>
                      <Input
                        {...form.register(`items.${index}.authorName`)}
                        placeholder="John Doe"
                      />
                    </div>
                    <div className="space-y-2">
                      <Label>Title</Label>
                      <Input
                        {...form.register(`items.${index}.authorTitle`)}
                        placeholder="CEO"
                      />
                    </div>
                  </div>

                  <div className="grid grid-cols-2 gap-3">
                    <div className="space-y-2">
                      <Label>Company</Label>
                      <Input
                        {...form.register(`items.${index}.authorCompany`)}
                        placeholder="Acme Inc"
                      />
                    </div>
                    <div className="space-y-2">
                      <Label>Photo URL</Label>
                      <Input
                        {...form.register(`items.${index}.authorImage`)}
                        placeholder="https://..."
                      />
                    </div>
                  </div>

                  <div className="space-y-2">
                    <Label>Rating</Label>
                    <Controller
                      name={`items.${index}.rating`}
                      control={form.control}
                      render={({ field }) => (
                        <div className="flex items-center gap-1">
                          {[1, 2, 3, 4, 5].map((star) => (
                            <button
                              key={star}
                              type="button"
                              onClick={() => field.onChange(star)}
                              className="focus:outline-none"
                            >
                              <Star
                                className={cn(
                                  'h-5 w-5 transition-colors',
                                  star <= (field.value || 0)
                                    ? 'fill-yellow-400 text-yellow-400'
                                    : 'text-muted-foreground'
                                )}
                              />
                            </button>
                          ))}
                        </div>
                      )}
                    />
                  </div>
                </motion.div>
              ))}
            </div>
          </div>
        </div>
      </TabsContent>

      <TabsContent value="settings" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label>Layout</Label>
            <Select
              value={localSettings.layout}
              onValueChange={(value) => setLocalSettings({ ...localSettings, layout: value })}
            >
              <SelectTrigger>
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="grid">Grid</SelectItem>
                <SelectItem value="carousel">Carousel</SelectItem>
                <SelectItem value="masonry">Masonry</SelectItem>
              </SelectContent>
            </Select>
          </div>

          <div className="space-y-2">
            <Label>Columns: {localSettings.columns}</Label>
            <Slider
              value={[localSettings.columns]}
              onValueChange={([value]) => setLocalSettings({ ...localSettings, columns: value })}
              min={1}
              max={4}
              step={1}
            />
          </div>

          <div className="flex items-center gap-3">
            <Checkbox
              id="showRatings"
              checked={localSettings.showRatings}
              onCheckedChange={(checked) => setLocalSettings({ ...localSettings, showRatings: !!checked })}
            />
            <Label htmlFor="showRatings" className="cursor-pointer">
              Show rating stars
            </Label>
          </div>

          <div className="flex items-center gap-3">
            <Checkbox
              id="showPhotos"
              checked={localSettings.showPhotos}
              onCheckedChange={(checked) => setLocalSettings({ ...localSettings, showPhotos: !!checked })}
            />
            <Label htmlFor="showPhotos" className="cursor-pointer">
              Show author photos
            </Label>
          </div>
        </div>
      </TabsContent>

      <div className="flex justify-end gap-3 mt-6 pt-4 border-t">
        <Button type="button" variant="outline" onClick={onClose}>
          Cancel
        </Button>
        <Button type="submit" disabled={isSaving}>
          {isSaving && <Loader2 className="h-4 w-4 mr-2 animate-spin" />}
          Apply Changes
        </Button>
      </div>
    </form>
  );
}

// ============================================================================
// CTA SECTION EDITOR
// ============================================================================

function CTASectionEditor({ section, activeTab, onSave, isSaving, onClose }: EditorProps) {
  const content = section.content as z.infer<typeof ctaContentSchema>;
  const settings = section.settings as Record<string, unknown>;

  const form = useForm({
    resolver: zodResolver(ctaContentSchema),
    defaultValues: {
      headline: content.headline || '',
      subheadline: content.subheadline || '',
      buttonText: content.buttonText || '',
      buttonUrl: content.buttonUrl || '',
      secondaryText: content.secondaryText || '',
      backgroundImage: content.backgroundImage || '',
    },
  });

  const [localSettings, setLocalSettings] = React.useState({
    layout: (settings.layout as string) || 'center',
    style: (settings.style as string) || 'solid',
    showBackground: settings.showBackground !== false,
  });

  const handleSubmit = form.handleSubmit((data) => {
    onSave(data, localSettings);
  });

  return (
    <form onSubmit={handleSubmit}>
      <TabsContent value="content" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="headline">Headline *</Label>
            <Input
              id="headline"
              {...form.register('headline')}
              placeholder="Ready to get started?"
            />
          </div>

          <div className="space-y-2">
            <Label htmlFor="subheadline">Subheadline</Label>
            <Textarea
              id="subheadline"
              {...form.register('subheadline')}
              placeholder="Take the first step today"
              rows={2}
            />
          </div>

          <Separator />

          <div className="grid grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="buttonText">Button Text</Label>
              <Input
                id="buttonText"
                {...form.register('buttonText')}
                placeholder="Get Started"
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="buttonUrl">Button Link</Label>
              <Input
                id="buttonUrl"
                {...form.register('buttonUrl')}
                placeholder="/contact"
              />
            </div>
          </div>

          <div className="space-y-2">
            <Label htmlFor="secondaryText">Secondary Text</Label>
            <Input
              id="secondaryText"
              {...form.register('secondaryText')}
              placeholder="No credit card required"
            />
          </div>

          <Separator />

          <div className="space-y-2">
            <Label htmlFor="backgroundImage">Background Image URL</Label>
            <Input
              id="backgroundImage"
              {...form.register('backgroundImage')}
              placeholder="https://..."
            />
          </div>
        </div>
      </TabsContent>

      <TabsContent value="settings" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label>Text Alignment</Label>
            <div className="flex gap-2">
              {(['left', 'center', 'right'] as const).map((layout) => (
                <Button
                  key={layout}
                  type="button"
                  variant={localSettings.layout === layout ? 'default' : 'outline'}
                  size="sm"
                  onClick={() => setLocalSettings({ ...localSettings, layout })}
                >
                  {layout === 'left' && <AlignLeft className="h-4 w-4" />}
                  {layout === 'center' && <AlignCenter className="h-4 w-4" />}
                  {layout === 'right' && <AlignRight className="h-4 w-4" />}
                </Button>
              ))}
            </div>
          </div>

          <div className="space-y-2">
            <Label>Style</Label>
            <Select
              value={localSettings.style}
              onValueChange={(value) => setLocalSettings({ ...localSettings, style: value })}
            >
              <SelectTrigger>
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="solid">Solid Color</SelectItem>
                <SelectItem value="gradient">Gradient</SelectItem>
                <SelectItem value="image">Background Image</SelectItem>
              </SelectContent>
            </Select>
          </div>
        </div>
      </TabsContent>

      <div className="flex justify-end gap-3 mt-6 pt-4 border-t">
        <Button type="button" variant="outline" onClick={onClose}>
          Cancel
        </Button>
        <Button type="submit" disabled={isSaving}>
          {isSaving && <Loader2 className="h-4 w-4 mr-2 animate-spin" />}
          Apply Changes
        </Button>
      </div>
    </form>
  );
}

// ============================================================================
// TEXT SECTION EDITOR
// ============================================================================

function TextSectionEditor({ section, activeTab, onSave, isSaving, onClose }: EditorProps) {
  const content = section.content as z.infer<typeof textContentSchema>;
  const settings = section.settings as Record<string, unknown>;

  const form = useForm({
    resolver: zodResolver(textContentSchema),
    defaultValues: {
      title: content.title || '',
      body: content.body || '',
    },
  });

  const [localSettings, setLocalSettings] = React.useState({
    alignment: (settings.alignment as string) || 'left',
    maxWidth: (settings.maxWidth as string) || 'prose',
  });

  const handleSubmit = form.handleSubmit((data) => {
    onSave(data, localSettings);
  });

  return (
    <form onSubmit={handleSubmit}>
      <TabsContent value="content" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="title">Title (Optional)</Label>
            <Input
              id="title"
              {...form.register('title')}
              placeholder="Section title"
            />
          </div>

          <div className="space-y-2">
            <Label htmlFor="body">Content *</Label>
            <Textarea
              id="body"
              {...form.register('body')}
              placeholder="Write your content here..."
              rows={10}
              className="font-mono text-sm"
            />
            <p className="text-xs text-muted-foreground">
              Supports Markdown formatting
            </p>
          </div>
        </div>
      </TabsContent>

      <TabsContent value="settings" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label>Text Alignment</Label>
            <div className="flex gap-2">
              {(['left', 'center', 'right'] as const).map((alignment) => (
                <Button
                  key={alignment}
                  type="button"
                  variant={localSettings.alignment === alignment ? 'default' : 'outline'}
                  size="sm"
                  onClick={() => setLocalSettings({ ...localSettings, alignment })}
                >
                  {alignment === 'left' && <AlignLeft className="h-4 w-4" />}
                  {alignment === 'center' && <AlignCenter className="h-4 w-4" />}
                  {alignment === 'right' && <AlignRight className="h-4 w-4" />}
                </Button>
              ))}
            </div>
          </div>

          <div className="space-y-2">
            <Label>Max Width</Label>
            <Select
              value={localSettings.maxWidth}
              onValueChange={(value) => setLocalSettings({ ...localSettings, maxWidth: value })}
            >
              <SelectTrigger>
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="prose">Prose (65ch)</SelectItem>
                <SelectItem value="narrow">Narrow</SelectItem>
                <SelectItem value="medium">Medium</SelectItem>
                <SelectItem value="wide">Wide</SelectItem>
                <SelectItem value="full">Full Width</SelectItem>
              </SelectContent>
            </Select>
          </div>
        </div>
      </TabsContent>

      <div className="flex justify-end gap-3 mt-6 pt-4 border-t">
        <Button type="button" variant="outline" onClick={onClose}>
          Cancel
        </Button>
        <Button type="submit" disabled={isSaving}>
          {isSaving && <Loader2 className="h-4 w-4 mr-2 animate-spin" />}
          Apply Changes
        </Button>
      </div>
    </form>
  );
}

// ============================================================================
// PRICING SECTION EDITOR
// ============================================================================

function PricingSectionEditor({ section, activeTab, onSave, isSaving, onClose }: EditorProps) {
  const content = section.content as z.infer<typeof pricingContentSchema>;
  const settings = section.settings as Record<string, unknown>;

  const form = useForm({
    resolver: zodResolver(pricingContentSchema),
    defaultValues: {
      headline: content.headline || 'Pricing Plans',
      subheadline: content.subheadline || '',
      plans: content.plans || [
        { name: 'Basic', price: '$19', period: '/month', description: '', features: [], buttonText: 'Get Started', buttonUrl: '', isPopular: false },
        { name: 'Pro', price: '$49', period: '/month', description: '', features: [], buttonText: 'Get Started', buttonUrl: '', isPopular: true },
        { name: 'Enterprise', price: '$99', period: '/month', description: '', features: [], buttonText: 'Contact Us', buttonUrl: '', isPopular: false },
      ],
    },
  });

  const { fields, append, remove } = useFieldArray({
    control: form.control,
    name: 'plans',
  });

  const [localSettings, setLocalSettings] = React.useState({
    columns: (settings.columns as number) || 3,
    highlightPopular: settings.highlightPopular !== false,
  });

  const handleSubmit = form.handleSubmit((data) => {
    onSave(data, localSettings);
  });

  return (
    <form onSubmit={handleSubmit}>
      <TabsContent value="content" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="headline">Section Headline</Label>
            <Input
              id="headline"
              {...form.register('headline')}
              placeholder="Pricing Plans"
            />
          </div>

          <div className="space-y-2">
            <Label htmlFor="subheadline">Subheadline</Label>
            <Input
              id="subheadline"
              {...form.register('subheadline')}
              placeholder="Choose the plan that's right for you"
            />
          </div>

          <Separator />

          <div className="space-y-4">
            <div className="flex items-center justify-between">
              <h4 className="font-medium">Plans</h4>
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={() => append({ name: '', price: '', period: '/month', description: '', features: [], buttonText: 'Get Started', buttonUrl: '', isPopular: false })}
              >
                <Plus className="h-4 w-4 mr-1" />
                Add Plan
              </Button>
            </div>

            <div className="space-y-4">
              {fields.map((field, index) => (
                <Collapsible key={field.id}>
                  <div className="border rounded-lg">
                    <CollapsibleTrigger asChild>
                      <button
                        type="button"
                        className="w-full flex items-center justify-between p-3 hover:bg-muted/50"
                      >
                        <div className="flex items-center gap-2">
                          <span className="font-medium">
                            {form.watch(`plans.${index}.name`) || `Plan ${index + 1}`}
                          </span>
                          {form.watch(`plans.${index}.isPopular`) && (
                            <Badge variant="secondary" className="text-xs">Popular</Badge>
                          )}
                        </div>
                        <div className="flex items-center gap-2">
                          <span className="text-sm text-muted-foreground">
                            {form.watch(`plans.${index}.price`)}
                          </span>
                          <ChevronDown className="h-4 w-4" />
                        </div>
                      </button>
                    </CollapsibleTrigger>
                    <CollapsibleContent className="px-3 pb-3 space-y-3">
                      <Separator />
                      <div className="grid grid-cols-3 gap-3">
                        <div className="space-y-2">
                          <Label>Plan Name *</Label>
                          <Input
                            {...form.register(`plans.${index}.name`)}
                            placeholder="Pro"
                          />
                        </div>
                        <div className="space-y-2">
                          <Label>Price *</Label>
                          <Input
                            {...form.register(`plans.${index}.price`)}
                            placeholder="$49"
                          />
                        </div>
                        <div className="space-y-2">
                          <Label>Period</Label>
                          <Input
                            {...form.register(`plans.${index}.period`)}
                            placeholder="/month"
                          />
                        </div>
                      </div>

                      <div className="space-y-2">
                        <Label>Description</Label>
                        <Input
                          {...form.register(`plans.${index}.description`)}
                          placeholder="Best for growing businesses"
                        />
                      </div>

                      <div className="grid grid-cols-2 gap-3">
                        <div className="space-y-2">
                          <Label>Button Text</Label>
                          <Input
                            {...form.register(`plans.${index}.buttonText`)}
                            placeholder="Get Started"
                          />
                        </div>
                        <div className="space-y-2">
                          <Label>Button Link</Label>
                          <Input
                            {...form.register(`plans.${index}.buttonUrl`)}
                            placeholder="/signup?plan=pro"
                          />
                        </div>
                      </div>

                      <div className="flex items-center justify-between">
                        <div className="flex items-center gap-2">
                          <Controller
                            name={`plans.${index}.isPopular`}
                            control={form.control}
                            render={({ field }) => (
                              <Checkbox
                                id={`popular-${index}`}
                                checked={field.value}
                                onCheckedChange={field.onChange}
                              />
                            )}
                          />
                          <Label htmlFor={`popular-${index}`} className="cursor-pointer text-sm">
                            Mark as popular
                          </Label>
                        </div>

                        <Button
                          type="button"
                          variant="ghost"
                          size="sm"
                          className="text-destructive"
                          onClick={() => remove(index)}
                          disabled={fields.length <= 1}
                        >
                          <Trash2 className="h-4 w-4 mr-1" />
                          Remove
                        </Button>
                      </div>
                    </CollapsibleContent>
                  </div>
                </Collapsible>
              ))}
            </div>
          </div>
        </div>
      </TabsContent>

      <TabsContent value="settings" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label>Columns: {localSettings.columns}</Label>
            <Slider
              value={[localSettings.columns]}
              onValueChange={([value]) => setLocalSettings({ ...localSettings, columns: value })}
              min={2}
              max={4}
              step={1}
            />
          </div>

          <div className="flex items-center gap-3">
            <Checkbox
              id="highlightPopular"
              checked={localSettings.highlightPopular}
              onCheckedChange={(checked) => setLocalSettings({ ...localSettings, highlightPopular: !!checked })}
            />
            <Label htmlFor="highlightPopular" className="cursor-pointer">
              Highlight popular plan
            </Label>
          </div>
        </div>
      </TabsContent>

      <div className="flex justify-end gap-3 mt-6 pt-4 border-t">
        <Button type="button" variant="outline" onClick={onClose}>
          Cancel
        </Button>
        <Button type="submit" disabled={isSaving}>
          {isSaving && <Loader2 className="h-4 w-4 mr-2 animate-spin" />}
          Apply Changes
        </Button>
      </div>
    </form>
  );
}

// ============================================================================
// CONTACT SECTION EDITOR
// ============================================================================

function ContactSectionEditor({ section, activeTab, onSave, isSaving, onClose }: EditorProps) {
  const content = section.content as z.infer<typeof contactContentSchema>;
  const settings = section.settings as Record<string, unknown>;

  const form = useForm({
    resolver: zodResolver(contactContentSchema),
    defaultValues: {
      headline: content.headline || 'Get in Touch',
      subheadline: content.subheadline || '',
      email: content.email || '',
      phone: content.phone || '',
      address: content.address || '',
      showForm: content.showForm ?? true,
    },
  });

  const [localSettings, setLocalSettings] = React.useState({
    layout: (settings.layout as string) || 'split',
    showMap: settings.showMap !== false,
  });

  const handleSubmit = form.handleSubmit((data) => {
    onSave(data, localSettings);
  });

  return (
    <form onSubmit={handleSubmit}>
      <TabsContent value="content" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="headline">Section Headline</Label>
            <Input
              id="headline"
              {...form.register('headline')}
              placeholder="Get in Touch"
            />
          </div>

          <div className="space-y-2">
            <Label htmlFor="subheadline">Subheadline</Label>
            <Textarea
              id="subheadline"
              {...form.register('subheadline')}
              placeholder="We'd love to hear from you"
              rows={2}
            />
          </div>

          <Separator />

          <h4 className="font-medium">Contact Information</h4>

          <div className="space-y-3">
            <div className="space-y-2">
              <Label htmlFor="email">Email</Label>
              <Input
                id="email"
                {...form.register('email')}
                type="email"
                placeholder="contact@example.com"
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="phone">Phone</Label>
              <Input
                id="phone"
                {...form.register('phone')}
                placeholder="+1 (555) 123-4567"
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="address">Address</Label>
              <Textarea
                id="address"
                {...form.register('address')}
                placeholder="123 Main St, City, State, ZIP"
                rows={2}
              />
            </div>
          </div>

          <Separator />

          <div className="flex items-center gap-3">
            <Controller
              name="showForm"
              control={form.control}
              render={({ field }) => (
                <Checkbox
                  id="showForm"
                  checked={field.value}
                  onCheckedChange={field.onChange}
                />
              )}
            />
            <Label htmlFor="showForm" className="cursor-pointer">
              Show contact form
            </Label>
          </div>
        </div>
      </TabsContent>

      <TabsContent value="settings" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label>Layout</Label>
            <Select
              value={localSettings.layout}
              onValueChange={(value) => setLocalSettings({ ...localSettings, layout: value })}
            >
              <SelectTrigger>
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="split">Split (Form + Info)</SelectItem>
                <SelectItem value="centered">Centered</SelectItem>
                <SelectItem value="form-only">Form Only</SelectItem>
              </SelectContent>
            </Select>
          </div>

          <div className="flex items-center gap-3">
            <Checkbox
              id="showMap"
              checked={localSettings.showMap}
              onCheckedChange={(checked) => setLocalSettings({ ...localSettings, showMap: !!checked })}
            />
            <Label htmlFor="showMap" className="cursor-pointer">
              Show map (if address provided)
            </Label>
          </div>
        </div>
      </TabsContent>

      <div className="flex justify-end gap-3 mt-6 pt-4 border-t">
        <Button type="button" variant="outline" onClick={onClose}>
          Cancel
        </Button>
        <Button type="submit" disabled={isSaving}>
          {isSaving && <Loader2 className="h-4 w-4 mr-2 animate-spin" />}
          Apply Changes
        </Button>
      </div>
    </form>
  );
}

// ============================================================================
// FAQ SECTION EDITOR
// ============================================================================

function FAQSectionEditor({ section, activeTab, onSave, isSaving, onClose }: EditorProps) {
  const content = section.content as z.infer<typeof faqContentSchema>;
  const settings = section.settings as Record<string, unknown>;

  const form = useForm({
    resolver: zodResolver(faqContentSchema),
    defaultValues: {
      headline: content.headline || 'Frequently Asked Questions',
      subheadline: content.subheadline || '',
      items: content.items || [
        { question: '', answer: '' },
      ],
    },
  });

  const { fields, append, remove, move } = useFieldArray({
    control: form.control,
    name: 'items',
  });

  const [localSettings, setLocalSettings] = React.useState({
    layout: (settings.layout as string) || 'accordion',
    columns: (settings.columns as number) || 1,
  });

  const handleSubmit = form.handleSubmit((data) => {
    onSave(data, localSettings);
  });

  return (
    <form onSubmit={handleSubmit}>
      <TabsContent value="content" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="headline">Section Headline</Label>
            <Input
              id="headline"
              {...form.register('headline')}
              placeholder="Frequently Asked Questions"
            />
          </div>

          <div className="space-y-2">
            <Label htmlFor="subheadline">Subheadline</Label>
            <Input
              id="subheadline"
              {...form.register('subheadline')}
              placeholder="Everything you need to know"
            />
          </div>

          <Separator />

          <div className="space-y-4">
            <div className="flex items-center justify-between">
              <h4 className="font-medium">Questions</h4>
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={() => append({ question: '', answer: '' })}
              >
                <Plus className="h-4 w-4 mr-1" />
                Add Question
              </Button>
            </div>

            <div className="space-y-3">
              {fields.map((field, index) => (
                <motion.div
                  key={field.id}
                  initial={{ opacity: 0, y: -10 }}
                  animate={{ opacity: 1, y: 0 }}
                  className="border rounded-lg p-4 space-y-3"
                >
                  <div className="flex items-center justify-between">
                    <span className="text-sm font-medium text-muted-foreground">
                      Q{index + 1}
                    </span>
                    <div className="flex items-center gap-1">
                      <Button
                        type="button"
                        variant="ghost"
                        size="icon"
                        className="h-7 w-7"
                        onClick={() => index > 0 && move(index, index - 1)}
                        disabled={index === 0}
                      >
                        <ChevronUp className="h-4 w-4" />
                      </Button>
                      <Button
                        type="button"
                        variant="ghost"
                        size="icon"
                        className="h-7 w-7"
                        onClick={() => index < fields.length - 1 && move(index, index + 1)}
                        disabled={index === fields.length - 1}
                      >
                        <ChevronDown className="h-4 w-4" />
                      </Button>
                      <Button
                        type="button"
                        variant="ghost"
                        size="icon"
                        className="h-7 w-7 text-destructive"
                        onClick={() => remove(index)}
                        disabled={fields.length <= 1}
                      >
                        <Trash2 className="h-4 w-4" />
                      </Button>
                    </div>
                  </div>

                  <div className="space-y-2">
                    <Label>Question *</Label>
                    <Input
                      {...form.register(`items.${index}.question`)}
                      placeholder="What is your question?"
                    />
                  </div>

                  <div className="space-y-2">
                    <Label>Answer *</Label>
                    <Textarea
                      {...form.register(`items.${index}.answer`)}
                      placeholder="Your answer here..."
                      rows={3}
                    />
                  </div>
                </motion.div>
              ))}
            </div>
          </div>
        </div>
      </TabsContent>

      <TabsContent value="settings" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label>Layout</Label>
            <Select
              value={localSettings.layout}
              onValueChange={(value) => setLocalSettings({ ...localSettings, layout: value })}
            >
              <SelectTrigger>
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="accordion">Accordion</SelectItem>
                <SelectItem value="grid">Grid</SelectItem>
                <SelectItem value="list">List</SelectItem>
              </SelectContent>
            </Select>
          </div>

          {localSettings.layout === 'grid' && (
            <div className="space-y-2">
              <Label>Columns: {localSettings.columns}</Label>
              <Slider
                value={[localSettings.columns]}
                onValueChange={([value]) => setLocalSettings({ ...localSettings, columns: value })}
                min={1}
                max={3}
                step={1}
              />
            </div>
          )}
        </div>
      </TabsContent>

      <div className="flex justify-end gap-3 mt-6 pt-4 border-t">
        <Button type="button" variant="outline" onClick={onClose}>
          Cancel
        </Button>
        <Button type="submit" disabled={isSaving}>
          {isSaving && <Loader2 className="h-4 w-4 mr-2 animate-spin" />}
          Apply Changes
        </Button>
      </div>
    </form>
  );
}

// ============================================================================
// TEAM SECTION EDITOR
// ============================================================================

function TeamSectionEditor({ section, activeTab, onSave, isSaving, onClose }: EditorProps) {
  const content = section.content as z.infer<typeof teamContentSchema>;
  const settings = section.settings as Record<string, unknown>;

  const form = useForm({
    resolver: zodResolver(teamContentSchema),
    defaultValues: {
      headline: content.headline || 'Our Team',
      subheadline: content.subheadline || '',
      members: content.members || [
        { name: '', title: '', bio: '', image: '', email: '', linkedin: '', twitter: '' },
      ],
    },
  });

  const { fields, append, remove } = useFieldArray({
    control: form.control,
    name: 'members',
  });

  const [localSettings, setLocalSettings] = React.useState({
    columns: (settings.columns as number) || 4,
    showBio: settings.showBio !== false,
    showSocial: settings.showSocial !== false,
  });

  const handleSubmit = form.handleSubmit((data) => {
    onSave(data, localSettings);
  });

  return (
    <form onSubmit={handleSubmit}>
      <TabsContent value="content" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="headline">Section Headline</Label>
            <Input
              id="headline"
              {...form.register('headline')}
              placeholder="Our Team"
            />
          </div>

          <div className="space-y-2">
            <Label htmlFor="subheadline">Subheadline</Label>
            <Input
              id="subheadline"
              {...form.register('subheadline')}
              placeholder="Meet the people behind our success"
            />
          </div>

          <Separator />

          <div className="space-y-4">
            <div className="flex items-center justify-between">
              <h4 className="font-medium">Team Members</h4>
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={() => append({ name: '', title: '', bio: '', image: '', email: '', linkedin: '', twitter: '' })}
              >
                <Plus className="h-4 w-4 mr-1" />
                Add Member
              </Button>
            </div>

            <div className="space-y-4">
              {fields.map((field, index) => (
                <Collapsible key={field.id}>
                  <div className="border rounded-lg">
                    <CollapsibleTrigger asChild>
                      <button
                        type="button"
                        className="w-full flex items-center justify-between p-3 hover:bg-muted/50"
                      >
                        <span className="font-medium">
                          {form.watch(`members.${index}.name`) || `Team Member ${index + 1}`}
                        </span>
                        <ChevronDown className="h-4 w-4" />
                      </button>
                    </CollapsibleTrigger>
                    <CollapsibleContent className="px-3 pb-3 space-y-3">
                      <Separator />
                      <div className="grid grid-cols-2 gap-3">
                        <div className="space-y-2">
                          <Label>Name *</Label>
                          <Input
                            {...form.register(`members.${index}.name`)}
                            placeholder="John Doe"
                          />
                        </div>
                        <div className="space-y-2">
                          <Label>Title</Label>
                          <Input
                            {...form.register(`members.${index}.title`)}
                            placeholder="CEO"
                          />
                        </div>
                      </div>

                      <div className="space-y-2">
                        <Label>Photo URL</Label>
                        <Input
                          {...form.register(`members.${index}.image`)}
                          placeholder="https://..."
                        />
                      </div>

                      <div className="space-y-2">
                        <Label>Bio</Label>
                        <Textarea
                          {...form.register(`members.${index}.bio`)}
                          placeholder="Short bio..."
                          rows={2}
                        />
                      </div>

                      <div className="grid grid-cols-3 gap-3">
                        <div className="space-y-2">
                          <Label>Email</Label>
                          <Input
                            {...form.register(`members.${index}.email`)}
                            placeholder="email@example.com"
                          />
                        </div>
                        <div className="space-y-2">
                          <Label>LinkedIn</Label>
                          <Input
                            {...form.register(`members.${index}.linkedin`)}
                            placeholder="linkedin.com/in/..."
                          />
                        </div>
                        <div className="space-y-2">
                          <Label>Twitter</Label>
                          <Input
                            {...form.register(`members.${index}.twitter`)}
                            placeholder="@username"
                          />
                        </div>
                      </div>

                      <div className="flex justify-end">
                        <Button
                          type="button"
                          variant="ghost"
                          size="sm"
                          className="text-destructive"
                          onClick={() => remove(index)}
                          disabled={fields.length <= 1}
                        >
                          <Trash2 className="h-4 w-4 mr-1" />
                          Remove
                        </Button>
                      </div>
                    </CollapsibleContent>
                  </div>
                </Collapsible>
              ))}
            </div>
          </div>
        </div>
      </TabsContent>

      <TabsContent value="settings" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label>Columns: {localSettings.columns}</Label>
            <Slider
              value={[localSettings.columns]}
              onValueChange={([value]) => setLocalSettings({ ...localSettings, columns: value })}
              min={2}
              max={6}
              step={1}
            />
          </div>

          <div className="flex items-center gap-3">
            <Checkbox
              id="showBio"
              checked={localSettings.showBio}
              onCheckedChange={(checked) => setLocalSettings({ ...localSettings, showBio: !!checked })}
            />
            <Label htmlFor="showBio" className="cursor-pointer">
              Show bio
            </Label>
          </div>

          <div className="flex items-center gap-3">
            <Checkbox
              id="showSocial"
              checked={localSettings.showSocial}
              onCheckedChange={(checked) => setLocalSettings({ ...localSettings, showSocial: !!checked })}
            />
            <Label htmlFor="showSocial" className="cursor-pointer">
              Show social links
            </Label>
          </div>
        </div>
      </TabsContent>

      <div className="flex justify-end gap-3 mt-6 pt-4 border-t">
        <Button type="button" variant="outline" onClick={onClose}>
          Cancel
        </Button>
        <Button type="submit" disabled={isSaving}>
          {isSaving && <Loader2 className="h-4 w-4 mr-2 animate-spin" />}
          Apply Changes
        </Button>
      </div>
    </form>
  );
}

// ============================================================================
// STATS SECTION EDITOR
// ============================================================================

function StatsSectionEditor({ section, activeTab, onSave, isSaving, onClose }: EditorProps) {
  const content = section.content as z.infer<typeof statsContentSchema>;
  const settings = section.settings as Record<string, unknown>;

  const form = useForm({
    resolver: zodResolver(statsContentSchema),
    defaultValues: {
      headline: content.headline || '',
      items: content.items || [
        { value: '100', label: 'Happy Clients', prefix: '', suffix: '+' },
        { value: '50', label: 'Projects Completed', prefix: '', suffix: '+' },
        { value: '10', label: 'Years Experience', prefix: '', suffix: '' },
      ],
    },
  });

  const { fields, append, remove } = useFieldArray({
    control: form.control,
    name: 'items',
  });

  const [localSettings, setLocalSettings] = React.useState({
    columns: (settings.columns as number) || 4,
    animate: settings.animate !== false,
  });

  const handleSubmit = form.handleSubmit((data) => {
    onSave(data, localSettings);
  });

  return (
    <form onSubmit={handleSubmit}>
      <TabsContent value="content" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="headline">Section Headline (Optional)</Label>
            <Input
              id="headline"
              {...form.register('headline')}
              placeholder="Our Impact"
            />
          </div>

          <Separator />

          <div className="space-y-4">
            <div className="flex items-center justify-between">
              <h4 className="font-medium">Statistics</h4>
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={() => append({ value: '', label: '', prefix: '', suffix: '' })}
              >
                <Plus className="h-4 w-4 mr-1" />
                Add Stat
              </Button>
            </div>

            <div className="space-y-3">
              {fields.map((field, index) => (
                <motion.div
                  key={field.id}
                  initial={{ opacity: 0, y: -10 }}
                  animate={{ opacity: 1, y: 0 }}
                  className="border rounded-lg p-4 space-y-3"
                >
                  <div className="flex items-center justify-between">
                    <span className="text-sm font-medium text-muted-foreground">
                      Stat {index + 1}
                    </span>
                    <Button
                      type="button"
                      variant="ghost"
                      size="icon"
                      className="h-7 w-7 text-destructive"
                      onClick={() => remove(index)}
                      disabled={fields.length <= 1}
                    >
                      <Trash2 className="h-4 w-4" />
                    </Button>
                  </div>

                  <div className="grid grid-cols-4 gap-3">
                    <div className="space-y-2">
                      <Label>Prefix</Label>
                      <Input
                        {...form.register(`items.${index}.prefix`)}
                        placeholder="$"
                      />
                    </div>
                    <div className="space-y-2">
                      <Label>Value *</Label>
                      <Input
                        {...form.register(`items.${index}.value`)}
                        placeholder="100"
                      />
                    </div>
                    <div className="space-y-2">
                      <Label>Suffix</Label>
                      <Input
                        {...form.register(`items.${index}.suffix`)}
                        placeholder="+"
                      />
                    </div>
                    <div className="space-y-2">
                      <Label>Label *</Label>
                      <Input
                        {...form.register(`items.${index}.label`)}
                        placeholder="Clients"
                      />
                    </div>
                  </div>
                </motion.div>
              ))}
            </div>
          </div>
        </div>
      </TabsContent>

      <TabsContent value="settings" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label>Columns: {localSettings.columns}</Label>
            <Slider
              value={[localSettings.columns]}
              onValueChange={([value]) => setLocalSettings({ ...localSettings, columns: value })}
              min={2}
              max={6}
              step={1}
            />
          </div>

          <div className="flex items-center gap-3">
            <Checkbox
              id="animate"
              checked={localSettings.animate}
              onCheckedChange={(checked) => setLocalSettings({ ...localSettings, animate: !!checked })}
            />
            <Label htmlFor="animate" className="cursor-pointer">
              Animate numbers on scroll
            </Label>
          </div>
        </div>
      </TabsContent>

      <div className="flex justify-end gap-3 mt-6 pt-4 border-t">
        <Button type="button" variant="outline" onClick={onClose}>
          Cancel
        </Button>
        <Button type="submit" disabled={isSaving}>
          {isSaving && <Loader2 className="h-4 w-4 mr-2 animate-spin" />}
          Apply Changes
        </Button>
      </div>
    </form>
  );
}

// ============================================================================
// LOGO CLOUD SECTION EDITOR
// ============================================================================

function LogoCloudSectionEditor({ section, activeTab, onSave, isSaving, onClose }: EditorProps) {
  const content = section.content as z.infer<typeof logoCloudContentSchema>;
  const settings = section.settings as Record<string, unknown>;

  const form = useForm({
    resolver: zodResolver(logoCloudContentSchema),
    defaultValues: {
      headline: content.headline || 'Trusted By',
      logos: content.logos || [
        { name: '', imageUrl: '', linkUrl: '' },
      ],
    },
  });

  const { fields, append, remove } = useFieldArray({
    control: form.control,
    name: 'logos',
  });

  const [localSettings, setLocalSettings] = React.useState({
    columns: (settings.columns as number) || 6,
    grayscale: settings.grayscale !== false,
    animate: (settings.animate as boolean) || false,
  });

  const handleSubmit = form.handleSubmit((data) => {
    onSave(data, localSettings);
  });

  return (
    <form onSubmit={handleSubmit}>
      <TabsContent value="content" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="headline">Section Headline</Label>
            <Input
              id="headline"
              {...form.register('headline')}
              placeholder="Trusted By"
            />
          </div>

          <Separator />

          <div className="space-y-4">
            <div className="flex items-center justify-between">
              <h4 className="font-medium">Logos</h4>
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={() => append({ name: '', imageUrl: '', linkUrl: '' })}
              >
                <Plus className="h-4 w-4 mr-1" />
                Add Logo
              </Button>
            </div>

            <div className="grid grid-cols-2 gap-3">
              {fields.map((field, index) => (
                <motion.div
                  key={field.id}
                  initial={{ opacity: 0, scale: 0.95 }}
                  animate={{ opacity: 1, scale: 1 }}
                  className="border rounded-lg p-3 space-y-2"
                >
                  <div className="flex items-center justify-between">
                    <span className="text-xs font-medium text-muted-foreground">
                      Logo {index + 1}
                    </span>
                    <Button
                      type="button"
                      variant="ghost"
                      size="icon"
                      className="h-6 w-6 text-destructive"
                      onClick={() => remove(index)}
                    >
                      <Trash2 className="h-3 w-3" />
                    </Button>
                  </div>

                  <Input
                    {...form.register(`logos.${index}.name`)}
                    placeholder="Company Name"
                    className="h-8 text-sm"
                  />
                  <Input
                    {...form.register(`logos.${index}.imageUrl`)}
                    placeholder="Logo URL"
                    className="h-8 text-sm"
                  />
                  <Input
                    {...form.register(`logos.${index}.linkUrl`)}
                    placeholder="Link (optional)"
                    className="h-8 text-sm"
                  />
                </motion.div>
              ))}
            </div>
          </div>
        </div>
      </TabsContent>

      <TabsContent value="settings" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label>Logos per row: {localSettings.columns}</Label>
            <Slider
              value={[localSettings.columns]}
              onValueChange={([value]) => setLocalSettings({ ...localSettings, columns: value })}
              min={3}
              max={8}
              step={1}
            />
          </div>

          <div className="flex items-center gap-3">
            <Checkbox
              id="grayscale"
              checked={localSettings.grayscale}
              onCheckedChange={(checked) => setLocalSettings({ ...localSettings, grayscale: !!checked })}
            />
            <Label htmlFor="grayscale" className="cursor-pointer">
              Show logos in grayscale
            </Label>
          </div>

          <div className="flex items-center gap-3">
            <Checkbox
              id="animateLogo"
              checked={localSettings.animate}
              onCheckedChange={(checked) => setLocalSettings({ ...localSettings, animate: !!checked })}
            />
            <Label htmlFor="animateLogo" className="cursor-pointer">
              Animate on hover (color on hover)
            </Label>
          </div>
        </div>
      </TabsContent>

      <div className="flex justify-end gap-3 mt-6 pt-4 border-t">
        <Button type="button" variant="outline" onClick={onClose}>
          Cancel
        </Button>
        <Button type="submit" disabled={isSaving}>
          {isSaving && <Loader2 className="h-4 w-4 mr-2 animate-spin" />}
          Apply Changes
        </Button>
      </div>
    </form>
  );
}

// ============================================================================
// GENERIC SECTION EDITOR (Fallback)
// ============================================================================

function GenericSectionEditor({ section, activeTab, onSave, isSaving, onClose }: EditorProps) {
  const [content, setContent] = React.useState(JSON.stringify(section.content, null, 2));
  const [settings, setSettings] = React.useState(JSON.stringify(section.settings, null, 2));
  const [contentError, setContentError] = React.useState<string | null>(null);
  const [settingsError, setSettingsError] = React.useState<string | null>(null);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();

    try {
      const parsedContent = JSON.parse(content);
      setContentError(null);

      try {
        const parsedSettings = JSON.parse(settings);
        setSettingsError(null);
        onSave(parsedContent, parsedSettings);
      } catch {
        setSettingsError('Invalid JSON in settings');
      }
    } catch {
      setContentError('Invalid JSON in content');
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      <TabsContent value="content" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="content">Content (JSON)</Label>
            <Textarea
              id="content"
              value={content}
              onChange={(e) => setContent(e.target.value)}
              rows={15}
              className="font-mono text-sm"
            />
            {contentError && (
              <p className="text-sm text-destructive">{contentError}</p>
            )}
          </div>
        </div>
      </TabsContent>

      <TabsContent value="settings" className="mt-0 space-y-6">
        <div className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="settings">Settings (JSON)</Label>
            <Textarea
              id="settings"
              value={settings}
              onChange={(e) => setSettings(e.target.value)}
              rows={15}
              className="font-mono text-sm"
            />
            {settingsError && (
              <p className="text-sm text-destructive">{settingsError}</p>
            )}
          </div>
        </div>
      </TabsContent>

      <div className="flex justify-end gap-3 mt-6 pt-4 border-t">
        <Button type="button" variant="outline" onClick={onClose}>
          Cancel
        </Button>
        <Button type="submit" disabled={isSaving}>
          {isSaving && <Loader2 className="h-4 w-4 mr-2 animate-spin" />}
          Apply Changes
        </Button>
      </div>
    </form>
  );
}
