package com.example.flappybird;

import android.content.Context;
import android.graphics.*;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Random;

public class GameView extends View {

    Bitmap background;
    Bitmap[] birds;
    Bitmap topPipe, bottomPipe;

    int birdX, birdY;
    int velocity = 0;
    int gravity = 1;

    int frame = 0;

    ArrayList<Integer> pipeX = new ArrayList<>();
    ArrayList<Integer> pipeY = new ArrayList<>();

    int pipeGap = 990;
    int pipeVelocity = 8;

    Random random;
    Paint paint;

    int screenWidth, screenHeight;

    boolean gameOver = false;
    boolean gameStarted = true; // 👉 auto start luôn

    int score = 0;
    boolean[] passedPipe = new boolean[3];

    // 👉 AI bật/tắt
    boolean aiEnabled = true;

    public GameView(Context context) {
        super(context);

        background = BitmapFactory.decodeResource(getResources(), R.drawable.background);

        birds = new Bitmap[4];
        birds[0] = BitmapFactory.decodeResource(getResources(), R.drawable.anhnun);
        birds[1] = BitmapFactory.decodeResource(getResources(), R.drawable.anhnun);
        birds[2] = BitmapFactory.decodeResource(getResources(), R.drawable.anhnun);
        birds[3] = BitmapFactory.decodeResource(getResources(), R.drawable.anhnun);

        topPipe = BitmapFactory.decodeResource(getResources(), R.drawable.toppipe);
        bottomPipe = BitmapFactory.decodeResource(getResources(), R.drawable.bottompipe);

        // Scale
        for (int i = 0; i < 4; i++) {
            birds[i] = Bitmap.createScaledBitmap(birds[i], 170, 160, false);
        }

        topPipe = Bitmap.createScaledBitmap(topPipe, 200, 800, false);
        bottomPipe = Bitmap.createScaledBitmap(bottomPipe, 200, 800, false);

        random = new Random();
        paint = new Paint();

        for (int i = 0; i < 3; i++) {
            pipeX.add(1500 + i * 800);
            pipeY.add(random.nextInt(500) + 200);
            passedPipe[i] = false;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        screenWidth = canvas.getWidth();
        screenHeight = canvas.getHeight();

        Bitmap scaledBg = Bitmap.createScaledBitmap(background, screenWidth, screenHeight, false);
        canvas.drawBitmap(scaledBg, 0, 0, null);

        // init bird
        if (birdY == 0) {
            birdX = screenWidth / 4;
            birdY = screenHeight / 2;
        }

        // 👉 GAME LOGIC
        if (!gameOver) {

            // 👉 AI điều khiển
            if (aiEnabled) {
                updateAI();
            }

            velocity += gravity;
            birdY += velocity;

            if (velocity > 20) velocity = 20;
        }

        // draw bird
        canvas.drawBitmap(birds[frame], birdX, birdY, paint);
        frame = (frame + 1) % 4;

        // pipes
        for (int i = 0; i < pipeX.size(); i++) {

            if (!gameOver) {
                pipeX.set(i, pipeX.get(i) - pipeVelocity);
            }

            canvas.drawBitmap(topPipe,
                    pipeX.get(i),
                    pipeY.get(i) - topPipe.getHeight(),
                    paint);

            canvas.drawBitmap(bottomPipe,
                    pipeX.get(i),
                    pipeY.get(i) + pipeGap,
                    paint);

            // reset pipe
            if (pipeX.get(i) < -topPipe.getWidth()) {
                pipeX.set(i, screenWidth + 500);
                pipeY.set(i, random.nextInt(500) + 200);
                passedPipe[i] = false;
            }

            // score
            if (!passedPipe[i] && pipeX.get(i) < birdX) {
                score++;
                passedPipe[i] = true;
            }

            // collision
            Rect birdRect = new Rect(
                    birdX,
                    birdY,
                    birdX + birds[0].getWidth(),
                    birdY + birds[0].getHeight()
            );

            Rect topRect = new Rect(
                    pipeX.get(i),
                    pipeY.get(i) - topPipe.getHeight(),
                    pipeX.get(i) + topPipe.getWidth(),
                    pipeY.get(i)
            );

            Rect bottomRect = new Rect(
                    pipeX.get(i),
                    pipeY.get(i) + pipeGap,
                    pipeX.get(i) + bottomPipe.getWidth(),
                    pipeY.get(i) + pipeGap + bottomPipe.getHeight()
            );

            if (Rect.intersects(birdRect, topRect) ||
                    Rect.intersects(birdRect, bottomRect)) {
                gameOver = true;
            }
        }

        // limit
        if (birdY < 0) birdY = 0;

        if (birdY > screenHeight - birds[0].getHeight()) {
            gameOver = true;
        }

        // score
        paint.setTextSize(80);
        paint.setColor(Color.WHITE);
        canvas.drawText("Score: " + score, 50, 100, paint);

        // game over
        if (gameOver) {
            paint.setTextSize(100);
            canvas.drawText("AI LOST 😅", 100, screenHeight / 2, paint);
        }

        invalidate();
    }

    // 🧠 AI FUNCTION
    private void updateAI() {

        int closestPipe = 0;
        int minDistance = Integer.MAX_VALUE;

        for (int i = 0; i < pipeX.size(); i++) {
            int distance = pipeX.get(i) - birdX;

            if (distance > 0 && distance < minDistance) {
                minDistance = distance;
                closestPipe = i;
            }
        }

        int pipeCenter = pipeY.get(closestPipe) + pipeGap / 2;

        // 🔥 DỰ ĐOÁN vị trí tương lai của chim
        int futureBirdY = birdY + velocity * 10;

        // 🔥 buffer tránh mép ống
        int safeMargin = 100;

        // 👉 nếu sắp rơi xuống dưới khe → nhảy sớm
        if (futureBirdY > pipeCenter + safeMargin) {
            velocity = -20;
        }

        // 👉 nếu quá cao → không nhảy
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        // 👉 tắt điều khiển tay khi dùng AI
        if (aiEnabled) return true;

        if (gameOver) {
            gameOver = false;
            velocity = 0;
            score = 0;
            birdY = screenHeight / 2;

            for (int i = 0; i < 3; i++) {
                pipeX.set(i, 1500 + i * 800);
                pipeY.set(i, random.nextInt(500) + 200);
                passedPipe[i] = false;
            }
        } else {
            velocity = -20;
        }

        return true;
    }
}