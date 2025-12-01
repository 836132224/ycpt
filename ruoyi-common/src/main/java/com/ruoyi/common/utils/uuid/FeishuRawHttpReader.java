package com.ruoyi.common.utils.uuid;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 飞书原生 HTTP 请求工具类
 * 负责底层的 Token 获取和表格读写，不包含业务配置
 */
public class FeishuRawHttpReader {

    private static final Logger log = LoggerFactory.getLogger(FeishuRawHttpReader.class);

    /**
     * 获取 Tenant Access Token
     */
    public static String getTenantAccessToken(String appId, String appSecret) throws Exception {
        String urlStr = "https://open.feishu.cn/open-apis/auth/v3/tenant_access_token/internal";
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        conn.setDoOutput(true);

        JsonObject jsonBody = new JsonObject();
        jsonBody.addProperty("app_id", appId);
        jsonBody.addProperty("app_secret", appSecret);
        String jsonInputString = jsonBody.toString();

        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        StringBuilder response = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) response.append(line.trim());
        }

        JsonObject responseJson = new Gson().fromJson(response.toString(), JsonObject.class);
        if (responseJson.has("code") && responseJson.get("code").getAsInt() != 0) {
            throw new RuntimeException("获取 Token 失败: " + responseJson.get("msg").getAsString());
        }
        
        return responseJson.get("tenant_access_token").getAsString();
    }

    /**
     * 读取电子表格数据
     */
    public static List<List<String>> readSheetRange(String accessToken, String spreadsheetToken, String range) throws Exception {
        String encodedRange = URLEncoder.encode(range, StandardCharsets.UTF_8.toString());
        String urlStr = String.format(
                "https://open.feishu.cn/open-apis/sheets/v2/spreadsheets/%s/values/%s?valueRenderOption=ToString",
                spreadsheetToken, encodedRange);

        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Authorization", "Bearer " + accessToken);
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");

        int responseCode = conn.getResponseCode();
        if (responseCode != 200) {
            handleErrorStream(conn, "读取表格");
        }

        StringBuilder response = readResponseStream(conn);
        JsonObject root = new Gson().fromJson(response.toString(), JsonObject.class);
        
        if (!root.has("code") || root.get("code").getAsInt() != 0) {
            String msg = root.has("msg") ? root.get("msg").getAsString() : "未知错误";
            throw new RuntimeException("飞书读取业务报错: " + msg);
        }

        List<List<String>> resultList = new ArrayList<>();
        if (root.has("data")) {
            JsonObject data = root.getAsJsonObject("data");
            if (data.has("valueRange")) {
                JsonObject valueRange = data.getAsJsonObject("valueRange");
                if (valueRange.has("values")) {
                    JsonArray values = valueRange.getAsJsonArray("values");
                    for (JsonElement rowElement : values) {
                        JsonArray rowArray = rowElement.getAsJsonArray();
                        List<String> rowList = new ArrayList<>();
                        for (JsonElement cell : rowArray) {
                            rowList.add(cell.isJsonNull() ? "" : cell.getAsString());
                        }
                        resultList.add(rowList);
                    }
                }
            }
        }
        return resultList;
    }

    /**
     * 向表格末尾追加数据 (Append)
     */
    public static void appendSheetData(String accessToken, String spreadsheetToken, String range, List<List<String>> dataList) throws Exception {
        String urlStr = String.format(
                "https://open.feishu.cn/open-apis/sheets/v2/spreadsheets/%s/values_append?insertDataOption=INSERT_ROWS",
                spreadsheetToken);

        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Authorization", "Bearer " + accessToken);
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        conn.setDoOutput(true);

        JsonObject valueRange = new JsonObject();
        valueRange.addProperty("range", range);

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

        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = jsonBody.toString().getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        int responseCode = conn.getResponseCode();
        if (responseCode != 200) {
            handleErrorStream(conn, "追加数据");
        }
        
        // 简单验证返回
        readResponseStream(conn);
        log.info("飞书追加数据成功");
    }

    // --- 内部辅助方法 ---

    private static void handleErrorStream(HttpURLConnection conn, String action) throws Exception {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8))) {
            StringBuilder errorResponse = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) errorResponse.append(line);
            throw new RuntimeException(action + " HTTP请求失败: " + errorResponse.toString());
        }
    }

    private static StringBuilder readResponseStream(HttpURLConnection conn) throws Exception {
        StringBuilder response = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }
        return response;
    }
}