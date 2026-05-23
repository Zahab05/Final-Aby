package com.finalaby.client.combat;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class ParrySystem {
    private boolean active = false;
    private float innerRadius = 30f;
    private float outerRadius = 150f;
    private float startRadius = 150f;
    private float shrinkSpeed = 100f;
    
    private int totalHits;
    private int currentHitCount;
    private int successfulParries;
    private boolean isPerfectCounterValid = true;

    private float x = 400f;
    private float y = 300f;

    private boolean finished = false;

    public void startSequence(int hits, float shrinkSpd, float posX, float posY) {
        this.totalHits = hits;
        this.shrinkSpeed = shrinkSpd;
        this.currentHitCount = 0;
        this.successfulParries = 0;
        this.isPerfectCounterValid = true;
        this.active = true;
        this.finished = false;
        this.x = posX;
        this.y = posY;
        resetCircle();
    }

    private void resetCircle() {
        outerRadius = startRadius;
    }

    public void update(float dt) {
        if (!active) return;

        outerRadius -= shrinkSpeed * dt;

        if (outerRadius < innerRadius - 10f) { // Missed completely (too late)
            currentHitCount++;
            isPerfectCounterValid = false; 
            if (currentHitCount >= totalHits) {
                active = false;
                finished = true;
            } else {
                resetCircle();
            }
        }
    }

    public void handleInput() {
        if (!active) return;
        
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            float diff = Math.abs(outerRadius - innerRadius);
            if (diff < 15f) { // Perfect Timing!
                successfulParries++;
            } else { // Missed or Too Early
                isPerfectCounterValid = false;
            }
            
            currentHitCount++;
            if (currentHitCount >= totalHits) {
                active = false;
                finished = true;
            } else {
                resetCircle();
            }
        }
    }

    public void render(ShapeRenderer sr) {
        if (!active) return;

        Gdx.gl.glEnable(Gdx.gl.GL_BLEND);
        Gdx.gl.glBlendFunc(Gdx.gl.GL_SRC_ALPHA, Gdx.gl.GL_ONE_MINUS_SRC_ALPHA);
        
        sr.begin(ShapeRenderer.ShapeType.Line);
        
        sr.setColor(Color.GREEN);
        sr.circle(x, y, innerRadius);

        sr.setColor(Color.WHITE);
        sr.circle(x, y, outerRadius);

        sr.end();
        Gdx.gl.glDisable(Gdx.gl.GL_BLEND);
    }

    public boolean isActive() { return active; }
    public boolean isFinished() { return finished; }
    public boolean canCounterAttack() { return isPerfectCounterValid && successfulParries == totalHits && totalHits > 0; }
    public int getSuccessfulParries() { return successfulParries; }
    public void resetFinish() { finished = false; }
}
