/**
 * 格式化金额
 * @param {number} amount 金额
 * @param {number} decimals 小数位数，默认2
 * @returns {string} 格式化后的金额字符串
 */
export function formatAmount(amount, decimals = 2) {
  if (amount === null || amount === undefined) return '0.00'
  return Number(amount).toFixed(decimals).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

/**
 * 格式化日期为 YYYY-MM-DD
 * @param {Date|string} date 日期对象或字符串
 * @returns {string}
 */
export function formatDate(date) {
  if (!date) return ''
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

/**
 * 格式化日期为 YYYY-MM
 * @param {Date|string} date
 * @returns {string}
 */
export function formatMonth(date) {
  if (!date) return ''
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  return `${year}-${month}`
}

/**
 * 获取今天的日期字符串 YYYY-MM-DD
 * @returns {string}
 */
export function getToday() {
  return formatDate(new Date())
}

/**
 * 获取当前月份字符串 YYYY-MM
 * @returns {string}
 */
export function getCurrentMonth() {
  return formatMonth(new Date())
}

/**
 * 格式化日期为中文显示 M月D日
 * @param {string} dateStr YYYY-MM-DD
 * @returns {string}
 */
export function formatDateCN(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getMonth() + 1}月${d.getDate()}日`
}

/**
 * 格式化月份为中文显示 YYYY年M月
 * @param {string} monthStr YYYY-MM
 * @returns {string}
 */
export function formatMonthCN(monthStr) {
  if (!monthStr) return ''
  const [year, month] = monthStr.split('-')
  return `${year}年${parseInt(month)}月`
}