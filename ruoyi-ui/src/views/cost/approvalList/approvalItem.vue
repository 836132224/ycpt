<template>

  <div style="padding-bottom: 20px">
    <ApprovalDetails v-model:approvalInfo="mainItemInfo" v-model:pageType="route.query.pageType"
      ref="approvalDetailsRef" @transmit="handleTransmit" @reLoad="getInfo">
      <template #approvalDetails>
        <div style="max-height: 80vh;overflow-y: auto;overflow-x: hidden;" v-loading="loading">
          <el-row :gutter="20">
            <template v-for="(col, index) in formColumns" :key="index">
              <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6">
                <el-form-item :label="col.label" :prop="col.prop" class="detail-form-item">
                  <div class="form-content">
                    {{ col.formatter(mainItemInfo[col.prop]) }}
                  </div>
                </el-form-item>
              </el-col>
            </template>
          </el-row>
          <el-card
            v-if="mainItemInfo.approvalStatus == 2 && mainItemInfo.costEstimationApprovalDetailsList.length > 0 && mainItemInfo.costEstimationApprovalDetailsList[0].scene == 2 && mainItemInfo.costEstimationApprovalDetailsList[0].subject == 2">
            <p>1. 成本测算依据：以上基于产品部提供的零售价、参考售价及公司对该产品的目标毛利率综合测算得出，主要作为开发阶段的成本参考。</p>
            <p>2. 成本调整机制：如果在开发过程中，因产品包装设计等实际需求，预计成本可能超出指引范围，请及时与我或对应PM沟通，我们将协同评估调整。</p>
            <p>3. 成本优化原则：在确保包装视觉等满足产品定位的前提下，我们建议尽量优化成本，寻求最佳性价比方案。</p>
          </el-card>
          <div>
            <div v-for="(mainItem, index) in mainItemInfo.costEstimationApprovalDetailsList" :key="mainItem.id"
              class="box">
              <el-form :model="mainItem" ref="mainItemFormRef" label-width="135px">
                <el-row :gutter="20">
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" v-for="(col, index) in fileColumns" :key="index">
                    <el-form-item :label="col.label" :prop="col.prop">
                      <div class="form-content" v-if="col.prop == 'costEstimationProductFileList'">
                        <el-button link type="primary" @click="handleClick(mainItem)"
                          v-if="mainItem.costEstimationProductFileList?.length > 0">
                          查看
                        </el-button>
                        <span v-else>-</span>
                      </div>
                      <div v-else-if="col.prop == 'parentId'">
                        <el-button link type="primary" @click="handleClickparentId(mainItem)" v-if="mainItem.parentId">
                          查看
                        </el-button>
                        <span v-else>-</span>
                      </div>
                      <div class="form-content" v-else>
                        {{ col.formatter(mainItem[col.prop]) }}
                      </div>
                    </el-form-item>
                  </el-col>
                </el-row>
              <div style="display: flex;justify-content: flex-end;margin:20px 0;" v-hasPermi="['cost:pmeditbtn:mainItemInfo']" v-if="mainItemInfo.flag == 0">
                  <el-button type="primary" @click="handleClickmainItem(mainItem)" >编辑</el-button>
              </div>
      
                <!-- <div v-if="mainItem.scene != 2" v-hasPermi="['cost:newyumi:mainItemInfo']"> -->
                <el-row :gutter="20" v-hasPermi="['cost:newyumi:mainItemInfo']" v-if="mainItem.scene != 2">
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="预估成本" prop="def5">
                      <div class="form-content">
                        <el-input type="number" v-model.trim="mainItem.def5" :min="1" style="width: 60%;"
                          :disabled="mainItemInfo.flag != 0" @input="handleInput(index, 'def5')">
                          <template #append>元</template>
                        </el-input>
                      </div>
                    </el-form-item>
                  </el-col>
                           <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="原料成本上限">
                      <div class="form-content">
                        <el-input v-model.trim="mainItem.materialCostUp" style="width: 60%;" disabled>
                          <template #append>元</template>
                        </el-input>
                      </div>
                    </el-form-item>
                  </el-col>
                          <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="包材成本上限">
                      <div class="form-content">
                        <el-input v-model.trim="mainItem.packagingCostUp" style="width: 60%;" disabled>
                          <template #append>元</template>
                        </el-input>
                      </div>
                    </el-form-item>
                  </el-col>
                                <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="工费成本上限">
                      <el-input v-model.trim="mainItem.laborCostUp" style="width: 60%;" disabled>
                        <template #append>元</template>
                      </el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="原料成本占比" prop="materialCostUpRatio">
                      <div class="form-content">
                        <el-input v-model.trim="mainItem.materialCostUpRatio" style="width: 60%;"
                          :disabled="mainItemInfo.flag != 0" @input="handleInput(index, 'materialCostUpRatio')" :min="0"
                          :max="100">
                          <template #append>%</template>
                        </el-input>
                      </div>
                    </el-form-item>
                  </el-col>
         
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="包材成本占比" prop="packagingCostUpRatio">
                      <div class="form-content">
                        <el-input v-model.trim="mainItem.packagingCostUpRatio" style="width: 60%;"
                          :disabled="mainItemInfo.flag != 0" @input="handleInput(index, 'packagingCostUpRatio')"
                          :min="0" :max="100">
                          <template #append>%</template>
                        </el-input>
                      </div>
                    </el-form-item>
                  </el-col>
          
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="工费成本占比" prop="laborCostUpRatio">
                      <div class="form-content">
                        <el-input v-model.trim="mainItem.laborCostUpRatio" style="width: 60%;"
                          :disabled="mainItemInfo.flag != 0" @input="handleInput(index, 'laborCostUpRatio')" :min="0"
                          :max="100">
                          <template #append>%</template>
                        </el-input>
                      </div>
                    </el-form-item>
                  </el-col>
    
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="历史成本参考">
                      <el-button type="primary" icon="Pointer" @click="handleTable(mainItem, index)"
                        :disabled="mainItemInfo.flag != 0">点击选择</el-button>
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-row :gutter="20" v-hasPermi="['cost:newmanagerment:mainItemInfo']" v-if="mainItem.scene == 2">
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="预估成本" prop="def5">
                      <div class="form-content">
                        <el-input type="number" v-model.trim="mainItem.def5" :min="1" style="width: 60%;"
                          :disabled="mainItemInfo.flag != 0">
                          <template #append>元</template>
                        </el-input>
                      </div>
                    </el-form-item>
                  </el-col>
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="原料成本上限">
                      <div class="form-content">
                        <el-input v-model.trim="mainItem.materialCostUp" style="width: 60%;"
                          :disabled="mainItemInfo.flag != 0" @input="handleInput(index, 'materialCostUp')">
                          <template #append>元</template>
                        </el-input>
                      </div>
                    </el-form-item>
                  </el-col>
                         <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="包材成本上限">
                      <div class="form-content">
                        <el-input v-model.trim="mainItem.packagingCostUp" style="width: 60%;"
                          :disabled="mainItemInfo.flag != 0" @input="handleInput(index, 'packagingCostUp')">
                          <template #append>元</template>
                        </el-input>
                      </div>
                    </el-form-item>
                  </el-col>
                              <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="工费成本上限">
                      <el-input v-model.trim="mainItem.laborCostUp" style="width: 60%;"
                        :disabled="mainItemInfo.flag != 0" @input="handleInput(index, 'laborCostUp')">
                        <template #append>元</template>
                      </el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="原料成本占比" prop="materialCostUpRatio">
                      <div class="form-content">
                        <el-input v-model.trim="mainItem.materialCostUpRatio" style="width: 60%;" disabled>
                          <template #append>%</template>
                        </el-input>
                      </div>
                    </el-form-item>
                  </el-col>
           
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="包材成本占比" prop="packagingCostUpRatio">
                      <div class="form-content">
                        <el-input v-model.trim="mainItem.packagingCostUpRatio" style="width: 60%;" disabled>
                          <template #append>%</template>
                        </el-input>
                      </div>
                    </el-form-item>
                  </el-col>
      
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="工费成本占比" prop="laborCostUpRatio">
                      <div class="form-content">
                        <el-input v-model.trim="mainItem.laborCostUpRatio" style="width: 60%;" disabled>
                          <template #append>%</template>
                        </el-input>
                      </div>
                    </el-form-item>
                  </el-col>
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="备注" prop="estimatedCostDevRemark">
                      <el-input v-model.trim="mainItem.estimatedCostDevRemark" style="width: 60%" type="textarea"
                        :disabled="mainItemInfo.flag != 0"  maxlength="1000" show-word-limit :autosize="{ minRows: 3 }"/>
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-row :gutter="20" v-hasPermi="['cost:viewCalcDate:mainItemInfo']" v-if="mainItem.scene == 2">
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="预估成本" prop="def5">
                      <div class="form-content">
                        {{ mainItem.def5 }}
                      </div>
                    </el-form-item>
                  </el-col>
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="原料成本上限">
                      <div class="form-content">
                        {{ mainItem.materialCostUp }}
                      </div>
                    </el-form-item>
                  </el-col>
                      <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="包材成本上限">
                      <div class="form-content">
                        {{ mainItem.packagingCostUp }}
                      </div>
                    </el-form-item>
                  </el-col>
                               <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="工费成本上限">
                      {{ mainItem.laborCostUp }}
                    </el-form-item>
                  </el-col>
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="原料成本占比" prop="materialCostUpRatio">
                      <div class="form-content">
                        {{ mainItem.materialCostUpRatio }} %
                      </div>
                    </el-form-item>
                  </el-col>
              
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="包材成本占比" prop="packagingCostUpRatio">
                      <div class="form-content">
                        {{ mainItem.packagingCostUpRatio }} %
                      </div>
                    </el-form-item>
                  </el-col>
     
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="工费成本占比" prop="laborCostUpRatio">
                      <div class="form-content">
                        {{ mainItem.laborCostUpRatio }} %
                      </div>
                    </el-form-item>
                  </el-col>
                  <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" style="margin-bottom: 10px;">
                    <el-form-item label="备注" prop="estimatedCostDevRemark">
                      {{ mainItem.estimatedCostDevRemark }}
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-table :data="mainItem.approvalArray" style="width: 100%;margin-top: 10px;"
                  v-if="mainItem.scene != 2 && mainItem.approvalArray && mainItem.approvalArray.length > 0">
                  <el-table-column prop="name" label="节点名称" />
                  <el-table-column prop="userName" label="审批人姓名" />
                  <el-table-column label="操作">
                    <template #default="scope">
                      <div v-if="scope.row.name == '确认配方'">
                        是否确认：
                        <el-button type="primary" link @click="handleConfirmFormula(mainItem, scope.row, index)"
                          v-if="mainItemInfo.flag == '0' && scope.row.userId.includes(userStore.id)"
                          v-hasPermi="['cost:formula:mainItemInfo']">
                          {{ scope.row.status == '0' ? '是' : scope.row.status == 1 ? '否' : '未确认' }}
                        </el-button>
                        <span v-else>
                          {{ scope.row.status == '0' ? '是' : scope.row.status == 1 ? '否' : '未确认' }}
                        </span>
                      </div>
                      <div type="primary" link v-if="scope.row.name == '工时上报'">
                        是否上报：
                        <el-button type="primary" link @click="handleProductionHours(mainItem, scope.row, index)"
                          v-if="mainItemInfo.flag == 0 && scope.row.userId.includes(userStore.id)"
                          v-hasPermi="['cost:productionhours:mainItemInfo']">
                          {{ scope.row.status == '0' ? '是' : scope.row.status == 1 ? '否' : '未上报' }}
                        </el-button>
                        <span v-else>
                          <span>
                            {{ scope.row.status == '0' ? '是' : scope.row.status == 1 ? '否' : '未上报' }}
                          </span>
                        </span>
                        <!-- <span style="margin-left: 10px;" v-if="scope.row.status == 1">原因：{{ scope.row.remark }}</span> -->
                      </div>
                      <div type="primary" link v-if="scope.row.name == '原材料报价'">
                        <div v-if="mainItemInfo.flag == 0">
                          <el-button type="primary" link @click="handleAutoMaterial(mainItem, scope.row, index)"
                            v-hasPermi="['cost:outsourcing:mainItemInfo']">
                            是否自供原料：{{ scope.row.status1 == '0' ? '是' : scope.row.status1 == 1 ? '否' : '未操作' }}
                          </el-button>
                          <div v-if="scope.row.status1 == '0'" style="margin-left: 10px;">
                            生产用量是否同步成本会计： {{ scope.row.status2 == '0' ? '是' : scope.row.status2 == 1 ? '否' : '未操作' }}
                          </div>
                        </div>
                        <div v-else>
                          <div>
                            是否自供原料： {{ scope.row.status1 == '0' ? '是' : scope.row.status1 == 1 ? '否' : '未操作' }}
                          </div>
                          <div v-if="scope.row.status1 == '0'" style="margin-left: 10px;">
                            生产用量是否同步成本会计： {{ scope.row.status2 == '0' ? '是' : scope.row.status2 == 1 ? '否' : '未操作' }}
                          </div>
                        </div>
                      </div>
                      <div v-if="scope.row.name.includes('加工费')">
                        <div v-if="mainItemInfo.flag == 0">
                          <el-button type="primary" link @click="handleQuotation(mainItem, scope.row, index)"
                            v-hasPermi="['cost:outsourcing:mainItemInfo']">
                            报价： {{ scope.row.status == '0' ? '是' : scope.row.status == 1 ? '否' : '未报价' }}
                          </el-button>
                          <div>
                            报价金额：{{ scope.row.price }}
                          </div>
                        </div>
                        <span v-else>
                          <div>
                            报价： {{ scope.row.status == '0' ? '是' : scope.row.status == 1 ? '否' : '未报价' }}
                          </div>
                          <div>
                            报价金额：{{ scope.row.price }}
                          </div>
                        </span>
                      </div>
                      <div type="primary" link v-if="scope.row.name == '内包材报价'">
                        <el-button type="primary" link @click="handleAddInPackageQuote(mainItem)"
                          style="margin-top: 10px;"
                          v-hasPermi="['cost:inpackquotation:mainItemInfo', 'cost:outsourcing:mainItemInfo']">新增内包材报价</el-button>
                        <el-button type="primary" link @click="handleViewInPackageQuote(mainItem)"
                          style="margin-top: 10px;"
                          v-hasPermi="['cost:inpackquotation:mainItemInfo', 'cost:outsourcing:mainItemInfo']">查看内包材报价</el-button>
                      </div>
                      <div type="primary" link v-if="scope.row.name == '外包材报价'">
                        <el-button type="primary" link @click="handleAddOutPackageQuote(mainItem, index)"
                          style="margin-top: 10px;"
                          v-hasPermi="['cost:outpackquotation:mainItemInfo', 'cost:outsourcing:mainItemInfo']">新增外包材报价</el-button>
                        <el-button type="primary" link @click="handleViewOutPackageQuote(mainItem, index)"
                          style="margin-top: 10px;"
                          v-hasPermi="['cost:outpackquotation:mainItemInfo', 'cost:outsourcing:mainItemInfo']">查看外包材报价</el-button>
                      </div>
                      <div type="primary" link v-if="scope.row.name == '结果测算'">
                        <el-button type="primary" link @click="handleEditResultPrice(mainItem, index, scope.row)"
                          v-if="mainItem.calculationResult && mainItem.calculationResult.id"
                          v-hasPermi="['cost:costresult:mainItemInfo']">
                          测算结果
                        </el-button>
                        <el-button type="primary" link @click="handleAddResultPrice(mainItem, index)" v-else
                          v-hasPermi="['cost:costresult:mainItemInfo']">
                          新增测算
                        </el-button>
                      </div>
                    </template>
                  </el-table-column>
                </el-table>
              </el-form>
            </div>
          </div>
        </div>
      </template>
    </ApprovalDetails>
    <el-dialog v-model="prevListVisible" title="包装结构图缩略图" :before-close="handleClose" append-to-body draggable
      destroy-on-close>
      <imgLists v-model:fileList="prevList" v-model:prevType="prevType"></imgLists>
    </el-dialog>
    <el-dialog v-model="tableVisible" title="历史成本参考" :before-close="handleCloseT" append-to-body draggable
      destroy-on-close width="80%">
      <el-table v-loading="loading" :data="grossmarginruleList" max-height="60vh" highlight-current-row
        @current-change="handleCurrentChange">
        <el-table-column v-for="(item, index) in tableProps" :key="index" :prop="item.props" :label="item.label"
          :width="item.width || 'auto'" show-overflow-tooltip align="center">
          <template #default="scope">
            {{ item.formatter(scope.row[item.props]) }}
          </template>
        </el-table-column>
      </el-table>
      <div style="text-align: right">
        <el-button type="primary" @click="handleConfirm">确认</el-button>
      </div>
    </el-dialog>
    <el-dialog v-model="openFormula" title="确认配方" :before-close="handleCloseT" append-to-body draggable destroy-on-close
      width="50%">
       <div>请确认BIP系统的产品BOM是否可用于成本计算</div>
      <el-form :model="formItem" ref="formItemRef" :rules="rules">
        <el-form-item label="是否确认" prop="recipeStatus">
          <el-radio-group v-model="formItem.recipeStatus" class="ml-4">
            <el-radio value="0" size="large">是</el-radio>
            <el-radio value="1" size="large">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="配方未确认原因" v-if="formItem.recipeStatus == 1" prop="recipeReason">
          <el-input v-model="formItem.recipeReason" :rows="2" type="textarea" placeholder="请输入原因"  maxlength="200" show-word-limit :autosize="{ minRows: 3 }"/>
        </el-form-item>
      </el-form>
      <div style="text-align: right">
        <el-button type="primary" @click="submitFormula">确认</el-button>
      </div>
    </el-dialog>
    <el-dialog v-model="openProductionHours" title="工时上报" :before-close="handleCloseT" append-to-body draggable
      destroy-on-close width="50%">
      <el-form :model="formItem" ref="formItemRef" :rules="rules">
        <el-form-item label="是否上报" prop="productionHoursStatus">
          <el-radio-group v-model="formItem.productionHoursStatus">
            <el-radio value="0" size="large">是</el-radio>
            <el-radio value="1" size="large">否</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div style="text-align: right">
        <el-button type="primary" @click="submitProductionHours">确认</el-button>
      </div>
    </el-dialog>
    <el-dialog v-model="openAutoMaterial" title="是否自供原料" :before-close="handleCloseT" append-to-body draggable
      destroy-on-close width="50%">
      <el-form :model="formItem" ref="formItemRef" :rules="rules">
        <el-form-item label="是否自供原料" prop="autoMaterialStatus">
          <el-radio-group v-model="formItem.autoMaterialStatus">
            <el-radio value="0" size="large">是</el-radio>
            <el-radio value="1" size="large">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="生产用量是否同步成本会计" prop="productionQuantity" v-if="formItem.autoMaterialStatus == '0'">
          <el-radio-group v-model="formItem.productionQuantity">
            <el-radio value="0">是</el-radio>
            <el-radio value="1">否</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div style="text-align: right">
        <el-button type="primary" @click="submitAutoMaterial">确认</el-button>
      </div>
    </el-dialog>
    <el-dialog v-model="openProductInfo" title="修改产品信息" :before-close="handleCloseT" append-to-body draggable
      destroy-on-close width="80%">
      <el-form :model="productItem" ref="productItemRef" :rules="productItemrules" label-width="145px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="测算场景" prop="scene">
              <el-select v-model.trim="productItem.scene" placeholder="请选择测算场景" clearable disabled>
                <el-option v-for="dict in scene" :key="dict.value" :label="dict.label" :value="dict.value"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="产品名称" prop="productName">
              <el-input v-model.trim="productItem.productName" placeholder="请输入产品名称" clearable disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="产品简称" prop="productShotName">
              <el-tooltip class="box-item" effect="customized" content="填写内部约定俗成或市场推广使用的产品简称（例如：胶原棒2.0，大水膜）,非必填"
                placement="top">
                <el-input v-model.trim="productItem.productShotName" placeholder="请输入产品简称" clearable />
              </el-tooltip>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="产品编码" prop="productCode">
              <el-input v-model.trim="productItem.productCode" placeholder="请输入产品的标准69码" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规格" prop="specs">
              <el-input v-model.trim="productItem.specs" placeholder="请输入规格" clearable disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="计量单位" prop="baseUnit">
              <el-select v-model.trim="productItem.baseUnit" placeholder="请选择计量单位" clearable disabled>
                <el-option v-for="dict in baseUnitList" :key="dict.value" :label="dict.label"
                  :value="dict.value"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="建议零售价" prop="msrp">
              <el-tooltip class="box-item" effect="customized" content="如有确定的官方零售价，请填写该价格；如无，则填写最接近的预估零售价。"
                placement="top">
                <el-input v-model.trim="productItem.msrp" type="number" placeholder="请输入建议零售价" clearable />
              </el-tooltip>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="零售价区间" prop="msrpRange">
              <el-tooltip class="box-item" effect="customized" content="仅在无法确定建议零售价时填写。格式范例：650-700元" placement="top">
                <el-input v-model.trim="productItem.msrpRange" placeholder="请输入建议零售价区间" clearable />
              </el-tooltip>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="产品等级" prop="productGrade">
              <el-tooltip class="box-item" effect="customized" content="根据内部评定标准，选择产品等级：S/A/B" placement="top">
                <el-input v-model.trim="productItem.productGrade" placeholder="请输入产品等级" clearable />
              </el-tooltip>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="主控渠道" prop="mainControlChannel">
              <el-tooltip class="box-item" effect="customized"
                content="填写该产品核心销售的渠道名称（例如：电商/CSKA/OTC/院线/问壹声/新零售/启原/巨悠/境外）" placement="top">
                <el-input v-model.trim="productItem.mainControlChannel" placeholder="请输入主控渠道" clearable />
              </el-tooltip>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="productItem.scene == '2'">
            <el-form-item label="预计C端销售折扣率" prop="def2">
              <el-input v-model.trim="productItem.def2" placeholder="请输入预计C端销售折扣率" clearable type="number" :min="0"
                :max="100"
                @input="productItem.def2 = productItem.def2 > 100 ? 100 : productItem.def2 < 0 ? 0 : productItem.def2">
                <template #append>
                  <span>%</span>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预计上市时间" prop="expectedTime">
              <el-date-picker clearable v-model="productItem.expectedTime" type="date" value-format="YYYY-MM-DD"
                placeholder="请选择最为可行的产品上市销售日期" style="width: 100%">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="生产企业" prop="subject">
              <el-select v-model.trim="productItem.subject" placeholder="请选择生产企业" clearable disabled>
                <el-option v-for="dict in subject" :key="dict.value" :label="dict.label"
                  :value="dict.value"></el-option>
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="产品备注" prop="remark">
              <el-input v-model.trim="productItem.remark" type="textarea" placeholder="请输入产品备注" clearable
                maxlength="280" show-word-limit :autosize="{ minRows: 3 }" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="历史测算链接" prop="parentId">
              <div style="display: flex;align-items: center;">
                <el-input v-model.trim="productItem.parentId" clearable style="margin-right: 10px;" disabled/>
                <el-tooltip class="box-item" effect="customized" content="请仔细选择同SKU测算链接，若选错，影响后续成本测算，存在测算流程被退回风险，须谨慎选择！"
                  placement="top">
                  <el-button type="primary" @click="openLink">历史测算链接</el-button>
                </el-tooltip>
              </div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="包装结构图" prop="costEstimationProductFileList">
          <div style="display: flex;flex-direction: column;">
            <el-upload :action="upload.url" accept=".doc,.docx,.xlsx,.xls,.jpg,.jpeg,.png,.pdf" :auto-upload="true"
              :on-progress="handleFileUploadProgress" :on-success="handleFileSuccess" ref="uploadRef"
              :on-error="handleFileError" :headers="upload.headers" :show-file-list="false">
              <el-button type="primary" :loading="upload.isUploading">请上传产品包装设计图</el-button>
              <template #tip>
                <div class="el-upload__tip text-red">
                  仅支持上传文件后缀为.doc,.docx,.xlsx,.xls,.jpg,.jpeg,.png,.pdf格式文件
                </div>
              </template>
            </el-upload>
            <div style="max-height: 15vh;overflow-y: scroll;width: 100%;">
              <imgLists v-model:fileList="productItem.costEstimationProductFileList"
                v-if="productItem.costEstimationProductFileList.length > 0">
              </imgLists>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <div style="text-align: right">
        <el-button type="primary" @click="submitProuduct">确认</el-button>
      </div>
    </el-dialog>
    <el-dialog v-model="openQuotation" title="加工费报价" :before-close="handleCloseT" append-to-body draggable
      destroy-on-close width="50%">
      <el-form :model="formItem" ref="formItemRef" :rules="rules">
        <el-form-item label="明细是否已下发成本会计" prop="detailedList">
          <el-radio-group v-model="formItem.detailedList">
            <el-radio value="0">是</el-radio>
            <el-radio value="1">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="加工费(含运费)总报价" prop="totalQuotation">
          <el-input v-model="formItem.totalQuotation" type="number" placeholder="请输入加工费(含运费)总报价" :min="0" />
        </el-form-item> 
      </el-form>
      <div style="text-align: right">
        <el-button type="primary" @click="submitQuotation">确认</el-button>
      </div>
    </el-dialog>
    <el-dialog title="历史测算链接" v-model="parentIdopen" width="90%" append-to-body draggable destroy-on-close
      @close="parentIdopen = false">
      <viewProduct ref="reportFormsRef" v-model:parentId="parentId" />
    </el-dialog>
    <packPriceListVue v-model:packPriceList="packPriceList" v-model:apiName="apiName" v-model:queryMaxApi="maxdef1"
      @addQuote="handleAddPackPrice" ref="packPriceListRef">
    </packPriceListVue>
    <addPrice v-model:resultpriceInfo="resultpriceInfo" @submit="submitForm" ref="addPriceListRef" />
    <el-dialog title="历史测算链接关联列表" v-model="openLinkdialog" width="90%" append-to-body draggable destroy-on-close>
      <reportFormsCompents ref="reportFormsRef" @current-change="handleCurrentLinkChange">
      </reportFormsCompents>
      <div style="margin-top: 10px;text-align: right;">
        <el-button type="primary" @click="confirmLinkBtn">确认</el-button>
        <el-button @click="openLinkdialog = false">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>
