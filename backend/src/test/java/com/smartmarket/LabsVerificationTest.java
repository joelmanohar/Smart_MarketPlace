package com.smartmarket;

import com.smartmarket.model.Category;
import com.smartmarket.model.Product;
import com.smartmarket.service.BaselineSearchService;
import com.smartmarket.service.labs.Module1Service;
import com.smartmarket.service.labs.Module2Service;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LabsVerificationTest {

    private BaselineSearchService baseline;
    private Module1Service m1;
    private Module2Service m2;
    private List<Product> seed20;

    @BeforeEach
    void setup() {
        baseline = new BaselineSearchService();
        m1 = new Module1Service(baseline);
        m2 = new Module2Service();
        seed20 = buildSeed20();
    }

    @Test
    void module1AllSessionsPassOracles() {
        assertTrue((Boolean) m1.runS1Baseline(seed20).get("oraclePass"), "S1 oracle must pass");
        assertTrue((Boolean) m1.runS2HardwareBottlenecks(seed20, 1000).get("oraclePass"), "S2 counts must match");
        assertTrue((Boolean) m1.runS3DoublingBuffer(16).get("oraclePass"), "S3 amortised invariants must hold");
        assertTrue((Boolean) m1.runS4Fingerprints(seed20, 4).get("oraclePass"), "S4 collision verification must prevent false merges");
        assertTrue((Boolean) m1.runS5ProfilingOptimisation(seed20).get("oraclePass"), "S5 optimised scan must match baseline");
        assertTrue((Boolean) m1.runS6ModelSelection(seed20).get("oraclePass"), "S6 indexed lookup must match linear scan");
    }

    @Test
    void module2AllSessionsPassOracles() {
        assertTrue((Boolean) m2.runS7RangeAnalytics(seed20, 3, 9, 0, 5, 4).get("oraclePass"), "S7 Fenwick & LazySegTree must pass");
        assertTrue((Boolean) m2.runS8PersistentSnapshots(seed20).get("oraclePass"), "S8 V0 snapshot must remain intact");
        assertTrue((Boolean) m2.runS9SuffixArray(seed20, "programming").get("oraclePass"), "S9 SA+LCP must match direct scan and reject cross-separator");
        assertTrue((Boolean) m2.runS10SuffixAutomaton(seed20, "programming").get("oraclePass"), "S10 SAM must agree with SA");
        assertTrue((Boolean) m2.runS11CategoryTree(seed20).get("oraclePass"), "S11 HLD & Link-Cut Tree must agree with oracle and reject cycles");
        assertTrue((Boolean) m2.runS12OfflineAndM2(seed20).get("oraclePass"), "S12 Mo's algorithm & sorted-block sqrt must match naive oracles");
    }

    private List<Product> buildSeed20() {
        Object[][] rows = {
                {"P01", "AeroBook Pro 14", "Lightweight aluminium laptop for programming.", Category.LAPTOP, 54990, 12},
                {"P02", "NovaBook Air 13", "Ultra-thin fanless laptop with retina display.", Category.LAPTOP, 58990, 0},
                {"P03", "PixelPhone 8a", "Bright 120Hz display, AI camera.", Category.MOBILE, 42999, 30},
                {"P04", "AeroBook Lite 15.6", "Budget-friendly laptop for office work.", Category.LAPTOP, 38990, 8},
                {"P05", "UltraTab 11", "Compact tablet for notes and reading.", Category.TABLET, 24990, 15},
                {"P06", "AeroBook Pro 16", "Powerful workstation laptop for video editing.", Category.LAPTOP, 89990, 5},
                {"P07", "FitWatch S2", "Fitness tracking, SpO2, heart-rate.", Category.WATCH, 5999, 50},
                {"P08", "NovaBook 14", "Slim Ryzen laptop with fast charging.", Category.LAPTOP, 52990, 0},
                {"P09", "AeroBook Student 14", "Student laptop with extra storage.", Category.LAPTOP, 47990, 20},
                {"P10", "EchoBuds Pro", "Active noise cancellation earbuds.", Category.AUDIO, 2999, 100},
                {"P11", "AeroBook Gaming 15.6", "Gaming laptop with dedicated graphics.", Category.LAPTOP, 74990, 3},
                {"P12", "NovaBook Flex 14", "Convertible touchscreen laptop.", Category.LAPTOP, 59990, 6},
                {"P13", "MechKeys K87", "Hot-swap mechanical keyboard.", Category.ACCESSORY, 3499, 25},
                {"P14", "AeroBook Pro 13", "Compact pro laptop for travel.", Category.LAPTOP, 51490, 9},
                {"P15", "UltraTab Pro 12.4", "Large-screen tablet with 5G.", Category.TABLET, 34990, 11},
                {"P16", "NovaBook Air 13 16GB", "High-memory ultrabook for creative apps.", Category.LAPTOP, 69990, 7},
                {"P17", "PowerBank 20K", "Slim 20000mAh fast charging power bank.", Category.ACCESSORY, 1899, 80},
                {"P18", "AeroBook Lite 14", "Lightweight everyday laptop for college.", Category.LAPTOP, 42490, 14},
                {"P19", "SmartTV 43", "Cinema-grade 4K UHD display.", Category.DISPLAY, 28990, 4},
                {"P20", "NovaBook 15.6", "Large-screen laptop for programming and office.", Category.LAPTOP, 60000, 1},
        };
        List<Product> list = new ArrayList<>();
        for (Object[] r : rows) {
            Product p = new Product();
            p.setId((String) r[0]);
            p.setTitle((String) r[1]);
            p.setDescription((String) r[2]);
            p.setCategory((Category) r[3]);
            p.setPrice(BigDecimal.valueOf((Integer) r[4]));
            p.setStock((Integer) r[5]);
            p.setCondition(Product.Condition.NEW);
            p.setCreatedAt(Instant.now());
            p.setUpdatedAt(Instant.now());
            list.add(p);
        }
        return list;
    }
}
