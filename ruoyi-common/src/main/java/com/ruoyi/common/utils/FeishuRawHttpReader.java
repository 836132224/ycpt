package com.ruoyi.common.utils;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class FeishuRawHttpReader {
    // 配置你的 App ID 和 Secret
    private static final String APP_ID = "cli_a63bcf29c2f0100c";
    private static final String APP_SECRET = "WlzYQT7KaEeEcqQScNeILcF3bDLV0TOp";

    public static void main(String[] args) {
//        try {
//            // 1. 获取 Tenant Access Token
//            String accessToken = getTenantAccessToken(APP_ID, APP_SECRET);
//            System.out.println("获取到的 Token: " + accessToken);
//            // 2. 定义表格信息
//            String spreadsheetToken = "BtRssXvRTh7fpwtdEcOcVTe5nre";
//            String range = "79efb8!D201:D201"; // 读取范围
//            // 3. 读取指定范围的数据
//            readSheetRange(accessToken, spreadsheetToken, range);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }



        try {
            // 1. 获取 Token
            String accessToken = getTenantAccessToken(APP_ID, APP_SECRET);
            System.out.println("获取到的 Token: " + accessToken);

            // 2. 定义表格信息
            String spreadsheetToken = "BtRssXvRTh7fpwtdEcOcVTe5nre";

            // 3. 准备要插入的数据 (例如插入一行数据：姓名、年龄、部门)
            List<List<String>> insertData = new ArrayList<>();
            List<String> row1 = new ArrayList<>();
            row1.add("666661");
            row1.add("测试产品1");
            row1.add("R型1");
            insertData.add(row1);
            // 4. 执行插入 (范围只需指定 Sheet 名称或起始单元格，例如 "79efb8!A1")
            // 注意：这会在 A1 位置通过"插入行"的方式添加数据，原有数据会下移
            // String insertRange = "79efb8!A202:F202";
            String insertRange = "79efb8";
            appendSheetData(accessToken, spreadsheetToken, insertRange, insertData);
            // 5. (可选) 再次读取确认
            // readSheetRange(accessToken, spreadsheetToken, "79efb8!D201:D205");
        } catch (Exception e) {
            e.printStackTrace();
        }





    }
    /**
     * 步骤 1: 获取 Tenant Access Token
     * 接口文档: https://open.feishu.cn/document/server-docs/authentication-management/access-token/tenant_access_token_internal
     */
    public static String getTenantAccessToken(String appId, String appSecret) throws Exception {
        String urlStr = "https://open.feishu.cn/open-apis/auth/v3/tenant_access_token/internal";
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        // 设置请求方法为 POST
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        conn.setDoOutput(true); // 允许输出请求体

        // 构建 JSON 请求体
        JsonObject jsonBody = new JsonObject();
        jsonBody.addProperty("app_id", appId);
        jsonBody.addProperty("app_secret", appSecret);
        String jsonInputString = jsonBody.toString();

        // 发送请求数据
        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        // 读取响应
        StringBuilder response = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }
        }

        // 解析返回的 JSON 拿到 tenant_access_token
        JsonObject responseJson = new Gson().fromJson(response.toString(), JsonObject.class);
        if (responseJson.get("code").getAsInt() != 0) {
            throw new RuntimeException("获取 Token 失败: " + responseJson.get("msg").getAsString());
        }
        
        return responseJson.get("tenant_access_token").getAsString();
    }

    /**
     * 读取电子表格数据
     * 接口文档: https://open.feishu.cn/document/server-docs/docs/sheets-v3/data-operation/reading-a-single-range
     */
    public static List<List<String>> readSheetRange(String accessToken, String spreadsheetToken, String range) throws Exception {

        // 1. URL 编码处理 (防止 sheet 名称包含空格或特殊字符导致请求失败)
        String encodedRange = URLEncoder.encode(range, StandardCharsets.UTF_8.toString());
        // 2. 构建 URL (强制使用 ToString 格式，保证所有数据都作为字符串返回，防止精度丢失)
        String urlStr = String.format(
                "https://open.feishu.cn/open-apis/sheets/v2/spreadsheets/%s/values/%s?valueRenderOption=ToString",
                spreadsheetToken, encodedRange);

        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Authorization", "Bearer " + accessToken);
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");

        // 3. 检查 HTTP 状态码
        int responseCode = conn.getResponseCode();
        if (responseCode != 200) {
            // 读取错误流以便调试
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8))) {
                StringBuilder errorResponse = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) errorResponse.append(line);
                throw new RuntimeException("HTTP请求失败 Code: " + responseCode + ", Msg: " + errorResponse.toString());
            }
        }

        // 4. 读取正常响应
        StringBuilder response = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }

        // 5. 解析 JSON (Gson)
        JsonObject root = new Gson().fromJson(response.toString(), JsonObject.class);
        // 6. 检查业务状态码 (code == 0 才是成功)
        if (!root.has("code") || root.get("code").getAsInt() != 0) {
            String msg = root.has("msg") ? root.get("msg").getAsString() : "未知错误";
            throw new RuntimeException("飞书业务报错: " + msg);
        }

        // 7. 提取数据并转换为 Java 对象
        List<List<String>> resultList = new ArrayList<>();
        JsonObject data = root.getAsJsonObject("data");
        if (data != null && data.has("valueRange")) {
            JsonObject valueRange = data.getAsJsonObject("valueRange");
            if (valueRange.has("values")) {
                JsonArray values = valueRange.getAsJsonArray("values");

                // 遍历 JSON 数组转为 List<List<String>>
                for (JsonElement rowElement : values) {
                    JsonArray rowArray = rowElement.getAsJsonArray();
                    List<String> rowList = new ArrayList<>();
                    for (JsonElement cell : rowArray) {
                        // 如果单元格是 null，转为空字符串，防止空指针
                        rowList.add(cell.isJsonNull() ? "" : cell.getAsString());
                    }
                    resultList.add(rowList);
                }
            }
        }
        return resultList;
    }




    /**
     * 向指定范围插入数据 (Prepend)
     * 接口文档: https://open.feishu.cn/document/server-docs/docs/sheets-v3/data-operation/prepend-data
     * @param accessToken tenant_access_token
     * @param spreadsheetToken 表格的 token
     * @param range 操作范围，例如 "79efb8!A1:C1" (指定 Sheet 和起始位置)
     * @param dataList 要插入的二维数据列表
     */
    public static void prependSheetData(String accessToken, String spreadsheetToken, String range, List<List<String>> dataList) throws Exception {
        // 1. 构建 URL
        // 注意：飞书 V2 接口中，prepend 操作的 URL 格式如下
        String urlStr = String.format(
                "https://open.feishu.cn/open-apis/sheets/v2/spreadsheets/%s/values_prepend",
                spreadsheetToken);

        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Authorization", "Bearer " + accessToken);
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        conn.setDoOutput(true);

        // 2. 构建 JSON 请求体 (Gson)
        // 结构: { "valueRange": { "range": "...", "values": [ [...], [...] ] } }
        JsonObject valueRange = new JsonObject();
        valueRange.addProperty("range", range);

        JsonArray valuesArray = new JsonArray();
        if (dataList != null) {
            for (List<String> row : dataList) {
                JsonArray rowArray = new JsonArray();
                for (String cell : row) {
                    rowArray.add(cell); // 添加单元格数据
                }
                valuesArray.add(rowArray);
            }
        }
        valueRange.add("values", valuesArray);

        JsonObject jsonBody = new JsonObject();
        jsonBody.add("valueRange", valueRange);

        // 3. 发送请求
        String jsonInputString = jsonBody.toString();
        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        // 4. 处理响应
        int responseCode = conn.getResponseCode();
        // 如果 HTTP 状态码不是 200，读取错误流
        if (responseCode != 200) {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8))) {
                StringBuilder errorResponse = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) errorResponse.append(line);
                throw new RuntimeException("HTTP 插入请求失败 Code: " + responseCode + ", Msg: " + errorResponse.toString());
            }
        }

        // 读取成功响应
        StringBuilder response = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }
        // 5. 验证业务状态码
        JsonObject root = new Gson().fromJson(response.toString(), JsonObject.class);
        if (!root.has("code") || root.get("code").getAsInt() != 0) {
            String msg = root.has("msg") ? root.get("msg").getAsString() : "未知错误";
            throw new RuntimeException("飞书插入数据业务报错: " + msg);
        }
        System.out.println("插入数据成功: " + response.toString());
    }



    /**
     * 优向表格末尾追加数据 (Append)
     * 不需要计算具体行号，API 会自动查找最后一行。
     * 接口文档: https://open.feishu.cn/document/server-docs/docs/sheets-v3/data-operation/append-data
     *
     * @param accessToken tenant_access_token
     * @param spreadsheetToken 表格 token
     * @param range 范围，通常只需指定 SheetID 或 列范围，例如 "79efb8" 或 "79efb8!A:C"
     * @param dataList 要追加的数据
     */
    public static void appendSheetData(String accessToken, String spreadsheetToken, String range, List<List<String>> dataList) throws Exception {
        // 1. 构建 URL (注意这里变成了 values_append)
        // insertDataOption=INSERT_ROWS 表示如果后面有空行也会作为新行插入，防止覆盖格式
        String urlStr = String.format(
                "https://open.feishu.cn/open-apis/sheets/v2/spreadsheets/%s/values_append?insertDataOption=INSERT_ROWS",
                spreadsheetToken);

        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Authorization", "Bearer " + accessToken);
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        conn.setDoOutput(true);

        // 2. 构建 JSON 请求体
        // 结构: { "valueRange": { "range": "...", "values": [...] } }
        JsonObject valueRange = new JsonObject();
        valueRange.addProperty("range", range); // 这里 range 只需要写 SheetID 即可

        JsonArray valuesArray = new JsonArray();
        if (dataList != null) {
            for (List<String> row : dataList) {
                JsonArray rowArray = new JsonArray();
                for (String cell : row) {
                    rowArray.add(cell);
                }
                valuesArray.add(rowArray);
            }
        }
        valueRange.add("values", valuesArray);

        JsonObject jsonBody = new JsonObject();
        jsonBody.add("valueRange", valueRange);

        // 3. 发送请求
        String jsonInputString = jsonBody.toString();
        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        // 4. 处理响应状态
        int responseCode = conn.getResponseCode();
        if (responseCode != 200) {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8))) {
                StringBuilder errorResponse = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) errorResponse.append(line);
                throw new RuntimeException("HTTP 追加请求失败 Code: " + responseCode + ", Msg: " + errorResponse.toString());
            }
        }

        // 5. 读取响应内容
        StringBuilder response = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }

        // 6. 验证业务状态
        JsonObject root = new Gson().fromJson(response.toString(), JsonObject.class);
        if (!root.has("code") || root.get("code").getAsInt() != 0) {
            String msg = root.has("msg") ? root.get("msg").getAsString() : "未知错误";
            throw new RuntimeException("飞书追加数据业务报错: " + msg);
        }

        System.out.println("追加数据成功: " + response.toString());
    }






















}