<script setup name="ApportionItem">
import { onUnmounted } from 'vue';
import useAppStore from '@/store/modules/app'
import useUserStore from '@/store/modules/user'
import ApprovalDetails from "@/components/ApprovalDetails/index.vue";
import viewProduct from "../componts/viewProduct.vue";
import packPriceListVue from "../componts/packPriceList.vue";
import reportFormsCompents from "../componts/reportForm.vue";
import { checkRole } from "@/utils/permission.js";
import { getApprovalDetail, getHistoricalCostNoPage, yumiApproval, zyxApproval, putApprovalDetails, getFlowableDetail, addBatchResultPrice, editBatchResultPrice } from "@/api/cost/historical.js";
import { resetPackDef2,getBipDW } from "@/api/cost/index.js";
import {  updateProduct } from "@/api/cost/product";
import { getMaxdef1, POSTBatchInpackprice, listNoPageInpackprice } from "@/api/cost/inpackprice";
import { getOutMaxdef1, POSTBatchOutpackprice, listNoPageOutpackprice } from "@/api/cost/outpackprice";
import imgLists from "../componts/imgLists.vue";
import addPrice from "../componts/addPriceResult.vue";
import { parseTime } from "@/utils/ruoyi.js";
import { computed } from 'vue';
import { getToken } from "@/utils/auth";
import { get } from 'vant/lib/utils';
const { proxy } = getCurrentInstance();
const { scene, subject } = proxy.useDict("scene", "subject");

