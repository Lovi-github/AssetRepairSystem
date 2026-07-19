export interface RepairItem {
  id: number
  asset: { id: number; assetCode: string }
  faultDescription: string
  repairContent: string
  replacedParts?: string
  repairPerson: string
  repairDate: string
  repairResult: string
  createdAt: string
}

export interface RepairCreateForm {
  assetId: number
  faultDescription: string
  repairContent: string
  replacedParts?: string
  repairPerson: string
  repairDate: string
  repairResult: string
}
