/// <reference types="vite/client" />

declare module 'element-plus/dist/locale/zh-cn.mjs' {
  const zhCn: any
  export default zhCn
}

declare module 'nprogress' {
  const NProgress: {
    start: () => void
    done: () => void
    configure: (options: any) => void
    [key: string]: any
  }
  export default NProgress
}
