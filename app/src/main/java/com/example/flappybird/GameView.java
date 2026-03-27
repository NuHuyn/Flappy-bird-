package com.example.flappybird;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.ArrayList;
import java.util.Random;

public class GameView extends View {

    Bitmap background, topPipe, bottomPipe, birdImg;
    int pipeGap = 420;
    int distanceBetweenPipes = 1300; // Tăng thêm một chút để AI dễ xử lý
    int pipeVelocity = 16;
    int gravity = 2;

    ArrayList<Integer> pipeX = new ArrayList<>();
    ArrayList<Integer> pipeY = new ArrayList<>();
    private ArrayList<Bird> birdList = new ArrayList<>();
    private final int POPULATION_SIZE = 50;
    private int generation = 1;
    private int score = 0;

    Random random = new Random();
    Paint paint = new Paint();
    int screenWidth, screenHeight;

    public GameView(Context context) {
        super(context);
        background = BitmapFactory.decodeResource(getResources(), R.drawable.background);
        birdImg = BitmapFactory.decodeResource(getResources(), R.drawable.anhnun);
        birdImg = Bitmap.createScaledBitmap(birdImg, 120, 90, false);

        topPipe = BitmapFactory.decodeResource(getResources(), R.drawable.toppipe);
        bottomPipe = BitmapFactory.decodeResource(getResources(), R.drawable.bottompipe);
        topPipe = Bitmap.createScaledBitmap(topPipe, 200, 1500, false);
        bottomPipe = Bitmap.createScaledBitmap(bottomPipe, 200, 1500, false);

        resetGeneration();
    }

    private void resetGeneration() {
        birdList.clear();
        for (int i = 0; i < POPULATION_SIZE; i++) {
            birdList.add(new Bird(200, 600));
        }
        pipeX.clear();
        pipeY.clear();
        for (int i = 0; i < 3; i++) {
            pipeX.add(1200 + i * distanceBetweenPipes);
            pipeY.add(random.nextInt(500) + 150);
        }
        score = 0;
    }

    private void updateGameLogic() {
        boolean allDead = true;
        int closestIdx = getClosestPipeIdx(birdList.get(0));

        for (Bird bird : birdList) {
            if (!bird.isDead) {
                allDead = false;

                // CHUẨN HÓA INPUT
                double distToPipe = (pipeX.get(closestIdx) - bird.x) / 1000.0;
                double gapCenter = pipeY.get(closestIdx) + (pipeGap / 2.0);
                double yDiff = (gapCenter - bird.y) / 1000.0;
                double vel = bird.velocity / 20.0;

                if (bird.brain.predict(distToPipe, yDiff, vel)) {
                    bird.jump();
                }

                bird.update(gravity);

                // KIỂM TRA VA CHẠM VÀ TRỪNG PHẠT
                if (checkCollision(bird)) {
                    bird.isDead = true;
                } else if (bird.y <= 0 || bird.y >= screenHeight) {
                    bird.isDead = true;
                    bird.fitness -= 200; // Phạt nặng nếu đâm trần/đất để tránh học vẹt bay sát mép
                }
            }
        }

        if (allDead) {
            evolve();
            resetGeneration();
            generation++;
        }

        for (int i = 0; i < pipeX.size(); i++) {
            pipeX.set(i, pipeX.get(i) - pipeVelocity);

            if (pipeX.get(i) + 200 < 200 && pipeX.get(i) + 200 > 200 - pipeVelocity) {
                score++;
                for (Bird b : birdList) {
                    if (!b.isDead) b.fitness += 2000; // Thưởng lớn hơn để kích thích học tập
                }
            }

            if (pipeX.get(i) < -200) {
                pipeX.set(i, screenWidth + 500);
                pipeY.set(i, random.nextInt(500) + 150);
            }
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        screenWidth = canvas.getWidth();
        screenHeight = canvas.getHeight();

        for (int i = 0; i < 5; i++) {
            updateGameLogic();
        }

        canvas.drawBitmap(Bitmap.createScaledBitmap(background, screenWidth, screenHeight, false), 0, 0, null);

        for (Bird bird : birdList) {
            if (!bird.isDead) {
                canvas.drawBitmap(birdImg, bird.x, bird.y, paint);
                paint.setColor(Color.RED);
                paint.setStrokeWidth(3);
                int idx = getClosestPipeIdx(bird);
                canvas.drawLine(bird.x + 60, bird.y + 45, pipeX.get(idx), pipeY.get(idx) + pipeGap / 2, paint);
            }
        }

        for (int i = 0; i < pipeX.size(); i++) {
            canvas.drawBitmap(topPipe, pipeX.get(i), pipeY.get(i) - topPipe.getHeight(), paint);
            canvas.drawBitmap(bottomPipe, pipeX.get(i), pipeY.get(i) + pipeGap, paint);
        }

        paint.setColor(Color.WHITE);
        paint.setTextSize(60);
        paint.setFakeBoldText(true);
        canvas.drawText("GEN: " + generation + " (TURBO)", 50, 100, paint);
        canvas.drawText("SCORE: " + score, 50, 170, paint);

        invalidate();
    }

    private int getClosestPipeIdx(Bird b) {
        for (int i = 0; i < pipeX.size(); i++) {
            if (pipeX.get(i) + 200 > b.x) return i;
        }
        return 0;
    }

    private boolean checkCollision(Bird b) {
        int idx = getClosestPipeIdx(b);
        // Hitbox của chim (thu nhỏ lại một chút để AI dễ thở hơn lúc đầu)
        Rect birdRect = new Rect(b.x + 25, b.y + 25, b.x + 95, b.y + 65);
        Rect topRect = new Rect(pipeX.get(idx), 0, pipeX.get(idx) + 200, pipeY.get(idx));
        Rect bottomRect = new Rect(pipeX.get(idx), pipeY.get(idx) + pipeGap, pipeX.get(idx) + 200, screenHeight);

        return Rect.intersects(birdRect, topRect) || Rect.intersects(birdRect, bottomRect);
    }

    private void evolve() {
        Bird bestBird = birdList.get(0);
        for (Bird b : birdList) {
            if (b.fitness > bestBird.fitness) bestBird = b;
        }

        for (Bird b : birdList) {
            if (b != bestBird) {
                b.brain.weights1 = deepCopy(bestBird.brain.weights1);
                b.brain.weights2 = deepCopy(bestBird.brain.weights2);
                b.brain.mutate(); // Đảm bảo hàm mutate() trong NeuralNetwork đủ mạnh
            }
        }
    }

    private double[][] deepCopy(double[][] original) {
        double[][] res = new double[original.length][original[0].length];
        for(int i=0; i<original.length; i++) System.arraycopy(original[i], 0, res[i], 0, original[i].length);
        return res;
    }
}