package com.marth7th.solidarytinker.debug;

import com.marth7th.solidarytinker.Solidarytinker;
import com.marth7th.solidarytinker.Util.Method.ModifierLevel;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.forgespi.language.IModInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import slimeknights.tconstruct.library.modifiers.ModifierId;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * 伤害吸收（黄心）来源定位工具，仅用于排障。
 * <p>
 * 打开方式（任选其一）：启动参数 {@code -Dsolidarytinker.debug_absorption=true}，或游戏内命令
 * {@code /stdbg absorption on|off|dump|report}。
 * <p>
 * 概率触发 / 偶发异常也能定位，原因是：
 * <ul>
 *     <li>记录点不是"每 tick 猜一次"，而是 {@code setAbsorptionAmount} 真正被调用的那一瞬间
 *     （{@link com.marth7th.solidarytinker.mixins.AbsorptionDebugMixin}），所以无论概率多低，
 *     只要发生一次就会留下当时的完整调用栈与调用方模组名；</li>
 *     <li>同样的调用栈会被聚合成一个"签名"并计数，偶发事件多跑几次就能看出哪条路径在反复出现
 *     （{@code /stdbg absorption report}）；</li>
 *     <li>本模组自己的治疗溢出路径会先登记"预期变化量"，命中就标记 {@code OVERLOADHEAL}，
 *     不命中的一律 {@code SUSPICIOUS} —— 概率性异常会自己从正常记录里跳出来。</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = Solidarytinker.MOD_ID)
public final class AbsorptionDebug {

    private static final Logger LOG = LoggerFactory.getLogger("solidarytinker/AbsorptionDebug");

    private static final String PROPERTY = "solidarytinker.debug_absorption";
    private static final int HISTORY_SIZE = 8;
    private static final int STACK_FRAMES = 12;
    private static final int LOG_EACH_SIGNATURE = 3;
    private static final float EPSILON = 0.05f;

    private static volatile boolean enabled = Boolean.getBoolean(PROPERTY);

    private static final Map<UUID, Float> LAST_ABSORPTION = new HashMap<>();
    private static final Map<UUID, Deque<String>> RECENT_EVENTS = new HashMap<>();
    private static final Map<UUID, Float> EXPECTED_GRANT = new HashMap<>();
    private static final Map<String, Signature> SIGNATURES = new LinkedHashMap<>();
    private static int totalEvents;

