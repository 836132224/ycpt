package com.ruoyi.pricemechanismfillingmain.service;

import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;
import com.ruoyi.pricemechanismfillingmain.dto.MechanismExportDto;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismFillingRequestDto;

import java.util.List;
import java.util.Map;

public interface IPriceMechanismFillingMainService {
    /**
     * 查询价格机制填报主列表
     *
     * @param priceMechanismFillingMain 价格机制填报主
     * @return 价格机制填报主集合
     */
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
     * 新增价格填报机制
     * @param priceMechanismFillingRequestDto
     * @return
     */
    PriceMechanismFillingMain insertPriceMechanism(PriceMechanismFillingRequestDto priceMechanismFillingRequestDto);

    PriceMechanismFillingMain getDetailData(String mechanismId);

    /**
     * 更新价格填报机制
     * @param priceMechanismFillingRequestDto
     * @return
     */
    int updateMechanismData(PriceMechanismFillingRequestDto priceMechanismFillingRequestDto);

    int updateApprovalStatus(PriceMechanismFillingMain priceMechanismFillingMain);

    PriceMechanismFillingMain getDataNoId(String mechanismId);

    /**
     * 根据达人名称和直播间名称进行模糊匹配
     * @param expertName
     * @param liveName
     * @return
     */
    List<PriceMechanismFillingMain> getExpertNameAndLiveName(String expertName, String liveName);

    /**
     * 获取当前用户详细数据
     * @return
     */
    Map<String, Object> getUserDetail();

    List<MechanismExportDto> selectPriceMechanismFillingMain(PriceMechanismFillingMain priceMechanismFillingMain);

    PriceMechanismFillingMain insertApprovalPriceMechanism(PriceMechanismFillingRequestDto priceMechanismFillingMain);

    int updateEndTimeByInstanceId(PriceMechanismFillingMain priceMechanismFillingMain);

    int calGross();

}
