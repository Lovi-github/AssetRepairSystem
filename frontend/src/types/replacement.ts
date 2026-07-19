export type DisposalType = 'SCRAPPED' | 'RECYCLED'

export interface ReplacementItem {
  id: number
  asset: { id: number; assetCode: string }
  oldComponent: string
  newComponent: string
  disposal: DisposalType
  inventoryItem?: { id: number; componentType: string }
  operator: { id: number; realName: string }
  operationTime: string
  remark?: string
  createdAt: string
}

export interface ReplacementCreateForm {
  assetId: number
  oldComponent: string
  newComponent: string
  disposal: DisposalType
  remark?: string
}
