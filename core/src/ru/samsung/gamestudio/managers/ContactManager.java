package ru.samsung.gamestudio.managers;

import com.badlogic.gdx.physics.box2d.*;
import ru.samsung.gamestudio.GameSettings;
import ru.samsung.gamestudio.objects.BulletObject;
import ru.samsung.gamestudio.objects.GameObject;
import ru.samsung.gamestudio.objects.TrashObject;

public class ContactManager {

    World world;

    public ContactManager(World world) {
        this.world = world;

        world.setContactListener(new ContactListener() {
            @Override
            public void beginContact(Contact contact) {

                Fixture fixA = contact.getFixtureA();
                Fixture fixB = contact.getFixtureB();

                Object dataA = fixA.getUserData();
                Object dataB = fixB.getUserData();
                if (!(dataA instanceof GameObject) || !(dataB instanceof GameObject)) {
                    return;
                }

                int cDef = fixA.getFilterData().categoryBits;
                int cDef2 = fixB.getFilterData().categoryBits;

                boolean validPair =
                        (cDef == GameSettings.TRASH_BIT && cDef2 == GameSettings.BULLET_BIT) ||
                                (cDef2 == GameSettings.TRASH_BIT && cDef == GameSettings.BULLET_BIT) ||
                                (cDef == GameSettings.TRASH_BIT && cDef2 == GameSettings.SHIP_BIT) ||
                                (cDef2 == GameSettings.TRASH_BIT && cDef == GameSettings.SHIP_BIT);

                if (!validPair) {
                    return;
                }

                GameObject objA = (GameObject) dataA;
                GameObject objB = (GameObject) dataB;

                if (objA instanceof TrashObject && !((TrashObject) objA).isAlive()) return;
                if (objB instanceof TrashObject && !((TrashObject) objB).isAlive()) return;
                if (objA instanceof BulletObject && ((BulletObject) objA).wasHit) return;
                if (objB instanceof BulletObject && ((BulletObject) objB).wasHit) return;

                objA.hit();
                objB.hit();
            }

            @Override
            public void endContact(Contact contact) {
            }

            @Override
            public void preSolve(Contact contact, Manifold oldManifold) {
            }

            @Override
            public void postSolve(Contact contact, ContactImpulse impulse) {
            }
        });

    }

}
