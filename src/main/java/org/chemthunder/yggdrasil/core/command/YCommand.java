package org.chemthunder.yggdrasil.core.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.BlockPosArgumentType;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.util.math.BlockPos;
import org.chemthunder.yggdrasil.core.cca.entity.TrustedComponent;
import org.chemthunder.yggdrasil.core.cca.world.YggdrasilComponent;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/**
 * @author Chemthunder
 */
public class YCommand implements CommandRegistrationCallback {
    public void register(CommandDispatcher<ServerCommandSource> dispatcher, CommandRegistryAccess commandRegistryAccess, CommandManager.RegistrationEnvironment registrationEnvironment) {
        dispatcher.register(literal("yggdrasil").requires(YCommand::isViable)
                .then(literal("entity")
                        .then(literal("setPos")
                                .then(argument("pos", BlockPosArgumentType.blockPos())
                                        .executes(context -> {
                                            BlockPos pos = BlockPosArgumentType.getBlockPos(context, "pos");
                                            YggdrasilComponent.KEY.get(context.getSource().getWorld()).setPos(pos.toCenterPos());

                                            return Command.SINGLE_SUCCESS;
                                        })
                                )
                        ).then(literal("reset")
                                .then(literal("skipAnim")
                                        .executes(context -> {
                                            YggdrasilComponent.KEY.get(context.getSource().getWorld()).reset(true);
                                            return Command.SINGLE_SUCCESS;
                                        })
                                ).executes(context -> {
                                    YggdrasilComponent.KEY.get(context.getSource().getWorld()).reset(false);
                                    return Command.SINGLE_SUCCESS;
                                })
                        ).then(literal("toggleState")
                                .then(argument("state", BoolArgumentType.bool())
                                        .executes(context -> {
                                            boolean value = BoolArgumentType.getBool(context, "state");
                                            YggdrasilComponent.KEY.get(context.getSource().getWorld()).setPlaced(value);

                                            return Command.SINGLE_SUCCESS;
                                        })
                                )
                        )
                ).then(literal("flags")
                        .then(literal("player:trusted")
                                .then(argument("target", EntityArgumentType.player())
                                        .then(argument("state", BoolArgumentType.bool())
                                                .executes(context -> {
                                                    PlayerEntity target = EntityArgumentType.getPlayer(context, "target");
                                                    boolean value = BoolArgumentType.getBool(context, "state");

                                                    TrustedComponent.KEY.get(target).setTrusted(value);

                                                    return Command.SINGLE_SUCCESS;
                                                })
                                        )
                                )
                        ).then(literal("player:showhalo")
                                .then(argument("target", EntityArgumentType.player())
                                        .then(argument("state", BoolArgumentType.bool())
                                                .executes(context -> {
                                                    PlayerEntity target = EntityArgumentType.getPlayer(context, "target");
                                                    boolean value = BoolArgumentType.getBool(context, "state");

                                                    TrustedComponent.KEY.get(target).setShowHalo(value);

                                                    return Command.SINGLE_SUCCESS;
                                                })
                                        )
                                )
                        ).then(literal("world:burning")
                                .then(argument("state", BoolArgumentType.bool())
                                        .executes(context -> {
                                            boolean value = BoolArgumentType.getBool(context, "state");
                                            YggdrasilComponent.KEY.get(context.getSource().getWorld()).setBurning(value);

                                            return Command.SINGLE_SUCCESS;
                                        })
                                )
                        )
                )
        );
    }

    private static boolean isViable(ServerCommandSource source) {
        if (source.getPlayer() != null) {
            return TrustedComponent.KEY.get(source.getPlayer()).isTrusted() || source.hasPermissionLevel(2);
        }

        return false;
    }
}
