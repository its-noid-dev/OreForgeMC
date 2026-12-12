package com.oreforge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;

public record PickaxeStats(int strength, int speed, int durability, List<Part> parts) {
    public record Part(Item item, int count) {
        public static final Codec<Part> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(Part::item),
                Codec.INT.fieldOf("count").forGetter(Part::count)
        ).apply(instance, Part::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, Part> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.registry(Registries.ITEM), Part::item,
                ByteBufCodecs.VAR_INT, Part::count,
                Part::new);
    }

    public static final Codec<PickaxeStats> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("strength").forGetter(PickaxeStats::strength),
            Codec.INT.fieldOf("speed").forGetter(PickaxeStats::speed),
            Codec.INT.fieldOf("durability").forGetter(PickaxeStats::durability),
            Part.CODEC.listOf().fieldOf("parts").forGetter(PickaxeStats::parts)
    ).apply(instance, PickaxeStats::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, PickaxeStats> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PickaxeStats::strength,
            ByteBufCodecs.VAR_INT, PickaxeStats::speed,
            ByteBufCodecs.VAR_INT, PickaxeStats::durability,
            Part.STREAM_CODEC.apply(ByteBufCodecs.list()), PickaxeStats::parts,
            PickaxeStats::new);
}