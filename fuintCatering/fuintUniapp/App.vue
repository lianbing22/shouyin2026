<script>
  export default {

    /**
     * 全局变量
     */
    globalData: {

    },

    /**
     * 初始化完成时触发
     */
    onLaunch(options) {
      // 小程序主动更新
      this.updateManager()
      this.cacheGrowthParams(options)
    },

    methods: {
      /**
       * 缓存增长归因参数
       */
      cacheGrowthParams(options = {}) {
        const query = this.parseLaunchQuery(options)
        const growthKeys = ['spm', 'activityId', 'channelCode', 'scene', 'shareId']
        const attribution = {}

        growthKeys.forEach(key => {
          if (query[key]) {
            attribution[key] = query[key]
            uni.setStorageSync(key, query[key])
          }
        })

        // 保持原有分享推荐人逻辑。新版 spm 可能是 activity.channel.userId。
        const shareId = query.shareId || this.getShareIdFromSpm(query.spm)
        if (shareId) {
          uni.setStorageSync('shareId', shareId)
          attribution.shareId = shareId
        }

        if (Object.keys(attribution).length) {
          attribution.lastVisitTime = new Date().getTime()
          uni.setStorageSync('growthAttribution', attribution)
        }
      },

      /**
       * 解析启动参数和小程序码 scene
       */
      parseLaunchQuery(options = {}) {
        const query = {
          ...(options.query || {})
        }
        if (!query.scene) {
          return query
        }

        let scene = query.scene
        try {
          scene = decodeURIComponent(query.scene)
        } catch (e) {
          scene = query.scene
        }
        query.scene = scene
        scene.split('&').forEach(item => {
          const pair = item.split('=')
          if (pair.length === 2 && pair[0] && pair[1]) {
            query[pair[0]] = pair[1]
          }
        })
        return query
      },

      getShareIdFromSpm(spm) {
        if (!spm) {
          return ''
        }
        const parts = String(spm).split('.')
        return parts[parts.length - 1]
      },

      /**
       * 小程序主动更新
       */
      updateManager() {
        const updateManager = uni.getUpdateManager();
        updateManager.onCheckForUpdate(res => {
          // 请求完新版本信息的回调
          // console.log(res.hasUpdate)
        })
        updateManager.onUpdateReady(() => {
          uni.showModal({
            title: '更新提示',
            content: '新版本已经准备好，即将重启应用',
            showCancel: false,
            success(res) {
              if (res.confirm) {
                // 新的版本已经下载好，调用 applyUpdate 应用新版本并重启
                updateManager.applyUpdate()
              }
            }
          })
        })
        updateManager.onUpdateFailed(() => {
          // 新的版本下载失败
          uni.showModal({
            title: '更新提示',
            content: '新版本下载失败',
            showCancel: false
          })
        })
      }
    }

  }
</script>

<style lang="scss">
  /* 引入uView库样式 */
  @import "uview-ui/index.scss";
</style>

<style>
  /* 项目基础样式 */
  @import "./app.scss";
</style>
