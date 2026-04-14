package com.spring_ai.chat.Memory.config;

import com.spring_ai.chat.Memory.entity.ChatMessage;
import com.spring_ai.chat.Memory.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DbChatMemoryRepository implements ChatMemoryRepository {

    private final ChatMessageRepository chatMessageRepository;

    @Override
    public List<String> findConversationIds() {
        return chatMessageRepository.findDistinctConversationIdBy();
    }

    @Override
    public List<Message> findByConversationId(String conversationId) {
        return chatMessageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId)
                .stream()
                .map(this::toMessage)
                .toList();
    }

    @Override
    @Transactional
    public void saveAll(String conversationId, List<Message> messages) {
        List<ChatMessage> entities = messages.stream()
                .map(msg -> ChatMessage.builder()
                        .conversationId(conversationId)
                        .role(msg.getMessageType().getValue())
                        .content(msg.getText())
                        .build())
                .toList();
        chatMessageRepository.saveAll(entities);
    }

    @Override
    @Transactional
    public void deleteByConversationId(String conversationId) {
        chatMessageRepository.deleteByConversationId(conversationId);
    }

    private Message toMessage(ChatMessage entity) {
        return switch (entity.getRole()) {
            case "user" -> new UserMessage(entity.getContent());
            default -> new AssistantMessage(entity.getContent());
        };
    }
}
