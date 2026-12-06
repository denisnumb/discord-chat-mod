package com.denisnumb.discord_chat_mod.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.ConfigFormat;
import com.electronwill.nightconfig.core.io.ConfigParser;
import com.electronwill.nightconfig.core.io.ConfigWriter;
import com.electronwill.nightconfig.core.io.ParsingException;
import com.electronwill.nightconfig.core.io.ParsingMode;
import com.electronwill.nightconfig.core.io.WritingException;
import com.electronwill.nightconfig.toml.TomlFormat;
import com.electronwill.nightconfig.toml.TomlWriter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class HeaderTomlFormat implements ConfigFormat<CommentedConfig> {
    private static final TomlFormat TOML = TomlFormat.instance();
    private static final int HEADER_SCAN_LIMIT = 4096;
    private static final Pattern GENERATED_HEADER = Pattern.compile(
            "\\A# ┌─+┐\\R# │ Discord & Chat Images (?:Common|Client) Configuration +│\\R"
                    + "(?:# │[^\\r\\n]*│\\R)*# └─+┘\\R(?:\\R)?"
    );

    private final String header;

    HeaderTomlFormat(String configName) {
        List<String> lines = ConfigComments.CONFIG_HEADER_TEMPLATE
                .formatted(configName, ConfigComments.CONFIG_BUILDER_URL, ConfigComments.WIKI_URL)
                .lines().toList();
        int width = lines.stream().mapToInt(String::length).max().orElseThrow();
        String border = "─".repeat(width + 2);
        String newline = System.lineSeparator();

        StringBuilder text = new StringBuilder("# ┌").append(border).append("┐").append(newline);
        for (String line : lines)
            text.append("# │ ").append(line).append(" ".repeat(width - line.length())).append(" │").append(newline);
        header = text.append("# └").append(border).append("┘").append(newline).append(newline).toString();
    }

    @Override
    public ConfigWriter createWriter() {
        TomlWriter writer = TOML.createWriter();
        writer.setWriteTableInlinePredicate(table -> false);
        return (config, output) -> {
            try {
                output.write(header);
            } catch (IOException e) {
                throw new WritingException("Failed to write the configuration header", e);
            }
            writer.write(config, output);
        };
    }

    @Override
    public ConfigParser<CommentedConfig> createParser() {
        ConfigParser<CommentedConfig> parser = TOML.createParser();
        return new ConfigParser<>() {
            @Override
            public ConfigFormat<CommentedConfig> getFormat() {
                return HeaderTomlFormat.this;
            }

            @Override
            public CommentedConfig parse(Reader reader) {
                return parser.parse(skipGeneratedHeader(reader));
            }

            @Override
            public void parse(Reader reader, Config destination, ParsingMode mode) {
                parser.parse(skipGeneratedHeader(reader), destination, mode);
            }
        };
    }

    private static Reader skipGeneratedHeader(Reader reader) {
        BufferedReader buffered = new BufferedReader(reader);
        try {
            buffered.mark(HEADER_SCAN_LIMIT + 1);
            char[] prefix = new char[HEADER_SCAN_LIMIT];
            int length = 0;
            while (length < prefix.length) {
                int read = buffered.read(prefix, length, prefix.length - length);
                if (read == -1)
                    break;
                length += read;
            }
            buffered.reset();

            Matcher matcher = GENERATED_HEADER.matcher(new String(prefix, 0, length));
            if (matcher.lookingAt())
                buffered.skip(matcher.end());
            return buffered;
        } catch (IOException e) {
            throw new ParsingException("Failed to read the configuration header", e);
        }
    }

    @Override
    public CommentedConfig createConfig(Supplier<Map<String, Object>> mapCreator) {
        return TOML.createConfig(mapCreator);
    }

    @Override
    public CommentedConfig createConcurrentConfig() {
        return TOML.createConcurrentConfig();
    }

    @Override
    public boolean supportsComments() {
        return TOML.supportsComments();
    }

    @Override
    public boolean supportsType(Class<?> type) {
        return TOML.supportsType(type);
    }
}
