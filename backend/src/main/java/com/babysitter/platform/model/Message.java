package com.babysitter.platform.model;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "messages")
@CompoundIndexes({
    @CompoundIndex(name = "conversation_timestamp_idx", def = "{'conversationId': 1, 'timestamp': 1}")
})
public class Message {

    @Id
    private String id;
    private String conversationId;
    private String senderId;
    private String receiverId;
    private String message;

    @CreatedDate
    private Instant timestamp;

    private boolean read;
}
