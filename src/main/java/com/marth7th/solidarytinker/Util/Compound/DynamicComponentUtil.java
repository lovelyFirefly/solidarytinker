package com.marth7th.solidarytinker.Util.Compound;

import com.google.common.base.Preconditions;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraftforge.fml.DistExecutor;

import javax.annotation.Nullable;
import java.util.Optional;

/**
 * @author firefly
 * <h4>一个专门用于生成RGB颜色字的类,其他非public均为逻辑处理,无需调用</h4>
 */
public class DynamicComponentUtil {
    public static class scrollColorfulText {
        public static Component getColorfulText(String translatableText, String append, int[] colors, int step, int durationMs, boolean isTranslatable) {
            return DistExecutor.unsafeRunForDist(
                    () -> () -> buildGradientText(translatableText, append, colors, step, durationMs, isTranslatable),
                    () -> () -> Component.translatable(translatableText)
            );
        }

        private static MutableComponent buildGradientText(String textKey, @Nullable String append, int[] colors, int step, int durationMs, boolean isTranslatable) {
            String safeAppend = append != null ? append : "";
            String localizedText = isTranslatable
                    ? Language.getInstance().getOrDefault(textKey)
                    : textKey;
            String fullText = localizedText + safeAppend;

            int[] gradientColors = generateLinearGradient(colors, step);
            int maxIndex = gradientColors.length - 1;
            if (maxIndex <= 0) {
                // 只有一个颜色（或没有颜色）时不需要做滚动，直接整体上色，避免 cycleLength 为 0 的取模除零
                int rgb = gradientColors.length > 0 ? gradientColors[0] : 0xFFFFFF;
                MutableComponent plain = Component.empty();
                for (int i = 0; i < fullText.length(); i++) {
                    plain.append(Component.literal(String.valueOf(fullText.charAt(i)))
                            .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb))));
                }
                return plain;
            }
            int cycleLength = 2 * maxIndex;
            long timestamp = System.currentTimeMillis();

            MutableComponent result = Component.empty();
            for (int i = 0; i < fullText.length(); i++) {
                long timeOffset = durationMs > 0 ? (timestamp / durationMs) : 0;
                int progress = (int) ((i + timeOffset) % cycleLength);
                int colorIndex = maxIndex - Math.abs(progress - maxIndex);
                if (colorIndex < 0) {
                    colorIndex = 0;
                } else if (colorIndex > maxIndex) {
                    colorIndex = maxIndex;
                }
                result.append(Component.literal(String.valueOf(fullText.charAt(i)))
                        .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(gradientColors[colorIndex])))
                );
            }
            return result;
        }

        private static int[] generateLinearGradient(int[] colors, int totalSteps) {
            int steps = Math.max(1, totalSteps);
            int[] gradient = new int[steps];
            // 颜色少于两个时没有“渐变段”，直接填充单色，避免 segments 为 0 时整数除零崩溃
            if (colors == null || colors.length == 0) {
                java.util.Arrays.fill(gradient, 0xFFFFFF);
                return gradient;
            }
            if (colors.length == 1) {
                java.util.Arrays.fill(gradient, colors[0] & 0xFFFFFF);
                return gradient;
            }
            int segments = colors.length - 1;
            int stepsPerSegment = steps / segments;
            int remainder = steps % segments;
            int startIndex = 0;
            for (int i = 0; i < segments; i++) {
                int currentSteps = stepsPerSegment;
                if (i == segments - 1) {
                    currentSteps += remainder;
                }
                int startColor = colors[i];
                int endColor = colors[i + 1];
                float r1 = (startColor >> 16) & 0xFF;
                float g1 = (startColor >> 8) & 0xFF;
                float b1 = startColor & 0xFF;
                float r2 = (endColor >> 16) & 0xFF;
                float g2 = (endColor >> 8) & 0xFF;
                float b2 = endColor & 0xFF;
                for (int j = 0; j < currentSteps; j++) {
                    float t = currentSteps > 1 ? (j / (float) (currentSteps - 1)) : 0.0F;
                    int r = (int) (r1 + (r2 - r1) * t);
                    int g = (int) (g1 + (g2 - g1) * t);
                    int b = (int) (b1 + (b2 - b1) * t);
                    int index = startIndex + j;
                    if (index < steps) {
                        gradient[index] = (r << 16) | (g << 8) | b;
                    }
                }
                startIndex += currentSteps;
            }
            return gradient;
        }
    }

    public static class BreathColorfulText {
        public static Component getColorfulText(String textKey, @Nullable String append, int[] colors, int totalSteps, int cycleMs, float minBrightness, boolean isTranslatable) {
            return DistExecutor.unsafeRunForDist(
                    () -> () -> buildBreathText(textKey, append, colors, totalSteps, cycleMs, minBrightness, isTranslatable),
                    () -> () -> Component.translatable(textKey)
            );
        }

        private static MutableComponent buildBreathText(String textKey, @Nullable String append, int[] colors, int totalSteps, int cycleMs, float minBrightness, boolean isTranslatable) {
            Preconditions.checkArgument(colors != null && colors.length >= 1, "至少需要指定一个基础颜色");
            String fullText = getLocalizedText(textKey, isTranslatable) + Optional.ofNullable(append).orElse("");
            int baseColor = colors[0];
            float safeMinBrightness = Math.max(0.0f, Math.min(1.0f, minBrightness));

            int[] breathColors = generateRGBBreathWave(baseColor, totalSteps, safeMinBrightness);

            long cyclePosition = System.currentTimeMillis() % Math.max(1, cycleMs);
            int colorIndex = (int) (cyclePosition * totalSteps / cycleMs) % totalSteps;
            if (colorIndex < 0 || colorIndex >= totalSteps) {
                colorIndex = 0;
            }
            return buildColoredComponents(fullText, breathColors[colorIndex]);
        }

        private static int[] generateRGBBreathWave(int baseColor, int totalSteps, float minBrightness) {
            int r = (baseColor >> 16) & 0xFF;
            int g = (baseColor >> 8) & 0xFF;
            int b = baseColor & 0xFF;
            int[] wave = new int[totalSteps];

            float range = 1.0f - minBrightness;

            for (int i = 0; i < totalSteps; i++) {
                float ratio = range * (float) Math.abs(Math.sin(Math.PI * i / totalSteps)) + minBrightness;
                int dr = clamp((int) (r * ratio), 0, 255);
                int dg = clamp((int) (g * ratio), 0, 255);
                int db = clamp((int) (b * ratio), 0, 255);
                wave[i] = (dr << 16) | (dg << 8) | db;
            }
            return wave;
        }

        private static String getLocalizedText(String key, boolean translatable) {
            return translatable ? Language.getInstance().getOrDefault(key) : key;
        }

        private static MutableComponent buildColoredComponents(String text, int color) {
            MutableComponent component = Component.empty();
            TextColor textColor = TextColor.fromRgb(color & 0xFFFFFF);
            for (char c : text.toCharArray()) {
                component.append(Component.literal(String.valueOf(c)).setStyle(Style.EMPTY.withColor(textColor)));
            }
            return component;
        }

        private static int clamp(int value, int min, int max) {
            return Math.max(min, Math.min(max, value));
        }
    }

    public static class BreathAndScrollColorfulText {
        public static Component getColorfulText(
                String textKey,
                @Nullable String append,
                int[] colors,
                int scrollSteps,
                int scrollDurationMs,
                int breathSteps,
                int breathCycleMs,
                float minBrightness,
                boolean isTranslatable
        ) {
            return DistExecutor.unsafeRunForDist(
                    () -> () -> buildBreathAndScrollText(textKey, append, colors, scrollSteps, scrollDurationMs, breathSteps, breathCycleMs, minBrightness, isTranslatable),
                    () -> () -> Component.translatable(textKey)
            );
        }

        private static MutableComponent buildBreathAndScrollText(String textKey, @Nullable String append, int[] colors, int scrollSteps, int scrollDurationMs, int breathSteps, int breathCycleMs, float minBrightness, boolean isTranslatable) {
            if (colors == null || colors.length == 0) {
                colors = new int[]{0xFFFFFF};
            }

            String safeAppend = append != null ? append : "";
            String localizedText = isTranslatable ? Language.getInstance().getOrDefault(textKey) : textKey;
            String fullText = localizedText + safeAppend;
            int[] gradientColors = generateLinearGradient(colors, Math.max(2, scrollSteps));
            float currentBrightness = calculateBreathBrightness(breathSteps, breathCycleMs, minBrightness);
            int maxIndex = gradientColors.length - 1;
            int cycleLength = 2 * maxIndex;
            long timestamp = System.currentTimeMillis();

            MutableComponent result = Component.empty();
            for (int i = 0; i < fullText.length(); i++) {
                long timeOffset = scrollDurationMs > 0 ? (timestamp / scrollDurationMs) : 0;
                int progress = (int) ((i + timeOffset) % cycleLength);
                int colorIndex = maxIndex - Math.abs(progress - maxIndex);
                colorIndex = clamp(colorIndex, 0, maxIndex);
                int baseRgb = gradientColors[colorIndex];
                int finalRgb = applyBrightness(baseRgb, currentBrightness);
                result.append(Component.literal(String.valueOf(fullText.charAt(i)))
                        .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(finalRgb)))
                );
            }
            return result;
        }

        private static float calculateBreathBrightness(int breathSteps, int breathCycleMs, float minBrightness) {
            float safeMin = clamp(minBrightness, 0.0f, 1.0f);
            float range = 1.0f - safeMin;

            long cyclePosition = System.currentTimeMillis() % Math.max(1, breathCycleMs);
            int stepIndex = (int) (cyclePosition * breathSteps / breathCycleMs) % breathSteps;
            return range * (float) Math.abs(Math.sin(Math.PI * stepIndex / breathSteps)) + safeMin;
        }

        private static int applyBrightness(int rgb, float brightness) {
            int r = (rgb >> 16) & 0xFF;
            int g = (rgb >> 8) & 0xFF;
            int b = rgb & 0xFF;

            int dr = clamp((int) (r * brightness), 0, 255);
            int dg = clamp((int) (g * brightness), 0, 255);
            int db = clamp((int) (b * brightness), 0, 255);

            return (dr << 16) | (dg << 8) | db;
        }

        private static int[] generateLinearGradient(int[] colors, int totalSteps) {
            if (colors.length == 1) {
                int[] single = new int[totalSteps];
                java.util.Arrays.fill(single, colors[0]);
                return single;
            }

            int[] gradient = new int[totalSteps];
            int segments = colors.length - 1;
            int stepsPerSegment = totalSteps / segments;
            int remainder = totalSteps % segments;
            int startIndex = 0;

            for (int i = 0; i < segments; i++) {
                int currentSteps = stepsPerSegment;
                if (i == segments - 1) {
                    currentSteps += remainder;
                }
                int startColor = colors[i];
                int endColor = colors[i + 1];

                float r1 = (startColor >> 16) & 0xFF;
                float g1 = (startColor >> 8) & 0xFF;
                float b1 = startColor & 0xFF;
                float r2 = (endColor >> 16) & 0xFF;
                float g2 = (endColor >> 8) & 0xFF;
                float b2 = endColor & 0xFF;

                for (int j = 0; j < currentSteps; j++) {
                    float t = currentSteps > 1 ? (j / (float) (currentSteps - 1)) : 0;
                    int r = (int) (r1 + (r2 - r1) * t);
                    int g = (int) (g1 + (g2 - g1) * t);
                    int b = (int) (b1 + (b2 - b1) * t);
                    int index = startIndex + j;
                    if (index < totalSteps) {
                        gradient[index] = (r << 16) | (g << 8) | b;
                    }
                }
                startIndex += currentSteps;
            }
            return gradient;
        }

        private static int clamp(int value, int min, int max) {
            return Math.max(min, Math.min(max, value));
        }

        private static float clamp(float value, float min, float max) {
            return Math.max(min, Math.min(max, value));
        }
    }
}