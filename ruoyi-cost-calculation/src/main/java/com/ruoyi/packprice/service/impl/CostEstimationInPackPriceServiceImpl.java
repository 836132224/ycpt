package com.ruoyi.packprice.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.IdUtil;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.utils.spring.SpringUtils;
import com.ruoyi.feishu.domain.messageEntity.TextMessage;
import com.ruoyi.materialarchive.service.IMaterialArchiveService;
import com.ruoyi.packprice.domain.CostEstimationInPackPrice;
import com.ruoyi.packprice.mapper.CostEstimationInPackPriceMapper;
import com.ruoyi.packprice.service.ICostEstimationInPackPriceService;
import com.ruoyi.packprice.vo.PriceMessageVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 内包材报价Service业务层处理
 * 
 * @author 殷瑜泰
 * @date 2025-07-07
 */
@Service
public class CostEstimationInPackPriceServiceImpl implements ICostEstimationInPackPriceService 
{
    @Autowired
    private CostEstimationInPackPriceMapper costEstimationInPackPriceMapper;

    @Autowired
    private IMaterialArchiveService materialArchiveService;

    private static final Logger logger = LoggerFactory.getLogger(CostEstimationInPackPriceServiceImpl.class);

    @Value("${app.prefix-url}")
    private String prefixUrl;
    /**
     * 查询内包材报价
     * 
     * @param id 内包材报价主键
     * @return 内包材报价
     */
    @Override
    public CostEstimationInPackPrice selectCostEstimationInPackPriceById(Long id)
    {
        return costEstimationInPackPriceMapper.selectCostEstimationInPackPriceById(id);
    }

    /**
     * 查询内包材报价列表
     * 
     * @param costEstimationInPackPrice 内包材报价
     * @return 内包材报价
     */
    @Override
    public List<CostEstimationInPackPrice> selectCostEstimationInPackPriceList(CostEstimationInPackPrice costEstimationInPackPrice)
    {
        return costEstimationInPackPriceMapper.selectCostEstimationInPackPriceList(costEstimationInPackPrice);
    }

    @Override
    public void checkUserDataScope(Long id) {
        if (!SysUser.isAdmin(SecurityUtils.getUserId())) {
            CostEstimationInPackPrice costEstimationInPackPrice = new CostEstimationInPackPrice();
            costEstimationInPackPrice.setCreateBy(SecurityUtils.getUsername());
            costEstimationInPackPrice.setId(id);


            List<CostEstimationInPackPrice> list = SpringUtils.getAopProxy(this).selectCostEstimationInPackPriceList(costEstimationInPackPrice);
            if (StringUtils.isEmpty(list)) {
                throw new ServiceException("没有权限访问该数据！");
            }
        }
    }

    /**
     * 新增单条内包材报价
     * <p>
     * 处理单条内包材报价数据的插入，包含以下步骤：
     * 1. 自动生成主键ID（使用雪花算法）
     * 2. 设置创建人信息（当前登录用户）
     * 3. 设置创建时间（当前时间）
     * 4. 设置更新人信息（当前登录用户）
     * 5. 设置更新时间（当前时间）
     * 6. 调用Mapper执行数据库插入操作
     *
     * @param costEstimationInPackPrice 内包材报价对象，包含报价相关信息
     * @return 插入操作影响的行数，1表示成功，0表示失败
     */
    @Override
    public int insertCostEstimationInPackPrice(CostEstimationInPackPrice costEstimationInPackPrice) {
        // 获取当前登录用户名和当前时间
        String loginUserName = SecurityUtils.getUsername();
        Date nowDate = DateUtils.getNowDate();
        // 自动生成主键ID（使用雪花算法生成唯一ID）
        costEstimationInPackPrice.setId(IdUtil.getSnowflakeNextId());
        // 设置创建人信息
        costEstimationInPackPrice.setCreateBy(loginUserName);
        // 设置创建时间
        costEstimationInPackPrice.setCreateTime(nowDate);
        // 设置更新人信息
        costEstimationInPackPrice.setUpdateBy(loginUserName);
        // 设置更新时间
        costEstimationInPackPrice.setUpdateTime(nowDate);

        // 调用Mapper执行数据库插入操作并返回结果
        return costEstimationInPackPriceMapper.insertCostEstimationInPackPrice(costEstimationInPackPrice);
    }



    @Override
    public int batchInsertCostEstimationInPackPrice(List<CostEstimationInPackPrice> costEstimationInPackPriceList) {
        if (costEstimationInPackPriceList == null || costEstimationInPackPriceList.isEmpty()) {
            return 0;
        }
        String loginUserName = SecurityUtils.getUsername();
        Date nowDate = DateUtils.getNowDate();
        costEstimationInPackPriceList.forEach(item -> {
            item.setId(IdUtil.getSnowflakeNextId());
            item.setCreateBy(loginUserName);
            item.setCreateTime(nowDate);
            item.setUpdateBy(loginUserName);
            item.setUpdateTime(nowDate);
        });
        int rows = costEstimationInPackPriceMapper.batchInsertCostEstimationInPackPrice(costEstimationInPackPriceList);
         //发送报价知会消息
        sendMessage(costEstimationInPackPriceList);
        return rows;
    }

