package com.mygdx.game.sprites;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.mygdx.game.MyGdxGame;

import java.util.List;

public class Orc extends Enemy {
    SpriteAnimation orcRunningAnimation, orcAttackingAnimation, orcDyingAnimation, orcIdlingAnimation,
            frozenOrcAnimation, magicOrcRunningAnimation, magicOrcAttackingAnimation,
            magicOrcDyingAnimation, magicOrcIdlingAnimation;

    public Orc(List<Float> dna, int lane, float spawnTime){
        super(dna, Enemy.Lane.values()[lane], spawnTime);
        enemyType = Type.Orc;
        InitializeAnimation();
    }

    @Override
    public void InitializeAnimation() {
        MyGdxGame parentGame = (MyGdxGame) Gdx.app.getApplicationListener();
        AssetManager assetManager = parentGame.getAssetManager();

        orcRunningAnimation = animation(assetManager, "OrcRunning.png", 12);
        orcAttackingAnimation = animation(assetManager, "OrcAttacking.png", 12);
        orcDyingAnimation = animation(assetManager, "OrcDying.png", 15);
        orcIdlingAnimation = animation(assetManager, "OrcIdling.png", 18);
        frozenOrcAnimation = animation(assetManager, "FrozenOrc.png", 1);
        magicOrcRunningAnimation = animation(assetManager, "MagicOrcRunning.png", 12);
        magicOrcAttackingAnimation = animation(assetManager, "MagicOrcAttacking.png", 12);
        magicOrcDyingAnimation = animation(assetManager, "MagicOrcDying.png", 15);
        magicOrcIdlingAnimation = animation(assetManager, "MagicOrcIdling.png", 18);
    }

    protected SpriteAnimation animation(AssetManager assetManager, String fileName, int frameCount) {
        return MyGdxGame.createSpriteAnimation(assetManager, fileName, frameCount,
                0.05f, true, false, 300, 300);
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (state == State.DEATH) {
            return;
        }

        boolean physical = dna.get(3) >= dna.get(4);
        SpriteAnimation currentAnimation;
        if (state == Enemy.State.RUN) {
            currentAnimation = physical ? orcRunningAnimation : magicOrcRunningAnimation;
        } else if (state == Enemy.State.ATTACK) {
            currentAnimation = physical ? orcAttackingAnimation : magicOrcAttackingAnimation;
        } else if (state == Enemy.State.DYING) {
            currentAnimation = physical ? orcDyingAnimation : magicOrcDyingAnimation;
        } else if (state == Enemy.State.IDLE) {
            currentAnimation = physical ? orcIdlingAnimation : magicOrcIdlingAnimation;
        } else {
            currentAnimation = frozenOrcAnimation;
        }

        currentAnimation.draw(batch, X, Y, stateTime, true);
    }
}
