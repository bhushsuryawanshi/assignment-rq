// package com.reliaquest.api.config;
//
// import com.fasterxml.jackson.core.JsonParser;
// import com.fasterxml.jackson.databind.DeserializationContext;
// import com.fasterxml.jackson.databind.JsonDeserializer;
// import com.fasterxml.jackson.databind.JsonNode;
// import com.fasterxml.jackson.databind.ObjectMapper;
// import lombok.extern.slf4j.Slf4j;
//
// import java.io.IOException;
//
// @Slf4j
// public class ResponseDeserializer extends JsonDeserializer<Object> {
//
//    @Override
//    public Object deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
//        ObjectMapper mapper = (ObjectMapper) p.getCodec();
//        JsonNode node = mapper.readTree(p);
//
//        // Check if this is a Response wrapper (has both data and status fields)
//        if (node.has("data") && node.has("status")) {
//            // Extract only the data field and return it
//            JsonNode dataNode = node.get("data");
//            if (dataNode.isNull()) {
//                return null;
//            }
//
//            // Convert the data node to the appropriate type
//            try {
//                // For arrays, return as List
//                if (dataNode.isArray()) {
//                    return mapper.convertValue(dataNode, mapper.getTypeFactory().constructCollectionType(
//                        java.util.List.class, Object.class));
//                }
//                // For objects, return as Map
//                else if (dataNode.isObject()) {
//                    return mapper.convertValue(dataNode, java.util.Map.class);
//                }
//                // For primitives, return as is
//                else {
//                    return dataNode.asText();
//                }
//            } catch (Exception e) {
//                log.warn("Failed to deserialize Response wrapper data: {}", e.getMessage());
//                return dataNode;
//            }
//        }
//
//        // If it's not a Response wrapper, return as is
//        return mapper.treeToValue(node, Object.class);
//    }
// }
