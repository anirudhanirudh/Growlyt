'use client';

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { motion } from 'framer-motion';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  ArrowLeft,
  FileText,
  Loader2,
  Sparkles,
} from 'lucide-react';
import { useCreateArticle } from '@/hooks/useContent';
import type { ContentType } from '@/types/content';

const contentTypes: { value: ContentType; label: string; description: string }[] = [
  { value: 'BLOG_POST', label: 'Blog Post', description: 'Standard blog article' },
  { value: 'GUIDE', label: 'Guide', description: 'In-depth comprehensive guide' },
  { value: 'LISTICLE', label: 'Listicle', description: 'List-based article' },
  { value: 'HOW_TO', label: 'How-To', description: 'Step-by-step tutorial' },
  { value: 'COMPARISON', label: 'Comparison', description: 'Product or service comparison' },
  { value: 'CASE_STUDY', label: 'Case Study', description: 'Real-world example analysis' },
  { value: 'FAQ', label: 'FAQ', description: 'Frequently asked questions' },
];

const articleSchema = z.object({
  title: z.string().min(1, 'Title is required').max(200, 'Title too long'),
  slug: z.string().min(1, 'Slug is required').regex(/^[a-z0-9-]+$/, 'Slug must be lowercase with hyphens only'),
  contentType: z.string().min(1, 'Content type is required'),
  excerpt: z.string().max(300, 'Excerpt too long').optional(),
  content: z.string().optional(),
  category: z.string().optional(),
});

type ArticleFormData = z.infer<typeof articleSchema>;

