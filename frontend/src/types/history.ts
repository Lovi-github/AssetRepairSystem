export type ChangeType = 'STOCK_IN' | 'ASSIGN' | 'RETURN' | 'REPLACEMENT' | 'REPAIR' | 'SCRAPPED' | 'INFO_UPDATE'

export interface ChangeHistoryItem {
  id: number
  assetId: number
  changeType: ChangeType
  changeContent: string
  operator: { id: number; realName: string }
  operationTime: string
}
