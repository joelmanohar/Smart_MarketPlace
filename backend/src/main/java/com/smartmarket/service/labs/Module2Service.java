package com.smartmarket.service.labs;

import com.smartmarket.model.Category;
import com.smartmarket.model.Product;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Module 2 (Sessions 7-12): Advanced Data Structures.
 * Fenwick, Lazy Segment Tree, Persistent Segment Tree, Suffix Array + LCP,
 * Suffix Automaton, HLD + Link-Cut Tree, Mo's Algorithm + Sorted-Block Sqrt Decomposition.
 */
@Service
public class Module2Service {

    // ==================== S7: Fenwick Tree & Lazy Segment Tree ====================

    public static class FenwickTree {
        private final long[] tree;
        private final int n;

        public FenwickTree(long[] initial) {
            this.n = initial.length;
            this.tree = new long[n + 1];
            for (int i = 0; i < n; i++) {
                add(i, initial[i]);
            }
        }

        public void add(int idx, long delta) {
            for (int i = idx + 1; i <= n; i += i & -i) {
                tree[i] += delta;
            }
        }

        public long prefixSum(int idx) {
            if (idx < 0) return 0;
            long s = 0;
            for (int i = Math.min(idx + 1, n); i > 0; i -= i & -i) {
                s += tree[i];
            }
            return s;
        }

        public long rangeSum(int l, int r) {
            if (l > r || r < 0 || l >= n) return 0;
            return prefixSum(Math.min(r, n - 1)) - prefixSum(Math.max(0, l) - 1);
        }
    }

    public static class LazySegmentTree {
        private final long[] tree;
        private final long[] lazy;
        private final int n;

        public LazySegmentTree(long[] initial) {
            this.n = initial.length;
            this.tree = new long[4 * Math.max(1, n)];
            this.lazy = new long[4 * Math.max(1, n)];
            if (n > 0) build(initial, 1, 0, n - 1);
        }

        private void build(long[] a, int node, int l, int r) {
            if (l == r) {
                tree[node] = a[l];
                return;
            }
            int mid = (l + r) >>> 1;
            build(a, node << 1, l, mid);
            build(a, (node << 1) | 1, mid + 1, r);
            tree[node] = tree[node << 1] + tree[(node << 1) | 1];
        }

        private void push(int node, int l, int r) {
            if (lazy[node] != 0 && l < r) {
                int mid = (l + r) >>> 1;
                long val = lazy[node];
                tree[node << 1] += val * (mid - l + 1);
                lazy[node << 1] += val;
                tree[(node << 1) | 1] += val * (r - mid);
                lazy[(node << 1) | 1] += val;
                lazy[node] = 0;
            }
        }

        public void rangeAdd(int ql, int qr, long delta) {
            if (ql > qr || qr < 0 || ql >= n) return;
            rangeAdd(1, 0, n - 1, Math.max(0, ql), Math.min(n - 1, qr), delta);
        }

        private void rangeAdd(int node, int l, int r, int ql, int qr, long delta) {
            if (ql <= l && r <= qr) {
                tree[node] += delta * (r - l + 1);
                lazy[node] += delta;
                return;
            }
            push(node, l, r);
            int mid = (l + r) >>> 1;
            if (ql <= mid) rangeAdd(node << 1, l, mid, ql, qr, delta);
            if (qr > mid) rangeAdd((node << 1) | 1, mid + 1, r, ql, qr, delta);
            tree[node] = tree[node << 1] + tree[(node << 1) | 1];
        }

        public long rangeSum(int ql, int qr) {
            if (ql > qr || qr < 0 || ql >= n) return 0;
            return rangeSum(1, 0, n - 1, Math.max(0, ql), Math.min(n - 1, qr));
        }

        private long rangeSum(int node, int l, int r, int ql, int qr) {
            if (ql <= l && r <= qr) return tree[node];
            push(node, l, r);
            int mid = (l + r) >>> 1;
            long sum = 0;
            if (ql <= mid) sum += rangeSum(node << 1, l, mid, ql, qr);
            if (qr > mid) sum += rangeSum((node << 1) | 1, mid + 1, r, ql, qr);
            return sum;
        }
    }

