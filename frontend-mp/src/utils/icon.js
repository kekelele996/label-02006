// 分类图标emoji映射
const categoryEmojiMap = {
  'icon-food': '🍔',
  'icon-traffic': '🚗',
  'icon-shopping': '🛒',
  'icon-entertainment': '🎮',
  'icon-house': '🏠',
  'icon-medical': '💊',
  'icon-education': '📚',
  'icon-phone': '📱',
  'icon-salary': '💰',
  'icon-bonus': '🎁',
  'icon-finance': '📈',
  'icon-parttime': '💼',
  'icon-redpacket': '🧧',
  'icon-other': '📝',
  'icon-default': '📌'
}

export const getCategoryEmoji = (icon) => {
  return categoryEmojiMap[icon] || '📌'
}

export const iconList = Object.keys(categoryEmojiMap)

export default categoryEmojiMap
