import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { render, screen } from '@testing-library/react';
import { CameraControls } from './CameraControls';
import * as deviceWrites from '../lib/deviceWrites';
import type { Device } from '../types';

vi.mock('../lib/deviceWrites');

describe('CameraControls', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    vi.mocked(deviceWrites.cycleSnapshot).mockResolvedValue(undefined);
    vi.useFakeTimers();
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  const device: Device = {
    id: 'cam-1',
    type: 'camera',
    name: 'Front Door Camera',
    row: 0,
    col: 0,
    status: 'ON',
    snapshotUrls: ['a.jpg', 'b.jpg', 'c.jpg'],
    currentSnapshotIndex: 1,
  };

  it('renders the current snapshot url', () => {
    render(<CameraControls floorId="floor-1" device={device} />);
    expect(screen.getByRole('img')).toHaveAttribute('src', 'b.jpg');
  });

  it('automatically cycles to the next snapshot after the interval elapses', () => {
    render(<CameraControls floorId="floor-1" device={device} />);
    expect(deviceWrites.cycleSnapshot).not.toHaveBeenCalled();

    vi.advanceTimersByTime(4000);

    expect(deviceWrites.cycleSnapshot).toHaveBeenCalledWith('floor-1', 'cam-1', 1, 3);
  });

  it('does not render or cycle a live feed while the camera is off', () => {
    render(<CameraControls floorId="floor-1" device={{ ...device, status: 'OFF' }} />);

    expect(screen.queryByRole('img')).not.toBeInTheDocument();
    expect(screen.getByText('CAMERA OFF')).toBeInTheDocument();

    vi.advanceTimersByTime(10000);

    expect(deviceWrites.cycleSnapshot).not.toHaveBeenCalled();
  });

  it('does not schedule a cycle for a single-snapshot camera', () => {
    render(
      <CameraControls
        floorId="floor-1"
        device={{ ...device, snapshotUrls: ['a.jpg'], currentSnapshotIndex: 0 }}
      />
    );

    vi.advanceTimersByTime(10000);

    expect(deviceWrites.cycleSnapshot).not.toHaveBeenCalled();
  });
});
