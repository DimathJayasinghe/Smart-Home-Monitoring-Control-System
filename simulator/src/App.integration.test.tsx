// simulator/src/App.integration.test.tsx
import { describe, it, expect, beforeAll, afterAll } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { doc, setDoc, deleteDoc } from 'firebase/firestore';
import { db } from './firebase';
import App from './App';

describe('App', () => {
  beforeAll(async () => {
    await setDoc(doc(db, 'households/demo-household/floors/app-floor-1'), {
      name: 'App Floor One', gridRows: 8, gridCols: 8, backgroundImageUrl: '', order: 0,
    });
    await setDoc(doc(db, 'households/demo-household/floors/app-floor-1/devices/app-dev-1'), {
      type: 'outlet', name: 'App Device One', row: 0, col: 0, status: 'OFF',
    });
    await setDoc(doc(db, 'households/demo-household/floors/app-floor-2'), {
      name: 'App Floor Two', gridRows: 8, gridCols: 8, backgroundImageUrl: '', order: 1,
    });
    await setDoc(doc(db, 'households/demo-household/floors/app-floor-2/devices/app-dev-2'), {
      type: 'outlet', name: 'App Device Two', row: 0, col: 0, status: 'OFF',
    });
  });

  afterAll(async () => {
    await deleteDoc(doc(db, 'households/demo-household/floors/app-floor-1/devices/app-dev-1'));
    await deleteDoc(doc(db, 'households/demo-household/floors/app-floor-1'));
    await deleteDoc(doc(db, 'households/demo-household/floors/app-floor-2/devices/app-dev-2'));
    await deleteDoc(doc(db, 'households/demo-household/floors/app-floor-2'));
  });

  it('shows the first floor devices and switches floors on tab click', async () => {
    const user = userEvent.setup();
    render(<App />);

    await waitFor(() => expect(screen.getByText('App Device One')).toBeInTheDocument());
    expect(screen.queryByText('App Device Two')).not.toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: 'App Floor Two' }));

    await waitFor(() => expect(screen.getByText('App Device Two')).toBeInTheDocument());
    expect(screen.queryByText('App Device One')).not.toBeInTheDocument();
  });
});