const appStore = useAppStore()
const userStore = useUserStore();
const route = useRoute();
const approvalDetailsRef = ref(null);
const mainItemFormRef = ref(null)
const openProductInfo = ref(false)
const baseUnitList = ref([])
const loading = ref(true);
const loadingTable = ref(true);
const loadingSubmit = ref(false);
const prevListVisible = ref(false);
const prevList = ref([]);
const maxdef1 = ref(null)
const apiName = ref(null)
const prevType = ref("view");
const tableVisible = ref(false);
const messageVisible = ref(false);
const rejectVisible = ref(false);
const parentId = ref(null);
const parentIdopen = ref(false);
const isClick = ref(true);
const saveLoading = ref(false);
const grossmarginruleList = ref([]);
const isTrue = ref(true);
const hasSure = ref(null)
const packPriceListRef = ref(null)
const mainItemInfo = ref({
  createTime: "",
  approvalNo: "",
  hasSecond: "",
  approvalStatus: "",
  costEstimationApprovalDetailsList: [],
});
const uploadLoading = ref(false)
const parentIdLink = ref(null)
const productItem = ref({})
const openFormula = ref(false)
const openProductionHours = ref(false)
const openAutoMaterial = ref(false)
const openQuotation = ref(false)
const formItem = ref({

})
const packPriceList = ref({
  open: false,
  id: null,
  title: null,
  info: {},
})
const approvalStatusList = ref([
  { label: '审批中', value: '0', color: '#409EFF' },
  { label: '审批中', value: '1', color: '#409EFF' },
  { label: '已通过', value: '2', color: '#67c23a' },
  { label: '已驳回', value: '3', color: '#f56c6c' },
  { label: '已撤销', value: '4', color: '#909399' },
])
const formColumns = ref([
  { label: "测算提交时间", prop: "createTime", formatter: (v) => parseTime(v, "{y}-{m}-{d}"), },
  { label: "审批编号", prop: "approvalNo", formatter: (v) => v },
  { label: "是否首次测算", prop: "hasSecond", formatter: (v) => (v == 1 ? "否" : "是"), },
  { label: "审批状态", prop: "approvalStatus", formatter: (v) => approvalStatusList.value.find((item) => item.value == v)?.label, fontCol: (v) => approvalStatusList.value.find((item) => item.value == v)?.color, },
]);
const upload = reactive({
  // 是否显示弹出层（用户导入）
  open: false,
  // 弹出层标题（用户导入）
  title: "",
  // 是否禁用上传
  isUploading: false,
  // 是否更新已经存在的用户数据
  updateSupport: 0,
  // 设置上传的请求头部
  headers: { Authorization: "Bearer " + getToken() },
  // 上传的地址
  url: import.meta.env.VITE_APP_BASE_API + "/common/upload"
});
const selection = ref(null);
const currentIndex = ref(null);
const currentInfoIndex = ref(null);
const resultpriceInfo = ref({
  open: false,
  id: null,
  title: null,
  msrp: null,
  msrpRange: null,
  approvalNo: null,
  specs: null,
  productName: null,
});
const openLinkdialog = ref(false)
const priceRoles = ['pm', 'pm_leader', 'product_leader', 'yumi', 'sj_cost_result', 'cost_result', 'admin', 'systemManager'] // 零售价
const listColumns = ref([
  { label: "产品名称", prop: "productName", formatter: (v) => v, },
  { label: "产品编码", prop: "productCode", formatter: (v) => v },
  { label: "产品简称", prop: "productShotName", formatter: (v) => v },
  { label: "测算提交时间", prop: "createTime", formatter: (v) => parseTime(v, "{y}-{m}-{d}"), },
  { label: "生产企业", prop: "subject", formatter: (v) => subject.value.find((item) => item.value == v)?.label, },
  { label: "规格", prop: "specs", formatter: (v) => v },
  { label: "计量单位", prop: "baseUnit", formatter: (v) => v },
  { label: "建议零售价", prop: "msrp", formatter: (v) => proxy.$formatNumber(v), visible: priceRoles.some(role => userStore.roles.includes(role)) },
  { label: "建议零售价区间", prop: "msrpRange", formatter: (v) => v, visible: priceRoles.some(role => userStore.roles.includes(role)) },
  { label: "产品级别", prop: "productGrade", formatter: (v) => v },
  { label: "主控渠道", prop: "mainControlChannel", formatter: (v) => v },
  { label: "预计C端销售折扣率", prop: "estimatedCendSalesDiscountRate", formatter: (v) => Number(v * 100 || 0).toFixed(2) + '%' },
  { label: "预计上市时间", prop: "expectedTime", formatter: (v) => parseTime(v, "{y}-{m}-{d}"), },
  { label: "包装结构图", prop: "costEstimationProductFileList", width: 100, formatter: (v) => (v.length > 0 ? "查看" : "-"), },
  { label: "测算场景", prop: "scene", formatter: (v) => scene.value.find((item) => item.value == v)?.label, },
  { label: '历史测算链接', prop: 'parentId', formatter: (v) => (v ? "查看" : "-"), width: 160 },
  { label: '产品备注', prop: 'remark', formatter: (v) => v, width: 160 },
]);
const fileColumns = computed(() => {
  if (mainItemInfo.value.costEstimationApprovalDetailsList[0].scene != 2) {
    return listColumns.value.filter(item => item.prop != 'estimatedCendSalesDiscountRate')
  } else {
    return listColumns.value
  }
})
const tableProps = ref([
  { props: "productCategory", label: "产品品类", formatter: (v) => v },
  { props: "materialCostRatio", label: "原料成本占比(%)", formatter: (v) => (v * 100).toFixed(2) || 0, },
  { props: "packagingCostRatio", label: "包材成本占比(%)", formatter: (v) => (v * 100).toFixed(2) || 0, },
  { props: "laborCostRatio", label: "工费成本占比(%)", formatter: (v) => (v * 100).toFixed(2) || 0, },
  { props: "totalRatio", label: "合计(%)", formatter: (v) => v * 100 || 0 },
]);
const validateRoi = (rule, value, callback) => {
  const regex = /^\d+(\.\d{1,2})?$/; // 正则表达式，匹配整数或两位小数
  if (!regex.test(value)) {
    callback(new Error('只能输入数字格式，小数保留两位'));
  } else {
    callback()
  }
}
const validateRoiP = (rule, value, callback) => {
  const regex = /^(?:\d+(?:\.\d{1,2})?)?$/; // 正则表达式，匹配整数或两位小数
  if (value) {
    if (!regex.test(value)) {
      callback(new Error('只能输入数字格式，小数保留2位'));
    } else {
      callback()
    }
  } else {
    callback()
  }
}
const validateSalesRate = (rule, value, callback) => {
  const regex = /^[0-9]+(?:\.[0-9]{1,2})?$/; // 正则表达式，匹配整数或两位小数
  if (value > 0) {
    callback()
  } else {
    callback(new Error('预计C端销售折扣率必须大于0'));
  }
}
const validateMsrpVal = (rule, value, callback) => {
  console.log(value, productItem.value.msrpRange);
  if (!productItem.value.msrpRange && !value) {
    callback(new Error('建议零售价和零售价区间任填一项'))
  } else {
    const regex = /^(?:\d+(?:\.\d{1,2})?)?$/
    if (!regex.test(value)) {
      if (productItem.value.msrpRange) {
        callback()
      } else {
        callback(new Error('只能输入数字格式，小数保留2位'));
      }
    } else {
      callback()
    }
  }
}
const validateVal = (rule, value, callback) => {
  console.log(value, productItem.value.msrp);
  if (!productItem.value.msrp && !value) {
    callback(new Error('建议零售价和零售价区间任填一项'));
  } else {
    callback()
  }
}
const rules = reactive({
  recipeStatus: [{ required: true, message: '请选择是否确认配方', trigger: ['change'] }],
  recipeReason: [{ required: true, message: '请输入配方未确认原因', trigger: ['blur'] }],
  productionHoursStatus: [{ required: true, message: '请选择是否上报工时', trigger: ['change'] }],
  autoMaterialStatus: [{ required: true, message: '请选择是否自供原料', trigger: ['change'] }],
  productionQuantity: [{ required: true, message: '请确认生产用量是否同步成本会计', trigger: ['blur'] }],
  detailedList: [{ required: true, message: '请确认明细是否已下发成本会计', trigger: ['change', 'blur'] }],
  totalQuotation: [{ required: true, message: '请输入总报价', trigger: ['blur'] }, { validator: validateRoi, trigger: ['blur'] }],
})
const productItemrules = reactive({
  createTime: [
    { required: true, message: "创建时间不能为空", trigger: "blur" }
  ],
  productName: [
    { required: true, message: "产品名称不能为空", trigger: "blur" }
  ],
  specs: [
    { required: true, message: "规格不能为空", trigger: "blur" }
  ],
  baseUnit: [
    { required: true, message: "计量单位不能为空", trigger: "blur" }
  ],
  mainControlChannel: [
    { required: true, message: "主控渠道不能为空", trigger: "blur" }
  ],
  subject: [
    { required: true, message: "生产企业不能为空", trigger: "change" }
  ],
  msrp: [
    { validator: validateMsrpVal, trigger: 'blur' }
  ],
  msrpRange: [
    { validator: validateVal, trigger: 'blur' }
  ],
  estimatedCost: [
    { validator: validateRoiP, trigger: 'blur' }
  ],
  def2: [
    { required: true, message: "预计C端销售折扣率不能为空", trigger: "blur" },
    { validator: validateSalesRate, trigger: 'blur' }
  ],
  // costEstimationProductFileList: [
  //   { required: true, message: "包装结构图不能为空", trigger: "change" }
  // ],
  scene: [
    { required: true, message: "测算场景不能为空", trigger: "change" }
  ]
})
// 监听列表变化，初始化计算字段
// watch(() => mainItemInfo.value.costEstimationApprovalDetailsList, (newList) => {
//   if (newList && newList.length > 0) {
//     console.log(newList, 'newList')
//     try {
//       newList?.forEach((item, index) => {
//         const calculatedFields = [
//           'packMaterialCost',
//           'totalCost',
//           'rawMaterialPer',
//           'packMaterialPer',
//           'directLaborPer',
//           'manufacturingPer',
//           'rawMaterialPricePer',
//           'packMaterialPricePer',
//           'directLaborPricePer',
//         ]
//         calculatedFields.forEach(field => {
//           if (!item.calculationResult) {
//             item.calculationResult = {}
//           }
//         })
//         calculateItemCosts(index)
//       })
//     } catch (err) {
//       console.log(err);
//     }
//   }
// }, { deep: true, immediate: true })
async function getInfo () {
  if (!route.params.approvalNo) return;
  loading.value = true;
  getFlowableDetail({ approvalNo: route.params.approvalNo })
    .then((response) => {
      mainItemInfo.value = response.data;
      mainItemInfo.value.costEstimationApprovalDetailsList.forEach((item) => {
        item.def5 = Number(item.def5 || 0);
        item.packagingCostUpRatio = Number((item.packagingCostUpRatio * 100 || 0).toFixed(2));
        item.laborCostUpRatio = Number((item.laborCostUpRatio * 100 || 0).toFixed(2));
        item.materialCostUpRatio = Number((item.materialCostUpRatio * 100 || 0).toFixed(2));
      });
      console.log(mainItemInfo.value.costEstimationApprovalDetailsList, 'llllllllllllllllllllllllll');
      isTrue.value = mainItemInfo.value.costEstimationApprovalDetailsList.every((item) => item.expenseRatio + item.packagingRatio + item.laborRatio == 100);
      approvalDetailsRef.value?.getApprovalList(mainItemInfo.value)
      loading.value = false;
    })
    .catch((err) => {
      console.log(err);
      loading.value = false;
    });
}
/** 查询历史成本维护列表 */
function getList () {
  loadingTable.value = true;
  getHistoricalCostNoPage().then((response) => {
    grossmarginruleList.value = response.data;
    loadingTable.value = false;
  });
}
function handleClick (row) {
  prevListVisible.value = true;
  prevList.value = row.costEstimationProductFileList;
}
function handleClickparentId (row) {
  parentIdopen.value = true
  parentId.value = row.parentId
}
function handleCloseT () {
  tableVisible.value = false;
  openProductionHours.value = false
  openFormula.value = false
  openAutoMaterial.value = false
  openQuotation.value = false
  openProductInfo.value = false
  resetFormItem()
}
function resetFormItem () {
  formItem.value = {}
  proxy.resetForm("formItemRef");
}
function handleClose () {
  prevListVisible.value = false;
}
function handleTable (item, index) {
  if (mainItemInfo.value.costEstimationApprovalDetailsList[index].def5 * 1 <= 0) {
    proxy.$message.error("请输入预估成本");
    return;
  }
  tableVisible.value = true;
  currentIndex.value = index;
  getList();
}
function handleCurrentChange (row) {
  console.log(row);
  selection.value = {
    ...row
  };
}
// 添加销毁钩子
onUnmounted(() => {
  prevListVisible.value = false;
  messageVisible.value = false;
  rejectVisible.value = false;
  tableVisible.value = false;
});
function handleConfirm () {
  if (!selection.value) {
    proxy.$message.error("请选择历史成本参考");
    return;
  }
  tableVisible.value = false;
  // 工费
  mainItemInfo.value.costEstimationApprovalDetailsList[currentIndex.value].laborCostUpRatio = Number((selection.value.laborCostRatio * 100).toFixed(2));
  // 原料
  mainItemInfo.value.costEstimationApprovalDetailsList[currentIndex.value].materialCostUpRatio = Number((selection.value.materialCostRatio * 100).toFixed(2));
  // 包材
  mainItemInfo.value.costEstimationApprovalDetailsList[currentIndex.value].packagingCostUpRatio = Number((selection.value.packagingCostRatio * 100).toFixed(2));
  changeUpRatio(currentIndex.value)
}
function handleConfirmFormula (row, item, index) {
  resetFormItem()
  openFormula.value = true
  formItem.value = row
  formItem.value.recipeStatus = item.status
  formItem.value.recipeReason = item.remark
}
function submitFormula () {
  proxy.$refs['formItemRef'].validate((valid) => {
    if (valid) {
      let queryParams = []
      queryParams[0] = {
        id: formItem.value.id,
        productId: formItem.value.productId,
        recipeStatus: formItem.value.recipeStatus,
        recipeReason: formItem.value.recipeReason,
      }
      putApprovalDetails(queryParams).then(res => {
        proxy.$modal.msgSuccess("操作成功");
        console.log(mainItemInfo.value);
        openFormula.value = false
        getInfo()
      })
    } else {
      console.log("校验失败");
    }
  })
}
function handleProductionHours (row, item, index) {
  resetFormItem()
  openProductionHours.value = true
  formItem.value = row
  formItem.value.productionHoursStatus = item.status
}
function handleAutoMaterial (row, item, index) {
  resetFormItem()
  openAutoMaterial.value = true
  formItem.value = row
  formItem.value.autoMaterialStatus = item.status1
  formItem.value.productionQuantity = item.status2
}
function handleQuotation (row, item, index) {
  resetFormItem()
  openQuotation.value = true
  formItem.value = row
  formItem.value.detailedList = item.status
  formItem.value.totalQuotation = item.price
}
function submitAutoMaterial () {
  proxy.$refs['formItemRef'].validate((valid) => {
    if (valid) {
      if (formItem.value.autoMaterialStatus == '0' && formItem.value.productionQuantity == '1') {
        proxy.$message.error("自供原料必须同步成本会计生产用量");
        return;
      }
      const queryParams = []
      queryParams[0] = {
        id: formItem.value.id,
        productId: formItem.value.productId,
        ylStatus: formItem.value.autoMaterialStatus,
        scStatus: formItem.value.autoMaterialStatus == 1 ? 2 : formItem.value.productionQuantity,
      }
      putApprovalDetails(queryParams).then(res => {
        proxy.$modal.msgSuccess("操作成功");
        console.log(mainItemInfo.value);
        openAutoMaterial.value = false
        getInfo()
      })
    }
  })

}
function submitQuotation () {
  proxy.$refs['formItemRef'].validate((valid) => {
    console.log(valid)
    if (valid) {
      if (formItem.value.detailedList == '1') {
        proxy.$message.error("请先确认明细是否已下发成本会计");
        return;
      }
      const queryParams = []
      queryParams[0] = {
        id: formItem.value.id,
        productId: formItem.value.productId,
        mxStatus: formItem.value.detailedList,
        processingFee: formItem.value.totalQuotation,
      }
      putApprovalDetails(queryParams).then(res => {
        proxy.$modal.msgSuccess("操作成功");
        console.log(mainItemInfo.value);
        openQuotation.value = false
        getInfo()
      })
    } else {
      if (formItem.value.detailedList == '' || formItem.value.detailedList == null || formItem.value.detailedList == undefined) {
        proxy.$message.error("请先确认明细是否已下发成本会计");
        return;
      }
    }
  })
}
function submitProductionHours () {
  proxy.$refs['formItemRef'].validate((valid) => {
    if (valid) {
      let queryParams = []
      queryParams[0] = {
        id: formItem.value.id,
        productId: formItem.value.productId,
        productionHoursStatus: formItem.value.productionHoursStatus,
      }
      putApprovalDetails(queryParams).then(res => {
        proxy.$modal.msgSuccess("操作成功");
        console.log(mainItemInfo.value);
        openProductionHours.value = false
        getInfo()
      })
    } else {
      console.log("校验失败");
    }
  })
}
function handleAddInPackageQuote (row) {
  console.log(row);
  if (!row?.id) {
    proxy.$message.warning("此审批流暂无节点ID，请联系财务信息部【殷瑜泰】");
    return;
  }
  maxdef1.value = getMaxdef1
  apiName.value = listNoPageInpackprice
  packPriceList.value.open = true;
  packPriceList.value.id = row?.id
  packPriceList.value.title = '新增内包材报价'
  packPriceList.value.info = row
}
function handleViewInPackageQuote (row) {
  if (!row?.id) {
    proxy.$message.warning("此审批流暂无节点ID，请联系财务信息部【殷瑜泰】");
    return;
  }
  maxdef1.value = getMaxdef1
  apiName.value = listNoPageInpackprice
  packPriceList.value.open = true;
  packPriceList.value.id = row?.id
  packPriceList.value.info = row
  packPriceList.value.title = '查看内包材报价'
}
function handleAddOutPackageQuote (row) {
  if (!row?.id) {
    proxy.$message.warning("此审批流暂无节点ID，请联系财务信息部【殷瑜泰】");
    return;
  }
  maxdef1.value = getOutMaxdef1
  apiName.value = listNoPageOutpackprice
  packPriceList.value.open = true;
  packPriceList.value.id = row?.id
  packPriceList.value.title = '新增外包材报价'
  console.log(row, 'lll');
  packPriceList.value.info = row
}
function handleViewOutPackageQuote (row) {
  if (!row?.id) {
    proxy.$message.warning("此审批流暂无节点ID，请联系财务信息部【殷瑜泰】");
    return;
  }
  maxdef1.value = getOutMaxdef1
  apiName.value = listNoPageOutpackprice
  packPriceList.value.open = true;
  packPriceList.value.id = row?.id
  packPriceList.value.info = row
  packPriceList.value.title = '查看外包材报价'
}
function handleInput (index, prop) {
  console.log('inoputssssssssssssss', prop);

  if (prop == 'laborCostUp' || prop == 'packagingCostUp' || prop == 'materialCostUp') {
    mainItemInfo.value.costEstimationApprovalDetailsList[index].def5 = Number(mainItemInfo.value.costEstimationApprovalDetailsList[index].laborCostUp || 0) + Number(mainItemInfo.value.costEstimationApprovalDetailsList[index].packagingCostUp || 0) + Number(mainItemInfo.value.costEstimationApprovalDetailsList[index].materialCostUp || 0)
    mainItemInfo.value.costEstimationApprovalDetailsList[index].laborCostUpRatio = (Number(mainItemInfo.value.costEstimationApprovalDetailsList[index].laborCostUp || 0) / Number(mainItemInfo.value.costEstimationApprovalDetailsList[index].def5 || 0) * 100).toFixed(0)
    mainItemInfo.value.costEstimationApprovalDetailsList[index].packagingCostUpRatio = (Number(mainItemInfo.value.costEstimationApprovalDetailsList[index].packagingCostUp || 0) / Number(mainItemInfo.value.costEstimationApprovalDetailsList[index].def5 || 0) * 100).toFixed(0)
    mainItemInfo.value.costEstimationApprovalDetailsList[index].materialCostUpRatio = (Number(mainItemInfo.value.costEstimationApprovalDetailsList[index].materialCostUp || 0) / Number(mainItemInfo.value.costEstimationApprovalDetailsList[index].def5 || 0) * 100).toFixed(0)
  }
  if (prop == 'materialCostUpRatio' || prop == 'laborCostUpRatio' || prop == 'packagingCostUpRatio'||prop == 'def5') {
    console.log(mainItemInfo.value.costEstimationApprovalDetailsList[index].def5, 'def5', prop);
    if (Number(mainItemInfo.value.costEstimationApprovalDetailsList[index].def5 * 1) <= 0) {
       mainItemInfo.value.costEstimationApprovalDetailsList[index][prop] = 0
       proxy.$message.warning("请先输入预估成本");
      return;
    }
    changeUpRatio(index)
  }
}
function changeUpRatio (index) {
  console.log(mainItemInfo.value.costEstimationApprovalDetailsList[index].def5, 'def5');
  mainItemInfo.value.costEstimationApprovalDetailsList[index].laborCostUp = (Number(mainItemInfo.value.costEstimationApprovalDetailsList[index].def5) * Number(mainItemInfo.value.costEstimationApprovalDetailsList[index].laborCostUpRatio / 100 || 0)).toFixed(0)
  mainItemInfo.value.costEstimationApprovalDetailsList[index].packagingCostUp = (Number(mainItemInfo.value.costEstimationApprovalDetailsList[index].def5) * Number(mainItemInfo.value.costEstimationApprovalDetailsList[index].packagingCostUpRatio / 100 || 0)).toFixed(0)
  mainItemInfo.value.costEstimationApprovalDetailsList[index].materialCostUp = (Number(mainItemInfo.value.costEstimationApprovalDetailsList[index].def5) * Number(mainItemInfo.value.costEstimationApprovalDetailsList[index].materialCostUpRatio / 100 || 0)).toFixed(0)
}
function handleAddPackPrice (list) {
  console.log(list);
  if (packPriceList.value.title === '新增内包材报价') {
    POSTBatchInpackprice(list).then(res => {
      proxy.$modal.msgSuccess("新增成功");
      packPriceList.value.title = '查看内包材报价'
      packPriceListRef.value.getList();
      packPriceList.value.open = true;
      getInfo()
    })
  } else if (packPriceList.value.title === '新增外包材报价') {
    POSTBatchOutpackprice(list).then(res => {
      proxy.$modal.msgSuccess("新增成功");
      packPriceList.value.title = '查看外包材报价'
      packPriceListRef.value.getList();
      packPriceList.value.open = true;
      getInfo()
    })
  }

}
function calculateItemCosts (index) {
  try {
    const item = mainItemInfo.value.costEstimationApprovalDetailsList[index]
    if (!item) return
    // 确保数值类型
    const inPack = Number(item.calculationResult?.inPackMaterialCost) || 0
    const outPack = Number(item.calculationResult?.outPackMaterialCost) || 0
    const rawMaterial = Number(item.calculationResult?.rawMaterialCost) || 0
    const directLabor = Number(item.calculationResult?.directLabor) || 0
    const manufacturing = Number(item.calculationResult?.manufacturingCost) || 0
    const msrp = Number(item.msrp) || 0
    console.log(item.calculationResult, 'litem.calculationResult');

    item.calculationResult && (item.calculationResult.packMaterialCost = (inPack + outPack).toFixed(2))
    console.log(item.calculationResult.packMaterialCost, '包材成本');

    item.calculationResult && (item.calculationResult.totalCost = (rawMaterial + manufacturing + directLabor + Number(item.calculationResult.packMaterialCost)).toFixed(2))

    const totalCostNum = Number(item.calculationResult?.totalCost) || 0
    const msrpNum = Number(msrp)

    item.calculationResult && (item.calculationResult.rawMaterialPer = totalCostNum > 0 ?
      ((rawMaterial / totalCostNum) * 100).toFixed(1) : '0.0')

    item.calculationResult && (item.calculationResult.packMaterialPer = totalCostNum > 0 ?
      ((Number(item.calculationResult.packMaterialCost) / totalCostNum) * 100).toFixed(1) : '0.0')

    item.calculationResult && (item.calculationResult.directLaborPer = totalCostNum > 0 ?
      ((directLabor / totalCostNum) * 100).toFixed(1) : '0.0')

    item.calculationResult && (item.calculationResult.manufacturingPer = totalCostNum > 0 ?
      ((manufacturing / totalCostNum) * 100).toFixed(1) : '0.0')

    item.calculationResult.rawMaterialPricePer = msrpNum > 0 ?
      ((rawMaterial / msrpNum) * 100).toFixed(1) : '0.0'

    item.calculationResult && (item.calculationResult.packMaterialPricePer = msrpNum > 0 ?
      ((Number(item.calculationResult.packMaterialCost) / msrpNum) * 100).toFixed(1) : '0.0')

    item.calculationResult && (item.calculationResult.directLaborPricePer = msrpNum > 0 ?
      (((Number(item.calculationResult.packMaterialCost) + rawMaterial) / msrpNum) * 100).toFixed(1) : '0.0')
  } catch (err) {
    console.log(err);

  }
}

