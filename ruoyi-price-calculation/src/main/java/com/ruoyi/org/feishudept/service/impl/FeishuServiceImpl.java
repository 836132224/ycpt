package com.ruoyi.org.feishudept.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.org.feishudept.domain.FeishuDept;
import com.ruoyi.org.feishudept.mapper.FeishuDeptMapper;
import com.ruoyi.org.feishudept.service.FeishuService;
import com.ruoyi.org.feishuemployee.domain.FeishuEmployee;
import com.ruoyi.org.feishuemployee.mapper.FeishuEmployeeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
public class FeishuServiceImpl implements FeishuService {

    @Autowired
    private FeishuApprovalService feishuApprovalService;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private FeishuEmployeeMapper employeeMapper;

    @Autowired
    private FeishuDeptMapper deptMapper;



    /**
     * 同步飞书组织架构
     */
    @Transactional
    public void syncOrganization() {
        // 1. 同步部门信息
//        syncDepartments();

        // 2. 同步员工信息
        syncEmployees();
    }

    // 获取部门列表
//    public List<JSONObject> getDepartmentList() {
//        String token = feishuApprovalService.getAccessToken();
//        String url = "https://open.feishu.cn/open-apis/contact/v3/departments?parent_department_id=0&fetch_child=true";
//
//        // 构建请求头
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_JSON);
//        headers.set("Authorization", "Bearer " + token);
//
//        // 构建请求实体
//        HttpEntity<String> entity = new HttpEntity<>(headers);
//
//        // 发送 GET 请求
//        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
//
//        // 解析响应
//        String responseBody = response.getBody();
//        if (responseBody == null) {
//            throw new RuntimeException("调用飞书API失败：返回为空");
//        }
//
//        JSONObject jsonObject = JSONObject.parseObject(responseBody);
//        return jsonObject.getJSONObject("data").getJSONArray("items").toJavaList(JSONObject.class);
//
//    }

    // 获取部门下的员工列表
