package com.mygdx.game.sprites;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.mygdx.game.MyGdxGame;

import java.util.List;

public class Goblin extends Enemy {
    private static final int BONUS_SPEED = 100;
    private static final int BONUS_SPEED_THRESHOLD = 175;

    private boolean bonusSpeedApplied = false;

    SpriteAnimation goblinRunningAnimation, goblinAttackingAnimation, goblinDyingAnimation, goblinIdlingAnimation,
            frozenGoblinAnimation, magicGoblinRunningAnimation, magicGoblinAttackingAnimation,
            magicGoblinDyingAnimation, magicGoblinIdlingAnimation;

    public Goblin(List<Float> dna, int lane, float spawnTime){
        super(dna, Enemy.Lane.values()[lane], spawnTime);
        attackCooldown = 3;
        enemyType = Type.Goblin;
        InitializeAnimation();
    }

    @Override
    public void InitializeAnimation() {
        MyGdxGame parentGame = (MyGdxGame) Gdx.app.getApplicationListener();
        AssetManager assetManager = parentGame.getAssetManager();

        goblinRunningAnimation = animation(assetManager, "GoblinRunning.png", 12);
        goblinAttackingAnimation = animation(assetManager, "GoblinAttacking.png", 12);
        goblinDyingAnimation = animation(assetManager, "GoblinDying.png", 15);
        goblinIdlingAnimation = animation(assetManager, "GoblinIdling.png", 18);
        frozenGoblinAnimation = animation(assetManager, "FrozenGoblin.png", 1);
        magicGoblinRunningAnimation = animation(assetManager, "MagicGoblinRunning.png", 12);
        magicGoblinAttackingAnimation = animation(assetManager, "MagicGoblinAttacking.png", 12);
        magicGoblinDyingAnimation = animation(assetManager, "MagicGoblinDying.png", 15);
        magicGoblinIdlingAnimation = animation(assetManager, "MagicGoblinIdling.png", 18);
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
            currentAnimation = physical ? goblinRunningAnimation : magicGoblinRunningAnimation;
        } else if (state == Enemy.State.ATTACK) {
            currentAnimation = physical ? goblinAttackingAnimation : magicGoblinAttackingAnimation;
        } else if (state == Enemy.State.DYING) {
            currentAnimation = physical ? goblinDyingAnimation : magicGoblinDyingAnimation;
        } else if (state == Enemy.State.IDLE) {
            currentAnimation = physical ? goblinIdlingAnimation : magicGoblinIdlingAnimation;
        } else {
            currentAnimation = frozenGoblinAnimation;
        }

        currentAnimation.draw(batch, X, Y, stateTime, true);
    }

    @Override
    public void update() {
        super.update();
        if (!bonusSpeedApplied && HP <= maxHP / 2 && Speed < BONUS_SPEED_THRESHOLD) {
            Speed += BONUS_SPEED;
            bonusSpeedApplied = true;
        }
    }
}
