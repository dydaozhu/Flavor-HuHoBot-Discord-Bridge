package com.flavor.huhobot;

import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** 轻量 i18n：从 messages_<language>.yml 读取，缺失 key 回落到内置中文默认值。 */
public final class Messages {

    private static final int CURRENT_LANGUAGE_VERSION = 5;
    private static final String OLD_PREFIX = "&8[&bFlavor&3Discord&8] &r";
    private static final String NEW_PREFIX = "&8[&bFlavor&3HuHoBot&8] &r";
    private static final java.util.List<String> SUPPORTED_LANGUAGES =
            java.util.List.of("zh_CN", "en_US", "ja_JP", "ru_RU");
    private static final Map<String, String> DEFAULTS = defaults();

    private final FlavorDiscordBridge plugin;
    private final Map<String, String> values = new LinkedHashMap<>();

    public Messages(FlavorDiscordBridge plugin) {
        this.plugin = plugin;
    }

    public void load() {
        values.clear();
        values.putAll(DEFAULTS);

        String language = plugin.config().language();
        File langDirectory = new File(plugin.getDataFolder(), "lang");
        if (!langDirectory.isDirectory()) {
            langDirectory.mkdirs();
        }
        // 首次启动时放入全部语言文件，配置文件只决定当前加载哪一种。
        for (String locale : SUPPORTED_LANGUAGES) {
            File target = new File(langDirectory, locale + ".yml");
            if (!target.isFile()) {
                try {
                    plugin.saveResource("lang/" + locale + ".yml", false);
                } catch (IllegalArgumentException ignored) {
                    // 资源缺失时跳过，加载阶段会回退到内置默认值
                }
            }
        }
        for (String locale : SUPPORTED_LANGUAGES) {
            normalizeLanguageFile(new File(langDirectory, locale + ".yml"));
        }
        // 先用 jar 内语言文件补齐新增的键（例如 Discord 命令描述）
        YamlConfiguration resource = null;
        try (InputStream stream = plugin.getResource("lang/" + language + ".yml")) {
            if (stream != null) {
                resource = YamlConfiguration.loadConfiguration(
                        new InputStreamReader(stream, StandardCharsets.UTF_8));
                for (String key : resource.getKeys(true)) {
                    String value = resource.getString(key);
                    if (value != null) {
                        values.put(key, clean(value));
                    }
                }
            }
        } catch (Exception ignored) {
            // 资源读取失败时继续使用内置默认值
        }

        File file = new File(langDirectory, language + ".yml");
        if (!file.isFile()) {
            try {
                plugin.saveResource("lang/" + language + ".yml", false);
            } catch (IllegalArgumentException ignored) {
                // 资源不存在时继续使用内置默认值
            }
        }
        if (file.isFile()) {
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
            if (OLD_PREFIX.equals(yaml.getString("prefix"))) {
                yaml.set("prefix", NEW_PREFIX);
                try {
                    yaml.save(file);
                } catch (Exception error) {
                    plugin.getLogger().warning("更新语言前缀失败: " + error.getMessage());
                }
            }
            int languageVersion = yaml.getInt("language-version", 0);
            if (languageVersion > CURRENT_LANGUAGE_VERSION) {
                plugin.getLogger().warning("language-version=" + languageVersion
                        + " 高于插件支持的 " + CURRENT_LANGUAGE_VERSION + "，已跳过语言文件升级。");
            } else if (languageVersion < CURRENT_LANGUAGE_VERSION) {
                if (resource != null) {
                    for (String key : resource.getKeys(true)) {
                        if (!yaml.contains(key)) {
                            yaml.set(key, resource.get(key));
                        }
                    }
                }
                yaml.set("language-version", CURRENT_LANGUAGE_VERSION);
                try {
                    yaml.save(file);
                    plugin.getLogger().info("语言文件已升级到 v" + CURRENT_LANGUAGE_VERSION
                            + "，已保留原有翻译。");
                } catch (Exception error) {
                    plugin.getLogger().warning("保存语言文件失败: " + error.getMessage());
                }
            }
            for (String key : yaml.getKeys(true)) {
                String value = yaml.getString(key);
                if (value != null) {
                    values.put(key, clean(value));
                }
            }
        }
    }

