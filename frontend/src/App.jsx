import { useEffect, useState } from "react";

const inr = (n) => "₹" + Number(n || 0).toLocaleString("en-IN", { maximumFractionDigits: 0 });
const COLORS = ["blue", "red", "lime", "lavender", "yellow"];
const CATEGORIES = ["Food", "Groceries", "Transport", "Shopping", "Bills", "Entertainment", "Health", "Salary", "Uncategorised"];

export default function App() {
  const [auth, setAuth] = useState(sessionStorage.getItem("auth"));
  const [month, setMonth] = useState(new Date().toISOString().slice(0, 7));
  const [summary, setSummary] = useState(null);
  const [txs, setTxs] = useState([]);
  const [error, setError] = useState("");

  const api = async (path, opts = {}) => {
    const r = await fetch(path, { ...opts, headers: { Authorization: "Basic " + auth, "Content-Type": "application/json" } });
    if (r.status === 401) { sessionStorage.removeItem("auth"); setAuth(null); throw new Error("Invalid credentials"); }
    return r.json();
  };

  const load = () =>
    Promise.all([api(`/api/summary?month=${month}`), api(`/api/transactions?month=${month}`)])
      .then(([s, t]) => { setSummary(s); setTxs(t); setError(""); })
      .catch((e) => setError(e.message));

  useEffect(() => { if (auth) load(); }, [auth, month]);

  const recategorise = async (id, category) => {
    await api(`/api/transactions/${id}/category`, { method: "PATCH", body: JSON.stringify({ category }) });
    load();
  };

  if (!auth) return <Login onLogin={(u, p) => { const a = btoa(`${u}:${p}`); sessionStorage.setItem("auth", a); setAuth(a); }} error={error} />;

  return (
    <main className="page">
      <header className="top">
        <div className="brand"><span className="logo"><i /><i /><i /><i /></span> Expense Tracker</div>
        <div className="actions">
          <input type="month" value={month} onChange={(e) => setMonth(e.target.value)} />
          <button className="pill" onClick={() => { sessionStorage.removeItem("auth"); setAuth(null); }}>Sign out</button>
        </div>
      </header>

      <h1>Where did my money go<span className="accent">?</span></h1>
      <p className="sub">Built automatically from your bank alerts. 100% private, hosted by you.</p>
      {error && <p className="err">{error}</p>}

      {summary && (
        <section className="bento">
          <Tile color="blue" label="SPENT" value={inr(summary.spent)} />
          <Tile color="lime" label="INCOME" value={inr(summary.income)} />
          <Tile color="red" label="NET" value={inr(summary.net)} />
          <Tile color="lavender" label="TRANSACTIONS" value={summary.count} />
          <div className="tile yellow wide">
            <span className="label">BY CATEGORY</span>
            <Bars data={summary.byCategory} />
          </div>
          <div className="tile white wide">
            <span className="label">BY BANK</span>
            <Bars data={summary.byBank} />
          </div>
        </section>
      )}

      <section className="card">
        <h2>Transactions</h2>
        <table>
          <thead><tr><th>Date</th><th>Bank</th><th>Merchant</th><th>Category</th><th className="r">Amount</th></tr></thead>
          <tbody>
            {txs.map((t) => (
              <tr key={t.id}>
                <td>{new Date(t.occurredAt).toLocaleDateString("en-IN", { day: "2-digit", month: "short" })}</td>
                <td><span className="chip">{t.bank} {t.accountLast4 && "•" + t.accountLast4}</span></td>
                <td>{t.merchant || "—"}</td>
                <td>
                  <select value={t.category} onChange={(e) => recategorise(t.id, e.target.value)}>
                    {CATEGORIES.map((c) => <option key={c}>{c}</option>)}
                  </select>
                </td>
                <td className={"r " + (t.type === "CREDIT" ? "cr" : "dr")}>{t.type === "CREDIT" ? "+" : "-"}{inr(t.amount)}</td>
              </tr>
            ))}
            {!txs.length && <tr><td colSpan="5" className="empty">No transactions yet for this month.</td></tr>}
          </tbody>
        </table>
      </section>
    </main>
  );
}

function Tile({ color, label, value }) {
  return <div className={`tile ${color}`}><span className="label">{label}</span><strong>{value}</strong></div>;
}

function Bars({ data }) {
  const entries = Object.entries(data || {});
  const max = Math.max(1, ...entries.map(([, v]) => Number(v)));
  if (!entries.length) return <p className="empty">No data</p>;
  return (
    <ul className="bars">
      {entries.map(([k, v], i) => (
        <li key={k}>
          <span>{k}</span>
          <div className="track"><div className={"fill " + COLORS[i % COLORS.length]} style={{ width: `${(Number(v) / max) * 100}%` }} /></div>
          <b>{inr(v)}</b>
        </li>
      ))}
    </ul>
  );
}

function Login({ onLogin, error }) {
  const [u, setU] = useState("admin");
  const [p, setP] = useState("");
  return (
    <main className="page login">
      <div className="brand"><span className="logo"><i /><i /><i /><i /></span> Expense Tracker</div>
      <h1>Your money,<br /><span className="accent">your server.</span></h1>
      <p className="sub">Sign in to view your automatically tracked expenses.</p>
      <form className="card" onSubmit={(e) => { e.preventDefault(); onLogin(u, p); }}>
        <input value={u} onChange={(e) => setU(e.target.value)} placeholder="Username" />
        <input type="password" value={p} onChange={(e) => setP(e.target.value)} placeholder="Password" />
        {error && <p className="err">{error}</p>}
        <button className="pill dark" type="submit">Sign in →</button>
      </form>
    </main>
  );
}
