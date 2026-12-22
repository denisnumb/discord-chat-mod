package com.denisnumb.discord_chat_mod.chat.template;

import com.denisnumb.discord_chat_mod.markdown.MarkdownParser;
import com.denisnumb.discord_chat_mod.markdown.MarkdownToComponentConverter;
import com.denisnumb.discord_chat_mod.markdown.MarkdownToken;
import com.denisnumb.discord_chat_mod.utils.ComponentUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.*;
import java.util.function.BiFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


public final class MessageTemplate<T extends MessageType> {
    private final String rawTemplate;
    private final List<MarkdownToken> tokens;
    private final Pattern availableParametersPattern;
    private final TemplateParameter.Translatable translatableParam;

    public MessageTemplate(String rawTemplate, T type) {
        this.rawTemplate = rawTemplate;

        String markdownSafeParametersTemplate = replaceMarkdownUnsafeParameters(rawTemplate);
        this.tokens = MarkdownParser.parseMarkdown(markdownSafeParametersTemplate);

        Set<TemplatePlaceholder> presentPlaceholders = scanPresentPlaceholders(markdownSafeParametersTemplate);
        this.availableParametersPattern = buildOrPattern(
                presentPlaceholders.stream()
                        .filter(type.availableParameters()::contains)
                        .toList()
        );

        this.translatableParam = type.translatable()
                .filter(presentPlaceholders::contains)
                .orElse(null);
    }

    public String getRawTemplate() {
        return rawTemplate;
    }

    public Component applyParameters(MessageType.MessageParamsBuilder<T> params) {
        Map<TemplatePlaceholder, Component> values = params.build();
        return translatableParam != null
                ? renderTranslatable(translatableParam, values)
                : renderPlain(tokens, availableParametersPattern, (parameter, token) -> values.get(parameter));
    }

    private Component renderTranslatable(
            TemplateParameter.Translatable translatableParam,
            Map<TemplatePlaceholder, Component> parameterToComponent
    ) {
        List<TemplatePlaceholder> args = translatableParam.getOrderedArgs();
        Map<TemplatePlaceholder, MarkdownToken> argsStyles = parseParameterStyles(args);

        Set<TemplatePlaceholder> remainingParams = new HashSet<>(parameterToComponent.keySet());
        args.forEach(remainingParams::remove);
        remainingParams.add(translatableParam);

        Map<int[], Component> translations = new IdentityHashMap<>();
        return renderPlain(removeParametersFromTemplate(args), buildOrPattern(remainingParams), (parameter, token) -> {
            if (parameter != translatableParam)
                return parameterToComponent.get(parameter);

            return translations.computeIfAbsent(token.gradientColors, colors -> {
                Object[] values = new Object[args.size()];
                for (int i = 0; i < args.size(); i++) {
                    TemplatePlaceholder arg = args.get(i);
                    Component value = parameterToComponent.getOrDefault(arg, Component.empty());
                    MarkdownToken style = argsStyles.get(arg);
                    values[i] = style == null
                            ? value.copy()
                            : ComponentUtils.applyTokenStyleToComponent(style, value, style.gradientColors != colors);
                }

                return Component.translatable(translatableParam.translationKey(), values);
            });
        });
    }

