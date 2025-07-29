package com.ruoyi.approval.main.aspectj;

import com.ruoyi.approval.flow.domain.CostEstimationApprovalDetailsFlow;
import com.ruoyi.approval.flow.service.ICostEstimationApprovalDetailsFlowService;
import com.ruoyi.packprice.domain.CostEstimationInPackPrice;
import com.ruoyi.packprice.domain.CostEstimationOutPackPrice;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 *  更新审批状态后置处理
 *
 * 
 * @author 殷瑜泰
 */
@Aspect
@Component
public class CostApprovalStatusAspect
{
    private static final Logger log = LoggerFactory.getLogger(CostApprovalStatusAspect.class);

    @Autowired
    private ICostEstimationApprovalDetailsFlowService costEstimationApprovalDetailsFlowService;

    /**
     * 定义切点：拦截所有带有查询方法
     * insertCostEstimationInPackPrice
     *
     */
    @Pointcut("execution(* com.ruoyi.packprice.service.impl.CostEstimationInPackPriceServiceImpl.insertCostEstimationInPackPrice(..))")
    public void inPackPrice() {
    }


    @Pointcut("execution(* com.ruoyi.packprice.service.impl.CostEstimationInPackPriceServiceImpl.batchInsertCostEstimationInPackPrice(..))")
    public void inPackPriceBatch() {
    }

    @Pointcut("execution(* com.ruoyi.packprice.service.impl.CostEstimationOutPackPriceServiceImpl.insertCostEstimationOutPackPrice(..))")
    public void outPackPrice() {
    }

    @Pointcut("execution(* com.ruoyi.packprice.service.impl.CostEstimationOutPackPriceServiceImpl.batchInsertCostEstimationOutPackPrice(..))")
    public void outPackPriceBatch() {
    }

    /**
     * 内部包材价格后置处理
     * @param joinPoint
     * @return
     * @throws Throwable
     */
    @After("inPackPrice()")
    public void processInPackPrice(JoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.getArgs()[0];
        CostEstimationInPackPrice cost = (CostEstimationInPackPrice)result;
        Long approvalDetailsId = cost.getApprovalDetailsId();
        CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow = new CostEstimationApprovalDetailsFlow();
        costEstimationApprovalDetailsFlow.setId(approvalDetailsId);
        costEstimationApprovalDetailsFlow.setHasSure(0L);
        costEstimationApprovalDetailsFlowService.updateCostEstimationApprovalDetailsFlow(costEstimationApprovalDetailsFlow);

    }

    @After("inPackPriceBatch()")
    public void processInPackPriceBatch(JoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.getArgs()[0];
        List<CostEstimationInPackPrice> costList = (List<CostEstimationInPackPrice>)result;
        Long approvalDetailsId = costList.get(0).getApprovalDetailsId();
        CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow = new CostEstimationApprovalDetailsFlow();
        costEstimationApprovalDetailsFlow.setId(approvalDetailsId);
        costEstimationApprovalDetailsFlow.setHasSure(0L);
        costEstimationApprovalDetailsFlowService.updateCostEstimationApprovalDetailsFlow(costEstimationApprovalDetailsFlow);
    }


    @After("outPackPrice()")
    public void processOutPackPrice(JoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.getArgs()[0];
        CostEstimationOutPackPrice cost = (CostEstimationOutPackPrice)result;
        Long approvalDetailsId = cost.getApprovalDetailsId();
        CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow = new CostEstimationApprovalDetailsFlow();
        costEstimationApprovalDetailsFlow.setId(approvalDetailsId);
        costEstimationApprovalDetailsFlow.setHasSure(0L);
        costEstimationApprovalDetailsFlowService.updateCostEstimationApprovalDetailsFlow(costEstimationApprovalDetailsFlow);
    }

    @After("outPackPriceBatch()")
    public void processOutPackPriceBatch(JoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.getArgs()[0];
        List<CostEstimationOutPackPrice> costList = (List<CostEstimationOutPackPrice>)result;
        Long approvalDetailsId = costList.get(0).getApprovalDetailsId();
        CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow = new CostEstimationApprovalDetailsFlow();
        costEstimationApprovalDetailsFlow.setId(approvalDetailsId);
        costEstimationApprovalDetailsFlow.setHasSure(0L);
        costEstimationApprovalDetailsFlowService.updateCostEstimationApprovalDetailsFlow(costEstimationApprovalDetailsFlow);
    }

}
