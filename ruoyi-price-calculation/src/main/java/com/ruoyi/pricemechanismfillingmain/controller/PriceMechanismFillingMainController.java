package com.ruoyi.pricemechanismfillingmain.controller;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivity;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivityMaterial;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismFillingRequestDto;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismActivityMaterialService;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismActivityService;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismFillingMainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.text.ParseException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/system/pricemechanismfillingmain")
public class PriceMechanismFillingMainController extends BaseController {

    @Autowired
    private IPriceMechanismFillingMainService priceMechanismFillingMainService;

    @Autowired
    private IPriceMechanismActivityService priceMechanismActivityService;

    @Autowired
    private IPriceMechanismActivityMaterialService priceMechanismActivityMaterialService;


    @GetMapping("/getUserDetail")
    public AjaxResult getUserDetail() {
        Map<String,Object> userDetail =  priceMechanismFillingMainService.getUserDetail();
        return AjaxResult.success(userDetail);
    }

    /**
     * @param expertName
     * @param liveName
     * @return
     */
    @GetMapping("/getExpertNameAndLiveName")
    public AjaxResult getExpertNameAndLiveName(String expertName, String liveName) {
        List<PriceMechanismFillingMain> list = priceMechanismFillingMainService.getExpertNameAndLiveName(expertName, liveName);
        return AjaxResult.success(list);
    }


    /**
     * 查询价格机制填报主列表
     */
//    @PreAuthorize("@ss.hasPermi('system:pricemechanismfillingmain:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceMechanismFillingMain priceMechanismFillingMain) {
        //获取当前用户的userId
        startPage();
        List<PriceMechanismFillingMain> list = priceMechanismFillingMainService.selectPriceMechanismFillingMainList(priceMechanismFillingMain);
        return getDataTable(list);
    }

    /**
     * 导出价格机制填报主列表
     */
    @PreAuthorize("@ss.hasPermi('system:pricemechanismfillingmain:export')")
    @Log(title = "价格机制填报主", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PriceMechanismFillingMain priceMechanismFillingMain) {
        List<PriceMechanismFillingMain> list = priceMechanismFillingMainService.selectPriceMechanismFillingMainList(priceMechanismFillingMain);
        ExcelUtil<PriceMechanismFillingMain> util = new ExcelUtil<>(PriceMechanismFillingMain.class);
        util.exportExcel(response, list, "价格机制填报主数据");
    }

    /**
     * 获取价格机制填报主详细信息
     */
