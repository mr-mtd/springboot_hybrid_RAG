package io.github.mrmtd.rag.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Runs one small Qdrant search per day so the free Qdrant Cloud cluster is not suspended for
 * inactivity. Only Qdrant is queried; OpenAI is never called, so the job costs no LLM tokens.
 *
 * <p>The schedule comes from {@code qdrant.keep-alive.cron} (env var {@code QDRANT_KEEP_ALIVE_CRON}),
 * in UTC. Set it to {@code -} to turn the job off.
 */
@Component
public class QdrantKeepAlive {
    static final String QUESTION = "How do I handle Kafka consumer retries?";

    private static final Logger logger = LoggerFactory.getLogger(QdrantKeepAlive.class);

    private final RagService ragService;

    public QdrantKeepAlive(RagService ragService) {
        this.ragService = ragService;
    }

    @Scheduled(cron = "${qdrant.keep-alive.cron}", zone = "UTC")
    public void run() {
        try {
            int matches = ragService.countMatches(QUESTION);
            logger.info("Qdrant keep-alive query succeeded: {} records matched", matches);
        } catch (RuntimeException e) {
            // Tomorrow's run is the retry; one missed day is well inside the inactivity window.
            logger.warn("Qdrant keep-alive query failed", e);
        }
    }
}
