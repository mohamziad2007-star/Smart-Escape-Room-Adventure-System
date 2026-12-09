package storage;

import exceptions.InvalidUserDataException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SimpleJson {

    private SimpleJson() {
    }

    /**
     * Serializes a Java value into a pretty-printed JSON string.
     */
    public static String toJson(Object value) {
        StringBuilder sb = new StringBuilder();
        writeValue(value, sb, 0);
        sb.append(System.lineSeparator());
        return sb.toString();
    }

    /**
     * Parses a JSON string that represents a JSON object into an insertion-ordered
     * map.
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseObject(String json) {
        Object parsed = parse(json);
        if (!(parsed instanceof Map<?, ?>)) {
            throw new InvalidUserDataException("Expected a JSON object at top level.");
        }
        return (Map<String, Object>) parsed;
    }

    /**
     * Parses any valid JSON value.
     */
    public static Object parse(String json) {
        if (json == null || json.trim().isEmpty()) {
            throw new InvalidUserDataException("JSON content must not be blank.");
        }
        Parser parser = new Parser(json);
        Object value = parser.readValue();
        parser.skipWhitespace();
        if (parser.hasMore()) {
            throw new InvalidUserDataException("Unexpected trailing JSON content at position " + parser.pos + ".");
        }
        return value;
    }

    private static void writeValue(Object value, StringBuilder sb, int indent) {
        if (value == null) {
            sb.append("null");
        } else if (value instanceof String) {
            writeString((String) value, sb);
        } else if (value instanceof Boolean) {
            sb.append((Boolean) value ? "true" : "false");
        } else if (value instanceof Number) {
            if (value instanceof Double) {
                double d = (Double) value;
                if (Double.isNaN(d) || Double.isInfinite(d)) {
                    throw new InvalidUserDataException("JSON does not support NaN or Infinite numbers.");
                }
            } else if (value instanceof Float) {
                float f = (Float) value;
                if (Float.isNaN(f) || Float.isInfinite(f)) {
                    throw new InvalidUserDataException("JSON does not support NaN or Infinite numbers.");
                }
            }
            sb.append(value);
        } else if (value instanceof Enum<?>) {
            writeString(((Enum<?>) value).name(), sb);
        } else if (value instanceof Map<?, ?>) {
            writeMap((Map<?, ?>) value, sb, indent);
        } else if (value instanceof Collection<?>) {
            writeCollection((Collection<?>) value, sb, indent);
        } else {
            writeString(value.toString(), sb);
        }
    }

    private static void writeMap(Map<?, ?> map, StringBuilder sb, int indent) {
        if (map.isEmpty()) {
            sb.append("{}");
            return;
        }
        sb.append("{\n");
        int i = 0;
        int size = map.size();
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            appendIndent(sb, indent + 2);
            writeString(String.valueOf(entry.getKey()), sb);
            sb.append(": ");
            writeValue(entry.getValue(), sb, indent + 2);
            if (++i < size) {
                sb.append(',');
            }
            sb.append('\n');
        }
        appendIndent(sb, indent);
        sb.append('}');
    }

    private static void writeCollection(Collection<?> collection, StringBuilder sb, int indent) {
        if (collection.isEmpty()) {
            sb.append("[]");
            return;
        }
        sb.append("[\n");
        int i = 0;
        int size = collection.size();
        for (Object item : collection) {
            appendIndent(sb, indent + 2);
            writeValue(item, sb, indent + 2);
            if (++i < size) {
                sb.append(',');
            }
            sb.append('\n');
        }
        appendIndent(sb, indent);
        sb.append(']');
    }

    private static void writeString(String text, StringBuilder sb) {
        sb.append('"');
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                    break;
            }
        }
        sb.append('"');
    }

    private static void appendIndent(StringBuilder sb, int indent) {
        for (int i = 0; i < indent; i++) {
            sb.append(' ');
        }
    }

    private static final class Parser {
        private final String input;
        private int pos = 0;

        private Parser(String input) {
            this.input = input;
        }

        private boolean hasMore() {
            return pos < input.length();
        }

        private void skipWhitespace() {
            while (pos < input.length()) {
                char c = input.charAt(pos);
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                    pos++;
                } else {
                    break;
                }
            }
        }

        private Object readValue() {
            skipWhitespace();
            if (!hasMore()) {
                throw new InvalidUserDataException("Unexpected end of JSON input.");
            }
            char c = input.charAt(pos);
            switch (c) {
                case '{':
                    return readObject();
                case '[':
                    return readArray();
                case '"':
                    return readString();
                case 't':
                    return readLiteral("true", Boolean.TRUE);
                case 'f':
                    return readLiteral("false", Boolean.FALSE);
                case 'n':
                    return readLiteral("null", null);
                default:
                    if (c == '-' || (c >= '0' && c <= '9')) {
                        return readNumber();
                    }
                    throw new InvalidUserDataException("Unexpected character '" + c + "' at position " + pos + ".");
            }
        }

        private Map<String, Object> readObject() {
            expect('{');
            Map<String, Object> map = new LinkedHashMap<>();
            skipWhitespace();
            if (peek('}')) {
                pos++;
                return map;
            }
            while (true) {
                skipWhitespace();
                if (!peek('"')) {
                    throw new InvalidUserDataException("Expected string key at position " + pos + ".");
                }
                String key = readString();
                skipWhitespace();
                expect(':');
                Object value = readValue();
                map.put(key, value);
                skipWhitespace();
                if (peek(',')) {
                    pos++;
                } else if (peek('}')) {
                    pos++;
                    return map;
                } else {
                    throw new InvalidUserDataException("Expected ',' or '}' at position " + pos + ".");
                }
            }
        }

        private List<Object> readArray() {
            expect('[');
            List<Object> list = new ArrayList<>();
            skipWhitespace();
            if (peek(']')) {
                pos++;
                return list;
            }
            while (true) {
                list.add(readValue());
                skipWhitespace();
                if (peek(',')) {
                    pos++;
                } else if (peek(']')) {
                    pos++;
                    return list;
                } else {
                    throw new InvalidUserDataException("Expected ',' or ']' at position " + pos + ".");
                }
            }
        }

        private String readString() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (hasMore()) {
                char c = input.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\') {
                    if (!hasMore()) {
                        throw new InvalidUserDataException("Unterminated escape sequence in JSON string.");
                    }
                    char esc = input.charAt(pos++);
                    switch (esc) {
                        case '"':
                            sb.append('"');
                            break;
                        case '\\':
                            sb.append('\\');
                            break;
                        case '/':
                            sb.append('/');
                            break;
                        case 'b':
                            sb.append('\b');
                            break;
                        case 'f':
                            sb.append('\f');
                            break;
                        case 'n':
                            sb.append('\n');
                            break;
                        case 'r':
                            sb.append('\r');
                            break;
                        case 't':
                            sb.append('\t');
                            break;
                        case 'u':
                            sb.append(readUnicodeEscape());
                            break;
                        default:
                            throw new InvalidUserDataException(
                                    "Invalid escape '\\" + esc + "' at position " + (pos - 1) + ".");
                    }
                } else if (c < 0x20) {
                    throw new InvalidUserDataException(
                            "Unescaped control character in JSON string at position " + (pos - 1) + ".");
                } else {
                    sb.append(c);
                }
            }
            throw new InvalidUserDataException("Unterminated JSON string.");
        }

        private char readUnicodeEscape() {
            if (pos + 4 > input.length()) {
                throw new InvalidUserDataException("Incomplete unicode escape at position " + pos + ".");
            }
            String hex = input.substring(pos, pos + 4);
            pos += 4;
            try {
                return (char) Integer.parseInt(hex, 16);
            } catch (NumberFormatException ex) {
                throw new InvalidUserDataException("Invalid unicode escape '\\u" + hex + "'.");
            }
        }

        private Object readLiteral(String literal, Object value) {
            if (!input.startsWith(literal, pos)) {
                throw new InvalidUserDataException("Invalid literal at position " + pos + ".");
            }
            pos += literal.length();
            return value;
        }

        private Number readNumber() {
            int start = pos;
            if (peek('-')) {
                pos++;
            }
            readDigits();
            boolean isDecimal = false;
            if (peek('.')) {
                isDecimal = true;
                pos++;
                readDigits();
            }
            if (peek('e') || peek('E')) {
                isDecimal = true;
                pos++;
                if (peek('+') || peek('-')) {
                    pos++;
                }
                readDigits();
            }
            String raw = input.substring(start, pos);
            try {
                if (isDecimal) {
                    return Double.parseDouble(raw);
                }
                return Long.parseLong(raw);
            } catch (NumberFormatException ex) {
                throw new InvalidUserDataException("Invalid JSON number '" + raw + "'.");
            }
        }

        private void readDigits() {
            int start = pos;
            while (hasMore()) {
                char c = input.charAt(pos);
                if (c >= '0' && c <= '9') {
                    pos++;
                } else {
                    break;
                }
            }
            if (pos == start) {
                throw new InvalidUserDataException("Expected digit at position " + pos + ".");
            }
        }

        private boolean peek(char expected) {
            return hasMore() && input.charAt(pos) == expected;
        }

        private void expect(char expected) {
            if (!hasMore() || input.charAt(pos) != expected) {
                throw new InvalidUserDataException("Expected '" + expected + "' at position " + pos + ".");
            }
            pos++;

        }
    }
}
