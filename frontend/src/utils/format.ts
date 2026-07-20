export function formatDate(date: string | Date): string {
  if (!date) return ''
  const d = typeof date === 'string' ? new Date(date) : date
  if (isNaN(d.getTime())) return ''
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}

export function formatDateTime(date: string | Date): string {
  if (!date) return ''
  const d = typeof date === 'string' ? new Date(date) : date
  if (isNaN(d.getTime())) return ''
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  const s = String(d.getSeconds()).padStart(2, '0')
  return `${y}-${m}-${day} ${h}:${min}:${s}`
}

export function assetStatusLabel(status: string): string {
  const map: Record<string, string> = {
    IN_STOCK: '在库',
    ASSIGNED: '已领用',
    PENDING_RECLAIM: '待回收',
    SCRAPPED: '已报废',
  }
  return map[status] || status
}

export function applicationStatusLabel(status: string): string {
  const map: Record<string, string> = {
    PENDING: '待审批',
    EXECUTING: '执行中',
    COMPLETED: '已完成',
    REJECTED: '已驳回',
  }
  return map[status] || status
}

export function roleLabel(role: string): string {
  const map: Record<string, string> = {
    IT_ADMIN: 'IT管理员',
    DEPT_LEADER: '部门领导',
    EMPLOYEE: '普通员工',
  }
  return map[role] || role
}

export function changeTypeLabel(type: string): string {
  const map: Record<string, string> = {
    STOCK_IN: '入库',
    ASSIGN: '发放',
    RETURN: '归还',
    REPLACEMENT: '部件替换',
    REPAIR: '维修',
    SCRAPPED: '报废',
    INFO_UPDATE: '信息变更',
  }
  return map[type] || type
}

export function componentTypeLabel(type: string): string {
  const map: Record<string, string> = {
    KEYBOARD: '键盘',
    MOUSE: '鼠标',
    MEMORY: '内存',
    DISK: '硬盘',
    MOTHERBOARD: '主板',
    CPU: 'CPU',
    GPU: '显卡',
    OTHER: '其他',
  }
  return map[type] || type
}

export function inventorySourceLabel(source: string): string {
  const map: Record<string, string> = {
    PURCHASED: '采购入库',
    RECYCLED: '回收入库',
  }
  return map[source] || source
}

export function assetTypeLabel(type: string): string {
  const map: Record<string, string> = {
    DESKTOP: '台式机',
    LAPTOP: '笔记本',
    MONITOR: '显示器',
    KEYBOARD: '键盘',
    MOUSE: '鼠标',
  }
  return map[type] || type
}
