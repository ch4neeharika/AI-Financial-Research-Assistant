import { useEffect, useMemo, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { documentsApi } from "@/api/documents";
import { ApiError } from "@/api/client";
import { SAMPLE_DOCUMENT } from "@/preview/sampleDocument";
import type { DocumentPageResponse, DocumentResponse } from "@/types/api";

export function DocumentPageViewer() {
  const { documentId, pageNumber } = useParams();
  const parsedPage = Number(pageNumber);
  const page = Number.isInteger(parsedPage) && parsedPage > 0 ? parsedPage : 1;
  const isSample = documentId === SAMPLE_DOCUMENT.id;

  const [document, setDocument] = useState<DocumentResponse | null>(null);
  const [pageContent, setPageContent] = useState<DocumentPageResponse | null>(null);
  const [pdfUrl, setPdfUrl] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const pageCount = isSample ? SAMPLE_DOCUMENT.pageCount : (document?.pageCount ?? 1);
  const clampedPage = Math.min(page, Math.max(pageCount, 1));
  const filename = isSample
    ? SAMPLE_DOCUMENT.filename
    : (document?.originalFilename ?? `Document ${documentId ?? "—"}`);

  useEffect(() => {
    if (!documentId || isSample) {
      return;
    }
    const id = documentId;
    let objectUrl: string | null = null;
    let cancelled = false;

    async function loadDocument() {
      setError(null);
      try {
        const [meta, blob] = await Promise.all([
          documentsApi.get(id),
          documentsApi.fileBlob(id),
        ]);
        if (cancelled) {
          return;
        }
        objectUrl = URL.createObjectURL(blob);
        setDocument(meta);
        setPdfUrl(objectUrl);
      } catch (err) {
        if (!cancelled) {
          setError(err instanceof ApiError ? err.message : "Unable to load this report.");
        }
      }
    }

    void loadDocument();
    return () => {
      cancelled = true;
      if (objectUrl) {
        URL.revokeObjectURL(objectUrl);
      }
    };
  }, [documentId, isSample]);

  useEffect(() => {
    if (!documentId || isSample) {
      return;
    }
    const id = documentId;
    let cancelled = false;
    documentsApi
      .getPage(id, clampedPage)
      .then((extracted) => {
        if (!cancelled) {
          setPageContent(extracted);
        }
      })
      .catch(() => {
        if (!cancelled) {
          setPageContent(null);
        }
      });
    return () => {
      cancelled = true;
    };
  }, [documentId, isSample, clampedPage]);

  const pageLinks = useMemo(
    () => Array.from({ length: pageCount }, (_, index) => index + 1),
    [pageCount],
  );

  const pdfSrc = isSample
    ? `${SAMPLE_DOCUMENT.pdfUrl}#page=${clampedPage}&zoom=page-fit`
    : pdfUrl
      ? `${pdfUrl}#page=${clampedPage}&zoom=page-fit`
      : null;

  return (
    <section className="space-y-4">
      <div className="flex items-end justify-between gap-4">
        <div>
          <h1 className="text-2xl font-semibold text-white">Cited page</h1>
          <p className="mt-1 text-sm text-slate-400">
            {filename} · page {clampedPage}
          </p>
        </div>
        <div className="flex flex-wrap gap-2 text-sm">
          {pageLinks.map((number) => (
            <Link
              key={number}
              to={`/documents/${documentId}/pages/${number}`}
              className="rounded-lg border border-slate-700 px-3 py-1.5 text-slate-300 hover:text-white"
            >
              Page {number}
            </Link>
          ))}
        </div>
      </div>
      {error ? <p className="text-sm text-rose-400">{error}</p> : null}
      {pdfSrc ? (
        <iframe
          title={filename}
          src={pdfSrc}
          className="h-[720px] w-full rounded-xl border border-slate-800 bg-white"
        />
      ) : (
        <div className="min-h-[480px] rounded-xl border border-slate-800 bg-slate-900 p-6 text-sm text-slate-400">
          Loading PDF…
        </div>
      )}
      {pageContent?.extractedText ? (
        <article className="rounded-xl border border-slate-800 bg-slate-900 p-5">
          <h2 className="text-sm font-semibold uppercase tracking-wide text-slate-400">Extracted text</h2>
          <p className="mt-3 whitespace-pre-wrap text-sm leading-6 text-slate-300">{pageContent.extractedText}</p>
        </article>
      ) : null}
    </section>
  );
}