//    @PreAuthorize("@ss.hasPermi('system:pricemechanismfillingmain:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return success(priceMechanismFillingMainService.selectPriceMechanismFillingMainById(id));
    }

    @GetMapping("/getId")
    public AjaxResult getId() {
        PriceMechanismFillingRequestDto priceMechanismFillingDto = new PriceMechanismFillingRequestDto();
        String id = UUID.randomUUID().toString().replace("-", "");
        priceMechanismFillingDto.setId(id);
        return AjaxResult.success(priceMechanismFillingDto);
    }


    /**
     * 新增价格机制填报
     */
    @PreAuthorize("@ss.hasPermi('system:pricemechanismfillingmain:add')")
    @Log(title = "价格机制填报主", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PriceMechanismFillingRequestDto priceMechanismFillingRequestDto) throws ParseException {
        String id = priceMechanismFillingRequestDto.getId();
        if(Objects.nonNull(id)){
            int result = priceMechanismFillingMainService.updateMechanismData(priceMechanismFillingRequestDto);
            if(result > 0){
                return AjaxResult.success("填报数据更新成功");
            }else {
                return AjaxResult.error("填报数据更新失败,请联系技术人员处理");
            }
        }else {
            Integer mechanismType = priceMechanismFillingRequestDto.getMechanismType();
            PriceMechanismFillingMain priceMechanismFillingMain = new PriceMechanismFillingMain();
            Long userId = SecurityUtils.getUserId();
            priceMechanismFillingMain.setUserId(userId);
            priceMechanismFillingMain.setMechanismStatus(0);
            List<PriceMechanismFillingMain> priceMechanismFillingMains = priceMechanismFillingMainService.selectPriceMechanismFillingMainList(priceMechanismFillingMain);
            if (priceMechanismFillingMains.size() >= 3) {
                return AjaxResult.error("您的填报暂存数量已经达到三次,请提交审批通过后重新填报");
            }
            if (Objects.isNull(mechanismType)) {
                return AjaxResult.error("填报类型不能为空");
            }
            PriceMechanismFillingMain priceMechanism = priceMechanismFillingMainService.insertPriceMechanism(priceMechanismFillingRequestDto);
//            if (i == -1) {
//                return AjaxResult.error("ROI数据有误,请核对后进行测算");
//            } else if (i == -2) {
//                return AjaxResult.error("主品和秒杀品必须的品牌必须和上面填写的品牌一致");
//            }else {
//                return AjaxResult.success("填报数据暂存成功",priceMechanismFillingRequestDto);
//            }
            return AjaxResult.success("填报数据暂存成功",priceMechanism);
        }
    }

    /**
     * 修改价格机制填报主
     */
    @PreAuthorize("@ss.hasPermi('system:pricemechanismfillingmain:edit')")
    @Log(title = "价格机制填报主", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PriceMechanismFillingMain priceMechanismFillingMain) {
        return toAjax(priceMechanismFillingMainService.updatePriceMechanismFillingMain(priceMechanismFillingMain));
    }

    /**
     * 根据机制id更新机制填报数据
     */
    @PutMapping("/updateMechanismData")
    public AjaxResult updateMechanismData(@RequestBody PriceMechanismFillingRequestDto priceMechanismFillingRequestDto) {
        String id = priceMechanismFillingRequestDto.getId();

        int result = priceMechanismFillingMainService.updateMechanismData(priceMechanismFillingRequestDto);
        if(result > 0){
            return AjaxResult.success("填报数据更新成功");
        }else {
            return AjaxResult.error("填报数据更新失败,请联系技术人员处理");
        }

    }

    /**
     * 删除价格机制填报主
     */
    @PreAuthorize("@ss.hasPermi('system:pricemechanismfillingmain:remove')")
    @Log(title = "价格机制填报主", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(priceMechanismFillingMainService.deletePriceMechanismFillingMainByIds(ids));
    }

    /**
     * 获取详情数据
     * @param mechanismId
     * @return
     */
    @GetMapping("/getDetailData")
    public AjaxResult getDetailData(String mechanismId) {
        PriceMechanismFillingMain priceMechanismFillingMain = priceMechanismFillingMainService.getDetailData(mechanismId);
        return AjaxResult.success(priceMechanismFillingMain);
    }

    /**
     * 获取详情数据（返回数据不带id）
     * @param mechanismId
     * @return
     */
    @GetMapping("/getDataNoId")
    public AjaxResult getDataNoId(String mechanismId) {
        PriceMechanismFillingMain priceMechanismFillingMain = priceMechanismFillingMainService.getDataNoId(mechanismId);
        return AjaxResult.success(priceMechanismFillingMain);
    }



    @PostMapping("/copyMechanism")
    public AjaxResult copyMechanism(@RequestBody PriceMechanismFillingRequestDto priceMechanismFillingRequestDto) {
        //获取 MechanismId
        String mechanismId = priceMechanismFillingRequestDto.getId();
        PriceMechanismFillingMain priceMechanismFillingMain = priceMechanismFillingMainService.getDetailData(mechanismId);
        String id = UUID.randomUUID().toString().replace("-", "");
        priceMechanismFillingMain.setId(id);
        int i = priceMechanismFillingMainService.insertPriceMechanismFillingMain(priceMechanismFillingMain);
        List<PriceMechanismActivity> activities = priceMechanismFillingMain.getActivities();
        for (PriceMechanismActivity activity : activities) {
            activity.setId(UUID.randomUUID().toString().replace("-", ""));
            activity.setMechanismId(id);
            priceMechanismActivityService.insertPriceMechanismActivity(activity);
            List<PriceMechanismActivityMaterial> materials = activity.getMaterials();
            for (PriceMechanismActivityMaterial material : materials) {
                material.setId(UUID.randomUUID().toString().replace("-", ""));
                material.setActivityId(activity.getId());
                priceMechanismActivityMaterialService.add(material);
            }
        }
        return AjaxResult.success(priceMechanismFillingMain);
    }


}
