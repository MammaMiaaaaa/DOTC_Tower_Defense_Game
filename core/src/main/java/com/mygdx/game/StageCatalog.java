package com.mygdx.game;

import com.mygdx.game.sprites.Enemy;

public final class StageCatalog {
    private StageCatalog() {
    }

    public static int populate(int stageNumber, Stages stage) {
        // init musuh
        switch (stageNumber) {
            case 0:
                // case survival
                // enemy awal
                stage.addOrc(1, Enemy.Lane.TWO);
                stage.addOrc(3, Enemy.Lane.ONE);
                stage.addOgre(10, Enemy.Lane.FOUR);
                stage.addOgre(8.5f, Enemy.Lane.FOUR);
                stage.addGoblin(30, Enemy.Lane.ONE);
                stage.addGoblin(12, Enemy.Lane.THREE);

                stage.addOrc(8, Enemy.Lane.TWO);
                stage.addOrc(9, Enemy.Lane.ONE);
                stage.addOgre(12, Enemy.Lane.THREE);
                stage.addOgre(9.5f, Enemy.Lane.FOUR);
                stage.addGoblin(20, Enemy.Lane.ONE);
                stage.addGoblin(22, Enemy.Lane.THREE);

                return 12;
            case 1:
                stage.addOrc(1, Enemy.Lane.TWO);
                stage.addOrc(5, Enemy.Lane.THREE);
                stage.addOrc(10, Enemy.Lane.ONE);
                stage.addOrc(15, Enemy.Lane.FOUR);
                stage.addOrc(20, Enemy.Lane.ONE);
                stage.addOrc(25, Enemy.Lane.FOUR);
                stage.addOrc(30, Enemy.Lane.THREE);
                stage.addOrc(35, Enemy.Lane.TWO);
                stage.addOrc(40, Enemy.Lane.FOUR);
                stage.addOrc(45, Enemy.Lane.ONE);
                stage.addOrc(50, Enemy.Lane.THREE);
                stage.addOrc(55, Enemy.Lane.FOUR);
                return 0;
            case 2:
                stage.addOrc(1, Enemy.Lane.THREE);
                stage.addOgre(5, Enemy.Lane.ONE);
                stage.addOgre(10, Enemy.Lane.FOUR);
                stage.addOrc(15, Enemy.Lane.TWO);
                stage.addWave(Enemy.Type.Orc, 2, 20f, 1f, 2);
                stage.addOgre(25, Enemy.Lane.FOUR);
                stage.addOgre(30, Enemy.Lane.ONE);
                stage.addOrc(35, Enemy.Lane.THREE);
                stage.addOgre(40, Enemy.Lane.TWO);
                stage.addOgre(45, Enemy.Lane.FOUR);
                stage.addWave(Enemy.Type.Orc, 4, 50f, 1f, 1);
                return 0;
            case 3:
                stage.addOrc(1, Enemy.Lane.ONE);
                stage.addOgre(5, Enemy.Lane.THREE);
                stage.addOrc(10, Enemy.Lane.FOUR);
                stage.addOrc(15, Enemy.Lane.TWO);
                stage.addGoblin(20, Enemy.Lane.THREE);
                stage.addWave(Enemy.Type.Ogre, 3, 25, 1f, 2);
                stage.addGoblin(30, Enemy.Lane.ONE);
                stage.addOrc(35, Enemy.Lane.THREE);
                stage.addOgre(40, Enemy.Lane.FOUR);
                stage.addOgre(45, Enemy.Lane.TWO);
                stage.addWave(Enemy.Type.Orc, 3, 50, 1f, 1);
                stage.addGoblin(55, Enemy.Lane.ONE);
                stage.addWave(Enemy.Type.Goblin, 4, 58, 1f, 1);
                return 0;
            case 4:
                stage.addOrc(1, Enemy.Lane.FOUR);
                stage.addOgre(5, Enemy.Lane.THREE);
                stage.addOgre(10, Enemy.Lane.TWO);
                stage.addGoblin(15, Enemy.Lane.ONE);
                stage.addWave(Enemy.Type.Ogre, 2, 17, 1f, 3);
                stage.addWave(Enemy.Type.Ogre, 3, 20, 1f, 1);
                stage.addOrc(25, Enemy.Lane.ONE);
                stage.addOgre(30, Enemy.Lane.TWO);
                stage.addWave(Enemy.Type.Orc, 3, 35, 1f, 2);
                stage.addWave(Enemy.Type.Ogre, 4, 42, 1f, 1);
                stage.addOgre(45, Enemy.Lane.FOUR);
                stage.addGoblin(50, Enemy.Lane.TWO);
                return 0;
            case 5:
                stage.addOgre(1, Enemy.Lane.THREE);
                stage.addOgre(5, Enemy.Lane.TWO);
                stage.addGoblin(10, Enemy.Lane.ONE);
                stage.addOrc(15, Enemy.Lane.FOUR);
                stage.addOgre(17, Enemy.Lane.FOUR);
                stage.addWave(Enemy.Type.Ogre, 4, 20, 1f, 1);
                stage.addGoblin(29, Enemy.Lane.ONE);
                stage.addOrc(30, Enemy.Lane.TWO);
                stage.addOgre(35, Enemy.Lane.THREE);
                stage.addWave(Enemy.Type.Orc, 4, 40, 1f, 1);
                stage.addGoblin(47, Enemy.Lane.FOUR);
                stage.addGoblin(50, Enemy.Lane.ONE);
                stage.addWave(Enemy.Type.Ogre, 2, 52, 1f, 3);
                stage.addWave(Enemy.Type.Goblin, 4, 56, 1f, 1);
                stage.addGoblin(62, Enemy.Lane.ONE);
                stage.addOrc(65, Enemy.Lane.TWO);
                stage.addOgre(67, Enemy.Lane.THREE);
                return 0;
            case 6:
                stage.addWave(Enemy.Type.Orc, 3, 1, 1f, 2);
                stage.addOrc(7, Enemy.Lane.ONE);
                stage.addOgre(10, Enemy.Lane.THREE);
                stage.addOrc(15, Enemy.Lane.FOUR);
                stage.addGoblin(20, Enemy.Lane.TWO);
                stage.addWave(Enemy.Type.Ogre, 2, 25, 1f, 3);
                stage.addWave(Enemy.Type.Goblin, 3, 30, 1f, 1);
                stage.addGoblin(38, Enemy.Lane.FOUR);
                stage.addGoblin(40, Enemy.Lane.TWO);
                stage.addOgre(45, Enemy.Lane.ONE);
                stage.addOgre(50, Enemy.Lane.THREE);
                stage.addWave(Enemy.Type.Ogre, 3, 53, 1f, 2);
                stage.addWave(Enemy.Type.Goblin, 4, 59, 1f, 1);
                stage.addOgre(67, Enemy.Lane.THREE);
                stage.addOrc(70, Enemy.Lane.ONE);
                return 0;
            case 7:
                stage.addOrc(1, Enemy.Lane.FOUR);
                stage.addOrc(5, Enemy.Lane.TWO);
                stage.addOgre(10, Enemy.Lane.ONE);
                stage.addWave(Enemy.Type.Goblin, 4, 15, 1f, 1);
                stage.addGoblin(20, Enemy.Lane.FOUR);
                stage.addGoblin(25, Enemy.Lane.TWO);
                stage.addOgre(30, Enemy.Lane.THREE);
                stage.addOgre(35, Enemy.Lane.ONE);
                stage.addGoblin(40, Enemy.Lane.FOUR);
                stage.addGoblin(45, Enemy.Lane.TWO);
                stage.addWave(Enemy.Type.Ogre, 3, 50, 1f, 2);
                stage.addWave(Enemy.Type.Goblin, 3, 55, 1f, 2);
                stage.addGoblin(60, Enemy.Lane.TWO);
                stage.addGoblin(65, Enemy.Lane.THREE);
                stage.addOgre(70, Enemy.Lane.ONE);
                stage.addOgre(75, Enemy.Lane.FOUR);
                stage.addWave(Enemy.Type.Ogre, 2, 80, 1f, 3);
                stage.addWave(Enemy.Type.Goblin, 3, 85, 1f, 2);
                stage.addWave(Enemy.Type.Goblin, 4, 92, 1f, 1);
                stage.addOrc(98, Enemy.Lane.FOUR);
                stage.addOgre(101, Enemy.Lane.ONE);
                return 0;
            case 8:
                stage.addWave(Enemy.Type.Goblin, 4, 1, 0f, 1);
                stage.addGoblin(10, Enemy.Lane.THREE);
                stage.addGoblin(15, Enemy.Lane.ONE);
                stage.addOgre(18, Enemy.Lane.TWO);
                stage.addOgre(20, Enemy.Lane.FOUR);
                stage.addWave(Enemy.Type.Goblin, 4, 25, 0.5f, 1);
                stage.addWave(Enemy.Type.Ogre, 4, 33, 0.5f, 1);
                stage.addWave(Enemy.Type.Goblin, 3, 39, 0.5f, 2);
                stage.addOrc(45, Enemy.Lane.ONE);
                stage.addOrc(50, Enemy.Lane.TWO);
                stage.addOgre(54, Enemy.Lane.THREE);
                stage.addOgre(57, Enemy.Lane.FOUR);
                stage.addGoblin(60, Enemy.Lane.THREE);
                stage.addGoblin(65, Enemy.Lane.ONE);
                stage.addGoblin(67, Enemy.Lane.TWO);
                stage.addGoblin(70, Enemy.Lane.FOUR);
                stage.addWave(Enemy.Type.Orc, 4, 73, 0f, 1);
                stage.addWave(Enemy.Type.Ogre, 4, 81, 0f, 1);
                stage.addWave(Enemy.Type.Goblin, 4, 91, 0f, 1);
                stage.addOgre(95, Enemy.Lane.THREE);
                stage.addGoblin(98, Enemy.Lane.ONE);
                stage.addWave(Enemy.Type.Goblin, 3, 100, 0f, 1);
                stage.addWave(Enemy.Type.Orc, 4, 106, 0f, 1);
                stage.addWave(Enemy.Type.Orc, 2, 113, 0f, 2);
                return 0;
        }
        return 0;
    }
}
