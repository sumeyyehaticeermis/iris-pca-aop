package com.group.irispca.service;

import com.group.irispca.annotation.Monitored;
import com.group.irispca.model.IrisRecord;
import com.group.irispca.model.PcaResult;
import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.MatrixUtils;
import org.apache.commons.math3.linear.RealMatrix;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PcaService implements PcaAnalyzer {

    @Override
    @Monitored
    public PcaResult applyPca(List<IrisRecord> records) {
        if (records == null || records.size() < 2) {
            throw new IllegalArgumentException("PCA için en az iki kayıt gereklidir.");
        }

        int rowCount = records.size();
        int columnCount = 4;
        double[][] data = new double[rowCount][columnCount];
        double[] means = new double[columnCount];
        double[] standardDeviations = new double[columnCount];

        
        for (int i = 0; i < rowCount; i++) {
            double[] features = records.get(i).getFeatures();
            for (int j = 0; j < columnCount; j++) {
                means[j] += features[j];
            }
        }
        for (int j = 0; j < columnCount; j++) {
            means[j] = means[j] / rowCount;
        }

       
        for (int i = 0; i < rowCount; i++) {
            double[] features = records.get(i).getFeatures();
            for (int j = 0; j < columnCount; j++) {
                double difference = features[j] - means[j];
                standardDeviations[j] += difference * difference;
            }
        }
        for (int j = 0; j < columnCount; j++) {
            standardDeviations[j] = Math.sqrt(standardDeviations[j] / (rowCount - 1));
            if (standardDeviations[j] == 0.0) {
                throw new IllegalArgumentException("Bir özelliğin standart sapması sıfır olamaz.");
            }
        }

        
        for (int i = 0; i < rowCount; i++) {
            double[] features = records.get(i).getFeatures();
            for (int j = 0; j < columnCount; j++) {
                data[i][j] = (features[j] - means[j]) / standardDeviations[j];
            }
        }

     
        RealMatrix dataMatrix = MatrixUtils.createRealMatrix(data);
        RealMatrix covariance = dataMatrix.transpose().multiply(dataMatrix)
                .scalarMultiply(1.0 / (rowCount - 1));

        // 5. Kovaryans matrisinin özdeğer ve özvektörlerini bul.
        EigenDecomposition decomposition = new EigenDecomposition(covariance);
        double[] eigenValues = new double[columnCount];
        int[] order = new int[] {0, 1, 2, 3};
        double totalVariance = 0.0;

        for (int i = 0; i < columnCount; i++) {
            eigenValues[i] = decomposition.getRealEigenvalue(i);
            totalVariance += eigenValues[i];
        }
        if (totalVariance <= 0.0) {
            throw new IllegalStateException("Toplam varyans pozitif olmalıdır.");
        }

        
        for (int i = 0; i < columnCount - 1; i++) {
            for (int j = i + 1; j < columnCount; j++) {
                if (eigenValues[order[j]] > eigenValues[order[i]]) {
                    int temporary = order[i];
                    order[i] = order[j];
                    order[j] = temporary;
                }
            }
        }

       
        RealMatrix components = MatrixUtils.createRealMatrix(columnCount, 2);
        double[] varianceRatios = new double[2];
        for (int component = 0; component < 2; component++) {
            int selectedIndex = order[component];
            varianceRatios[component] = eigenValues[selectedIndex] / totalVariance;
            double[] eigenVector = decomposition.getEigenvector(selectedIndex).toArray();
            for (int feature = 0; feature < columnCount; feature++) {
                components.setEntry(feature, component, eigenVector[feature]);
            }
        }

       
        double[][] scores = dataMatrix.multiply(components).getData();
        return new PcaResult(scores, varianceRatios, records);
    }
}
