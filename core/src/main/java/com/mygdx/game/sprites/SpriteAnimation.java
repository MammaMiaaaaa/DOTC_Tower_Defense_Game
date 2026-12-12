package com.mygdx.game.sprites;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class SpriteAnimation {
    private final Animation<TextureRegion> animation;
    private final float offsetX;
    private final float offsetY;
    private final float drawWidth;
    private final float drawHeight;

    public SpriteAnimation(Animation<TextureRegion> animation,
                           float cropX, float cropY, float cropWidth, float cropHeight,
                           float originalWidth, float originalHeight,
                           float targetWidth, float targetHeight) {
        this.animation = animation;
        float scaleX = targetWidth / originalWidth;
        float scaleY = targetHeight / originalHeight;
        this.offsetX = cropX * scaleX;
        this.offsetY = cropY * scaleY;
        this.drawWidth = cropWidth * scaleX;
        this.drawHeight = cropHeight * scaleY;
    }

    public void draw(SpriteBatch batch, float x, float y, float stateTime, boolean looping) {
        TextureRegion frame = animation.getKeyFrame(stateTime, looping);
        batch.draw(frame, x + offsetX, y + offsetY, drawWidth, drawHeight);
    }
}
