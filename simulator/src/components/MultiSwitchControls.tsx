import { toggleSwitch } from '../lib/deviceWrites';
import type { Device } from '../types';

export function MultiSwitchControls({ floorId, device }: { floorId: string; device: Device }) {
  if (!device.switches) return null;

  return (
    <div>
      {device.switches.map((sw) => (
        <div key={sw.id} className="switch-row">
          <span>{sw.label}</span>
          <span>
            <span className="switch-status">{sw.status}</span>
            <button
              aria-label={`${sw.label} toggle`}
              onClick={() => toggleSwitch(floorId, device.id, device.switches!, sw.id)}
            >
              Toggle
            </button>
          </span>
        </div>
      ))}
    </div>
  );
}
