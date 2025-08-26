package org.agent.aigccore.dao.mappers;

import org.agent.aigccore.model.po.OpsLogPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OpsLogMapper {
    int batchInsert(@Param("list") List<OpsLogPO> list);
}



