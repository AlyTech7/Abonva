export const SETUP_STORAGE_KEY = "abonva_setup_v1";

export type SetupChecklist = {
  budgetDone: boolean;
  subsDone: boolean;
  alertsDone: boolean;
  dismissed: boolean;
};

export function loadSetupChecklist(): SetupChecklist {
  try {
    const raw = localStorage.getItem(SETUP_STORAGE_KEY);
    if (raw) return { ...defaultSetupChecklist(), ...JSON.parse(raw) };
  } catch {
    /* ignore */
  }
  return defaultSetupChecklist();
}

export function defaultSetupChecklist(): SetupChecklist {
  return { budgetDone: false, subsDone: false, alertsDone: false, dismissed: false };
}

export function saveSetupChecklist(state: SetupChecklist) {
  localStorage.setItem(SETUP_STORAGE_KEY, JSON.stringify(state));
}