    private static void normalizeLanguageFile(File file) {
        if (!file.isFile()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        boolean changed = false;
        for (String key : yaml.getKeys(true)) {
            String value = yaml.getString(key);
            if (value == null) {
                continue;
            }
            String normalized = normalizePunctuation(value);
            if (!normalized.equals(value)) {
                yaml.set(key, normalized);
                changed = true;
            }
        }
        if (changed) {
            try {
                yaml.save(file);
            } catch (Exception ignored) {
                // 下一次启动会再次尝试
            }
        }
    }

    private static String normalizePunctuation(String value) {
        String result = value
                .replace("，", ", ")
                .replace("、", ", ")
                .replace("：", ": ")
                .replace("；", "; ")
                .replace("。", ".")
                .replace("！", "! ")
                .replace("？", "? ")
                .replace("（", " (")
                .replace("）", ")")
                .replace("【", " [")
                .replace("】", "]")
                .replace("“", "\"")
                .replace("”", "\"")
                .replace("‘", "'")
                .replace("’", "'")
                .replace("「", "\"")
                .replace("」", "\"")
                .replace("『", "'")
                .replace("』", "'")
                .replace("〜", "-");
        while (result.contains(",  ")) {
            result = result.replace(",  ", ", ");
        }
        while (result.contains(":  ")) {
            result = result.replace(":  ", ": ");
        }
        return result.replaceAll("(?<=[\\u3040-\\u30ff\\u4e00-\\u9fff])\\.(?=[^\\s\"\\\\])", ". ");
    }

    /** 去掉语言文件句尾多余的标点，兼容末尾颜色代码。 */
    private static String clean(String value) {
        String result = value;
        for (int i = 0; i < 3; i++) {
            String next = result.replaceAll(
                    "(?i)([。．.；;，,！!？?：:])((?:&[0-9a-fk-or])*)$", "$2");
            if (next.equals(result)) {
                break;
            }
            result = next;
        }
        return result;
    }

    public String raw(String key) {
        return values.getOrDefault(key, key);
    }

    /** 插件前缀，用于所有游戏内提示。 */
    public String prefix() {
        return raw("prefix");
    }

    public String get(String key) {
        return get(key, Map.of());
    }

    public String get(String key, Map<String, String> placeholders) {
        String template = raw(key).replace("{prefix}", prefix());
        if (plugin != null && plugin.config() != null) {
            template = template
                    .replace("{server_name}", plugin.config().serverName())
                    .replace("{server_host}", plugin.config().serverHost());
        }
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            template = template.replace("{" + entry.getKey() + "}", entry.getValue() == null ? "" : entry.getValue());
        }
        return template;
    }

    /** Discord 不渲染 Minecraft 颜色，所有发往 Discord 的文本都要先清理。 */
    public String discord(String key) {
        return Text.stripColorCodes(get(key));
    }

    public String discord(String key, Map<String, String> placeholders) {
        return Text.stripColorCodes(get(key, placeholders));
    }

    /** 带插件前缀的游戏内文本；模板里已经包含 {prefix} 时不会重复添加。 */
    public String getPrefixed(String key, Map<String, String> placeholders) {
        String text = get(key, placeholders);
        String prefix = prefix();
        return text.startsWith(prefix) ? text : prefix + text;
    }

    public String getPrefixed(String key) {
        return getPrefixed(key, Map.of());
    }

    public void send(CommandSender sender, String key, Map<String, String> placeholders) {
        if (sender != null) {
            sender.sendMessage(Text.component(getPrefixed(key, placeholders)));
        }
    }

    public void send(CommandSender sender, String key) {
        send(sender, key, Map.of());
    }

