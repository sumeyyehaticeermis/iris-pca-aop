package com.group.irispca;

import com.group.irispca.aop.MonitoringAspect;
import com.group.irispca.config.AppConfig;
import com.group.irispca.model.IrisRecord;
import com.group.irispca.model.PcaResult;
import com.group.irispca.service.DatasetService;
import com.group.irispca.service.PcaAnalyzer;
import com.group.irispca.service.VisualizationService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.nio.file.Path;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {

            DatasetService datasetService = context.getBean(DatasetService.class);
            PcaAnalyzer pcaAnalyzer = context.getBean(PcaAnalyzer.class);
            VisualizationService visualizationService = context.getBean(VisualizationService.class);
            MonitoringAspect monitoringAspect = context.getBean(MonitoringAspect.class);

            System.out.println("========================================");
            System.out.println("       IRIS PCA + SPRING AOP PROJESI");
            System.out.println("========================================");

            List<IrisRecord> records = datasetService.loadDataset();
            datasetService.printDatasetSummary(records);

            PcaResult result = pcaAnalyzer.applyPca(records);
            double[] ratios = result.getExplainedVarianceRatios();
            double totalRatio = ratios[0] + ratios[1];

            System.out.printf("\nPC1 açıklanan varyans: %.2f%%%n", ratios[0] * 100);
            System.out.printf("PC2 açıklanan varyans: %.2f%%%n", ratios[1] * 100);
            System.out.printf("Toplam açıklanan varyans: %.2f%%%n", totalRatio * 100);

            Path outputDirectory = Path.of("output");
            visualizationService.saveResults(result, outputDirectory);
            monitoringAspect.saveMetrics(outputDirectory.resolve("performance_metrics.csv"));

            System.out.println("\nİşlem tamamlandı.");
            System.out.println("Grafik: output/pca_visualization.svg");
            System.out.println("PCA verileri: output/pca_results.csv");
            System.out.println("Performans: output/performance_metrics.csv");
            System.out.println("Loglar: logs/application.log");
        } catch (Exception e) {
            System.err.println("Proje çalışırken hata oluştu: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
