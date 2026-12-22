package com.denisnumb.discord_chat_mod.markdown;

import com.denisnumb.discord_chat_mod.config.configs.MinecraftChatStyleConfig;
import com.denisnumb.discord_chat_mod.discord.model.DiscordMentionData;
import com.denisnumb.discord_chat_mod.utils.ComponentUtils;
import net.minecraft.network.chat.*;

import java.net.URI;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class MarkdownToComponentConverter {
    private MarkdownToComponentConverter() {}

    public static MutableComponent convertTokens(List<MarkdownToken> tokens) {
        return convertTokens(tokens, Map.of());
    }

    public static MutableComponent convertTokens(List<MarkdownToken> tokens, Map<String, DiscordMentionData> mentions) {
        return convertTokens(tokens, mentions, Map.of());
    }

    public static MutableComponent convertTokens(
            List<MarkdownToken> tokens,
            Map<String, DiscordMentionData> mentions,
            Map<Character, Component> inlineComponents
    ) {
        Map<int[], Integer> gradientEnds = new IdentityHashMap<>();
        for (int i = 0; i < tokens.size(); i++) {
            MarkdownToken token = tokens.get(i);
            if (token.isGradient())
                gradientEnds.put(token.gradientColors, i + 1);
        }

        return convertRange(tokens, 0, tokens.size(), null, gradientEnds, mentions, inlineComponents);
    }

    private static MutableComponent convertRange(
            List<MarkdownToken> tokens,
            int start,
            int end,
            int[] enclosingColors,
            Map<int[], Integer> gradientEnds,
            Map<String, DiscordMentionData> mentions,
            Map<Character, Component> inlineComponents
    ) {
        MutableComponent result = Component.empty();

        for (int i = start; i < end;) {
            MarkdownToken token = tokens.get(i);
            int[] colors = token.gradientColors;
            if (!token.isGradient() || colors == enclosingColors) {
                result.append(convertInlineToken(token, mentions, inlineComponents));
                i++;
                continue;
            }

            int rangeEnd = gradientEnds.get(colors);
            Component range = rangeEnd == i + 1
                    ? convertInlineToken(token, mentions, inlineComponents)
                    : convertRange(tokens, i, rangeEnd, colors, gradientEnds, mentions, inlineComponents);
            result.append(ComponentUtils.applyGradientToComponent(range, colors));
            i = rangeEnd;
        }

        return result;
    }

    private static MutableComponent convertInlineToken(
            MarkdownToken token,
            Map<String, DiscordMentionData> mentions,
            Map<Character, Component> inlineComponents
    ) {
        if (inlineComponents.isEmpty())
            return convertText(token, mentions);

        MutableComponent result = null;
        String text = token.text;
        int start = 0;
        for (int i = 0; i < text.length(); i++) {
            Component inline = inlineComponents.get(text.charAt(i));
            if (inline == null)
                continue;

            if (result == null)
                result = Component.empty();
            if (start < i)
                result.append(convertText(token.copyWithText(text.substring(start, i)), mentions));
            result.append(ComponentUtils.applyTokenStyleToComponent(token, inline, false));
            start = i + 1;
        }

        if (result == null)
            return convertText(token, mentions);
        if (start < text.length())
            result.append(convertText(token.copyWithText(text.substring(start)), mentions));
        return result;
    }

    public static MutableComponent convertToken(MarkdownToken token) {
        return convertToken(token, Map.of());
    }

    public static MutableComponent convertToken(MarkdownToken token, Map<String, DiscordMentionData> mentions) {
        return convertTokens(List.of(token), mentions);
    }

    private static MutableComponent convertText(MarkdownToken token, Map<String, DiscordMentionData> mentions) {
        String textPart = token.text;
        MutableComponent component;

        if (mentions.containsKey(textPart)) {
            DiscordMentionData mentionData = mentions.get(textPart);
            textPart = mentionData.prettyMention;
            component = ComponentUtils.buildGradientComponent(textPart, mentionData.colors);

            if (mentionData.memberData != null) {
                component.withStyle(style -> style
                        .withInsertion(mentionData.prettyMention)
                        .withHoverEvent(new HoverEvent.ShowText(Component.literal(mentionData.memberData.discordName)))
                );
            }
        } else if (token.isUrl()) {
            component = ComponentUtils.buildGradientComponent(textPart, MinecraftChatStyleConfig.CHAT_LINK_COLORS.get());
        } else {
            component = Component.literal(textPart);
        }

        if (!textPart.isBlank()) {
            String hoverText = textPart;
            component.withStyle(style -> applyTokenStyle(style, token, hoverText, false));
        }

        return component;
    }

    public static Style buildStyleFromToken(MarkdownToken token, String hoverText) {
        return applyTokenStyle(Style.EMPTY, token, hoverText, null);
    }

    private static Style applyTokenStyle(Style style, MarkdownToken token, String hoverText, Boolean defaultDecoration) {
        style = style.withBold(token.bold ? Boolean.TRUE : defaultDecoration)
                .withItalic(token.italic ? Boolean.TRUE : defaultDecoration)
                .withStrikethrough(token.strikethrough ? Boolean.TRUE : defaultDecoration)
                .withUnderlined(token.underlined ? Boolean.TRUE : defaultDecoration)
                .withObfuscated(token.obfuscated ? Boolean.TRUE : defaultDecoration);

        if (!token.isUrl() && !token.isGradient() && token.isColored())
            style = style.withColor(token.color);

        if (token.obfuscated)
            style = style.withHoverEvent(new HoverEvent.ShowText(Component.literal(hoverText)));

        if (token.isUrl()) {
            String hoverValue = token.obfuscated
                    ? String.format("%s (%s)", hoverText, token.url)
                    : token.url;

            style = style.withHoverEvent(new HoverEvent.ShowText(Component.literal(hoverValue)));
            try {
                style = style.withClickEvent(new ClickEvent.OpenUrl(URI.create(token.url)));
            } catch (IllegalArgumentException ignored) {}
        }

        return style;
    }
}