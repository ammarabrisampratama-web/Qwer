const test = require('node:test');
const fs = require('node:fs');
const path = require('node:path');

const resolvePkg = (name) =>
  require(
    require.resolve(name, {
      paths: [
        __dirname,
        '/usr/local/lib/node_modules',
        '/usr/local/lib/node_modules/@firebase/rules-unit-testing',
      ],
    })
  );

const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = resolvePkg('@firebase/rules-unit-testing');

const {
  doc,
  getDoc,
  setDoc,
  updateDoc,
  deleteDoc,
  collection,
  addDoc,
  query,
  where,
  getDocs,
  serverTimestamp,
} = resolvePkg('firebase/firestore');

const PROJECT_ID = 'qwer-forum-rules-test';
let testEnv;

test.before(async () => {
  const [host, portStr] = (process.env.FIRESTORE_EMULATOR_HOST || '127.0.0.1:8085').split(':');
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      host,
      port: Number(portStr),
      rules: fs.readFileSync(path.join(__dirname, 'firestore.rules'), 'utf8'),
    },
  });
});

test.beforeEach(async () => {
  await testEnv.clearFirestore();
});

test.after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

test('unauthenticated users are denied on users, intel_threads, and replies', async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  await assertFails(getDoc(doc(unauthDb, 'users/user_a')));
  await assertFails(
    setDoc(doc(unauthDb, 'users/user_a'), {
      uid: 'user_a',
      alias: 'anon_node',
      specialty: 'OSINT',
      updatedAt: serverTimestamp(),
    })
  );
  await assertFails(
    getDocs(query(collection(unauthDb, 'intel_threads'), where('visibility', '==', 'public')))
  );
  await assertFails(
    addDoc(collection(unauthDb, 'intel_threads'), {
      authorUid: 'user_a',
      authorAlias: 'anon_node',
      category: 'OSINT',
      severity: 'INFO',
      title: 'Test unauthenticated thread',
      body: 'Should never be accepted by Firestore rules.',
      visibility: 'public',
      createdAt: serverTimestamp(),
    })
  );
});

test('user alias profile enforces strict ownership and field bounds', async () => {
  const userADb = testEnv.authenticatedContext('user_a').firestore();
  const userBDb = testEnv.authenticatedContext('user_b').firestore();

  await assertSucceeds(
    setDoc(doc(userADb, 'users/user_a'), {
      uid: 'user_a',
      alias: 'shadow_audit',
      specialty: 'OSINT & AppSec',
      updatedAt: serverTimestamp(),
    })
  );

  await assertSucceeds(getDoc(doc(userADb, 'users/user_a')));
  await assertFails(getDoc(doc(userBDb, 'users/user_a')));
  await assertFails(getDocs(collection(userADb, 'users')));

  // Extra unallowed field (e.g. email PII) must fail
  await assertFails(
    setDoc(doc(userADb, 'users/user_a'), {
      uid: 'user_a',
      alias: 'shadow_audit',
      specialty: 'OSINT',
      email: 'leak@example.com',
      updatedAt: serverTimestamp(),
    })
  );

  // Alias too short (< 2) must fail
  await assertFails(
    setDoc(doc(userADb, 'users/user_a'), {
      uid: 'user_a',
      alias: 'x',
      specialty: 'OSINT',
      updatedAt: serverTimestamp(),
    })
  );
});