function handleAddResultPrice (item, index) {
  currentInfoIndex.value = index
  resultpriceInfo.value = {
    open: true,
    approvalDetailsId: item.calculationResult?.id || null,
    title: '新增测算结果',
    msrp: item.msrp,
    msrpRange: item.msrpRange,
    specs: item.specs,
    productName: item.productName,
    disabled: mainItemInfo.value.flag != '0'
  }
}
function handleEditResultPrice (item, index, row) {
  currentInfoIndex.value = index
  resultpriceInfo.value = {
    open: true,
    approvalDetailsId: item.calculationResult.id,
    title: '编辑测算结果',
    msrp: item.msrp,
    msrpRange: item.msrpRange,
    specs: item.specs,
    productName: item.productName,
    disabled: (!row.userId.includes(userStore.userInfo.userId)) || (mainItemInfo.value.flag != '0')
  }
}
async function handleTransmit (type) {
  console.log('测试场景：：：', mainItemInfo.value.costEstimationApprovalDetailsList[0].scene);
  if (userStore.permissions.includes('cost:viewCalcDate:mainItemInfo')) {
    approvalDetailsRef.value?.handleSubmit(type)
    return
  }
  if (mainItemInfo.value.costEstimationApprovalDetailsList[0].scene == 2 && !userStore.permissions.includes('cost:newmanagerment:mainItemInfo')) {
    console.log(mainItemInfo.value.costEstimationApprovalDetailsList[0].scene == 2 && !userStore.permissions.includes('cost:newmanagerment:mainItemInfo'), '赵永霞权限');

    proxy.$message.error('您没有权限操作,请联系财务信息部【李旗】开通权限');
    return
  }

  if (!userStore.permissions.includes('cost:costresult:mainItemInfo') && !userStore.permissions.includes('cost:newyumi:mainItemInfo') && !userStore.permissions.includes('cost:productionhours:mainItemInfo') && !userStore.permissions.includes('cost:formula:mainItemInfo') && userStore.permissions.includes('cost:inpackquotation:mainItemInfo') && userStore.permissions.includes('cost:outpackquotation:mainItemInfo') && !userStore.permissions.includes('cost:outsourcing:mainItemInfo')) {
    console.log('其他权限：', userStore.permissions.includes('cost:costresult:mainItemInfo'), userStore.permissions.includes('cost:newyumi:mainItemInfo'), userStore.permissions.includes('cost:productionhours:mainItemInfo'), userStore.permissions.includes('cost:formula:mainItemInfo'));
    proxy.$message.error('您没有权限操作,请联系财务信息部【李旗】开通权限');
    return
  }
  // if (mainItemInfo.value.costEstimationApprovalDetailsList[0].subject == 2 && mainItemInfo.value.costEstimationApprovalDetailsList[0].scene != 2 && !userStore.permissions.includes('cost:outsourcing:mainItemInfo')) {
  //   console.log(mainItemInfo.value.costEstimationApprovalDetailsList[0].subject == 2 && mainItemInfo.value.costEstimationApprovalDetailsList[0].scene == 2 && !userStore.permissions.includes('cost:outsourcing:mainItemInfo'), '委外权限');
  //   proxy.$message.error('您没有权限操作,请联系财务信息部【李旗】开通权限');
  //   return
  // }
  if (mainItemInfo.value.costEstimationApprovalDetailsList[0].scene != 2) {
    // yumi 
    if (userStore.permissions.includes('cost:newyumi:mainItemInfo')) {
      const arrestimatedCost = mainItemInfo.value.costEstimationApprovalDetailsList.filter((item) => (item.def5 * 1) == 0);
      console.log(mainItemInfo.value?.costEstimationApprovalDetailsList?.[0].scene);
      if (arrestimatedCost.length > 0) {
        const productNames = arrestimatedCost.map((item) => item.productName).join("、");
        proxy.$message.error(`请检查 【${productNames}】 预估成本,预估成本不为0`);
        return;
      }
      const arrexpenseRatio = mainItemInfo.value.costEstimationApprovalDetailsList.filter((item) => Number(item.packagingCostUpRatio) + Number(item.laborCostUpRatio) + Number(item.materialCostUpRatio) != 100);
      if (arrexpenseRatio.length > 0) {
        console.log(arrexpenseRatio);
        const productNames = arrexpenseRatio.map((item) => item.productName).join("、");
        proxy.$message.error(`请检查 【${productNames}】 成本占比,合计应为100%`);
        return;
      }
      let queryParams = mainItemInfo.value.costEstimationApprovalDetailsList.map(mainItem => {
        return {
          id: mainItem.id,
          productId: mainItem.productId,
          def5: mainItem.def5,
          packagingCostUpRatio: (mainItem.packagingCostUpRatio / 100).toFixed(2),
          laborCostUpRatio: (mainItem.laborCostUpRatio / 100).toFixed(2),
          materialCostUpRatio: (mainItem.materialCostUpRatio / 100).toFixed(2),
          laborCostUp: Number(mainItem.def5 * mainItem.laborCostUpRatio / 100).toFixed(2),
          materialCostUp: Number(mainItem.def5 * mainItem.materialCostUpRatio / 100).toFixed(2),
          packagingCostUp: Number(mainItem.def5 * mainItem.packagingCostUpRatio / 100).toFixed(2),
        }
      })
      if (queryParams && queryParams.length > 0) {
        console.log(queryParams, 'rrrrrrrrrrrrrrrrr');
        putApprovalDetails(queryParams).then(res => {
          proxy.$modal.msgSuccess("操作成功");
          console.log(mainItemInfo.value);
          approvalDetailsRef.value?.handleSubmit(type)
          // setTimeout(() => {
          //   if (type == 'pass') {
          //     getInfo();
          //   }
          // }, 500);
        })
      }
    }

    // 测算结果
    if (userStore.permissions.includes('cost:costresult:mainItemInfo')) {
      const incompleteCostData = mainItemInfo.value.costEstimationApprovalDetailsList.filter(item =>
        item.calculationResult == null
      );
      console.log(incompleteCostData, '测算结果');
      if (incompleteCostData.length > 0) {
        const productNames = incompleteCostData.map((item) => item.productName).join("、");
        proxy.$message.error(`请检查 【${productNames}】 测算结果,请填写完整`);
        return;
      }

      approvalDetailsRef.value?.handleSubmit(type)
      // setTimeout(() => {
      //   if (type == 'pass') {
      //     getInfo();
      //   }
      // }, 500);
    }
  }

  // 委外
  if (mainItemInfo.value.costEstimationApprovalDetailsList[0].scene != 2 && mainItemInfo.value.costEstimationApprovalDetailsList[0].subject == 2) {
    // 加工费 && 原材料报价
    if (userStore.permissions.includes('cost:outsourcing:mainItemInfo')) {
      // 原材料报价
      const allProductChecked = mainItemInfo.value.costEstimationApprovalDetailsList.filter(item => {
        return item.approvalArray.some(approval => {
          if (approval.name !== '原材料报价') return false;
          if (!approval.status1 || approval.status1.trim() === '') {
            return true;
          }
          if (approval.status1 == "0") {
            return !approval.status2 || approval.status2.trim() === "" || approval.status2 == "1";
          }
          return false;
        });
      });
      if (allProductChecked && allProductChecked.length > 0) {
        const productNames = allProductChecked.map((item) => item.productName).join("、");
        proxy.$message.error(`请检查 【${productNames}】 是否为自供原料，是否同步成本会计生产用量`);
        return;
      }
      // 加工费
      const allTotalQuotation = mainItemInfo.value.costEstimationApprovalDetailsList.filter(item => {
        return item.approvalArray.some(approval => {
          if (approval.name !== '加工费（含运费）报价') return false;
          if (!approval.status || approval.status.trim() === '') {
            return true;
          }
          if (approval.status == "1") return true;
          if (Number(approval.price) * 1 == 0) return true;
          return false;
        });
      });
      if (allTotalQuotation && allTotalQuotation.length > 0) {
        const productNames = allTotalQuotation.map((item) => item.productName).join("、");
        proxy.$message.error(`请检查 【${productNames}】 是否提供加工费，是否同步成本会计明细`);
        return;
      }
      // 内包材
      const itemChecksInpack = await Promise.all(
        mainItemInfo.value.costEstimationApprovalDetailsList.map(async (item) => {
          const response = await listNoPageInpackprice({ approvalDetailsId: item.id });
          console.log(response.data, Object.keys(response.data).length == 0, '内包材');
          const isEmpty = Object.keys(response.data).length == 0;
          return { item, isEmpty };
        })
      );
      console.log(itemChecksInpack, '筛选内包材');
      // 过滤出内包材为空的项
      const allInpackPriceEmpty = itemChecksInpack.filter(check => check.isEmpty).map(check => check.item);
      console.log(allInpackPriceEmpty, '内包材为空的项');
      if (allInpackPriceEmpty && allInpackPriceEmpty.length > 0) {
        const productNames = allInpackPriceEmpty.filter((item) => !item.isEmpty).map((item) => item.productName).join("、");
        proxy.$modal.msgError(`请检查【${productNames}】内包材报价是否提交`);
        return;
      }
      // 外包材
      const itemOutpackChecks = await Promise.all(
        mainItemInfo.value.costEstimationApprovalDetailsList.map(async (item) => {
          const response = await listNoPageOutpackprice({ approvalDetailsId: item.id });
          console.log(response.data, Object.keys(response.data).length == 0, '外包材');
          const isEmpty = Object.keys(response.data).length == 0;
          return { item, isEmpty };
        })
      );
      console.log(itemOutpackChecks, '筛选外包材');
      // 过滤出外包材为空的项
      const allOutpackPriceEmpty = itemOutpackChecks.filter(check => check.isEmpty).map(check => check.item);
      console.log(allOutpackPriceEmpty, '外包材为空的项');
      if (allOutpackPriceEmpty && allOutpackPriceEmpty.length > 0) {
        const productNames = allOutpackPriceEmpty.filter((item) => !item.isEmpty).map((item) => item.productName).join("、");
        proxy.$modal.msgError(`请检查【${productNames}】外包材报价是否提交`);
        return;
      }
      const emptyInPackDef2 = await Promise.all(
        mainItemInfo.value.costEstimationApprovalDetailsList.map(async item => {
          const response = await resetPackDef2({ id: item.id })
          return { ...item, code: response.code }
        })
      )
      const allInpackEmpty = emptyInPackDef2.every(item => item.code == 200);
      if (!allInpackEmpty) {
        const productNames = emptyInPackDef2.filter((item) => !item.isEmpty).map((item) => item.productName).join("、");
        proxy.$modal.msgError(`请检查【${productNames}】包材报价是否提交`);
        return
      }
      approvalDetailsRef.value?.handleSubmit(type)
    }
  }


  if (mainItemInfo.value.costEstimationApprovalDetailsList[0].scene != 2 && mainItemInfo.value.costEstimationApprovalDetailsList[0].subject != 2) {
    // 配方确认
    if (userStore.permissions.includes('cost:formula:mainItemInfo')) {
      const allProductChecked = mainItemInfo.value.costEstimationApprovalDetailsList.filter(item => {
        return item.approvalArray.some(approval => {
          if (approval.name !== '确认配方') return false;
          const { status, remark } = approval;
          return status == null || status === '' || (status != 0 && status != 1) || (status == 1 && (!remark || remark.trim() === ''));
        });
      });
      console.log(allProductChecked, '确认配方');
      if (allProductChecked && allProductChecked.length > 0) {
        const productNames = allProductChecked.map((item) => item.productName).join("、");
        proxy.$message.error(`请检查 【${productNames}】 配方是否确认`);
        return;
      }
      approvalDetailsRef.value?.handleSubmit(type)
      // setTimeout(() => {
      //   if (type == 'pass') {
      //     getInfo();
      //   }
      // }, 500);
    }
    // 生产工时是否上报
    if (userStore.permissions.includes('cost:productionhours:mainItemInfo')) {
      const allManhourChecked = mainItemInfo.value.costEstimationApprovalDetailsList.filter(item => {
        return item.approvalArray.some(approval => {
          if (approval.name !== '工时上报') return false;
          const status = approval.status;
          return status != '0' && status != '1';
        });
      });
      console.log(allManhourChecked);

      if (allManhourChecked && allManhourChecked.length > 0) {
        const productNames = allManhourChecked.map((item) => item.productName).join("、");
        proxy.$message.error(`请检查 【${productNames}】 生产工时是否确认`);
        return;
      }
      approvalDetailsRef.value?.handleSubmit(type)
      // setTimeout(() => {
      //   if (type == 'pass') {
      //     getInfo();
      //   }
      // }, 500);
    }
    // 内包材
    if (userStore.permissions.includes('cost:inpackquotation:mainItemInfo') && userStore.roles.some(item => item.includes('in_pack_quotation'))) {
      console.log(userStore.roles.some(item => item.includes('in_pack_quotation')), '内包材角色的校验');
      console.log("内包材：", userStore.permissions.includes('cost:inpackquotation:mainItemInfo'));
      // 获取所有项目的内包材数据
      const itemChecks = await Promise.all(
        mainItemInfo.value.costEstimationApprovalDetailsList.map(async (item) => {
          const response = await listNoPageInpackprice({ approvalDetailsId: item.id });
          console.log(response.data, Object.keys(response.data).length == 0, '内包材');
          const isEmpty = Object.keys(response.data).length == 0;
          return { item, isEmpty };
        })
      );
      console.log(itemChecks, '筛选内包材');

      // 过滤出内包材为空的项
      const allInpackPriceEmpty = itemChecks.filter(check => check.isEmpty).map(check => check.item);
      console.log(allInpackPriceEmpty, '内包材为空的项');
      if (allInpackPriceEmpty && allInpackPriceEmpty.length > 0) {
        const productNames = allInpackPriceEmpty.filter((item) => !item.isEmpty).map((item) => item.productName).join("、");
        proxy.$modal.msgError(`请检查【${productNames}】内包材报价是否提交`);
        return;
      }
      const emptyPackDef2 = await Promise.all(
        mainItemInfo.value.costEstimationApprovalDetailsList.map(async item => {
          const response = await resetPackDef2({ id: item.id })
          return { ...item, code: response.code }
        })
      )
      const allEmpty = emptyPackDef2.every(item => item.code == 200);
      if (!allEmpty) {
        const productNames = emptyPackDef2.filter((item) => !item.isEmpty).map((item) => item.productName).join("、");
        proxy.$modal.msgError(`请检查【${productNames}】内包材报价是否提交`);
        return
      }
      approvalDetailsRef.value?.handleSubmit(type)
      // setTimeout(() => {
      //   if (type == 'pass') {
      //     getInfo();
      //   }
      // }, 500);
    }
    // 外包材
    if (userStore.permissions.includes('cost:outpackquotation:mainItemInfo') && userStore.roles.some(item => item.includes('out_pack_quotation'))) {
      console.log(userStore.permissions.includes('cost:outpackquotation:mainItemInfo') && userStore.roles.some(item => item.includes('out_pack_quotation')), '外包材角色确认');

      console.log("外包材：" + userStore.permissions.includes('cost:outpackquotation:mainItemInfo'));
      const itemChecks = await Promise.all(
        mainItemInfo.value.costEstimationApprovalDetailsList.map(async (item) => {
          const response = await listNoPageOutpackprice({ approvalDetailsId: item.id });
          console.log(response.data, Object.keys(response.data).length == 0, '外包材');
          const isEmpty = Object.keys(response.data).length == 0;
          return { item, isEmpty };
        })
      );
      console.log(itemChecks, '筛选外包材');
      // 过滤出外包材为空的项
      const allInpackPriceEmpty = itemChecks.filter(check => check.isEmpty).map(check => check.item);
      console.log(allInpackPriceEmpty, '外包材为空的项');
      if (allInpackPriceEmpty && allInpackPriceEmpty.length > 0) {
        const productNames = allInpackPriceEmpty.filter((item) => !item.isEmpty).map((item) => item.productName).join("、");
        proxy.$modal.msgError(`请检查【${productNames}】外包材报价是否提交`);
        return;
      }
      const emptyPackDef2 = await Promise.all(
        mainItemInfo.value.costEstimationApprovalDetailsList.map(async item => {
          const response = await resetPackDef2({ id: item.id })
          return { ...item, code: response.code }
        })
      )
      const allEmpty = emptyPackDef2.every(item => item.code == 200);
      if (!allEmpty) {
        const productNames = emptyPackDef2.filter((item) => !item.isEmpty).map((item) => item.productName).join("、");
        proxy.$modal.msgError(`请检查【${productNames}】外包材报价是否提交`);
        return
      }
      approvalDetailsRef.value?.handleSubmit(type)
      // setTimeout(() => {
      //   if (type == 'pass') {
      //     getInfo();
      //   }
      // }, 500);

    }
  }
  // 赵永霞
  if (mainItemInfo.value.costEstimationApprovalDetailsList[0].scene == 2) {
    if (userStore.permissions.includes('cost:newmanagerment:mainItemInfo')) {
      const arrestimatedCost = mainItemInfo.value.costEstimationApprovalDetailsList.filter(item => {
        const labor = Number(item.laborCostUp);
        const material = Number(item.materialCostUp);
        const packaging = Number(item.packagingCostUp);
        return isNaN(labor) || labor <= 0 || isNaN(material) || material <= 0 || isNaN(packaging) || packaging <= 0;
      });
      if (arrestimatedCost.length > 0) {
        const productNames = arrestimatedCost.map((item) => item.productName).join("、");
        proxy.$message.error(`请检查 【${productNames}】 的成本各项上限值,成本各项上限值不能为空`);
        return;
      }
      mainItemInfo.value.costEstimationApprovalDetailsList.forEach(item => {
        item.def5 = ((Number(item.laborCostUp) + Number(item.materialCostUp) + Number(item.packagingCostUp)) * 1)
        console.log(item.def5, item.packagingCostUpRatio, item.laborCostUpRatio, item.materialCostUpRatio);
        const sum = Number(item.packagingCostUpRatio) + Number(item.laborCostUpRatio) + Number(item.materialCostUpRatio);
        if (sum - 100 != 0) {
          const packagingCostUpRatio = Number(item.packagingCostUpRatio || 0);
          const laborCostUpRatio = Number(item.laborCostUpRatio || 0);
          const materialCostUpRatio = Number(item.materialCostUpRatio || 0);

          // 找出最大值
          const max = Math.max(packagingCostUpRatio, laborCostUpRatio, materialCostUpRatio);

          // 找出所有等于最大值的字段索引
          const maxIndices = [];
          if (packagingCostUpRatio === max) maxIndices.push('packagingCostUpRatio');
          if (laborCostUpRatio === max) maxIndices.push('laborCostUpRatio');
          if (materialCostUpRatio === max) maxIndices.push('materialCostUpRatio');

          // 计算其他两个值的和
          const otherSum = sum - max;

          // 根据规则进行调整
          if (maxIndices.length === 1) {
            // 只有一个最大值
            const targetField = maxIndices[0];
            item[targetField] = 100 - otherSum;
          } else if (maxIndices.length === 2) {
            // 有两个最大值，取任意一个（这里取第二个）
            item[maxIndices[1]] = 100 - (sum - max);
          } else {
            // 三个值都相等，调整packagingCostUpRatio
            item.packagingCostUpRatio = 100 - laborCostUpRatio - materialCostUpRatio;
          }
        }
      })
      console.log(mainItemInfo.value.costEstimationApprovalDetailsList);
      let queryParams = mainItemInfo.value.costEstimationApprovalDetailsList.map(mainItem => {
        return {
          id: mainItem.id,
          productId: mainItem.productId,
          laborCostUp: mainItem.laborCostUp,
          materialCostUp: mainItem.materialCostUp,
          packagingCostUp: mainItem.packagingCostUp,
          def5: mainItem.def5,
          packagingCostUpRatio: (mainItem.packagingCostUpRatio / 100).toFixed(2),
          laborCostUpRatio: (mainItem.laborCostUpRatio / 100).toFixed(2),
          materialCostUpRatio: (mainItem.materialCostUpRatio / 100).toFixed(2),
        }
      })
      if (queryParams && queryParams.length > 0) {
        console.log(queryParams, 'rrrrrrrrrrrrrrrrr');
        putApprovalDetails(queryParams).then(res => {
          proxy.$modal.msgSuccess("操作成功");
          console.log(mainItemInfo.value);
          approvalDetailsRef.value?.handleSubmit(type)
        })
      }
    }
  }


}
function submitForm (formval) {
  console.log(formval);
  let queryParams = [{}]
  queryParams[0].approvalDetailsId = mainItemInfo.value.costEstimationApprovalDetailsList[currentInfoIndex.value].id
  queryParams[0].msrp = Number(formval.msrp).toFixed(2)
  queryParams[0].rawMaterialCost = Number(formval.rawMaterialCost).toFixed(2)
  queryParams[0].inPackMaterialCost = Number(formval.inPackMaterialCost).toFixed(2)
  queryParams[0].outPackMaterialCost = Number(formval.outPackMaterialCost).toFixed(2)
  queryParams[0].packMaterialCost = Number(formval.packMaterialCost).toFixed(2)
  queryParams[0].directLabor = Number(formval.directLabor).toFixed(2)
  queryParams[0].manufacturingCost = Number(formval.manufacturingCost).toFixed(2)
  queryParams[0].totalCost = Number(formval.totalCost).toFixed(2)
  queryParams[0].rawMaterialPer = Number(formval.rawMaterialPer).toFixed(2)
  queryParams[0].packMaterialPer = Number(formval.packMaterialPer).toFixed(2)
  queryParams[0].directLaborPer = Number(formval.directLaborPer).toFixed(2)
  queryParams[0].manufacturingPer = Number(formval.manufacturingPer).toFixed(2)
  queryParams[0].rawMaterialPricePer = Number(formval.rawMaterialPricePer).toFixed(2)
  queryParams[0].packMaterialPricePer = Number(formval.packMaterialPricePer).toFixed(2)
  queryParams[0].directLaborPricePer = Number(formval.directLaborPricePer).toFixed(2)
  queryParams[0].remark = formval.remark
  if (mainItemInfo.value.costEstimationApprovalDetailsList[currentInfoIndex.value].calculationResult && mainItemInfo.value.costEstimationApprovalDetailsList[currentInfoIndex.value].calculationResult.id) {
    console.log(mainItemInfo.value.costEstimationApprovalDetailsList[currentInfoIndex.value].calculationResult.id);
    queryParams[0].id = mainItemInfo.value.costEstimationApprovalDetailsList[currentInfoIndex.value].calculationResult.id
    editBatchResultPrice(queryParams).then(res => {
      proxy.$modal.msgSuccess("操作成功");
      console.log(mainItemInfo.value);
      resultpriceInfo.value.open = false;
      getInfo()
    })
  } else {
    addBatchResultPrice(queryParams).then(res => {
      proxy.$modal.msgSuccess("操作成功");
      console.log(mainItemInfo.value);
      resultpriceInfo.value.open = false;
      getInfo()
    })
  }
}
function handleClickmainItem (item) {
  console.log(item);
  openProductInfo.value = true
  productItem.value ={
        id: item.id,
    productCode: item.productCode,
    productShotName: item.productShotName,
    productName: item.productName,
    specs: item.specs,
    msrp: item.msrp,
    productGrade: item.productGrade,
    mainControlChannel: item.mainControlChannel,
    expectedTime: item.expectedTime,
    estimatedCost: item.estimatedCost,
    subject: item.subject,
    scene: item.scene,
    approveStatus: item.approveStatus,
    parentId: item.parentId,
    remark: item.remark,
    baseUnit: item.baseUnit,
    costEstimationProductFileList:item.costEstimationProductFileList.map(src=>src)
  }






}
function submitProuduct () {
        saveLoading.value = true
  proxy.$refs["productItemRef"].validate(valid => {
    if (valid) {
         productItem.value.def2 = Number(productItem.value.def2 / 100 || 0).toFixed(2)
const queryParams = []
queryParams[0]=productItem.value
         putApprovalDetails(queryParams).then(res => {
        proxy.$modal.msgSuccess("操作成功");
        console.log(mainItemInfo.value);
        openProductInfo.value = false
        getInfo()
      })
    } else {
      proxy.$modal.msgError("请填写完整信息");
    }
  })
}

