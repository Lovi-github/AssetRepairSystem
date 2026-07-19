export type AllocationType = 'ASSIGN' | 'RETURN' | 'RECLAIM'

export interface AllocationItem {
  id: number
  asset: { id: number; assetCode: string; brand: string; model: string }
  user: { id: number; realName: string }
  type: AllocationType
  operationDate: string
  signImage?: string
  handler: { id: number; realName: string }
  remark?: string
  createdAt: string
}

export interface AssignForm {
  assetId: number
  userId: number
  assignDate: string
  signImage?: string
}

export interface ReturnForm {
  assetId: number
  returnDate: string
  remark?: string
}
