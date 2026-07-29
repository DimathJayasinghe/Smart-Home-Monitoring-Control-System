import { useEffect } from 'react';
import { cycleSnapshot } from '../lib/deviceWrites';
import type { Device } from '../types';

const CYCLE_MS = 4000;

export function CameraControls({ floorId, device }: { floorId: string; device: Device }) {
  const total = device.snapshotUrls?.length ?? 0;
  const currentIndex = device.currentSnapshotIndex;

  useEffect(() => {
    if (total <= 1 || currentIndex === undefined) return;
    const timer = setTimeout(() => {
      cycleSnapshot(floorId, device.id, currentIndex, total);
    }, CYCLE_MS);
    return () => clearTimeout(timer);
  }, [floorId, device.id, currentIndex, total]);

  if (!device.snapshotUrls || currentIndex === undefined) return null;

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
