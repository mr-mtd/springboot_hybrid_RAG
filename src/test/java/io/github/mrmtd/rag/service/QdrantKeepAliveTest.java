package io.github.mrmtd.rag.service;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.ResourceAccessException;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class QdrantKeepAliveTest {

    private final RagService ragService = mock(RagService.class);
    private final QdrantKeepAlive keepAlive = new QdrantKeepAlive(ragService);

    @Test
    void searchesQdrantForKafkaOnce() {
        keepAlive.run();

        verify(ragService).countMatches("How do I handle Kafka consumer retries?");
        verifyNoMoreInteractions(ragService);
    }

    @Test
    void doesNotThrowWhenQdrantIsUnavailable() {
        when(ragService.countMatches(QdrantKeepAlive.QUESTION))
                .thenThrow(new ResourceAccessException("timeout"));

        assertThatCode(keepAlive::run).doesNotThrowAnyException();
    }
}
