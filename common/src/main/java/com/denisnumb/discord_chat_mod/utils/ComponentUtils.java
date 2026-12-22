package com.denisnumb.discord_chat_mod.utils;

import com.denisnumb.discord_chat_mod.config.configs.MinecraftChatStyleConfig;
import com.denisnumb.discord_chat_mod.locale.DiscordLocaleProvider;
import com.denisnumb.discord_chat_mod.markdown.MarkdownToken;
import net.minecraft.network.chat.*;
import net.minecraft.network.chat.contents.TranslatableContents;

import java.net.URI;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.denisnumb.discord_chat_mod.markdown.MarkdownToComponentConverter.buildStyleFromToken;
import static com.denisnumb.discord_chat_mod.utils.JavaUtils.codePointLength;

public final class ComponentUtils {
    private ComponentUtils() {}

    public static MutableComponent wrapInSquareBrackets(Component component) {
        return net.minecraft.network.chat.ComponentUtils.wrapInSquareBrackets(component);
    }

    public static MutableComponent applyTokenStyleToComponent(MarkdownToken placeholderToken, Component value) {
        return applyTokenStyleToComponent(placeholderToken, value, true);
    }

    public static MutableComponent applyTokenStyleToComponent(MarkdownToken token, Component value, boolean applyGradient) {
        String hoverText = token.obfuscated ? value.getString() : token.text;
        MutableComponent styled = applyStyleRecursive(value, buildStyleFromToken(token, hoverText), true);

        return applyGradient && token.isGradient()
                ? applyGradientToComponent(styled, token.gradientColors)
                : styled;
    }

    public static MutableComponent buildUrlComponent(String text, String url, boolean addHoverEvent) {
        return buildUrlComponent(Component.literal(text), url, addHoverEvent);
    }

    public static MutableComponent buildUrlComponent(Component component, String url, boolean addHoverEvent) {
        return applyGradientToComponent(component, MinecraftChatStyleConfig.CHAT_LINK_COLORS.get()).withStyle(style -> {
            if (addHoverEvent){
                style = style.withHoverEvent(new HoverEvent.ShowText(Component.literal(url)));
            }

            try {
                style = style.withClickEvent(new ClickEvent.OpenUrl(URI.create(url)));
            } catch (IllegalArgumentException ignored) {}

            return style;
        });
    }

    public static MutableComponent buildGradientComponent(String text, int[] gradientColors) {
        return applyGradientToComponent(Component.literal(text), gradientColors);
    }

    public static MutableComponent applyGradientToComponent(Component component, int[] gradientColors) {
        if (gradientColors == null || gradientColors.length == 0)
            return component.copy();

        Component resolved = resolveTranslatable(component);
        List<Component> flat = resolved.toFlatList(resolved.getStyle());

        int gradientLength = 0;
        if (gradientColors.length > 1) {
            for (Component part : flat) {
                if (part.getStyle().getColor() == null)
                    gradientLength += codePointLength(part.plainCopy().getString());
            }
        }

        boolean solidColor = gradientColors.length == 1;
        TextColor solid = solidColor ? TextColor.fromRgb(gradientColors[0]) : null;
        int segments = Math.max(gradientColors.length - 1, 1);

        MutableComponent result = Component.empty();
        int index = 0;

        for (Component part : flat) {
            String text = part.plainCopy().getString();
            if (text.isEmpty())
                continue;

            Style partStyle = part.getStyle();
            boolean hasOwnColor = partStyle.getColor() != null;
            Style visual = visualOnly(partStyle);
            Style interaction = interactionOnly(partStyle);

            if (hasOwnColor || solidColor) {
                Style color = hasOwnColor ? visual : visual.withColor(solid);
                Style finalStyle = color
                        .withHoverEvent(interaction.getHoverEvent())
                        .withClickEvent(interaction.getClickEvent())
                        .withInsertion(interaction.getInsertion());
                result.append(Component.literal(text).setStyle(finalStyle));
                continue;
            }

            MutableComponent group = Component.empty().setStyle(interaction);

            int i = 0;
            while (i < text.length()) {
                int cp = text.codePointAt(i);
                int charCount = Character.charCount(cp);
                String ch = text.substring(i, i + charCount);

                int color = ColorUtils.interpolateGradient(
                        gradientColors, segments,
                        gradientLength <= 1 ? 0.0 : (double) index / (gradientLength - 1));
                Style charStyle = visual.withColor(TextColor.fromRgb(color));
                index++;

                group.append(Component.literal(ch).setStyle(charStyle));
                i += charCount;
            }

            result.append(group);
        }

        return result;
    }

    private static MutableComponent applyStyleRecursive(Component component, Style underlay, boolean isRoot) {
        Style layer = isRoot ? underlay : visualOnly(underlay);
        Style merged = component.getStyle().applyTo(layer);
        if (layer.isBold()) merged = merged.withBold(true);
        if (layer.isItalic()) merged = merged.withItalic(true);
        if (layer.isUnderlined()) merged = merged.withUnderlined(true);
        if (layer.isStrikethrough()) merged = merged.withStrikethrough(true);
        if (layer.isObfuscated()) merged = merged.withObfuscated(true);

        MutableComponent copy = component.plainCopy().setStyle(merged);
        TextColor color = component.getStyle().getColor();
        Style childUnderlay = color == null
                ? underlay
                : underlay.withColor(color);

        for (Component sibling : component.getSiblings())
            copy.append(applyStyleRecursive(sibling, childUnderlay, false));

        return copy;
    }

    private static final Pattern FORMAT_PATTERN = Pattern.compile("%(?:(\\d+)\\$)?([A-Za-z%])");

    private static MutableComponent resolveTranslatable(Component component) {
        MutableComponent resolved = component.getContents() instanceof TranslatableContents tc
                ? formatTranslatable(DiscordLocaleProvider.getTranslate(tc.getKey()), tc.getArgs())
                : component.plainCopy();

        resolved.setStyle(component.getStyle());
        for (Component sibling : component.getSiblings())
            resolved.append(resolveTranslatable(sibling));

        return resolved;
    }

    private static MutableComponent formatTranslatable(String template, Object[] args) {
        MutableComponent result = Component.empty();
        Matcher matcher = FORMAT_PATTERN.matcher(template);

        int last = 0;
        int sequentialIndex = 0;

        while (matcher.find()) {
            if (matcher.start() > last)
                result.append(Component.literal(template.substring(last, matcher.start())));

            String positional = matcher.group(1);
            char type = matcher.group(2).charAt(0);

            if (type == '%') {
                result.append(Component.literal("%"));
            } else {
                int argIndex = positional != null
                        ? Integer.parseInt(positional) - 1
                        : sequentialIndex++;

                if (argIndex >= 0 && argIndex < args.length)
                    result.append(argToComponent(args[argIndex]));
                else
                    result.append(Component.literal(matcher.group()));
            }

            last = matcher.end();
        }

        if (last < template.length())
            result.append(Component.literal(template.substring(last)));

        return result;
    }

    private static Component argToComponent(Object arg) {
        if (arg instanceof Component c)
            return resolveTranslatable(c);
        if (arg instanceof FormattedText ft)
            return Component.literal(ft.getString());
        return Component.literal(String.valueOf(arg));
    }

    private static Style interactionOnly(Style style) {
        return Style.EMPTY
                .withHoverEvent(style.getHoverEvent())
                .withClickEvent(style.getClickEvent())
                .withInsertion(style.getInsertion());
    }

    private static Style visualOnly(Style style) {
        return style
                .withHoverEvent(null)
                .withClickEvent(null)
                .withInsertion(null);
    }
}
