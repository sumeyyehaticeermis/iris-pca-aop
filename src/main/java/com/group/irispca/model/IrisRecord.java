package com.group.irispca.model;

public class IrisRecord {

    private double sepalLength;
    private double sepalWidth;
    private double petalLength;
    private double petalWidth;
    private String species;

    public IrisRecord(double sepalLength, double sepalWidth,
                      double petalLength, double petalWidth,
                      String species) {
        setSepalLength(sepalLength);
        setSepalWidth(sepalWidth);
        setPetalLength(petalLength);
        setPetalWidth(petalWidth);
        setSpecies(species);
    }

    public double getSepalLength() { return sepalLength; }
    public double getSepalWidth() { return sepalWidth; }
    public double getPetalLength() { return petalLength; }
    public double getPetalWidth() { return petalWidth; }
    public String getSpecies() { return species; }

    public void setSepalLength(double value) {
        checkPositive(value, "Sepal length");
        this.sepalLength = value;
    }

    public void setSepalWidth(double value) {
        checkPositive(value, "Sepal width");
        this.sepalWidth = value;
    }

    public void setPetalLength(double value) {
        checkPositive(value, "Petal length");
        this.petalLength = value;
    }

    public void setPetalWidth(double value) {
        checkPositive(value, "Petal width");
        this.petalWidth = value;
    }

    public void setSpecies(String species) {
        if (species == null || species.trim().isEmpty()) {
            throw new IllegalArgumentException("Çiçek türü boş olamaz.");
        }
        this.species = species.trim().toLowerCase();
    }

    public double[] getFeatures() {
        return new double[] { sepalLength, sepalWidth, petalLength, petalWidth };
    }

    private void checkPositive(double value, String fieldName) {
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException(fieldName + " pozitif ve geçerli olmalıdır.");
        }
    }

    @Override
    public String toString() {
        return "IrisRecord{" +
                "sepalLength=" + sepalLength +
                ", sepalWidth=" + sepalWidth +
                ", petalLength=" + petalLength +
                ", petalWidth=" + petalWidth +
                ", species='" + species + '\'' +
                '}';
    }
}
