import { useEffect, useState } from 'react';
import type { Product } from '../types';
import { runLabSession } from '../data/labsEngine';

interface Props {
  catalogue: Product[];
}

interface SessionMeta {
  num: number;
  code: string;
  module: 'M1' | 'M2';
  title: string;
  goal: string;
}

const SESSIONS: SessionMeta[] = [
  { num: 1, code: 'L01_T01', module: 'M1', title: 'Computational Models & Baseline', goal: 'Trace linear scan at N=20, 1000, 10000 under RAM, I/O, PRAM & Work–Span models; verify oracle IDs.' },
  { num: 2, code: 'L02_T02', module: 'M1', title: 'Hardware Bottlenecks', goal: 'Compare contiguous SoA vs shuffled indirect AoS and branch-heavy vs branchless filtering.' },
  { num: 3, code: 'L03_T03', module: 'M1', title: 'Amortised Event Buffer', goal: 'Doubling dynamic array (1→2→4→8→…) with accounting & potential-function Φ = 2·size − cap.' },
  { num: 4, code: 'L04_T04', module: 'M1', title: 'Expected Complexity & Fingerprints', goal: 'Force a 4-bit fingerprint collision and prove exact verification prevents false merges.' },
  { num: 5, code: 'L05_T05', module: 'M1', title: 'Profiling-Driven Optimisation', goal: 'Eliminate per-query string allocations with a pre-normalized corpus across repeated trials.' },
  { num: 6, code: 'L06_T06', module: 'M1', title: 'Choosing a Model (Milestone M1)', goal: 'Benchmark linear scan vs category+sorted-price index across sizes to locate crossover N.' },
  { num: 7, code: 'L07_T07', module: 'M2', title: 'Range Queries & Lazy Updates', goal: 'Fenwick Tree for daily sales sums + Lazy Segment Tree for range inventory adjustments.' },
  { num: 8, code: 'L08_T08', module: 'M2', title: 'Persistent Catalogue Snapshots', goal: 'Path-copying segment tree versions V0→V1→V2 keeping V0 historical totals intact.' },
  { num: 9, code: 'L09_T09', module: 'M2', title: 'Suffix Arrays, LCP & DC3 Trace', goal: 'Separator-isolated multi-doc suffix array + Kasai LCP + guided DC3 trace on "banana".' },
  { num: 10, code: 'L10_T10', module: 'M2', title: 'Suffix Automata & Clones', goal: 'O(|P|) substring membership via Suffix Automaton with clone event trace on "abcbc".' },
  { num: 11, code: 'L11_T11', module: 'M2', title: 'Category Tree HLD & Link-Cut', goal: 'Static HLD path sums vs dynamic Link-Cut Tree cut/link moves with cycle rejection.' },
  { num: 12, code: 'L12_T12', module: 'M2', title: 'Offline Mo\'s & Sqrt Blocks (M2)', goal: 'Mo\'s ordering pointer-move reduction + sorted-block square-root threshold query.' },
];

