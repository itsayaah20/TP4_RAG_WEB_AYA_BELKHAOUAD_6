package ma.emsi.belkhaouad.tp4.llm;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.service.AiServices;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;

import java.io.Serializable;

@Dependent
public class LlmClientRag implements Serializable {

    @Inject
    private RagService ragService;

    private transient Assistant assistant;
    private transient ChatMemory chatMemory;

    private Assistant assistant() {
        if (assistant == null) {
            this.chatMemory = MessageWindowChatMemory.withMaxMessages(20);
            this.assistant = AiServices.builder(Assistant.class)
                    .chatModel(ragService.getChatModel())
                    .chatMemory(chatMemory)
                    .retrievalAugmentor(ragService.getRetrievalAugmentor())
                    .build();
        }
        return assistant;
    }

    public String envoyerRequete(String prompt) {
        return assistant().chat(prompt);
    }
}
