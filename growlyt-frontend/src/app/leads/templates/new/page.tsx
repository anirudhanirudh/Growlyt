'use client';

import { useState, useCallback, useMemo } from 'react';
import { useRouter } from 'next/navigation';
import { motion } from 'framer-motion';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Badge } from '@/components/ui/badge';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Switch } from '@/components/ui/switch';
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from '@/components/ui/tooltip';
import {
  ArrowLeft,
  Save,
  Eye,
  Code,
  Smartphone,
  Monitor,
  Send,
  Variable,
  Type,
  Image,
  Link2,
  List,
  Bold,
  Italic,
  Underline,
  AlignLeft,
  AlignCenter,
  AlignRight,
} from 'lucide-react';
import Link from 'next/link';
import { toast } from 'sonner';
import { useCreateEmailTemplate } from '@/hooks/useLeads';
import { cn } from '@/lib/utils';

const EMAIL_VARIABLES = [
  { name: 'first_name', label: 'First Name', example: 'John' },
  { name: 'last_name', label: 'Last Name', example: 'Doe' },
  { name: 'email', label: 'Email', example: 'john@example.com' },
  { name: 'company', label: 'Company', example: 'Acme Inc' },
  { name: 'job_title', label: 'Job Title', example: 'Marketing Manager' },
  { name: 'unsubscribe_link', label: 'Unsubscribe Link', example: '#' },
  { name: 'view_in_browser_link', label: 'View in Browser', example: '#' },
  { name: 'current_year', label: 'Current Year', example: '2025' },
  { name: 'organization_name', label: 'Organization Name', example: 'Your Company' },
];

const CATEGORIES = [
  { value: 'welcome', label: 'Welcome' },
  { value: 'nurture', label: 'Nurture' },
  { value: 'promotional', label: 'Promotional' },
  { value: 'transactional', label: 'Transactional' },
  { value: 'newsletter', label: 'Newsletter' },
  { value: 'other', label: 'Other' },
];

