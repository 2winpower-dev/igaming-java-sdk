package com.twowpower.igaming;

import com.fasterxml.jackson.core.*;
import com.fasterxml.jackson.databind.*;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.module.SimpleModule;
import java.io.IOException;

final class Contract {
    private static final ObjectMapper JSON = new ObjectMapper(JsonFactory.builder()
        .streamReadConstraints(StreamReadConstraints.builder().maxNestingDepth(100).maxTokenCount(100000).maxNumberLength(1000).maxStringLength(2097152).build())
        .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build())
        .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS,
                DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
        .registerModule(new SimpleModule()
            .addSerializer(JsonValue.JsonNumber.class, new JsonSerializer<JsonValue.JsonNumber>() {
                public void serialize(JsonValue.JsonNumber number, JsonGenerator generator,
                                      SerializerProvider provider) throws IOException {
                    generator.writeNumber(JsonValue.JsonNumber.spelling(number.value()));
                }
            })
            .addDeserializer(JsonValue.class, new JsonDeserializer<JsonValue>() {
                public JsonValue deserialize(JsonParser p, DeserializationContext context) throws IOException {
                    return json(context.readTree(p));
                }
                public JsonValue getNullValue(DeserializationContext context) {
                    return JsonValue.JsonNull.INSTANCE;
                }
                public Object getAbsentValue(DeserializationContext context) { return null; }
            })
            .addDeserializer(Location.class, new JsonDeserializer<Location>() {
                public Location deserialize(JsonParser p, DeserializationContext context) throws IOException {
                    return p.currentToken() == JsonToken.VALUE_STRING ? new Location.Field(p.getText())
                            : new Location.Index(p.getDecimalValue().longValueExact());
                }
            }));
    private static final JsonNode SCHEMAS;
    static {
        try (var in = Contract.class.getResourceAsStream("schemas.json")) {
            SCHEMAS = JSON.readTree(in);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    static Map<String, JsonValue> freeze(Class<?> model, Map<String, JsonValue> values) {
        var copy = Map.copyOf(values);
        var fields = SCHEMAS.required(model.getSimpleName()).required("properties");
        if (copy.keySet().stream().anyMatch(fields::has)) throw new SdkException.Input();
        return copy;
    }

    private static JsonValue json(JsonNode value) {
        if (value.isNull()) return JsonValue.JsonNull.INSTANCE;
        if (value.isBoolean()) return new JsonValue.JsonBoolean(value.booleanValue());
        if (value.isNumber()) return new JsonValue.JsonNumber(value.decimalValue());
        if (value.isTextual()) return new JsonValue.JsonString(value.textValue());
        if (value.isArray()) return new JsonValue.JsonArray(value.valueStream().map(Contract::json).toList());
        var members = new HashMap<String, JsonValue>();
        value.properties().forEach(e -> members.put(e.getKey(), json(e.getValue())));
        return new JsonValue.JsonObject(members);
    }

    static byte[] wire(Object model) {
        try {
            return JSON.writeValueAsBytes(model);
        } catch (IOException e) {
            throw new SdkException.Input();
        }
    }

    // Use Jackson's textual tokens before any numeric coercion or tree allocation.
    static void checkNumber(String token) {
        require(token.length() <= 1000);
        int marker = Math.max(token.indexOf('e'), token.indexOf('E'));
        if (marker >= 0) {
            int exponent = Integer.parseInt(token.substring(marker + 1));
            require(exponent >= -2000 && exponent <= 2000);
        }
        JsonValue.JsonNumber.validate(new BigDecimal(token));
    }

    private static JsonNode parse(String text) throws IOException {
        try (var parser = JSON.createParser(text)) {
            while (parser.nextToken() != null) {
                if (parser.currentToken().isNumeric()) checkNumber(parser.getText());
            }
        }
        return JSON.readTree(text);
    }

    static byte[] encode(WageringRequest request) {
        try {
            byte[] bytes = wire(request);
            var node = parse(new String(bytes, StandardCharsets.UTF_8));
            check(node, SCHEMAS.required("WageringRequest"));
            double deposit = request.deposit_amount(), bonus = request.bonus_amount();
            double multiplier = request.wagering_multiplier(), rtp = request.slot_rtp_percent();
            double base = request.wagering_type() == WageringType.DEPOSIT_PLUS_BONUS ? deposit + bonus : bonus;
            require(deposit >= 0 && bonus >= 0 && deposit + bonus > 0 && multiplier > 0
                    && rtp > 0 && rtp <= 100 && Double.isFinite(base * multiplier));
            return bytes;
        } catch (Exception e) {
            throw new SdkException.Input();
        }
    }

    static <T> T decode(byte[] data, Class<T> type) {
        try {
            String text = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(data)).toString();
            JsonNode node = parse(text);
            check(node, SCHEMAS.required(type.getSimpleName()));
            return JSON.treeToValue(node, type);
        } catch (Exception e) {
            throw new SdkException.Response();
        }
    }

    private static void require(boolean ok) {
        if (!ok) throw new IllegalArgumentException();
    }

    private static void check(JsonNode value, JsonNode rule) {
        if (rule.has("anyOf")) {
            var variants = rule.get("anyOf");
            if (variants.get(1).path("type").asText().equals("null")) {
                if (value.isNull()) return;
                rule = variants.get(0);
            } else {
                rule = variants.get(value.isTextual() ? 0 : 1);
            }
        }
        if (rule.has("$ref")) rule = SCHEMAS.at(rule.get("$ref").asText().substring("#/components/schemas".length()));
        String type = rule.path("type").asText("");
        if (!type.isEmpty()) {
            require(switch (type) {
                case "string" -> value.isTextual();
                case "boolean" -> value.isBoolean();
                case "number" -> value.isNumber();
                case "integer" -> value.isNumber() && value.canConvertToLong()
                        && value.decimalValue().stripTrailingZeros().scale() <= 0;
                case "array" -> value.isArray();
                case "object" -> value.isObject();
                default -> false;
            });
        }
        if (value.isObject()) {
            for (var key : rule.path("required")) require(value.has(key.asText()));
            var extras = JSON.createObjectNode();
            for (var field : value.properties()) {
                String key = field.getKey();
                require(StandardCharsets.UTF_8.newEncoder().canEncode(key));
                JsonNode child = rule.path("properties").get(key);
                if (child == null) {
                    extras.set(key, field.getValue());
                    child = rule.path("additionalProperties");
                    require(child.asBoolean(true));
                }
                check(field.getValue(), child);
            }
            if (rule.has("properties") && rule.path("additionalProperties").asBoolean(true)) {
                var object = (ObjectNode) value;
                extras.fieldNames().forEachRemaining(object::remove);
                object.set("extensions", extras);
            }
        } else if (value.isArray()) {
            require(value.size() <= rule.path("maxItems").asInt(Integer.MAX_VALUE));
            for (var item : value) check(item, rule.path("items"));
        } else if (value.isTextual()) {
            String str = value.textValue();
            int size = str.codePointCount(0, str.length());
            require(StandardCharsets.UTF_8.newEncoder().canEncode(str)
                    && size >= rule.path("minLength").asInt()
                    && size <= rule.path("maxLength").asInt(Integer.MAX_VALUE));
            if (rule.has("const")) require(rule.get("const").equals(value));
            if (rule.has("enum")) require(rule.get("enum").valueStream().anyMatch(value::equals));
            if (rule.has("pattern")) require(str.matches("(?U)" + rule.get("pattern").asText()));
            if (rule.has("format")) require(LocalDate.parse(str).toString().equals(str) && size == 10);
        } else if (value.isNumber()) {
            if (rule.has("minimum")) require(value.decimalValue().compareTo(rule.get("minimum").decimalValue()) >= 0);
            if ("number".equals(type)) {
                double number = value.doubleValue();
                require(Double.isFinite(number) && (number != 0 || value.decimalValue().signum() == 0));
            }
        }
    }
}
