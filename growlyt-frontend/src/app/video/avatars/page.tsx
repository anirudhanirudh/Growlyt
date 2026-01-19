'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import { useRouter } from 'next/navigation';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { PageLayout } from '@/components/layouts/page-layout';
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
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Users,
  Plus,
  Upload,
  Camera,
  Sparkles,
  Check,
  X,
  Play,
  Settings,
  Trash2,
} from 'lucide-react';
import {
  useAvatars,
  useStockAvatars,
  useCreateAvatar,
  useDeleteAvatar,
  useAnalyzePhoto,
} from '@/hooks/useVideo';

export default function AvatarStudioPage() {
  const router = useRouter();
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [showInstantModal, setShowInstantModal] = useState(false);
  const [activeTab, setActiveTab] = useState('all');
  const [photoUrl, setPhotoUrl] = useState('');

  const [newAvatar, setNewAvatar] = useState({
    name: '',
    type: 'REALISTIC',
    gender: '',
    photoUrl: '',
  });

  const { data: avatars, isLoading } = useAvatars();
  const { data: stockAvatars, isLoading: stockLoading } = useStockAvatars();
  const createAvatar = useCreateAvatar();
  const deleteAvatar = useDeleteAvatar();
  const analyzePhoto = useAnalyzePhoto();

  const customAvatars = avatars?.filter((a) => a.isCustom);
  const allAvatars = activeTab === 'stock' ? stockAvatars : activeTab === 'custom' ? customAvatars : avatars;

  const handleAnalyzePhoto = async () => {
    if (photoUrl) {
      const result = await analyzePhoto.mutateAsync(photoUrl);
      if (result.suitable) {
        setNewAvatar({ ...newAvatar, photoUrl });
      }
    }
  };

  const handleCreateAvatar = async () => {
    await createAvatar.mutateAsync({
      name: newAvatar.name,
      type: newAvatar.type,
      gender: newAvatar.gender || undefined,
      photoUrl: newAvatar.photoUrl || undefined,
      isCustom: true,
    });
    setShowCreateModal(false);
    setNewAvatar({ name: '', type: 'REALISTIC', gender: '', photoUrl: '' });
  };

  const handleInstantAvatar = async () => {
    if (photoUrl && analyzePhoto.data?.suitable) {
      await createAvatar.mutateAsync({
        name: 'Instant Avatar',
        type: 'INSTANT',
        photoUrl,
        isCustom: true,
      });
      setShowInstantModal(false);
      setPhotoUrl('');
    }
  };

  return (
    <PageLayout
      title="Avatar Studio"
      description="Manage AI avatars for your video content"
      actions={
        <div className="flex gap-2">
          <Dialog open={showInstantModal} onOpenChange={setShowInstantModal}>
            <DialogTrigger asChild>
              <Button variant="outline" className="gap-2">
                <Camera className="h-4 w-4" />
                Instant Avatar
              </Button>
            </DialogTrigger>
            <DialogContent>
              <DialogHeader>
                <DialogTitle>Create Instant Avatar</DialogTitle>
                <DialogDescription>
                  Upload a photo to create an instant talking avatar
                </DialogDescription>
              </DialogHeader>
              <div className="space-y-4 py-4">
                <div className="space-y-2">
                  <Label htmlFor="photo-url">Photo URL</Label>
                  <div className="flex gap-2">
                    <Input
                      id="photo-url"
                      placeholder="https://example.com/photo.jpg"
                      value={photoUrl}
                      onChange={(e) => setPhotoUrl(e.target.value)}
                    />
                    <Button
                      onClick={handleAnalyzePhoto}
                      disabled={!photoUrl || analyzePhoto.isPending}
                    >
                      Analyze
                    </Button>
                  </div>
                </div>

                {analyzePhoto.data && (
                  <Card className={analyzePhoto.data.suitable ? 'border-green-500' : 'border-red-500'}>
                    <CardContent className="p-4">
                      <div className="flex items-center gap-2 mb-3">
                        {analyzePhoto.data.suitable ? (
                          <>
                            <Check className="h-5 w-5 text-green-500" />
                            <span className="font-medium text-green-700">Photo is suitable</span>
                          </>
                        ) : (
                          <>
                            <X className="h-5 w-5 text-red-500" />
                            <span className="font-medium text-red-700">Photo has issues</span>
                          </>
                        )}
                      </div>
                      <div className="space-y-1">
                        <p className="text-sm text-muted-foreground">
                          Quality Score: {analyzePhoto.data.qualityScore}/100
                        </p>
                        <p className="text-sm text-muted-foreground">
                          Face Detected: {analyzePhoto.data.faceDetected ? 'Yes' : 'No'}
                        </p>
                        {analyzePhoto.data.issues.length > 0 && (
                          <ul className="mt-2 space-y-1">
                            {analyzePhoto.data.issues.map((issue, i) => (
                              <li key={i} className="text-sm text-red-600">
                                {issue}
                              </li>
                            ))}
                          </ul>
                        )}
                      </div>
                    </CardContent>
                  </Card>
                )}
              </div>
              <DialogFooter>
                <Button variant="outline" onClick={() => setShowInstantModal(false)}>
                  Cancel
                </Button>
                <Button
                  onClick={handleInstantAvatar}
                  disabled={!analyzePhoto.data?.suitable || createAvatar.isPending}
                >
                  Create Avatar
                </Button>
              </DialogFooter>
            </DialogContent>
          </Dialog>

          <Dialog open={showCreateModal} onOpenChange={setShowCreateModal}>
            <DialogTrigger asChild>
              <Button className="gap-2">
                <Plus className="h-4 w-4" />
                Create Avatar
              </Button>
            </DialogTrigger>
            <DialogContent>
              <DialogHeader>
                <DialogTitle>Create Custom Avatar</DialogTitle>
                <DialogDescription>
                  Configure a new custom avatar for your videos
                </DialogDescription>
              </DialogHeader>
              <div className="space-y-4 py-4">
                <div className="space-y-2">
                  <Label htmlFor="name">Avatar Name</Label>
                  <Input
                    id="name"
                    placeholder="Enter avatar name"
                    value={newAvatar.name}
                    onChange={(e) => setNewAvatar({ ...newAvatar, name: e.target.value })}
                  />
                </div>
                <div className="grid gap-4 grid-cols-2">
                  <div className="space-y-2">
                    <Label htmlFor="type">Avatar Type</Label>
                    <Select
                      value={newAvatar.type}
                      onValueChange={(value) => setNewAvatar({ ...newAvatar, type: value })}
                    >
                      <SelectTrigger id="type">
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="REALISTIC">Realistic</SelectItem>
                        <SelectItem value="CARTOON">Cartoon</SelectItem>
                        <SelectItem value="ANIMATED">Animated</SelectItem>
                        <SelectItem value="CUSTOM">Custom</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="gender">Gender</Label>
                    <Select
                      value={newAvatar.gender}
                      onValueChange={(value) => setNewAvatar({ ...newAvatar, gender: value })}
                    >
                      <SelectTrigger id="gender">
                        <SelectValue placeholder="Select gender" />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="male">Male</SelectItem>
                        <SelectItem value="female">Female</SelectItem>
                        <SelectItem value="neutral">Neutral</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                </div>
                <div className="space-y-2">
                  <Label htmlFor="avatar-photo">Photo URL (optional)</Label>
                  <Input
                    id="avatar-photo"
                    placeholder="https://example.com/avatar.jpg"
                    value={newAvatar.photoUrl}
                    onChange={(e) => setNewAvatar({ ...newAvatar, photoUrl: e.target.value })}
                  />
                </div>
              </div>
              <DialogFooter>
                <Button variant="outline" onClick={() => setShowCreateModal(false)}>
                  Cancel
                </Button>
                <Button
                  onClick={handleCreateAvatar}
                  disabled={!newAvatar.name || createAvatar.isPending}
                >
                  {createAvatar.isPending ? 'Creating...' : 'Create Avatar'}
                </Button>
              </DialogFooter>
            </DialogContent>
          </Dialog>
        </div>
      }
    >
      {/* Tabs */}
      <Tabs value={activeTab} onValueChange={setActiveTab}>
        <TabsList>
          <TabsTrigger value="all">All Avatars</TabsTrigger>
          <TabsTrigger value="stock">Stock</TabsTrigger>
          <TabsTrigger value="custom">Custom</TabsTrigger>
        </TabsList>

        <TabsContent value={activeTab} className="mt-6">
          {isLoading || stockLoading ? (
            <div className="grid gap-4 md:grid-cols-3 lg:grid-cols-4">
              {Array.from({ length: 8 }).map((_, i) => (
                <Card key={i}>
                  <CardContent className="p-4">
                    <Skeleton className="aspect-square rounded-lg mb-3" />
                    <Skeleton className="h-4 w-24 mb-2" />
                    <Skeleton className="h-3 w-16" />
                  </CardContent>
                </Card>
              ))}
            </div>
          ) : allAvatars && allAvatars.length > 0 ? (
            <motion.div
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              className="grid gap-4 md:grid-cols-3 lg:grid-cols-4"
            >
              {allAvatars.map((avatar, index) => (
                <motion.div
                  key={avatar.id}
                  initial={{ opacity: 0, y: 10 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{ delay: index * 0.05 }}
                >
                  <Card className="group hover:shadow-lg transition-all overflow-hidden">
                    <CardContent className="p-0">
                      <div className="relative aspect-square bg-muted">
                        {avatar.thumbnailUrl || avatar.photoUrl ? (
                          <img
                            src={avatar.thumbnailUrl || avatar.photoUrl}
                            alt={avatar.name}
                            className="w-full h-full object-cover"
                          />
                        ) : (
                          <div className="w-full h-full flex items-center justify-center">
                            <Users className="h-16 w-16 text-muted-foreground" />
                          </div>
                        )}
                        <div className="absolute inset-0 bg-black/50 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-2">
                          <Button size="sm" variant="secondary">
                            <Play className="h-4 w-4 mr-1" />
                            Preview
                          </Button>
                        </div>
                        <div className="absolute top-2 right-2 flex gap-1">
                          {avatar.isStock && (
                            <Badge className="bg-blue-500">Stock</Badge>
                          )}
                          {avatar.isCustom && (
                            <Badge className="bg-purple-500">Custom</Badge>
                          )}
                        </div>
                      </div>
                      <div className="p-4">
                        <div className="flex items-center justify-between mb-2">
                          <h3 className="font-medium truncate">{avatar.name}</h3>
                          {avatar.isCustom && (
                            <Button
                              size="icon"
                              variant="ghost"
                              className="h-8 w-8 opacity-0 group-hover:opacity-100 transition-opacity"
                              onClick={() => deleteAvatar.mutate(avatar.id)}
                            >
                              <Trash2 className="h-4 w-4 text-destructive" />
                            </Button>
                          )}
                        </div>
                        <div className="flex items-center gap-2 flex-wrap">
                          <Badge variant="outline" className="text-xs">
                            {avatar.type}
                          </Badge>
                          {avatar.gender && (
                            <Badge variant="outline" className="text-xs">
                              {avatar.gender}
                            </Badge>
                          )}
                        </div>
                      </div>
                    </CardContent>
                  </Card>
                </motion.div>
              ))}
            </motion.div>
          ) : (
            <div className="text-center py-12">
              <Users className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
              <h3 className="font-semibold text-lg mb-2">No avatars found</h3>
              <p className="text-muted-foreground mb-4">
                Create your first custom avatar or use stock avatars
              </p>
              <div className="flex justify-center gap-2">
                <Button variant="outline" onClick={() => setActiveTab('stock')}>
                  Browse Stock Avatars
                </Button>
                <Button onClick={() => setShowCreateModal(true)}>
                  <Plus className="h-4 w-4 mr-2" />
                  Create Avatar
                </Button>
              </div>
            </div>
          )}
        </TabsContent>
      </Tabs>

      {/* Tips Card */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.2 }}
      >
        <Card className="bg-gradient-to-br from-blue-50 to-cyan-50 dark:from-blue-950/30 dark:to-cyan-950/30 border-0">
          <CardContent className="p-6">
            <div className="flex items-start gap-4">
              <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-blue-500 text-white flex-shrink-0">
                <Sparkles className="h-5 w-5" />
              </div>
              <div>
                <h3 className="font-semibold mb-1">Tips for Great Avatars</h3>
                <ul className="space-y-1 text-sm text-muted-foreground">
                  <li>Use high-resolution photos with clear facial features</li>
                  <li>Ensure good lighting and a neutral background</li>
                  <li>Front-facing photos work best for instant avatars</li>
                  <li>Avoid photos with sunglasses or heavy shadows</li>
                </ul>
              </div>
            </div>
          </CardContent>
        </Card>
      </motion.div>
    </PageLayout>
  );
}
