package org.chemthunder.yggdrasil.core.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import org.chemthunder.yggdrasil.core.cca.entity.BypassComponent;
import org.chemthunder.yggdrasil.core.cca.world.SaplingComponent;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/**
 * @author AcoYT
 */
public class YggdrasilBypassCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher, CommandRegistryAccess ignoredAccess, CommandManager.RegistrationEnvironment ignoredDedicated) {
        dispatcher.register(literal("ygg:trusted")
                .then(argument("value", BoolArgumentType.bool())
                        .executes(context -> {
                            boolean value = BoolArgumentType.getBool(context, "value");
                            BypassComponent.KEY.get(context.getSource().getPlayerOrThrow()).setAllowed(value);

                            return Command.SINGLE_SUCCESS;
                        })
                )
        );

        dispatcher.register(literal("ygg:radius").requires(source -> source.hasPermissionLevel(2))
                .then(argument("value", FloatArgumentType.floatArg(0.0F))
                        .executes(context -> {
                            float value = FloatArgumentType.getFloat(context, "value");
                            SaplingComponent.KEY.get(context.getSource().getWorld()).setRadius(value);

                            return Command.SINGLE_SUCCESS;
                        })
                )
        );
    }
}
