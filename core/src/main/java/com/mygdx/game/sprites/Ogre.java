package com.mygdx.game.sprites;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.mygdx.game.MyGdxGame;

import java.util.List;

public class Ogre extends Enemy {
    private static final int HP_REGEN = 10;
    private static final float REGEN_COOLDOWN = 5f;

    private float regenCooldown = REGEN_COOLDOWN;

    SpriteAnimation ogreRunningAnimation, ogreAttackingAnimation, ogreDyingAnimation, ogreIdlingAnimation,
            frozenOgreAnimation, magicOgreRunningAnimation, magicOgreAttackingAnimation,
            magicOgreDyingAnimation, magicOgreIdlingAnimation;

    public Ogre(List<Float> dna, int lane, float spawnTime) {
        super(dna, Enemy.Lane.values()[lane], spawnTime);
        enemyType = Type.Ogre;
        InitializeAnimation();
    }

    @Override
    public void InitializeAnimation() {
        MyGdxGame parentGame = (MyGdxGame) Gdx.app.getApplicationListener();
        AssetManager assetManager = parentGame.getAssetManager();

        ogreRunningAnimation = animation(assetManager, "OgreRunning.png", 12);
        ogreAttackingAnimation = animation(assetManager, "OgreAttacking.png", 11);
        ogreDyingAnimation = animation(assetManager, "OgreDying.png", 15);
        ogreIdlingAnimation = animation(assetManager, "OgreIdling.png", 18);
        frozenOgreAnimation = animation(assetManager, "FrozenOgre.png", 1);
        magicOgreRunningAnimation = animation(assetManager, "MagicOgreRunning.png", 12);
        magicOgreAttackingAnimation = animation(assetManager, "MagicOgreAttacking.png", 11);
        magicOgreDyingAnimation = animation(assetManager, "MagicOgreDying.png", 15);
        magicOgreIdlingAnimation = animation(assetManager, "MagicOgreIdling.png", 18);
    }

    private SpriteAnimation animation(AssetManager assetManager, String fileName, int frameCount) {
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
            currentAnimation = physical ? ogreRunningAnimation : magicOgreRunningAnimation;
        } else if (state == Enemy.State.ATTACK) {
            currentAnimation = physical ? ogreAttackingAnimation : magicOgreAttackingAnimation;
        } else if (state == Enemy.State.DYING) {
            currentAnimation = physical ? ogreDyingAnimation : magicOgreDyingAnimation;
        } else if (state == Enemy.State.IDLE) {
            currentAnimation = physical ? ogreIdlingAnimation : magicOgreIdlingAnimation;
        } else {
            currentAnimation = frozenOgreAnimation;
        }

        currentAnimation.draw(batch, X, Y, stateTime, true);
    }

    @Override
    public void update() {
        super.update();

        regenCooldown -= Gdx.graphics.getDeltaTime();
        if (regenCooldown <= 0 && state != State.DEATH && HP < maxHP) {
            HP = Math.min(maxHP, HP + HP_REGEN);
            regenCooldown = REGEN_COOLDOWN;
        }
    }
}
