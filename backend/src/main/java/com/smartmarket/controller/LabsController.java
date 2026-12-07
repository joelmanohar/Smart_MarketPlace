package com.smartmarket.controller;

import com.smartmarket.model.Product;
import com.smartmarket.service.ProductService;
import com.smartmarket.service.labs.Module1Service;
import com.smartmarket.service.labs.Module2Service;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/labs")
public class LabsController {

    private final ProductService productService;
    private final Module1Service m1;
    private final Module2Service m2;

    public LabsController(ProductService productService, Module1Service m1, Module2Service m2) {
        this.productService = productService;
        this.m1 = m1;
        this.m2 = m2;
    }

    private List<Product> seed() {
        return productService.listAll();
    }

    @GetMapping("/s1")
    public Map<String, Object> s1() {
        return m1.runS1Baseline(seed());
    }

    @GetMapping("/s2")
    public Map<String, Object> s2(@RequestParam(defaultValue = "10000") int n) {
        return m1.runS2HardwareBottlenecks(seed(), n);
    }

    @GetMapping("/s3")
    public Map<String, Object> s3(@RequestParam(defaultValue = "16") int appends) {
        return m1.runS3DoublingBuffer(appends);
    }

    @GetMapping("/s4")
    public Map<String, Object> s4(@RequestParam(defaultValue = "4") int bits) {
        return m1.runS4Fingerprints(seed(), bits);
    }

    @GetMapping("/s5")
    public Map<String, Object> s5() {
        return m1.runS5ProfilingOptimisation(seed());
    }

    @GetMapping("/s6")
    public Map<String, Object> s6() {
        return m1.runS6ModelSelection(seed());
    }

    @GetMapping("/s7")
    public Map<String, Object> s7(
            @RequestParam(defaultValue = "3") int dayFrom,
            @RequestParam(defaultValue = "9") int dayTo,
            @RequestParam(defaultValue = "0") int rangeL,
            @RequestParam(defaultValue = "5") int rangeR,
            @RequestParam(defaultValue = "4") int delta) {
        return m2.runS7RangeAnalytics(seed(), dayFrom, dayTo, rangeL, rangeR, delta);
    }

    @GetMapping("/s8")
    public Map<String, Object> s8() {
        return m2.runS8PersistentSnapshots(seed());
    }

    @GetMapping("/s9")
    public Map<String, Object> s9(@RequestParam(defaultValue = "programming") String q) {
        return m2.runS9SuffixArray(seed(), q);
    }

    @GetMapping("/s10")
    public Map<String, Object> s10(@RequestParam(defaultValue = "programming") String q) {
        return m2.runS10SuffixAutomaton(seed(), q);
    }

    @GetMapping("/s11")
    public Map<String, Object> s11() {
        return m2.runS11CategoryTree(seed());
    }

    @GetMapping("/s12")
    public Map<String, Object> s12() {
        return m2.runS12OfflineAndM2(seed());
    }

    @GetMapping("/overview")
    public Map<String, Object> overview() {
        List<Product> s = seed();
        List<Map<String, Object>> sessions = new ArrayList<>();
        sessions.add(summaryRow("S1 · L01_T01", "Computational Models & Baseline Scan", "M1", m1.runS1Baseline(s)));
        sessions.add(summaryRow("S2 · L02_T02", "Hardware Layout (SoA vs AoS) & Branching", "M1", m1.runS2HardwareBottlenecks(s, 10000)));
        sessions.add(summaryRow("S3 · L03_T03", "Amortised Doubling Event Buffer", "M1", m1.runS3DoublingBuffer(16)));
        sessions.add(summaryRow("S4 · L04_T04", "Fingerprints & Collision Verification", "M1", m1.runS4Fingerprints(s, 4)));
        sessions.add(summaryRow("S5 · L05_T05", "Profiling-Driven Pre-Normalized Scan", "M1", m1.runS5ProfilingOptimisation(s)));
        sessions.add(summaryRow("S6 · L06_T06", "Model Selection & Crossover (M1)", "M1", m1.runS6ModelSelection(s)));
        sessions.add(summaryRow("S7 · L07_T07", "Fenwick & Lazy Segment Tree", "M2", m2.runS7RangeAnalytics(s, 3, 9, 0, 5, 4)));
        sessions.add(summaryRow("S8 · L08_T08", "Persistent Path-Copying Snapshots", "M2", m2.runS8PersistentSnapshots(s)));
        sessions.add(summaryRow("S9 · L09_T09", "Suffix Array, Kasai LCP & DC3 Trace", "M2", m2.runS9SuffixArray(s, "programming")));
        sessions.add(summaryRow("S10 · L10_T10", "Suffix Automaton & Clone Trace", "M2", m2.runS10SuffixAutomaton(s, "programming")));
        sessions.add(summaryRow("S11 · L11_T11", "Category Tree HLD & Link-Cut Forest", "M2", m2.runS11CategoryTree(s)));
        sessions.add(summaryRow("S12 · L12_T12", "Mo's Offline & Sorted-Block Sqrt (M2)", "M2", m2.runS12OfflineAndM2(s)));

        long passed = sessions.stream().filter(r -> Boolean.TRUE.equals(r.get("oraclePass"))).count();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("totalSessions", sessions.size());
        out.put("passedCount", passed);
        out.put("allPassed", passed == sessions.size());
        out.put("sessions", sessions);
        return out;
    }

    private Map<String, Object> summaryRow(String id, String title, String milestone, Map<String, Object> res) {
        return Map.of(
                "id", id,
                "title", title,
                "milestone", milestone,
                "oraclePass", Boolean.TRUE.equals(res.get("oraclePass"))
        );
    }
}
