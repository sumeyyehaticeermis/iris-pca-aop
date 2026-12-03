package com.group.irispca.model;

import java.util.List;


public class PcaResult {

    private final double[][] scores;
    private final double[] explainedVarianceRatios;
    private final List<IrisRecord> records;

    public PcaResult(double[][] scores, double[] explainedVarianceRatios,
                     List<IrisRecord> records) {
        if (scores == null || explainedVarianceRatios == null || records == null) {
            throw new IllegalArgumentException("PCA sonuç bilgileri boş olamaz.");
        }
        this.scores = scores;
        this.explainedVarianceRatios = explainedVarianceRatios;
        this.records = records;
    }

    public double[][] getScores() { return scores; }
    public double[] getExplainedVarianceRatios() { return explainedVarianceRatios; }
    public List<IrisRecord> getRecords() { return records; }
}
