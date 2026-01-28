package com.ruoyi.pricecontract.service.impl;

import cn.hutool.core.util.IdUtil;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.framework.web.service.SysPermissionService;
import com.ruoyi.pricecontract.domain.CostEstimationApprovalTaskDto;
import com.ruoyi.pricecontract.domain.PriceContractApplicationMain;
import com.ruoyi.pricecontract.mapper.PriceContractApplicationMainMapper;
import com.ruoyi.pricecontract.service.IPriceContractApplicationMainService;
import com.ruoyi.pricecontractgrandson.domain.PriceContractApplicationGrandson;
import com.ruoyi.pricecontractgrandson.mapper.PriceContractApplicationGrandsonMapper;
import com.ruoyi.pricecontractson.domain.PriceContractApplicationSon;
import com.ruoyi.pricecontractson.mapper.PriceContractApplicationSonMapper;
import com.ruoyi.system.service.ISysUserService;
import com.ruoyi.untils.SequenceGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.util.Collections;
import java.util.List;

/**
 * 合同价格申请主表Service业务层处理
 * 
 * @author 殷瑜泰
 * @date 2025-10-15
 */
@Service
@Slf4j
public class PriceContractApplicationMainServiceImpl implements IPriceContractApplicationMainService 
{
    @Autowired
    private PriceContractApplicationMainMapper priceContractApplicationMainMapper;

    @Autowired
    private PriceContractApplicationGrandsonMapper priceContractApplicationGrandsonMapper;

    @Autowired
    private PriceContractApplicationSonMapper priceContractApplicationSonMapper;

    @Autowired
    private SequenceGenerator sequenceGenerator;

    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    private SysPermissionService permissionService;

    @Autowired
    private FeishuConfig feishuConfig;


    /**
     * 查询合同价格申请主表
     * 
     * @param id 合同价格申请主表主键
     * @return 合同价格申请主表
     */
    @Override
    public PriceContractApplicationMain selectPriceContractApplicationMainById(Long id)
    {
        return priceContractApplicationMainMapper.selectPriceContractApplicationMainById(id);
    }

    /**
     * 查询合同价格申请主表列表
     * 
     * @param priceContractApplicationMain 合同价格申请主表
     * @return 合同价格申请主表
     */
    @Override
    public List<PriceContractApplicationMain> selectPriceContractApplicationMainList(PriceContractApplicationMain priceContractApplicationMain)
    {
        return priceContractApplicationMainMapper.selectPriceContractApplicationMainList(priceContractApplicationMain);
    }

    /**
     * 新增合同价格申请主表
     * 
     * @param priceContractApplicationMain 合同价格申请主表
     * @return 结果
     */
    @Override
    public int insertPriceContractApplicationMain(PriceContractApplicationMain priceContractApplicationMain)
    {

        // 设置创建人和创建时间
        priceContractApplicationMain.setCreateBy(SecurityUtils.getUsername());
        priceContractApplicationMain.setApproveDeptId(SecurityUtils.getDeptId());
        priceContractApplicationMain.setApproveDeptName(SecurityUtils.getLoginUser().getUser().getDept().getDeptName());
        priceContractApplicationMain.setCreateTime(DateUtils.getNowDate());
        // 设置更新人和更新时间
        priceContractApplicationMain.setUpdateBy(SecurityUtils.getUsername());
        priceContractApplicationMain.setUpdateTime(DateUtils.getNowDate());

        if(StringUtils.isEmpty(priceContractApplicationMain.getApproveNo()) ){
            String pricecontractMainSeq = sequenceGenerator.getNextSequenceIdOfKey("pricecontract_main_seq");
            //设置审批编号
            priceContractApplicationMain.setApproveNo(pricecontractMainSeq);
        }

        //设置主键id,雪花 id生成
        if (priceContractApplicationMain.getId() == null || priceContractApplicationMain.getId().equals(0L)) {
            priceContractApplicationMain.setId(IdUtil.getSnowflakeNextId());
        }

        return priceContractApplicationMainMapper.insertPriceContractApplicationMain(priceContractApplicationMain);
    }

    @Override
    public List<CostEstimationApprovalTaskDto> selectInstanceDetail(String instanceCode) {
        return priceContractApplicationMainMapper.selectInstanceDetail(instanceCode);
    }


