package org.agent.aigccore.core.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.agent.aigccore.dao.mappers.OpsLogMapper;
import org.agent.aigccore.model.po.OpsLogPO;
import org.agent.aigccore.service.LogService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

@Service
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
        List<OpsLogPO> batch = new ArrayList<>(512);
        queue.drainTo(batch, 512);
        if (batch.isEmpty()) {
            return;
        }
        opsLogMapper.batchInsert(batch);
    }
}



