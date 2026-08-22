import { Link, useParams } from "react-router-dom";
import { SAMPLE_DOCUMENT } from "@/preview/sampleDocument";

export function DocumentPageViewer() {
  const { documentId, pageNumber } = useParams();
  const parsedPage = Number(pageNumber);
  const page = Number.isInteger(parsedPage) && parsedPage > 0 ? parsedPage : 1;
  const isSample = documentId === SAMPLE_DOCUMENT.id;
  const clampedPage = Math.min(page, SAMPLE_DOCUMENT.pageCount);

  return (
    <section className="space-y-4">
      <div className="flex items-end justify-between gap-4">
        <div>
          <h1 className="text-2xl font-semibold text-white">Cited page</h1>
          <p className="mt-1 text-sm text-slate-400">
            {isSample ? SAMPLE_DOCUMENT.filename : `Document ${documentId ?? "—"}`} · page {clampedPage}
          </p>
        </div>
        {isSample ? (
          <div className="flex gap-2 text-sm">
            <Link
              to={`/documents/${SAMPLE_DOCUMENT.id}/pages/1`}
              className="rounded-lg border border-slate-700 px-3 py-1.5 text-slate-300 hover:text-white"
            >
              Page 1
            </Link>
            <Link
              to={`/documents/${SAMPLE_DOCUMENT.id}/pages/2`}
              className="rounded-lg border border-slate-700 px-3 py-1.5 text-slate-300 hover:text-white"
            >
              Page 2
            </Link>
          </div>
        ) : null}
      </div>
      {isSample ? (
        <iframe
          title={SAMPLE_DOCUMENT.filename}
          src={`${SAMPLE_DOCUMENT.pdfUrl}#page=${clampedPage}&zoom=page-fit`}
          className="h-[720px] w-full rounded-xl border border-slate-800 bg-white"
        />
      ) : (
        <div className="min-h-[480px] rounded-xl border border-slate-800 bg-slate-900 p-6 text-sm text-slate-400">
          Rendered PDF page content will appear here.
        </div>
      )}
    </section>
  );
}
