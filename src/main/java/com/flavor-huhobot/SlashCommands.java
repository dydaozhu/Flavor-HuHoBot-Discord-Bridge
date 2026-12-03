package com.flavor.huhobot;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.CommandData;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.SubcommandData;
import net.dv8tion.jda.api.utils.FileUpload;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** 所有 Slash 命令。 */
public final class SlashCommands extends ListenerAdapter {

    private final FlavorDiscordBridge plugin;

    public SlashCommands(FlavorDiscordBridge plugin) {
        this.plugin = plugin;
    }

    public static List<CommandData> definitions(FlavorDiscordBridge plugin) {
        Messages i18n = plugin.messages();
        List<CommandData> commands = new ArrayList<>();
        Set<String> used = new HashSet<>();

        String agent = commandName(plugin, "agent", used);
        if (!agent.isBlank()) {
            commands.add(Commands.slash(agent, i18n.discord("command.agent.description")).addSubcommands(
                    new SubcommandData(plugin.config().subcommandName("agent", "run"),
                            i18n.discord("command.agent.run"))
                            .addOption(OptionType.STRING, "task", i18n.discord("command.agent.task"), true),
                    new SubcommandData(plugin.config().subcommandName("agent", "stop"),
                            i18n.discord("command.agent.stop")),
                    new SubcommandData(plugin.config().subcommandName("agent", "new"),
                            i18n.discord("command.agent.new"))
            ));
        }

        String bind = commandName(plugin, "bind", used);
        if (!bind.isBlank()) {
            commands.add(Commands.slash(bind, i18n.discord("command.bind.description"))
                    .addOption(OptionType.STRING, "value", i18n.discord("command.bind.value"), true));
        }
        String unbind = commandName(plugin, "unbind", used);
        if (!unbind.isBlank()) {
            commands.add(Commands.slash(unbind, i18n.discord("command.unbind.description"))
                    .addOption(OptionType.STRING, "value", i18n.discord("command.unbind.value"), false));
        }
        String lock = commandName(plugin, "lock", used);
        if (!lock.isBlank()) {
            commands.add(Commands.slash(lock, i18n.discord("command.lock.description"))
                    .addOption(OptionType.STRING, "value", i18n.discord("command.lock.value"), false));
        }
        String unlock = commandName(plugin, "unlock", used);
        if (!unlock.isBlank()) {
            commands.add(Commands.slash(unlock, i18n.discord("command.unlock.description"))
                    .addOption(OptionType.STRING, "value", i18n.discord("command.unlock.value"), false));
        }
        String status = commandName(plugin, "status", used);
        if (!status.isBlank()) {
            commands.add(Commands.slash(status, i18n.discord("command.status.description")));
        }
        String online = commandName(plugin, "online", used);
        if (!online.isBlank()) {
            commands.add(Commands.slash(online, i18n.discord("command.online.description")));
        }
        String motd = commandName(plugin, "motd", used);
        if (!motd.isBlank()) {
            commands.add(Commands.slash(motd, i18n.discord("command.motd.description"))
                    .addOption(OptionType.STRING, "address", i18n.discord("command.motd.address"), false));
        }
        String whitelist = commandName(plugin, "whitelist", used);
        if (!whitelist.isBlank()) {
            commands.add(Commands.slash(whitelist, i18n.discord("command.whitelist.description")).addSubcommands(
                    new SubcommandData(plugin.config().subcommandName("whitelist", "add"),
                            i18n.discord("command.whitelist.add"))
                            .addOption(OptionType.STRING, "player", i18n.discord("command.whitelist.player"), true),
                    new SubcommandData(plugin.config().subcommandName("whitelist", "remove"),
                            i18n.discord("command.whitelist.remove"))
                            .addOption(OptionType.STRING, "player", i18n.discord("command.whitelist.player"), true),
                    new SubcommandData(plugin.config().subcommandName("whitelist", "list"),
                            i18n.discord("command.whitelist.list"))
            ));
        }
        String console = commandName(plugin, "console", used);
        if (!console.isBlank()) {
            commands.add(Commands.slash(console, i18n.discord("command.console.description"))
                    .addOption(OptionType.STRING, "command", i18n.discord("command.console.command"), true));
        }
        String help = commandName(plugin, "help", used);
        if (!help.isBlank()) {
            commands.add(Commands.slash(help, i18n.discord("command.help.description")));
        }
        String reload = commandName(plugin, "reload", used);
        if (!reload.isBlank()) {
            commands.add(Commands.slash(reload, i18n.discord("command.reload.description")));
        }
        String version = commandName(plugin, "version", used);
        if (!version.isBlank()) {
            commands.add(Commands.slash(version, i18n.discord("command.version.description")));
        }
        return commands;
    }

