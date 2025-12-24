'use client';

import * as React from 'react';
import { Monitor, Tablet, Smartphone } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { cn } from '@/lib/utils';

export type DeviceType = 'desktop' | 'tablet' | 'mobile';

export interface DeviceConfig {
  type: DeviceType;
  width: number;
  height: number;
  label: string;
  icon: React.FC<{ className?: string }>;
}

export const deviceConfigs: Record<DeviceType, DeviceConfig> = {
  desktop: {
    type: 'desktop',
    width: 1440,
    height: 900,
    label: 'Desktop',
    icon: Monitor,
  },
  tablet: {
    type: 'tablet',
    width: 768,
    height: 1024,
    label: 'Tablet',
    icon: Tablet,
  },
  mobile: {
    type: 'mobile',
    width: 375,
    height: 812,
    label: 'Mobile',
    icon: Smartphone,
  },
};

interface DeviceSwitcherProps {
  value: DeviceType;
  onChange: (device: DeviceType) => void;
  className?: string;
}

export function DeviceSwitcher({
  value,
  onChange,
  className,
}: DeviceSwitcherProps) {
  const devices: DeviceType[] = ['desktop', 'tablet', 'mobile'];

  return (
    <div className={cn('flex items-center rounded-lg border p-1', className)}>
      {devices.map((device) => {
        const config = deviceConfigs[device];
        const Icon = config.icon;
        const isActive = value === device;

        return (
          <Button
            key={device}
            variant={isActive ? 'secondary' : 'ghost'}
            size="sm"
            className={cn(
              'gap-2 px-3',
              isActive && 'bg-muted'
            )}
            onClick={() => onChange(device)}
          >
            <Icon className="h-4 w-4" />
            <span className="hidden sm:inline">{config.label}</span>
          </Button>
        );
      })}
    </div>
  );
}
