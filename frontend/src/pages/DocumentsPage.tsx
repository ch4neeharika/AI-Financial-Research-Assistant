import { ChangeEvent, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { documentsApi } from "@/api/documents";
import { ApiError } from "@/api/client";
import { SAMPLE_DOCUMENT } from "@/preview/sampleDocument";
import type { DocumentResponse } from "@/types/api";

export function DocumentsPage() {
  const [documents, setDocuments] = useState<DocumentResponse[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [status, setStatus] = useState<string | null>(null);
  const [uploading, setUploading] = useState(false);

  async function refresh() {
    const page = await documentsApi.list();
    setDocuments(page.content);
  }

  useEffect(() => {
    refresh().catch((err) => {
      setError(err instanceof ApiError ? err.message : "Unable to load reports.");
    });
  }, []);

  async function uploadFile(file: File) {
    setError(null);
    setStatus(null);
    setUploading(true);
    try {
      const uploaded = await documentsApi.upload(file);
      if (uploaded.status === "INDEXED") {
        setStatus(`${uploaded.originalFilename} is ready. Ask a question on Research.`);
      } else if (uploaded.status === "FAILED") {
        setError(`${uploaded.originalFilename} could not be processed.`);
      } else {
        setStatus(`${uploaded.originalFilename} uploaded (${uploaded.status}).`);
      }
      await refresh();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Upload failed. Try a PDF under 25MB.");
    } finally {
      setUploading(false);
    }
  }

  async function handleFileChange(event: ChangeEvent<HTMLInputElement>) {
    const file = event.target.files?.[0];
    event.target.value = "";
    if (file) {
      await uploadFile(file);
    }
  }

  async function uploadSample() {
    const response = await fetch(SAMPLE_DOCUMENT.pdfUrl);
    if (!response.ok) {
      setError("Unable to load the sample PDF.");
      return;
    }
    const blob = await response.blob();
    const file = new File([blob], SAMPLE_DOCUMENT.filename, { type: "application/pdf" });
    await uploadFile(file);
  }

  return (
    <section className="space-y-6">
      <div>
        <h1 className="text-2xl font-semibold text-white">Financial reports</h1>
        <p className="mt-2 text-sm text-slate-400">
          Upload a PDF. The app extracts each page so Research can answer questions with citations.
        </p>
      </div>
      <div className="rounded-xl border border-dashed border-slate-700 bg-slate-900/50 p-10 text-center">
        <p className="text-sm text-slate-300">Drop a PDF here or choose a file</p>
        <input
          type="file"
          accept="application/pdf"
          onChange={handleFileChange}
          disabled={uploading}
          className="mt-4 text-sm text-slate-400"
        />
        <div className="mt-4">
          <button
            type="button"
            onClick={() => void uploadSample()}
            disabled={uploading}
            className="rounded-lg border border-slate-700 px-4 py-2 text-sm text-slate-300 hover:text-white disabled:opacity-50"
          >
            {uploading ? "Uploading…" : "Use sample Acme report"}
          </button>
        </div>
      </div>
      {error ? <p className="text-sm text-rose-400">{error}</p> : null}
      {status ? <p className="text-sm text-emerald-400">{status}</p> : null}
      <div className="overflow-hidden rounded-xl border border-slate-800">
        <table className="w-full text-left text-sm">
          <thead className="bg-slate-900 text-slate-400">
            <tr>
              <th className="px-4 py-3 font-medium">File</th>
              <th className="px-4 py-3 font-medium">Pages</th>
              <th className="px-4 py-3 font-medium">Status</th>
            </tr>
          </thead>
          <tbody className="text-slate-300">
            <tr className="border-t border-slate-800">
              <td className="px-4 py-3">
                <Link
                  to={`/documents/${SAMPLE_DOCUMENT.id}/pages/1`}
                  className="text-emerald-400 hover:text-emerald-300"
                >
                  {SAMPLE_DOCUMENT.filename}
                </Link>
                <span className="ml-2 text-xs text-slate-500">demo preview</span>
              </td>
              <td className="px-4 py-3">{SAMPLE_DOCUMENT.pageCount}</td>
              <td className="px-4 py-3">{SAMPLE_DOCUMENT.status}</td>
            </tr>
            {documents.map((document) => (
              <tr key={document.id} className="border-t border-slate-800">
                <td className="px-4 py-3">
                  <Link
                    to={`/documents/${document.id}/pages/1`}
                    className="text-emerald-400 hover:text-emerald-300"
                  >
                    {document.originalFilename}
                  </Link>
                </td>
                <td className="px-4 py-3">{document.pageCount ?? "—"}</td>
                <td className="px-4 py-3">{document.status}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}