    private static String commandName(FlavorDiscordBridge plugin, String id, Set<String> used) {
        String name = plugin.config().commandName(id);
        if (used.add(name)) {
            return name;
        }
        plugin.getLogger().warning("commands." + id + " 与其它 Discord 指令重名: " + name);
        String fallback = id;
        return used.add(fallback) ? fallback : "";
    }

    @Override
    public void onSlashCommandInteraction(SlashCommandInteractionEvent event) {
        if (!event.isFromGuild() || event.getGuild() == null) {
            event.reply("此命令只能在服务器频道内使用。").setEphemeral(true).queue();
            return;
        }
        String configured = plugin.config().guildId();
        if (!configured.isBlank() && !configured.equals(event.getGuild().getId())) {
            event.reply("此服务器未授权使用该机器人。").setEphemeral(true).queue();
            return;
        }

        String commandId = plugin.config().commandId(event.getName());
        switch (commandId == null ? "" : commandId) {
            case "agent" -> handleAgent(event);
            case "bind" -> handleBind(event);
            case "unbind" -> handleUnbind(event);
            case "lock" -> handleLock(event, true);
            case "unlock" -> handleLock(event, false);
            case "status" -> handleStatus(event);
            case "online" -> handleOnline(event);
            case "motd" -> handleMotd(event);
            case "whitelist" -> handleWhitelist(event);
            case "console" -> handleConsole(event);
            case "help" -> handleHelp(event);
            case "reload" -> handleReload(event);
            case "version" -> handleVersion(event);
            default -> event.reply(plugin.messages().discord("unknown-command")).setEphemeral(true).queue();
        }
    }

    // ------------------------------------------------------------------ agent

    private void handleAgent(SlashCommandInteractionEvent event) {
        if (!requireAdmin(event)) {
            return;
        }
        String sub = plugin.config().subcommandId("agent", event.getSubcommandName());
        if (sub == null) {
            event.reply(plugin.messages().discord("unknown-command")).setEphemeral(true).queue();
            return;
        }
        switch (sub) {
            case "run" -> {
                OptionMapping taskOption = event.getOption("task");
                String task = taskOption == null ? "" : taskOption.getAsString();
                plugin.agentService().start(event, task);
            }
            case "stop" -> {
                plugin.agentService().stop(event.getGuild().getId(), event.getUser().getId());
                event.reply(plugin.messages().discord("agent-stopped")).setEphemeral(true).queue();
            }
            case "new" -> {
                boolean cleared = plugin.agentService().clearContext(
                        event.getGuild().getId(), event.getUser().getId());
                event.reply(plugin.messages().discord(cleared ? "agent-context-cleared" : "agent-context-busy"))
                        .setEphemeral(true).queue();
            }
            default -> event.reply(plugin.messages().discord("unknown-command")).setEphemeral(true).queue();
        }
    }

    // ------------------------------------------------------------------ link

