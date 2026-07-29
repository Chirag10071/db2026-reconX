package com.dbtraining.reconx.service;

import com.dbtraining.reconx.dto.ReconResult;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReconSummaryCollectorTest {

    @Test
    void testReconSummaryCollector_serialAndParallel_match() {
        List<ReconResult> results = new ArrayList<>();
        for (int i = 0; i < 5000; i++) {
            results.add(ReconResult.matched("REF-" + i));
        }
        for (int i = 5000; i < 10000; i++) {
            results.add(ReconResult.breakResult("REF-" + i, "MISMATCH", "Value mismatch"));
        }

        ReconSummary serialSummary = results.stream().collect(new ReconSummaryCollector());
        ReconSummary parallelSummary = results.parallelStream().collect(new ReconSummaryCollector());

        assertThat(serialSummary.total()).isEqualTo(10000);
        assertThat(serialSummary.matched()).isEqualTo(5000);
        assertThat(serialSummary.broken()).isEqualTo(5000);

        assertThat(parallelSummary).isEqualTo(serialSummary);
    }

    @Test
    void testEmptyFactory() {
        ReconSummary empty = ReconSummary.empty();
        assertThat(empty.total()).isEqualTo(0);
        assertThat(empty.matched()).isEqualTo(0);
        assertThat(empty.broken()).isEqualTo(0);
    }
}
