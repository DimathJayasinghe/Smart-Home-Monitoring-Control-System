import { updateDeviceStatus } from '../lib/deviceWrites';
import { MultiSwitchControls } from './MultiSwitchControls';
import { CameraControls } from './CameraControls';
import type { Device, DeviceStatus } from '../types';

const STATUSES: DeviceStatus[] = ['ON', 'OFF', 'ERROR', 'DISCONNECTED'];

export function DeviceCard({ floorId, device }: { floorId: string; device: Device }) {
  return (
    <div className="device-card">
      <div className="device-card-inner">
        <h3>{device.name}</h3>
        <span className={`status-badge status-${device.status.toLowerCase()}`}>{device.status}</span>
        {device.schedule && (
          <div className="schedule-note">
            SCHEDULE {device.schedule.startTime}–{device.schedule.endTime} ({device.schedule.enabled ? 'ON' : 'OFF'})
          </div>
        )}
        <div className="status-buttons">
          {STATUSES.map((status) => (
            <button
              key={status}
              className={status === device.status ? `active ${status.toLowerCase()}` : ''}
              onClick={() => updateDeviceStatus(floorId, device.id, device, status)}
            >
              {status}
            </button>
          ))}
        </div>
        {device.type === 'multiswitch' && <MultiSwitchControls floorId={floorId} device={device} />}
        {device.type === 'camera' && <CameraControls floorId={floorId} device={device} />}
      </div>
    </div>
  );
}
