package com.marth7th.solidarytinker.tools.Stats;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.marth7th.solidarytinker.register.solidarytinkerToolstats;
import com.marth7th.solidarytinker.solidarytinker;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import slimeknights.mantle.data.loadable.primitive.FloatLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.library.materials.stats.IMaterialStats;
import slimeknights.tconstruct.library.materials.stats.MaterialStatType;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsId;
import slimeknights.tconstruct.library.tools.stat.IToolStat;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;

import java.util.List;

public record PerceptionCoreStats(float perceptionCount, float maxLevel) implements IMaterialStats {

    public static final MaterialStatsId ID = new MaterialStatsId(solidarytinker.MOD_ID, "perception_core");

    public static final MaterialStatType<PerceptionCoreStats> TYPE = new MaterialStatType<>(ID, new PerceptionCoreStats(0.0F, 0.0F), RecordLoadable.create(
            FloatLoadable.ANY.defaultField("perception_count", 0.0F, true, PerceptionCoreStats::perceptionCount),
            FloatLoadable.ANY.defaultField("max_level", 0.0F, true, PerceptionCoreStats::maxLevel),
            PerceptionCoreStats::new));

    private static final String PERCEPTION_COUNT_KEY = IMaterialStats.makeTooltipKey(solidarytinker.getResource("perception_count"));
    private static final String MAX_LEVEL_KEY = IMaterialStats.makeTooltipKey(solidarytinker.getResource("max_level"));

    private static final List<Component> DESCRIPTION = ImmutableList.of(
            IMaterialStats.makeTooltip(solidarytinker.getResource("perception_core.perception_count.description")),
            IMaterialStats.makeTooltip(solidarytinker.getResource("perception_core.max_level.description")));

    public PerceptionCoreStats(float perceptionCount, float maxLevel) {
        this.perceptionCount = perceptionCount;
        this.maxLevel = maxLevel;
    }

    @Override
    public @NotNull MaterialStatType<?> getType() {
        return TYPE;
    }

    @Override
    public @NotNull List<Component> getLocalizedInfo() {
        List<Component> info = Lists.newArrayList();
        info.add(IToolStat.formatColoredBonus(PERCEPTION_COUNT_KEY, this.perceptionCount));
        info.add(IToolStat.formatColoredBonus(MAX_LEVEL_KEY, this.maxLevel));
        return info;
    }

    public float getPerceptionCount() {
        return this.perceptionCount;
    }

    public float getMaxLevel() {
        return this.maxLevel;
    }

    @Override
    public @NotNull List<Component> getLocalizedDescriptions() {
        return DESCRIPTION;
    }

    @Override
    public @NotNull MaterialStatsId getIdentifier() {
        return ID;
    }

    @Override
    public void apply(@NotNull ModifierStatsBuilder builder, float scale) {
        solidarytinkerToolstats.PERCEPTION_COUNT.update(builder, this.perceptionCount * scale);
        solidarytinkerToolstats.MAX_LEVEL.update(builder, this.maxLevel * scale);
    }
}
