package com.ruoyi.materialarchive.service.impl;

import com.lark.oapi.Client;
import com.lark.oapi.service.sheets.v3.model.Find;
import com.lark.oapi.service.sheets.v3.model.FindCondition;
import com.lark.oapi.service.sheets.v3.model.FindSpreadsheetSheetReq;
import com.lark.oapi.service.sheets.v3.model.FindSpreadsheetSheetResp;
import com.ruoyi.common.utils.FeishuRawHttpReader;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.feishu.domain.messageEntity.TextMessage;
import com.ruoyi.materialarchive.domain.MaterialArchive;
import com.ruoyi.materialarchive.service.IMaterialArchiveService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MaterialArchiveService {

    private static final Logger log = LoggerFactory.getLogger(MaterialArchiveService.class);

    // ================= 配置区域 =================
    private static final String APP_ID = "cli_a63bcf29c2f0100c";
    private static final String APP_SECRET = "WlzYQT7KaEeEcqQScNeILcF3bDLV0TOp";
    private static final String SPREADSHEET_TOKEN = "EKMTsI8QXh603stpcTfcIiWEnef";
    private static final String TABLE_ID = "79efb8";

    // ================= 人员配置 =================
    private static final String USER_ID_COST_MAINTAIN = "27agc1f9"; // 赵永霞
     private static final String USER_ID_SECOND_PRICE_MAINTAIN = "f1c5159f"; // 李姝璇
    private static final String USER_ID_ADMIN_BACKUP = "37gadf6e"; // 李旗

    private final Client client;

    public MaterialArchiveService() {
        // SDK 客户端初始化
        this.client = Client.newBuilder(APP_ID, APP_SECRET).build();
    }

    /**
     * 【核心入口】处理新增物料后的飞书同步逻辑
     * 1. 发送成本维护通知
     * 2. 检查或新增电子表格数据
     * 3. 根据情况发送二手价维护通知
     */
    public void processNewMaterialSync(MaterialArchive materialArchive, String operatorNickName, IMaterialArchiveService msgSenderService) {
        String inventoryCode = materialArchive.getInventoryCode();
        String inventoryName = materialArchive.getInventoryName();
        String inventorySpec = materialArchive.getInventorySpec();

        log.info("开始处理飞书同步逻辑: {}", inventoryCode);

        // 1. 发送成本维护通知 (给赵永霞)
        try {
            String msg = String.format("您收到了一条来自%s飞书物料管理档案维护的推送消息,存货编码为%s,请及时前往测算平台进行档案维护(产品、成本、税率字段)，系统链接:http://yc.xajuzi.com/dataManagement/materialarchive",
                    operatorNickName, inventoryCode);
             msgSenderService.sendMessage(new TextMessage(USER_ID_COST_MAINTAIN, msg));
        } catch (Exception e) {
            log.error("发送成本维护通知失败: {}", inventoryCode, e);
        }

        // 2. 处理电子表格同步与二手价通知
        try {
            boolean needSendSecondPriceMsg = false;
            
            // 检查物料在表格中是否存在，以及是否有二手价
            Map<String, Object> existsResult = checkInventoryInMultiDimTable(inventoryCode, "A:A");
            boolean materialExists = (boolean) existsResult.getOrDefault("materialFlag", false);
            boolean priceExists = (boolean) existsResult.getOrDefault("secondPriceFlag", false);

            if (materialExists) {
                // 如果存在，但没有维护二手价，标记需要发送消息
                if (!priceExists) {
                    needSendSecondPriceMsg = true;
                    log.info("物料已存在但无二手价，需发送提醒: {}", inventoryCode);
                }
            } else {
                // 如果不存在，添加到表格，并标记需要发送消息
                addInventoryToSheet(inventoryCode, inventoryName, inventorySpec);
                needSendSecondPriceMsg = true;
            }

            // 3. 发送二手价维护通知 (给李姝璇/李旗)
            if (needSendSecondPriceMsg) {
                String twoMsg = String.format("您收到了一条来自飞书业财平台的推送消息,存货编码【%s】存货名称为【%s】,请及时进行二手价维护，文档链接:https://h2rh5a414y.feishu.cn/sheets/EKMTsI8QXh603stpcTfcIiWEnef",
                        inventoryCode, inventoryName);

                // 发送给二手价维护负责人李姝璇
                 msgSenderService.sendMessage(new TextMessage(USER_ID_SECOND_PRICE_MAINTAIN, twoMsg));
                // 暂时只发给李旗
               // msgSenderService.sendMessage(new TextMessage(USER_ID_ADMIN_BACKUP, twoMsg));
                log.info("已发送二手价维护通知: {}", inventoryCode);
            }

        } catch (Exception e) {
            log.error("同步飞书电子表格或发送二手价通知流程异常: {}", inventoryCode, e);
        }
    }

    /**
     * 检查物料在电子表格中是否存在, 二手价是否存在
     * 使用 SDK 进行查找，使用 HttpReader 进行读取
     */
    public Map<String, Object> checkInventoryInMultiDimTable(String inventoryCode, String range) {
        Map<String, Object> resultParams = new HashMap<>();
        resultParams.put("materialFlag", false);
        resultParams.put("secondPriceFlag", false);

        if (!StringUtils.hasText(inventoryCode)) return resultParams;

        try {
            // 构造查找范围
            String searchRange = range.startsWith("!") ? TABLE_ID + range : TABLE_ID + "!" + range;
            
            // 1. 使用 SDK 查找物料编码所在位置
            FindCondition condition = FindCondition.newBuilder()
                    .range(searchRange)
                    .matchCase(true)
                    .matchEntireCell(false)
                    .searchByRegex(false)
                    .includeFormulas(false)
                    .build();
            
            FindSpreadsheetSheetReq req = FindSpreadsheetSheetReq.newBuilder()
                    .spreadsheetToken(SPREADSHEET_TOKEN) // 使用类常量
                    .sheetId(TABLE_ID)
                    .find(Find.newBuilder().findCondition(condition).find(inventoryCode).build())
                    .build();
            
            FindSpreadsheetSheetResp resp = client.sheets().v3().spreadsheetSheet().find(req);

            if (resp.success() && resp.getData() != null && resp.getData().getFindResult() != null) {
                Integer rowsCount = resp.getData().getFindResult().getRowsCount();
                if (rowsCount != null && rowsCount > 0) {
                    resultParams.put("materialFlag", true);
                    
                    // 2. 找到位置后，检查对应的二手价列 (假设从 A 列映射到 D 列)
                    String matchedCell = resp.getData().getFindResult().getMatchedCells()[0]; // 例如 "A202"
                    String priceCell = matchedCell.replace("A", "D"); // 替换列号为 D
                    String readRange = TABLE_ID + "!" + priceCell + ":" + priceCell;

                    // 获取 Token 准备读取
                    String accessToken = FeishuRawHttpReader.getTenantAccessToken(APP_ID, APP_SECRET);
                    List<List<String>> lists = FeishuRawHttpReader.readSheetRange(accessToken, SPREADSHEET_TOKEN, readRange);

                    if (lists.size() > 0 && lists.get(0).size() > 0 && StringUtils.isNotEmpty(lists.get(0).get(0))) {
                        resultParams.put("secondPriceFlag", true);
                    }
                }
            }
        } catch (Exception e) {
            log.error("查询飞书多维表格异常: {}", inventoryCode, e);
        }
        return resultParams;
    }

    /**
     * 将新物料追加到飞书多维表格
     */
    private void addInventoryToSheet(String code, String name, String spec) throws Exception {
        // 1. 获取 Token
        String accessToken = FeishuRawHttpReader.getTenantAccessToken(APP_ID, APP_SECRET);
        
        // 2. 组装数据
        List<List<String>> insertData = new ArrayList<>();
        List<String> row = new ArrayList<>();
        row.add(code);
        row.add(name);
        row.add(spec);
        insertData.add(row);
        
        // 3. 追加数据
        FeishuRawHttpReader.appendSheetData(accessToken, SPREADSHEET_TOKEN, TABLE_ID, insertData);
    }
}