import {
  emptyEmployerDashboardData,
  mockEmployerDashboardData,
  type EmployerDashboardData,
} from "./mockEmployerDashboard";

export type FetchEmployerDashboardOptions = {
  simulateError?: boolean;
  simulateEmpty?: boolean;
};

/**
 * Placeholder for backend employer dashboard API.
 */
export async function fetchEmployerDashboard(
  options: FetchEmployerDashboardOptions = {},
): Promise<EmployerDashboardData> {
  await delay(700);

  if (options.simulateError) {
    throw new Error("Unable to load dashboard data. Please try again.");
  }

  if (options.simulateEmpty) {
    return structuredClone(emptyEmployerDashboardData);
  }

  return structuredClone(mockEmployerDashboardData);
}

function delay(ms: number) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}
