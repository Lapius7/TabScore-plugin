package org.lapius7.tabscore;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

final class Lang {
    private final TabScorePlugin plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();
    private YamlConfiguration y = new YamlConfiguration();

    /** 前の版の既定の文言。 */
    static final Map<String, String> PREVIOUS = Map.of(
            "cat.playtime", "稼働時間",
            "cat.kill", "Mob キル",
            "usage", "<prefix><gray>/tabscore <white>change <項目> <dark_gray>| <white>me [項目] <dark_gray>| <white>top <項目> <dark_gray>| <white>info <プレイヤー> <dark_gray>| <white>reload <dark_gray>| <white>import");

    Lang(TabScorePlugin plugin) { this.plugin = plugin; }

    void load() {
        File f = new File(plugin.getDataFolder(), "lang.yml");
        if (!f.exists()) plugin.saveResource("lang.yml", false);
        y = YamlConfiguration.loadConfiguration(f);
        // 既定の文言を改めたもの。手で変えていないときだけ新しい既定に読み替える(ファイルは書き換えない)。
        PREVIOUS.forEach((k, v) -> { if (v.equals(y.getString(k))) y.set(k, null); });
        var in = plugin.getResource("lang.yml");
        if (in != null) y.setDefaults(YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8)));
    }

    String raw(String key) {
        String s = y.getString(key);
        return s == null ? key : s;
    }

    /** 無ければ null。 */
    String opt(String key) { return y.getString(key); }

    /** MiniMessage タグ無しのプレーン文字列(ラベル・単位用)。 */
    String plain(String key) { return raw(key); }

    Component get(String key, TagResolver... r) {
        return mm.deserialize(raw(key), TagResolver.builder()
                .resolver(Placeholder.parsed("prefix", raw("prefix")))
                .resolvers(r).build());
    }

    void send(CommandSender to, String key, TagResolver... r) { to.sendMessage(get(key, r)); }

    /** 他の Component を差し込む用。 */
    static TagResolver c(String name, Component v) { return Placeholder.component(name, v); }

    static TagResolver p(String name, Object v) { return Placeholder.unparsed(name, String.valueOf(v)); }
}
