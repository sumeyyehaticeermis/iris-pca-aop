package com.group.irispca.service;

import com.group.irispca.annotation.Monitored;
import com.group.irispca.model.IrisRecord;
import com.group.irispca.model.PcaResult;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
public class VisualizationService {

    @Monitored
    public void saveResults(PcaResult result, Path outputDirectory) {
        if (result == null || outputDirectory == null) {
            throw new IllegalArgumentException("Sonuç ve çıktı klasörü boş olamaz.");
        }
        try {
            Files.createDirectories(outputDirectory);
            saveCsv(result, outputDirectory.resolve("pca_results.csv"));
            saveSvg(result, outputDirectory.resolve("pca_visualization.svg"));
            System.out.println("PCA sonuçları output klasörüne kaydedildi.");
        } catch (IOException e) {
            throw new IllegalStateException("PCA çıktı dosyaları kaydedilemedi.", e);
        }
    }

    private void saveCsv(PcaResult result, Path file) throws IOException {
        StringBuilder content = new StringBuilder();
        content.append("species,PC1,PC2\n");
        double[][] scores = result.getScores();
        List<IrisRecord> records = result.getRecords();

        for (int i = 0; i < scores.length; i++) {
            content.append(records.get(i).getSpecies()).append(',')
                    .append(scores[i][0]).append(',')
                    .append(scores[i][1]).append('\n');
        }
        Files.writeString(file, content.toString(), StandardCharsets.UTF_8);
    }

    private void saveSvg(PcaResult result, Path file) throws IOException {
        double[][] scores = result.getScores();
        List<IrisRecord> records = result.getRecords();
        double minX = scores[0][0];
        double maxX = scores[0][0];
        double minY = scores[0][1];
        double maxY = scores[0][1];

        for (int i = 1; i < scores.length; i++) {
            minX = Math.min(minX, scores[i][0]);
            maxX = Math.max(maxX, scores[i][0]);
            minY = Math.min(minY, scores[i][1]);
            maxY = Math.max(maxY, scores[i][1]);
        }
        if (maxX == minX) maxX = minX + 1.0;
        if (maxY == minY) maxY = minY + 1.0;

        int width = 900;
        int height = 620;
        int left = 85;
        int right = 40;
        int top = 55;
        int bottom = 85;
        int plotWidth = width - left - right;
        int plotHeight = height - top - bottom;

        StringBuilder svg = new StringBuilder();
        svg.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"")
                .append(width).append("\" height=\"").append(height)
                .append("\" viewBox=\"0 0 ").append(width).append(' ').append(height).append("\">\n");
        svg.append("<rect width=\"100%\" height=\"100%\" fill=\"white\"/>\n");
        svg.append("<text x=\"450\" y=\"28\" text-anchor=\"middle\" font-size=\"20\" font-family=\"Arial\">Iris PCA - İlk İki Temel Bileşen</text>\n");
        svg.append("<line x1=\"").append(left).append("\" y1=\"").append(top + plotHeight)
                .append("\" x2=\"").append(left + plotWidth).append("\" y2=\"").append(top + plotHeight)
                .append("\" stroke=\"black\"/>\n");
        svg.append("<line x1=\"").append(left).append("\" y1=\"").append(top)
                .append("\" x2=\"").append(left).append("\" y2=\"").append(top + plotHeight)
                .append("\" stroke=\"black\"/>\n");

        String[] speciesNames = {"setosa", "versicolor", "virginica"};
        String[] colors = {"#e45756", "#4c78a8", "#54a24b"};
        for (int i = 0; i < scores.length; i++) {
            double xValue = left + (scores[i][0] - minX) / (maxX - minX) * plotWidth;
            double yValue = top + plotHeight - (scores[i][1] - minY) / (maxY - minY) * plotHeight;
            String color = colorFor(records.get(i).getSpecies(), speciesNames, colors);
            svg.append("<circle cx=\"").append(String.format(java.util.Locale.US, "%.2f", xValue))
                    .append("\" cy=\"").append(String.format(java.util.Locale.US, "%.2f", yValue))
                    .append("\" r=\"4\" fill=\"").append(color).append("\" opacity=\"0.85\"/>\n");
        }

        svg.append("<text x=\"450\" y=\"585\" text-anchor=\"middle\" font-size=\"14\" font-family=\"Arial\">1. Temel Bileşen (PC1)</text>\n");
        svg.append("<text x=\"20\" y=\"310\" text-anchor=\"middle\" font-size=\"14\" font-family=\"Arial\" transform=\"rotate(-90 20 310)\">2. Temel Bileşen (PC2)</text>\n");

        int legendX = 140;
        for (int i = 0; i < speciesNames.length; i++) {
            svg.append("<circle cx=\"").append(legendX).append("\" cy=\"555\" r=\"5\" fill=\"").append(colors[i]).append("\"/>\n");
            svg.append("<text x=\"").append(legendX + 10).append("\" y=\"560\" font-size=\"12\" font-family=\"Arial\">")
                    .append(speciesNames[i]).append("</text>\n");
            legendX += 170;
        }
        svg.append("</svg>");
        Files.writeString(file, svg.toString(), StandardCharsets.UTF_8);
    }

    private String colorFor(String species, String[] names, String[] colors) {
        for (int i = 0; i < names.length; i++) {
            if (species.equals(names[i])) return colors[i];
        }
        return "#777777";
    }
}
