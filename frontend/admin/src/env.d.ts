/// <reference types="vite/client" />

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<{}, {}, any>
  export default component
}

// 自定义环境变量类型
interface ImportMetaEnv {
  readonly VITE_API_BASE_URL: string
  readonly VITE_APP_TITLE: string
  readonly VITE_COS_BUCKET: string
  readonly VITE_COS_REGION: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}
