<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="填报人ID" prop="userId">
        <el-input
          v-model="queryParams.userId"
          placeholder="请输入填报人ID"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="电话号码" prop="userPhone">
        <el-input
          v-model="queryParams.userPhone"
          placeholder="请输入电话号码"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="填报人姓名" prop="userName">
        <el-input
          v-model="queryParams.userName"
          placeholder="请输入填报人姓名"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="平台字典key" prop="platformKey">
        <el-input
          v-model="queryParams.platformKey"
          placeholder="请输入平台字典key"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="平台name" prop="platformName">
        <el-input
          v-model="queryParams.platformName"
          placeholder="请输入平台name"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="大促等级字典key" prop="promotionLevelKey">
        <el-input
          v-model="queryParams.promotionLevelKey"
          placeholder="请输入大促等级字典key"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="大促等级字典type" prop="promotionLevelValue">
        <el-input
          v-model="queryParams.promotionLevelValue"
          placeholder="请输入大促等级字典type"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="大促等级name" prop="promotionLevelName">
        <el-input
          v-model="queryParams.promotionLevelName"
          placeholder="请输入大促等级name"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="达人名称" prop="expertName">
        <el-input
          v-model="queryParams.expertName"
          placeholder="请输入达人名称"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="达人等级字典key" prop="expertLevelKey">
        <el-input
          v-model="queryParams.expertLevelKey"
          placeholder="请输入达人等级字典key"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="达人等级name" prop="expertLevelName">
        <el-input
          v-model="queryParams.expertLevelName"
          placeholder="请输入达人等级name"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="合作频次字典key" prop="cooperationFrequencyKey">
        <el-input
          v-model="queryParams.cooperationFrequencyKey"
          placeholder="请输入合作频次字典key"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="合作频次name" prop="cooperationFrequencyName">
        <el-input
          v-model="queryParams.cooperationFrequencyName"
          placeholder="请输入合作频次name"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="优惠方式字典key" prop="discountMethodsKey">
        <el-input
          v-model="queryParams.discountMethodsKey"
          placeholder="请输入优惠方式字典key"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="优惠方式name" prop="discountMethodsName">
        <el-input
          v-model="queryParams.discountMethodsName"
          placeholder="请输入优惠方式name"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="品牌字典key" prop="brandDictionaryKey">
        <el-input
          v-model="queryParams.brandDictionaryKey"
          placeholder="请输入品牌字典key"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="品牌name" prop="brandDictionaryName">
        <el-input
          v-model="queryParams.brandDictionaryName"
          placeholder="请输入品牌name"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="坑位费" prop="pitFee">
        <el-input
          v-model="queryParams.pitFee"
          placeholder="请输入坑位费"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="直播时间" prop="liveTime">
        <el-date-picker clearable
          v-model="queryParams.liveTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="请选择直播时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="佣金比例(%)" prop="commissionRate">
        <el-input
          v-model="queryParams.commissionRate"
          placeholder="请输入佣金比例(%)"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="直播间名称" prop="liveRoomName">
        <el-input
          v-model="queryParams.liveRoomName"
          placeholder="请输入直播间名称"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="坑产预估" prop="pitProductionEstimation">
        <el-input
          v-model="queryParams.pitProductionEstimation"
          placeholder="请输入坑产预估"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="Roi" prop="roi">
        <el-input
          v-model="queryParams.roi"
          placeholder="请输入Roi"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="审批流ID" prop="approvalProcessId">
        <el-input
          v-model="queryParams.approvalProcessId"
          placeholder="请输入审批流ID"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="审批结果" prop="approvalResult">
        <el-input
          v-model="queryParams.approvalResult"
          placeholder="请输入审批结果"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="审批创建时间" prop="approvalCreationTime">
        <el-date-picker clearable
          v-model="queryParams.approvalCreationTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="请选择审批创建时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="预留字段1" prop="def1">
        <el-input
          v-model="queryParams.def1"
          placeholder="请输入预留字段1"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段2" prop="def2">
        <el-input
          v-model="queryParams.def2"
          placeholder="请输入预留字段2"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段3" prop="def3">
        <el-input
          v-model="queryParams.def3"
          placeholder="请输入预留字段3"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段4" prop="def4">
        <el-input
          v-model="queryParams.def4"
          placeholder="请输入预留字段4"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段5" prop="def5">
        <el-input
          v-model="queryParams.def5"
          placeholder="请输入预留字段5"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['system:main:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['system:main:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['system:main:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['system:main:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="mainList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="填报人ID" align="center" prop="userId" />
      <el-table-column label="电话号码" align="center" prop="userPhone" />
      <el-table-column label="填报人姓名" align="center" prop="userName" />
      <el-table-column label="平台字典key" align="center" prop="platformKey" />
      <el-table-column label="平台字典type" align="center" prop="platformType" />
      <el-table-column label="平台name" align="center" prop="platformName" />
      <el-table-column label="大促等级字典key" align="center" prop="promotionLevelKey" />
      <el-table-column label="大促等级字典type" align="center" prop="promotionLevelValue" />
      <el-table-column label="大促等级name" align="center" prop="promotionLevelName" />
      <el-table-column label="达人名称" align="center" prop="expertName" />
      <el-table-column label="达人等级字典key" align="center" prop="expertLevelKey" />
      <el-table-column label="达人等级字典type" align="center" prop="expertLevelType" />
      <el-table-column label="达人等级name" align="center" prop="expertLevelName" />
      <el-table-column label="合作频次字典key" align="center" prop="cooperationFrequencyKey" />
      <el-table-column label="合作频次字典type" align="center" prop="cooperationFrequencyType" />
      <el-table-column label="合作频次name" align="center" prop="cooperationFrequencyName" />
      <el-table-column label="优惠方式字典key" align="center" prop="discountMethodsKey" />
      <el-table-column label="优惠方式字典type" align="center" prop="discountMethodsType" />
      <el-table-column label="优惠方式name" align="center" prop="discountMethodsName" />
      <el-table-column label="品牌字典key" align="center" prop="brandDictionaryKey" />
      <el-table-column label="品牌字典type" align="center" prop="brandDictionaryType" />
      <el-table-column label="品牌name" align="center" prop="brandDictionaryName" />
      <el-table-column label="坑位费" align="center" prop="pitFee" />
      <el-table-column label="直播时间" align="center" prop="liveTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.liveTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="佣金比例(%)" align="center" prop="commissionRate" />
      <el-table-column label="直播间名称" align="center" prop="liveRoomName" />
      <el-table-column label="坑产预估" align="center" prop="pitProductionEstimation" />
      <el-table-column label="Roi" align="center" prop="roi" />
      <el-table-column label="机制类型(0：达播；1：自营)" align="center" prop="mechanismType" />
      <el-table-column label="审批流ID" align="center" prop="approvalProcessId" />
      <el-table-column label="机制状态" align="center" prop="mechanismStatus" />
      <el-table-column label="审批结果" align="center" prop="approvalResult" />
      <el-table-column label="备注" align="center" prop="remark" />
      <el-table-column label="审批创建时间" align="center" prop="approvalCreationTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.approvalCreationTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="预留字段1" align="center" prop="def1" />
      <el-table-column label="预留字段2" align="center" prop="def2" />
      <el-table-column label="预留字段3" align="center" prop="def3" />
      <el-table-column label="预留字段4" align="center" prop="def4" />
      <el-table-column label="预留字段5" align="center" prop="def5" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:main:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:main:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改【请填写功能名称】对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="主键ID" prop="id">
          <el-input v-model="form.id" placeholder="请输入主键ID" />
        </el-form-item>
        <el-form-item label="填报人ID" prop="userId">
          <el-input v-model="form.userId" placeholder="请输入填报人ID" />
        </el-form-item>
        <el-form-item label="电话号码" prop="userPhone">
          <el-input v-model="form.userPhone" placeholder="请输入电话号码" />
        </el-form-item>
        <el-form-item label="填报人姓名" prop="userName">
          <el-input v-model="form.userName" placeholder="请输入填报人姓名" />
        </el-form-item>
        <el-form-item label="平台字典key" prop="platformKey">
          <el-input v-model="form.platformKey" placeholder="请输入平台字典key" />
        </el-form-item>
        <el-form-item label="平台name" prop="platformName">
          <el-input v-model="form.platformName" placeholder="请输入平台name" />
        </el-form-item>
        <el-form-item label="大促等级字典key" prop="promotionLevelKey">
          <el-input v-model="form.promotionLevelKey" placeholder="请输入大促等级字典key" />
        </el-form-item>
        <el-form-item label="大促等级字典type" prop="promotionLevelValue">
          <el-input v-model="form.promotionLevelValue" placeholder="请输入大促等级字典type" />
        </el-form-item>
        <el-form-item label="大促等级name" prop="promotionLevelName">
          <el-input v-model="form.promotionLevelName" placeholder="请输入大促等级name" />
        </el-form-item>
        <el-form-item label="达人名称" prop="expertName">
          <el-input v-model="form.expertName" placeholder="请输入达人名称" />
        </el-form-item>
        <el-form-item label="达人等级字典key" prop="expertLevelKey">
          <el-input v-model="form.expertLevelKey" placeholder="请输入达人等级字典key" />
        </el-form-item>
        <el-form-item label="达人等级name" prop="expertLevelName">
          <el-input v-model="form.expertLevelName" placeholder="请输入达人等级name" />
        </el-form-item>
        <el-form-item label="合作频次字典key" prop="cooperationFrequencyKey">
          <el-input v-model="form.cooperationFrequencyKey" placeholder="请输入合作频次字典key" />
        </el-form-item>
        <el-form-item label="合作频次name" prop="cooperationFrequencyName">
          <el-input v-model="form.cooperationFrequencyName" placeholder="请输入合作频次name" />
        </el-form-item>
        <el-form-item label="优惠方式字典key" prop="discountMethodsKey">
          <el-input v-model="form.discountMethodsKey" placeholder="请输入优惠方式字典key" />
        </el-form-item>
        <el-form-item label="优惠方式name" prop="discountMethodsName">
          <el-input v-model="form.discountMethodsName" placeholder="请输入优惠方式name" />
        </el-form-item>
        <el-form-item label="品牌字典key" prop="brandDictionaryKey">
          <el-input v-model="form.brandDictionaryKey" placeholder="请输入品牌字典key" />
        </el-form-item>
        <el-form-item label="品牌name" prop="brandDictionaryName">
          <el-input v-model="form.brandDictionaryName" placeholder="请输入品牌name" />
        </el-form-item>
        <el-form-item label="坑位费" prop="pitFee">
          <el-input v-model="form.pitFee" placeholder="请输入坑位费" />
        </el-form-item>
        <el-form-item label="直播时间" prop="liveTime">
          <el-date-picker clearable
            v-model="form.liveTime"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="请选择直播时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="佣金比例(%)" prop="commissionRate">
          <el-input v-model="form.commissionRate" placeholder="请输入佣金比例(%)" />
        </el-form-item>
        <el-form-item label="直播间名称" prop="liveRoomName">
          <el-input v-model="form.liveRoomName" placeholder="请输入直播间名称" />
        </el-form-item>
        <el-form-item label="坑产预估" prop="pitProductionEstimation">
          <el-input v-model="form.pitProductionEstimation" placeholder="请输入坑产预估" />
        </el-form-item>
        <el-form-item label="Roi" prop="roi">
          <el-input v-model="form.roi" placeholder="请输入Roi" />
        </el-form-item>
        <el-form-item label="审批流ID" prop="approvalProcessId">
          <el-input v-model="form.approvalProcessId" placeholder="请输入审批流ID" />
        </el-form-item>
        <el-form-item label="审批结果" prop="approvalResult">
          <el-input v-model="form.approvalResult" placeholder="请输入审批结果" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="审批创建时间" prop="approvalCreationTime">
          <el-date-picker clearable
            v-model="form.approvalCreationTime"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="请选择审批创建时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="删除标识" prop="delFlag">
          <el-input v-model="form.delFlag" placeholder="请输入删除标识" />
        </el-form-item>
        <el-form-item label="预留字段1" prop="def1">
          <el-input v-model="form.def1" placeholder="请输入预留字段1" />
        </el-form-item>
        <el-form-item label="预留字段2" prop="def2">
          <el-input v-model="form.def2" placeholder="请输入预留字段2" />
        </el-form-item>
        <el-form-item label="预留字段3" prop="def3">
          <el-input v-model="form.def3" placeholder="请输入预留字段3" />
        </el-form-item>
        <el-form-item label="预留字段4" prop="def4">
          <el-input v-model="form.def4" placeholder="请输入预留字段4" />
        </el-form-item>
        <el-form-item label="预留字段5" prop="def5">
          <el-input v-model="form.def5" placeholder="请输入预留字段5" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listMain, getMain, delMain, addMain, updateMain } from "@/api/pricemechanismfillingmain/pricemechanismfillingmain.js";

export default {
  name: "Main",
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 【请填写功能名称】表格数据
      mainList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        userId: null,
        userPhone: null,
        userName: null,
        platformKey: null,
        platformType: null,
        platformName: null,
        promotionLevelKey: null,
        promotionLevelValue: null,
        promotionLevelName: null,
        expertName: null,
        expertLevelKey: null,
        expertLevelType: null,
        expertLevelName: null,
        cooperationFrequencyKey: null,
        cooperationFrequencyType: null,
        cooperationFrequencyName: null,
        discountMethodsKey: null,
        discountMethodsType: null,
        discountMethodsName: null,
        brandDictionaryKey: null,
        brandDictionaryType: null,
        brandDictionaryName: null,
        pitFee: null,
        liveTime: null,
        commissionRate: null,
        liveRoomName: null,
        pitProductionEstimation: null,
        roi: null,
        mechanismType: null,
        approvalProcessId: null,
        mechanismStatus: null,
        approvalResult: null,
        approvalCreationTime: null,
        def1: null,
        def2: null,
        def3: null,
        def4: null,
        def5: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        id: [
          { required: true, message: "主键ID不能为空", trigger: "blur" }
        ],
        createTime: [
          { required: true, message: "创建时间不能为空", trigger: "blur" }
        ],
        userId: [
          { required: true, message: "填报人ID不能为空", trigger: "blur" }
        ],
        userPhone: [
          { required: true, message: "电话号码不能为空", trigger: "blur" }
        ],
        userName: [
          { required: true, message: "填报人姓名不能为空", trigger: "blur" }
        ],
        platformKey: [
          { required: true, message: "平台字典key不能为空", trigger: "blur" }
        ],
        platformType: [
          { required: true, message: "平台字典type不能为空", trigger: "change" }
        ],
        platformName: [
          { required: true, message: "平台name不能为空", trigger: "blur" }
        ],
        promotionLevelKey: [
          { required: true, message: "大促等级字典key不能为空", trigger: "blur" }
        ],
        promotionLevelValue: [
          { required: true, message: "大促等级字典type不能为空", trigger: "blur" }
        ],
        promotionLevelName: [
          { required: true, message: "大促等级name不能为空", trigger: "blur" }
        ],
        expertName: [
          { required: true, message: "达人名称不能为空", trigger: "blur" }
        ],
        expertLevelKey: [
          { required: true, message: "达人等级字典key不能为空", trigger: "blur" }
        ],
        expertLevelType: [
          { required: true, message: "达人等级字典type不能为空", trigger: "change" }
        ],
        expertLevelName: [
          { required: true, message: "达人等级name不能为空", trigger: "blur" }
        ],
        cooperationFrequencyKey: [
          { required: true, message: "合作频次字典key不能为空", trigger: "blur" }
        ],
        cooperationFrequencyType: [
          { required: true, message: "合作频次字典type不能为空", trigger: "change" }
        ],
        cooperationFrequencyName: [
          { required: true, message: "合作频次name不能为空", trigger: "blur" }
        ],
        discountMethodsKey: [
          { required: true, message: "优惠方式字典key不能为空", trigger: "blur" }
        ],
        discountMethodsType: [
          { required: true, message: "优惠方式字典type不能为空", trigger: "change" }
        ],
        discountMethodsName: [
          { required: true, message: "优惠方式name不能为空", trigger: "blur" }
        ],
        brandDictionaryKey: [
          { required: true, message: "品牌字典key不能为空", trigger: "blur" }
        ],
        brandDictionaryType: [
          { required: true, message: "品牌字典type不能为空", trigger: "change" }
        ],
        brandDictionaryName: [
          { required: true, message: "品牌name不能为空", trigger: "blur" }
        ],
        pitFee: [
          { required: true, message: "坑位费不能为空", trigger: "blur" }
        ],
        commissionRate: [
          { required: true, message: "佣金比例(%)不能为空", trigger: "blur" }
        ],
        liveRoomName: [
          { required: true, message: "直播间名称不能为空", trigger: "blur" }
        ],
        pitProductionEstimation: [
          { required: true, message: "坑产预估不能为空", trigger: "blur" }
        ],
        roi: [
          { required: true, message: "Roi不能为空", trigger: "blur" }
        ],
        mechanismType: [
          { required: true, message: "机制类型(0：达播；1：自营)不能为空", trigger: "change" }
        ],
        approvalProcessId: [
          { required: true, message: "审批流ID不能为空", trigger: "blur" }
        ],
        mechanismStatus: [
          { required: true, message: "机制状态不能为空", trigger: "change" }
        ],
        approvalResult: [
          { required: true, message: "审批结果不能为空", trigger: "blur" }
        ],
        remark: [
          { required: true, message: "备注不能为空", trigger: "blur" }
        ],
        approvalCreationTime: [
          { required: true, message: "审批创建时间不能为空", trigger: "blur" }
        ],
        createBy: [
          { required: true, message: "创建人不能为空", trigger: "blur" }
        ],
        updateBy: [
          { required: true, message: "更新人不能为空", trigger: "blur" }
        ],
        updateTime: [
          { required: true, message: "更新时间不能为空", trigger: "blur" }
        ],
        delFlag: [
          { required: true, message: "删除标识不能为空", trigger: "blur" }
        ],
        def1: [
          { required: true, message: "预留字段1不能为空", trigger: "blur" }
        ],
        def2: [
          { required: true, message: "预留字段2不能为空", trigger: "blur" }
        ],
        def3: [
          { required: true, message: "预留字段3不能为空", trigger: "blur" }
        ],
        def4: [
          { required: true, message: "预留字段4不能为空", trigger: "blur" }
        ],
        def5: [
          { required: true, message: "预留字段5不能为空", trigger: "blur" }
        ]
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询【请填写功能名称】列表 */
    getList() {
      this.loading = true;
      listMain(this.queryParams).then(response => {
        this.mainList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        createTime: null,
        userId: null,
        userPhone: null,
        userName: null,
        platformKey: null,
        platformType: null,
        platformName: null,
        promotionLevelKey: null,
        promotionLevelValue: null,
        promotionLevelName: null,
        expertName: null,
        expertLevelKey: null,
        expertLevelType: null,
        expertLevelName: null,
        cooperationFrequencyKey: null,
        cooperationFrequencyType: null,
        cooperationFrequencyName: null,
        discountMethodsKey: null,
        discountMethodsType: null,
        discountMethodsName: null,
        brandDictionaryKey: null,
        brandDictionaryType: null,
        brandDictionaryName: null,
        pitFee: null,
        liveTime: null,
        commissionRate: null,
        liveRoomName: null,
        pitProductionEstimation: null,
        roi: null,
        mechanismType: null,
        approvalProcessId: null,
        mechanismStatus: null,
        approvalResult: null,
        remark: null,
        approvalCreationTime: null,
        createBy: null,
        updateBy: null,
        updateTime: null,
        delFlag: null,
        def1: null,
        def2: null,
        def3: null,
        def4: null,
        def5: null
      };
      this.resetForm("form");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加【请填写功能名称】";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getMain(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改【请填写功能名称】";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateMain(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addMain(this.form).then(response => {
              this.$modal.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$modal.confirm('是否确认删除【请填写功能名称】编号为"' + ids + '"的数据项？').then(function() {
        return delMain(ids);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => {});
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('system/main/export', {
        ...this.queryParams
      }, `main_${new Date().getTime()}.xlsx`)
    }
  }
};
</script>