    private void handleBind(SlashCommandInteractionEvent event) {
        String discordId = event.getUser().getId();
        OptionMapping valueOption = event.getOption("value");
        String value = valueOption == null ? "" : valueOption.getAsString().trim();
        String discordName = event.getMember() == null
                ? event.getUser().getName()
                : event.getMember().getEffectiveName();

        if (plugin.config().bindingForceBind()) {
            if (!value.matches("\\d{5}")) {
                event.reply(plugin.messages().discord("bind-code-required")).setEphemeral(true).queue();
                return;
            }
            if (plugin.links().countByDiscord(discordId) >= plugin.config().linkMaxAccounts()) {
                event.reply(plugin.messages().discord("bind-limit",
                        Map.of("max", String.valueOf(plugin.config().linkMaxAccounts())))).setEphemeral(true).queue();
                return;
            }
            event.deferReply(true).queue();
            Bukkit.getScheduler().runTask(plugin, () -> {
                try {
                    ForceBindService.Result result = plugin.forceBindService().consume(value, discordId);
                    if (result.status() != ForceBindService.Status.OK) {
                        String key = switch (result.status()) {
                            case EXPIRED -> "bind-expired";
                            case RATE_LIMITED -> "bind-rate-limited";
                            default -> "bind-invalid";
                        };
                        event.getHook().sendMessage(plugin.messages().discord(key)).setEphemeral(true).queue();
                        return;
                    }
                    LinkService.Result link = plugin.linkService().completeLink(
                            discordId,
                            discordName,
                            result.pending().playerUuid(),
                            result.pending().playerName(),
                            "force-bind"
                    );
                    String message = switch (link.status()) {
                        case OK -> plugin.messages().discord("bind-success",
                                Map.of("player", result.pending().playerName()));
                        case LIMIT_REACHED -> plugin.messages().discord("bind-limit",
                                Map.of("max", String.valueOf(plugin.config().linkMaxAccounts())));
                        case PLAYER_TAKEN -> plugin.messages().discord("link-player-taken");
                    };
                    event.getHook().sendMessage(message).setEphemeral(true).queue();
                } catch (Throwable error) {
                    plugin.getLogger().warning("强制绑定失败: " + error.getMessage());
                    event.getHook().sendMessage("绑定失败：" + error.getMessage()).setEphemeral(true).queue();
                }
            });
            return;
        }

        if (!value.matches("[A-Za-z0-9_]{1,16}")) {
            event.reply(plugin.messages().discord("bind-name-invalid")).setEphemeral(true).queue();
            return;
        }
        String playerName = value;
        event.deferReply(true).queue();
        Bukkit.getScheduler().runTask(plugin, () -> {
            try {
                LinkService.Result result = plugin.linkService().linkDirect(discordId, discordName, playerName);
                String message = switch (result.status()) {
                    case OK -> plugin.messages().discord("link-success",
                            Map.of("player", result.link() == null ? playerName : result.link().mcName()));
                    case LIMIT_REACHED -> plugin.messages().discord("bind-limit",
                            Map.of("max", String.valueOf(plugin.config().linkMaxAccounts())));
                    case PLAYER_TAKEN -> plugin.messages().discord("link-player-taken");
                };
                event.getHook().sendMessage(message).setEphemeral(true).queue();
            } catch (Throwable error) {
                plugin.getLogger().warning("直接绑定失败: " + error.getMessage());
                event.getHook().sendMessage("绑定失败：" + error.getMessage()).setEphemeral(true).queue();
            }
        });
    }

    private void handleUnbind(SlashCommandInteractionEvent event) {
        LinkStore.Link link = resolveOwnedLink(event);
        if (link == null) {
            return;
        }
        if (plugin.linkService().unlink(event.getUser().getId(), link, true)) {
            event.reply(plugin.messages().discord("unbind-success",
                    Map.of("player", link.mcName()))).setEphemeral(true).queue();
        } else {
            event.reply(plugin.messages().discord("bind-not-owned")).setEphemeral(true).queue();
        }
    }

    private void handleLock(SlashCommandInteractionEvent event, boolean lock) {
        LinkStore.Link link = resolveOwnedLink(event);
        if (link == null) {
            return;
        }
        if (link.locked() == lock) {
            event.reply(plugin.messages().discord(lock ? "lock-already" : "unlock-already",
                    Map.of("player", link.mcName()))).setEphemeral(true).queue();
            return;
        }
        if (plugin.links().setLocked(link.discordId(), link.mcUuid(), lock)) {
            if (lock) {
                Bukkit.getScheduler().runTask(plugin, () -> kickLockedPlayer(link));
            }
            event.reply(plugin.messages().discord(lock ? "lock-success" : "unlock-success",
                    Map.of("player", link.mcName()))).setEphemeral(true).queue();
        } else {
            event.reply(plugin.messages().discord("bind-not-owned")).setEphemeral(true).queue();
        }
    }

