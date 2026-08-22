export function ResearchPage() {
  return (
    <section className="grid gap-6 lg:grid-cols-[1.2fr_0.8fr]">
      <div className="space-y-4">
        <h1 className="text-2xl font-semibold text-white">Ask a question</h1>
        <textarea
          rows={5}
          placeholder="Ask about an uploaded 10-K, earnings release, or credit memo..."
          className="w-full rounded-xl border border-slate-800 bg-slate-900 px-4 py-3 text-sm text-white outline-none focus:border-emerald-400"
        />
        <button type="button" className="rounded-lg bg-emerald-500 px-4 py-2 text-sm font-medium text-slate-950">
          Submit question
        </button>
        <article className="rounded-xl border border-slate-800 bg-slate-900 p-5">
          <h2 className="text-sm font-semibold uppercase tracking-wide text-slate-400">AI answer</h2>
          <p className="mt-3 text-sm leading-6 text-slate-300">
            Generated answers will appear here once the research pipeline is implemented.
          </p>
        </article>
      </div>
      <aside className="rounded-xl border border-slate-800 bg-slate-900 p-5">
        <h2 className="text-sm font-semibold uppercase tracking-wide text-slate-400">Citations</h2>
        <p className="mt-3 text-sm text-slate-400">
          Source pages will be listed here and will open the document viewer.
        </p>
      </aside>
    </section>
  );
}
