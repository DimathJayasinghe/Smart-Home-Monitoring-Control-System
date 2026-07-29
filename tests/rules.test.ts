// tests/rules.test.ts
import {
  initializeTestEnvironment,
  RulesTestEnvironment,
  assertSucceeds,
} from '@firebase/rules-unit-testing';
import * as fs from 'fs';

let testEnv: RulesTestEnvironment;

beforeAll(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: 'smart-home-mad-project',
    firestore: {
      rules: fs.readFileSync('firestore.rules', 'utf8'),
      host: 'localhost',
      port: 8080,
    },
  });
});

afterAll(async () => {
  await testEnv.cleanup();
});

afterEach(async () => {
  await testEnv.clearFirestore();
});

// No auth in this project (single-household demo, no login/signup) — rules
// just need to allow the app and simulator through without a token.
describe('firestore.rules', () => {
  it('allows reads to an unauthenticated client', async () => {
    const unauthedDb = testEnv.unauthenticatedContext().firestore();
    await assertSucceeds(
      unauthedDb.doc('households/demo-household/floors/floor-1').get()
    );
  });

  it('allows writes to an unauthenticated client', async () => {
    const unauthedDb = testEnv.unauthenticatedContext().firestore();
    await assertSucceeds(
      unauthedDb.doc('households/demo-household/floors/floor-1').set({ name: 'Ground Floor' })
    );
  });

  it('allows an unauthenticated client to read the household document itself', async () => {
    const unauthedDb = testEnv.unauthenticatedContext().firestore();
    await assertSucceeds(
      unauthedDb.doc('households/demo-household').get()
    );
  });
});
