package org.chemthunder.yggdrasil.core.index;

import net.acoyt.acornlib.api.registrants.BlockEntityTypeRegistrant;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import org.chemthunder.yggdrasil.core.Yggdrasil;
import org.chemthunder.yggdrasil.core.block.entity.YggdrasilSaplingBlockEntity;

/**
 * @author AcoYT
 */
@SuppressWarnings("deprecation")
public interface YggBlockEntities {
    BlockEntityTypeRegistrant rant = new BlockEntityTypeRegistrant(Yggdrasil.MOD_ID);

    BlockEntityType<YggdrasilSaplingBlockEntity> YGGDRASIL_SAPLING = rant.register("yggdrasil_sapling",
            FabricBlockEntityTypeBuilder.create(YggdrasilSaplingBlockEntity::new, YggBlocks.YGGDRASIL_SAPLING));

    static void init() {}
}