test('intel_threads allow valid create, owner update/delete, public list query, and reject cross-user tampering', async () => {
  const userADb = testEnv.authenticatedContext('user_a').firestore();
  const userBDb = testEnv.authenticatedContext('user_b').firestore();

  const threadRef = doc(userADb, 'intel_threads/thread_001');
  await assertSucceeds(
    setDoc(threadRef, {
      authorUid: 'user_a',
      authorAlias: 'shadow_audit',
      category: 'CVE_WATCH',
      severity: 'HIGH',
      title: 'Nginx HTTP/2 Rapid Reset Mitigations',
      body: 'Summary of defensive rate-limiting directives and connection caps for edge proxies.',
      targetIndicator: 'CVE-2023-44487',
      visibility: 'public',
      createdAt: serverTimestamp(),
    })
  );

  // Query parity: where('visibility', '==', 'public') succeeds for signed-in users
  const publicQuery = query(
    collection(userBDb, 'intel_threads'),
    where('visibility', '==', 'public')
  );
  await assertSucceeds(getDocs(publicQuery));

  // Unscoped blanket list without visibility filter must fail
  await assertFails(getDocs(collection(userBDb, 'intel_threads')));

  // Cross-user update & delete must fail
  await assertFails(
    updateDoc(doc(userBDb, 'intel_threads/thread_001'), {
      title: 'Tampered Title',
    })
  );
  await assertFails(deleteDoc(doc(userBDb, 'intel_threads/thread_001')));

  // Spoofed authorUid must fail
  await assertFails(
    setDoc(doc(userBDb, 'intel_threads/thread_spoof'), {
      authorUid: 'user_a',
      authorAlias: 'spoofer',
      category: 'OSINT',
      severity: 'INFO',
      title: 'Spoofed Author Thread',
      body: 'Attempting to impersonate user_a on creation.',
      visibility: 'public',
      createdAt: serverTimestamp(),
    })
  );

  // Invalid category must fail
  await assertFails(
    setDoc(doc(userADb, 'intel_threads/thread_bad_cat'), {
      authorUid: 'user_a',
      authorAlias: 'shadow_audit',
      category: 'MALWARE_DROP',
      severity: 'HIGH',
      title: 'Invalid Category Test',
      body: 'Should be rejected by category allowlist.',
      visibility: 'public',
      createdAt: serverTimestamp(),
    })
  );

  // Owner can delete their own thread
  await assertSucceeds(deleteDoc(threadRef));
});

test('replies subcollection enforces parent thread existence, query parity, and ownership', async () => {
  const userADb = testEnv.authenticatedContext('user_a').firestore();
  const userBDb = testEnv.authenticatedContext('user_b').firestore();

  // Reply to nonexistent thread must fail
  await assertFails(
    setDoc(doc(userBDb, 'intel_threads/missing_thread/replies/reply_001'), {
      threadId: 'missing_thread',
      authorUid: 'user_b',
      authorAlias: 'blue_sentinel',
      body: 'Orphan reply',
      visibility: 'public',
      createdAt: serverTimestamp(),
    })
  );

  // Create parent thread as user A
  await assertSucceeds(
    setDoc(doc(userADb, 'intel_threads/thread_osint_1'), {
      authorUid: 'user_a',
      authorAlias: 'shadow_audit',
      category: 'OSINT',
      severity: 'INFO',
      title: 'CT Log Subdomain Monitoring Checklist',
      body: 'Verify crt.sh certificate transparency logs to detect forgotten staging subdomains.',
      visibility: 'public',
      createdAt: serverTimestamp(),
    })
  );

  // User B posts a valid reply
  const replyRefB = doc(userBDb, 'intel_threads/thread_osint_1/replies/reply_001');
  await assertSucceeds(
    setDoc(replyRefB, {
      threadId: 'thread_osint_1',
      authorUid: 'user_b',
      authorAlias: 'blue_sentinel',
      body: 'Confirmed: automated CAA + CT monitoring caught two stale dev CNAMEs in our audit.',
      visibility: 'public',
      createdAt: serverTimestamp(),
    })
  );

  // Signed-in user A can list public replies on thread
  await assertSucceeds(
    getDocs(
      query(
        collection(userADb, 'intel_threads/thread_osint_1/replies'),
        where('visibility', '==', 'public')
      )
    )
  );

  // User A cannot delete User B's reply
  await assertFails(deleteDoc(doc(userADb, 'intel_threads/thread_osint_1/replies/reply_001')));

  // User B can delete their own reply
  await assertSucceeds(deleteDoc(replyRefB));
});