function confirmLinkBtn () {
  openLinkdialog.value = false
  productItem.value.parentId = parentIdLink.value
}
function handleCurrentLinkChange (val) {
  parentIdLink.value = val.productId
}
const handleFileUploadProgress = (event, file, fileList) => {
  upload.isUploading = true;
  uploadLoading.value = true;
};
function handleFileError (error, uploadFile, uploadFiles) {
  proxy.$modal.msgError(error.msg);
  upload.isUploading = false;
  uploadLoading.value = false;
}
/** 文件上传成功处理 */
const handleFileSuccess = (response, file, fileList) => {
  if (response.code == 200) {
    let obj = {}
    obj.fileSuffix = response.fileSuffix;
    obj.fileType = response.fileType;
    obj.filePath = response.url;
    productItem.value.costEstimationProductFileList.push(obj);
    upload.isUploading = false;
    uploadLoading.value = false;
  } else {
    proxy.$modal.msgError('暂不支持此文件格式');
  }
};
function openLink () {
  openLinkdialog.value = true
}
async function getBipDWList () {
  const res = await getBipDW()
  baseUnitList.value = res.data.map(res => {
    return {
      label: res.name,
      value: res.name
    }
  })
}
getBipDWList()
getInfo();
</script>
<style scoped lang="scss">
::v-deep .el-table__expanded-cell {
  padding: 0 20px;
}

.responsive-detail-form {
  padding: 20px;
  background: #ffffff;
  border-radius: 4px;
}

.form-content {
  word-break: break-word;
  min-height: 24px;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .responsive-detail-form {
    padding: 12px;
  }

  .detail-form-item :deep(.el-form-item__label) {
    padding-bottom: 4px;
    line-height: 1.4;
  }

  .form-content {
    font-size: 14px;
  }
}

/* 超小屏幕优化 */
@media (max-width: 480px) {
  .detail-form-item {
    margin-bottom: 8px;
  }

  .form-content {
    white-space: pre-wrap;
    line-height: 1.5;
  }
}

.box {
  padding: 10px 20px;
  padding-top: 15px;
  border-radius: 10px;
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
  margin-top: 20px;
}

::v-deep .el-form-item {
  margin-bottom: 0px;
}

.red {
  color: #ce1414;
}

.el-col-12 {
  margin: 10px 0;
}
</style>
