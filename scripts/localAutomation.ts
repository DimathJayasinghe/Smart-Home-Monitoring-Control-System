import * as admin from 'firebase-admin';
import { runSafetyCutoffSweep } from '../functions/src/safetyCutoff';
import { currentHHMM, runScheduleSweep } from '../functions/src/scheduleWorker';

process.env.FIRESTORE_EMULATOR_HOST = process.env.FIRESTORE_EMULATOR_HOST ?? 'localhost:8080';

const app = admin.initializeApp({ projectId: 'smart-home-mad-project' }, 'local-automation');
const db = app.firestore();
const messaging = {
  send: async () => 'local-automation-noop',
} as unknown as admin.messaging.Messaging;

let running = false;

async function tick() {
  if (running) return;
  running = true;

  try {
    const cutoffs = await runSafetyCutoffSweep(db, messaging, Date.now());
    const scheduled = await runScheduleSweep(db, currentHHMM());
    if (cutoffs > 0 || scheduled > 0) {
      console.log(`automation: ${cutoffs} safety cutoff(s), ${scheduled} schedule update(s)`);
    }
  } catch (error) {
    console.error('automation sweep failed:', error);
  } finally {
    running = false;
  }
}

async function shutdown() {
  clearInterval(timer);
  await app.delete();
  process.exit(0);
}

const timer = setInterval(tick, 2_000);
void tick();

process.on('SIGINT', shutdown);
process.on('SIGTERM', shutdown);
