package com.jsubsidy.service;

import com.jsubsidy.dto.*;
import com.jsubsidy.entity.*;
import com.jsubsidy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationService {
    private final ApplicationRepository applicationRepository;
    private final ApplicationEmployeeRepository employeeRepository;
    private final ApplicationFlowRepository flowRepository;
    private final ConditionCheckResultRepository checkResultRepository;
    private final SubsidyPolicyRepository policyRepository;
    private final EmployerService employerService;
    private final PolicyService policyService;
    private final JobCategoryRepository jobCategoryRepository;

    @Transactional
    public ApplicationDetailDTO submit(ApplicationSubmitDTO dto) {
        Employer employer = employerService.findById(dto.getEmployerId());
        SubsidyPolicy policy = policyService.findById(dto.getPolicyId());

        if (applicationRepository.existsByEmployerIdAndPolicyIdAndPeriod(dto.getEmployerId(), dto.getPolicyId(), dto.getPeriod())) {
            throw new RuntimeException("该单位同一政策同一周期已申报，不可重复申报");
        }

        List<String> idCards = dto.getEmployees().stream()
                .map(EmployeeInfoDTO::getIdCard)
                .toList();
        validateDuplicateIdCardsInSubmission(idCards);
        validateDuplicateEmployeesAcrossApplications(idCards, dto.getPeriod(), -1L);

        List<ApplicationEmployee> employees = dto.getEmployees().stream().map(e -> {
            ApplicationEmployee ae = ApplicationEmployee.builder()
                    .employeeName(e.getEmployeeName())
                    .idCard(e.getIdCard())
                    .insuredMonths(e.getInsuredMonths())
                    .onJobMonths(e.getOnJobMonths())
                    .isNewHire(e.getIsNewHire() != null ? e.getIsNewHire() : false)
                    .build();
            if (e.getJobCategoryId() != null) {
                ae.setJobCategory(jobCategoryRepository.findById(e.getJobCategoryId()).orElse(null));
            }
            return ae;
        }).collect(Collectors.toList());

        Application application = Application.builder()
                .employer(employer)
                .policy(policy)
                .period(dto.getPeriod())
                .status(ApplicationStatus.SUBMITTED)
                .createTime(LocalDateTime.now())
                .build();

        employees.forEach(e -> e.setApplication(application));
        application.setEmployees(employees);

        List<ConditionCheckResult> checkResults = verifyConditions(application, policy, employer, employees);
        checkResults.forEach(r -> r.setApplication(application));
        application.setCheckResults(checkResults);

        String mutualExclusionError = checkMutualExclusion(idCards, dto.getPeriod(), policy, -1L);
        if (mutualExclusionError != null) {
            throw new RuntimeException("互斥校验失败: " + mutualExclusionError);
        }

        boolean allPassed = checkResults.stream().allMatch(ConditionCheckResult::getPassed);
        if (allPassed) {
            BigDecimal totalAmount = calculateSubsidy(policy, employees);
            application.setTotalAmount(totalAmount);
        } else {
            application.setTotalAmount(BigDecimal.ZERO);
            StringBuilder reason = new StringBuilder();
            checkResults.stream()
                    .filter(r -> !r.getPassed())
                    .forEach(r -> reason.append(r.getConditionName())
                            .append(": 需≥").append(r.getThresholdValue())
                            .append(", 实际").append(r.getActualValue())
                            .append("; "));
            application.setRejectReason(reason.toString());
        }

        Application saved = applicationRepository.save(application);

        ApplicationFlow flow = ApplicationFlow.builder()
                .application(saved)
                .fromStatus(ApplicationStatus.SUBMITTED)
                .toStatus(ApplicationStatus.SUBMITTED)
                .operator("系统")
                .comment("申报提交")
                .createTime(LocalDateTime.now())
                .build();
        flowRepository.save(flow);

        return toDetailDTO(saved);
    }

    private void validateDuplicateIdCardsInSubmission(List<String> idCards) {
        Set<String> seen = new HashSet<>();
        List<String> duplicates = new ArrayList<>();
        for (String idCard : idCards) {
            if (!seen.add(idCard)) {
                duplicates.add(idCard);
            }
        }
        if (!duplicates.isEmpty()) {
            throw new RuntimeException("同一申报中存在重复身份证号: " + String.join(", ", duplicates));
        }
    }

    private void validateDuplicateEmployeesAcrossApplications(List<String> idCards, String period, Long excludeApplicationId) {
        List<ApplicationEmployee> existing;
        if (excludeApplicationId > 0) {
            existing = employeeRepository.findDuplicateEmployees(idCards, period, ApplicationStatus.REJECTED, excludeApplicationId);
        } else {
            existing = employeeRepository.findDuplicateEmployeesForNewApplication(idCards, period, ApplicationStatus.REJECTED);
        }

        if (!existing.isEmpty()) {
            Map<String, List<ApplicationEmployee>> grouped = existing.stream()
                    .collect(Collectors.groupingBy(ApplicationEmployee::getIdCard));
            List<String> details = new ArrayList<>();
            for (Map.Entry<String, List<ApplicationEmployee>> entry : grouped.entrySet()) {
                ApplicationEmployee first = entry.getValue().get(0);
                String employerName = first.getApplication().getEmployer().getName();
                String policyName = first.getApplication().getPolicy().getName();
                details.add(entry.getKey() + "(已在" + employerName + "-" + policyName + "中申报)");
            }
            throw new RuntimeException("以下员工在同期已存在有效申报，不可重复领取: " + String.join("; ", details));
        }
    }

    private String checkMutualExclusion(List<String> idCards, String period, SubsidyPolicy currentPolicy, Long excludeApplicationId) {
        if (currentPolicy.getMutualExclusionGroup() == null || currentPolicy.getMutualExclusionGroup().isBlank()) {
            return null;
        }

        List<SubsidyPolicy> conflictingPolicies = policyRepository
                .findByMutualExclusionGroupAndActiveTrue(currentPolicy.getMutualExclusionGroup())
                .stream()
                .filter(p -> !p.getId().equals(currentPolicy.getId()))
                .toList();

        if (conflictingPolicies.isEmpty()) {
            return null;
        }

        List<Long> conflictingPolicyIds = conflictingPolicies.stream()
                .map(SubsidyPolicy::getId)
                .toList();

        List<Application> conflictingApps = applicationRepository.findAll().stream()
                .filter(a -> conflictingPolicyIds.contains(a.getPolicy().getId())
                        && a.getPeriod().equals(period)
                        && a.getStatus() != ApplicationStatus.REJECTED
                        && !a.getId().equals(excludeApplicationId))
                .toList();

        for (Application conflict : conflictingApps) {
            List<String> conflictIdCards = employeeRepository.findIdCardsByApplicationId(conflict.getId());
            Set<String> overlap = new HashSet<>(idCards);
            overlap.retainAll(conflictIdCards);
            if (!overlap.isEmpty()) {
                return overlap.size() + "名员工(" + String.join(",", overlap) + ")已在互斥政策「"
                        + conflict.getPolicy().getName() + "」中被" + conflict.getEmployer().getName()
                        + "申报，同一互斥组内不可重复享受";
            }
        }
        return null;
    }

    private List<ConditionCheckResult> verifyConditions(Application application, SubsidyPolicy policy, Employer employer, List<ApplicationEmployee> employees) {
        List<ConditionCheckResult> results = new ArrayList<>();
        for (PolicyCondition condition : policy.getConditions()) {
            BigDecimal actualValue = resolveActualValue(condition, employer, employees);
            boolean passed = actualValue.compareTo(condition.getThresholdValue()) >= 0;
            String remark = passed ? "达标" : "未达标，差" + condition.getThresholdValue().subtract(actualValue);
            results.add(ConditionCheckResult.builder()
                    .conditionType(condition.getConditionType())
                    .conditionName(condition.getConditionName())
                    .thresholdValue(condition.getThresholdValue())
                    .actualValue(actualValue)
                    .passed(passed)
                    .remark(remark)
                    .build());
        }
        return results;
    }

    private BigDecimal resolveActualValue(PolicyCondition condition, Employer employer, List<ApplicationEmployee> employees) {
        return switch (condition.getConditionType()) {
            case INSURED_COUNT -> new BigDecimal(employer.getInsuredCount());
            case EMPLOYMENT_DURATION -> {
                double avg = employees.stream()
                        .mapToInt(ApplicationEmployee::getOnJobMonths)
                        .average()
                        .orElse(0);
                yield BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP);
            }
            case NEW_POSITIONS -> {
                long count = employees.stream().filter(ApplicationEmployee::getIsNewHire).count();
                yield new BigDecimal(count);
            }
            case TRAINING_PARTICIPANTS -> new BigDecimal(employees.size());
        };
    }

    private BigDecimal calculateSubsidy(SubsidyPolicy policy, List<ApplicationEmployee> employees) {
        if (policy.getStandards().isEmpty()) {
            return BigDecimal.ZERO;
        }
        SubsidyStandard standard = policy.getStandards().get(0);
        BigDecimal perPerson = standard.getAmountPerPerson();

        long count = switch (policy.getType()) {
            case ABSORB -> employees.stream().filter(ApplicationEmployee::getIsNewHire).count();
            case STABILITY -> employees.size();
            case TRAINING -> employees.size();
        };

        BigDecimal total = perPerson.multiply(BigDecimal.valueOf(count));
        if (standard.getMaxValue() != null && total.compareTo(standard.getMaxValue()) > 0) {
            total = standard.getMaxValue();
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional
    public ApplicationDetailDTO firstReviewPass(Long applicationId, String operator, String comment) {
        Application app = findById(applicationId);
        validateStatus(app, ApplicationStatus.SUBMITTED);
        return advanceStatus(app, ApplicationStatus.FIRST_REVIEW, operator, comment);
    }

    @Transactional
    public ApplicationDetailDTO reReviewPass(Long applicationId, String operator, String comment) {
        Application app = findById(applicationId);
        validateStatus(app, ApplicationStatus.FIRST_REVIEW);
        return advanceStatus(app, ApplicationStatus.REVIEW, operator, comment);
    }

    @Transactional
    public ApplicationDetailDTO approve(Long applicationId, String operator, String comment) {
        Application app = findById(applicationId);
        validateStatus(app, ApplicationStatus.REVIEW);

        List<String> idCards = app.getEmployees().stream()
                .map(ApplicationEmployee::getIdCard)
                .toList();
        String mutualExclusionError = checkMutualExclusion(idCards, app.getPeriod(), app.getPolicy(), app.getId());
        if (mutualExclusionError != null) {
            throw new RuntimeException("审批阶段互斥校验失败: " + mutualExclusionError);
        }

        return advanceStatus(app, ApplicationStatus.PENDING_DISBURSEMENT, operator, comment);
    }

    @Transactional
    public ApplicationDetailDTO disburse(Long applicationId, String operator, String comment) {
        Application app = findById(applicationId);
        validateStatus(app, ApplicationStatus.PENDING_DISBURSEMENT);
        return advanceStatus(app, ApplicationStatus.DISBURSED, operator, comment);
    }

    @Transactional
    public ApplicationDetailDTO reject(Long applicationId, String operator, String rejectReason) {
        Application app = findById(applicationId);
        if (app.getStatus() != ApplicationStatus.FIRST_REVIEW && app.getStatus() != ApplicationStatus.REVIEW) {
            throw new RuntimeException("当前状态不允许驳回: " + app.getStatus());
        }
        app.setRejectReason(rejectReason);
        return advanceStatus(app, ApplicationStatus.REJECTED, operator, rejectReason);
    }

    @Transactional
    public ApplicationDetailDTO correctAndResubmit(Long applicationId, List<EmployeeInfoDTO> updatedEmployees) {
        Application app = findById(applicationId);
        if (app.getStatus() != ApplicationStatus.REJECTED) {
            throw new RuntimeException("只有驳回状态的申报才能补正");
        }

        List<String> idCards = updatedEmployees.stream()
                .map(EmployeeInfoDTO::getIdCard)
                .toList();
        validateDuplicateIdCardsInSubmission(idCards);
        validateDuplicateEmployeesAcrossApplications(idCards, app.getPeriod(), app.getId());

        String mutualExclusionError = checkMutualExclusion(idCards, app.getPeriod(), app.getPolicy(), app.getId());
        if (mutualExclusionError != null) {
            throw new RuntimeException("互斥校验失败: " + mutualExclusionError);
        }

        app.getEmployees().clear();
        app.getCheckResults().clear();

        List<ApplicationEmployee> newEmployees = updatedEmployees.stream().map(e -> {
            ApplicationEmployee ae = ApplicationEmployee.builder()
                    .employeeName(e.getEmployeeName())
                    .idCard(e.getIdCard())
                    .insuredMonths(e.getInsuredMonths())
                    .onJobMonths(e.getOnJobMonths())
                    .isNewHire(e.getIsNewHire() != null ? e.getIsNewHire() : false)
                    .application(app)
                    .build();
            if (e.getJobCategoryId() != null) {
                ae.setJobCategory(jobCategoryRepository.findById(e.getJobCategoryId()).orElse(null));
            }
            return ae;
        }).collect(Collectors.toList());
        app.getEmployees().addAll(newEmployees);

        List<ConditionCheckResult> checkResults = verifyConditions(app, app.getPolicy(), app.getEmployer(), newEmployees);
        checkResults.forEach(r -> r.setApplication(app));
        app.getCheckResults().addAll(checkResults);

        boolean allPassed = checkResults.stream().allMatch(ConditionCheckResult::getPassed);
        if (allPassed) {
            BigDecimal totalAmount = calculateSubsidy(app.getPolicy(), newEmployees);
            app.setTotalAmount(totalAmount);
            app.setRejectReason(null);
        } else {
            app.setTotalAmount(BigDecimal.ZERO);
            StringBuilder reason = new StringBuilder();
            checkResults.stream()
                    .filter(r -> !r.getPassed())
                    .forEach(r -> reason.append(r.getConditionName())
                            .append(": 需≥").append(r.getThresholdValue())
                            .append(", 实际").append(r.getActualValue())
                            .append("; "));
            app.setRejectReason(reason.toString());
        }

        app.setCorrectionCount(app.getCorrectionCount() + 1);
        app.setUpdateTime(LocalDateTime.now());

        ApplicationFlow flow = ApplicationFlow.builder()
                .application(app)
                .fromStatus(ApplicationStatus.REJECTED)
                .toStatus(ApplicationStatus.CORRECTION)
                .operator("申报单位")
                .comment("补正重新提交，第" + app.getCorrectionCount() + "次补正")
                .createTime(LocalDateTime.now())
                .build();
        flowRepository.save(flow);

        app.setStatus(ApplicationStatus.SUBMITTED);

        ApplicationFlow flow2 = ApplicationFlow.builder()
                .application(app)
                .fromStatus(ApplicationStatus.CORRECTION)
                .toStatus(ApplicationStatus.SUBMITTED)
                .operator("申报单位")
                .comment("补正后重新进入提交状态")
                .createTime(LocalDateTime.now())
                .build();
        flowRepository.save(flow2);

        Application saved = applicationRepository.save(app);
        return toDetailDTO(saved);
    }

    private ApplicationDetailDTO advanceStatus(Application app, ApplicationStatus target, String operator, String comment) {
        ApplicationStatus from = app.getStatus();
        app.setStatus(target);
        app.setUpdateTime(LocalDateTime.now());

        ApplicationFlow flow = ApplicationFlow.builder()
                .application(app)
                .fromStatus(from)
                .toStatus(target)
                .operator(operator)
                .comment(comment)
                .createTime(LocalDateTime.now())
                .build();
        flowRepository.save(flow);

        Application saved = applicationRepository.save(app);
        return toDetailDTO(saved);
    }

    private void validateStatus(Application app, ApplicationStatus expected) {
        if (app.getStatus() != expected) {
            throw new RuntimeException("申报状态不正确，期望: " + expected + "，实际: " + app.getStatus());
        }
    }

    public Application findById(Long id) {
        return applicationRepository.findById(id).orElseThrow(() -> new RuntimeException("申报不存在: " + id));
    }

    public ApplicationDetailDTO getDetail(Long id) {
        return toDetailDTO(findById(id));
    }

    public List<ApplicationDetailDTO> listAll() {
        return applicationRepository.findAll().stream()
                .map(this::toDetailDTO)
                .collect(Collectors.toList());
    }

    private ApplicationDetailDTO toDetailDTO(Application app) {
        return ApplicationDetailDTO.builder()
                .id(app.getId())
                .employerName(app.getEmployer().getName())
                .socialCreditCode(app.getEmployer().getSocialCreditCode())
                .policyName(app.getPolicy().getName())
                .policyType(app.getPolicy().getType().name())
                .period(app.getPeriod())
                .status(app.getStatus().name())
                .totalAmount(app.getTotalAmount())
                .correctionCount(app.getCorrectionCount())
                .rejectReason(app.getRejectReason())
                .createTime(app.getCreateTime())
                .updateTime(app.getUpdateTime())
                .checkResults(app.getCheckResults().stream()
                        .map(r -> ConditionCheckResultDTO.builder()
                                .conditionType(r.getConditionType().name())
                                .conditionName(r.getConditionName())
                                .thresholdValue(r.getThresholdValue())
                                .actualValue(r.getActualValue())
                                .passed(r.getPassed())
                                .remark(r.getRemark())
                                .build())
                        .collect(Collectors.toList()))
                .flows(flowRepository.findByApplicationIdOrderByCreateTimeAsc(app.getId()).stream()
                        .map(f -> ApplicationFlowDTO.builder()
                                .fromStatus(f.getFromStatus().name())
                                .toStatus(f.getToStatus().name())
                                .operator(f.getOperator())
                                .comment(f.getComment())
                                .createTime(f.getCreateTime())
                                .build())
                        .collect(Collectors.toList()))
                .employees(app.getEmployees().stream()
                        .map(e -> ApplicationEmployeeDTO.builder()
                                .employeeName(e.getEmployeeName())
                                .idCard(e.getIdCard())
                                .jobCategoryName(e.getJobCategory() != null ? e.getJobCategory().getName() : null)
                                .insuredMonths(e.getInsuredMonths())
                                .onJobMonths(e.getOnJobMonths())
                                .isNewHire(e.getIsNewHire())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }
}
