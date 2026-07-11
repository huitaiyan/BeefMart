import axios from "axios"

const service = axios.create({
  baseURL: "http://localhost:9999/api",
  timeout: 30000
})

service.interceptors.request.use(
  config => {
    let token = localStorage.getItem("token")
    const urlPath = config.url
    if (token === "null" || token === "undefined" || token === "") token = null
    if (token && token.startsWith("Bearer ")) token = token.slice(7)
    if (token && !urlPath.includes("/auth/login") && !urlPath.includes("/avatars/") && !urlPath.includes("/file/avatar") && !urlPath.includes("/api/file/avatar")) {
      config.headers.Authorization = `Bearer ${token}`
    }
    if (config.method === "post" && (urlPath.includes("/file/") || urlPath.includes("/api/file/"))) {
      delete config.headers["Content-Type"]
    }
    console.log("请求配置:", config)
    return config
  },
  error => {
    console.error("请求错误:", error)
    return Promise.reject(error)
  }
)

service.interceptors.response.use(
  response => {
    const token = response.headers.authorization
    if (token) {
      localStorage.setItem("token", token.replace("Bearer ", ""))
    }
    if (response.config.url.includes("/auth/login")) {
      return response
    }
    if (response.data && response.data.body) {
      return response.data.body
    }
    return response.data
  },
  error => {
    if (error.response && error.response.status === 401) {
      localStorage.removeItem("token")
      const publicPaths = ["/product/", "/products", "/", "/login", "/register", "/forgot-password"]
      const currentPath = window.location.pathname
      const isPublicPage = publicPaths.some(p => currentPath.startsWith(p))
      if (isPublicPage) {
        console.log("公开页面的401，不跳转:", error.config.url)
      } else {
        if (window.$message) window.$message.warning("请先登录")
        window.location.href = "/login?redirect=" + encodeURIComponent(currentPath)
      }
    }
    // 429 限流处理
    if (error.response && error.response.status === 429) {
      const msg = (error.response.data && error.response.data.message) || "请求过于频繁，请稍后再试"
      if (window.$message) window.$message.warning(msg)
    }
    console.error("响应错误:", error)
    return Promise.reject(error)
  }
)

export default service
