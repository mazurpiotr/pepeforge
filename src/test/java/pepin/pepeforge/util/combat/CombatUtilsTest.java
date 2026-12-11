package pepin.pepeforge.util.combat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.junit.jupiter.api.Test;

class CombatUtilsTest {

    @Test
    void mobsAndPlayersAreProgressionTargets() {
        assertTrue(CombatUtils.isProgressionTarget(mock(Zombie.class)));
        assertTrue(CombatUtils.isProgressionTarget(mock(EnderDragon.class)));
        assertTrue(CombatUtils.isProgressionTarget(mock(Player.class)));
    }

    @Test
    void armorStandsAndOtherNonCombatEntitiesAreNotProgressionTargets() {
        assertFalse(CombatUtils.isProgressionTarget(mock(ArmorStand.class)));
        assertFalse(CombatUtils.isProgressionTarget(mock(LivingEntity.class)));
        assertFalse(CombatUtils.isProgressionTarget(null));
    }
}
