package io.github.mrmtd.rag;

import io.github.mrmtd.rag.service.RagService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.scheduling.config.CronTask;
import org.springframework.scheduling.config.ScheduledTaskHolder;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies the full Spring context wires up with placeholder credentials.
 * No request is sent, so Qdrant and OpenAI are never contacted.
 */
@SpringBootTest(properties = {
        "qdrant.url=https://qdrant.test",
        "qdrant.api-key=test-qdrant-key",
        "openai.api-key=test-openai-key"
})
class HybridRagApplicationTests {

    @Autowired
    private RagService ragService;

    @Autowired
    private ScheduledTaskHolder scheduledTasks;

    @Test
    void contextLoads() {
        assertThat(ragService).isNotNull();
    }

    @Test
    void schedulesQdrantKeepAliveOnceADay() {
        assertThat(scheduledTasks.getScheduledTasks())
                .extracting(task -> ((CronTask) task.getTask()).getExpression())
                .containsExactly("0 0 12 * * *");
    }
}
