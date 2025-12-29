'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import {
  Video,
  Play,
  Clock,
  MousePointer,
  AlertTriangle,
  Filter,
  Search,
  Star,
  Monitor,
  Smartphone,
  Tablet,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';

// Mock data for sessions
const mockSessions = [
  {
    id: '1',
    visitorId: 'v_abc123',
    startedAt: '2024-12-28T10:30:00Z',
    duration: 245,
    pageCount: 8,
    entryPage: '/pricing',
    exitPage: '/checkout',
    device: 'desktop',
    country: 'US',
    city: 'New York',
    converted: true,
    frustrationScore: 15,
    isStarred: true,
  },
  {
    id: '2',
    visitorId: 'v_def456',
    startedAt: '2024-12-28T09:15:00Z',
    duration: 89,
    pageCount: 3,
    entryPage: '/blog/seo-tips',
    exitPage: '/blog/seo-tips',
    device: 'mobile',
    country: 'UK',
    city: 'London',
    converted: false,
    frustrationScore: 65,
    isStarred: false,
  },
  {
    id: '3',
    visitorId: 'v_ghi789',
    startedAt: '2024-12-28T08:45:00Z',
    duration: 412,
    pageCount: 12,
    entryPage: '/',
    exitPage: '/thank-you',
    device: 'tablet',
    country: 'CA',
    city: 'Toronto',
    converted: true,
    frustrationScore: 8,
    isStarred: true,
  },
];

function formatDuration(seconds: number): string {
  const mins = Math.floor(seconds / 60);
  const secs = seconds % 60;
  return `${mins}:${secs.toString().padStart(2, '0')}`;
}

function getDeviceIcon(device: string) {
  switch (device) {
    case 'mobile':
      return Smartphone;
    case 'tablet':
      return Tablet;
    default:
      return Monitor;
  }
}

export default function SessionsPage() {
  const [searchQuery, setSearchQuery] = useState('');

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold">Session Recordings</h1>
          <p className="text-muted-foreground">
            Watch how visitors interact with your website
          </p>
        </div>
      </div>

      {/* Stats */}
      <div className="grid gap-4 md:grid-cols-4">
        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Total Sessions</CardTitle>
            <Video className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">1,284</div>
            <p className="text-xs text-muted-foreground">+12% from last week</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Avg. Duration</CardTitle>
            <Clock className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">3:42</div>
            <p className="text-xs text-muted-foreground">+8% from last week</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Avg. Pages</CardTitle>
            <MousePointer className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">5.2</div>
            <p className="text-xs text-muted-foreground">+3% from last week</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Frustrated</CardTitle>
            <AlertTriangle className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">18%</div>
            <p className="text-xs text-muted-foreground">-5% from last week</p>
          </CardContent>
        </Card>
      </div>

      {/* Filters */}
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center">
        <div className="relative flex-1 max-w-sm">
          <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            placeholder="Search sessions..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="pl-9"
          />
        </div>
        <Button variant="outline" size="sm">
          <Filter className="h-4 w-4 mr-2" />
          Filters
        </Button>
      </div>

      {/* Sessions List */}
      <div className="space-y-3">
        {mockSessions.map((session, index) => {
          const DeviceIcon = getDeviceIcon(session.device);

          return (
            <motion.div
              key={session.id}
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: index * 0.1 }}
            >
              <Card className="hover:shadow-md transition-shadow cursor-pointer">
                <CardContent className="p-4">
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-4">
                      <div className="h-10 w-10 rounded-full bg-primary/10 flex items-center justify-center">
                        <Play className="h-5 w-5 text-primary" />
                      </div>
                      <div>
                        <div className="flex items-center gap-2">
                          <span className="font-medium">{session.visitorId}</span>
                          {session.isStarred && (
                            <Star className="h-4 w-4 text-yellow-500 fill-yellow-500" />
                          )}
                          {session.converted && (
                            <Badge variant="default" className="bg-green-500">Converted</Badge>
                          )}
                          {session.frustrationScore > 50 && (
                            <Badge variant="destructive">Frustrated</Badge>
                          )}
                        </div>
                        <div className="flex items-center gap-3 text-sm text-muted-foreground">
                          <span>{session.entryPage} → {session.exitPage}</span>
                        </div>
                      </div>
                    </div>

                    <div className="flex items-center gap-6 text-sm">
                      <div className="flex items-center gap-1">
                        <DeviceIcon className="h-4 w-4 text-muted-foreground" />
                        <span className="capitalize">{session.device}</span>
                      </div>
                      <div className="flex items-center gap-1">
                        <Clock className="h-4 w-4 text-muted-foreground" />
                        <span>{formatDuration(session.duration)}</span>
                      </div>
                      <div className="text-muted-foreground">
                        {session.pageCount} pages
                      </div>
                      <div className="text-muted-foreground">
                        {session.city}, {session.country}
                      </div>
                      <Button size="sm">
                        <Play className="h-4 w-4 mr-1" />
                        Watch
                      </Button>
                    </div>
                  </div>
                </CardContent>
              </Card>
            </motion.div>
          );
        })}
      </div>
    </div>
  );
}
