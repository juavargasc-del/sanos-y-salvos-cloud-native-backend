package com.sanosysalvos.kafkaadmin.service;

import com.sanosysalvos.kafkaadmin.dto.CreateTopicRequest;
import com.sanosysalvos.kafkaadmin.dto.TopicConfigUpdateRequest;
import com.sanosysalvos.kafkaadmin.dto.TopicPartitionsUpdateRequest;
import com.sanosysalvos.kafkaadmin.exception.KafkaAdminException;
import com.sanosysalvos.kafkaadmin.exception.InvalidRequestException;
import com.sanosysalvos.kafkaadmin.exception.ResourceConflictException;
import com.sanosysalvos.kafkaadmin.exception.ResourceNotFoundException;
import org.apache.kafka.clients.admin.AlterConfigOp;
import org.apache.kafka.clients.admin.AlterConfigsResult;
import org.apache.kafka.clients.admin.Config;
import org.apache.kafka.clients.admin.CreatePartitionsResult;
import org.apache.kafka.clients.admin.DeleteTopicsResult;
import org.apache.kafka.clients.admin.DescribeConfigsResult;
import org.apache.kafka.clients.admin.DescribeTopicsResult;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.ListConsumerGroupOffsetsResult;
import org.apache.kafka.clients.admin.ListTopicsResult;
import org.apache.kafka.clients.admin.NewPartitions;
import org.apache.kafka.clients.admin.TopicDescription;
import org.apache.kafka.common.KafkaFuture;
import org.apache.kafka.common.TopicPartitionInfo;
import org.apache.kafka.common.config.ConfigResource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KafkaAdminServiceTest {

    private static final String TOPIC = "eft-prueba-admin";

    @Mock
    private AdminClient adminClient;

    @Test
    void rechazaCreacionSinNombre() throws Exception {
        KafkaAdminService service = new KafkaAdminService(adminClient);
        CreateTopicRequest request = new CreateTopicRequest();
        request.setPartitions(3);
        request.setReplicationFactor((short) 1);

        assertThrows(InvalidRequestException.class,
                () -> service.createTopic(request));
    }

    @Test
    void rechazaParticionesInvalidas() throws Exception {
        KafkaAdminService service = new KafkaAdminService(adminClient);
        CreateTopicRequest request = new CreateTopicRequest();
        request.setName("mascotas-prueba");
        request.setPartitions(0);
        request.setReplicationFactor((short) 1);

        assertThrows(InvalidRequestException.class,
                () -> service.createTopic(request));
    }

    @Test
    void detectaTopicoDuplicado() throws Exception {
        ListTopicsResult result = mock(ListTopicsResult.class);
        KafkaFuture<Set<String>> future = mock(KafkaFuture.class);
        when(adminClient.listTopics()).thenReturn(result);
        when(result.names()).thenReturn(future);
        when(future.get(org.mockito.ArgumentMatchers.anyLong(),
                org.mockito.ArgumentMatchers.any())).thenReturn(
                Set.of("mascotas-alertas"));

        KafkaAdminService service = new KafkaAdminService(adminClient);
        CreateTopicRequest request = new CreateTopicRequest();
        request.setName("mascotas-alertas");
        request.setPartitions(3);
        request.setReplicationFactor((short) 1);

        assertThrows(ResourceConflictException.class,
                () -> service.createTopic(request));
    }

    @Test
    void listaTopicosOrdenados() throws Exception {
        ListTopicsResult result = mock(ListTopicsResult.class);
        KafkaFuture<Set<String>> future = mock(KafkaFuture.class);
        when(adminClient.listTopics()).thenReturn(result);
        when(result.names()).thenReturn(future);
        when(future.get(org.mockito.ArgumentMatchers.anyLong(),
                org.mockito.ArgumentMatchers.any())).thenReturn(
                Set.of("mascotas-eventos", "mascotas-alertas"));

        KafkaAdminService service = new KafkaAdminService(adminClient);

        assertEquals(
                java.util.List.of("mascotas-alertas", "mascotas-eventos"),
                service.listTopics());
    }

    @Test
    void offsetsSinConfirmacionRetornaListaSinLagCalculado() throws Exception {
        ListConsumerGroupOffsetsResult result =
                mock(ListConsumerGroupOffsetsResult.class);
        KafkaFuture<Map<org.apache.kafka.common.TopicPartition,
                org.apache.kafka.clients.consumer.OffsetAndMetadata>> future =
                mock(KafkaFuture.class);
        when(adminClient.listConsumerGroupOffsets("grupo-nuevo"))
                .thenReturn(result);
        when(result.partitionsToOffsetAndMetadata()).thenReturn(future);
        when(future.get(org.mockito.ArgumentMatchers.anyLong(),
                org.mockito.ArgumentMatchers.any())).thenReturn(Map.of());

        KafkaAdminService service = new KafkaAdminService(adminClient);

        assertEquals(
                java.util.Collections.emptyList(),
                service.consumerOffsets("grupo-nuevo"));
    }

    @Test
    void eliminaTopicoExistente() throws Exception {
        stubTopicNames(Set.of(TOPIC));
        DeleteTopicsResult deleteResult = mock(DeleteTopicsResult.class);
        KafkaFuture<Void> deleteFuture = mock(KafkaFuture.class);
        when(adminClient.deleteTopics(List.of(TOPIC))).thenReturn(deleteResult);
        when(deleteResult.all()).thenReturn(deleteFuture);
        when(deleteFuture.get(anyLong(), any(TimeUnit.class))).thenReturn(null);

        new KafkaAdminService(adminClient).deleteTopic(TOPIC);

        verify(adminClient).deleteTopics(List.of(TOPIC));
    }

    @Test
    void rechazaEliminarTopicoInexistente() throws Exception {
        stubTopicNames(Set.of("otro-topico"));

        assertThrows(ResourceNotFoundException.class,
                () -> new KafkaAdminService(adminClient).deleteTopic(TOPIC));
        verify(adminClient, never()).deleteTopics(List.of(TOPIC));
    }

    @Test
    void rechazaNombreDeTopicoInvalidoAntesDeConsultarKafka() {
        assertThrows(InvalidRequestException.class,
                () -> new KafkaAdminService(adminClient)
                        .deleteTopic("topico invalido"));
        verify(adminClient, never()).listTopics();
    }

    @Test
    void protegeTopicosDeAplicacionEInternos() {
        KafkaAdminService service = new KafkaAdminService(adminClient);

        assertThrows(ResourceConflictException.class,
                () -> service.deleteTopic("mascotas-eventos"));
        assertThrows(ResourceConflictException.class,
                () -> service.deleteTopic("__consumer_offsets"));
        verify(adminClient, never()).deleteTopics(anyCollection());
    }

    @Test
    void traduceErrorKafkaAlEliminarTopico() throws Exception {
        stubTopicNames(Set.of(TOPIC));
        DeleteTopicsResult deleteResult = mock(DeleteTopicsResult.class);
        KafkaFuture<Void> deleteFuture = mock(KafkaFuture.class);
        when(adminClient.deleteTopics(List.of(TOPIC))).thenReturn(deleteResult);
        when(deleteResult.all()).thenReturn(deleteFuture);
        when(deleteFuture.get(anyLong(), any(TimeUnit.class)))
                .thenThrow(new ExecutionException(
                        new IllegalStateException("broker unavailable")));

        assertThrows(KafkaAdminException.class,
                () -> new KafkaAdminService(adminClient).deleteTopic(TOPIC));
    }

    @Test
    void traduceTimeoutAlEliminarTopico() throws Exception {
        stubTopicNames(Set.of(TOPIC));
        DeleteTopicsResult deleteResult = mock(DeleteTopicsResult.class);
        KafkaFuture<Void> deleteFuture = mock(KafkaFuture.class);
        when(adminClient.deleteTopics(List.of(TOPIC))).thenReturn(deleteResult);
        when(deleteResult.all()).thenReturn(deleteFuture);
        when(deleteFuture.get(anyLong(), any(TimeUnit.class)))
                .thenThrow(new TimeoutException("admin timeout"));

        assertThrows(KafkaAdminException.class,
                () -> new KafkaAdminService(adminClient).deleteTopic(TOPIC));
    }

    @Test
    void aumentaParticionesDeTopico() throws Exception {
        stubTopicNames(Set.of(TOPIC));
        DescribeTopicsResult currentDescription =
                topicDescriptionResult(TOPIC, 3);
        DescribeTopicsResult updatedDescription =
                topicDescriptionResult(TOPIC, 5);
        when(adminClient.describeTopics(List.of(TOPIC))).thenReturn(
                currentDescription, updatedDescription);
        stubEmptyTopicConfig(TOPIC);
        CreatePartitionsResult createResult =
                mock(CreatePartitionsResult.class);
        KafkaFuture<Void> createFuture = mock(KafkaFuture.class);
        when(adminClient.createPartitions(anyMap())).thenReturn(createResult);
        when(createResult.all()).thenReturn(createFuture);
        when(createFuture.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
        TopicPartitionsUpdateRequest request =
                new TopicPartitionsUpdateRequest();
        request.setPartitions(5);

        var response = new KafkaAdminService(adminClient)
                .increaseTopicPartitions(TOPIC, request);

        assertEquals(5, response.getPartitions());
        verify(adminClient).createPartitions(argThat(partitions ->
                partitions.get(TOPIC).totalCount() == 5));
    }

    @Test
    void rechazaDisminuirParticiones() throws Exception {
        stubTopicNames(Set.of(TOPIC));
        DescribeTopicsResult currentDescription =
                topicDescriptionResult(TOPIC, 5);
        when(adminClient.describeTopics(List.of(TOPIC)))
                .thenReturn(currentDescription);
        stubEmptyTopicConfig(TOPIC);
        TopicPartitionsUpdateRequest request =
                new TopicPartitionsUpdateRequest();
        request.setPartitions(3);

        assertThrows(InvalidRequestException.class,
                () -> new KafkaAdminService(adminClient)
                        .increaseTopicPartitions(TOPIC, request));
        verify(adminClient, never()).createPartitions(anyMap());
    }

    @Test
    void eliminaConfiguracionSobrescrita() throws Exception {
        stubTopicNames(Set.of(TOPIC));
        DescribeTopicsResult topicDescription =
                topicDescriptionResult(TOPIC, 3);
        when(adminClient.describeTopics(List.of(TOPIC)))
                .thenReturn(topicDescription);
        stubEmptyTopicConfig(TOPIC);
        AlterConfigsResult alterResult = mock(AlterConfigsResult.class);
        KafkaFuture<Void> alterFuture = mock(KafkaFuture.class);
        when(adminClient.incrementalAlterConfigs(anyMap()))
                .thenReturn(alterResult);
        when(alterResult.all()).thenReturn(alterFuture);
        when(alterFuture.get(anyLong(), any(TimeUnit.class))).thenReturn(null);
        TopicConfigUpdateRequest request = new TopicConfigUpdateRequest();
        request.setDeleteConfigs(Set.of("retention.ms"));

        new KafkaAdminService(adminClient).alterTopicConfig(TOPIC, request);

        ConfigResource resource =
                new ConfigResource(ConfigResource.Type.TOPIC, TOPIC);
        verify(adminClient).incrementalAlterConfigs(argThat(configs ->
                configs.get(resource).stream().anyMatch(operation ->
                        operation.opType() == AlterConfigOp.OpType.DELETE
                                && "retention.ms".equals(
                                        operation.configEntry().name()))));
    }

    private void stubTopicNames(Set<String> topicNames) throws Exception {
        ListTopicsResult topicsResult = mock(ListTopicsResult.class);
        KafkaFuture<Set<String>> namesFuture = mock(KafkaFuture.class);
        when(adminClient.listTopics()).thenReturn(topicsResult);
        when(topicsResult.names()).thenReturn(namesFuture);
        when(namesFuture.get(anyLong(), any(TimeUnit.class)))
                .thenReturn(topicNames);
    }

    private DescribeTopicsResult topicDescriptionResult(
            String topicName, int partitionCount) throws Exception {
        TopicDescription description = mock(TopicDescription.class);
        when(description.partitions()).thenReturn(Collections.nCopies(
                partitionCount, mock(TopicPartitionInfo.class)));
        KafkaFuture<TopicDescription> descriptionFuture =
                mock(KafkaFuture.class);
        when(descriptionFuture.get(anyLong(), any(TimeUnit.class)))
                .thenReturn(description);
        DescribeTopicsResult result = mock(DescribeTopicsResult.class);
        when(result.topicNameValues())
                .thenReturn(Map.of(topicName, descriptionFuture));
        return result;
    }

    private void stubEmptyTopicConfig(String topicName) throws Exception {
        ConfigResource resource =
                new ConfigResource(ConfigResource.Type.TOPIC, topicName);
        DescribeConfigsResult configsResult =
                mock(DescribeConfigsResult.class);
        KafkaFuture<Map<ConfigResource, Config>> configsFuture =
                mock(KafkaFuture.class);
        when(adminClient.describeConfigs(List.of(resource)))
                .thenReturn(configsResult);
        when(configsResult.all()).thenReturn(configsFuture);
        when(configsFuture.get(anyLong(), any(TimeUnit.class)))
                .thenReturn(Map.of(resource, new Config(List.of())));
    }
}
