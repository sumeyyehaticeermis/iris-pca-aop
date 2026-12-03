package com.group.irispca.service;

import com.group.irispca.annotation.Monitored;
import com.group.irispca.model.IrisRecord;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class DatasetService {

    @Monitored
    public List<IrisRecord> loadDataset() {
        List<IrisRecord> records = new ArrayList<>();
        InputStream input = getClass().getClassLoader().getResourceAsStream("data/iris.csv");

        if (input == null) {
            throw new IllegalStateException("data/iris.csv dosyası bulunamadı.");
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8))) {

            String line = reader.readLine(); // Başlık satırını oku
            if (line == null) {
                throw new IllegalArgumentException("CSV dosyası boş.");
            }

            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] values = line.split(",");
                if (values.length != 5) {
                    throw new IllegalArgumentException(lineNumber + ". satırda 5 sütun bulunamadı.");
                }

                try {
                    double sepalLength = Double.parseDouble(values[0].trim());
                    double sepalWidth = Double.parseDouble(values[1].trim());
                    double petalLength = Double.parseDouble(values[2].trim());
                    double petalWidth = Double.parseDouble(values[3].trim());
                    String species = values[4].trim().toLowerCase();

                    if (!species.equals("setosa") &&
                        !species.equals("versicolor") &&
                        !species.equals("virginica")) {
                        throw new IllegalArgumentException("Bilinmeyen çiçek türü: " + species);
                    }

                    records.add(new IrisRecord(sepalLength, sepalWidth,
                            petalLength, petalWidth, species));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(lineNumber + ". satırdaki ölçümler sayı olmalıdır.", e);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Iris CSV dosyası okunamadı.", e);
        }

        if (records.size() != 150) {
            throw new IllegalStateException("150 kayıt bekleniyordu, bulunan kayıt: " + records.size());
        }
        return records;
    }

    @Monitored
    public void printDatasetSummary(List<IrisRecord> records) {
        if (records == null || records.isEmpty()) {
            throw new IllegalArgumentException("Veri listesi boş olamaz.");
        }

        int setosa = 0;
        int versicolor = 0;
        int virginica = 0;

        for (int i = 0; i < records.size(); i++) {
            String species = records.get(i).getSpecies();
            if (species.equals("setosa")) {
                setosa++;
            } else if (species.equals("versicolor")) {
                versicolor++;
            } else if (species.equals("virginica")) {
                virginica++;
            }
        }

        System.out.println("\n--- IRIS VERI SETI ---");
        System.out.println("Toplam kayıt: " + records.size());
        System.out.println("Setosa: " + setosa);
        System.out.println("Versicolor: " + versicolor);
        System.out.println("Virginica: " + virginica);
        System.out.println("Özellikler: sepal length, sepal width, petal length, petal width");
    }
}
