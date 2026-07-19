/** 资产类型 */
export type AssetType = 'DESKTOP' | 'LAPTOP' | 'MONITOR' | 'KEYBOARD' | 'MOUSE'

/** 资产状态 */
export type AssetStatus = 'IN_STOCK' | 'ASSIGNED' | 'PENDING_RECLAIM' | 'SCRAPPED'

/** 签字状态 */
export type SignStatus = 'SIGNED' | 'UNSIGNED'

/** 资产列表项 */
export interface AssetListItem {
  id: number
  assetCode: string
  assetType: AssetType
  brand: string
  model: string
  currentUserName?: string
  registeredByName?: string
  assignDate?: string
  warrantyEndDate?: string
  status: AssetStatus
  department: string
  signStatus: SignStatus
  createdAt: string
}

/** 资产详情 */
export interface AssetDetail extends AssetListItem {
  specCpu?: string
  specMemory?: string
  specDisk?: string
  specMotherboard?: string
  specGpu?: string
  productionDate?: string
  signImage?: string
  remark?: string
  currentUser?: { id: number; realName: string; department: string }
  registeredBy?: { id: number; realName: string }
  registeredDate?: string
  updatedAt: string
}

/** 资产创建/编辑表单 */
export interface AssetForm {
  assetType: AssetType
  brand: string
  model: string
  productionDate?: string
  warrantyEndDate?: string
  specCpu?: string
  specMemory?: string
  specDisk?: string
  specMotherboard?: string
  specGpu?: string
  department: string
  remark?: string
}
