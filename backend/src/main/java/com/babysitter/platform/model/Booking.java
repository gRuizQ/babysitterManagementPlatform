package com.babysitter.platform.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "bookings")
@CompoundIndexes({
    @CompoundIndex(name = "family_date_idx", def = "{'familyId': 1, 'date': -1}"),
    @CompoundIndex(name = "babysitter_date_idx", def = "{'babysitterId': 1, 'date': -1}")
})
public class Booking {

    @Id
    private String id;
    private String familyId;
    private String babysitterId;
    private BookingStatus status;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private String notes;
    private boolean completionConfirmed;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}
