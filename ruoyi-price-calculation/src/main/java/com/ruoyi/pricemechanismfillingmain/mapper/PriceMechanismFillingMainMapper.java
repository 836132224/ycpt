package com.ruoyi.pricemechanismfillingmain.mapper;

import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivity;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismFillingRequestDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
@DataSource(DataSourceType.SLAVE)
public interface PriceMechanismFillingMainMapper  {
    /**
     * 查询价格机制填报主列表
     *
     * @param priceMechanismFillingMain 价格机制填报主
     * @return 价格机制填报主集合
     */
    @DataScope(deptAlias = "d", userAlias = "u")
    public List<PriceMechanismFillingMain> selectPriceMechanismFillingMainList(PriceMechanismFillingMain priceMechanismFillingMain);

    /**
     * 查询价格机制填报主
     *
     * @param id 价格机制填报主ID
     * @return 价格机制填报主
     */
    public PriceMechanismFillingMain selectPriceMechanismFillingMainById(String id);

    /**
     * 新增价格机制填报主
     *
     * @param priceMechanismFillingMain 价格机制填报主
     * @return 结果
     */
    public int insertPriceMechanismFillingMain(PriceMechanismFillingMain priceMechanismFillingMain);

    /**
     * 修改价格机制填报主
     *
     * @param priceMechanismFillingMain 价格机制填报主
     * @return 结果
     */
    public int updatePriceMechanismFillingMain(PriceMechanismFillingMain priceMechanismFillingMain);

    /**
     * 删除价格机制填报主
     *
     * @param id 价格机制填报主ID
     * @return 结果
     */
    public int deletePriceMechanismFillingMainById(Long id);

    /**
     * 批量删除价格机制填报主
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deletePriceMechanismFillingMainByIds(Long[] ids);

    /**
     * 根据机制id更新审批状态
     * @param priceMechanismFillingRequestDto
     * @return
     */
    int updateApprovalStatus(PriceMechanismFillingRequestDto priceMechanismFillingRequestDto);

    List<PriceMechanismFillingMain> getExpertName(@Param("expertName") String expertName,
                                                             @Param("liveRoomName") String liveRoomName);

    List<PriceMechanismFillingMain> getLiveName(@Param("expertName") String expertName,
                                                             @Param("liveRoomName") String liveRoomName);

    /**
     * 根据用户id统计机制总数
     * @param priceMechanismFillingMain
     * @return
     */
    int totalByUserId(PriceMechanismFillingMain priceMechanismFillingMain);

    /**
     * 更新机制审批状态
     * @param priceMechanismFillingMain
     * @return
     */
    int updatePriceMechanismStatus(PriceMechanismFillingMain priceMechanismFillingMain);

    /**
     * 根据实例id更新审批结束时间
     * @param priceMechanismFillingMain
     * @return
     */
    int updateEndTimeByInstanceId(PriceMechanismFillingMain priceMechanismFillingMain);

    /**
     * 获取提交数量
     * @param username
     * @return
     */
    int submitCount(String username);

    List<PriceMechanismFillingMain> selectWaitingApproval(String openId);
}
