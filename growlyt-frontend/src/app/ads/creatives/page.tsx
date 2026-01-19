'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { PageLayout } from '@/components/layouts/page-layout';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Input } from '@/components/ui/input';
import { Textarea } from '@/components/ui/textarea';
import { Label } from '@/components/ui/label';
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
  DialogHeader,
  DialogTitle,
  DialogTrigger,
  DialogFooter,
} from '@/components/ui/dialog';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import {
  Sparkles,
  Plus,
  Search,
  Image as ImageIcon,
  Type,
  Video,
  Wand2,
  Copy,
  Download,
  Trash2,
  MoreVertical,
  Loader2,
  Check,
  RefreshCw,
  Lightbulb,
  Target,
  Megaphone,
} from 'lucide-react';
import { useRouter } from 'next/navigation';
import {
  useAdCreatives,
  useGenerateAdCreative,
  useSaveGeneratedCreative,
  useDeleteAdCreative,
} from '@/hooks/useAds';
import type { GenerateCreativeRequest, GeneratedCreative } from '@/types/ads';

export default function CreativeStudioPage() {
  const router = useRouter();
  const [search, setSearch] = useState('');
  const [typeFilter, setTypeFilter] = useState<string>('all');
  const [generatorOpen, setGeneratorOpen] = useState(false);
  const [generatedContent, setGeneratedContent] = useState<GeneratedCreative | null>(null);
  const [selectedTab, setSelectedTab] = useState<'copy' | 'image' | 'both'>('copy');

  const [generateForm, setGenerateForm] = useState<GenerateCreativeRequest>({
    type: 'copy',
    businessDescription: '',
    productName: '',
    targetAudience: '',
    tone: 'professional',
    platform: 'GOOGLE_ADS',
    objective: 'CONVERSIONS',
    headlineCount: 5,
    descriptionCount: 3,
    imagePrompt: '',
    imageStyle: 'photorealistic',
    imageCount: 4,
    aspectRatio: '1:1',
  });

  const { data: creativesData, isLoading } = useAdCreatives({
    type: typeFilter !== 'all' ? typeFilter : undefined,
    search: search || undefined,
    size: 20,
  });

  const generateMutation = useGenerateAdCreative();
  const saveMutation = useSaveGeneratedCreative();
  const deleteMutation = useDeleteAdCreative();

  const creatives = creativesData?.content || [];

  const handleGenerate = async () => {
    const result = await generateMutation.mutateAsync({
      ...generateForm,
      type: selectedTab,
    });
    setGeneratedContent(result);
  };

  const handleSaveGenerated = async (name: string) => {
    if (generatedContent) {
      await saveMutation.mutateAsync({ generated: generatedContent, name });
      setGeneratorOpen(false);
      setGeneratedContent(null);
    }
  };

  const copyToClipboard = (text: string) => {
    navigator.clipboard.writeText(text);
  };

  const typeIcons: Record<string, React.ElementType> = {
    IMAGE: ImageIcon,
    VIDEO: Video,
    CAROUSEL: ImageIcon,
    HTML5: Type,
    RESPONSIVE: Sparkles,
  };

  return (
    <PageLayout
      title="Creative Studio"
      description="AI-powered ad creative generation - copy, images, and more"
      actions={
        <Dialog open={generatorOpen} onOpenChange={setGeneratorOpen}>
          <DialogTrigger asChild>
            <Button className="gap-2 bg-gradient-to-r from-purple-500 to-pink-500 hover:from-purple-600 hover:to-pink-600">
              <Wand2 className="h-4 w-4" />
              Generate with AI
            </Button>
          </DialogTrigger>
          <DialogContent className="max-w-4xl max-h-[90vh] overflow-y-auto">
            <DialogHeader>
              <DialogTitle className="flex items-center gap-2">
                <Sparkles className="h-5 w-5 text-purple-500" />
                AI Creative Generator
              </DialogTitle>
              <DialogDescription>
                Generate ad copy and images using free AI providers (Groq + Pollinations)
              </DialogDescription>
            </DialogHeader>

            <Tabs value={selectedTab} onValueChange={(v) => setSelectedTab(v as typeof selectedTab)}>
              <TabsList className="grid w-full grid-cols-3">
                <TabsTrigger value="copy" className="gap-2">
                  <Type className="h-4 w-4" />
                  Copy Only
                </TabsTrigger>
                <TabsTrigger value="image" className="gap-2">
                  <ImageIcon className="h-4 w-4" />
                  Image Only
                </TabsTrigger>
                <TabsTrigger value="both" className="gap-2">
                  <Sparkles className="h-4 w-4" />
                  Copy + Image
                </TabsTrigger>
              </TabsList>

              <div className="mt-6 space-y-6">
                {/* Common Fields */}
                <div className="grid gap-4 md:grid-cols-2">
                  <div className="space-y-2">
                    <Label>Business Description</Label>
                    <Textarea
                      placeholder="Describe your business, product, or service..."
                      value={generateForm.businessDescription}
                      onChange={(e) =>
                        setGenerateForm({ ...generateForm, businessDescription: e.target.value })
                      }
                      rows={3}
                    />
                  </div>
                  <div className="space-y-2">
                    <Label>Target Audience</Label>
                    <Textarea
                      placeholder="Who is your ideal customer? Demographics, interests, pain points..."
                      value={generateForm.targetAudience}
                      onChange={(e) =>
                        setGenerateForm({ ...generateForm, targetAudience: e.target.value })
                      }
                      rows={3}
                    />
                  </div>
                </div>

                <div className="grid gap-4 md:grid-cols-3">
                  <div className="space-y-2">
                    <Label>Product/Service Name</Label>
                    <Input
                      placeholder="e.g., Growlyt"
                      value={generateForm.productName}
                      onChange={(e) =>
                        setGenerateForm({ ...generateForm, productName: e.target.value })
                      }
                    />
                  </div>
                  <div className="space-y-2">
                    <Label>Ad Platform</Label>
                    <Select
                      value={generateForm.platform}
                      onValueChange={(v) =>
                        setGenerateForm({ ...generateForm, platform: v as any })
                      }
                    >
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="GOOGLE_ADS">Google Ads</SelectItem>
                        <SelectItem value="META">Meta (Facebook/Instagram)</SelectItem>
                        <SelectItem value="LINKEDIN">LinkedIn</SelectItem>
                        <SelectItem value="TWITTER">Twitter</SelectItem>
                        <SelectItem value="TIKTOK">TikTok</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                  <div className="space-y-2">
                    <Label>Campaign Objective</Label>
                    <Select
                      value={generateForm.objective}
                      onValueChange={(v) =>
                        setGenerateForm({ ...generateForm, objective: v as any })
                      }
                    >
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="AWARENESS">Brand Awareness</SelectItem>
                        <SelectItem value="TRAFFIC">Website Traffic</SelectItem>
                        <SelectItem value="ENGAGEMENT">Engagement</SelectItem>
                        <SelectItem value="LEADS">Lead Generation</SelectItem>
                        <SelectItem value="CONVERSIONS">Conversions</SelectItem>
                        <SelectItem value="SALES">Sales</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                </div>

                {/* Copy-specific fields */}
                <TabsContent value="copy" className="mt-0">
                  <div className="grid gap-4 md:grid-cols-3">
                    <div className="space-y-2">
                      <Label>Tone of Voice</Label>
                      <Select
                        value={generateForm.tone}
                        onValueChange={(v) => setGenerateForm({ ...generateForm, tone: v })}
                      >
                        <SelectTrigger>
                          <SelectValue />
                        </SelectTrigger>
                        <SelectContent>
                          <SelectItem value="professional">Professional</SelectItem>
                          <SelectItem value="casual">Casual & Friendly</SelectItem>
                          <SelectItem value="urgent">Urgent & Direct</SelectItem>
                          <SelectItem value="playful">Playful & Fun</SelectItem>
                          <SelectItem value="luxurious">Luxurious & Premium</SelectItem>
                          <SelectItem value="technical">Technical & Detailed</SelectItem>
                        </SelectContent>
                      </Select>
                    </div>
                    <div className="space-y-2">
                      <Label>Number of Headlines</Label>
                      <Select
                        value={String(generateForm.headlineCount)}
                        onValueChange={(v) =>
                          setGenerateForm({ ...generateForm, headlineCount: parseInt(v) })
                        }
                      >
                        <SelectTrigger>
                          <SelectValue />
                        </SelectTrigger>
                        <SelectContent>
                          <SelectItem value="3">3 Headlines</SelectItem>
                          <SelectItem value="5">5 Headlines</SelectItem>
                          <SelectItem value="10">10 Headlines</SelectItem>
                        </SelectContent>
                      </Select>
                    </div>
                    <div className="space-y-2">
                      <Label>Number of Descriptions</Label>
                      <Select
                        value={String(generateForm.descriptionCount)}
                        onValueChange={(v) =>
                          setGenerateForm({ ...generateForm, descriptionCount: parseInt(v) })
                        }
                      >
                        <SelectTrigger>
                          <SelectValue />
                        </SelectTrigger>
                        <SelectContent>
                          <SelectItem value="2">2 Descriptions</SelectItem>
                          <SelectItem value="3">3 Descriptions</SelectItem>
                          <SelectItem value="5">5 Descriptions</SelectItem>
                        </SelectContent>
                      </Select>
                    </div>
                  </div>
                </TabsContent>

                {/* Image-specific fields */}
                <TabsContent value="image" className="mt-0 space-y-4">
                  <div className="space-y-2">
                    <Label>Image Prompt (Optional)</Label>
                    <Textarea
                      placeholder="Describe the image you want. Leave blank for AI to generate based on your business description..."
                      value={generateForm.imagePrompt}
                      onChange={(e) =>
                        setGenerateForm({ ...generateForm, imagePrompt: e.target.value })
                      }
                      rows={2}
                    />
                  </div>
                  <div className="grid gap-4 md:grid-cols-3">
                    <div className="space-y-2">
                      <Label>Image Style</Label>
                      <Select
                        value={generateForm.imageStyle}
                        onValueChange={(v) => setGenerateForm({ ...generateForm, imageStyle: v })}
                      >
                        <SelectTrigger>
                          <SelectValue />
                        </SelectTrigger>
                        <SelectContent>
                          <SelectItem value="photorealistic">Photorealistic</SelectItem>
                          <SelectItem value="illustration">Illustration</SelectItem>
                          <SelectItem value="minimalist">Minimalist</SelectItem>
                          <SelectItem value="3d-render">3D Render</SelectItem>
                          <SelectItem value="gradient">Gradient Abstract</SelectItem>
                        </SelectContent>
                      </Select>
                    </div>
                    <div className="space-y-2">
                      <Label>Aspect Ratio</Label>
                      <Select
                        value={generateForm.aspectRatio}
                        onValueChange={(v) => setGenerateForm({ ...generateForm, aspectRatio: v })}
                      >
                        <SelectTrigger>
                          <SelectValue />
                        </SelectTrigger>
                        <SelectContent>
                          <SelectItem value="1:1">1:1 (Square)</SelectItem>
                          <SelectItem value="16:9">16:9 (Landscape)</SelectItem>
                          <SelectItem value="9:16">9:16 (Portrait/Stories)</SelectItem>
                          <SelectItem value="4:5">4:5 (Instagram Feed)</SelectItem>
                        </SelectContent>
                      </Select>
                    </div>
                    <div className="space-y-2">
                      <Label>Number of Images</Label>
                      <Select
                        value={String(generateForm.imageCount)}
                        onValueChange={(v) =>
                          setGenerateForm({ ...generateForm, imageCount: parseInt(v) })
                        }
                      >
                        <SelectTrigger>
                          <SelectValue />
                        </SelectTrigger>
                        <SelectContent>
                          <SelectItem value="1">1 Image</SelectItem>
                          <SelectItem value="4">4 Images</SelectItem>
                        </SelectContent>
                      </Select>
                    </div>
                  </div>
                </TabsContent>

                {/* Both fields */}
                <TabsContent value="both" className="mt-0 space-y-4">
                  <div className="grid gap-4 md:grid-cols-2">
                    <div className="space-y-2">
                      <Label>Tone of Voice</Label>
                      <Select
                        value={generateForm.tone}
                        onValueChange={(v) => setGenerateForm({ ...generateForm, tone: v })}
                      >
                        <SelectTrigger>
                          <SelectValue />
                        </SelectTrigger>
                        <SelectContent>
                          <SelectItem value="professional">Professional</SelectItem>
                          <SelectItem value="casual">Casual & Friendly</SelectItem>
                          <SelectItem value="urgent">Urgent & Direct</SelectItem>
                          <SelectItem value="playful">Playful & Fun</SelectItem>
                        </SelectContent>
                      </Select>
                    </div>
                    <div className="space-y-2">
                      <Label>Image Style</Label>
                      <Select
                        value={generateForm.imageStyle}
                        onValueChange={(v) => setGenerateForm({ ...generateForm, imageStyle: v })}
                      >
                        <SelectTrigger>
                          <SelectValue />
                        </SelectTrigger>
                        <SelectContent>
                          <SelectItem value="photorealistic">Photorealistic</SelectItem>
                          <SelectItem value="illustration">Illustration</SelectItem>
                          <SelectItem value="minimalist">Minimalist</SelectItem>
                        </SelectContent>
                      </Select>
                    </div>
                  </div>
                </TabsContent>
              </div>

              {/* Generated Content */}
              <AnimatePresence>
                {generatedContent && (
                  <motion.div
                    initial={{ opacity: 0, y: 20 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, y: -20 }}
                    className="mt-6 space-y-4"
                  >
                    <div className="flex items-center justify-between">
                      <h3 className="font-semibold flex items-center gap-2">
                        <Check className="h-4 w-4 text-green-500" />
                        Generated Content
                      </h3>
                      <Button
                        variant="outline"
                        size="sm"
                        onClick={handleGenerate}
                        disabled={generateMutation.isPending}
                      >
                        <RefreshCw className="h-4 w-4 mr-2" />
                        Regenerate
                      </Button>
                    </div>

                    {/* Headlines */}
                    {generatedContent.headlines && generatedContent.headlines.length > 0 && (
                      <div className="space-y-2">
                        <Label>Headlines</Label>
                        <div className="space-y-2">
                          {generatedContent.headlines.map((headline, i) => (
                            <div
                              key={i}
                              className="flex items-center justify-between p-3 rounded-lg bg-muted"
                            >
                              <span className="text-sm">{headline}</span>
                              <Button
                                variant="ghost"
                                size="icon-sm"
                                onClick={() => copyToClipboard(headline)}
                              >
                                <Copy className="h-3 w-3" />
                              </Button>
                            </div>
                          ))}
                        </div>
                      </div>
                    )}

                    {/* Descriptions */}
                    {generatedContent.descriptions && generatedContent.descriptions.length > 0 && (
                      <div className="space-y-2">
                        <Label>Descriptions</Label>
                        <div className="space-y-2">
                          {generatedContent.descriptions.map((desc, i) => (
                            <div
                              key={i}
                              className="flex items-start justify-between gap-2 p-3 rounded-lg bg-muted"
                            >
                              <span className="text-sm">{desc}</span>
                              <Button
                                variant="ghost"
                                size="icon-sm"
                                onClick={() => copyToClipboard(desc)}
                              >
                                <Copy className="h-3 w-3" />
                              </Button>
                            </div>
                          ))}
                        </div>
                      </div>
                    )}

                    {/* Generated Images */}
                    {generatedContent.imageUrls && generatedContent.imageUrls.length > 0 && (
                      <div className="space-y-2">
                        <Label>Generated Images</Label>
                        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                          {generatedContent.imageUrls.map((url, i) => (
                            <div key={i} className="relative group">
                              <img
                                src={url}
                                alt={`Generated image ${i + 1}`}
                                className="w-full aspect-square object-cover rounded-lg"
                              />
                              <div className="absolute inset-0 bg-black/50 opacity-0 group-hover:opacity-100 transition-opacity rounded-lg flex items-center justify-center gap-2">
                                <Button variant="secondary" size="sm">
                                  <Download className="h-4 w-4" />
                                </Button>
                              </div>
                            </div>
                          ))}
                        </div>
                      </div>
                    )}
                  </motion.div>
                )}
              </AnimatePresence>
            </Tabs>

            <DialogFooter className="mt-6">
              <Button variant="outline" onClick={() => setGeneratorOpen(false)}>
                Cancel
              </Button>
              {generatedContent ? (
                <Button onClick={() => handleSaveGenerated('AI Generated Creative')}>
                  Save Creative
                </Button>
              ) : (
                <Button
                  onClick={handleGenerate}
                  disabled={generateMutation.isPending || !generateForm.businessDescription}
                  className="gap-2"
                >
                  {generateMutation.isPending ? (
                    <>
                      <Loader2 className="h-4 w-4 animate-spin" />
                      Generating...
                    </>
                  ) : (
                    <>
                      <Wand2 className="h-4 w-4" />
                      Generate
                    </>
                  )}
                </Button>
              )}
            </DialogFooter>
          </DialogContent>
        </Dialog>
      }
    >
      {/* Filters */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col sm:flex-row gap-4"
      >
        <div className="relative flex-1">
          <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            placeholder="Search creatives..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="pl-9"
          />
        </div>
        <Select value={typeFilter} onValueChange={setTypeFilter}>
          <SelectTrigger className="w-full sm:w-40">
            <SelectValue placeholder="Type" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="all">All Types</SelectItem>
            <SelectItem value="IMAGE">Image</SelectItem>
            <SelectItem value="VIDEO">Video</SelectItem>
            <SelectItem value="CAROUSEL">Carousel</SelectItem>
            <SelectItem value="RESPONSIVE">Responsive</SelectItem>
          </SelectContent>
        </Select>
      </motion.div>

      {/* Creatives Grid */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        {isLoading ? (
          <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
            {Array.from({ length: 8 }).map((_, i) => (
              <Card key={i}>
                <Skeleton className="aspect-square rounded-t-lg" />
                <CardContent className="p-4">
                  <Skeleton className="h-5 w-32 mb-2" />
                  <Skeleton className="h-4 w-24" />
                </CardContent>
              </Card>
            ))}
          </div>
        ) : creatives.length > 0 ? (
          <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
            {creatives.map((creative, index) => {
              const TypeIcon = typeIcons[creative.type] || ImageIcon;
              return (
                <motion.div
                  key={creative.id}
                  initial={{ opacity: 0, scale: 0.95 }}
                  animate={{ opacity: 1, scale: 1 }}
                  transition={{ delay: index * 0.05 }}
                >
                  <Card className="group overflow-hidden hover:shadow-lg transition-all">
                    <div className="relative aspect-square bg-muted">
                      {creative.imageUrl || creative.thumbnailUrl ? (
                        <img
                          src={creative.imageUrl || creative.thumbnailUrl}
                          alt={creative.name}
                          className="w-full h-full object-cover"
                        />
                      ) : (
                        <div className="w-full h-full flex items-center justify-center">
                          <TypeIcon className="h-12 w-12 text-muted-foreground" />
                        </div>
                      )}
                      {creative.isAiGenerated && (
                        <Badge className="absolute top-2 left-2 bg-purple-500 text-white border-0">
                          <Sparkles className="h-3 w-3 mr-1" />
                          AI Generated
                        </Badge>
                      )}
                      <div className="absolute inset-0 bg-black/50 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-2">
                        <Button variant="secondary" size="sm">
                          <Copy className="h-4 w-4 mr-1" />
                          Use
                        </Button>
                        <Button
                          variant="secondary"
                          size="icon"
                          onClick={() => deleteMutation.mutate(creative.id)}
                        >
                          <Trash2 className="h-4 w-4" />
                        </Button>
                      </div>
                    </div>
                    <CardContent className="p-4">
                      <h4 className="font-medium truncate">{creative.name}</h4>
                      <div className="flex items-center gap-2 mt-1 text-sm text-muted-foreground">
                        <Badge variant="outline" className="text-xs">
                          {creative.type}
                        </Badge>
                        {creative.usageCount !== undefined && (
                          <span>Used {creative.usageCount}x</span>
                        )}
                      </div>
                    </CardContent>
                  </Card>
                </motion.div>
              );
            })}
          </div>
        ) : (
          <Card>
            <CardContent className="py-16 text-center">
              <Sparkles className="h-16 w-16 text-muted-foreground mx-auto mb-4" />
              <h3 className="text-lg font-semibold mb-2">No creatives yet</h3>
              <p className="text-muted-foreground mb-6">
                Generate ad creatives with AI or upload your own
              </p>
              <Button onClick={() => setGeneratorOpen(true)}>
                <Wand2 className="h-4 w-4 mr-2" />
                Generate with AI
              </Button>
            </CardContent>
          </Card>
        )}
      </motion.div>
    </PageLayout>
  );
}
