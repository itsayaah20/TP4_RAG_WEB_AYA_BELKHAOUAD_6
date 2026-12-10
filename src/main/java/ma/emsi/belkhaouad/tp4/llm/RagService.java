package ma.emsi.belkhaouad.tp4.llm;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.parser.apache.tika.ApacheTikaDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.bgesmallenv15.BgeSmallEnV15EmbeddingModel;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.rag.query.router.LanguageModelQueryRouter;
import dev.langchain4j.rag.query.router.QueryRouter;
import dev.langchain4j.rag.query.transformer.CompressingQueryTransformer;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class RagService {

    private static final String DOC_1 = "rag.pdf";
    private static final String DOC_2 = "audit-rag-mcp.pdf";

    private static final int TAILLE_SEGMENT = 300;
    private static final int CHEVAUCHEMENT = 30;

    private ChatModel chatModel;
    private RetrievalAugmentor retrievalAugmentor;

    @PostConstruct
    void init() {
        String cle = System.getenv("GEMINI_KEY");
        if (cle == null || cle.isBlank()) {
            throw new IllegalStateException("La variable d'environnement GEMINI_KEY n'est pas définie.");
        }
        this.chatModel = GoogleGenAiChatModel.builder()
                .apiKey(cle)
                .modelName("gemini-3.5-flash")
                .temperature(0.3)
                .logRequests(true)
                .logResponses(true)
                .build();

        EmbeddingModel embeddingModel = new BgeSmallEnV15EmbeddingModel();

        EmbeddingStore<TextSegment> store1 = new InMemoryEmbeddingStore<>();
        ingerer(DOC_1, embeddingModel, store1);

        EmbeddingStore<TextSegment> store2 = new InMemoryEmbeddingStore<>();
        ingerer(DOC_2, embeddingModel, store2);

        ContentRetriever retriever1 = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(store1).embeddingModel(embeddingModel)
                .maxResults(2).minScore(0.5).build();
        ContentRetriever retriever2 = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(store2).embeddingModel(embeddingModel)
                .maxResults(2).minScore(0.5).build();

        Map<ContentRetriever, String> descriptions = new LinkedHashMap<>();
        descriptions.put(retriever1,
                "Support de cours sur le RAG : récupération augmentée, embeddings, bases vectorielles.");
        descriptions.put(retriever2,
                "Document sur l'audit d'un assistant IA basé sur le RAG et le protocole MCP (Model Context Protocol).");
        QueryRouter queryRouter = new LanguageModelQueryRouter(chatModel, descriptions);

        this.retrievalAugmentor = DefaultRetrievalAugmentor.builder()
                .queryTransformer(new CompressingQueryTransformer(chatModel))
                .queryRouter(queryRouter)
                .build();
    }

    private static void ingerer(String nomRessource, EmbeddingModel embeddingModel,
                                EmbeddingStore<TextSegment> store) {
        Document document = ClassPathDocumentLoader.loadDocument(nomRessource, new ApacheTikaDocumentParser());
        DocumentSplitter splitter = DocumentSplitters.recursive(TAILLE_SEGMENT, CHEVAUCHEMENT);
        List<TextSegment> segments = splitter.split(document);
        Response<List<Embedding>> embeddings = embeddingModel.embedAll(segments);
        store.addAll(embeddings.content(), segments);
    }

    public ChatModel getChatModel() {
        return chatModel;
    }

    public RetrievalAugmentor getRetrievalAugmentor() {
        return retrievalAugmentor;
    }
}
