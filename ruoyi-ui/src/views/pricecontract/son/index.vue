<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="合同主表-主键ID" prop="contractApplicationMainId">
        <el-input
          v-model="queryParams.contractApplicationMainId"
          placeholder="请输入合同主表-主键ID"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="业务场景" prop="businessScenario">
        <el-input
          v-model="queryParams.businessScenario"
          placeholder="请输入业务场景"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="客户编码" prop="customerCode">
        <el-input
          v-model="queryParams.customerCode"
          placeholder="请输入客户编码"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="客户名称" prop="customerName">
        <el-input
          v-model="queryParams.customerName"
          placeholder="请输入客户名称"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="终端销售渠道" prop="terminalSalesChannel">
        <el-input
          v-model="queryParams.terminalSalesChannel"
          placeholder="请输入终端销售渠道"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="原供货价" prop="originalSupplyPrice">
        <el-input
          v-model="queryParams.originalSupplyPrice"
          placeholder="请输入原供货价"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="原供货折扣" prop="originalSupplyDiscount">
        <el-input
          v-model="queryParams.originalSupplyDiscount"
          placeholder="请输入原供货折扣"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="申请单位供货价" prop="appliedSupplyPrice">
        <el-input
          v-model="queryParams.appliedSupplyPrice"
          placeholder="请输入申请单位供货价"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="申请供货折扣" prop="appliedSupplyDiscount">
        <el-input
          v-model="queryParams.appliedSupplyDiscount"
          placeholder="请输入申请供货折扣"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="配赠比例" prop="incentiveRatio">
        <el-input
          v-model="queryParams.incentiveRatio"
          placeholder="请输入配赠比例"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="返利方式" prop="rebateMethod">
        <el-input
          v-model="queryParams.rebateMethod"
          placeholder="请输入返利方式"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="返货比例" prop="rebateGoodsRatio">
        <el-input
          v-model="queryParams.rebateGoodsRatio"
          placeholder="请输入返货比例"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="返现金额" prop="rebateCashAmount">
        <el-input
          v-model="queryParams.rebateCashAmount"
          placeholder="请输入返现金额"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="供货底价" prop="supplyFloorPrice">
        <el-input
          v-model="queryParams.supplyFloorPrice"
          placeholder="请输入供货底价"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="供货底价折扣率" prop="supplyFloorDiscountRate">
        <el-input
          v-model="queryParams.supplyFloorDiscountRate"
          placeholder="请输入供货底价折扣率"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="经销商毛保比例" prop="distributorGrossMarginGuarantee">
        <el-input
          v-model="queryParams.distributorGrossMarginGuarantee"
          placeholder="请输入经销商毛保比例"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="渠道商毛保比例" prop="channelPartnerGrossMarginGuarantee">
        <el-input
          v-model="queryParams.channelPartnerGrossMarginGuarantee"
          placeholder="请输入渠道商毛保比例"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="满足毛保要求的最低价格" prop="minPriceForGmg">
        <el-input
          v-model="queryParams.minPriceForGmg"
          placeholder="请输入满足毛保要求的最低价格"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="申请终端销售价-日常" prop="appliedDailyRetailPrice">
        <el-input
          v-model="queryParams.appliedDailyRetailPrice"
          placeholder="请输入申请终端销售价-日常"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="申请终端销售机制-日常" prop="appliedDailyMechanism">
        <el-input
          v-model="queryParams.appliedDailyMechanism"
          placeholder="请输入申请终端销售机制-日常"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="申请终端销售价-大促" prop="appliedPromoRetailPrice">
        <el-input
          v-model="queryParams.appliedPromoRetailPrice"
          placeholder="请输入申请终端销售价-大促"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="申请终端销售机制-大促" prop="appliedPromoMechanism">
        <el-input
          v-model="queryParams.appliedPromoMechanism"
          placeholder="请输入申请终端销售机制-大促"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="执行开始时间" prop="effectiveStartTime">
        <el-date-picker clearable
          v-model="queryParams.effectiveStartTime"
          type="date"
          value-format="YYYY-MM-DD"
          placeholder="请选择执行开始时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="执行结束时间" prop="effectiveEndTime">
        <el-date-picker clearable
          v-model="queryParams.effectiveEndTime"
          type="date"
          value-format="YYYY-MM-DD"
          placeholder="请选择执行结束时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="A价评估结果" prop="priceAEvaluation">
        <el-input
          v-model="queryParams.priceAEvaluation"
          placeholder="请输入A价评估结果"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="二手价评估结果" prop="secondHandPriceEvaluation">
        <el-input
          v-model="queryParams.secondHandPriceEvaluation"
          placeholder="请输入二手价评估结果"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="毛利率" prop="grossMargin">
        <el-input
          v-model="queryParams.grossMargin"
          placeholder="请输入毛利率"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="毛利率评估结果" prop="grossMarginEvaluation">
        <el-input
          v-model="queryParams.grossMarginEvaluation"
          placeholder="请输入毛利率评估结果"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段1" prop="def1">
        <el-input
          v-model="queryParams.def1"
          placeholder="请输入预留字段1"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段2" prop="def2">
        <el-input
          v-model="queryParams.def2"
          placeholder="请输入预留字段2"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段3" prop="def3">
        <el-input
          v-model="queryParams.def3"
          placeholder="请输入预留字段3"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段4" prop="def4">
        <el-input
          v-model="queryParams.def4"
          placeholder="请输入预留字段4"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段5" prop="def5">
        <el-input
          v-model="queryParams.def5"
          placeholder="请输入预留字段5"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段6" prop="def6">
        <el-input
          v-model="queryParams.def6"
          placeholder="请输入预留字段6"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段7" prop="def7">
        <el-input
          v-model="queryParams.def7"
          placeholder="请输入预留字段7"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段8" prop="def8">
        <el-input
          v-model="queryParams.def8"
          placeholder="请输入预留字段8"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段9" prop="def9">
        <el-input
          v-model="queryParams.def9"
          placeholder="请输入预留字段9"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预留字段10" prop="def10">
        <el-input
          v-model="queryParams.def10"
          placeholder="请输入预留字段10"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="Plus"
          @click="handleAdd"
          v-hasPermi="['pricecontract:son:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="Edit"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['pricecontract:son:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="Delete"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['pricecontract:son:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Download"
          @click="handleExport"
          v-hasPermi="['pricecontract:son:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="sonList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="合同主表-主键ID" align="center" prop="contractApplicationMainId" />
      <el-table-column label="业务场景" align="center" prop="businessScenario" />
      <el-table-column label="客户编码" align="center" prop="customerCode" />
      <el-table-column label="客户名称" align="center" prop="customerName" />
      <el-table-column label="终端销售渠道" align="center" prop="terminalSalesChannel" />
      <el-table-column label="原供货价" align="center" prop="originalSupplyPrice" />
      <el-table-column label="原供货折扣" align="center" prop="originalSupplyDiscount" />
      <el-table-column label="申请单位供货价" align="center" prop="appliedSupplyPrice" />
      <el-table-column label="申请供货折扣" align="center" prop="appliedSupplyDiscount" />
      <el-table-column label="配赠类型" align="center" prop="incentiveType" />
      <el-table-column label="配赠比例" align="center" prop="incentiveRatio" />
      <el-table-column label="返利方式" align="center" prop="rebateMethod" />
      <el-table-column label="返货比例" align="center" prop="rebateGoodsRatio" />
      <el-table-column label="返现金额" align="center" prop="rebateCashAmount" />
      <el-table-column label="申请终端销售政策" align="center" prop="appliedTerminalPolicy" />
      <el-table-column label="供货底价" align="center" prop="supplyFloorPrice" />
      <el-table-column label="供货底价折扣率" align="center" prop="supplyFloorDiscountRate" />
      <el-table-column label="经销商毛保比例" align="center" prop="distributorGrossMarginGuarantee" />
      <el-table-column label="渠道商毛保比例" align="center" prop="channelPartnerGrossMarginGuarantee" />
      <el-table-column label="满足毛保要求的最低价格" align="center" prop="minPriceForGmg" />
      <el-table-column label="申请终端销售价-日常" align="center" prop="appliedDailyRetailPrice" />
      <el-table-column label="申请终端销售机制-日常" align="center" prop="appliedDailyMechanism" />
      <el-table-column label="申请终端销售价-大促" align="center" prop="appliedPromoRetailPrice" />
      <el-table-column label="申请终端销售机制-大促" align="center" prop="appliedPromoMechanism" />
      <el-table-column label="执行开始时间" align="center" prop="effectiveStartTime" width="180">
        <template #default="scope">
          <span>{{ parseTime(scope.row.effectiveStartTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="执行结束时间" align="center" prop="effectiveEndTime" width="180">
        <template #default="scope">
          <span>{{ parseTime(scope.row.effectiveEndTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remarks" />
      <el-table-column label="A价评估结果" align="center" prop="priceAEvaluation" />
      <el-table-column label="二手价评估结果" align="center" prop="secondHandPriceEvaluation" />
      <el-table-column label="毛利率" align="center" prop="grossMargin" />
      <el-table-column label="毛利率评估结果" align="center" prop="grossMarginEvaluation" />
      <el-table-column label="预留字段1" align="center" prop="def1" />
      <el-table-column label="预留字段2" align="center" prop="def2" />
      <el-table-column label="预留字段3" align="center" prop="def3" />
      <el-table-column label="预留字段4" align="center" prop="def4" />
      <el-table-column label="预留字段5" align="center" prop="def5" />
      <el-table-column label="预留字段6" align="center" prop="def6" />
      <el-table-column label="预留字段7" align="center" prop="def7" />
      <el-table-column label="预留字段8" align="center" prop="def8" />
      <el-table-column label="预留字段9" align="center" prop="def9" />
      <el-table-column label="预留字段10" align="center" prop="def10" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['pricecontract:son:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['pricecontract:son:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <pagination
      v-show="total>0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改合同价格申请子对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="sonRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="合同价格子表-主键ID" prop="id">
          <el-input v-model="form.id" placeholder="请输入合同价格子表-主键ID" />
        </el-form-item>
        <el-form-item label="合同主表-主键ID" prop="contractApplicationMainId">
          <el-input v-model="form.contractApplicationMainId" placeholder="请输入合同主表-主键ID" />
        </el-form-item>
        <el-form-item label="业务场景" prop="businessScenario">
          <el-input v-model="form.businessScenario" placeholder="请输入业务场景" />
        </el-form-item>
        <el-form-item label="客户编码" prop="customerCode">
          <el-input v-model="form.customerCode" placeholder="请输入客户编码" />
        </el-form-item>
        <el-form-item label="客户名称" prop="customerName">
          <el-input v-model="form.customerName" placeholder="请输入客户名称" />
        </el-form-item>
        <el-form-item label="终端销售渠道" prop="terminalSalesChannel">
          <el-input v-model="form.terminalSalesChannel" placeholder="请输入终端销售渠道" />
        </el-form-item>
        <el-form-item label="原供货价" prop="originalSupplyPrice">
          <el-input v-model="form.originalSupplyPrice" placeholder="请输入原供货价" />
        </el-form-item>
        <el-form-item label="原供货折扣" prop="originalSupplyDiscount">
          <el-input v-model="form.originalSupplyDiscount" placeholder="请输入原供货折扣" />
        </el-form-item>
        <el-form-item label="申请单位供货价" prop="appliedSupplyPrice">
          <el-input v-model="form.appliedSupplyPrice" placeholder="请输入申请单位供货价" />
        </el-form-item>
        <el-form-item label="申请供货折扣" prop="appliedSupplyDiscount">
          <el-input v-model="form.appliedSupplyDiscount" placeholder="请输入申请供货折扣" />
        </el-form-item>
        <el-form-item label="配赠比例" prop="incentiveRatio">
          <el-input v-model="form.incentiveRatio" placeholder="请输入配赠比例" />
        </el-form-item>
        <el-form-item label="返利方式" prop="rebateMethod">
          <el-input v-model="form.rebateMethod" placeholder="请输入返利方式" />
        </el-form-item>
        <el-form-item label="返货比例" prop="rebateGoodsRatio">
          <el-input v-model="form.rebateGoodsRatio" placeholder="请输入返货比例" />
        </el-form-item>
        <el-form-item label="返现金额" prop="rebateCashAmount">
          <el-input v-model="form.rebateCashAmount" placeholder="请输入返现金额" />
        </el-form-item>
        <el-form-item label="申请终端销售政策" prop="appliedTerminalPolicy">
          <el-input v-model="form.appliedTerminalPolicy" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="供货底价" prop="supplyFloorPrice">
          <el-input v-model="form.supplyFloorPrice" placeholder="请输入供货底价" />
        </el-form-item>
        <el-form-item label="供货底价折扣率" prop="supplyFloorDiscountRate">
          <el-input v-model="form.supplyFloorDiscountRate" placeholder="请输入供货底价折扣率" />
        </el-form-item>
        <el-form-item label="经销商毛保比例" prop="distributorGrossMarginGuarantee">
          <el-input v-model="form.distributorGrossMarginGuarantee" placeholder="请输入经销商毛保比例" />
        </el-form-item>
        <el-form-item label="渠道商毛保比例" prop="channelPartnerGrossMarginGuarantee">
          <el-input v-model="form.channelPartnerGrossMarginGuarantee" placeholder="请输入渠道商毛保比例" />
        </el-form-item>
        <el-form-item label="满足毛保要求的最低价格" prop="minPriceForGmg">
          <el-input v-model="form.minPriceForGmg" placeholder="请输入满足毛保要求的最低价格" />
        </el-form-item>
        <el-form-item label="申请终端销售价-日常" prop="appliedDailyRetailPrice">
          <el-input v-model="form.appliedDailyRetailPrice" placeholder="请输入申请终端销售价-日常" />
        </el-form-item>
        <el-form-item label="申请终端销售机制-日常" prop="appliedDailyMechanism">
          <el-input v-model="form.appliedDailyMechanism" placeholder="请输入申请终端销售机制-日常" />
        </el-form-item>
        <el-form-item label="申请终端销售价-大促" prop="appliedPromoRetailPrice">
          <el-input v-model="form.appliedPromoRetailPrice" placeholder="请输入申请终端销售价-大促" />
        </el-form-item>
        <el-form-item label="申请终端销售机制-大促" prop="appliedPromoMechanism">
          <el-input v-model="form.appliedPromoMechanism" placeholder="请输入申请终端销售机制-大促" />
        </el-form-item>
        <el-form-item label="执行开始时间" prop="effectiveStartTime">
          <el-date-picker clearable
            v-model="form.effectiveStartTime"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择执行开始时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="执行结束时间" prop="effectiveEndTime">
          <el-date-picker clearable
            v-model="form.effectiveEndTime"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择执行结束时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="备注" prop="remarks">
          <el-input v-model="form.remarks" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="A价评估结果" prop="priceAEvaluation">
          <el-input v-model="form.priceAEvaluation" placeholder="请输入A价评估结果" />
        </el-form-item>
        <el-form-item label="二手价评估结果" prop="secondHandPriceEvaluation">
          <el-input v-model="form.secondHandPriceEvaluation" placeholder="请输入二手价评估结果" />
        </el-form-item>
        <el-form-item label="毛利率" prop="grossMargin">
          <el-input v-model="form.grossMargin" placeholder="请输入毛利率" />
        </el-form-item>
        <el-form-item label="毛利率评估结果" prop="grossMarginEvaluation">
          <el-input v-model="form.grossMarginEvaluation" placeholder="请输入毛利率评估结果" />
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
        <el-form-item label="预留字段6" prop="def6">
          <el-input v-model="form.def6" placeholder="请输入预留字段6" />
        </el-form-item>
        <el-form-item label="预留字段7" prop="def7">
          <el-input v-model="form.def7" placeholder="请输入预留字段7" />
        </el-form-item>
        <el-form-item label="预留字段8" prop="def8">
          <el-input v-model="form.def8" placeholder="请输入预留字段8" />
        </el-form-item>
        <el-form-item label="预留字段9" prop="def9">
          <el-input v-model="form.def9" placeholder="请输入预留字段9" />
        </el-form-item>
        <el-form-item label="预留字段10" prop="def10">
          <el-input v-model="form.def10" placeholder="请输入预留字段10" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Son">
import { listSon, getSon, delSon, addSon, updateSon } from "@/api/pricecontract/son";

const { proxy } = getCurrentInstance();

const sonList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    contractApplicationMainId: null,
    businessScenario: null,
    customerCode: null,
    customerName: null,
    terminalSalesChannel: null,
    originalSupplyPrice: null,
    originalSupplyDiscount: null,
    appliedSupplyPrice: null,
    appliedSupplyDiscount: null,
    incentiveType: null,
    incentiveRatio: null,
    rebateMethod: null,
    rebateGoodsRatio: null,
    rebateCashAmount: null,
    appliedTerminalPolicy: null,
    supplyFloorPrice: null,
    supplyFloorDiscountRate: null,
    distributorGrossMarginGuarantee: null,
    channelPartnerGrossMarginGuarantee: null,
    minPriceForGmg: null,
    appliedDailyRetailPrice: null,
    appliedDailyMechanism: null,
    appliedPromoRetailPrice: null,
    appliedPromoMechanism: null,
    effectiveStartTime: null,
    effectiveEndTime: null,
    remarks: null,
    priceAEvaluation: null,
    secondHandPriceEvaluation: null,
    grossMargin: null,
    grossMarginEvaluation: null,
    def1: null,
    def2: null,
    def3: null,
    def4: null,
    def5: null,
    def6: null,
    def7: null,
    def8: null,
    def9: null,
    def10: null
  },
  rules: {
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询合同价格申请子列表 */
function getList() {
  loading.value = true;
  listSon(queryParams.value).then(response => {
    sonList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

// 取消按钮
function cancel() {
  open.value = false;
  reset();
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    contractApplicationMainId: null,
    businessScenario: null,
    customerCode: null,
    customerName: null,
    terminalSalesChannel: null,
    originalSupplyPrice: null,
    originalSupplyDiscount: null,
    appliedSupplyPrice: null,
    appliedSupplyDiscount: null,
    incentiveType: null,
    incentiveRatio: null,
    rebateMethod: null,
    rebateGoodsRatio: null,
    rebateCashAmount: null,
    appliedTerminalPolicy: null,
    supplyFloorPrice: null,
    supplyFloorDiscountRate: null,
    distributorGrossMarginGuarantee: null,
    channelPartnerGrossMarginGuarantee: null,
    minPriceForGmg: null,
    appliedDailyRetailPrice: null,
    appliedDailyMechanism: null,
    appliedPromoRetailPrice: null,
    appliedPromoMechanism: null,
    effectiveStartTime: null,
    effectiveEndTime: null,
    remarks: null,
    priceAEvaluation: null,
    secondHandPriceEvaluation: null,
    grossMargin: null,
    grossMarginEvaluation: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    delFlag: null,
    def1: null,
    def2: null,
    def3: null,
    def4: null,
    def5: null,
    def6: null,
    def7: null,
    def8: null,
    def9: null,
    def10: null
  };
  proxy.resetForm("sonRef");
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
function handleAdd() {
  reset();
  open.value = true;
  title.value = "添加合同价格申请子";
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  const _id = row.id || ids.value
  getSon(_id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改合同价格申请子";
  });
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["sonRef"].validate(valid => {
    if (valid) {
      if (form.value.id != null) {
        updateSon(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addSon(form.value).then(response => {
          proxy.$modal.msgSuccess("新增成功");
          open.value = false;
          getList();
        });
      }
    }
  });
}

/** 删除按钮操作 */
function handleDelete(row) {
  const _ids = row.id || ids.value;
  proxy.$modal.confirm('是否确认删除合同价格申请子编号为"' + _ids + '"的数据项？').then(function() {
    return delSon(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download('pricecontract/son/export', {
    ...queryParams.value
  }, `son_${new Date().getTime()}.xlsx`)
}

getList();
</script>