    public Map<String, Object> runS7RangeAnalytics(List<Product> seed, int dayFrom, int dayTo, int rangeL, int rangeR, int delta) {
        // 1. Fenwick Tree on 14-day daily sales totals
        long[] dailySales = {14, 19, 22, 31, 28, 35, 42, 39, 44, 51, 37, 46, 49, 55};
        long[] naiveSales = Arrays.copyOf(dailySales, dailySales.length);
        FenwickTree bit = new FenwickTree(dailySales);

        int lDay = Math.max(0, Math.min(dayFrom - 1, dailySales.length - 1));
        int rDay = Math.max(0, Math.min(dayTo - 1, dailySales.length - 1));
        long bitBefore = bit.rangeSum(lDay, rDay);
        long naiveBefore = naiveSum(naiveSales, lDay, rDay);

        // Point update: new sales arrive on day 5 (index 4)
        bit.add(4, 12);
        naiveSales[4] += 12;
        long bitAfter = bit.rangeSum(lDay, rDay);
        long naiveAfter = naiveSum(naiveSales, lDay, rDay);

        // 2. Lazy Segment Tree on product stock array
        int n = seed.size();
        long[] stocks = new long[n];
        long[] naiveStock = new long[n];
        for (int i = 0; i < n; i++) {
            stocks[i] = seed.get(i).getStock();
            naiveStock[i] = seed.get(i).getStock();
        }
        LazySegmentTree seg = new LazySegmentTree(stocks);
        int ql = Math.max(0, Math.min(rangeL, n - 1));
        int qr = Math.max(0, Math.min(rangeR, n - 1));
        seg.rangeAdd(ql, qr, delta);
        for (int i = ql; i <= qr; i++) naiveStock[i] += delta;

        // Overlapping update + boundary checks + 30 randomised tests
        seg.rangeAdd(0, Math.min(4, n - 1), 3);
        for (int i = 0; i <= Math.min(4, n - 1); i++) naiveStock[i] += 3;

        boolean bitPass = (bitBefore == naiveBefore) && (bitAfter == naiveAfter);
        boolean segPass = true;
        List<Map<String, Object>> boundaryChecks = new ArrayList<>();

        int[][] checks = {
                {0, 0},
                {0, n - 1},
                {ql, qr},
                {5, 2} // empty/inverted range -> must return 0
        };
        String[] labels = {"Single element [0,0]", "Full range [0,N-1]", "User range [" + ql + "," + qr + "]", "Empty range [5,2]"};
        for (int i = 0; i < checks.length; i++) {
            int cl = checks[i][0], cr = checks[i][1];
            long obs = seg.rangeSum(cl, cr);
            long exp = naiveSum(naiveStock, cl, cr);
            if (obs != exp) segPass = false;
            boundaryChecks.add(Map.of("label", labels[i], "expected", exp, "observed", obs, "pass", obs == exp));
        }

        // Randomised oracle suite (30 trials)
        Random rng = new Random(77L);
        int randomTests = 30;
        for (int t = 0; t < randomTests; t++) {
            int a = rng.nextInt(n);
            int b = rng.nextInt(n);
            int lo = Math.min(a, b), hi = Math.max(a, b);
            int d = rng.nextInt(11) - 3;
            seg.rangeAdd(lo, hi, d);
            for (int k = lo; k <= hi; k++) naiveStock[k] += d;
            if (seg.rangeSum(lo, hi) != naiveSum(naiveStock, lo, hi)) {
                segPass = false;
            }
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("session", "L07_T07");
        out.put("fenwick", Map.of(
                "days", dailySales.length,
                "queryDays", (lDay + 1) + ".." + (rDay + 1),
                "beforeUpdateSum", bitBefore,
                "afterDay5Plus12Sum", bitAfter,
                "naiveOracleAfter", naiveAfter,
                "pass", bitPass
        ));
        out.put("lazySegTree", Map.of(
                "n", n,
                "appliedRange", "[" + ql + ", " + qr + "] += " + delta,
                "boundaryChecks", boundaryChecks,
                "randomOracleTrials", randomTests,
                "pass", segPass
        ));
        out.put("oraclePass", bitPass && segPass);
        return out;
    }

    private long naiveSum(long[] arr, int l, int r) {
        if (l > r || r < 0 || l >= arr.length) return 0;
        long s = 0;
        for (int i = Math.max(0, l); i <= Math.min(r, arr.length - 1); i++) s += arr[i];
        return s;
    }

    // ==================== S8: Persistent Segment Tree (Path-Copying) ====================

    public static class PersistentSegTree {
        public static class Node {
            final long sum;
            final Node left;
            final Node right;
            Node(long sum, Node left, Node right) {
                this.sum = sum;
                this.left = left;
                this.right = right;
            }
        }

        private final int n;
        private int totalNodesAllocated = 0;

        public PersistentSegTree(int n) {
            this.n = n;
        }

        public Node build(long[] arr) {
            return build(arr, 0, n - 1);
        }

        private Node build(long[] arr, int l, int r) {
            totalNodesAllocated++;
            if (l == r) return new Node(arr[l], null, null);
            int mid = (l + r) >>> 1;
            Node left = build(arr, l, mid);
            Node right = build(arr, mid + 1, r);
            return new Node(left.sum + right.sum, left, right);
        }

        public Node update(Node prev, int idx, long newValue) {
            return update(prev, 0, n - 1, idx, newValue);
        }

        private Node update(Node prev, int l, int r, int idx, long newValue) {
            totalNodesAllocated++;
            if (l == r) return new Node(newValue, null, null);
            int mid = (l + r) >>> 1;
            if (idx <= mid) {
                Node newLeft = update(prev.left, l, mid, idx, newValue);
                return new Node(newLeft.sum + prev.right.sum, newLeft, prev.right);
            } else {
                Node newRight = update(prev.right, mid + 1, r, idx, newValue);
                return new Node(prev.left.sum + newRight.sum, prev.left, newRight);
            }
        }

        public long query(Node root, int ql, int qr) {
            return query(root, 0, n - 1, ql, qr);
        }

        private long query(Node node, int l, int r, int ql, int qr) {
            if (ql > r || qr < l) return 0;
            if (ql <= l && r <= qr) return node.sum;
            int mid = (l + r) >>> 1;
            return query(node.left, l, mid, ql, qr) + query(node.right, mid + 1, r, ql, qr);
        }

        public int getTotalNodesAllocated() {
            return totalNodesAllocated;
        }
    }

    public Map<String, Object> runS8PersistentSnapshots(List<Product> seed) {
        int n = seed.size();
        long[] v0Arr = new long[n];
        for (int i = 0; i < n; i++) v0Arr[i] = seed.get(i).getStock();

        PersistentSegTree pst = new PersistentSegTree(n);
        PersistentSegTree.Node v0 = pst.build(v0Arr);
        int nodesV0 = pst.getTotalNodesAllocated();
        long expectedV0Total = naiveSum(v0Arr, 0, n - 1);
        long expectedV0P01 = v0Arr[0];

        // V1: update index 0 (P01 stock -4), index 1 (P02 stock +5)
        long[] v1Arr = Arrays.copyOf(v0Arr, n);
        v1Arr[0] = Math.max(0, v1Arr[0] - 4);
        v1Arr[1] = v1Arr[1] + 5;
        PersistentSegTree.Node v1 = pst.update(v0, 0, v1Arr[0]);
        v1 = pst.update(v1, 1, v1Arr[1]);
        int nodesAfterV1 = pst.getTotalNodesAllocated();

        // V2: update index 8 (P09 stock -6)
        long[] v2Arr = Arrays.copyOf(v1Arr, n);
        int idx2 = Math.min(8, n - 1);
        v2Arr[idx2] = Math.max(0, v2Arr[idx2] - 6);
        PersistentSegTree.Node v2 = pst.update(v1, idx2, v2Arr[idx2]);
        int nodesAfterV2 = pst.getTotalNodesAllocated();

        // Query V0 AFTER V1 and V2 updates
        long obsV0Total = pst.query(v0, 0, n - 1);
        long obsV0P01 = pst.query(v0, 0, 0);
        long obsV1Total = pst.query(v1, 0, n - 1);
        long obsV2Total = pst.query(v2, 0, n - 1);

        boolean v0Intact = (obsV0Total == expectedV0Total) && (obsV0P01 == expectedV0P01);
        boolean v1Match = obsV1Total == naiveSum(v1Arr, 0, n - 1);
        boolean v2Match = obsV2Total == naiveSum(v2Arr, 0, n - 1);

        int fullCopyNodesFor3Versions = 3 * nodesV0;

        List<Map<String, Object>> versions = List.of(
                Map.of("version", "V0", "description", "Initial seed catalogue", "totalStock", obsV0Total, "p01Stock", obsV0P01, "pathCopyNodesTotal", nodesV0, "fullCopyNodesTotal", nodesV0),
                Map.of("version", "V1", "description", "P01 -4, P02 +5", "totalStock", obsV1Total, "p01Stock", pst.query(v1, 0, 0), "pathCopyNodesTotal", nodesAfterV1, "fullCopyNodesTotal", 2 * nodesV0),
                Map.of("version", "V2", "description", "P09 -6", "totalStock", obsV2Total, "p01Stock", pst.query(v2, 0, 0), "pathCopyNodesTotal", nodesAfterV2, "fullCopyNodesTotal", fullCopyNodesFor3Versions)
        );

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("session", "L08_T08");
        out.put("n", n);
        out.put("persistenceModel", "Path-copying (partial persistence, O(log N) new nodes per update)");
        out.put("v0IntactAfterV1V2", v0Intact);
        out.put("oraclePass", v0Intact && v1Match && v2Match);
        out.put("pathCopyNodesTotal", nodesAfterV2);
        out.put("fullSnapshotNodesTotal", fullCopyNodesFor3Versions);
        out.put("versions", versions);
        out.put("fatNodeTrace", List.of(
                Map.of("node", "Leaf[P01]", "entries", List.of("v0:" + expectedV0P01, "v1:" + v1Arr[0]), "lookupAtV0", expectedV0P01),
                Map.of("node", "Leaf[P02]", "entries", List.of("v0:" + v0Arr[1], "v1:" + v1Arr[1]), "lookupAtV0", v0Arr[1])
        ));
        return out;
    }

    // ==================== S9: Suffix Array + Kasai LCP + DC3 Guided Trace ====================

    public static class SuffixArrayIndex {
        public final String corpus;
        public final int[] sa;
        public final int[] lcp;
        public final int[] ownerDoc;
        public final List<String> docIds;

        public SuffixArrayIndex(List<Product> products) {
            StringBuilder sb = new StringBuilder();
            List<Integer> owners = new ArrayList<>();
            this.docIds = new ArrayList<>();

            for (int d = 0; d < products.size(); d++) {
                Product p = products.get(d);
                docIds.add(p.getId());
                String text = (p.getTitle() + " " + (p.getDescription() == null ? "" : p.getDescription())).toLowerCase();
                for (int i = 0; i < text.length(); i++) {
                    sb.append(text.charAt(i));
                    owners.add(d);
                }
                // Unique Private-Use-Area separator per document so cross-record matches are impossible
                sb.append((char) (0xE000 + d));
                owners.add(-1);
            }
            this.corpus = sb.toString();
            int n = corpus.length();
            this.ownerDoc = owners.stream().mapToInt(Integer::intValue).toArray();
            this.sa = buildSA(corpus);
            this.lcp = buildKasaiLCP(corpus, sa);
        }

        private int[] buildSA(String s) {
            int n = s.length();
            Integer[] order = new Integer[n];
            int[] rank = new int[n];
            int[] tmp = new int[n];
            for (int i = 0; i < n; i++) {
                order[i] = i;
                rank[i] = s.charAt(i);
            }
            for (int k = 1; k < n; k <<= 1) {
                final int step = k;
                final int[] r = rank;
                Arrays.sort(order, (a, b) -> {
                    if (r[a] != r[b]) return Integer.compare(r[a], r[b]);
                    int ra = (a + step < n) ? r[a + step] : -1;
                    int rb = (b + step < n) ? r[b + step] : -1;
                    return Integer.compare(ra, rb);
                });
                tmp[order[0]] = 0;
                for (int i = 1; i < n; i++) {
                    int prev = order[i - 1], cur = order[i];
                    boolean diff = r[prev] != r[cur] ||
                            ((prev + step < n ? r[prev + step] : -1) != (cur + step < n ? r[cur + step] : -1));
                    tmp[cur] = tmp[prev] + (diff ? 1 : 0);
                }
                System.arraycopy(tmp, 0, rank, 0, n);
                if (rank[order[n - 1]] == n - 1) break;
            }
            int[] res = new int[n];
            for (int i = 0; i < n; i++) res[i] = order[i];
            return res;
        }

        private int[] buildKasaiLCP(String s, int[] sa) {
            int n = s.length();
            int[] rank = new int[n];
            for (int i = 0; i < n; i++) rank[sa[i]] = i;
            int[] lcp = new int[n];
            int k = 0;
            for (int i = 0; i < n; i++) {
                int r = rank[i];
                if (r == n - 1) {
                    k = 0;
                    continue;
                }
                int j = sa[r + 1];
                while (i + k < n && j + k < n && s.charAt(i + k) == s.charAt(j + k)) k++;
                lcp[r] = k;
                if (k > 0) k--;
            }
            return lcp;
        }

        public List<String> search(String pattern) {
            String p = pattern == null ? "" : pattern.toLowerCase();
            if (p.isEmpty()) return List.of();
            int n = corpus.length();
            int lo = lowerBound(p, n);
            int hi = upperBound(p, n);
            Set<String> matched = new LinkedHashSet<>();
            for (int i = lo; i < hi; i++) {
                int pos = sa[i];
                // Ensure the match lies completely inside one document (no separator inside [pos, pos+p.length()))
                int doc = ownerDoc[pos];
                if (doc >= 0 && pos + p.length() <= n) {
                    boolean crosses = false;
                    for (int k = 0; k < p.length(); k++) {
                        if (ownerDoc[pos + k] != doc) {
                            crosses = true;
                            break;
                        }
                    }
                    if (!crosses) matched.add(docIds.get(doc));
                }
            }
            return new ArrayList<>(matched);
        }

        private int lowerBound(String p, int n) {
            int l = 0, r = n;
            while (l < r) {
                int mid = (l + r) >>> 1;
                if (compareSuffix(sa[mid], p) < 0) l = mid + 1;
                else r = mid;
            }
            return l;
        }

        private int upperBound(String p, int n) {
            int l = 0, r = n;
            while (l < r) {
                int mid = (l + r) >>> 1;
                if (compareSuffix(sa[mid], p) <= 0) l = mid + 1;
                else r = mid;
            }
            return l;
        }

        private int compareSuffix(int pos, String p) {
            int len = Math.min(corpus.length() - pos, p.length());
            for (int i = 0; i < len; i++) {
                char c1 = corpus.charAt(pos + i);
                char c2 = p.charAt(i);
                if (c1 != c2) return Character.compare(c1, c2);
            }
            return corpus.length() - pos < p.length() ? -1 : 0;
        }
    }

    public Map<String, Object> runS9SuffixArray(List<Product> seed, String query) {
        String q = (query == null || query.isBlank()) ? "programming" : query.trim().toLowerCase();
        SuffixArrayIndex idx = new SuffixArrayIndex(seed);

        long tSa = System.nanoTime();
        List<String> saMatches = idx.search(q);
        long saNs = System.nanoTime() - tSa;

        // Direct linear scan oracle per document
        long tScan = System.nanoTime();
        List<String> scanMatches = directSubstringScan(seed, q);
        long scanNs = System.nanoTime() - tScan;

        // Absent substring & cross-separator test
        List<String> absentMatches = idx.search("quantum-photon-999");
        String crossBoundaryQuery = "battery" + (char) 0xE000 + "ultra";
        List<String> crossMatches = idx.search(crossBoundaryQuery);

        Set<String> saSet = new HashSet<>(saMatches);
        Set<String> scanSet = new HashSet<>(scanMatches);
        boolean exactMatch = saSet.equals(scanSet) && absentMatches.isEmpty() && crossMatches.isEmpty();

        // Guided DC3 trace on toy string "banana$"
        String toy = "banana";
        List<Map<String, Object>> toySA = new ArrayList<>();
        SuffixArrayIndex toyIdx = new SuffixArrayIndex(List.of(makeDummyProduct("TOY", toy)));
        for (int i = 0; i < toy.length(); i++) {
            int pos = toyIdx.sa[i];
            if (pos < toy.length()) {
                toySA.add(Map.of(
                        "rank", i,
                        "suffixIndex", pos,
                        "suffix", toy.substring(pos),
                        "lcpNext", i < toy.length() - 1 ? toyIdx.lcp[i] : 0
                ));
            }
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("session", "L09_T09");
        out.put("corpusLength", idx.corpus.length());
        out.put("query", q);
        out.put("saMatches", saMatches);
        out.put("directScanMatches", scanMatches);
        out.put("saQueryNs", saNs);
        out.put("directScanNs", scanNs);
        out.put("absentQueryCount", absentMatches.size());
        out.put("crossSeparatorCount", crossMatches.size());
        out.put("oraclePass", exactMatch);
        out.put("dc3Trace", Map.of(
                "toyString", "banana",
                "sampleMod3Neq0Indices", List.of(1, 2, 4, 5),
                "mod3Eq0Indices", List.of(0, 3),
                "sortedSuffixesAndLcp", toySA
        ));
        return out;
    }

    private Product makeDummyProduct(String id, String text) {
        Product p = new Product();
        p.setId(id);
        p.setTitle(text);
        p.setDescription("");
        p.setCategory(Category.OTHER);
        return p;
    }

    private List<String> directSubstringScan(List<Product> products, String q) {
        List<String> res = new ArrayList<>();
        for (Product p : products) {
            String hay = (p.getTitle() + " " + (p.getDescription() == null ? "" : p.getDescription())).toLowerCase();
            if (hay.contains(q)) res.add(p.getId());
        }
        return res;
    }

    // ==================== S10: Suffix Automaton (SAM) ====================

    public static class SuffixAutomaton {
        public static class State {
            int len;
            int link;
            Map<Character, Integer> next = new HashMap<>();
            State(int len, int link) {
                this.len = len;
                this.link = link;
            }
        }

        private final List<State> states = new ArrayList<>();
        private int last = 0;
        private final List<Map<String, Object>> cloneEvents = new ArrayList<>();

        public SuffixAutomaton(String text) {
            states.add(new State(0, -1));
            for (int i = 0; i < text.length(); i++) {
                extend(text.charAt(i), i);
            }
        }

        private void extend(char c, int stepIdx) {
            int cur = states.size();
            states.add(new State(states.get(last).len + 1, 0));
            int p = last;
            while (p != -1 && !states.get(p).next.containsKey(c)) {
                states.get(p).next.put(c, cur);
                p = states.get(p).link;
            }
            if (p == -1) {
                states.get(cur).link = 0;
            } else {
                int q = states.get(p).next.get(c);
                if (states.get(p).len + 1 == states.get(q).len) {
                    states.get(cur).link = q;
                } else {
                    int clone = states.size();
                    State qState = states.get(q);
                    State cloneState = new State(states.get(p).len + 1, qState.link);
                    cloneState.next.putAll(qState.next);
                    states.add(cloneState);
                    while (p != -1 && Integer.valueOf(q).equals(states.get(p).next.get(c))) {
                        states.get(p).next.put(c, clone);
                        p = states.get(p).link;
                    }
                    qState.link = clone;
                    states.get(cur).link = clone;
                    cloneEvents.add(Map.of(
                            "step", stepIdx,
                            "char", String.valueOf(c),
                            "clonedFromState", q,
                            "newCloneState", clone,
                            "cloneLen", cloneState.len
                    ));
                }
            }
            last = cur;
        }

        public boolean contains(String pattern) {
            int cur = 0;
            for (int i = 0; i < pattern.length(); i++) {
                Integer nxt = states.get(cur).next.get(pattern.charAt(i));
                if (nxt == null) return false;
                cur = nxt;
            }
            return true;
        }

        public int stateCount() {
            return states.size();
        }

        public int transitionCount() {
            int t = 0;
            for (State s : states) t += s.next.size();
            return t;
        }

        public List<Map<String, Object>> getCloneEvents() {
            return cloneEvents;
        }
    }

    public Map<String, Object> runS10SuffixAutomaton(List<Product> seed, String query) {
        String q = (query == null || query.isBlank()) ? "programming" : query.trim().toLowerCase();
        Map<String, SuffixAutomaton> perDocSam = new LinkedHashMap<>();
        int totalStates = 0;
        int totalTransitions = 0;

        for (Product p : seed) {
            String docText = (p.getTitle() + " " + (p.getDescription() == null ? "" : p.getDescription())).toLowerCase();
            SuffixAutomaton sam = new SuffixAutomaton(docText);
            perDocSam.put(p.getId(), sam);
            totalStates += sam.stateCount();
            totalTransitions += sam.transitionCount();
        }

        long tSam = System.nanoTime();
        List<String> samMatches = new ArrayList<>();
        for (Map.Entry<String, SuffixAutomaton> e : perDocSam.entrySet()) {
            if (e.getValue().contains(q)) samMatches.add(e.getKey());
        }
        long samNs = System.nanoTime() - tSam;

        // Compare against S9 Suffix Array
        SuffixArrayIndex saIdx = new SuffixArrayIndex(seed);
        List<String> saMatches = saIdx.search(q);

        // Clone trace on repeated short string "abcbc"
        SuffixAutomaton cloneTraceSam = new SuffixAutomaton("abcbc");

        boolean agreesWithSA = new HashSet<>(samMatches).equals(new HashSet<>(saMatches));

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("session", "L10_T10");
        out.put("query", q);
        out.put("samMatches", samMatches);
        out.put("saMatches", saMatches);
        out.put("samQueryNs", samNs);
        out.put("totalStatesAcrossDocs", totalStates);
        out.put("totalTransitionsAcrossDocs", totalTransitions);
        out.put("saSuffixCount", saIdx.corpus.length());
        out.put("oraclePass", agreesWithSA);
        out.put("cloneTraceSample", Map.of(
                "text", "abcbc",
                "states", cloneTraceSam.stateCount(),
                "cloneEvents", cloneTraceSam.getCloneEvents()
        ));
        return out;
    }

    // ==================== S11: Category Tree Queries (HLD & Link-Cut Tree) ====================

    public static class LinkCutTree {
        static class Node {
            int id;
            long val;
            long sum;
            boolean rev;
            Node left, right, parent;

            Node(int id, long val) {
                this.id = id;
                this.val = val;
                this.sum = val;
            }
        }

        private final Node[] nodes;

        public LinkCutTree(long[] values) {
            nodes = new Node[values.length];
            for (int i = 0; i < values.length; i++) {
                nodes[i] = new Node(i, values[i]);
            }
        }

        private boolean isRoot(Node x) {
            return x.parent == null || (x.parent.left != x && x.parent.right != x);
        }

        private void push(Node x) {
            if (x != null && x.rev) {
                Node tmp = x.left;
                x.left = x.right;
                x.right = tmp;
                if (x.left != null) x.left.rev ^= true;
                if (x.right != null) x.right.rev ^= true;
                x.rev = false;
            }
        }

        private void pull(Node x) {
            x.sum = x.val + (x.left != null ? x.left.sum : 0) + (x.right != null ? x.right.sum : 0);
        }

        private void rotate(Node x) {
            Node p = x.parent;
            Node g = p.parent;
            if (!isRoot(p)) {
                if (g.left == p) g.left = x;
                else g.right = x;
            }
            x.parent = g;
            if (p.left == x) {
                p.left = x.right;
                if (x.right != null) x.right.parent = p;
                x.right = p;
            } else {
                p.right = x.left;
                if (x.left != null) x.left.parent = p;
                x.left = p;
            }
            p.parent = x;
            pull(p);
            pull(x);
        }

        private void splay(Node x) {
            while (!isRoot(x)) {
                Node p = x.parent;
                Node g = p.parent;
                if (!isRoot(p)) push(g);
                push(p);
                push(x);
                if (!isRoot(p)) {
                    boolean zigzig = (g.left == p) == (p.left == x);
                    rotate(zigzig ? p : x);
                }
                rotate(x);
            }
            push(x);
        }

        private void access(Node x) {
            Node last = null;
            for (Node y = x; y != null; y = y.parent) {
                splay(y);
                y.right = last;
                pull(y);
                last = y;
            }
            splay(x);
        }

        private void makeRoot(Node x) {
            access(x);
            x.rev ^= true;
        }

        private Node findRoot(Node x) {
            access(x);
            while (true) {
                push(x);
                if (x.left == null) break;
                x = x.left;
            }
            splay(x);
            return x;
        }

        public boolean connected(int u, int v) {
            return findRoot(nodes[u]) == findRoot(nodes[v]);
        }

        public boolean link(int u, int v) {
            if (u == v || connected(u, v)) return false; // reject cycle!
            makeRoot(nodes[u]);
            nodes[u].parent = nodes[v];
            return true;
        }

        public boolean cut(int u, int v) {
            makeRoot(nodes[u]);
            access(nodes[v]);
            if (nodes[v].left != nodes[u] || nodes[u].right != null) return false;
            nodes[v].left = null;
            nodes[u].parent = null;
            pull(nodes[v]);
            return true;
        }

        public long pathSum(int u, int v) {
            if (!connected(u, v)) return -1;
            makeRoot(nodes[u]);
            access(nodes[v]);
            return nodes[v].sum;
        }
    }

    public Map<String, Object> runS11CategoryTree(List<Product> seed) {
        // Category hierarchy tree (16 nodes: 4 internal groups + 12 categories)
        List<String> names = List.of(
                "ALL_CATALOGUE",     // 0
                "ELECTRONICS",       // 1
                "COMPUTERS",         // 2
                "MOBILE_TABLETS",    // 3
                "AUDIO_WEARABLES",   // 4
                "LIFESTYLE",         // 5
                "LAPTOP",            // 6
                "ACCESSORY",         // 7
                "DISPLAY",           // 8
                "MOBILE",            // 9
                "TABLET",            // 10
                "WATCH",             // 11
                "AUDIO",             // 12
                "FASHION",           // 13
                "HOME",              // 14
                "OTHER"              // 15
        );
        int n = names.size();
        int[] parent = {-1, 0, 1, 1, 1, 0, 2, 2, 2, 3, 3, 4, 4, 5, 5, 5};
        long[] values = new long[n];

        // Populate node stock totals from live catalogue
        Map<String, Long> stockByCat = new HashMap<>();
        for (Product p : seed) {
            stockByCat.merge(p.getCategory().name(), (long) p.getStock(), Long::sum);
        }
        for (int i = 0; i < n; i++) {
            values[i] = stockByCat.getOrDefault(names.get(i), 0L);
        }

        // 1. Static HLD path sum: LAPTOP (6) -> AUDIO (12)
        long hldSum = hldPathSum(n, parent, values, 6, 12);
        long naiveStaticSum = naiveTreePathSum(parent, values, 6, 12);

        // 2. Link-Cut Tree dynamic forest experiment
        LinkCutTree lct = new LinkCutTree(values);
        int[] dynParent = Arrays.copyOf(parent, n);
        for (int i = 1; i < n; i++) lct.link(i, parent[i]);

        long lctInitial = lct.pathSum(6, 12);
        // Reparent DISPLAY (8) from COMPUTERS (2) -> LIFESTYLE (5)
        boolean cutOk = lct.cut(8, 2);
        boolean linkOk = lct.link(8, 5);
        dynParent[8] = 5;

        long lctAfterMove = lct.pathSum(8, 14); // DISPLAY (8) -> LIFESTYLE (5) -> HOME (14)
        long naiveAfterMove = naiveTreePathSum(dynParent, values, 8, 14);

        // Attempt illegal cycle-producing move: link COMPUTERS (2) -> DISPLAY (8) or ELECTRONICS (1) -> LAPTOP (6)
        boolean cycleMoveAllowed = lct.link(1, 6); // both are in same tree -> MUST be rejected!

        boolean oraclePass = (hldSum == naiveStaticSum)
                && (lctInitial == naiveStaticSum)
                && cutOk && linkOk
                && (lctAfterMove == naiveAfterMove)
                && !cycleMoveAllowed;

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("session", "L11_T11");
        out.put("nodes", names);
        out.put("nodeStocks", values);
        out.put("hldStaticQuery", Map.of(
                "path", "LAPTOP -> COMPUTERS -> ELECTRONICS -> AUDIO_WEARABLES -> AUDIO",
                "hldPathStockSum", hldSum,
                "naiveOracleSum", naiveStaticSum,
                "pass", hldSum == naiveStaticSum
        ));
        out.put("linkCutDynamicMove", Map.of(
                "move", "cut(DISPLAY, COMPUTERS) + link(DISPLAY, LIFESTYLE)",
                "cutOk", cutOk,
                "linkOk", linkOk,
                "pathQueryAfterMove", "DISPLAY -> LIFESTYLE -> HOME",
                "lctSum", lctAfterMove,
                "naiveOracleSum", naiveAfterMove,
                "pass", lctAfterMove == naiveAfterMove
        ));
        out.put("cycleRejection", Map.of(
                "attemptedMove", "link(ELECTRONICS, LAPTOP)",
                "rejected", !cycleMoveAllowed,
                "reason", "Both nodes share root ALL_CATALOGUE; linking would create a cycle."
        ));
        out.put("oraclePass", oraclePass);
        return out;
    }

    private long hldPathSum(int n, int[] parent, long[] values, int u, int v) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int i = 1; i < n; i++) {
            adj.get(parent[i]).add(i);
            adj.get(i).add(parent[i]);
        }
        int[] size = new int[n], depth = new int[n], heavy = new int[n], head = new int[n], pos = new int[n];
        Arrays.fill(heavy, -1);
        dfsSize(0, -1, adj, parent, size, depth, heavy);
        int[] timer = {0};
        dfsDecompose(0, 0, -1, adj, heavy, head, pos, timer);

        long[] base = new long[n];
        for (int i = 0; i < n; i++) base[pos[i]] = values[i];
        LazySegmentTree seg = new LazySegmentTree(base);

        long res = 0;
        while (head[u] != head[v]) {
            if (depth[head[u]] < depth[head[v]]) { int t = u; u = v; v = t; }
            res += seg.rangeSum(pos[head[u]], pos[u]);
            u = parent[head[u]];
        }
        if (depth[u] > depth[v]) { int t = u; u = v; v = t; }
        res += seg.rangeSum(pos[u], pos[v]);
        return res;
    }

