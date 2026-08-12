import { useState } from 'react';
import { updateDeviceStatus } from '../lib/deviceWrites';
import { MultiSwitchControls } from './MultiSwitchControls';
import { CameraControls } from './CameraControls';
import type { Device, DeviceStatus } from '../types';

const STATUSES: DeviceStatus[] = ['ON', 'OFF', 'ERROR', 'DISCONNECTED'];

export function DeviceCard({ floorId, device }: { floorId: string; device: Device }) {
  const [pendingStatus, setPendingStatus] = useState<DeviceStatus | null>(null);
  const [error, setError] = useState<string | null>(null);

  async function handleStatusClick(status: DeviceStatus) {
    if (pendingStatus || status === device.status) return;

    setPendingStatus(status);
    setError(null);
    try {
      await updateDeviceStatus(floorId, device.id, device, status);
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Unknown write failure';
      setError(`Update failed: ${message}`);
    } finally {
      setPendingStatus(null);
    }
  }

  return (
    <div className="device-card">
      <div className="device-card-inner">
        <h3>{device.name}</h3>
        <span className={`status-badge status-${device.status.toLowerCase()}`}>{device.status}</span>
        {device.schedule && (
          <div className="schedule-note">
            SCHEDULE {device.schedule.startTime}–{device.schedule.endTime} ({device.schedule.enabled ? 'ENABLED' : 'DISABLED'})
          </div>
        )}
        <div className="status-buttons">
          {STATUSES.map((status) => (
            <button
              key={status}
              className={status === device.status ? `active ${status.toLowerCase()}` : ''}
              disabled={pendingStatus !== null}
              onClick={() => handleStatusClick(status)}
            >
              {pendingStatus === status ? '...' : status}
            </button>
          ))}
        </div>
        {error && <div className="card-error" role="alert">{error}</div>}
        {device.type === 'multiswitch' && <MultiSwitchControls floorId={floorId} device={device} />}
        {device.type === 'camera' && <CameraControls floorId={floorId} device={device} />}
      </div>
    </div>
  );
}