    private void sendMessage(List<CostEstimationInPackPrice> costEstimationInPackPriceList){
        try {
            CostEstimationInPackPrice inPackPrice = costEstimationInPackPriceList.get(0);
            List<PriceMessageVo> approvalInfos = costEstimationInPackPriceMapper.selectByDetailsId(inPackPrice.getApprovalDetailsId());
            if (CollectionUtil.isNotEmpty(approvalInfos)) {
                PriceMessageVo messageVo = approvalInfos.get(0);
                String formatUrl = String.format(
                        "https://applink.feishu.cn/client/web_url/open?app_id=cli_a76b450c2fe3100c&url=%s",
                        URLEncoder.encode(
                                String.format(
                                        prefixUrl + "cost/approval-item/approval/%s",
                                        messageVo.getApprovalNo()
                                ),
                                StandardCharsets.UTF_8.toString()
                        )
                );

                String msg = "审批编号为:[" + messageVo.getApprovalNo() + "]的产品[" + messageVo.getProductName() +
                        "]提交了新的内包材报价，请点击链接：" + formatUrl + "进入系统查看。";
                materialArchiveService.sendMessage(new TextMessage("98g632ed", msg));
                materialArchiveService.sendMessage(new TextMessage("18cfe7a9", msg));
            }
        } catch (UnsupportedEncodingException e) {
            logger.error("飞书发送消息失败", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 修改内包材报价
     * <p>
     * 更新单条内包材报价记录，包含以下处理逻辑：
     * 1. 清空创建人信息（避免更新操作影响原创建信息）
     * 2. 清空创建时间信息（保持原创建时间不变）
     * 3. 设置更新人信息（当前登录用户）
     * 4. 设置更新时间（当前时间）
     * 5. 调用Mapper执行数据库更新操作
     *
     * @param costEstimationInPackPrice 内包材报价对象，包含要更新的字段信息
     * @return 更新操作影响的行数，1表示成功，0表示失败
     */
    @Override
    public int updateCostEstimationInPackPrice(CostEstimationInPackPrice costEstimationInPackPrice) {
        // 清空创建人和创建时间，避免更新操作覆盖原始创建信息
        costEstimationInPackPrice.setCreateBy(null);
        costEstimationInPackPrice.setCreateTime(null);

        // 设置更新人信息（当前登录用户）
        costEstimationInPackPrice.setUpdateBy(SecurityUtils.getUsername());

        // 设置更新时间（当前时间）
        costEstimationInPackPrice.setUpdateTime(DateUtils.getNowDate());

        // 调用Mapper执行数据库更新操作并返回结果
        return costEstimationInPackPriceMapper.updateCostEstimationInPackPrice(costEstimationInPackPrice);
    }

    /**
     * 批量删除内包材报价
     * 
     * @param ids 需要删除的内包材报价主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationInPackPriceByIds(Long[] ids)
    {
        return costEstimationInPackPriceMapper.deleteCostEstimationInPackPriceByIds(ids);
    }

    public int selectMaxDef1(String approvalDetailsId){
        return costEstimationInPackPriceMapper.selectMaxDef1(approvalDetailsId);
    }

    @Override
    public int importCostEstimationData(java.io.InputStream inputStream, String approvalDetailsId) throws Exception {
        // 使用synchronized确保同一审批明细ID下的导入操作串行执行
        synchronized (("import_batch_" + approvalDetailsId).intern()) {
            // 1. 获取当前最大批次号并加1作为新批次号
            int currentBatchNumber = costEstimationInPackPriceMapper.selectMaxDef1(approvalDetailsId) + 1;
            // 2. 使用Excel工具类解析Excel文件
            ExcelUtil<CostEstimationInPackPrice> excelUtil = new ExcelUtil<>(CostEstimationInPackPrice.class);
            List<CostEstimationInPackPrice> importDataList = excelUtil.importExcel(inputStream);
            // 3. 设置每条记录的公共字段
            String loginUserName = SecurityUtils.getUsername();
            Date nowDate = DateUtils.getNowDate();

            importDataList.forEach(item -> {
                item.setId(IdUtil.getSnowflakeNextId());
                item.setApprovalDetailsId(Long.valueOf(approvalDetailsId));
                item.setDef1(String.valueOf(currentBatchNumber));
                item.setDef2("1");
                item.setCreateBy(loginUserName);
                item.setCreateTime(nowDate);
                item.setUpdateBy(loginUserName);
                item.setUpdateTime(nowDate);
            });

            // 4. 批量插入数据并返回结果
            return costEstimationInPackPriceMapper.batchInsertCostEstimationInPackPrice(importDataList);
        }
    }

    /**
     * 删除内包材报价信息
     * 
     * @param id 内包材报价主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationInPackPriceById(Long id)
    {
        return costEstimationInPackPriceMapper.deleteCostEstimationInPackPriceById(id);
    }

    /**
     * 批量删除内包材报价信息,删除暂存的数据
     */
    public int deleteCostEstimationInPackOfdef2NotNull(Map<String,Object> map) {
        // 批量删除
        return costEstimationInPackPriceMapper.deleteCostEstimationInPackOfdef2NotNull(map);
    }


}