    private void dfsSize(int u, int p, List<List<Integer>> adj, int[] parent, int[] size, int[] depth, int[] heavy) {
        size[u] = 1;
        int maxChild = 0;
        for (int v : adj.get(u)) {
            if (v == p) continue;
            depth[v] = depth[u] + 1;
            dfsSize(v, u, adj, parent, size, depth, heavy);
            size[u] += size[v];
            if (size[v] > maxChild) {
                maxChild = size[v];
                heavy[u] = v;
            }
        }
    }

    private void dfsDecompose(int u, int h, int p, List<List<Integer>> adj, int[] heavy, int[] head, int[] pos, int[] timer) {
        head[u] = h;
        pos[u] = timer[0]++;
        if (heavy[u] != -1) {
            dfsDecompose(heavy[u], h, u, adj, heavy, head, pos, timer);
        }
        for (int v : adj.get(u)) {
            if (v != p && v != heavy[u]) {
                dfsDecompose(v, v, u, adj, heavy, head, pos, timer);
            }
        }
    }

    private long naiveTreePathSum(int[] parent, long[] values, int u, int v) {
        Set<Integer> ancestorsU = new HashSet<>();
        int cur = u;
        while (cur != -1) {
            ancestorsU.add(cur);
            cur = parent[cur];
        }
        int lca = v;
        while (lca != -1 && !ancestorsU.contains(lca)) {
            lca = parent[lca];
        }
        long sum = values[lca];
        cur = u;
        while (cur != lca) {
            sum += values[cur];
            cur = parent[cur];
        }
        cur = v;
        while (cur != lca) {
            sum += values[cur];
            cur = parent[cur];
        }
        return sum;
    }

