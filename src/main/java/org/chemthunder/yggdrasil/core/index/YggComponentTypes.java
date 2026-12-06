package org.chemthunder.yggdrasil.core.index;

import com.mojang.serialization.Codec;
import net.acoyt.acornlib.api.registrants.DataComponentTypeRegistrant;
import net.acoyt.acornlib.impl.util.AcornUtil;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.component.ComponentType;
import net.minecraft.item.Items;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.Unit;
import org.chemthunder.yggdrasil.api.ToxicationEffect;
import org.chemthunder.yggdrasil.core.Yggdrasil;

/**
 * @author Chemthunder
 */
public interface YggComponentTypes {
    DataComponentTypeRegistrant rant = new DataComponentTypeRegistrant(Yggdrasil.MOD_ID);

    ComponentType<ToxicationEffect> TOXICATION_EFFECT = rant.register("toxication_effect", ToxicationEffect.CODEC, ToxicationEffect.PACKET_CODEC);

    ComponentType<Unit> HOPE = rant.register("hope", Unit.CODEC, AcornUtil.UNIT_STREAM_CODEC);
    ComponentType<Boolean> TEMP = rant.register("temp", Codec.BOOL, PacketCodecs.BOOL);

    static void init() {
        DefaultItemComponentEvents.MODIFY.register(ctx -> ctx.modify(
                Items.CROSSBOW,
                builder -> builder.add(TEMP, false)
        ));
    }
}
