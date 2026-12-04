const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_driver_123";
const BOB_UID = "bob_driver_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function validVehiclePayload(uid, ts = pastDate()) {
  return {
    userId: uid,
    vehicleName: "Civic Touring",
    tankCapacityLiters: 47.0,
    currentFuelLiters: 31.5,
    odometerKm: 42510.0,
    baselineLPer100Km: 6.8,
    defaultFuelPricePerLiter: 1.65,
    currencySymbol: "$",
    unitSystem: "METRIC",
    keepScreenAwake: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validVehiclePayload(ALICE_UID)));
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("fuel_logs").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("destinations").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("trips").get());
});

test("Vehicle profile: owner create, partial update, cross-user denial, and invalid field rejection", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(20000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set(validVehiclePayload(ALICE_UID, created))
  );

  // Partial update on mutable fuel & odometer fields
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      currentFuelLiters: 28.2,
      odometerKm: 42555.0,
      updatedAt: pastDate(1000),
    })
  );

  // Reject currentFuelLiters > tankCapacityLiters
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      currentFuelLiters: 60.0,
      updatedAt: pastDate(1000),
    })
  );

  // Reject ghost field & immutable createdAt mutation
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Reject cross-user read/write & list users
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").get());
  await assertFails(
    bob.collection("users").doc(ALICE_UID).update({
      vehicleName: "Hijacked",
      updatedAt: pastDate(1000),
    })
  );
});

test("Fuel logs: owner create (with/without notes), partial update, list, delete, and bounds checks", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(20000);

  // Empty list succeeds for owner, fails for other user
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("fuel_logs").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("fuel_logs").get());

  // Create without optional notes (null filtered out in Kotlin)
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("fuel_logs").doc("log_1").set({
      userId: ALICE_UID,
      stationName: "Shell Highway 9",
      fuelGrade: "PREMIUM",
      liters: 32.5,
      pricePerLiter: 1.72,
      totalCost: 55.9,
      odometerKm: 42510.0,
      fullTank: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject if @DocumentId 'id' is leaked into payload
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("fuel_logs").doc("log_bad").set({
      id: "log_bad",
      userId: ALICE_UID,
      stationName: "Shell",
      fuelGrade: "REGULAR",
      liters: 10.0,
      pricePerLiter: 1.5,
      totalCost: 15.0,
      odometerKm: 42520.0,
      fullTank: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject negative/zero liters or future timestamp
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("fuel_logs").doc("log_zero").set({
      userId: ALICE_UID,
      stationName: "Shell",
      fuelGrade: "REGULAR",
      liters: 0.0,
      pricePerLiter: 1.5,
      totalCost: 0.0,
      odometerKm: 42520.0,
      fullTank: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("fuel_logs").doc("log_future").set({
      userId: ALICE_UID,
      stationName: "Shell",
      fuelGrade: "REGULAR",
      liters: 10.0,
      pricePerLiter: 1.5,
      totalCost: 15.0,
      odometerKm: 42520.0,
      fullTank: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Partial update
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("fuel_logs").doc("log_1").update({
      notes: "Highway commute fill-up",
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user delete fails, owner delete succeeds
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("fuel_logs").doc("log_1").delete());
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("fuel_logs").doc("log_1").delete());
});

test("Destinations & Trips: owner CRUD and cross-user isolation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(15000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("destinations").doc("dest_home").set({
      userId: ALICE_UID,
      label: "Home",
      addressQuery: "742 Evergreen Terrace",
      category: "HOME",
      pinned: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("destinations").doc("dest_home").update({
      pinned: false,
      updatedAt: pastDate(1000),
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("trips").doc("trip_1").set({
      userId: ALICE_UID,
      title: "Morning Commute",
      distanceKm: 18.4,
      durationSeconds: 1420,
      avgSpeedKmh: 46.6,
      maxSpeedKmh: 82.0,
      estimatedFuelLiters: 1.25,
      estimatedCost: 2.06,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(bob.collection("users").doc(ALICE_UID).collection("destinations").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("trips").get());
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("trips").get());
});
