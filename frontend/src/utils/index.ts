export function formatDate(dateStr: string): string {
  if (!dateStr) return '-'
  const d = new Date(dateStr)
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  return `${y}-${m}-${day} ${h}:${min}`
}

export const cardTypeMap: Record<string, string> = {
  MONTH: '月卡',
  QUARTER: '季卡',
  YEAR: '年卡',
  TIME: '次卡',
}

export const genderMap: Record<string, string> = {
  MALE: '男',
  FEMALE: '女',
}

export const equipmentStatusMap: Record<string, string> = {
  NORMAL: '正常',
  REPAIR: '维修',
  SCRAP: '报废',
}

export const enrollmentStatusMap: Record<string, string> = {
  ENROLLED: '已报名',
  CANCELLED: '已取消',
  COMPLETED: '已完成',
}
