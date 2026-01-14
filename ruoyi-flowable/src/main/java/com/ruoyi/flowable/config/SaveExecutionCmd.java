package com.ruoyi.flowable.config;

import com.ruoyi.common.exception.ServiceException;
import org.flowable.common.engine.impl.cfg.IdGenerator;
import org.flowable.common.engine.impl.interceptor.Command;
import org.flowable.common.engine.impl.interceptor.CommandContext;
import org.flowable.engine.impl.persistence.entity.ExecutionEntity;
import org.flowable.engine.impl.util.CommandContextUtil;

import java.io.Serializable;

public class SaveExecutionCmd implements Command<Void>, Serializable {
    private static final long serialVersionUID = 1L;
    protected ExecutionEntity entity;
    protected IdGenerator idGenerator;

    public SaveExecutionCmd(ExecutionEntity entity, IdGenerator idGenerator) {
        this.entity = entity;
        this.idGenerator = idGenerator;
    }

    @Override
    public Void execute(CommandContext commandContext) {
        if (this.entity == null) {
            throw new ServiceException("executionEntity is null");
        } else {
            CommandContextUtil.getDbSqlSession(commandContext).insert(this.entity, idGenerator);
        }
        return null;
    }
}