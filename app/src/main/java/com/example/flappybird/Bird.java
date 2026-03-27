package com.example.flappybird;

import android.graphics.Bitmap;

public class Bird {
    public int x, y, velocity;
    public boolean isDead = false;
    public long fitness = 0; // Đổi sang long để tránh tràn số nếu AI quá giỏi
    public NeuralNetwork brain;

    public Bird(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        this.velocity = 0;
        this.brain = new NeuralNetwork();
    }

    public void update(int gravity) {
        if (isDead) return;

        // THAY ĐỔI: Fitness cơ bản tăng chậm thôi
        // Mục đích là để chim không coi việc "sống dai" là tất cả
        fitness++;

        velocity += gravity;
        y += velocity;

        // Giới hạn vận tốc rơi
        if (velocity > 20) velocity = 20;
    }

    public void jump() {
        if (isDead) return;
        velocity = -18; // Chỉnh nhẹ lực nhảy cho mượt hơn
    }

    // HÀM MỚI: Dùng để phạt khi đâm biên hoặc thưởng khi qua ống
    public void die() {
        isDead = true;
        // Nếu chết vì đâm trần hoặc đất (không phải đâm ống), có thể phạt thêm
        // fitness -= 100;
    }
}