// simulator/src/writePath.integration.test.tsx
import { describe, it, expect, beforeAll, afterAll } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { doc, getDoc, setDoc, deleteDoc } from 'firebase/firestore';
import { db } from './firebase';
import App from './App';

describe('end-to-end write path', () => {
  beforeAll(async () => {
    await setDoc(doc(db, 'households/demo-household/floors/wp-floor-1'), {
      name: 'WP Floor', gridRows: 8, gridCols: 8, backgroundImageUrl: '', order: 0,
    });
    await setDoc(doc(db, 'households/demo-household/floors/wp-floor-1/devices/wp-dev-1'), {
      type: 'outlet', name: 'WP Test Outlet', row: 0, col: 0, status: 'OFF',
    });
  });

  afterAll(async () => {
    await deleteDoc(doc(db, 'households/demo-household/floors/wp-floor-1/devices/wp-dev-1'));
    await deleteDoc(doc(db, 'households/demo-household/floors/wp-floor-1'));
  });

  it('clicking ON in the rendered app actually flips the device in Firestore', async () => {
    const user = userEvent.setup();
    render(<App />);

    await waitFor(() => expect(screen.getByText('WP Test Outlet')).toBeInTheDocument());

    const card = screen.getByText('WP Test Outlet').closest('div')!;
    const onButton = Array.from(card.parentElement!.querySelectorAll('button')).find(
      (btn) => btn.textContent === 'ON'
    )!;
    await user.click(onButton);

    await waitFor(async () => {
      const snap = await getDoc(doc(db, 'households/demo-household/floors/wp-floor-1/devices/wp-dev-1'));
      expect(snap.data()?.status).toBe('ON');
    });
  });
});
