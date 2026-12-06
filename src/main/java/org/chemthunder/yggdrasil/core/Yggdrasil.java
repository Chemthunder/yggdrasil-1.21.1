package org.chemthunder.yggdrasil.core;

import net.acoyt.acornlib.api.ALib;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import org.chemthunder.yggdrasil.core.cca.world.SaplingComponent;
import org.chemthunder.yggdrasil.core.command.YggCommand;
import org.chemthunder.yggdrasil.core.command.YggdrasilBypassCommand;
import org.chemthunder.yggdrasil.core.index.*;
import org.chemthunder.yggdrasil.core.networking.YggNetworking;
import org.chemthunder.yggdrasil.core.util.ToxicationEffectResourceReloadListener;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Yggdrasil implements ModInitializer {
    public static final String MOD_ID = "yggdrasil";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register(YggCommand::register);
        CommandRegistrationCallback.EVENT.register(YggdrasilBypassCommand::register);

        YggBlockEntities.init();
        YggBlocks.init();
        YggComponentTypes.init();
        YggItemGroups.init();
        YggItems.init();
        YggParticleTypes.init();

        YggNetworking.registerCommon();

        ALib.registerModMenu(MOD_ID, 0xFFc6fc6f);

        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new ToxicationEffectResourceReloadListener());

        LOGGER.info("Init completed.");
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    public static boolean isInYggdrasil(@Nullable Entity entity) {
        if (!(entity instanceof LivingEntity living)) return false;
        Box box = SaplingComponent.KEY.get(living.getEntityWorld()).getWorldBox();
        if (box != null) {
            return box.contains(living.getPos());
        }

        return false;
    }
}
