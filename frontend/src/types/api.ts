export type Role = "USER" | "ADMIN";

export type DocumentStatus = "UPLOADED" | "PROCESSING" | "INDEXED" | "FAILED";

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  userId: string;
  email: string;
  fullName: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  email: string;
  password: string;
  fullName: string;
}

export interface DocumentResponse {
  id: string;
  originalFilename: string;
  contentType: string;
  fileSizeBytes: number;
  pageCount: number | null;
  status: DocumentStatus;
  createdAt: string;
}

export interface DocumentPageResponse {
  id: string;
  documentId: string;
  pageNumber: number;
  extractedText: string | null;
}

export interface CitationResponse {
  id: string;
  documentId: string;
  documentPageId: string;
  pageNumber: number;
  snippet: string | null;
  relevanceScore: number | null;
}

export interface AnswerResponse {
  id: string;
  content: string;
  modelName: string | null;
  createdAt: string;
  citations: CitationResponse[];
}

export interface QueryResponse {
  id: string;
  conversationId: string;
  documentId: string | null;
  question: string;
  createdAt: string;
  answer: AnswerResponse | null;
}

export interface AskQuestionRequest {
  conversationId?: string;
  documentId?: string;
  question: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}
