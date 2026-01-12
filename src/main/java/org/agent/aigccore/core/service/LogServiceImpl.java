package org.agent.aigccore.core.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.agent.aigccore.dao.mappers.OpsLogMapper;
import org.agent.aigccore.model.po.OpsLogPO;
import org.agent.aigccore.service.LogService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

@Service
@ConditionalOnProperty(value = "app.logging.batch.enabled", havingValue = "true", matchIfMissing = true)
public class LogServiceImpl implements LogService {

    private final BlockingQueue<OpsLogPO> queue = new ArrayBlockingQueue<>(10000);

    @Resource
    private OpsLogMapper opsLogMapper;

    @Resource
    private ObjectMapper objectMapper;

    @Override
    public void offer(OpsLogPO log) {
        if (log.getTs() == null) {
            log.setTs(OffsetDateTime.now());
        }
        queue.offer(log);
    }

    // 每500ms批量落库，避免频繁写入
    @Scheduled(fixedDelay = 500)
    public void flushBatch() {
        final int maxBatchSize = 128;
        List<OpsLogPO> batch = new ArrayList<>(maxBatchSize);
        queue.drainTo(batch, maxBatchSize);
        if (batch.isEmpty()) {
            return;
        }
        try {
            opsLogMapper.batchInsert(batch);
        } catch (Exception ex) {
            // 失败丢弃以防止队列无限积压造成内存压力
        } finally {
            batch.clear();
        }
    }
}