//    public List<JSONObject> getEmployeeListByDept(String departmentId) {
//        String token = feishuApprovalService.getAccessToken();
//        String url = String.format("https://open.feishu.cn/open-apis/contact/v3/users/find_by_department?department_id=%s", departmentId);
//
//        // 构建请求头
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_JSON);
//        headers.set("Authorization", "Bearer " + token);
//
//        // 构建请求实体
//        HttpEntity<String> entity = new HttpEntity<>(headers);
//
//        // 发送 GET 请求
//        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
//
//        // 解析响应
//        String responseBody = response.getBody();
//        if (responseBody == null) {
//            throw new RuntimeException("调用飞书API失败：返回为空");
//        }
//
//        JSONObject jsonObject = JSONObject.parseObject(responseBody);
//        return jsonObject.getJSONObject("data").getJSONArray("items").toJavaList(JSONObject.class);
//    }

    // 获取部门列表（带分页）
    public List<JSONObject> getDepartmentList() {
        String token = feishuApprovalService.getAccessToken();
        String url = "https://open.feishu.cn/open-apis/contact/v3/departments?parent_department_id=0&fetch_child=true&page_size=50";

        List<JSONObject> allDepts = new ArrayList<>();
        String pageToken = null;

        do {
            String requestUrl = pageToken == null ? url : url + "&page_token=" + pageToken;

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + token);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(requestUrl, HttpMethod.GET, entity, String.class);

            JSONObject jsonObject = JSONObject.parseObject(response.getBody());
            JSONObject data = jsonObject.getJSONObject("data");

            allDepts.addAll(data.getJSONArray("items").toJavaList(JSONObject.class));
            pageToken = data.getString("page_token");

        } while (pageToken != null && !pageToken.isEmpty());
        return allDepts;
    }

    // 获取部门下的员工列表（带分页）
    public List<JSONObject> getEmployeeListByDept(String departmentId) {
        String token = feishuApprovalService.getAccessToken();
        String url = String.format("https://open.feishu.cn/open-apis/contact/v3/users/find_by_department?department_id=%s&page_size=50", departmentId);

        List<JSONObject> allEmployees = new ArrayList<>();
        String pageToken = null;

        do {
            String requestUrl = pageToken == null ? url : url + "&page_token=" + pageToken;

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + token);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(requestUrl, HttpMethod.GET, entity, String.class);

            // 防空指针解析
            String responseBody = response.getBody();
            if (StringUtils.isEmpty(responseBody)) {
                throw new RuntimeException("调用飞书API失败：返回为空");
            }

            JSONObject jsonObject = JSONObject.parseObject(responseBody);
            if (!jsonObject.containsKey("data")) {
                throw new RuntimeException("调用飞书API失败：响应中缺少 'data' 字段");
            }

            JSONObject data = jsonObject.getObject("data", JSONObject.class);
            if (data == null) {
                throw new RuntimeException("调用飞书API失败：'data' 字段为 null");
            }

            if (data.containsKey("items") && data.getObject("items", List.class) != null) {
                List<JSONObject> items = data.getJSONArray("items").toJavaList(JSONObject.class);
                allEmployees.addAll(items);
            }

            pageToken = data.getString("page_token");

        } while (pageToken != null && !pageToken.isEmpty());

        return allEmployees;
    }


    /**
     * 同步飞书部门信息到本地数据库
     */
    private void syncDepartments() {
        List<JSONObject> deptList = getDepartmentList();
        for (JSONObject dept : deptList) {
            System.out.println(dept);
            FeishuDept sysDept = new FeishuDept();
            sysDept.setId(dept.getString("open_department_id"));
            sysDept.setLeaderUserId(dept.getString("leader_user_id"));
            sysDept.setLeaders(dept.getString("leaders"));
            sysDept.setMemberCount(dept.getLong("member_count"));
            sysDept.setName(dept.getString("name"));
            sysDept.setOrder(dept.getString("order"));
            sysDept.setParentId(dept.getString("parent_department_id"));
            sysDept.setPrimaryMemberCount(dept.getLong("primary_member_count"));
            sysDept.setStatus(dept.getString("status"));
            sysDept.setCreateTime(new Date());
            sysDept.setCreateBy("admin");
            FeishuDept feishuDept = deptMapper.selectFeishuDeptById(sysDept.getId());
            if(Objects.nonNull(feishuDept)){
                deptMapper.updateFeishuDept(sysDept);
            }else {
                deptMapper.insertFeishuDept(sysDept);
            }
        }
    }

    /**
     * 同步飞书员工信息到本地数据库
     */
    private void syncEmployees() {
        // 先获取所有部门
        List<FeishuDept> depts = deptMapper.selectFeishuDeptList(new FeishuDept());

        for (FeishuDept dept : depts) {
            List<JSONObject> empList = getEmployeeListByDept(dept.getId());

            for (JSONObject emp : empList) {
                System.out.println(emp.toJSONString());
                FeishuEmployee employee = new FeishuEmployee();
                if(emp.getString("name").equals("严亚娟")){
                    System.out.println(emp);
                    System.out.println(emp.getString("custom_attrs"));
                }
                employee.setId(emp.getString("user_id"));
                employee.setName(emp.getString("name"));
                // 处理上级领导
                String leaderUserId = emp.getString("leader_user_id");
                employee.setLeaderId(leaderUserId);
                employee.setCity(emp.getString("city"));
                employee.setCountry(emp.getString("country"));
                employee.setCustomAttrs(emp.getString("custom_attrs"));
                employee.setDepartmentIds(emp.getString("department_ids"));
                employee.setDescription(emp.getString("description"));
                employee.setEmail(emp.getString("email"));
                employee.setEmployeeNo(emp.getString("employee_no"));
                employee.setEmployeeType(emp.getLong("employee_type"));
                employee.setGender(emp.getLong("gender"));
                employee.setIsTenantManager(emp.getString("is_tenant_manager"));
                employee.setJobTitle(emp.getString("job_title"));
                employee.setJoinTime(emp.getString("join_time"));
                employee.setMobileVisible(emp.getString("mobile_visible"));
                employee.setMobile(emp.getString("mobile"));
                employee.setOpenId(emp.getString("open_id"));
                employee.setStatus(emp.getString("status"));
                employee.setUnionId(emp.getString("union_id"));
                employee.setWorkStation(emp.getString("work_station"));

                employee.setDeptId(dept.getId());


//                JSONObject leader = emp.getJSONObject("leader");
//                if (leader != null) {
//                    employee.setLeaderId(leader.getLong("leader_id"));
//                }

                employee.setCreateTime(new Date());
                FeishuEmployee feishuEmployee = employeeMapper.selectFeishuEmployeeById(employee.getId());
                if(Objects.nonNull(feishuEmployee)){
                    employeeMapper.updateFeishuEmployee(employee);
                }else {
                    employeeMapper.insertFeishuEmployee(employee);
                }
            }
        }
    }

}
