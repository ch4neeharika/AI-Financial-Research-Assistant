import { Link } from "react-router-dom";
import { SAMPLE_DOCUMENT } from "@/preview/sampleDocument";

export function DocumentsPage() {
  return (
    <section className="space-y-6">
      <div>
        <h1 className="text-2xl font-semibold text-white">Financial reports</h1>
        <p className="mt-2 text-sm text-slate-400">
          A sample report is included for preview. Uploading your own PDFs is not implemented yet.
        </p>
      </div>
      <div className="rounded-xl border border-dashed border-slate-700 bg-slate-900/50 p-10 text-center">
        <p className="text-sm text-slate-300">Drop a PDF here or choose a file</p>
        <input type="file" accept="application/pdf" className="mt-4 text-sm text-slate-400" />
      </div>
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
              </td>
              <td className="px-4 py-3">{SAMPLE_DOCUMENT.pageCount}</td>
              <td className="px-4 py-3">{SAMPLE_DOCUMENT.status}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  );
}