export default function NewTemplatePage() {
  const router = useRouter();
  const [activeTab, setActiveTab] = useState('editor');
  const [previewMode, setPreviewMode] = useState<'desktop' | 'mobile'>('desktop');

  // Template state
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [subject, setSubject] = useState('');
  const [htmlContent, setHtmlContent] = useState(DEFAULT_TEMPLATE);
  const [textContent, setTextContent] = useState('');
  const [category, setCategory] = useState('nurture');
  const [isActive, setIsActive] = useState(true);
  const [isDefault, setIsDefault] = useState(false);

  const createTemplate = useCreateEmailTemplate();

  // Extract variables from content
  const usedVariables = useMemo(() => {
    const regex = /\{\{\s*(\w+)\s*\}\}/g;
    const matches = new Set<string>();
    let match;

    while ((match = regex.exec(htmlContent)) !== null) {
      matches.add(match[1]);
    }
    while ((match = regex.exec(subject)) !== null) {
      matches.add(match[1]);
    }

    return Array.from(matches);
  }, [htmlContent, subject]);

  const insertVariable = useCallback((variableName: string) => {
    const variableText = `{{${variableName}}}`;
    setHtmlContent((prev) => prev + variableText);
  }, []);

  // Render preview with sample data
  const previewHtml = useMemo(() => {
    let content = htmlContent;
    EMAIL_VARIABLES.forEach((v) => {
      const regex = new RegExp(`\\{\\{\\s*${v.name}\\s*\\}\\}`, 'g');
      content = content.replace(regex, v.example);
    });
    return content;
  }, [htmlContent]);

  const previewSubject = useMemo(() => {
    let content = subject;
    EMAIL_VARIABLES.forEach((v) => {
      const regex = new RegExp(`\\{\\{\\s*${v.name}\\s*\\}\\}`, 'g');
      content = content.replace(regex, v.example);
    });
    return content;
  }, [subject]);

  const handleSave = async () => {
    if (!name.trim()) {
      toast.error('Please enter a template name');
      return;
    }

    if (!subject.trim()) {
      toast.error('Please enter a subject line');
      return;
    }

    if (!htmlContent.trim()) {
      toast.error('Please enter email content');
      return;
    }

    try {
      await createTemplate.mutateAsync({
        name,
        description,
        subject,
        htmlContent,
        textContent: textContent || undefined,
        category,
        isActive,
        isDefault,
      });
      router.push('/leads/templates');
    } catch {
      // Error handled by mutation
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex items-center justify-between"
      >
        <div className="flex items-center gap-4">
          <Link href="/leads/templates">
            <Button variant="ghost" size="icon">
              <ArrowLeft className="h-4 w-4" />
            </Button>
          </Link>
          <div>
            <h1 className="text-2xl font-bold tracking-tight">Create Email Template</h1>
            <p className="text-muted-foreground">
              Design an email template for your nurture sequences
            </p>
          </div>
        </div>
        <Button onClick={handleSave} disabled={createTemplate.isPending}>
          <Save className="h-4 w-4 mr-2" />
          {createTemplate.isPending ? 'Saving...' : 'Save Template'}
        </Button>
      </motion.div>

      {/* Template Details */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        <Card>
          <CardHeader>
            <CardTitle className="text-base">Template Details</CardTitle>
          </CardHeader>
          <CardContent className="grid gap-4 sm:grid-cols-2">
            <div className="space-y-2">
              <Label htmlFor="name">Template Name</Label>
              <Input
                id="name"
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder="e.g., Welcome Email, Follow-up Sequence"
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="category">Category</Label>
              <Select value={category} onValueChange={setCategory}>
                <SelectTrigger>
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  {CATEGORIES.map((cat) => (
                    <SelectItem key={cat.value} value={cat.value}>
                      {cat.label}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
            <div className="space-y-2 sm:col-span-2">
              <Label htmlFor="description">Description (optional)</Label>
              <Textarea
                id="description"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                placeholder="Internal description for this template"
                rows={2}
              />
            </div>
            <div className="space-y-2 sm:col-span-2">
              <Label htmlFor="subject">Subject Line</Label>
              <Input
                id="subject"
                value={subject}
                onChange={(e) => setSubject(e.target.value)}
                placeholder="e.g., Welcome to {{organization_name}}, {{first_name}}!"
              />
              <p className="text-xs text-muted-foreground">
                Use variables like {'{{first_name}}'} to personalize
              </p>
            </div>
            <div className="flex items-center gap-6">
              <div className="flex items-center gap-2">
                <Switch
                  id="isActive"
                  checked={isActive}
                  onCheckedChange={setIsActive}
                />
                <Label htmlFor="isActive">Active</Label>
              </div>
              <div className="flex items-center gap-2">
                <Switch
                  id="isDefault"
                  checked={isDefault}
                  onCheckedChange={setIsDefault}
                />
                <Label htmlFor="isDefault">Default template</Label>
              </div>
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Editor Tabs */}
      <Tabs value={activeTab} onValueChange={setActiveTab}>
        <TabsList className="grid w-full grid-cols-3">
          <TabsTrigger value="editor" className="gap-2">
            <Code className="h-4 w-4" />
            Editor
          </TabsTrigger>
          <TabsTrigger value="preview" className="gap-2">
            <Eye className="h-4 w-4" />
            Preview
          </TabsTrigger>
          <TabsTrigger value="plaintext" className="gap-2">
            <Type className="h-4 w-4" />
            Plain Text
          </TabsTrigger>
        </TabsList>

        <motion.div
          key={activeTab}
          initial={{ opacity: 0, x: 10 }}
          animate={{ opacity: 1, x: 0 }}
          transition={{ duration: 0.2 }}
        >
          <TabsContent value="editor" className="mt-6">
            <div className="grid gap-6 lg:grid-cols-[1fr_280px]">
              {/* Main Editor */}
              <Card>
                <CardHeader className="pb-3">
                  <div className="flex items-center justify-between">
                    <CardTitle className="text-base">HTML Content</CardTitle>
                    <div className="flex items-center gap-1 text-muted-foreground">
                      <Badge variant="outline" className="text-xs">
                        {usedVariables.length} variables
                      </Badge>
                    </div>
                  </div>
                </CardHeader>
                <CardContent>
                  <Textarea
                    value={htmlContent}
                    onChange={(e) => setHtmlContent(e.target.value)}
                    placeholder="Enter your HTML email content..."
                    className="min-h-[500px] font-mono text-sm"
                  />
                </CardContent>
              </Card>

              {/* Variables Sidebar */}
              <div className="space-y-4">
                <Card>
                  <CardHeader className="pb-3">
                    <CardTitle className="flex items-center gap-2 text-base">
                      <Variable className="h-4 w-4" />
                      Variables
                    </CardTitle>
                  </CardHeader>
                  <CardContent>
                    <div className="space-y-2">
                      {EMAIL_VARIABLES.map((variable) => (
                        <TooltipProvider key={variable.name}>
                          <Tooltip>
                            <TooltipTrigger asChild>
                              <Button
                                variant="outline"
                                size="sm"
                                className="w-full justify-start text-left"
                                onClick={() => insertVariable(variable.name)}
                              >
                                <code className="text-xs">{`{{${variable.name}}}`}</code>
                              </Button>
                            </TooltipTrigger>
                            <TooltipContent>
                              <p className="font-medium">{variable.label}</p>
                              <p className="text-xs text-muted-foreground">
                                Example: {variable.example}
                              </p>
                            </TooltipContent>
                          </Tooltip>
                        </TooltipProvider>
                      ))}
                    </div>
                  </CardContent>
                </Card>

                <Card>
                  <CardHeader className="pb-3">
                    <CardTitle className="text-base">Used Variables</CardTitle>
                  </CardHeader>
                  <CardContent>
                    {usedVariables.length === 0 ? (
                      <p className="text-sm text-muted-foreground">
                        No variables used yet
                      </p>
                    ) : (
                      <div className="flex flex-wrap gap-2">
                        {usedVariables.map((v) => (
                          <Badge key={v} variant="secondary">
                            {v}
                          </Badge>
                        ))}
                      </div>
                    )}
                  </CardContent>
                </Card>
              </div>
            </div>
          </TabsContent>

          <TabsContent value="preview" className="mt-6">
            <Card>
              <CardHeader className="pb-3">
                <div className="flex items-center justify-between">
                  <div>
                    <CardTitle className="text-base">Email Preview</CardTitle>
                    <p className="text-sm text-muted-foreground mt-1">
                      Subject: {previewSubject || '(No subject)'}
                    </p>
                  </div>
                  <div className="flex items-center gap-2">
                    <Button
                      variant={previewMode === 'desktop' ? 'default' : 'outline'}
                      size="sm"
                      onClick={() => setPreviewMode('desktop')}
                    >
                      <Monitor className="h-4 w-4" />
                    </Button>
                    <Button
                      variant={previewMode === 'mobile' ? 'default' : 'outline'}
                      size="sm"
                      onClick={() => setPreviewMode('mobile')}
                    >
                      <Smartphone className="h-4 w-4" />
                    </Button>
                  </div>
                </div>
              </CardHeader>
              <CardContent>
                <div
                  className={cn(
                    'mx-auto border rounded-lg overflow-hidden bg-white',
                    previewMode === 'mobile' ? 'max-w-[375px]' : 'max-w-[800px]'
                  )}
                >
                  <div
                    className="p-4"
                    dangerouslySetInnerHTML={{ __html: previewHtml }}
                  />
                </div>
              </CardContent>
            </Card>
          </TabsContent>

          <TabsContent value="plaintext" className="mt-6">
            <Card>
              <CardHeader className="pb-3">
                <CardTitle className="text-base">Plain Text Version</CardTitle>
                <p className="text-sm text-muted-foreground">
                  Optional fallback for email clients that do not support HTML
                </p>
              </CardHeader>
              <CardContent>
                <Textarea
                  value={textContent}
                  onChange={(e) => setTextContent(e.target.value)}
                  placeholder="Enter plain text version of your email..."
                  className="min-h-[400px] font-mono text-sm"
                />
              </CardContent>
            </Card>
          </TabsContent>
        </motion.div>
      </Tabs>
    </div>
  );
}

const DEFAULT_TEMPLATE = `<!DOCTYPE html>
<html>
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Email Template</title>
  <style>
    body {
      font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
      line-height: 1.6;
      color: #333;
      margin: 0;
      padding: 0;
      background-color: #f5f5f5;
    }
    .container {
      max-width: 600px;
      margin: 0 auto;
      padding: 40px 20px;
    }
    .card {
      background: #ffffff;
      border-radius: 8px;
      padding: 40px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
    }
    h1 {
      font-size: 24px;
      font-weight: 600;
      margin: 0 0 20px 0;
      color: #111;
    }
    p {
      margin: 0 0 16px 0;
    }
    .button {
      display: inline-block;
      background: #0066cc;
      color: #ffffff;
      padding: 12px 24px;
      border-radius: 6px;
      text-decoration: none;
      font-weight: 500;
      margin: 20px 0;
    }
    .footer {
      margin-top: 40px;
      padding-top: 20px;
      border-top: 1px solid #eee;
      font-size: 12px;
      color: #666;
      text-align: center;
    }
    .footer a {
      color: #666;
    }
  </style>
</head>
<body>
  <div class="container">
    <div class="card">
      <h1>Hello {{first_name}},</h1>

      <p>Thank you for your interest in {{organization_name}}. We are excited to have you!</p>

      <p>This is a sample email template. You can customize this content to match your needs.</p>

      <a href="#" class="button">Get Started</a>

      <p>If you have any questions, feel free to reply to this email.</p>

      <p>Best regards,<br>The {{organization_name}} Team</p>

      <div class="footer">
        <p>&copy; {{current_year}} {{organization_name}}. All rights reserved.</p>
        <p><a href="{{unsubscribe_link}}">Unsubscribe</a> | <a href="{{view_in_browser_link}}">View in browser</a></p>
      </div>
    </div>
  </div>
</body>
</html>`;
