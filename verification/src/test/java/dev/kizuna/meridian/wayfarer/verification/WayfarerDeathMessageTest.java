package dev.kizuna.meridian.wayfarer.verification;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.JarFile;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * 弓梢的死亡消息照原版三种取法都有中英条目：有攻击者时用基础键（死者、攻击者），
 * 攻击者主手物品有自定义名字时用 {@code .item}（再加物品），没有直接来源只记了击杀者时用 {@code .player}。
 */
public final class WayfarerDeathMessageTest {
    private static final String DAMAGE_TYPES = "data/meridian_wayfarer/damage_type/";
    private static final List<String> LANGUAGES = List.of("zh_cn", "en_us");
    private static final String VICTIM = "%1$s";
    private static final String ATTACKER = "%2$s";
    private static final String ITEM = "%3$s";

    @Test
    public void everyDamageTypeNamesItsAttackerAndNamedWeapon() throws IOException {
        // 从正式包读每种伤害类型的 message_id，三种键都要在，且各自带上原版会传进来的参数。
        try (var jar = new JarFile(System.getProperty("wayfarerArchery.fabricJar"))) {
            List<String> messages = new ArrayList<>();
            jar.stream().filter(entry -> entry.getName().startsWith(DAMAGE_TYPES) && entry.getName().endsWith(".json"))
                    .forEach(entry -> messages.add(json(jar, entry.getName()).get("message_id").getAsString()));
            assertFalse("正式包里没有伤害类型", messages.isEmpty());
            for (String locale : LANGUAGES) {
                JsonObject language = json(jar, "assets/meridian_wayfarer/lang/" + locale + ".json");
                for (String message : messages) {
                    String base = "death.attack." + message;
                    assertArguments(language, locale, base, VICTIM, ATTACKER);
                    assertArguments(language, locale, base + ".player", VICTIM, ATTACKER);
                    assertArguments(language, locale, base + ".item", VICTIM, ATTACKER, ITEM);
                }
            }
        }
    }

    private static void assertArguments(JsonObject language, String locale, String key, String... arguments) {
        // 条目存在，且原版传进来的每个参数都用上了；丢了攻击者名字就看不出是谁打死的。
        assertTrue(locale + " 缺少 " + key, language.has(key));
        String text = language.get(key).getAsString();
        for (String argument : arguments) {
            assertTrue(locale + " " + key + " 没用到 " + argument + "：" + text, text.contains(argument));
        }
    }

    private static JsonObject json(JarFile jar, String name) {
        // 读正式包里的一份 JSON。
        var entry = jar.getEntry(name);
        assertNotNull(name, entry);
        try (var reader = new InputStreamReader(jar.getInputStream(entry), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException unreadable) {
            throw new IllegalStateException("读不了 " + name, unreadable);
        }
    }
}
