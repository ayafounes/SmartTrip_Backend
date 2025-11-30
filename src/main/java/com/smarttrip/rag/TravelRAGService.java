package com.smarttrip.rag;



import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentParser;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;  // ✅ Chemin corrigé
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TravelRAGService {

    @Value("${rag.documents-path}")
    private String documentsPath;

    @Value("${rag.chunk-size}")
    private Integer chunkSize;

    @Value("${rag.chunk-overlap}")
    private Integer chunkOverlap;

    private EmbeddingStore<TextSegment> embeddingStore;
    private EmbeddingModel embeddingModel;
    private DocumentParser documentParser;
    private DocumentSplitter documentSplitter;

    @PostConstruct
    public void initialize() {
        log.info("========================================");
        log.info("🚀 Initializing Travel RAG Service...");
        log.info("========================================");

        try {
            // Initialize embedding model
            embeddingModel = new AllMiniLmL6V2EmbeddingModel();
            log.info("✅ Embedding model initialized");

            // Initialize embedding store
            embeddingStore = new InMemoryEmbeddingStore<>();
            log.info("✅ Embedding store initialized");

            // Initialize PDF parser
            documentParser = new ApachePdfBoxDocumentParser();
            log.info("✅ PDF parser initialized");

            // Initialize document splitter
            documentSplitter = DocumentSplitters.recursive(chunkSize, chunkOverlap);
            log.info("✅ Document splitter initialized (chunk size: {}, overlap: {})", chunkSize, chunkOverlap);

            // Load and index documents
            indexDocuments();

            log.info("========================================");
            log.info("✅ Travel RAG Service initialized successfully!");
            log.info("========================================");
        } catch (Exception e) {
            log.error("❌ Error initializing RAG Service", e);
        }
    }

    private void indexDocuments() {
        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources(documentsPath + "*.pdf");

            if (resources.length == 0) {
                log.warn("========================================");
                log.warn("⚠️ No PDF documents found in: {}", documentsPath);
                log.warn("⚠️ RAG will work with limited knowledge.");
                log.warn("⚠️ Add PDF travel guides to: src/main/resources/data/guides/");
                log.warn("========================================");
                return;
            }

            log.info("📚 Found {} PDF documents to index", resources.length);

            int totalSegments = 0;
            for (Resource resource : resources) {
                try (InputStream inputStream = resource.getInputStream()) {
                    // Parse PDF
                    Document document = documentParser.parse(inputStream);

                    // Split into chunks
                    List<TextSegment> segments = documentSplitter.split(document);

                    // Create embeddings and store
                    for (TextSegment segment : segments) {
                        Embedding embedding = embeddingModel.embed(segment).content();
                        embeddingStore.add(embedding, segment);
                    }

                    totalSegments += segments.size();
                    log.info("✅ Indexed: {} ({} segments)", resource.getFilename(), segments.size());
                }
            }

            log.info("📊 Total documents indexed: {}", resources.length);
            log.info("📊 Total segments created: {}", totalSegments);

        } catch (Exception e) {
            log.error("❌ Error indexing documents", e);
        }
    }

    public String searchRelevantInfo(String query, int maxResults) {
        try {
            log.debug("🔍 Searching for: {}", query);

            // Embed the query
            Embedding queryEmbedding = embeddingModel.embed(query).content();

            // Search for relevant segments
            List<EmbeddingMatch<TextSegment>> matches =
                    embeddingStore.findRelevant(queryEmbedding, maxResults);

            if (matches.isEmpty()) {
                log.debug("⚠️ No relevant information found for query: {}", query);
                return "No relevant information found in travel guides.";
            }

            log.debug("✅ Found {} relevant matches", matches.size());

            // Combine results
            return matches.stream()
                    .map(match -> match.embedded().text())
                    .collect(Collectors.joining("\n\n"));
        } catch (Exception e) {
            log.error("❌ Error searching relevant info", e);
            return "Error retrieving information from travel guides.";
        }
    }

    public String getDestinationInfo(String destination) {
        String query = String.format(
                "Travel guide information about %s including attractions, activities, culture, food, and tips",
                destination
        );
        return searchRelevantInfo(query, 5);
    }

    public String getActivityRecommendations(String destination, String style) {
        String query = String.format(
                "%s activities and experiences in %s",
                style, destination
        );
        return searchRelevantInfo(query, 3);
    }
}