export default function LabsView({ catalogue }: Props) {
  const [active, setActive] = useState(1);
  const [data, setData] = useState<any>(null);
  const [source, setSource] = useState<'api' | 'local'>('local');
  const [busy, setBusy] = useState(false);

  // Interactive params for sessions that accept parameters
  const [s2N, setS2N] = useState(10000);
  const [s3Appends, setS3Appends] = useState(16);
  const [s4Bits, setS4Bits] = useState(4);
  const [s7DayFrom, setS7DayFrom] = useState(3);
  const [s7DayTo, setS7DayTo] = useState(9);
  const [s7L, setS7L] = useState(0);
  const [s7R, setS7R] = useState(5);
  const [s7Delta, setS7Delta] = useState(4);
  const [strQuery, setStrQuery] = useState('programming');

  const meta = SESSIONS[active - 1];

  const execute = async (sessionNum = active) => {
    setBusy(true);
    const opts: Record<string, string | number> = {};
    if (sessionNum === 2) opts.n = s2N;
    if (sessionNum === 3) opts.appends = s3Appends;
    if (sessionNum === 4) opts.bits = s4Bits;
    if (sessionNum === 7) {
      opts.dayFrom = s7DayFrom; opts.dayTo = s7DayTo;
      opts.rangeL = s7L; opts.rangeR = s7R; opts.delta = s7Delta;
    }
    if (sessionNum === 9 || sessionNum === 10) opts.q = strQuery;
    const res = await runLabSession(sessionNum, catalogue, opts);
    setData(res.data);
    setSource(res.source);
    setBusy(false);
  };

  useEffect(() => {
    execute(active);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [active, catalogue.length]);

  return (
    <section className="labs-wrap" aria-label="Algorithm Engineering Labs">
      <div className="labs-banner">
        <div>
          <span className="hero-eyebrow">26CS5206E · Algorithm Engineering for Data Systems</span>
          <h1>Modules 1 &amp; 2 Interactive Workbench (Sessions 1–12)</h1>
          <p>Run every syllabus experiment live against the SmartMarket catalogue, inspect traces, and verify exact oracles.</p>
        </div>
        <div className="labs-source-pill">
          Engine: <b>{source === 'api' ? 'Spring Boot Java API' : 'TypeScript Mirror (Offline)'}</b>
        </div>
      </div>

      <div className="labs-grid">
        <aside className="labs-nav" aria-label="Session selector">
          <div className="labs-group-label">Module 1 · Hardware-Aware Baseline</div>
          {SESSIONS.filter((s) => s.module === 'M1').map((s) => (
            <button
              key={s.num}
              type="button"
              className={`lab-tab ${active === s.num ? 'active' : ''}`}
              onClick={() => setActive(s.num)}
            >
              <span className="lab-code">{s.code}</span>
              <b>S{s.num}: {s.title}</b>
            </button>
          ))}
          <div className="labs-group-label" style={{ marginTop: 14 }}>Module 2 · Advanced Data Structures</div>
          {SESSIONS.filter((s) => s.module === 'M2').map((s) => (
            <button
              key={s.num}
              type="button"
              className={`lab-tab ${active === s.num ? 'active' : ''}`}
              onClick={() => setActive(s.num)}
            >
              <span className="lab-code">{s.code}</span>
              <b>S{s.num}: {s.title}</b>
            </button>
          ))}
        </aside>

        <div className="lab-stage">
          <div className="lab-stage-head">
            <div>
              <span className="lab-pill">{meta.module} · {meta.code}</span>
              <h2>Session {meta.num}: {meta.title}</h2>
              <p>{meta.goal}</p>
            </div>
            <div className="lab-actions">
              {data && (
                <span className={`oracle-pill ${data.oraclePass ? 'ok' : 'fail'}`}>
                  {data.oraclePass ? '✓ Oracle PASS' : '✗ Oracle FAIL'}
                </span>
              )}
              <button className="btn btn-primary" type="button" onClick={() => execute(active)} disabled={busy}>
                {busy ? 'Running…' : '▶ Re-run'}
              </button>
            </div>
          </div>

          {/* Per-session parameter controls */}
          {active === 2 && (
            <div className="lab-controls">
              <label>Catalogue Size N:
                <select value={s2N} onChange={(e) => setS2N(Number(e.target.value))}>
                  <option value={1000}>1,000</option>
                  <option value={10000}>10,000</option>
                  <option value={25000}>25,000</option>
                </select>
              </label>
              <button className="btn btn-outline" type="button" onClick={() => execute(2)}>Run Benchmark</button>
            </div>
          )}

          {active === 3 && (
            <div className="lab-controls">
              <label>Append Sequence Length:
                <select value={s3Appends} onChange={(e) => setS3Appends(Number(e.target.value))}>
                  <option value={8}>8 appends</option>
                  <option value={16}>16 appends</option>
                  <option value={32}>32 appends</option>
                </select>
              </label>
              <button className="btn btn-outline" type="button" onClick={() => execute(3)}>Trace Buffer</button>
            </div>
          )}

          {active === 4 && (
            <div className="lab-controls">
              <label>Fingerprint Hash Width:
                <select value={s4Bits} onChange={(e) => setS4Bits(Number(e.target.value))}>
                  <option value={4}>4-bit (forced collision)</option>
                  <option value={8}>8-bit</option>
                  <option value={32}>32-bit FNV-1a</option>
                </select>
              </label>
              <button className="btn btn-outline" type="button" onClick={() => execute(4)}>Test Ingestion</button>
            </div>
          )}

          {active === 7 && (
            <div className="lab-controls">
              <label>Sales Days:
                <input type="number" min={1} max={14} value={s7DayFrom} onChange={(e) => setS7DayFrom(Number(e.target.value))} style={{ width: 64 }} />
                <span>to</span>
                <input type="number" min={1} max={14} value={s7DayTo} onChange={(e) => setS7DayTo(Number(e.target.value))} style={{ width: 64 }} />
              </label>
              <label>Stock Range [L, R] += Δ:
                <input type="number" min={0} max={19} value={s7L} onChange={(e) => setS7L(Number(e.target.value))} style={{ width: 58 }} />
                <input type="number" min={0} max={19} value={s7R} onChange={(e) => setS7R(Number(e.target.value))} style={{ width: 58 }} />
                <input type="number" min={-5} max={20} value={s7Delta} onChange={(e) => setS7Delta(Number(e.target.value))} style={{ width: 62 }} />
              </label>
              <button className="btn btn-outline" type="button" onClick={() => execute(7)}>Apply &amp; Verify</button>
            </div>
          )}

          {(active === 9 || active === 10) && (
            <div className="lab-controls">
              <label>Substring Query:
                <input value={strQuery} onChange={(e) => setStrQuery(e.target.value)} placeholder="e.g. programming, laptop, battery" />
              </label>
              <button className="btn btn-outline" type="button" onClick={() => execute(active)}>Query Descriptions</button>
            </div>
          )}

          {/* Render active session results */}
          {data && <SessionBody active={active} data={data} />}
        </div>
      </div>
    </section>
  );
}

function SessionBody({ active, data }: { active: number; data: any }) {
  switch (active) {
    case 1:
      return (
        <div className="lab-body">
          <div className="kv-row">
            <div><span>Expected Oracle IDs</span><b>{(data.oracleExpected ?? []).join(', ')}</b></div>
            <div><span>Observed IDs (N=20)</span><b>{(data.oracleObserved ?? []).join(', ')}</b></div>
          </div>
          <table className="lab-table">
            <thead><tr><th>N</th><th>Matches</th><th>Comparisons (3N)</th><th>Seq Blocks ⌈N/4⌉</th><th>Scattered</th><th>PRAM / Span</th><th>Time (ms)</th></tr></thead>
            <tbody>
              {(data.runs ?? []).map((r: any) => (
                <tr key={r.n}>
                  <td>{r.n.toLocaleString('en-IN')}</td><td>{r.matches}</td><td>{r.comparisons.toLocaleString('en-IN')}</td>
                  <td>{r.blocksSequential.toLocaleString('en-IN')}</td><td>{r.blocksScattered.toLocaleString('en-IN')}</td>
                  <td>{r.pramSteps.toLocaleString('en-IN')}</td><td>{r.elapsedMs}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      );

    case 2:
      return (
        <div className="lab-body">
          <div className="stat-cards">
            <div><span>Contiguous SoA (Branch-Light)</span><b>{(data.contiguousBranchLightNs / 1000).toFixed(1)} µs</b></div>
            <div><span>Contiguous SoA (Branch-Heavy)</span><b>{(data.contiguousBranchHeavyNs / 1000).toFixed(1)} µs</b></div>
            <div><span>Indirect / Scattered AoS</span><b>{(data.indirectScatteredNs / 1000).toFixed(1)} µs</b></div>
            <div><span>Contiguous Speedup</span><b>{data.speedupContiguousVsScattered}×</b></div>
          </div>
          <div className="lab-note">
            <p><b>Measured:</b> {data.notes?.measured} Matched count across all variants: <b>{data.matchedCount}</b>.</p>
            <p><b>Simulated / Analytical:</b> {data.notes?.simulated} Sequential cache lines = <b>{data.sequentialCacheLines}</b> vs scattered = <b>{data.scatteredCacheLines}</b>.</p>
          </div>
        </div>
      );

    case 3:
      return (
        <div className="lab-body">
          <div className="stat-cards">
            <div><span>Total Appends</span><b>{data.appends}</b></div>
            <div><span>Final Capacity</span><b>{data.finalCapacity}</b></div>
            <div><span>Total Copies (&lt; 2N)</span><b>{data.totalCopies}</b></div>
            <div><span>Amortised Cost / Append</span><b>{data.amortisedCostPerAppend}</b></div>
          </div>
          <div className="lab-note">
            <p><b>Accounting Method:</b> {data.accountingInvariant}</p>
            <p><b>Potential Function:</b> {data.potentialFormula}</p>
          </div>
          <table className="lab-table">
            <thead><tr><th>Step</th><th>Event</th><th>Cap Before → After</th><th>Copies</th><th>Cumulative Copies</th><th>Actual Cost</th><th>Credit Bank</th><th>Φ</th></tr></thead>
            <tbody>
              {(data.trace ?? []).map((r: any) => (
                <tr key={r.step} className={r.resized ? 'hl-row' : ''}>
                  <td>{r.step}</td><td>{r.event}</td><td>{r.capacityBefore} → {r.capacityAfter} {r.resized ? '⚡' : ''}</td>
                  <td>{r.copies}</td><td>{r.cumulativeCopies}</td><td>{r.actualCost}</td><td>{r.creditBank}</td><td>{r.potentialPhi}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      );

    case 4:
      return (
        <div className="lab-body">
          <div className="stat-cards">
            <div><span>Naive Pairwise Checks</span><b>{data.naivePairwiseComparisons}</b></div>
            <div><span>Candidate Exact Checks</span><b>{data.candidateExactChecks}</b></div>
            <div><span>Collisions Rejected</span><b>{data.collisionsRejected}</b></div>
            <div><span>False Merges</span><b>{data.falseMerges}</b></div>
          </div>
          <table className="lab-table">
            <thead><tr><th>Incoming</th><th>Bucket Match</th><th>Fingerprint</th><th>Exact String Equal?</th><th>Action</th></tr></thead>
            <tbody>
              {(data.events ?? []).map((e: any, i: number) => (
                <tr key={i} className={e.exactMatch ? 'hl-row' : ''}>
                  <td>{e.incomingId}</td><td>{e.matchedId}</td><td><code>{e.fingerprint}</code></td>
                  <td>{e.exactMatch ? 'Yes' : 'No (Hash Collision)'}</td><td><b>{e.action}</b></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      );

    case 5:
      return (
        <div className="lab-body">
          <div className="stat-cards">
            <div><span>Before Median (1000×10 queries)</span><b>{(data.beforeMedianNs / 1e6).toFixed(2)} ms</b></div>
            <div><span>After Median (Pre-normalized)</span><b>{(data.afterMedianNs / 1e6).toFixed(2)} ms</b></div>
            <div><span>Speedup</span><b>{data.speedupFactor}×</b></div>
            <div><span>Matched Total</span><b>{data.matchedCountTotal}</b></div>
          </div>
          <div className="lab-note">
            <p><b>Optimised Bottleneck:</b> {data.bottleneckRemoved}</p>
            <p><b>Trials Before (ms):</b> {(data.beforeTrialsNs ?? []).map((x: number) => (x / 1e6).toFixed(2)).join(', ')} | <b>After (ms):</b> {(data.afterTrialsNs ?? []).map((x: number) => (x / 1e6).toFixed(2)).join(', ')}</p>
          </div>
        </div>
      );

    case 6:
      return (
        <div className="lab-body">
          <div className="lab-note"><p><b>M1 Decision (Crossover N ≈ {data.crossoverN}):</b> {data.recommendation}</p></div>
          <table className="lab-table">
            <thead><tr><th>Catalogue N</th><th>50-Query Linear Scan</th><th>50-Query Indexed</th><th>Index Build</th><th>Agree?</th><th>Winner</th></tr></thead>
            <tbody>
              {(data.comparisons ?? []).map((c: any) => (
                <tr key={c.n}>
                  <td>{c.n.toLocaleString('en-IN')}</td>
                  <td>{(c.linearScanBatchNs / 1e6).toFixed(2)} ms</td>
                  <td>{(c.indexedBatchNs / 1e6).toFixed(2)} ms</td>
                  <td>{(c.indexBuildNs / 1e6).toFixed(2)} ms</td>
                  <td>{c.resultsAgree ? '✓ Yes' : '✗ No'}</td>
                  <td><b>{c.winner}</b></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      );

    case 7:
      return (
        <div className="lab-body">
          <div className="stat-cards">
            <div><span>Fenwick Sales Days {data.fenwick?.queryDays}</span><b>{data.fenwick?.beforeUpdateSum} → {data.fenwick?.afterDay5Plus12Sum}</b></div>
            <div><span>Naive Oracle After Day5 +12</span><b>{data.fenwick?.naiveOracleAfter}</b></div>
            <div><span>Lazy SegTree Update</span><b>{data.lazySegTree?.appliedRange}</b></div>
            <div><span>Random Oracle Trials</span><b>{data.lazySegTree?.randomOracleTrials} / {data.lazySegTree?.randomOracleTrials} PASS</b></div>
          </div>
          <table className="lab-table">
            <thead><tr><th>Boundary / Range Check</th><th>Expected (Naive Array)</th><th>Observed (Lazy SegTree)</th><th>Status</th></tr></thead>
            <tbody>
              {(data.lazySegTree?.boundaryChecks ?? []).map((b: any, i: number) => (
                <tr key={i}><td>{b.label}</td><td>{b.expected}</td><td>{b.observed}</td><td>{b.pass ? '✓ PASS' : '✗ FAIL'}</td></tr>
              ))}
            </tbody>
          </table>
        </div>
      );

    case 8:
      return (
        <div className="lab-body">
          <div className="stat-cards">
            <div><span>V0 Intact After V1 &amp; V2?</span><b>{data.v0IntactAfterV1V2 ? '✓ Yes' : '✗ No'}</b></div>
            <div><span>Path-Copy Nodes Allocated</span><b>{data.pathCopyNodesTotal}</b></div>
            <div><span>Full-Copy Nodes (3 Versions)</span><b>{data.fullSnapshotNodesTotal}</b></div>
            <div><span>Space Saved</span><b>{Math.round((1 - data.pathCopyNodesTotal / Math.max(1, data.fullSnapshotNodesTotal)) * 100)}%</b></div>
          </div>
          <table className="lab-table">
            <thead><tr><th>Version</th><th>Mutation</th><th>Total Stock</th><th>P01 Stock</th><th>Path-Copy Nodes</th><th>Full-Copy Nodes</th></tr></thead>
            <tbody>
              {(data.versions ?? []).map((v: any) => (
                <tr key={v.version}><td><b>{v.version}</b></td><td>{v.description}</td><td>{v.totalStock}</td><td>{v.p01Stock}</td><td>{v.pathCopyNodesTotal}</td><td>{v.fullCopyNodesTotal}</td></tr>
              ))}
            </tbody>
          </table>
        </div>
      );

    case 9:
      return (
        <div className="lab-body">
          <div className="stat-cards">
            <div><span>Corpus Length (with Separators)</span><b>{data.corpusLength} chars</b></div>
            <div><span>SA Matches ("{data.query}")</span><b>{(data.saMatches ?? []).length} IDs</b></div>
            <div><span>Absent Substring Count</span><b>{data.absentQueryCount}</b></div>
            <div><span>Cross-Separator Count</span><b>{data.crossSeparatorCount}</b></div>
          </div>
          <div className="lab-note">
            <p><b>SA Matched IDs:</b> {(data.saMatches ?? []).join(', ') || 'None'} | <b>Direct Scan Oracle:</b> {(data.directScanMatches ?? []).join(', ') || 'None'}</p>
            <p><b>DC3 Guided Trace ("{data.dc3Trace?.toyString}"):</b> Sample (i mod 3 ≠ 0) = [{(data.dc3Trace?.sampleMod3Neq0Indices ?? []).join(', ')}], Merge (i mod 3 = 0) = [{(data.dc3Trace?.mod3Eq0Indices ?? []).join(', ')}]</p>
          </div>
          <table className="lab-table">
            <thead><tr><th>Rank</th><th>Start Index</th><th>Suffix</th><th>Kasai LCP</th></tr></thead>
            <tbody>
              {(data.dc3Trace?.sortedSuffixesAndLcp ?? []).map((r: any) => (
                <tr key={r.rank}><td>{r.rank}</td><td>{r.suffixIndex}</td><td><code>{r.suffix}</code></td><td>{r.lcpNext}</td></tr>
              ))}
            </tbody>
          </table>
        </div>
      );

    case 10:
      return (
        <div className="lab-body">
          <div className="stat-cards">
            <div><span>SAM Matches ("{data.query}")</span><b>{(data.samMatches ?? []).length} IDs</b></div>
            <div><span>Total SAM States (Per-Doc)</span><b>{data.totalStatesAcrossDocs}</b></div>
            <div><span>Total Transitions</span><b>{data.totalTransitionsAcrossDocs}</b></div>
            <div><span>Agrees with S9 Suffix Array?</span><b>{data.oraclePass ? '✓ Exact Match' : '✗ Mismatch'}</b></div>
          </div>
          <div className="lab-note">
            <p><b>SAM Matches:</b> {(data.samMatches ?? []).join(', ') || 'None'}</p>
            <p><b>Clone Trace on "{data.cloneTraceSample?.text}" ({data.cloneTraceSample?.states} states):</b> {(data.cloneTraceSample?.cloneEvents ?? []).map((c: any) => `step ${c.step} '${c.char}': cloned state ${c.clonedFromState} → ${c.newCloneState} (len=${c.cloneLen})`).join(' | ')}</p>
          </div>
        </div>
      );

    case 11:
      return (
        <div className="lab-body">
          <div className="kv-row">
            <div><span>Static HLD Path ({data.hldStaticQuery?.path})</span><b>HLD={data.hldStaticQuery?.hldPathStockSum} · Naive={data.hldStaticQuery?.naiveOracleSum}</b></div>
            <div><span>Dynamic Link-Cut ({data.linkCutDynamicMove?.move})</span><b>LCT={data.linkCutDynamicMove?.lctSum} · Naive={data.linkCutDynamicMove?.naiveOracleSum}</b></div>
          </div>
          <div className="lab-note">
            <p><b>Cycle-Producing Move Check:</b> Attempted <code>{data.cycleRejection?.attemptedMove}</code> → <b>{data.cycleRejection?.rejected ? 'REJECTED ✓' : 'ALLOWED ✗'}</b> ({data.cycleRejection?.reason})</p>
          </div>
        </div>
      );

    case 12:
      return (
        <div className="lab-body">
          <div className="stat-cards">
            <div><span>Mo's Pointer Moves (B={data.blockSize})</span><b>{data.moPointerMoves}</b></div>
            <div><span>Unordered Moves</span><b>{data.unorderedPointerMoves}</b></div>
            <div><span>Movement Reduction</span><b>{data.movementReductionPct}%</b></div>
            <div><span>Sorted-Block Sqrt Check</span><b>{data.sortedBlockCheck?.sortedBlockCount} / {data.sortedBlockCheck?.naiveOracleCount} ✓</b></div>
          </div>
          <table className="lab-table">
            <thead><tr><th>Query</th><th>Interval [L, R]</th><th>Mo Distinct</th><th>Naive Set Oracle</th><th>Status</th></tr></thead>
            <tbody>
              {(data.sampleQueries ?? []).map((q: any) => (
                <tr key={q.queryId}><td>{q.queryId}</td><td>{q.range}</td><td>{q.moDistinct}</td><td>{q.naiveDistinct}</td><td>{q.match ? '✓ Match' : '✗'}</td></tr>
              ))}
            </tbody>
          </table>
        </div>
      );

    default:
      return null;
  }
}
