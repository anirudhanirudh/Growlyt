'use client';

import { useState, useEffect } from 'react';
import { motion } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Badge } from '@/components/ui/badge';
import { PageLayout } from '@/components/layouts/page-layout';
import { Skeleton } from '@/components/ui/skeleton';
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
  Save,
  Plus,
  Trash2,
  GripVertical,
} from 'lucide-react';
import { useBrief, useUpdateBrief } from '@/hooks/useContent';
import type { ContentBrief, ContentType, BriefStatus } from '@/types/content';

const contentTypes: { value: ContentType; label: string }[] = [
  { value: 'BLOG_POST', label: 'Blog Post' },
  { value: 'GUIDE', label: 'Guide' },
  { value: 'LISTICLE', label: 'Listicle' },
  { value: 'HOW_TO', label: 'How-To' },
  { value: 'COMPARISON', label: 'Comparison' },
  { value: 'CASE_STUDY', label: 'Case Study' },
  { value: 'FAQ', label: 'FAQ' },
  { value: 'NEWS', label: 'News' },
  { value: 'LANDING_PAGE', label: 'Landing Page' },
];

const briefStatuses: { value: BriefStatus; label: string }[] = [
  { value: 'DRAFT', label: 'Draft' },
  { value: 'APPROVED', label: 'Approved' },
  { value: 'IN_PROGRESS', label: 'In Progress' },
  { value: 'COMPLETED', label: 'Completed' },
];

interface OutlineSection {
  heading: string;
  type: string;
  points: string[];
  targetWords: number;
}

