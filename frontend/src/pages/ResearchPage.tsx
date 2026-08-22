import { Link } from "react-router-dom";
import { SAMPLE_DOCUMENT } from "@/preview/sampleDocument";

export function ResearchPage() {
  return (
    <section className="grid gap-6 lg:grid-cols-[1.2fr_0.8fr]">
      <div className="space-y-4">
        <h1 className="text-2xl font-semibold text-white">Ask a question</h1>
        <textarea
          rows={5}
          defaultValue="What was Acme's FY2024 revenue and how fast did it grow?"
          className="w-full rounded-xl border border-slate-800 bg-slate-900 px-4 py-3 text-sm text-white outline-none focus:border-emerald-400"
        />
        <button type="button" className="rounded-lg bg-emerald-500 px-4 py-2 text-sm font-medium text-slate-950">
          Submit question
        </button>
        <article className="rounded-xl border border-slate-800 bg-slate-900 p-5">
          <h2 className="text-sm font-semibold uppercase tracking-wide text-slate-400">AI answer</h2>
          <p className="mt-3 text-sm leading-6 text-slate-300">
            Acme reported FY2024 revenue of $428.6 million, up 11% year over year. Hardware sensors were 63% of
            sales. This preview uses the bundled sample PDF; live question answering is not implemented yet.
          </p>
        </article>
      </div>
      <aside className="rounded-xl border border-slate-800 bg-slate-900 p-5">
        <h2 className="text-sm font-semibold uppercase tracking-wide text-slate-400">Citations</h2>
        <Link
          to={`/documents/${SAMPLE_DOCUMENT.id}/pages/1`}
          className="mt-3 block rounded-lg border border-slate-800 bg-slate-950 p-3 text-sm hover:border-emerald-400"
        >
          <p className="font-medium text-emerald-400">{SAMPLE_DOCUMENT.filename}</p>
          <p className="mt-1 text-slate-400">Page 1 · Revenue $428.6 million (+11% YoY)</p>
        </Link>
      </aside>
    </section>
  );
}
