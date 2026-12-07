import { useEffect, useState } from 'react';
import type { Product } from '../types';
import {
  fetchAnalyticsSummary,
  fetchLabOverview,
  updateProductStock,
  type AnalyticsSummary,
  type LabOverview,
} from '../data/labsEngine';

interface Props {
  catalogue: Product[];
  onStockUpdated: (id: string, stock: number) => void;
}

export default function AnalyticsView({ catalogue, onStockUpdated }: Props) {
  const [overview, setOverview] = useState<LabOverview | null>(null);
  const [analytics, setAnalytics] = useState<AnalyticsSummary | null>(null);
  const [busy, setBusy] = useState(false);
  const [stockDrafts, setStockDrafts] = useState<Record<string, number>>({});
  const [savedMsg, setSavedMsg] = useState('');

  const loadAll = async () => {
    setBusy(true);
    const [ov, an] = await Promise.all([
      fetchLabOverview(catalogue),
      fetchAnalyticsSummary(catalogue.length),
    ]);
    setOverview(ov);
    setAnalytics(an);
    setBusy(false);
  };

  useEffect(() => {
    loadAll();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [catalogue.length]);

  const handleSaveStock = async (p: Product) => {
    const nextStock = Math.max(0, stockDrafts[p.id] ?? p.stock);
    await updateProductStock(p.id, nextStock);
    onStockUpdated(p.id, nextStock);
    setSavedMsg(`Updated ${p.id} stock to ${nextStock}`);
    setTimeout(() => setSavedMsg(''), 2500);
  };

  return (
    <section className="labs-wrap" aria-label="Analytics and M1/M2 Scorecard">
      <div className="labs-banner">
        <div>
          <span className="hero-eyebrow">Analyst &amp; Catalogue Manager Workbench</span>
          <h1>Real-Time Analytics &amp; M1/M2 Verification</h1>
          <p>Inspect event counts, response-time percentiles (p50/p95/p99), verify all 12 session oracles, and update product stock.</p>
        </div>
        <button className="btn btn-primary" type="button" onClick={loadAll} disabled={busy}>
          {busy ? 'Refreshing…' : '↻ Refresh All Checks'}
        </button>
      </div>

      {analytics && (
        <div className="stat-cards" style={{ marginBottom: 20 }}>
          <div><span>Total Products</span><b>{analytics.totalProducts}</b></div>
          <div><span>Searches Logged</span><b>{analytics.totalSearches}</b></div>
          <div><span>Views / Purchases</span><b>{analytics.totalViews} / {analytics.totalPurchases}</b></div>
          <div><span>Unique Visitors (Recent)</span><b>{analytics.uniqueVisitorsRecent}</b></div>
          <div><span>Latency p50 / p95 / p99</span><b>{analytics.p50ResponseMs} / {analytics.p95ResponseMs} / {analytics.p99ResponseMs} ms</b></div>
        </div>
      )}

      {overview && (
        <div className="lab-stage" style={{ marginBottom: 22 }}>
          <div className="lab-stage-head">
            <div>
              <span className="lab-pill">Milestones M1 + M2 · {overview.source === 'api' ? 'Backend API' : 'Local Engine'}</span>
              <h2>Sessions 1–12 Exactness &amp; Invariant Scorecard</h2>
              <p>{overview.passedCount} of {overview.totalSessions} sessions passing reference oracles.</p>
            </div>
            <span className={`oracle-pill ${overview.allPassed ? 'ok' : 'fail'}`}>
              {overview.allPassed ? '✓ ALL 12 PASS' : `${overview.passedCount}/12 PASS`}
            </span>
          </div>
          <table className="lab-table">
            <thead><tr><th>Session</th><th>Capability</th><th>Milestone</th><th>Oracle Check</th></tr></thead>
            <tbody>
              {overview.sessions.map((s) => (
                <tr key={s.id}>
                  <td><b>{s.id}</b></td>
                  <td>{s.title}</td>
                  <td><span className="lab-pill">{s.milestone}</span></td>
                  <td><span className={`oracle-pill ${s.oraclePass ? 'ok' : 'fail'}`}>{s.oraclePass ? '✓ PASS' : '✗ FAIL'}</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <div className="lab-stage">
        <div className="lab-stage-head">
          <div>
            <span className="lab-pill">Catalogue Manager</span>
            <h2>Inventory Stock Control</h2>
            <p>Update product stock directly (syncs with PostgreSQL when backend is online).</p>
          </div>
          {savedMsg && <span className="oracle-pill ok">{savedMsg}</span>}
        </div>
        <table className="lab-table">
          <thead><tr><th>ID</th><th>Product</th><th>Category</th><th>Price</th><th>Stock</th><th>Action</th></tr></thead>
          <tbody>
            {catalogue.slice(0, 12).map((p) => (
              <tr key={p.id}>
                <td><code>{p.id}</code></td>
                <td>{p.title}</td>
                <td>{p.category}</td>
                <td>₹{p.price.toLocaleString('en-IN')}</td>
                <td>
                  <input
                    type="number"
                    min={0}
                    value={stockDrafts[p.id] ?? p.stock}
                    onChange={(e) => setStockDrafts((d) => ({ ...d, [p.id]: Number(e.target.value) }))}
                    style={{ width: 72, padding: '5px 8px', borderRadius: 8, border: '1px solid var(--line)' }}
                  />
                </td>
                <td>
                  <button className="btn btn-outline" type="button" onClick={() => handleSaveStock(p)} style={{ padding: '6px 14px', fontSize: '.82rem' }}>
                    Save
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}
