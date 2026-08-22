import { useParams } from "react-router-dom";

export function DocumentPageViewer() {
  const { documentId, pageNumber } = useParams();

  return (
    <section className="space-y-4">
      <h1 className="text-2xl font-semibold text-white">Cited page</h1>
      <p className="text-sm text-slate-400">
        Document {documentId ?? "—"} · page {pageNumber ?? "—"}
      </p>
      <div className="min-h-[480px] rounded-xl border border-slate-800 bg-slate-900 p-6 text-sm text-slate-400">
        Rendered PDF page content will appear here.
      </div>
    </section>
  );
}
