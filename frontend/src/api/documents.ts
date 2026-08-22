import { apiRequest } from "@/api/client";
import type { DocumentPageResponse, DocumentResponse, PageResponse } from "@/types/api";

export const documentsApi = {
  list() {
    return apiRequest<PageResponse<DocumentResponse>>("/documents");
  },

  upload(file: File) {
    const body = new FormData();
    body.append("file", file);
    return apiRequest<DocumentResponse>("/documents", {
      method: "POST",
      body,
    });
  },

  getPage(documentId: string, pageNumber: number) {
    return apiRequest<DocumentPageResponse>(`/documents/${documentId}/pages/${pageNumber}`);
  },
};
