import { useEffect } from 'react';
import { cycleSnapshot } from '../lib/deviceWrites';
import type { Device } from '../types';

const CYCLE_MS = 4000;

export function CameraControls({ floorId, device }: { floorId: string; device: Device }) {
  const total = device.snapshotUrls?.length ?? 0;
  const currentIndex =
    device.currentSnapshotIndex === undefined || total === 0
      ? undefined
      : Math.min(Math.max(device.currentSnapshotIndex, 0), total - 1);
  const isLive = device.status === 'ON';

  useEffect(() => {
    if (!isLive || total <= 1 || currentIndex === undefined) return;
    const timer = setTimeout(() => {
      cycleSnapshot(floorId, device.id, currentIndex, total);
    }, CYCLE_MS);
    return () => clearTimeout(timer);
  }, [floorId, device.id, currentIndex, total, isLive]);

  if (!device.snapshotUrls || currentIndex === undefined) return null;

  if (!isLive) {
    return (
      <div className="camera-feed camera-feed-off">
        <div className="camera-feed-frame camera-feed-placeholder">
          <span>{device.status === 'OFF' ? 'CAMERA OFF' : device.status}</span>
        </div>
      </div>
    );
  }

  const currentUrl = device.snapshotUrls[currentIndex];

  return (
    <div className="camera-feed">
      <div className="camera-feed-frame">
        <img src={currentUrl} alt={`${device.name} snapshot`} />
      </div>
      <div className="camera-feed-caption">
        <span>
          <span className="camera-live-dot" />
          LIVE FEED
        </span>
        <span>
          {currentIndex + 1} / {total}
        </span>
      </div>
    </div>
  );
}
