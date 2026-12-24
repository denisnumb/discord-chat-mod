package com.denisnumb.discord_chat_mod.linking.features;

import com.denisnumb.discord_chat_mod.config.configs.AccountLinkingConfig;
import com.denisnumb.discord_chat_mod.discord.data_providers.ChannelMembersProvider;
import com.denisnumb.discord_chat_mod.discord.model.DiscordGuildContext;
import com.denisnumb.discord_chat_mod.linking.AccountLinkService;
import com.denisnumb.discord_chat_mod.linking.discord.LinkingDiscordUtils;
import com.denisnumb.discord_chat_mod.linking.model.AccountLink;
import com.denisnumb.discord_chat_mod.utils.ColorUtils;
import com.denisnumb.discord_chat_mod.utils.ComponentUtils;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.RoleColors;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.utils.MarkdownSanitizer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.denisnumb.discord_chat_mod.DiscordChatMod.isDiscordConnected;
import static com.denisnumb.discord_chat_mod.DiscordChatMod.jda;

public final class LinkedPlayerDisplayName {
    private LinkedPlayerDisplayName() {}

    public static Component apply(ServerPlayer player, Component displayName) {
        boolean useName = AccountLinkingConfig.USE_DISCORD_DISPLAY_NAME.get();
        boolean useColor = AccountLinkingConfig.USE_DISCORD_ROLE_COLOR.get();
        if ((!useName && !useColor) || !AccountLinkingConfig.ENABLED.get())
            return displayName;

        AccountLink link = AccountLinkService.getByUuid(player.getUUID()).orElse(null);
        if (link == null)
            return displayName;

        String profileName = player.getGameProfile().name();
        Pattern namePattern = Pattern.compile("(?<![\\p{L}\\p{N}_])" + Pattern.quote(profileName) + "(?![\\p{L}\\p{N}_])");
        List<NamePart> matches = new ArrayList<>(2);
        findNameParts(displayName, namePattern, false, matches);
        if (matches.size() != 1)
            return displayName;

        NamePart namePart = matches.getFirst();
        boolean applyRoleColor = useColor && !namePart.hasColor();
        Member member = useName || applyRoleColor ? findDiscordMember(link) : null;
        String discordName = useName ? getDiscordName(link, member) : null;
        int[] roleColors = applyRoleColor ? getRoleColors(member) : null;
        if ((discordName == null || discordName.equals(profileName)) && roleColors == null)
            return displayName;

        String name = discordName == null ? profileName : discordName;
        return replaceNamePart(displayName, namePart, name, roleColors);
    }

    public static String escapeForDiscord(ServerPlayer player, String displayName) {
        String discordName = getLinkedDiscordName(player);
        if (discordName == null || discordName.equals(player.getGameProfile().name()) || !displayName.contains(discordName))
            return displayName;

        return displayName.replace(discordName, escapeDiscordName(discordName, true));
    }

    public static String formatString(ServerPlayer player, boolean escapeMarkdown) {
        String profileName = player.getGameProfile().name();
        String discordName = getLinkedDiscordName(player);
        if (discordName == null || discordName.equals(profileName))
            return escapeMarkdown ? profileName.replace("_", "\\_") : profileName;

        return escapeDiscordName(discordName, escapeMarkdown);
    }

    private static String escapeDiscordName(String name, boolean escapeMarkdown) {
        String escaped = escapeMarkdown
                ? MarkdownSanitizer.escape(name)
                : name.replace('`', 'ˋ');

        return escaped.replace("@", "@\u200B");
    }

    private static @Nullable String getLinkedDiscordName(ServerPlayer player) {
        if (!AccountLinkingConfig.USE_DISCORD_DISPLAY_NAME.get() || !AccountLinkingConfig.ENABLED.get())
            return null;

        AccountLink link = AccountLinkService.getByUuid(player.getUUID()).orElse(null);
        return link == null ? null : getDiscordName(link, findDiscordMember(link));
    }

    private static @Nullable String getDiscordName(AccountLink link, @Nullable Member member) {
        if (!isDiscordConnected())
            return null;

        String name;
        if (member != null) {
            name = ChannelMembersProvider.getMemberDisplayName(member);
        } else {
            User user = jda.getUserById(link.discordId());
            if (user == null)
                return null;

            name = user.getEffectiveName();
        }

        return name.isBlank() || name.codePoints().anyMatch(c -> Character.isISOControl(c) || c == '§') ? null : name;
    }

    private static @Nullable Member findDiscordMember(AccountLink link) {
        for (DiscordGuildContext context : LinkingDiscordUtils.getGuilds()) {
            Member member = context.getMember(link.discordId());
            if (member != null)
                return member;
        }

        return null;
    }

    private static int @Nullable [] getRoleColors(@Nullable Member member) {
        if (member == null)
            return null;

        RoleColors colors = member.getColors();
        return colors.isDefault() ? null : ColorUtils.parseRoleColors(colors);
    }

    private static void findNameParts(Component component, Pattern pattern, boolean inheritedColor, List<NamePart> matches) {
        boolean hasColor = inheritedColor || component.getStyle().getColor() != null;
        if (component.getContents() instanceof PlainTextContents literal && !literal.text().isEmpty()) {
            Matcher matcher = pattern.matcher(literal.text());
            while (matches.size() < 2 && matcher.find())
                matches.add(new NamePart(component, literal.text(), matcher.start(), matcher.end(), hasColor));
        }

        for (Component sibling : component.getSiblings()) {
            if (matches.size() > 1)
                return;
            findNameParts(sibling, pattern, hasColor, matches);
        }
    }

    private static Component replaceNamePart(Component component, NamePart part, String name, int @Nullable [] roleColors) {
        MutableComponent result;
        if (component == part.component()) {
            Style style = component.getStyle();
            String before = part.text().substring(0, part.start());
            String after = part.text().substring(part.end());
            if (roleColors == null) {
                result = Component.literal(before + name + after).setStyle(style);
            } else {
                result = Component.literal(before).setStyle(style)
                        .append(ComponentUtils.buildGradientComponent(name, roleColors));
                if (!after.isEmpty())
                    result.append(Component.literal(after));
            }
        } else {
            result = component.plainCopy().setStyle(component.getStyle());
        }

        for (Component sibling : component.getSiblings())
            result.append(replaceNamePart(sibling, part, name, roleColors));
        return result;
    }

    private record NamePart(Component component, String text, int start, int end, boolean hasColor) {}
}
