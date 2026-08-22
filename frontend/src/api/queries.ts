import { apiRequest } from "@/api/client";
import type { AskQuestionRequest, QueryResponse } from "@/types/api";

export const queriesApi = {
  ask(payload: AskQuestionRequest) {
    return apiRequest<QueryResponse>("/queries", {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  get(queryId: string) {
    return apiRequest<QueryResponse>(`/queries/${queryId}`);
  },
};