    // ==================== S12: Mo's Algorithm & Sorted-Block Sqrt Decomposition (M2) ====================

    public Map<String, Object> runS12OfflineAndM2(List<Product> seed) {
        int n = 120;
        int[] stream = new int[n];
        Random rng = new Random(1212L);
        int maxProductIdx = Math.max(1, seed.size());
        for (int i = 0; i < n; i++) {
            stream[i] = rng.nextInt(maxProductIdx);
        }

        // Batch of 24 historical range-distinct queries [L, R]
        int qCount = 24;
        int[][] queries = new int[qCount][3];
        for (int i = 0; i < qCount; i++) {
            int a = rng.nextInt(n);
            int b = rng.nextInt(n);
            queries[i][0] = Math.min(a, b);
            queries[i][1] = Math.max(a, b);
            queries[i][2] = i;
        }

        // Naive window movement count (in original query order)
        long naiveMoves = 0;
        int curL = 0, curR = -1;
        int[] naiveDistinct = new int[qCount];
        for (int i = 0; i < qCount; i++) {
            int l = queries[i][0], r = queries[i][1];
            naiveMoves += Math.abs(curL - l) + Math.abs(curR - r);
            curL = l; curR = r;
            Set<Integer> s = new HashSet<>();
            for (int k = l; k <= r; k++) s.add(stream[k]);
            naiveDistinct[i] = s.size();
        }

        // Mo's ordering
        int blockSize = Math.max(1, (int) Math.sqrt(n));
        int[][] sorted = Arrays.copyOf(queries, qCount);
        Arrays.sort(sorted, (a, b) -> {
            int ba = a[0] / blockSize;
            int bb = b[0] / blockSize;
            if (ba != bb) return Integer.compare(ba, bb);
            return (ba % 2 == 0) ? Integer.compare(a[1], b[1]) : Integer.compare(b[1], a[1]);
        });

        int[] freq = new int[maxProductIdx + 5];
        int distinct = 0;
        int moL = 0, moR = -1;
        long moMoves = 0;
        int[] moDistinct = new int[qCount];

        for (int[] q : sorted) {
            int l = q[0], r = q[1], origIdx = q[2];
            while (moL > l) { moL--; if (freq[stream[moL]]++ == 0) distinct++; moMoves++; }
            while (moR < r) { moR++; if (freq[stream[moR]]++ == 0) distinct++; moMoves++; }
            while (moL < l) { if (--freq[stream[moL]] == 0) distinct--; moL++; moMoves++; }
            while (moR > r) { if (--freq[stream[moR]] == 0) distinct--; moR--; moMoves++; }
            moDistinct[origIdx] = distinct;
        }

        boolean moPass = Arrays.equals(naiveDistinct, moDistinct);

        // Sorted-block square-root decomposition: count elements <= threshold in [L, R]
        int[] latencies = new int[64];
        for (int i = 0; i < latencies.length; i++) latencies[i] = 5 + rng.nextInt(95);
        int sBlock = (int) Math.sqrt(latencies.length);
        int numBlocks = (latencies.length + sBlock - 1) / sBlock;
        int[][] sortedBlocks = new int[numBlocks][];
        for (int b = 0; b < numBlocks; b++) {
            int start = b * sBlock;
            int end = Math.min(latencies.length, start + sBlock);
            sortedBlocks[b] = Arrays.copyOfRange(latencies, start, end);
            Arrays.sort(sortedBlocks[b]);
        }

        int testL = 5, testR = 49, threshold = 40;
        int sqrtCount = sortedBlockCountLeq(latencies, sortedBlocks, sBlock, testL, testR, threshold);
        int naiveCount = 0;
        for (int i = testL; i <= testR; i++) if (latencies[i] <= threshold) naiveCount++;
        boolean sqrtPass = (sqrtCount == naiveCount);

        List<Map<String, Object>> sampleQueries = new ArrayList<>();
        for (int i = 0; i < Math.min(8, qCount); i++) {
            sampleQueries.add(Map.of(
                    "queryId", "Q" + (i + 1),
                    "range", "[" + queries[i][0] + ", " + queries[i][1] + "]",
                    "moDistinct", moDistinct[i],
                    "naiveDistinct", naiveDistinct[i],
                    "match", moDistinct[i] == naiveDistinct[i]
            ));
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("session", "L12_T12 (M2)");
        out.put("streamLength", n);
        out.put("queryCount", qCount);
        out.put("blockSize", blockSize);
        out.put("moPointerMoves", moMoves);
        out.put("unorderedPointerMoves", naiveMoves);
        out.put("movementReductionPct", naiveMoves > 0 ? Math.round((1.0 - (double) moMoves / naiveMoves) * 1000.0) / 10.0 : 0.0);
        out.put("moPass", moPass);
        out.put("sortedBlockCheck", Map.of(
                "arraySize", latencies.length,
                "blockSize", sBlock,
                "query", "count <= " + threshold + " in [" + testL + ", " + testR + "]",
                "sortedBlockCount", sqrtCount,
                "naiveOracleCount", naiveCount,
                "pass", sqrtPass
        ));
        out.put("sampleQueries", sampleQueries);
        out.put("oraclePass", moPass && sqrtPass);
        return out;
    }

    private int sortedBlockCountLeq(int[] arr, int[][] blocks, int bSize, int l, int r, int x) {
        int count = 0;
        int bl = l / bSize, br = r / bSize;
        if (bl == br) {
            for (int i = l; i <= r; i++) if (arr[i] <= x) count++;
            return count;
        }
        int endFirst = (bl + 1) * bSize - 1;
        for (int i = l; i <= endFirst; i++) if (arr[i] <= x) count++;
        for (int b = bl + 1; b < br; b++) {
            count += upperBoundSorted(blocks[b], x);
        }
        for (int i = br * bSize; i <= r; i++) if (arr[i] <= x) count++;
        return count;
    }

    private int upperBoundSorted(int[] block, int x) {
        int l = 0, r = block.length;
        while (l < r) {
            int m = (l + r) >>> 1;
            if (block[m] <= x) l = m + 1;
            else r = m;
        }
        return l;
    }
}
