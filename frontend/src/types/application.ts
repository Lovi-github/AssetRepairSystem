/** 申请状态 */
export type ApplicationStatus = 'PENDING' | 'EXECUTING' | 'COMPLETED' | 'REJECTED'

/** 申请列表项 */
export interface ApplicationItem {
  id: number
  applicant: { id: number; realName: string; department: string }
  brandRequested: string
  specRequested: string
  reason: string
  status: ApplicationStatus
  approver?: { id: number; realName: string }
  approveComment?: string
  approveDate?: string
  itHandler?: { id: number; realName: string }
  executeDate?: string
  resultedAsset?: { id: number; assetCode: string }
  createdAt: string
  updatedAt: string
}

/** 创建申请表 */
export interface ApplicationCreateForm {
  brandRequested: string
  specRequested: string
  reason: string
  /** 审批人ID：普通员工选本部门领导，部门领导选IT管理员，IT管理员可不填 */
  approverId?: number
}

/** 审批表单 */
export interface ApproveForm {
  approved: boolean
  comment?: string
}
