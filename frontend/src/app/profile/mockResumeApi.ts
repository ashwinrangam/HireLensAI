import { formatFileSize } from "./resumeValidation";

export type MockUploadResult = {
  id: string;
  fileName: string;
  uploadedAt: string;
  fileSize: string;
};

export type MockUploadOptions = {
  /** Pass a filename containing "fail" to simulate a server error (for retry UI). */
  simulateFailure?: boolean;
  onProgress?: (percent: number) => void;
};

/**
 * Placeholder for backend resume upload API.
 * Replace with real fetch/axios call when backend is ready.
 */
export async function mockUploadResume(file: File, options: MockUploadOptions = {}): Promise<MockUploadResult> {
  const { onProgress, simulateFailure } = options;

  const steps = [10, 25, 45, 60, 75, 90, 100];
  for (const step of steps) {
    await delay(180);
    onProgress?.(step);
  }

  if (simulateFailure || file.name.toLowerCase().includes("fail")) {
    throw new Error("Upload failed. The server could not process your file. Please try again.");
  }

  return {
    id: crypto.randomUUID(),
    fileName: file.name,
    uploadedAt: new Date().toLocaleDateString("en-US", {
      month: "short",
      day: "numeric",
      year: "numeric",
    }),
    fileSize: formatFileSize(file.size),
  };
}

function delay(ms: number) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}
