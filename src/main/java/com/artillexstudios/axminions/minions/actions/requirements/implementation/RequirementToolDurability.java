package com.artillexstudios.axminions.minions.actions.requirements.implementation;

import com.artillexstudios.axapi.config.adapters.MapConfigurationGetter;
import com.artillexstudios.axminions.minions.Minion;
import com.artillexstudios.axminions.minions.actions.effects.Effect;
import com.artillexstudios.axminions.minions.actions.requirements.Requirement;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public final class RequirementToolDurability extends Requirement {

    public RequirementToolDurability(MapConfigurationGetter parameters, List<Effect<Object, Object>> elseEffects) {
        super(parameters, elseEffects);
    }

    @Override
    public boolean check(Minion minion) {
        if (minion.tool().getType().isAir()) {
            return false;
        }
        ItemMeta itemMeta = minion.tool().getItemMeta();
        if (!(itemMeta instanceof Damageable damageable)) {
            return true;
        }

        return damageable.getDamage() + 1 < damageable.getMaxDamage();
    }
}
