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
    const formConfCopy = ref(deepClone(props.formConf))
    const formModel = ref({})
    const formRules = ref({})
    const formRef = ref(null)

    // 初始化表单数据
    const initFormData = (componentList, formData) => {
      componentList.forEach(cur => {
        buildOptionMethod(cur)
        const config = cur.__config__

        if (cur.__vModel__) {
          formData[cur.__vModel__] = config.defaultValue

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
            formData[cur.__vModel__] = fileList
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

        if (config.children) {
          initFormData(config.children, formData)
        }
      })
    }

    // 特殊处理的 Option
    const buildOptionMethod = (scheme) => {
      const config = scheme.__config__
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
        const config = cur.__config__
        if (Array.isArray(config.regList)) {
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

          rules[cur.__vModel__] = config.regList.map(item => {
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

        if (config.children) {
          buildRules(config.children, rules)
        }
      })
    }

    // 设置表单值
    const setValue = (event, config, scheme) => {
      config.defaultValue = event
      formModel.value[scheme.__vModel__] = event
    }

    // 构建事件监听器
    const buildListeners = (scheme) => {
      const config = scheme.__config__
      const methods = formConfCopy.value.__methods__ || {}
      const listeners = {}

      // 给__methods__中的方法绑定this和event
      Object.keys(methods).forEach(key => {
        listeners[key] = (event) => methods[key].call(this, event)
      })

      // 响应 render.js 中的 vModel $emit('input', val)
      listeners.input = (event) => setValue(event, config, scheme)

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
        const config = scheme.__config__
        const listeners = buildListeners(scheme)

        let labelWidth = config.labelWidth ? `${config.labelWidth}px` : null
        if (config.showLabel === false) labelWidth = '0'

        return h(ElCol, {
          span: config.span
        }, () => [
          h(ElFormItem, {
            labelWidth,
            prop: scheme.__vModel__,
            label: config.showLabel ? config.label : ''
          }, () => h(render, {
            conf: scheme,
            on: listeners
          }))
        ])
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
      const config = scheme.__config__
      if (!Array.isArray(config.children)) return null
      return renderFormItem(config.children)
    }

    // 渲染表单项
    const renderFormItem = (elementList) => {
      return elementList.map(scheme => {
        const config = scheme.__config__
        const layout = layouts[config.layout]

        if (layout) {
          return layout(scheme)
        }
        throw new Error(`没有与${config.layout}匹配的layout`)
      })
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
      initFormData(formConfCopy.value.fields, formModel.value)
      buildRules(formConfCopy.value.fields, formRules.value)
    }

    // 执行初始化
    initForm()

    // 监听 formConf 变化
    watch(() => props.formConf, (newVal) => {
      formConfCopy.value = deepClone(newVal)
      initForm()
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
      formRules
    } = this

    return h(ElRow, {
      gutter: formConfCopy.gutter
    }, () => [
      h(ElForm, {

        labelPosition: formConfCopy.labelPosition,
        disabled: formConfCopy.disabled,
        labelWidth: `${formConfCopy.labelWidth}px`,
        ref: 'formRef',
        model: formModel,
        rules: formRules
      }, () => [
        this.renderFormItem(formConfCopy.fields),
        formConfCopy.formBtns && this.renderFormBtns()
      ])
    ])
  }
})