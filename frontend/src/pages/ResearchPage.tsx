import { FormEvent, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { documentsApi } from "@/api/documents";
import { queriesApi } from "@/api/queries";
import { ApiError } from "@/api/client";
import type { DocumentResponse, QueryResponse } from "@/types/api";

export function ResearchPage() {
  const [documents, setDocuments] = useState<DocumentResponse[]>([]);
  const [documentId, setDocumentId] = useState("");
  const [question, setQuestion] = useState("What was revenue and how fast did it grow?");
  const [result, setResult] = useState<QueryResponse | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    documentsApi
      .list()
      .then((page) => {
        const indexed = page.content.filter((document) => document.status === "INDEXED");
        setDocuments(indexed);
        if (indexed.length === 1) {
          setDocumentId(indexed[0].id);
        }
      })
      .catch((err) => {
        setError(err instanceof ApiError ? err.message : "Unable to load reports.");
      });
  }, []);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      const response = await queriesApi.ask({
        question,
        documentId: documentId || undefined,
      });
      setResult(response);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Unable to answer that question.");
    } finally {
      setSubmitting(false);
    }
  }

  const citations = result?.answer?.citations ?? [];

  return (
    <section className="grid gap-6 lg:grid-cols-[1.2fr_0.8fr]">
      <form className="space-y-4" onSubmit={handleSubmit}>
        <h1 className="text-2xl font-semibold text-white">Ask a question</h1>
        <p className="text-sm text-slate-400">
          Answers come from text extracted from your uploaded PDFs, with links to the cited pages.
        </p>
        <select
          value={documentId}
          onChange={(event) => setDocumentId(event.target.value)}
          className="w-full rounded-xl border border-slate-800 bg-slate-900 px-4 py-3 text-sm text-white outline-none focus:border-emerald-400"
        >
          <option value="">All indexed reports</option>
          {documents.map((document) => (
            <option key={document.id} value={document.id}>
              {document.originalFilename}
            </option>
          ))}
        </select>
        <textarea
          rows={5}
          value={question}
          onChange={(event) => setQuestion(event.target.value)}
          className="w-full rounded-xl border border-slate-800 bg-slate-900 px-4 py-3 text-sm text-white outline-none focus:border-emerald-400"
        />
        <button
          type="submit"
          disabled={submitting || question.trim().length === 0}
          className="rounded-lg bg-emerald-500 px-4 py-2 text-sm font-medium text-slate-950 disabled:opacity-50"
        >
          {submitting ? "Searching…" : "Submit question"}
        </button>
        {error ? <p className="text-sm text-rose-400">{error}</p> : null}
        {documents.length === 0 ? (
          <p className="text-sm text-slate-400">
            No indexed reports yet.{" "}
            <Link to="/documents" className="text-emerald-400 hover:text-emerald-300">
              Upload a PDF
            </Link>{" "}
            first.
          </p>
        ) : null}
        <article className="rounded-xl border border-slate-800 bg-slate-900 p-5">
          <h2 className="text-sm font-semibold uppercase tracking-wide text-slate-400">AI answer</h2>
          <p className="mt-3 whitespace-pre-wrap text-sm leading-6 text-slate-300">
            {result?.answer?.content ?? "Ask a question about an uploaded report to see an answer here."}
          </p>
        </article>
      </form>
      <aside className="rounded-xl border border-slate-800 bg-slate-900 p-5">
        <h2 className="text-sm font-semibold uppercase tracking-wide text-slate-400">Citations</h2>
        {citations.length === 0 ? (
          <p className="mt-3 text-sm text-slate-400">Cited pages will appear here after you ask a question.</p>
        ) : (
          citations.map((citation) => (
            <Link
              key={citation.id}
              to={`/documents/${citation.documentId}/pages/${citation.pageNumber}`}
              className="mt-3 block rounded-lg border border-slate-800 bg-slate-950 p-3 text-sm hover:border-emerald-400"
            >
              <p className="font-medium text-emerald-400">Page {citation.pageNumber}</p>
              <p className="mt-1 text-slate-400">{citation.snippet}</p>
            </Link>
          ))
        )}
      </aside>
    </section>
  );
}
