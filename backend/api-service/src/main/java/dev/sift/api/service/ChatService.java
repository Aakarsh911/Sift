package dev.sift.api.service;

import dev.sift.api.repository.ChunkSearchRepository;
import dev.sift.api.repository.ChunkSearchRepository.RetrievedChunk;
import dev.sift.common.dto.ChatResponse;
import dev.sift.common.dto.ChatSource;
import java.util.List;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

/** Answers questions using the uploaded documents: embed, retrieve the closest chunks, then ask the chat model. */
@Service
public class ChatService {

    private static final int TOP_K = 5;

    private static final String SYSTEM_PROMPT = """
            You answer questions using only the numbered context passages provided by the user.
            If the passages do not contain the answer, say you don't know. Do not use outside knowledge.
            When you use a passage, cite it by its number, like [1].
            """;

    private static final String NO_CONTEXT_ANSWER = "I couldn't find anything relevant in the uploaded documents.";

    private final EmbeddingModel embeddingModel;
    private final ChunkSearchRepository chunkSearchRepository;
    private final ChatClient chatClient;

    public ChatService(
            EmbeddingModel embeddingModel,
            ChunkSearchRepository chunkSearchRepository,
            ChatClient.Builder chatClientBuilder) {
        this.embeddingModel = embeddingModel;
        this.chunkSearchRepository = chunkSearchRepository;
        this.chatClient = chatClientBuilder.defaultSystem(SYSTEM_PROMPT).build();
    }

    public ChatResponse ask(String question) {
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("Question must not be blank");
        }

        float[] questionEmbedding = embeddingModel.embed(question);
        List<RetrievedChunk> chunks = chunkSearchRepository.findClosest(questionEmbedding, TOP_K);
        if (chunks.isEmpty()) {
            return new ChatResponse(NO_CONTEXT_ANSWER, List.of());
        }

        String answer = chatClient
                .prompt()
                .user(buildUserPrompt(question, chunks))
                .call()
                .content();

        List<ChatSource> sources = chunks.stream()
                .map(c -> new ChatSource(c.documentId(), c.filename(), c.chunkIndex(), c.similarity()))
                .toList();
        return new ChatResponse(answer, sources);
    }

    private static String buildUserPrompt(String question, List<RetrievedChunk> chunks) {
        var prompt = new StringBuilder("Context:\n\n");
        for (int i = 0; i < chunks.size(); i++) {
            RetrievedChunk chunk = chunks.get(i);
            prompt.append('[')
                    .append(i + 1)
                    .append("] (")
                    .append(chunk.filename())
                    .append(")\n")
                    .append(chunk.content())
                    .append("\n\n");
        }
        return prompt.append("Question: ").append(question).toString();
    }
}