    private AbsorptionDebug() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
        if (!value) {
            reset();
        }
        LOG.info("[AbsorptionDebug] {}", value ? "已启用" : "已关闭");
    }

    public static void reset() {
        LAST_ABSORPTION.clear();
        RECENT_EVENTS.clear();
        EXPECTED_GRANT.clear();
        SIGNATURES.clear();
        totalEvents = 0;
    }

    /**
     * 本模组"治疗溢出转吸收"在调用 setter 前登记预期增量，用于把自己的正常路径和外部写入区分开。
     */
    public static void expectGrant(Player player, float delta) {
        if (!enabled) return;
        EXPECTED_GRANT.put(player.getUUID(), delta);
    }

    /* ------------------------------------------------------------------ mixin 入口 */

    public static void onSet(LivingEntity entity, float oldValue, float newValue, StackTraceElement[] stack) {
        if (!enabled) return;
        if (entity.level == null || entity.level.isClientSide) return;

        float delta = newValue - oldValue;
        Float expected = null;
        if (entity instanceof Player player) {
            expected = EXPECTED_GRANT.remove(player.getUUID());
        }

        String tag;
        if (delta < 0.0f) {
            tag = "REMOVE";
        } else if (expected != null && Math.abs(expected - delta) <= EPSILON) {
            tag = "OVERLOADHEAL";
        } else if (matchesClass(stack, "world.effect.AbsoptionMobEffect")) {
            tag = "VANILLA_EFFECT";
        } else if (matchesClass(stack, "readAdditionalSaveData")) {
            tag = "VANILLA_LOAD";
        } else {
            tag = "SUSPICIOUS";
        }

        String key = signatureOf(stack);
        Signature signature = SIGNATURES.computeIfAbsent(key,
                ignored -> new Signature(tag, formStack(stack), entity.tickCount));
        signature.count++;
        signature.lastTick = entity.tickCount;
        totalEvents++;

        if (signature.count <= LOG_EACH_SIGNATURE) {
            logChange(entity, oldValue, newValue, delta, tag, signature, stack);
        } else if (signature.count == LOG_EACH_SIGNATURE + 1) {
            LOG.info("[AbsorptionDebug] 同一调用栈（{}）已出现 {} 次，后续只计数，用 /stdbg absorption report 查看汇总",
                    tag, signature.count);
        }

        if (entity instanceof Player player) {
            LAST_ABSORPTION.put(player.getUUID(), newValue);
        }
    }

    /* ------------------------------------------------------------------ 兜底：tick 差分 */

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (!enabled || event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        if (player.level.isClientSide) return;
        float now = player.getAbsorptionAmount();
        Float last = LAST_ABSORPTION.put(player.getUUID(), now);
        if (last == null || Math.abs(now - last) <= 1.0E-4f) return;
        LOG.info("[AbsorptionDebug][TICK_ONLY] {} 吸收 {} -> {} ({}) tick={} 血量={}/{} —— 未捕获到 setter，可能是字段直写或同步",
                player.getName().getString(), fmt(last), fmt(now), String.format(Locale.ROOT, "%+.2f", now - last),
                player.tickCount, fmt(player.getHealth()), fmt(player.getMaxHealth()));
        appendPlayerContext(player);
        LOG.info(buildEffects(player));
    }

    /* ------------------------------------------------------------------ 上下文记录 */

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHeal(LivingHealEvent event) {
        if (!enabled || !(event.getEntity() instanceof Player player) || player.level.isClientSide) return;
        note(player, String.format(Locale.ROOT, "LivingHeal 最终治疗=%.2f 血量=%.2f/%.2f",
                event.getAmount(), player.getHealth(), player.getMaxHealth()));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHurt(LivingHurtEvent event) {
        if (!enabled || !(event.getEntity() instanceof Player player) || player.level.isClientSide) return;
        note(player, String.format(Locale.ROOT, "LivingHurt 最终伤害=%.2f 来源=%s 血量=%.2f",
                event.getAmount(), event.getSource().getMsgId(), player.getHealth()));
    }

    private static void note(Player player, String line) {
        Deque<String> queue = RECENT_EVENTS.computeIfAbsent(player.getUUID(), key -> new ArrayDeque<>());
        queue.addLast("t=" + player.tickCount + " " + line);
        while (queue.size() > HISTORY_SIZE) {
            queue.removeFirst();
        }
    }

    /* ------------------------------------------------------------------ 输出 */

    private static void logChange(LivingEntity entity, float oldValue, float newValue, float delta, String tag,
                                  Signature signature, StackTraceElement[] stack) {
        StringBuilder sb = new StringBuilder(512);
        sb.append("[AbsorptionDebug][").append(tag).append("] ").append(entity.getName().getString())
                .append(" 吸收 ").append(fmt(oldValue)).append(" -> ").append(fmt(newValue))
                .append(" (").append(String.format(Locale.ROOT, "%+.2f", delta)).append(")")
                .append(" tick=").append(entity.tickCount)
                .append(" 血量=").append(fmt(entity.getHealth())).append("/").append(fmt(entity.getMaxHealth()))
                .append(" 维度=").append(entity.level.dimension().location())
                .append(" 位置=").append(entity.blockPosition().toShortString())
                .append(" 签名=").append(signature.id);
        LOG.info(sb.toString());

        LOG.info(buildEffects(entity));

        if (entity instanceof Player player) {
            LOG.info("[AbsorptionDebug] 词条: overloadheal={} healhalo={}",
                    armorLevel(player, "solidarytinker:overloadheal"),
                    armorLevel(player, "solidarytinker:healhalo"));
            Deque<String> recent = RECENT_EVENTS.get(player.getUUID());
            if (recent != null && !recent.isEmpty()) {
                StringBuilder history = new StringBuilder("[AbsorptionDebug] 最近事件:");
                for (String line : recent) {
                    history.append("\n      ").append(line);
                }
                LOG.info(history.toString());
            }
        }

        LOG.info("[AbsorptionDebug] 调用栈:{}", formatStack(stack));
    }

    private static String buildEffects(LivingEntity entity) {
        Collection<MobEffectInstance> effects = entity.getActiveEffects();
        if (effects.isEmpty()) {
            return "[AbsorptionDebug] 效果: 无";
        }
        StringBuilder sb = new StringBuilder("[AbsorptionDebug] 效果:");
        for (MobEffectInstance effect : effects) {
            sb.append(' ').append(effect.getEffect().getDisplayName().getString())
                    .append("(amp=").append(effect.getAmplifier())
                    .append(",dur=").append(effect.getDuration()).append(')');
        }
        return sb.toString();
    }

    private static void appendPlayerContext(Player player) {
        LOG.info("[AbsorptionDebug] 词条: overloadheal={} healhalo={}",
                armorLevel(player, "solidarytinker:overloadheal"),
                armorLevel(player, "solidarytinker:healhalo"));
    }

    public static void dump(Player player) {
        StringBuilder sb = new StringBuilder(256);
        sb.append("[AbsorptionDebug] dump ").append(player.getName().getString())
                .append(" 吸收=").append(fmt(player.getAbsorptionAmount()))
                .append(" 血量=").append(fmt(player.getHealth())).append("/").append(fmt(player.getMaxHealth()))
                .append(" overloadheal=").append(armorLevel(player, "solidarytinker:overloadheal"))
                .append(" healhalo=").append(armorLevel(player, "solidarytinker:healhalo"))
                .append(" 已启用=").append(enabled);
        LOG.info(sb.toString());
        LOG.info(buildEffects(player));
        player.sendSystemMessage(Component.literal("吸收=" + fmt(player.getAbsorptionAmount())
                + " (详情见 logs/latest.log)"));
    }

    /**
     * 打印自开启以来的签名汇总，用于概率性异常：跑一段时间后看哪条路径反复出现。
     */
    public static void report(Player player) {
        StringBuilder sb = new StringBuilder(1024);
        sb.append("[AbsorptionDebug] 汇总：累计 ").append(totalEvents).append(" 次吸收变化，")
                .append(SIGNATURES.size()).append(" 个调用栈签名");
        for (Signature signature : SIGNATURES.values()) {
            sb.append("\n  [").append(signature.tag).append("] #").append(signature.id)
                    .append(" x").append(signature.count)
                    .append(" firstTick=").append(signature.firstTick)
                    .append(" lastTick=").append(signature.lastTick)
                    .append("\n      ").append(signature.firstFrames.replace("\n", "\n      "));
        }
        String text = sb.toString();
        LOG.info(text);
        if (player != null) {
            player.sendSystemMessage(Component.literal("吸收变化累计 " + totalEvents + " 次，"
                    + SIGNATURES.size() + " 个签名，详情见 logs/latest.log"));
        }
    }

    private static int armorLevel(Player player, String modifierId) {
        return ModifierLevel.getTotalArmorModifierlevel(player, new ModifierId(modifierId));
    }

    private static String fmt(float value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    /* ------------------------------------------------------------------ 调用栈 -> 模组名 */

    private static boolean matchesClass(StackTraceElement[] stack, String needle) {
        for (StackTraceElement element : stack) {
            if (element.getClassName().contains(needle)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 取"前 3 个非基础设施帧"作为签名，便于把同一条路径的多次触发聚合到一起。
     */
    private static String signatureOf(StackTraceElement[] stack) {
        StringBuilder sb = new StringBuilder(128);
        int count = 0;
        for (StackTraceElement element : stack) {
            if (ignored(element.getClassName())) continue;
            if (count++ > 0) sb.append(" | ");
            sb.append(simpleName(element.getClassName())).append('#').append(element.getMethodName());
            if (count >= 3) break;
        }
        return sb.toString();
    }

    private static String formStack(StackTraceElement[] stack) {
        StringBuilder sb = new StringBuilder(256);
        int shown = 0;
        for (StackTraceElement element : stack) {
            if (ignored(element.getClassName())) continue;
            if (shown++ >= 5) break;
            sb.append("\n        ").append(element);
        }
        return sb.toString();
    }

    private static String formatStack(StackTraceElement[] stack) {
        StringBuilder sb = new StringBuilder(512);
        int shown = 0;
        for (StackTraceElement element : stack) {
            String className = element.getClassName();
            if (className.startsWith("com.marth7th.solidarytinker.debug.")) continue;
            if (className.startsWith("com.marth7th.solidarytinker.mixins.AbsorptionDebugMixin")) continue;
            if (className.startsWith("java.lang.Thread")) continue;
            if (shown++ >= STACK_FRAMES) break;
            String mod = modOf(element);
            sb.append("\n      ").append(element);
            if (!mod.isEmpty()) {
                sb.append("  <== ").append(mod);
            }
        }
        return sb.toString();
    }

    private static boolean ignored(String className) {
        return className.startsWith("com.marth7th.solidarytinker.debug.")
                || className.startsWith("com.marth7th.solidarytinker.mixins.AbsorptionDebugMixin")
                || className.startsWith("java.")
                || className.startsWith("jdk.")
                || className.startsWith("sun.")
                || className.startsWith("org.spongepowered.");
    }

    private static String simpleName(String className) {
        int dot = className.lastIndexOf('.');
        return dot < 0 ? className : className.substring(dot + 1);
    }

    private static String modOf(StackTraceElement element) {
        try {
            Class<?> clazz = Class.forName(element.getClassName(), false, AbsorptionDebug.class.getClassLoader());
            var source = clazz.getProtectionDomain().getCodeSource();
            if (source == null) return "";
            Path location = Path.of(source.getLocation().toURI());
            Path fileName = location.getFileName();
            if (fileName == null) return "";
            String name = fileName.toString();
            for (IModInfo info : ModList.get().getMods()) {
                var owningFile = info.getOwningFile();
                if (owningFile == null) continue;
                Path modPath = owningFile.getFile().getFilePath();
                if (modPath == null || modPath.getFileName() == null) continue;
                if (modPath.getFileName().toString().equalsIgnoreCase(name)) {
                    return info.getModId();
                }
            }
            return name;
        } catch (Throwable ignored) {
            return "";
        }
    }

    /* ------------------------------------------------------------------ 命令 */

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("stdbg")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("absorption")
                        .then(Commands.literal("on").executes(context -> {
                            reset();
                            setEnabled(true);
                            return 1;
                        }))
                        .then(Commands.literal("off").executes(context -> {
                            setEnabled(false);
                            return 1;
                        }))
                        .then(Commands.literal("reset").executes(context -> {
                            reset();
                            return 1;
                        }))
                        .then(Commands.literal("dump").executes(context -> {
                            dump(context.getSource().getPlayerOrException());
                            return 1;
                        }))
                        .then(Commands.literal("report").executes(context -> {
                            report(context.getSource().getPlayerOrException());
                            return 1;
                        }))));
    }

    private static final class Signature {
        private static int counter;
        private final int id = ++counter;
        private final String tag;
        private final String firstFrames;
        private final int firstTick;
        private int count;
        private int lastTick;

        private Signature(String tag, String firstFrames, int firstTick) {
            this.tag = tag;
            this.firstFrames = firstFrames;
            this.firstTick = firstTick;
        }
    }
}