export default function EditBriefPage({ params }: { params: { briefId: string } }) {
  const { briefId } = params;
  const [mounted, setMounted] = useState(false);
  const { data: brief, isLoading, error } = useBrief(briefId);
  const updateBrief = useUpdateBrief();

  const [title, setTitle] = useState('');
  const [contentType, setContentType] = useState<ContentType>('BLOG_POST');
  const [targetWordCount, setTargetWordCount] = useState(1500);
  const [targetAudience, setTargetAudience] = useState('');
  const [status, setStatus] = useState<BriefStatus>('DRAFT');
  const [outline, setOutline] = useState<OutlineSection[]>([]);
  const [keyPoints, setKeyPoints] = useState<string[]>([]);
  const [questionsToAnswer, setQuestionsToAnswer] = useState<string[]>([]);

  useEffect(() => {
    setMounted(true);
  }, []);

  useEffect(() => {
    if (brief) {
      setTitle(brief.title);
      setContentType(brief.contentType);
      setTargetWordCount(brief.targetWordCount);
      setTargetAudience(brief.targetAudience || '');
      setStatus(brief.status);
      setOutline(brief.outline?.sections || []);
      setKeyPoints(brief.keyPoints || []);
      setQuestionsToAnswer(brief.questionsToAnswer || []);
    }
  }, [brief]);

  const handleSave = async () => {
    await updateBrief.mutateAsync({
      briefId,
      data: {
        title,
        contentType,
        targetWordCount,
        targetAudience: targetAudience || undefined,
        status,
        outline: { sections: outline },
        keyPoints,
        questionsToAnswer,
      },
    });
    window.location.href = `/content/strategy/${briefId}`;
  };

  const addOutlineSection = () => {
    setOutline([...outline, { heading: '', type: 'section', points: [], targetWords: 200 }]);
  };

  const updateOutlineSection = (index: number, field: keyof OutlineSection, value: string | number | string[]) => {
    const updated = [...outline];
    updated[index] = { ...updated[index], [field]: value };
    setOutline(updated);
  };

  const removeOutlineSection = (index: number) => {
    setOutline(outline.filter((_, i) => i !== index));
  };

  const addPoint = (sectionIndex: number) => {
    const updated = [...outline];
    updated[sectionIndex].points = [...updated[sectionIndex].points, ''];
    setOutline(updated);
  };

  const updatePoint = (sectionIndex: number, pointIndex: number, value: string) => {
    const updated = [...outline];
    updated[sectionIndex].points[pointIndex] = value;
    setOutline(updated);
  };

  const removePoint = (sectionIndex: number, pointIndex: number) => {
    const updated = [...outline];
    updated[sectionIndex].points = updated[sectionIndex].points.filter((_, i) => i !== pointIndex);
    setOutline(updated);
  };

  const addKeyPoint = () => setKeyPoints([...keyPoints, '']);
  const updateKeyPoint = (index: number, value: string) => {
    const updated = [...keyPoints];
    updated[index] = value;
    setKeyPoints(updated);
  };
  const removeKeyPoint = (index: number) => setKeyPoints(keyPoints.filter((_, i) => i !== index));

  const addQuestion = () => setQuestionsToAnswer([...questionsToAnswer, '']);
  const updateQuestion = (index: number, value: string) => {
    const updated = [...questionsToAnswer];
    updated[index] = value;
    setQuestionsToAnswer(updated);
  };
  const removeQuestion = (index: number) => setQuestionsToAnswer(questionsToAnswer.filter((_, i) => i !== index));

  // Prevent hydration mismatch by returning null on server
  if (!mounted) {
    return null;
  }

  if (isLoading) {
    return (
      <PageLayout title="Loading Brief..." description="">
        <div className="space-y-6">
          <Skeleton className="h-32 w-full" />
          <Skeleton className="h-64 w-full" />
        </div>
      </PageLayout>
    );
  }

  if (error || !brief) {
    return (
      <PageLayout title="Brief Not Found" description="">
        <Card>
          <CardContent className="py-12 text-center">
            <FileText className="mx-auto h-12 w-12 text-muted-foreground mb-4" />
            <h3 className="text-lg font-semibold mb-2">Brief not found</h3>
            <p className="text-muted-foreground mb-4">The content brief you're looking for doesn't exist.</p>
            <Button onClick={() => window.location.href = '/content/strategy'}>
              <ArrowLeft className="mr-2 h-4 w-4" />
              Back to Strategy
            </Button>
          </CardContent>
        </Card>
      </PageLayout>
    );
  }

  return (
    <PageLayout
      title="Edit Brief"
      description={`Editing: ${brief.title}`}
      actions={
        <div className="flex gap-2">
          <Button variant="outline" onClick={() => window.location.href = `/content/strategy/${briefId}`}>
            <ArrowLeft className="mr-2 h-4 w-4" />
            Cancel
          </Button>
          <Button onClick={handleSave} disabled={updateBrief.isPending}>
            <Save className="mr-2 h-4 w-4" />
            {updateBrief.isPending ? 'Saving...' : 'Save Changes'}
          </Button>
        </div>
      }
    >
      <div className="space-y-6">
        {/* Basic Info */}
        <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }}>
          <Card>
            <CardHeader>
              <CardTitle>Basic Information</CardTitle>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="grid gap-4 md:grid-cols-2">
                <div className="md:col-span-2">
                  <Label htmlFor="title">Title</Label>
                  <Input
                    id="title"
                    value={title}
                    onChange={(e) => setTitle(e.target.value)}
                    placeholder="Enter brief title"
                  />
                </div>
                <div>
                  <Label htmlFor="status">Status</Label>
                  <Select value={status} onValueChange={(v) => setStatus(v as BriefStatus)}>
                    <SelectTrigger>
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      {briefStatuses.map((s) => (
                        <SelectItem key={s.value} value={s.value}>{s.label}</SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>
                <div>
                  <Label htmlFor="wordCount">Target Word Count</Label>
                  <Input
                    id="wordCount"
                    type="number"
                    value={targetWordCount}
                    onChange={(e) => setTargetWordCount(parseInt(e.target.value) || 1500)}
                  />
                </div>
                <div className="md:col-span-2">
                  <Label htmlFor="audience">Target Audience</Label>
                  <Input
                    id="audience"
                    value={targetAudience}
                    onChange={(e) => setTargetAudience(e.target.value)}
                    placeholder="e.g., Marketing professionals, Small business owners"
                  />
                </div>
              </div>
            </CardContent>
          </Card>
        </motion.div>

        {/* Content Outline */}
        <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 0.1 }}>
          <Card>
            <CardHeader>
              <div className="flex items-center justify-between">
                <div>
                  <CardTitle>Content Outline</CardTitle>
                  <CardDescription>Define the structure of your content</CardDescription>
                </div>
                <Button variant="outline" size="sm" onClick={addOutlineSection}>
                  <Plus className="mr-2 h-4 w-4" />
                  Add Section
                </Button>
              </div>
            </CardHeader>
            <CardContent>
              {outline.length === 0 ? (
                <p className="text-sm text-muted-foreground text-center py-8">
                  No outline sections yet. Click "Add Section" to start building your content structure.
                </p>
              ) : (
                <div className="space-y-4">
                  {outline.map((section, sIdx) => (
                    <div key={sIdx} className="border rounded-lg p-4">
                      <div className="flex items-start gap-2 mb-3">
                        <GripVertical className="h-5 w-5 text-muted-foreground mt-2 cursor-grab" />
                        <div className="flex-1 space-y-3">
                          <div className="flex gap-2">
                            <Input
                              value={section.heading}
                              onChange={(e) => updateOutlineSection(sIdx, 'heading', e.target.value)}
                              placeholder="Section heading"
                              className="flex-1"
                            />
                            <Input
                              type="number"
                              value={section.targetWords}
                              onChange={(e) => updateOutlineSection(sIdx, 'targetWords', parseInt(e.target.value) || 200)}
                              className="w-24"
                              placeholder="Words"
                            />
                            <Button variant="ghost" size="icon" onClick={() => removeOutlineSection(sIdx)}>
                              <Trash2 className="h-4 w-4 text-destructive" />
                            </Button>
                          </div>
                          <div className="pl-4 space-y-2">
                            {section.points.map((point, pIdx) => (
                              <div key={pIdx} className="flex gap-2">
                                <Input
                                  value={point}
                                  onChange={(e) => updatePoint(sIdx, pIdx, e.target.value)}
                                  placeholder="Point to cover"
                                  className="flex-1"
                                />
                                <Button variant="ghost" size="icon" onClick={() => removePoint(sIdx, pIdx)}>
                                  <Trash2 className="h-4 w-4 text-muted-foreground" />
                                </Button>
                              </div>
                            ))}
                            <Button variant="ghost" size="sm" onClick={() => addPoint(sIdx)}>
                              <Plus className="mr-1 h-3 w-3" />
                              Add Point
                            </Button>
                          </div>
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>

        {/* Key Points */}
        <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 0.2 }}>
          <Card>
            <CardHeader>
              <div className="flex items-center justify-between">
                <div>
                  <CardTitle>Key Points</CardTitle>
                  <CardDescription>Main points to emphasize in the content</CardDescription>
                </div>
                <Button variant="outline" size="sm" onClick={addKeyPoint}>
                  <Plus className="mr-2 h-4 w-4" />
                  Add Point
                </Button>
              </div>
            </CardHeader>
            <CardContent>
              {keyPoints.length === 0 ? (
                <p className="text-sm text-muted-foreground text-center py-4">No key points added yet.</p>
              ) : (
                <div className="space-y-2">
                  {keyPoints.map((point, idx) => (
                    <div key={idx} className="flex gap-2">
                      <Input
                        value={point}
                        onChange={(e) => updateKeyPoint(idx, e.target.value)}
                        placeholder="Enter key point"
                      />
                      <Button variant="ghost" size="icon" onClick={() => removeKeyPoint(idx)}>
                        <Trash2 className="h-4 w-4 text-muted-foreground" />
                      </Button>
                    </div>
                  ))}
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>

        {/* Questions to Answer */}
        <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: 0.3 }}>
          <Card>
            <CardHeader>
              <div className="flex items-center justify-between">
                <div>
                  <CardTitle>Questions to Answer</CardTitle>
                  <CardDescription>Questions the content should address</CardDescription>
                </div>
                <Button variant="outline" size="sm" onClick={addQuestion}>
                  <Plus className="mr-2 h-4 w-4" />
                  Add Question
                </Button>
              </div>
            </CardHeader>
            <CardContent>
              {questionsToAnswer.length === 0 ? (
                <p className="text-sm text-muted-foreground text-center py-4">No questions added yet.</p>
              ) : (
                <div className="space-y-2">
                  {questionsToAnswer.map((q, idx) => (
                    <div key={idx} className="flex gap-2">
                      <Input
                        value={q}
                        onChange={(e) => updateQuestion(idx, e.target.value)}
                        placeholder="Enter question"
                      />
                      <Button variant="ghost" size="icon" onClick={() => removeQuestion(idx)}>
                        <Trash2 className="h-4 w-4 text-muted-foreground" />
                      </Button>
                    </div>
                  ))}
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>
      </div>
    </PageLayout>
  );
}