export default function NewArticlePage() {
  const router = useRouter();
  const createArticle = useCreateArticle();
  const [isCreating, setIsCreating] = useState(false);

  const {
    register,
    handleSubmit,
    watch,
    setValue,
    formState: { errors },
  } = useForm<ArticleFormData>({
    resolver: zodResolver(articleSchema),
    defaultValues: {
      title: '',
      slug: '',
      contentType: 'BLOG_POST',
      excerpt: '',
      content: '',
      category: '',
    },
  });

  const title = watch('title');

  // Auto-generate slug from title
  useEffect(() => {
    if (title) {
      const slug = title
        .toLowerCase()
        .replace(/[^a-z0-9\s-]/g, '')
        .replace(/\s+/g, '-')
        .replace(/-+/g, '-')
        .substring(0, 100);
      setValue('slug', slug);
    }
  }, [title, setValue]);

  const onSubmit = async (data: ArticleFormData) => {
    setIsCreating(true);
    try {
      const article = await createArticle.mutateAsync({
        title: data.title,
        slug: data.slug,
        contentType: data.contentType as ContentType,
        excerpt: data.excerpt,
        content: data.content || '',
        category: data.category,
      });
      // Redirect to the editor
      router.push(`/content/articles/${article.id}/edit`);
    } catch (error) {
      console.error('Failed to create article:', error);
      setIsCreating(false);
    }
  };

  return (
    <div className="min-h-screen bg-background">
      <div className="container max-w-3xl mx-auto py-8 px-4">
        {/* Header */}
        <motion.div
          initial={{ opacity: 0, y: -10 }}
          animate={{ opacity: 1, y: 0 }}
          className="flex items-center gap-4 mb-8"
        >
          <Button variant="ghost" size="icon" onClick={() => router.push('/content/library')}>
            <ArrowLeft className="h-4 w-4" />
          </Button>
          <div>
            <h1 className="text-2xl font-bold">Create New Article</h1>
            <p className="text-muted-foreground">
              Start writing your article from scratch
            </p>
          </div>
        </motion.div>

        {/* Form */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.1 }}
        >
          <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
            {/* Content Type Selection */}
            <Card>
              <CardHeader>
                <CardTitle className="text-lg">Content Type</CardTitle>
                <CardDescription>
                  Choose the type of content you want to create
                </CardDescription>
              </CardHeader>
              <CardContent>
                <div className="grid gap-3 md:grid-cols-2 lg:grid-cols-3">
                  {contentTypes.map((type) => {
                    const isSelected = watch('contentType') === type.value;
                    return (
                      <div
                        key={type.value}
                        onClick={() => setValue('contentType', type.value)}
                        className={`
                          cursor-pointer rounded-lg border-2 p-4 transition-all
                          ${isSelected
                            ? 'border-primary bg-primary/5'
                            : 'border-border hover:border-primary/50'
                          }
                        `}
                      >
                        <div className="flex items-center gap-2">
                          <FileText className={`h-4 w-4 ${isSelected ? 'text-primary' : 'text-muted-foreground'}`} />
                          <span className="font-medium">{type.label}</span>
                        </div>
                        <p className="text-xs text-muted-foreground mt-1">
                          {type.description}
                        </p>
                      </div>
                    );
                  })}
                </div>
                {errors.contentType && (
                  <p className="text-sm text-destructive mt-2">{errors.contentType.message}</p>
                )}
              </CardContent>
            </Card>

            {/* Basic Information */}
            <Card>
              <CardHeader>
                <CardTitle className="text-lg">Article Details</CardTitle>
                <CardDescription>
                  Enter the basic information for your article
                </CardDescription>
              </CardHeader>
              <CardContent className="space-y-4">
                {/* Title */}
                <div className="space-y-2">
                  <Label htmlFor="title">Title *</Label>
                  <Input
                    id="title"
                    {...register('title')}
                    placeholder="Enter your article title..."
                    className="text-lg"
                  />
                  {errors.title && (
                    <p className="text-sm text-destructive">{errors.title.message}</p>
                  )}
                </div>

                {/* Slug */}
                <div className="space-y-2">
                  <Label htmlFor="slug">URL Slug *</Label>
                  <div className="flex items-center gap-2">
                    <span className="text-sm text-muted-foreground">yourdomain.com/blog/</span>
                    <Input
                      id="slug"
                      {...register('slug')}
                      placeholder="article-slug"
                      className="flex-1"
                    />
                  </div>
                  {errors.slug && (
                    <p className="text-sm text-destructive">{errors.slug.message}</p>
                  )}
                </div>

                {/* Category */}
                <div className="space-y-2">
                  <Label htmlFor="category">Category</Label>
                  <Input
                    id="category"
                    {...register('category')}
                    placeholder="e.g., Marketing, Technology, Business"
                  />
                </div>

                {/* Excerpt */}
                <div className="space-y-2">
                  <Label htmlFor="excerpt">Excerpt (Optional)</Label>
                  <Textarea
                    id="excerpt"
                    {...register('excerpt')}
                    placeholder="Brief summary of your article..."
                    rows={3}
                  />
                  <p className="text-xs text-muted-foreground">
                    {watch('excerpt')?.length || 0}/300 characters
                  </p>
                </div>

                {/* Initial Content */}
                <div className="space-y-2">
                  <Label htmlFor="content">Initial Content (Optional)</Label>
                  <Textarea
                    id="content"
                    {...register('content')}
                    placeholder="Start writing your content here, or leave blank to start in the editor..."
                    rows={8}
                    className="font-mono text-sm"
                  />
                  <p className="text-xs text-muted-foreground">
                    You can add more content in the full editor after creation
                  </p>
                </div>
              </CardContent>
            </Card>

            {/* Actions */}
            <div className="flex items-center justify-between pt-4">
              <Button
                type="button"
                variant="outline"
                onClick={() => router.push('/content/library')}
              >
                Cancel
              </Button>
              <div className="flex gap-3">
                <Button
                  type="button"
                  variant="outline"
                  onClick={() => router.push('/content/create')}
                  className="gap-2"
                >
                  <Sparkles className="h-4 w-4" />
                  Use AI Instead
                </Button>
                <Button type="submit" disabled={isCreating} className="gap-2">
                  {isCreating ? (
                    <>
                      <Loader2 className="h-4 w-4 animate-spin" />
                      Creating...
                    </>
                  ) : (
                    <>
                      <FileText className="h-4 w-4" />
                      Create Article
                    </>
                  )}
                </Button>
              </div>
            </div>
          </form>
        </motion.div>
      </div>
    </div>
  );
}
