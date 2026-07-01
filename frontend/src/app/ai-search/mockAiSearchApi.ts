import { getJobDetailById } from "../jobs/mockJobDetails";
import { mockJobListings } from "../jobs/mockJobs";

export type RecommendedJob = {
  id: string;
  title: string;
  company: string;
  location: string;
  matchPercentage: number;
};

export type ChatMessage = {
  id: string;
  role: "user" | "assistant";
  content: string;
  jobs?: RecommendedJob[];
  isError?: boolean;
};

export const SUGGESTED_PROMPTS = [
  "Find remote Java architect jobs",
  "Show jobs matching my resume",
  "Find senior cloud roles near me",
  "What jobs fit my skills?",
] as const;

export type AiSearchResponse = {
  content: string;
  jobs: RecommendedJob[];
};

function toRecommended(jobId: string): RecommendedJob | undefined {
  const listing = mockJobListings.find((j) => j.id === jobId);
  const detail = getJobDetailById(jobId);
  if (!listing) return undefined;
  return {
    id: listing.id,
    title: listing.title,
    company: listing.company,
    location: listing.location,
    matchPercentage: detail?.aiMatch.percentage ?? 75,
  };
}

function pickJobs(ids: string[]): RecommendedJob[] {
  return ids.map(toRecommended).filter((j): j is RecommendedJob => j !== undefined);
}

function buildResponse(message: string): AiSearchResponse {
  const lower = message.toLowerCase();

  if (lower.includes("java") && lower.includes("architect")) {
    const jobs = pickJobs(["job-7", "job-3"]);
    return {
      content:
        "I found remote-friendly architect roles with Java in the stack. These match your seniority and cloud infrastructure interests.",
      jobs,
    };
  }

  if (lower.includes("resume") || lower.includes("matching my")) {
    const jobs = pickJobs(["job-1", "job-2", "job-9"]);
    return {
      content:
        "Based on your profile and resume, these roles align strongly with your skills, experience level, and location preferences.",
      jobs,
    };
  }

  if (lower.includes("cloud") || lower.includes("senior cloud")) {
    const jobs = pickJobs(["job-3", "job-5", "job-7"]);
    return {
      content:
        "Here are senior cloud and infrastructure roles near you or fully remote. Match scores reflect skills, seniority, and location fit.",
      jobs,
    };
  }

  if (lower.includes("skills") || lower.includes("fit my")) {
    const jobs = pickJobs(["job-1", "job-6", "job-2"]);
    return {
      content:
        "These openings overlap with your strongest skills. I ranked them by how well your background maps to each role's requirements.",
      jobs,
    };
  }

  if (lower.includes("remote")) {
    const jobs = pickJobs(
      mockJobListings.filter((j) => j.remoteStatus === "remote").slice(0, 3).map((j) => j.id),
    );
    return {
      content: "Here are remote roles that match your search. You can apply or save any that stand out.",
      jobs,
    };
  }

  const jobs = pickJobs(["job-1", "job-2", "job-9"]);
  return {
    content:
      "I pulled a few personalised recommendations based on your message. Tell me more about location, seniority, or stack to refine results.",
    jobs,
  };
}

export type AiSearchOptions = {
  simulateError?: boolean;
};

/**
 * Placeholder for backend AI job search chat API.
 */
export async function sendAiSearchMessage(message: string, options: AiSearchOptions = {}): Promise<AiSearchResponse> {
  await delay(1200);

  if (options.simulateError || message.toLowerCase().includes("simulate error")) {
    throw new Error("The AI assistant couldn't generate a response. Please try again.");
  }

  return buildResponse(message);
}

function delay(ms: number) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}