    /** 锁定在线玩家时立即踢出；下次登录会由 PlayerLoginEvent 拦截。 */
    private void kickLockedPlayer(LinkStore.Link link) {
        Player online = Bukkit.getPlayerExact(link.mcName());
        if (online == null) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.getUniqueId().toString().equals(link.mcUuid())) {
                    online = player;
                    break;
                }
            }
        }
        if (online != null) {
            online.kick(Text.component(plugin.messages().getPrefixed("lock-kick")));
        }
    }

    /** 解析当前 Discord 用户拥有的账号；没有 ID 时仅在只有一个账号时自动选择。 */
    private LinkStore.Link resolveOwnedLink(SlashCommandInteractionEvent event) {
        String discordId = event.getUser().getId();
        List<LinkStore.Link> links = plugin.links().byDiscordAll(discordId);
        if (links.isEmpty()) {
            event.reply(plugin.messages().discord("link-none")).setEphemeral(true).queue();
            return null;
        }
        OptionMapping option = event.getOption("value");
        String value = option == null ? "" : option.getAsString().trim();
        if (value.isBlank()) {
            if (links.size() == 1) {
                return links.get(0);
            }
            event.reply(plugin.messages().discord("bind-select-account")).setEphemeral(true).queue();
            return null;
        }
        for (LinkStore.Link link : links) {
            if (link.mcName().equalsIgnoreCase(value) || link.mcUuid().equalsIgnoreCase(value)) {
                return link;
            }
        }
        event.reply(plugin.messages().discord("bind-not-owned")).setEphemeral(true).queue();
        return null;
    }

    // ------------------------------------------------------------------ status

    private void sendImage(SlashCommandInteractionEvent event, byte[] image, String filename) {
        if (image == null || image.length == 0) {
            sendErrorImage(event, new IOException("图片为空"));
            return;
        }
        event.getHook().sendMessage(" ")
                .addFiles(FileUpload.fromData(image, filename))
                .setEphemeral(true)
                .queue();
    }

    private void sendImages(SlashCommandInteractionEvent event, List<byte[]> images, String prefix) {
        if (images == null || images.isEmpty()) {
            sendErrorImage(event, new IOException("没有可发送的图片"));
            return;
        }
        for (int i = 0; i < images.size(); i++) {
            event.getHook().sendMessage(" ")
                    .addFiles(FileUpload.fromData(images.get(i), prefix + "-" + (i + 1) + ".png"))
                    .setEphemeral(true)
                    .queue();
        }
    }

    private void sendErrorImage(SlashCommandInteractionEvent event, Throwable error) {
        try {
            byte[] image = plugin.imageService().error(error == null ? "" : error.getMessage());
            event.getHook().sendMessage(" ")
                    .addFiles(FileUpload.fromData(image, "error.png"))
                    .setEphemeral(true)
                    .queue();
        } catch (Throwable renderError) {
            event.getHook().sendMessage(plugin.messages().discord("image-error-message"))
                    .setEphemeral(true)
                    .queue();
        }
    }

    private static List<String> parseWhitelistNames(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        String text = Text.stripColorCodes(raw);
        int colon = Math.max(text.lastIndexOf(':'), text.lastIndexOf('：'));
        if (colon >= 0 && colon + 1 < text.length()) {
            text = text.substring(colon + 1);
        }
        List<String> names = new ArrayList<>();
        java.util.Set<String> ignored = java.util.Set.of(
                "whitelist", "whitelisted", "players", "player", "there", "are", "is",
                "list", "has", "been", "added", "total", "online", "true", "false"
        );
        for (String token : text.split("[^A-Za-z0-9_]+")) {
            if (token.isBlank() || token.length() > 16
                    || token.matches("\\d+")
                    || ignored.contains(token.toLowerCase(java.util.Locale.ROOT))) {
                continue;
            }
            if (!names.contains(token)) {
                names.add(token);
            }
        }
        names.sort(String.CASE_INSENSITIVE_ORDER);
        return names;
    }

    private void handleStatus(SlashCommandInteractionEvent event) {
        Guild guild = event.getGuild();
        if (guild == null) {
            return;
        }
        EmbedBuilder embed = DiscordUtil.base(plugin.messages().discord("status-title"))
                .addField("服务器",
                        Bukkit.getServer().getName() + " " + Bukkit.getServer().getBukkitVersion(), true)
                .addField("Discord",
                        plugin.discordBot().isReady() ? plugin.discordBot().jda().getSelfUser().getName() : "未连接", true)
                .addField("AI Agent",
                        plugin.config().agentEnabled()
                                ? "开启 (" + plugin.config().agentMode() + ")"
                                : "关闭", true)
                .addField("在线玩家", String.valueOf(Bukkit.getOnlinePlayers().size()), true)
                .addField("已绑定账号", String.valueOf(plugin.links().size()), true)
                .addField("今日 token", String.valueOf(plugin.usage().today(guild.getId())), true)
                .setFooter("Flavor-HuHoBot-Discord-Bridge v" + plugin.getDescription().getVersion());
        event.replyEmbeds(embed.build()).queue();
    }

    private void handleOnline(SlashCommandInteractionEvent event) {
        event.deferReply(true).queue();
        Bukkit.getScheduler().runTask(plugin, () -> {
            List<Player> online = new ArrayList<>(Bukkit.getOnlinePlayers());
            List<AvatarService.Request> avatars = online.stream()
                    .map(plugin.avatarService()::request)
                    .toList();
            List<OnlineHistory.Sample> history = plugin.onlineHistory().snapshot();
            String serverName = plugin.config().serverName();
            int maxPlayers = Bukkit.getMaxPlayers();
            String serverIcon = "";
            try {
                var icon = Bukkit.getServer().getServerIcon();
                if (icon != null && !icon.isEmpty()) {
                    serverIcon = icon.getData();
                }
            } catch (Exception ignored) {
            }
            String configuredHost = plugin.config().serverHost();
            String capturedIcon = serverIcon;
            Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
                String icon = capturedIcon;
                if (icon == null || icon.isBlank()) {
                    try {
                        MotdClient.Result status = plugin.motdClient().query(configuredHost);
                        if (status.icon() != null && !status.icon().isBlank()) {
                            icon = status.icon();
                        }
                    } catch (Exception ignored) {
                        // 没有 server-icon.png 且 MOTD 不可用时回退到内置图标
                    }
                }
                try {
                    byte[] image = plugin.imageService().online(serverName, online.size(), maxPlayers,
                            icon, avatars, history);
                    sendImage(event, image, "online.png");
                } catch (Throwable error) {
                    plugin.getLogger().warning("生成在线玩家图片失败: " + error.getMessage());
                    sendErrorImage(event, error);
                }
            });
        });
    }

    // ------------------------------------------------------------------ motd

    private void handleMotd(SlashCommandInteractionEvent event) {
        OptionMapping option = event.getOption("address");
        String address = option == null ? "" : option.getAsString().trim();
        if (address.isBlank()) {
            address = plugin.config().motdDefaultAddress();
        }
        if (address == null || address.isBlank()) {
            event.reply(plugin.messages().discord("motd-no-address")).setEphemeral(true).queue();
            return;
        }

        String target = address;
        event.deferReply(true).queue();
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                MotdClient.Result result = plugin.motdClient().query(target);
                byte[] image = plugin.imageService().motd(result, target);
                sendImage(event, image, "motd.png");
            } catch (Throwable error) {
                plugin.getLogger().warning("生成 MOTD 图片失败: " + error.getMessage());
                sendErrorImage(event, error);
            }
        });
    }

    // ------------------------------------------------------------------ whitelist

    private void handleWhitelist(SlashCommandInteractionEvent event) {
        if (!requireAdmin(event)) {
            return;
        }
        String sub = plugin.config().subcommandId("whitelist", event.getSubcommandName());
        if (sub == null) {
            event.reply(plugin.messages().discord("unknown-command")).setEphemeral(true).queue();
            return;
        }
        if ("list".equals(sub)) {
            event.deferReply(true).queue();
            Bukkit.getScheduler().runTask(plugin, () -> {
                String value = "";
                String listCommand = plugin.config().whitelistListCommand();
                if (listCommand != null && !listCommand.isBlank()) {
                    try {
                        value = Text.stripColorCodes(CommandOutput.run(listCommand));
                    } catch (Throwable error) {
                        plugin.getLogger().warning("执行白名单查询命令失败: " + error.getMessage());
                    }
                }
                List<String> names = parseWhitelistNames(value);
                if (names.isEmpty() && value.isBlank()) {
                    names = Bukkit.getWhitelistedPlayers().stream()
                            .map(OfflinePlayer::getName)
                            .filter(Objects::nonNull)
                            .sorted(String.CASE_INSENSITIVE_ORDER)
                            .toList();
                }
                List<AvatarService.Request> players = names.stream()
                        .map(name -> plugin.avatarService().request(Bukkit.getOfflinePlayer(name)))
                        .toList();
                Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
                    try {
                        List<byte[]> images = plugin.imageService().whitelist(players);
                        sendImages(event, images, "whitelist");
                    } catch (Throwable error) {
                        plugin.getLogger().warning("生成白名单图片失败: " + error.getMessage());
                        sendErrorImage(event, error);
                    }
                });
            });
            return;
        }

        OptionMapping playerOption = event.getOption("player");
        String player = playerOption == null ? "" : playerOption.getAsString().trim();
        if (player.isEmpty() || !player.matches("[A-Za-z0-9_]{1,16}")) {
            event.reply("玩家名不合法。").setEphemeral(true).queue();
            return;
        }
        boolean add = "add".equals(sub);
        event.deferReply(true).queue();
        Bukkit.getScheduler().runTask(plugin, () -> {
            boolean ok = Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                    "whitelist " + (add ? "add " : "remove ") + player);
            plugin.audit().record(event.getUser().getId(), event.getUser().getName(),
                    add ? "whitelist-add" : "whitelist-remove", player, String.valueOf(ok), "");
            event.getHook().sendMessage(ok
                            ? plugin.messages().discord(add ? "whitelist-added" : "whitelist-removed", Map.of("player", player))
                            : "命令执行失败，请确认服务端已开启白名单。")
                    .setEphemeral(true).queue();
        });
    }

    // ------------------------------------------------------------------ console

    private void handleConsole(SlashCommandInteractionEvent event) {
        if (!requireAdmin(event)) {
            return;
        }
        OptionMapping commandOption = event.getOption("command");
        String command = commandOption == null ? "" : commandOption.getAsString().trim();
        while (command.startsWith("/")) {
            command = command.substring(1).trim();
        }
        if (command.isEmpty()) {
            event.reply("命令不能为空。").setEphemeral(true).queue();
            return;
        }
        CommandPolicy.Decision decision = plugin.commandPolicy().check(command);
        if (!decision.allowed()) {
            event.reply(plugin.messages().discord("console-denied", Map.of("reason", decision.reason())))
                    .setEphemeral(true).queue();
            return;
        }
        event.deferReply(true).queue();
        String finalCommand = command;
        Bukkit.getScheduler().runTask(plugin, () -> {
            CommandOutput.Result result = CommandOutput.runResult(finalCommand);
            plugin.audit().record(event.getUser().getId(), event.getUser().getName(),
                    "console", finalCommand, String.valueOf(result.success()), "");
            StringBuilder message = new StringBuilder(plugin.messages().discord("console-executed",
                    Map.of("command", finalCommand)));
            if (!result.success()) {
                message.append("（返回 false）");
            }
            event.getHook().sendMessage(message.toString()).setEphemeral(true).queue();
            if (!result.output().isBlank()) {
                event.getHook().sendMessage("```\n"
                                + Text.truncate(result.output().replace("```", "'''"), 1800)
                                + "\n```")
                        .setEphemeral(true).queue();
            }
        });
    }

    // ------------------------------------------------------------------ help / flavor

    private void handleHelp(SlashCommandInteractionEvent event) {
        String agent = plugin.config().commandName("agent");
        String bind = plugin.config().commandName("bind");
        String unbind = plugin.config().commandName("unbind");
        String lock = plugin.config().commandName("lock");
        String unlock = plugin.config().commandName("unlock");
        String status = plugin.config().commandName("status");
        String online = plugin.config().commandName("online");
        String motd = plugin.config().commandName("motd");
        String whitelist = plugin.config().commandName("whitelist");
        String console = plugin.config().commandName("console");
        String reload = plugin.config().commandName("reload");
        String help = plugin.config().commandName("help");
        String version = plugin.config().commandName("version");
        String agentRun = plugin.config().subcommandName("agent", "run");
        String agentNew = plugin.config().subcommandName("agent", "new");
        String agentStop = plugin.config().subcommandName("agent", "stop");
        String whitelistActions = plugin.config().subcommandName("whitelist", "add") + "|"
                + plugin.config().subcommandName("whitelist", "remove") + "|"
                + plugin.config().subcommandName("whitelist", "list");
        MessageEmbed embed = DiscordUtil.base(plugin.messages().discord("help-title"))
                .setDescription("""
                        `/%s %s <task>` - 让 AI 执行服务器管理任务（管理员）
                        `/%s %s` - 清除当前 AI 上下文
                        `/%s %s` - 停止当前任务
                        `/%s <游戏ID或验证码>` - 未开强制绑定填游戏ID；开启后填5位验证码
                        `/%s [游戏ID]` - 解除指定账号绑定
                        `/%s [游戏ID]` - 锁定账号，禁止进入服务器
                        `/%s [游戏ID]` - 解锁账号
                        `/%s` - 服务器与机器人状态
                        `/%s` - 在线玩家
                        `/%s [地址]` - 查询 Minecraft 服务器的 MOTD
                        `/%s %s` - 白名单管理（管理员）
                        `/%s <command>` - 执行控制台命令（管理员）
                        `/%s` - 重载所有文件并重连机器人（管理员）
                        `/%s` - 查看帮助
                        `/%s` - 查看插件版本与链接
                        """.formatted(agent, agentRun, agent, agentNew, agent, agentStop,
                        bind, unbind, lock, unlock, status, online, motd, whitelist,
                        whitelistActions, console, reload, help, version))
                .setFooter("Flavor-HuHoBot-Discord-Bridge v" + plugin.getDescription().getVersion())
                .build();
        event.replyEmbeds(embed).setEphemeral(true).queue();
    }

    private void handleReload(SlashCommandInteractionEvent event) {
        if (!requireAdmin(event)) {
            return;
        }
        event.reply(plugin.messages().discord("reloaded")).setEphemeral(true).queue();
        Bukkit.getScheduler().runTask(plugin, plugin::reloadAll);
    }

    private void handleVersion(SlashCommandInteractionEvent event) {
        event.deferReply().queue();
        String current = plugin.getDescription().getVersion();
        if (!plugin.config().checkUpdate()) {
            sendVersion(event, current, plugin.messages().get("version-latest-disabled"));
            return;
        }
        plugin.updateChecker().fetchLatestAsync().thenAccept(latest ->
                sendVersion(event, current, latest
                        .map(value -> plugin.messages().get("version-latest", Map.of("version", value)))
                        .orElseGet(() -> plugin.messages().get("version-latest-unknown"))));
    }

    private void sendVersion(SlashCommandInteractionEvent event, String current, String latestLine) {
        String text = String.join("\n",
                plugin.messages().get("version-current", Map.of("version", current)),
                latestLine,
                plugin.messages().get("version-website"),
                plugin.messages().get("version-github"),
                plugin.messages().get("version-modrinth"),
                plugin.messages().get("version-developer"));
        event.getHook().sendMessage(text).queue();
    }

    // ------------------------------------------------------------------ helpers

    private boolean requireAdmin(SlashCommandInteractionEvent event) {
        Member member = event.getMember();
        if (member == null || !plugin.discordBot().isAdmin(member)) {
            event.reply(plugin.messages().discord("no-permission")).setEphemeral(true).queue();
            return false;
        }
        return true;
    }
}
