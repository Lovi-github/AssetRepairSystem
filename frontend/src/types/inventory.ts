export type ComponentType = 'KEYBOARD' | 'MOUSE' | 'MEMORY' | 'DISK' | 'MOTHERBOARD' | 'CPU' | 'GPU' | 'OTHER'
export type InventorySource = 'PURCHASED' | 'RECYCLED'

export interface InventoryItem {
  id: number
  componentType: ComponentType
  brand: string
  model: string
  spec: string
  quantity: number
  source: InventorySource
  sourceAsset?: { id: number; assetCode: string }
  registeredBy: { id: number; realName: string }
  remark?: string
  createdAt: string
  updatedAt: string
}

export interface InventoryCreateForm {
  componentType: ComponentType
  brand: string
  model: string
  spec: string
  quantity: number
  source: InventorySource
  remark?: string
}

export interface InventoryUpdateForm {
  quantity?: number
  spec?: string
  remark?: string
}
