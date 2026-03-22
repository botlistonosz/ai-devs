package dev.aidevs.agent.modules.s1e4;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.aidevs.agent.tools.Tool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class FillDeclarationTool implements Tool {
    private static final Logger logger = LoggerFactory.getLogger(FillDeclarationTool.class);
    private final ObjectMapper objectMapper;
    private final String DECLARATION_DIR = "src/main/resources/modules/s1e4/declarations";

    public FillDeclarationTool(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        new File(DECLARATION_DIR).mkdirs();
        logger.info("FillDeclarationTool initialized");
    }

    @Override
    public String name() {
        return "fill_declaration";
    }

    @Override
    public String schemaPath() {
        return "modules/s1e4/schemas/fill_declaration.json";
    }

    @Override
    public JsonNode execute(JsonNode args) {
        try {
            String date = args.path("date").asText("");
            String depCity = args.path("departure_city").asText("");
            String senderId = args.path("sender_id").asText("");
            String arrCity = args.path("arrival_city").asText("");
            String route = args.path("route").asText("");
            String category = args.path("category").asText("");
            String description = args.path("description").asText("");
            String weight = args.path("weight_kg").asText("");
            String wdp = args.path("wdp").asText("");
            String specialNotes = args.path("special_notes").asText("");
            String fee = args.path("fee_pp").asText("");

            String declarationText = String.format(
                "SYSTEM PRZESYŁEK KONDUKTORSKICH - DEKLARACJA ZAWARTOŚCI\n" +
                "======================================================\n" +
                "DATA: %s\n" +
                "PUNKT NADAWCZY: %s\n" +
                "------------------------------------------------------\n" +
                "NADAWCA: %s\n" +
                "PUNKT DOCELOWY: %s\n" +
                "TRASA: %s\n" +
                "------------------------------------------------------\n" +
                "KATEGORIA PRZESYŁKI: %s\n" +
                "------------------------------------------------------\n" +
                "OPIS ZAWARTOŚCI (max 200 znaków): %s\n" +
                "------------------------------------------------------\n" +
                "DEKLAROWANA MASA (kg): %s\n" +
                "------------------------------------------------------\n" +
                "WDP: %s\n" +
                "------------------------------------------------------\n" +
                "UWAGI SPECJALNE: %s\n" +
                "------------------------------------------------------\n" +
                "KWOTA DO ZAPŁATY: %s\n" +
                "------------------------------------------------------\n" +
                "OŚWIADCZAM, ŻE PODANE INFORMACJE SĄ PRAWDZIWE.\n" +
                "BIORĘ NA SIEBIE KONSEKWENCJĘ ZA FAŁSZYWE OŚWIADCZENIE.\n" +
                "======================================================",
                date, depCity, senderId, arrCity, route, category, description,
                weight, wdp, specialNotes, fee
            );

            String filename = "declaration_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";
            Path filePath = Paths.get(DECLARATION_DIR, filename);
            Files.writeString(filePath, declarationText, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            logger.info("Saved declaration to {}", filePath);

            return objectMapper.createObjectNode().put("declaration", declarationText).put("saved_to", filePath.toString());
        } catch (Exception e) {
            logger.error("Failed to fill declaration: {}", e.getMessage(), e);
            return objectMapper.createObjectNode().put("error", e.getMessage());
        }
    }
}