    private static Map<String, String> defaults() {
        Map<String, String> map = new HashMap<>();
        map.put("prefix", "&8[&bFlavor&3HuHoBot&8] &r");
        map.put("language-version", "5");
        map.put("no-permission", "&c你没有权限执行此操作");
        map.put("player-only", "&c此命令只能由游戏内玩家执行");
        map.put("unknown-command", "&c未知子命令，使用 &e/flavorhuhobot help &c查看帮助");
        map.put("reloaded", "&a配置、语言、绑定与用量数据已重载，Discord 正在重新连接");
        map.put("discord-not-ready", "&cDiscord 机器人尚未连接，请检查 token、网络与 intent 设置");
        map.put("link-success", "&a绑定成功：&e{player}");
        map.put("link-already", "&e你已经绑定了角色 &6{player}&e，如需更换，请先执行 &f/unbind");
        map.put("link-player-taken", "&c该游戏角色已被其他 Discord 用户绑定");
        map.put("link-discord-taken", "&c该 Discord 用户已绑定角色 &6{player}");
        map.put("link-none", "&e你还没有绑定任何角色");
        map.put("link-removed", "&a已解除绑定");
        map.put("link-required", "&c请先绑定 Minecraft 账号后再聊天");
        map.put("force-bind-kick", "&c你尚未绑定 Minecraft 账号\n&e验证码：&f{code}\n&e请在 Discord 执行 &f/bind {code}\n&7Discord：{groups}\n&7绑定后重新进入服务器");
        map.put("bind-success", "&a绑定成功：&e{player}&a，请重新进入服务器");
        map.put("bind-invalid", "&c验证码无效或已使用");
        map.put("bind-expired", "&c验证码已过期，请重新进入服务器获取");
        map.put("bind-rate-limited", "&c尝试过于频繁，请稍后再试");
        map.put("bind-code-required", "&c请输入游戏内拿到的 5 位验证码");
        map.put("bind-name-invalid", "&c游戏 ID 不合法（1-16 位字母、数字或下划线）");
        map.put("bind-limit", "&c一个 Discord 账号最多只能绑定 {max} 个游戏账号");
        map.put("bind-select-account", "&e你绑定了多个账号，请指定游戏ID");
        map.put("bind-not-owned", "&c你没有绑定该游戏账号");
        map.put("unbind-success", "&a已解除绑定：&e{player}");
        map.put("lock-success", "&a已锁定账号：&e{player}");
        map.put("unlock-success", "&a已解锁账号：&e{player}");
        map.put("lock-already", "&e账号 &6{player}&e 已经是锁定状态");
        map.put("unlock-already", "&e账号 &6{player}&e 已经是解锁状态");
        map.put("lock-kick", "&c你的游戏账号已被锁定，无法进入服务器");
        map.put("agent-disabled", "&cAI Agent 未启用，请先在 config.yml 中开启 agent.enabled");
        map.put("agent-no-key", "&cAI Agent 未配置 base-url 或 api-key");
        map.put("agent-started", "&aAI 任务已开始");
        map.put("agent-stopped", "&e已请求停止当前 AI 任务");
        map.put("agent-busy", "&e你有一个任务正在运行，请使用 /agent stop 停止或等待完成");
        map.put("agent-context-cleared", "&aAI 上下文已清除");
        map.put("agent-context-busy", "&e当前有任务运行或等待审批，请先 /agent stop 再清除上下文");
        map.put("agent-no-channel-permission", "&c机器人没有在目标频道发送消息/嵌入链接的权限，请检查频道权限覆盖");
        map.put("agent-budget", "&c今日 AI token 预算已用尽，请联系管理员");
        map.put("agent-error", "&cAI 调用失败：{error}");
        map.put("agent-max-steps", "&e已达到最大执行步数，任务自动结束");
        map.put("approval-title", "需要管理员审批");
        map.put("approval-approved", "&a操作已批准执行");
        map.put("approval-rejected", "&c操作已被拒绝");
        map.put("approval-timeout", "&e审批超时，操作已自动拒绝");
        map.put("approval-no-permission", "&c你没有审批权限");
        map.put("approval-self", "&c不能批准自己发起的请求");
        map.put("approval-expired", "&c该审批已过期或不存在");
        map.put("console-executed", "&a命令已提交：&f{command}");
        map.put("console-denied", "&c命令被安全策略拒绝：{reason}");
        map.put("whitelist-added", "&a已添加白名单：&e{player}");
        map.put("whitelist-removed", "&a已移除白名单：&e{player}");
        map.put("whitelist-empty", "&e白名单为空");
        map.put("motd-title", "服务器 MOTD");
        map.put("motd-address", "地址");
        map.put("motd-status", "状态");
        map.put("motd-online", "在线");
        map.put("motd-offline", "离线");
        map.put("motd-players", "玩家");
        map.put("motd-version", "版本");
        map.put("motd-delay", "延迟");
        map.put("motd-empty", "无 MOTD");
        map.put("motd-no-address", "未配置默认服务器地址");
        map.put("motd-error", "查询失败：{error}");
        map.put("image-motd-version-label", "版本");
        map.put("image-motd-players-label", "在线人数");
        map.put("image-motd-delay-label", "延迟");
        map.put("image-motd-online", "在线");
        map.put("image-motd-offline", "离线");
        map.put("image-online-label", "在线人数");
        map.put("image-online-empty", "当前没有玩家在线");
        map.put("image-online-footer", "在线玩家列表");
        map.put("image-online-more", "还有 {count} 名玩家");
        map.put("image-whitelist-title", "白名单");
        map.put("image-whitelist-count", "共 {count} 人");
        map.put("image-whitelist-page", "第 {page} / {total} 页");
        map.put("image-whitelist-empty", "白名单为空");
        map.put("image-error-title", "图片生成失败");
        map.put("image-error-message", "请查看控制台日志");
        map.put("status-title", "服务器状态");
        map.put("status-server", "服务器");
        map.put("status-discord", "Discord");
        map.put("status-agent", "AI Agent");
        map.put("status-online", "在线玩家");
        map.put("status-links", "已绑定账号");
        map.put("status-tokens", "今日 token");
        map.put("help-title", "Flavor-HuHoBot-Discord-Bridge 帮助");
        map.put("help-line", "&e/bind <游戏ID或验证码> &7- 绑定 Minecraft 账号");
        map.put("help-header", "帮助");
        map.put("help-hover", "点击填入命令");
        map.put("help-line-format", "<click:suggest_command:'{command}'><hover:show_text:'{hover}'><yellow>{command}</yellow></hover></click> <gray>- {description}</gray>");
        map.put("help-unbind-command", "/fh unbind");
        map.put("help-unbind-description", "解除绑定");
        map.put("help-status-command", "/fh status");
        map.put("help-status-description", "查看状态");
        map.put("help-reload-command", "/fh reload");
        map.put("help-reload-description", "重载所有文件并重连机器人（管理员）");
        map.put("help-help-command", "/fh help");
        map.put("help-help-description", "查看帮助");
        map.put("tool-denied", "&c工具调用被拒绝：{reason}");
        map.put("version-current", "服务器正在使用 Flavor-HuHoBot-Discord-Bridge {version} 版本");
        map.put("version-latest", "最新版本: {version}");
        map.put("version-latest-disabled", "最新版本: 未启用更新检查");
        map.put("version-latest-unknown", "最新版本: 获取失败");
        map.put("version-website", "官网: https://huhobot.mcfwq.top");
        map.put("version-github", "GitHub: https://github.com/dydaozhu/Flavor-HuHoBot-Discord-Bridge");
        map.put("version-modrinth", "Modrinth: https://modrinth.com/plugin/flavor-huhobot-discord-bridge");
        map.put("version-developer", "开发者: dydaozhu");
        map.put("update-available", "发现新版本: {latest}（当前 {current}）");
        map.put("command.agent.description", "AI 管理助手");
        map.put("command.agent.run", "执行一个 AI 任务");
        map.put("command.agent.task", "任务描述");
        map.put("command.agent.stop", "停止当前 AI 任务");
        map.put("command.agent.new", "清除当前 AI 上下文");
        map.put("command.bind.description", "绑定 Minecraft 账号，可绑定多个");
        map.put("command.bind.value", "游戏ID（未开强制绑定）或 5 位验证码（开启强制绑定）");
        map.put("command.unbind.description", "解除指定游戏账号绑定");
        map.put("command.unbind.value", "游戏ID（只有一个账号时可留空）");
        map.put("command.lock.description", "锁定已绑定账号，禁止其进入服务器");
        map.put("command.lock.value", "游戏ID（只有一个账号时可留空）");
        map.put("command.unlock.description", "解锁已绑定账号");
        map.put("command.unlock.value", "游戏ID（只有一个账号时可留空）");
        map.put("command.status.description", "查看服务器与机器人状态");
        map.put("command.online.description", "查看在线玩家");
        map.put("command.motd.description", "查询 Minecraft 服务器的 MOTD");
        map.put("command.motd.address", "服务器地址，留空使用默认地址");
        map.put("command.whitelist.description", "白名单管理");
        map.put("command.whitelist.add", "添加玩家");
        map.put("command.whitelist.remove", "移除玩家");
        map.put("command.whitelist.list", "列出白名单");
        map.put("command.whitelist.player", "玩家名");
        map.put("command.console.description", "执行控制台命令（管理员）");
        map.put("command.console.command", "命令（不含前导 /）");
        map.put("command.help.description", "查看帮助");
        map.put("command.reload.description", "重载所有文件并重连机器人（管理员）");
        map.put("command.version.description", "查看插件版本与相关链接");
        return Map.copyOf(map);
    }
}
