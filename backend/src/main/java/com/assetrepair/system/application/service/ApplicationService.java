package com.assetrepair.system.application.service;

import com.assetrepair.system.application.dto.*;
import com.assetrepair.system.application.entity.Application;
import com.assetrepair.system.application.repository.ApplicationRepository;
import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.asset.repository.AssetRepository;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.auth.repository.UserRepository;
import com.assetrepair.system.common.BusinessException;
import com.assetrepair.system.common.enums.ApplicationStatus;
import com.assetrepair.system.common.enums.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final AssetRepository assetRepository;

    @Transactional
    public ApplicationResponse create(ApplicationCreateRequest request, Long currentUserId) {
        User applicant = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        Application application = Application.builder()
                .applicant(applicant)
                .brandRequested(request.getBrandRequested())
                .specRequested(request.getSpecRequested())
                .reason(request.getReason())
                .build();

        if (applicant.getRole() == UserRole.IT_ADMIN || "信息部".equals(applicant.getDepartment())) {
            // IT管理员或信息部成员申请资产无需审批，直接进入执行中状态
            application.setStatus(ApplicationStatus.EXECUTING);
            application.setApprover(applicant);
            application.setApproveDate(java.time.LocalDateTime.now());
            application.setApproveComment("信息部成员申请，自动通过");
        } else if (applicant.getRole() == UserRole.EMPLOYEE) {
            // 普通员工必须选择本部门领导作为审批人
            if (request.getApproverId() == null) {
                throw new BusinessException("请选择审批人");
            }
            User approver = userRepository.findById(request.getApproverId())
                    .orElseThrow(() -> new BusinessException("审批人不存在"));
            if (approver.getRole() != UserRole.DEPT_LEADER) {
                throw new BusinessException("审批人必须是部门领导");
            }
            if (!java.util.Objects.equals(applicant.getDepartment(), approver.getDepartment())) {
                throw new BusinessException("审批人必须与您同属一个部门");
            }
            application.setStatus(ApplicationStatus.PENDING);
            application.setApprover(approver);
        } else if (applicant.getRole() == UserRole.DEPT_LEADER) {
            // 部门领导必须选择IT管理员作为审批人
            if (request.getApproverId() == null) {
                throw new BusinessException("请选择审批人");
            }
            User approver = userRepository.findById(request.getApproverId())
                    .orElseThrow(() -> new BusinessException("审批人不存在"));
            if (approver.getRole() != UserRole.IT_ADMIN) {
                throw new BusinessException("部门领导申请需选择IT管理员审批");
            }
            application.setStatus(ApplicationStatus.PENDING);
            application.setApprover(approver);
        }

        application = applicationRepository.save(application);
        return toResponse(application);
    }

    public Page<ApplicationResponse> getMyApplications(Long userId, String status, Pageable pageable) {
        userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        Page<Application> applications;
        if (StringUtils.hasText(status)) {
            ApplicationStatus appStatus;
            try {
                appStatus = ApplicationStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BusinessException("无效的状态: " + status);
            }
            applications = applicationRepository.findByApplicantIdAndStatus(userId, appStatus, pageable);
        } else {
            applications = applicationRepository.findByApplicantId(userId, pageable);
        }

        return applications.map(this::toResponse);
    }

    public List<ApplicationResponse> getPendingByDept(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        List<Application> applications;
        if (user.getRole() == UserRole.IT_ADMIN || "信息部".equals(user.getDepartment())) {
            // IT_ADMIN or IT department members see all pending applications across all departments
            applications = applicationRepository
                    .findByStatus(ApplicationStatus.PENDING, Pageable.unpaged())
                    .getContent();
        } else if (user.getRole() == UserRole.DEPT_LEADER) {
            // DEPT_LEADER sees only their own department's pending applications
            applications = applicationRepository
                    .findByStatusAndApplicant_Department(ApplicationStatus.PENDING, user.getDepartment());
        } else {
            // EMPLOYEE role returns empty list (no permission to see pending)
            applications = List.of();
        }

        return applications.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ApplicationResponse approve(Long id, ApproveRequest request, Long approverId) {
        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        if (approver.getRole() != UserRole.DEPT_LEADER && approver.getRole() != UserRole.IT_ADMIN) {
            throw new BusinessException(403, "无权限执行此操作");
        }

        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("申请不存在"));

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new BusinessException("该申请当前状态不可审批");
        }

        if (Boolean.TRUE.equals(request.getApproved())) {
            application.setStatus(ApplicationStatus.EXECUTING);
            application.setApprover(approver);
            application.setApproveComment(request.getComment());
            application.setApproveDate(LocalDateTime.now());
        } else {
            if (!StringUtils.hasText(request.getComment())) {
                throw new BusinessException("驳回时必须填写审批意见");
            }
            application.setStatus(ApplicationStatus.REJECTED);
            application.setApprover(approver);
            application.setApproveComment(request.getComment());
            application.setApproveDate(LocalDateTime.now());
        }

        application = applicationRepository.save(application);
        return toResponse(application);
    }

    @Transactional
    public ApplicationResponse execute(Long id, ExecuteRequest request, Long itUserId) {
        User itHandler = userRepository.findById(itUserId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        if (itHandler.getRole() != UserRole.IT_ADMIN) {
            throw new BusinessException(403, "无权限执行此操作");
        }

        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("申请不存在"));

        if (application.getStatus() != ApplicationStatus.EXECUTING) {
            throw new BusinessException("该申请当前状态不可执行");
        }

        Asset asset = assetRepository.findById(request.getAssetId())
                .orElseThrow(() -> new BusinessException("资产不存在"));

        application.setStatus(ApplicationStatus.COMPLETED);
        application.setItHandler(itHandler);
        application.setExecuteDate(LocalDateTime.now());
        application.setResultedAsset(asset);

        application = applicationRepository.save(application);
        return toResponse(application);
    }

    private ApplicationResponse toResponse(Application application) {
        ApplicationResponse.ApplicationResponseBuilder builder = ApplicationResponse.builder()
                .id(application.getId())
                .applicant(new ApplicationResponse.UserInfo(
                        application.getApplicant().getId(),
                        application.getApplicant().getRealName()))
                .brandRequested(application.getBrandRequested())
                .specRequested(application.getSpecRequested())
                .reason(application.getReason())
                .status(application.getStatus())
                .createdAt(application.getCreatedAt());

        if (application.getApprover() != null) {
            builder.approver(new ApplicationResponse.UserInfo(
                    application.getApprover().getId(),
                    application.getApprover().getRealName()));
        }
        builder.approveComment(application.getApproveComment());
        builder.approveDate(application.getApproveDate());

        if (application.getItHandler() != null) {
            builder.itHandler(new ApplicationResponse.UserInfo(
                    application.getItHandler().getId(),
                    application.getItHandler().getRealName()));
        }
        builder.executeDate(application.getExecuteDate());

        if (application.getResultedAsset() != null) {
            builder.resultedAsset(new ApplicationResponse.AssetInfo(
                    application.getResultedAsset().getId(),
                    application.getResultedAsset().getAssetCode()));
        }

        return builder.build();
    }
}
