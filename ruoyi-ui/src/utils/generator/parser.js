import {
  defineComponent,
  h,
  ref,
  reactive,
  toRefs,
  computed,
  nextTick
} from 'vue'
import {
  deepClone
} from '@/utils/index'
import {
  getToken
} from '@/utils/auth'
import render from '@/utils/generator/render'
import axios from 'axios'
import {
  ElRow,
  ElCol,
  ElForm,
  ElFormItem,
  ElButton
} from 'element-plus'

const ruleTrigger = {
  'el-input': 'blur',
  'el-input-number': 'blur',
  'el-select': 'change',
  'el-radio-group': 'change',
  'el-checkbox-group': 'change',
  'el-cascader': 'change',
  'el-time-picker': 'change',
  'el-date-picker': 'change',
  'el-rate': 'change',
  'el-upload': 'change'
}

export default defineComponent({
  name: 'DynamicForm',
  components: {
    render,
    ElRow,
    ElCol,
    ElForm,
    ElFormItem,
    ElButton
  },
  props: {
    formConf: {
      type: Object,
      required: true
    }
  },
  emits: ['submit', 'getData'],
  setup(props, {
    emit
  }) {


    console.log(props.formConf, 'props.formConf');

    const formConfCopy = ref(deepClone(props.formConf))
    console.log(formConfCopy.value, 'formConfCopy.value');
    const formModel = ref({})
    const formRules = ref({})
    const formRef = ref(null)
    watch(formModel, (newVal) => {
      console.log('formModel changed:', newVal)
    }, {
      deep: true,
      immediate: true
    })
    // 初始化表单数据
    const initFormData = (componentList, formData) => {

      componentList.forEach(cur => {
        buildOptionMethod(cur)
        const config = cur

        if (cur.vModel) {
          formData[cur.vModel] = config.defaultValue

          // 初始化文件列表
          if (cur.action && config.defaultValue) {
            cur['file-list'] = config.defaultValue
          }
        }

        if (cur.action) {
          cur.headers = {
            Authorization: "Bearer " + getToken(),
          }

          cur['on-success'] = (res, file, fileList) => {
            formData[cur.vModel] = fileList
            if (res.code === 200 && fileList) {
              config.defaultValue = fileList
              fileList.forEach(val => {
                val.url = val.response?.data?.url
                val.ossId = val.response?.data?.ossId
              })
            }
          }

          // 点击文件列表中已上传的文件时的钩子
          cur['on-preview'] = (file) => {
            // 这里需要根据你的实际情况实现下载逻辑
            // this.$download.oss(file.ossId)
            console.log('Preview file:', file)
          }
        }

        if (config?.children) {
          initFormData(config?.children, formData)
        }
      })
    }

    // 特殊处理的 Option
    const buildOptionMethod = (scheme) => {
      const config = scheme
      if (config && config.tag === 'el-cascader') {
        if (config.dataType === 'dynamic') {
          axios({
            method: config.method,
            url: config.url
          }).then(resp => {
            const {
              data
            } = resp
            scheme[config.dataConsumer] = data[config.dataKey]
          })
        }
      }
    }

    // 构建验证规则
    const buildRules = (componentList, rules) => {
      componentList.forEach(cur => {
        const config = cur
        if (Array.isArray(config?.regList)) {
          if (config.required) {
            const required = {
              required: config.required,
              message: cur.placeholder
            }

            if (Array.isArray(config.defaultValue)) {
              required.type = 'array'
              required.message = `请至少选择一个${config.label}`
            }

            if (!required.message) {
              required.message = `${config.label}不能为空`
            }

            config.regList.push(required)
          }

          rules[cur.vModel] = config.regList.map(item => {
            if (item.pattern) {
              try {
                item.pattern = eval(item.pattern)
              } catch (e) {
                console.warn('Invalid regex pattern:', e)
              }
            }
            item.trigger = ruleTrigger[config.tag]
            return item
          })
        }

        if (config?.children) {
          buildRules(config.children, rules)
        }
      })
    }

    // 设置表单值
    const setValue = (event, config, scheme) => {
      console.log(event, config, scheme, 'setValue11111111111');
      config.defaultValue = event
      formModel.value[scheme.vModel] = event
    }

    // 构建事件监听器
    const buildListeners = (scheme) => {
      const config = scheme
      // const methods = formConfCopy.value.__methods__ || {}
      const listeners = {}

      // 修改这里：使用proxy而不是this
      // Object.keys(methods).forEach(key => {
      //   listeners[key] = (event) => methods[key].call(proxy, event)
      // })

      // // 确保input事件监听器正确绑定
      // if (scheme.vModel) {
      //   listeners.input = (event) => {
      //     setValue(event, config, scheme)
      //   }

      //   // 有些组件使用change事件
      //   listeners.change = (event) => {
      //     setValue(event, config, scheme)
      //   }
      // }

      if (scheme.vModel) {
        listeners.input = (event) => {
          console.log(`Input event on ${scheme.vModel}:`, event)
          formModel.value[scheme.vModel] = event
          console.log(event, 'input event');

          config.defaultValue = event
        }

        listeners.change = (event) => {
          console.log(`Change event on ${scheme.vModel}:`, event)
          formModel.value[scheme.vModel] = event
          config.defaultValue = event
        }
      }
      return listeners
    }

    // 重置表单
    const resetForm = () => {
      formConfCopy.value = deepClone(props.formConf)
      formRef.value?.resetFields()
    }

    // 提交表单
    const submitForm = () => {
      formRef.value?.validate((valid) => {
        if (!valid) return false

        const params = {
          formData: formConfCopy.value,
          valData: formModel.value
        }

        emit('submit', params)
        return true
      })
    }

    // 获取数据
    const getData = () => {
      emit('getData', formModel.value)
    }

    // 表单布局组件
    const layouts = {
      colFormItem: (scheme) => {
        try {
          const config = scheme
          console.log(scheme, 'colFormItem');

          const listeners = buildListeners(scheme)

          let labelWidth = config.labelWidth ? `${config.labelWidth}px` : null
          // if (config.showLabel === false) labelWidth = '0'

          return h(ElCol, {
            span: config.span
          }, () => [
            h(ElFormItem, {
              labelWidth,
              prop: scheme.vModel,
              label: config.label || ''
            }, () => h(render, {
              conf: scheme,

            }))
          ])
        } catch (e) {
          console.log(e);
          return null
        }
      },

      rowFormItem: (scheme) => {
        const children = renderChildren(scheme)
        let child = children

        if (scheme.type === 'flex') {
          child = h(ElRow, {
            type: scheme.type,
            justify: scheme.justify,
            align: scheme.align
          }, () => children)
        }

        return h(ElCol, {
          span: scheme.span
        }, () => [
          h(ElRow, {
            gutter: scheme.gutter
          }, () => child)
        ])
      }
    }

    // 渲染子元素
    const renderChildren = (scheme) => {
      const config = scheme
      if (!Array.isArray(config.children)) return null
      return renderFormItem(config.children)
    }

    // 渲染表单项
    const renderFormItem = (elementList) => {
      console.log(elementList, 'renderFormItem');
      try {
        return elementList.map(scheme => {
          const config = scheme
          const layout = layouts[config?.layout]
          console.log(config, scheme, config?.layout, 'kkkkkkkkkkkk');
          if (layout) {
            return layout(scheme)
          }
          // throw new Error(`没有与${config.layout}匹配的layout`)
        })
      } catch (e) {
        console.warn('Error rendering form item:', e)
        return null
      }
    }

    // 渲染表单按钮
    const renderFormBtns = () => {
      return h(ElCol, null, () => [
        h(ElFormItem, {

        }, () => [
          h(ElButton, {
            type: 'primary',
            onClick: submitForm
          }, () => '提交'),
          h(ElButton, {
            onClick: resetForm
          }, () => '重置')
        ])
      ])
    }

    // 初始化表单
    const initForm = () => {
      formModel.value = {}
      formRules.value = {}
      try {
        initFormData(formConfCopy.value.fields, formModel.value)
        buildRules(formConfCopy.value.fields, formRules.value)
      } catch (e) {
        console.log(e, 'initForm error');
      }
    }

    // 执行初始化
    initForm()

    // 监听 formConf 变化
    watch(() => props.formConf, (newVal) => {
      try {
        formConfCopy.value = deepClone(newVal)
        console.log(formConfCopy.value);

        initForm()
      } catch (e) {
        console.warn('Error initializing form:', e)
      }
    }, {
      deep: true
    })

    return {
      formConfCopy,
      formModel,
      formRules,
      formRef,
      resetForm,
      submitForm,
      getData,
      layouts,
      renderFormItem,
      renderFormBtns
    }
  },

  render() {
    const {
      formConfCopy,
      formModel,
      formRules,
      formRef
    } = this
    console.log(formConfCopy, formModel, formRules, 'render');

    return h(ElRow, {
      gutter: formConfCopy.gutter
    }, () => [
      h(ElForm, {

        labelPosition: formConfCopy.labelPosition,
        disabled: formConfCopy.disabled,
        labelWidth: `${formConfCopy.labelWidth}px`,
        ref: formRef,
        model: formModel,
        rules: formRules
      }, () => [
        this.renderFormItem(formConfCopy.fields),
        formConfCopy.formBtns && this.renderFormBtns()
      ])
    ])
  }
})





// renderFrom() {
//     const { formConfCopy } = this

//     return (
//       <el-row gutter={formConfCopy.gutter}>
//         <el-form
//           size={formConfCopy.size}
//           label-position={formConfCopy.labelPosition}
//           disabled={formConfCopy.disabled}
//           label-width={`${formConfCopy.labelWidth}px`}
//           ref={formConfCopy.formRef}
//           model={this[formConfCopy.formModel]}
//           rules={this[formConfCopy.formRules]}
//         >
//           {renderFormItem.call(this, formConfCopy.fields)}
//           {formConfCopy.formBtns && formBtns.call(this)}
//         </el-form>
//       </el-row>
//     )
//   }