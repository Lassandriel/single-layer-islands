package com.hatchandsoar.singlelayer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;

/**
 * Where one layer of Aetherial Islands has land: above 0. A slowly changing
 * noise, the selector, gives every area to exactly one of the layers in use.
 *
 * With the default settings this returns the same numbers as the plain data
 * files of version 0.11.3 did, so old worlds go on without a seam.
 */
record IslandLayer(int layer, int shift, NoiseHolder noise, DensityFunction selector) implements DensityFunction {
    static final MapCodec<IslandLayer> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.intRange(1, 5).fieldOf("layer").forGetter(IslandLayer::layer),
            Codec.INT.fieldOf("shift").forGetter(IslandLayer::shift),
            NoiseHolder.CODEC.fieldOf("noise").forGetter(IslandLayer::noise),
            DensityFunction.HOLDER_HELPER_CODEC.fieldOf("selector").forGetter(IslandLayer::selector))
            .apply(instance, IslandLayer::new));
    private static final KeyDispatchDataCodec<IslandLayer> KEY_CODEC = KeyDispatchDataCodec.of(CODEC);

    /** Selector values that split the world into 1, 2 or 4 parts of the same size (measured quartiles). */
    private static final float[][] BORDERS = {{}, {}, {0.0F}, {}, {-0.22F, 0.0F, 0.22F}};
    /** Half the width of the soft border between two areas. */
    private static final float EDGE = 0.04F;

    @Override
    public double compute(FunctionContext context) {
        WorldIslands islands = WorldIslands.get();
        int[] used = islands.heights().layers;
        int index = -1;
        for (int i = 0; i < used.length; i++) {
            if (used[i] == layer) {
                index = i;
            }
        }
        if (index < 0) {
            return -1.0;
        }
        double scale = islands.size().scale;
        double land = islands.amount().offset
                + noise.getValue(context.blockX() * scale + shift, shift, context.blockZ() * scale + shift);
        if (used.length == 1) {
            return Math.min(land, 1.0);
        }
        float place = (float) selector.compute(context);
        float[] borders = BORDERS[used.length];
        float here = 1.0F;
        if (index > 0) {
            here = Math.min(here, rise(place, borders[index - 1]));
        }
        if (index < borders.length) {
            here = Math.min(here, -rise(place, borders[index]));
        }
        return Math.min(land, here);
    }

    /** From -1 below the border to 1 above it, the smooth curve of a spline with flat ends. */
    private static float rise(float place, float border) {
        float t = (place - (border - EDGE)) / ((border + EDGE) - (border - EDGE));
        if (t <= 0.0F) {
            return -1.0F;
        }
        return t >= 1.0F ? 1.0F : -1.0F + 2.0F * t * t * (3.0F - 2.0F * t);
    }

    @Override
    public void fillArray(double[] values, ContextProvider provider) {
        provider.fillAllDirectly(values, this);
    }

    @Override
    public DensityFunction mapAll(Visitor visitor) {
        return visitor.apply(new IslandLayer(layer, shift, visitor.visitNoise(noise), selector.mapAll(visitor)));
    }

    /** The game asks for the range before the world is known, so it covers all settings. */
    @Override
    public double minValue() {
        return Math.min(-1.0, IslandConfig.Amount.VERY_FEW.offset - noise.maxValue());
    }

    @Override
    public double maxValue() {
        return 1.0;
    }

    @Override
    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return KEY_CODEC;
    }
}
