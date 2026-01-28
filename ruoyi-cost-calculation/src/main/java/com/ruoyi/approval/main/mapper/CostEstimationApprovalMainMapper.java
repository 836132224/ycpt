package com.ruoyi.approval.main.mapper;

import com.ruoyi.approval.main.domain.CostEstimationApprovalMain;
import com.ruoyi.approval.main.dto.UserRoleDto;
import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.enums.DataSourceType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 成本测算审批主Mapper接口
 * 
 * @author ruoyi
 * @date 2025-07-02
 */
@Mapper
@DataSource(DataSourceType.SLAVE)
public interface CostEstimationApprovalMainMapper 
{
    /**
     * 查询成本测算审批主
     * 
     * @param id 成本测算审批主主键
     * @return 成本测算审批主
     */
    public CostEstimationApprovalMain selectCostEstimationApprovalMainById(Long id);

    /**
     * 查询成本测算审批主列表
     * 
     * @param costEstimationApprovalMain 成本测算审批主
     * @return 成本测算审批主集合
     */
    @DataScope(deptAlias = "d", userAlias = "u",conditions = "or")
    public List<CostEstimationApprovalMain> selectCostEstimationApprovalMainList(CostEstimationApprovalMain costEstimationApprovalMain);

    public List<CostEstimationApprovalMain> selectCostEstimationApprovalMainListNew(CostEstimationApprovalMain costEstimationApprovalMain);


    @DataScope(deptAlias = "d", userAlias = "u")
    public List<Map<String,Object>> selectCostEstimationApprovallistOfProduct(BaseEntity baseEntity);

    @DataScope(deptAlias = "d", userAlias = "u")
    public List<Map<String,Object>> selectCostEstimationApprovallistOfProductNew(BaseEntity baseEntity);


    @DataScope()
    public List<Map<String,Object>> selectCostEstimationApprovalcbReport(BaseEntity baseEntity);


    public List<Map<String,Object>> selectCostEstimationApprovalcbReportNew(BaseEntity baseEntity);

    /**
     * 新增成本测算审批主
     * 
     * @param costEstimationApprovalMain 成本测算审批主
     * @return 结果
     */
    public int insertCostEstimationApprovalMain(CostEstimationApprovalMain costEstimationApprovalMain);

    /**
     * 修改成本测算审批主
     * 
     * @param costEstimationApprovalMain 成本测算审批主
     * @return 结果
     */
    public int updateCostEstimationApprovalMain(CostEstimationApprovalMain costEstimationApprovalMain);


    public int resetPackDef2(Map<String,Object> map);
    /**
     * 删除成本测算审批主
     * 
     * @param id 成本测算审批主主键
     * @return 结果
     */
    public int deleteCostEstimationApprovalMainById(Long id);

    /**
     * 批量删除成本测算审批主
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCostEstimationApprovalMainByIds(Long[] ids);

    /**
     * 批量更新接口
     * @param list
     * @return
     */
    int updateBatch(@Param("list") List<CostEstimationApprovalMain> list);


    CostEstimationApprovalMain  selectByApprovalNo(String approvalNo);

    CostEstimationApprovalMain  selectByApprovalId(String approvalId);


    List<UserRoleDto> selectByRoleKey(String roleKey);

    int updateByInstanceCode(CostEstimationApprovalMain costEstimationApprovalMain);

    Integer selectMaxIdOnMonth();

    /**
     * 查询BIP计量单位
     * @return
     */
    List<Map<String, Object>> selectBipDW(String name);

    CostEstimationApprovalMain selectByInstanceCode(String approvalId);

    void updateByApprovalId(CostEstimationApprovalMain costEstimationApprovalMain);

    /**
     * 获取成本测算已提交审批数
     * @param username
     * @return
     */
    int submitCount(String username);

    /**
     * 获取成本测算待审批数
     * @param openId
     * @return
     */
    List<CostEstimationApprovalMain> selectWaitingApproval(String openId);

    int updateStatusByInstanceCode(CostEstimationApprovalMain costEstimationApprovalMain);

    List<CostEstimationApprovalMain> selectAllData(String approvalCode);

    List<CostEstimationApprovalMain> selectTodoList(CostEstimationApprovalMain costEstimationApprovalMain);
}