    private static MutableComponent renderPlain(
            List<MarkdownToken> templateTokens,
            Pattern pattern,
            BiFunction<TemplatePlaceholder, MarkdownToken, Component> resolveParameter
    ) {
        BitSet usedCharacters = new BitSet();
        for (MarkdownToken token : templateTokens)
            token.text.chars().forEach(usedCharacters::set);
        usedCharacters.set(Character.MIN_SURROGATE, Character.MAX_SURROGATE + 1);

        Map<Component, Character> markers = new IdentityHashMap<>();
        Map<Character, Component> inlineComponents = new HashMap<>();
        List<MarkdownToken> markedTokens = new ArrayList<>(templateTokens.size());

        for (MarkdownToken token : templateTokens) {
            String markedText = pattern.matcher(token.text).replaceAll(match -> {
                Component value = resolveParameter.apply(TemplateParameter.fromString(match.group()), token);
                if (value == null)
                    return "";

                char marker = markers.computeIfAbsent(value, component -> {
                    int code = usedCharacters.nextClearBit(0xE000);
                    if (code > 0xF8FF)
                        code = usedCharacters.nextClearBit(0);
                    if (code > Character.MAX_VALUE)
                        throw new IllegalArgumentException("No free character for a template placeholder");

                    usedCharacters.set(code);
                    inlineComponents.put((char) code, component);
                    return (char) code;
                });

                return Matcher.quoteReplacement(String.valueOf(marker));
            });

            if (!markedText.isEmpty())
                markedTokens.add(markedText.equals(token.text) ? token : token.copyWithText(markedText));
        }

        return MarkdownToComponentConverter.convertTokens(markedTokens, Map.of(), inlineComponents);
    }

    public Map<TemplatePlaceholder, MarkdownToken> parseParameterStyles(Collection<TemplatePlaceholder> parameters) {
        Map<TemplatePlaceholder, MarkdownToken> result = new HashMap<>();
        Pattern pattern = buildOrPattern(parameters);

        for (MarkdownToken token : tokens) {
            Matcher matcher = pattern.matcher(token.text);
            while (matcher.find())
                result.put(TemplateParameter.fromString(matcher.group()), token);
        }
        return result;
    }

    private List<MarkdownToken> removeParametersFromTemplate(Collection<TemplatePlaceholder> parameters) {
        Pattern pattern = buildOrPattern(parameters);
        List<MarkdownToken> result = new ArrayList<>();
        boolean pendingSpaceTrim = false;

        for (MarkdownToken token : tokens) {
            boolean hadPlaceholder = pattern.matcher(token.text).find();
            String cleaned = pattern.matcher(token.text).replaceAll("");

            if (hadPlaceholder) {
                cleaned = cleaned.stripLeading();
                pendingSpaceTrim = true;
            } else if (pendingSpaceTrim) {
                cleaned = cleaned.stripLeading();
                pendingSpaceTrim = false;
            }

            if (!cleaned.isEmpty())
                result.add(token.copyWithText(cleaned));
        }
        return result;
    }

    private static Pattern buildOrPattern(Collection<? extends TemplatePlaceholder> parameters) {
        if (parameters.isEmpty())
            return Pattern.compile("(?!)");

        return Pattern.compile(parameters.stream()
                .map(parameter -> Pattern.quote(parameter.getMarkdownSafePlaceholder()))
                .collect(Collectors.joining("|")));
    }

    private static Set<TemplatePlaceholder> scanPresentPlaceholders(String rawTemplate) {
        Set<TemplatePlaceholder> result = new HashSet<>();
        for (TemplateParameter placeholder : TemplateParameter.values())
            if (rawTemplate.contains(placeholder.getMarkdownSafePlaceholder()))
                result.add(placeholder);
        for (TemplateParameter.Translatable placeholder : TemplateParameter.Translatable.values())
            if (rawTemplate.contains(placeholder.getMarkdownSafePlaceholder()))
                result.add(placeholder);

        return result;
    }

    private static String replaceMarkdownUnsafeParameters(String rawTemplate) {
        String markdownSafeTemplate = rawTemplate;
        for (TemplatePlaceholder param : TemplateParameter.values())
            if (!param.getPlaceholder().equals(param.getMarkdownSafePlaceholder()))
                markdownSafeTemplate = markdownSafeTemplate.replace(param.getPlaceholder(), param.getMarkdownSafePlaceholder());

        for (TemplatePlaceholder param : TemplateParameter.Translatable.values())
            if (!param.getPlaceholder().equals(param.getMarkdownSafePlaceholder()))
                markdownSafeTemplate = markdownSafeTemplate.replace(param.getPlaceholder(), param.getMarkdownSafePlaceholder());

        return markdownSafeTemplate;
    }
}