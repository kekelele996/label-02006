export const formatDate = (date, format = 'YYYY-MM-DD') => {
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  
  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
}

export const getToday = () => formatDate(new Date())

export const getMonthRange = (date = new Date()) => {
  const d = new Date(date)
  const year = d.getFullYear()
  const month = d.getMonth()
  
  const startDate = new Date(year, month, 1)
  const endDate = new Date(year, month + 1, 0)
  
  return {
    startDate: formatDate(startDate),
    endDate: formatDate(endDate)
  }
}

export const getWeekRange = (date = new Date()) => {
  const d = new Date(date)
  const day = d.getDay() || 7
  
  const startDate = new Date(d)
  startDate.setDate(d.getDate() - day + 1)
  
  const endDate = new Date(d)
  endDate.setDate(d.getDate() + (7 - day))
  
  return {
    startDate: formatDate(startDate),
    endDate: formatDate(endDate)
  }
}

export const getYearRange = (date = new Date()) => {
  const year = new Date(date).getFullYear()
  return {
    startDate: `${year}-01-01`,
    endDate: `${year}-12-31`
  }
}

export const formatMonth = (date) => {
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  return `${year}-${month}`
}

export const addMonths = (date, months) => {
  const d = new Date(date)
  d.setMonth(d.getMonth() + months)
  return d
}
