// 统一处理后端返回的图片路径，保证前端可访问
// 约定：后端图片静态资源通过 /api/images/** 提供（Vite 会代理 /api 到后端）

export function resolveImageUrl(rawPath) {
  if (!rawPath) return ''

  let p = String(rawPath).trim()
  if (!p) return ''

  // OSS / 外链
  if (/^https?:\/\//i.test(p)) return p

  // 兼容 Windows 路径
  p = p.replace(/\\/g, '/')

  // 已经是 /api 开头（走代理）
  if (p.startsWith('/api/')) return p
  if (p.startsWith('api/')) return `/${p}`

  // 常见存法：images/xxx.jpg 或 /images/xxx.jpg
  if (p.startsWith('/images/')) return `/api${p}`
  if (p.startsWith('images/')) return `/api/${p}`

  // 兜底：若存的是 /xxx.jpg 或 xxx.jpg，则统一挂到 /api/images/
  if (p.startsWith('/')) return `/api/images${p}`
  return `/api/images/${p}`
}

export function toSafeImgSrc(rawPath) {
  const url = resolveImageUrl(rawPath)
  if (!url) return ''
  try {
    // 处理中文/空格等字符
    return encodeURI(url)
  } catch {
    return url
  }
}

