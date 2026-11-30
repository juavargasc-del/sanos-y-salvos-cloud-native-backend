package com.sanosysalvos.kafkaadmin.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TopicPartitionsUpdateRequest {
    @NotNull
    @Min(1)
    private Integer partitions;
}
