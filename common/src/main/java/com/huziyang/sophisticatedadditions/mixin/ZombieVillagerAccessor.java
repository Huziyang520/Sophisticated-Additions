package com.huziyang.sophisticatedadditions.mixin;

import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import javax.annotation.Nullable;
import java.util.UUID;

@Mixin(ZombieVillager.class)
public interface ZombieVillagerAccessor {
	@Invoker("startConverting")
	void sophisticatedAdditions$startConverting(@Nullable UUID player, int time);
}
