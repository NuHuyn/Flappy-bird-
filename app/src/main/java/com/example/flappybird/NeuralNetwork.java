package com.example.flappybird;

import java.util.Random;

public class NeuralNetwork {
    // 3 đầu vào: Khoảng cách X, Chênh lệch Y, Vận tốc
    // 6 nơ-ron lớp ẩn
    // 1 đầu ra
    public double[][] weights1 = new double[3][6];
    public double[] bias1 = new double[6]; // Thêm Bias lớp ẩn
    public double[][] weights2 = new double[6][1];
    public double bias2; // Thêm Bias lớp đầu ra

    private Random random = new Random();

    public NeuralNetwork() {
        randomize();
    }

    private void randomize() {
        // Khởi tạo trọng số
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 6; j++) weights1[i][j] = random.nextGaussian();
        }
        for (int i = 0; i < 6; i++) {
            weights2[i][0] = random.nextGaussian();
            bias1[i] = random.nextGaussian();
        }
        bias2 = random.nextGaussian();
    }

    // Hàm ReLU giúp học nhanh hơn Sigmoid ở các lớp ẩn
    private double relu(double x) {
        return Math.max(0, x);
    }

    private double sigmoid(double x) {
        return 1 / (1 + Math.exp(-x));
    }

    public boolean predict(double distToPipe, double yDiff, double velocity) {
        // Input đã được chuẩn hóa (Normalization)
        double[] inputs = {distToPipe, yDiff, velocity};
        double[] hidden = new double[6];

        // Tính lớp ẩn (Dùng ReLU)
        for (int j = 0; j < 6; j++) {
            double sum = bias1[j];
            for (int i = 0; i < 3; i++) {
                sum += inputs[i] * weights1[i][j];
            }
            hidden[j] = relu(sum);
        }

        // Tính đầu ra (Dùng Sigmoid)
        double output = bias2;
        for (int j = 0; j < 6; j++) {
            output += hidden[j] * weights2[j][0];
        }

        return sigmoid(output) > 0.5;
    }

    public void mutate() {
        mutateMatrix(weights1);
        mutateArray(bias1);
        mutateMatrix(weights2);
        // Đột biến bias đầu ra
        if (random.nextDouble() < 0.2) bias2 += random.nextGaussian() * 0.5;
    }

    private void mutateMatrix(double[][] matrix) {
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                if (random.nextDouble() < 0.2) { // 20% đột biến
                    if (random.nextDouble() < 0.1) {
                        matrix[i][j] = random.nextGaussian(); // Thay thế hoàn toàn
                    } else {
                        matrix[i][j] += random.nextGaussian() * 0.4; // Chỉnh sửa nhẹ
                    }
                }
            }
        }
    }

    private void mutateArray(double[] array) {
        for (int i = 0; i < array.length; i++) {
            if (random.nextDouble() < 0.2) {
                array[i] += random.nextGaussian() * 0.4;
            }
        }
    }
}