    /**
     * 修改合同价格申请主表
     * 
     * @param priceContractApplicationMain 合同价格申请主表
     * @return 结果
     */
    @Override
    public int updatePriceContractApplicationMain(PriceContractApplicationMain priceContractApplicationMain)
    {
        priceContractApplicationMain.setUpdateTime(DateUtils.getNowDate());
        priceContractApplicationMain.setUpdateBy(SecurityUtils.getUsername());
        return priceContractApplicationMainMapper.updatePriceContractApplicationMain(priceContractApplicationMain);

    }

    /**
     * 批量删除合同价格申请主表
     * 
     * @param ids 需要删除的合同价格申请主表主键
     * @return 结果
     */
    @Override
    public int deletePriceContractApplicationMainByIds(List<String> ids)
    {
        if (ids.size() == 0){
            throw new RuntimeException("请选择要删除的数据");
        }
        //删除机制商品明细表数据
        int result = priceContractApplicationGrandsonMapper.updateBatchByMainIds(ids);
        if(result == 0){
            throw new RuntimeException("商品明细数据删除失败");
        }
        //删除机制表数据
        int sonResult = priceContractApplicationSonMapper.updateBatch(ids);
        if(sonResult == 0){
            throw new RuntimeException("机制数据删除失败");
        }
        //删除主表数据
        int mainResult = priceContractApplicationMainMapper.deletePriceContractApplicationMainByIds(ids);
        if(mainResult == 0){
            throw new RuntimeException("主表数据删除失败");
        }
        return mainResult;
    }

    /**
     * 删除合同价格申请主表信息
     * 
     * @param id 合同价格申请主表主键
     * @return 结果
     */
    @Override
    public int deletePriceContractApplicationMainById(Long id)
    {
        return priceContractApplicationMainMapper.deletePriceContractApplicationMainById(id);
    }

    @Override
    public String genertateUrl(long applicationMainId) {
        try {
            //TODO
            String userId = SecurityUtils.getUserId();
            SysUser user = sysUserService.selectUserById(userId);
            LoginUser loginUser = new LoginUser();
            loginUser.setUser(user);
            loginUser.setDeptId(user.getDeptId());
            loginUser.setUserId(user.getUserId());
            loginUser.setPermissions(permissionService.getMenuPermission(user));

            String appId = feishuConfig.getAppId();

            // 1. 首先构建基础的OAuth URL
            String baseOAuthUrl = String.format(
                    "https://open.feishu.cn/open-apis/authen/v1/authorize?app_id=%s&redirect_uri=%s",
                    appId,
                    URLEncoder.encode(
                            String.format("https://yc.xajuzi.com/prod-api/pricecontract/main/watchView?applicationMainId=%s",
                                    applicationMainId),
                            "UTF-8"
                    )
            );

            // 2. 使用applink包装OAuth URL
            String appLinkUrl = String.format(
                    "https://applink.feishu.cn/client/web_url/open?app_id=%s&url=%s",
                    appId,
                    URLEncoder.encode(baseOAuthUrl, "UTF-8")
            );

            return appLinkUrl;
        } catch (Exception e) {
            log.error("生成飞书授权链接失败", e);
            return null;
        }
    }

    @Override
    public int updateStatusByDef1(PriceContractApplicationMain main) {
        return priceContractApplicationMainMapper.updateStatusByDef1(main);
    }

    @Override
    public PriceContractApplicationMain selectMainListByMainId(Long mainId) {
        return priceContractApplicationMainMapper.selectMainListByMainId(mainId);
    }

    @Override
    public PriceContractApplicationMain selectMainPrice(String instanceCode) {
        return priceContractApplicationMainMapper.selectMainPrice(instanceCode);
    }

    @Override
    public List<CostEstimationApprovalTaskDto> selectByInstanceCode(String instanceCode) {
        return priceContractApplicationMainMapper.selectByInstanceCode(instanceCode);
    }

    @Override
    public PriceContractApplicationMain selectByDef1(String instanceId) {
        return priceContractApplicationMainMapper.selectByDef1(instanceId);
    }

    @Override
    public List<Long> selectMainId(PriceContractApplicationGrandson queryParam) {
        return priceContractApplicationMainMapper.selectMainId(queryParam);
    }
}
