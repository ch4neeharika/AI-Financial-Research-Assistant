import { NavLink, Outlet } from "react-router-dom";
import { useAuth } from "@/hooks/useAuth";

const links = [
  { to: "/documents", label: "Documents" },
  { to: "/research", label: "Research" },
];

export function AppLayout() {
  const { user, logout } = useAuth();

  return (
    <div className="min-h-screen bg-slate-950">
      <header className="border-b border-slate-800 bg-slate-900/80">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-6 py-4">
          <p className="text-sm font-semibold tracking-wide text-emerald-400">
            AI Financial Research Assistant
          </p>
          <div className="flex items-center gap-6">
            <nav className="flex gap-6 text-sm">
              {links.map((link) => (
                <NavLink
                  key={link.to}
                  to={link.to}
                  className={({ isActive }) =>
                    isActive ? "text-white" : "text-slate-400 hover:text-white"
                  }
                >
                  {link.label}
                </NavLink>
              ))}
            </nav>
            <div className="flex items-center gap-3 text-sm">
              {user ? <span className="text-slate-400">{user.email}</span> : null}
              <button
                type="button"
                onClick={logout}
                className="text-slate-400 hover:text-white"
              >
                Sign out
              </button>
            </div>
          </div>
        </div>
      </header>
      <main className="mx-auto max-w-6xl px-6 py-8">
        <Outlet />
      </main>
    </div>
  );
}
