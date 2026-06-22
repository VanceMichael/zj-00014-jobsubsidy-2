package com.jsubsidy.config;

import com.jsubsidy.dto.*;
import com.jsubsidy.entity.*;
import com.jsubsidy.repository.*;
import com.jsubsidy.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final EmployerRepository employerRepository;
    private final JobCategoryRepository jobCategoryRepository;
    private final SubsidyPolicyRepository policyRepository;
    private final ApplicationRepository applicationRepository;
    private final ApplicationService applicationService;

    @Override
    public void run(String... args) {
        log.info("========== 开始初始化种子数据 ==========");

        List<JobCategory> categories = initJobCategories();
        List<Employer> employers = initEmployers();
        List<SubsidyPolicy> policies = initPolicies();

        if (applicationRepository.count() == 0) {
            initApplications(employers, policies);
        } else {
            log.info("申报数据已存在，跳过种子申报初始化");
        }

        log.info("========== 种子数据初始化完成 ==========");
    }

    private List<JobCategory> initJobCategories() {
        JobCategory c1 = jobCategoryRepository.findByName("远洋渔业")
                .orElseGet(() -> jobCategoryRepository.save(JobCategory.builder().name("远洋渔业").description("远洋捕捞作业岗位").build()));
        JobCategory c2 = jobCategoryRepository.findByName("港口物流")
                .orElseGet(() -> jobCategoryRepository.save(JobCategory.builder().name("港口物流").description("港口装卸运输岗位").build()));
        JobCategory c3 = jobCategoryRepository.findByName("海洋工程")
                .orElseGet(() -> jobCategoryRepository.save(JobCategory.builder().name("海洋工程").description("海上平台施工岗位").build()));
        log.info("初始化岗位类别: 远洋渔业, 港口物流, 海洋工程");
        return List.of(c1, c2, c3);
    }

    private List<Employer> initEmployers() {
        Employer e1 = employerRepository.findBySocialCreditCode("91310000MA1FL8X62A")
                .orElseGet(() -> employerRepository.save(Employer.builder()
                        .name("东海远洋渔业集团").socialCreditCode("91310000MA1FL8X62A")
                        .scale(EmployerScale.LARGE).contactPerson("王海东").contactPhone("13800138001")
                        .employeeCount(520).insuredCount(480).build()));

        Employer e2 = employerRepository.findBySocialCreditCode("91440300MA5FK2J93B")
                .orElseGet(() -> employerRepository.save(Employer.builder()
                        .name("深水港物流有限公司").socialCreditCode("91440300MA5FK2J93B")
                        .scale(EmployerScale.MEDIUM).contactPerson("李明华").contactPhone("13900139002")
                        .employeeCount(180).insuredCount(155).build()));

        Employer e3 = employerRepository.findBySocialCreditCode("91320500MA1WJ6P47C")
                .orElseGet(() -> employerRepository.save(Employer.builder()
                        .name("蓝海船舶修造公司").socialCreditCode("91320500MA1WJ6P47C")
                        .scale(EmployerScale.SMALL).contactPerson("赵建设").contactPhone("13700137003")
                        .employeeCount(65).insuredCount(48).build()));

        Employer e4 = employerRepository.findBySocialCreditCode("91350100MA31T9Q25D")
                .orElseGet(() -> employerRepository.save(Employer.builder()
                        .name("海帆渔业合作社").socialCreditCode("91350100MA31T9Q25D")
                        .scale(EmployerScale.MICRO).contactPerson("陈小帆").contactPhone("13600136004")
                        .employeeCount(18).insuredCount(10).build()));

        log.info("初始化用人单位: 东海远洋渔业集团(大型), 深水港物流有限公司(中型), 蓝海船舶修造公司(小型), 海帆渔业合作社(微型)");
        return List.of(e1, e2, e3, e4);
    }

    private List<SubsidyPolicy> initPolicies() {
        SubsidyPolicy absorbPolicy = policyRepository.findByNameAndPeriod("吸纳重点人群就业补贴", "2025-H1")
                .orElseGet(() -> {
                    SubsidyPolicy p = SubsidyPolicy.builder()
                            .name("吸纳重点人群就业补贴").type(PolicyType.ABSORB)
                            .description("海洋经济领域用人单位吸纳脱贫人口、登记失业人员等重点人群就业的补贴")
                            .period("2025-H1").active(true).mutualExclusionGroup("EMPLOYMENT_SUBSIDY")
                            .build();

                    PolicyCondition c1 = PolicyCondition.builder()
                            .policy(p).conditionType(ConditionType.INSURED_COUNT)
                            .conditionName("参保人数门槛").thresholdValue(new BigDecimal("30")).thresholdUnit("人").build();
                    PolicyCondition c2 = PolicyCondition.builder()
                            .policy(p).conditionType(ConditionType.EMPLOYMENT_DURATION)
                            .conditionName("平均在岗时长门槛").thresholdValue(new BigDecimal("6")).thresholdUnit("月").build();
                    PolicyCondition c3 = PolicyCondition.builder()
                            .policy(p).conditionType(ConditionType.NEW_POSITIONS)
                            .conditionName("新增岗位数门槛").thresholdValue(new BigDecimal("5")).thresholdUnit("个").build();

                    SubsidyStandard s = SubsidyStandard.builder()
                            .policy(p).amountPerPerson(new BigDecimal("2000"))
                            .calculationBasis("新增吸纳人数×每人标准").maxValue(new BigDecimal("500000")).build();

                    p.setConditions(List.of(c1, c2, c3));
                    p.setStandards(List.of(s));
                    return policyRepository.save(p);
                });

        SubsidyPolicy stabilityPolicy = policyRepository.findByNameAndPeriod("稳岗返还", "2025-H1")
                .orElseGet(() -> {
                    SubsidyPolicy p = SubsidyPolicy.builder()
                            .name("稳岗返还").type(PolicyType.STABILITY)
                            .description("海洋经济领域用人单位稳定就业岗位、不裁员或少裁员的返还补贴")
                            .period("2025-H1").active(true).mutualExclusionGroup("EMPLOYMENT_SUBSIDY")
                            .build();

                    PolicyCondition c1 = PolicyCondition.builder()
                            .policy(p).conditionType(ConditionType.INSURED_COUNT)
                            .conditionName("参保人数门槛").thresholdValue(new BigDecimal("20")).thresholdUnit("人").build();
                    PolicyCondition c2 = PolicyCondition.builder()
                            .policy(p).conditionType(ConditionType.EMPLOYMENT_DURATION)
                            .conditionName("平均在岗时长门槛").thresholdValue(new BigDecimal("12")).thresholdUnit("月").build();

                    SubsidyStandard s = SubsidyStandard.builder()
                            .policy(p).amountPerPerson(new BigDecimal("800"))
                            .calculationBasis("在岗人数×每人标准").maxValue(new BigDecimal("300000")).build();

                    p.setConditions(List.of(c1, c2));
                    p.setStandards(List.of(s));
                    return policyRepository.save(p);
                });

        SubsidyPolicy trainingPolicy = policyRepository.findByNameAndPeriod("培训补贴", "2025-H1")
                .orElseGet(() -> {
                    SubsidyPolicy p = SubsidyPolicy.builder()
                            .name("培训补贴").type(PolicyType.TRAINING)
                            .description("海洋经济领域用人单位组织员工开展职业技能培训的补贴")
                            .period("2025-H1").active(true)
                            .build();

                    PolicyCondition c1 = PolicyCondition.builder()
                            .policy(p).conditionType(ConditionType.INSURED_COUNT)
                            .conditionName("参保人数门槛").thresholdValue(new BigDecimal("10")).thresholdUnit("人").build();
                    PolicyCondition c2 = PolicyCondition.builder()
                            .policy(p).conditionType(ConditionType.TRAINING_PARTICIPANTS)
                            .conditionName("参训人数门槛").thresholdValue(new BigDecimal("3")).thresholdUnit("人").build();

                    SubsidyStandard s = SubsidyStandard.builder()
                            .policy(p).amountPerPerson(new BigDecimal("1500"))
                            .calculationBasis("参训人数×每人标准").maxValue(new BigDecimal("200000")).build();

                    p.setConditions(List.of(c1, c2));
                    p.setStandards(List.of(s));
                    return policyRepository.save(p);
                });

        log.info("初始化3项补贴政策: 吸纳重点人群就业补贴, 稳岗返还, 培训补贴");
        return List.of(absorbPolicy, stabilityPolicy, trainingPolicy);
    }

    private void initApplications(List<Employer> employers, List<SubsidyPolicy> policies) {
        Employer large = employers.get(0);
        Employer medium = employers.get(1);
        Employer small = employers.get(2);
        Employer micro = employers.get(3);

        SubsidyPolicy absorbPolicy = policies.get(0);
        SubsidyPolicy stabilityPolicy = policies.get(1);
        SubsidyPolicy trainingPolicy = policies.get(2);

        log.info("----- 申报1: 东海远洋渔业集团 吸纳重点人群就业补贴(全部达标) -----");
        ApplicationSubmitDTO app1 = new ApplicationSubmitDTO();
        app1.setEmployerId(large.getId());
        app1.setPolicyId(absorbPolicy.getId());
        app1.setPeriod("2025-H1");
        app1.setEmployees(List.of(
                emp("张志强", "310101199001011234", 1L, 12, 12, true),
                emp("刘大海", "310101199202022345", 1L, 10, 10, true),
                emp("陈渔生", "310101199303033456", 1L, 8, 8, true),
                emp("王洋波", "310101199404044567", 2L, 9, 9, true),
                emp("赵远航", "310101199505055678", 2L, 7, 7, true),
                emp("孙浪花", "310101199606066789", 3L, 11, 11, true),
                emp("周深海", "310101199707077890", 1L, 8, 8, true),
                emp("吴潮汐", "310101199808088901", 3L, 6, 6, true)
        ));
        ApplicationDetailDTO result1 = applicationService.submit(app1);
        log.info("申报1提交结果: status={}, totalAmount={}, rejectReason={}",
                result1.getStatus(), result1.getTotalAmount(), result1.getRejectReason());

        log.info("----- 申报1: 初审通过 -----");
        ApplicationReviewDTO review1 = new ApplicationReviewDTO();
        review1.setApplicationId(result1.getId());
        review1.setOperator("初审员-张审核");
        review1.setComment("材料齐全，条件达标");
        ApplicationDetailDTO result1r1 = applicationService.firstReviewPass(result1.getId(), "初审员-张审核", "材料齐全，条件达标");
        log.info("申报1初审: status={}", result1r1.getStatus());

        log.info("----- 申报1: 复核通过 -----");
        ApplicationDetailDTO result1r2 = applicationService.reReviewPass(result1.getId(), "复核员-李复核", "核验通过");
        log.info("申报1复核: status={}", result1r2.getStatus());

        log.info("----- 申报1: 审批通过 -----");
        ApplicationDetailDTO result1r3 = applicationService.approve(result1.getId(), "审批人-王处长", "批准发放");
        log.info("申报1审批: status={}", result1r3.getStatus());

        log.info("----- 申报1: 发放完成 -----");
        ApplicationDetailDTO result1r4 = applicationService.disburse(result1.getId(), "财务-刘会计", "补贴已发放");
        log.info("申报1发放: status={}, totalAmount={}", result1r4.getStatus(), result1r4.getTotalAmount());

        log.info("----- 申报2: 海帆渔业合作社 吸纳重点人群就业补贴(不达标) -----");
        ApplicationSubmitDTO app2 = new ApplicationSubmitDTO();
        app2.setEmployerId(micro.getId());
        app2.setPolicyId(absorbPolicy.getId());
        app2.setPeriod("2025-H1");
        app2.setEmployees(List.of(
                emp("钱小鱼", "350101199909091234", 1L, 3, 3, true),
                emp("孙小虾", "350101200001001234", 1L, 2, 2, true)
        ));
        ApplicationDetailDTO result2 = applicationService.submit(app2);
        log.info("申报2提交结果: status={}, totalAmount={}, rejectReason={}",
                result2.getStatus(), result2.getTotalAmount(), result2.getRejectReason());

        log.info("----- 申报3: 蓝海船舶修造公司 稳岗返还(条件部分不达标，将被驳回补正) -----");
        ApplicationSubmitDTO app3 = new ApplicationSubmitDTO();
        app3.setEmployerId(small.getId());
        app3.setPolicyId(stabilityPolicy.getId());
        app3.setPeriod("2025-H1");
        app3.setEmployees(List.of(
                emp("周大锤", "320101198501011234", 3L, 5, 5, false),
                emp("冯焊工", "320101198602022345", 3L, 4, 4, false),
                emp("褚钳工", "320101198703033456", 3L, 3, 3, false)
        ));
        ApplicationDetailDTO result3 = applicationService.submit(app3);
        log.info("申报3提交结果: status={}, totalAmount={}, rejectReason={}",
                result3.getStatus(), result3.getTotalAmount(), result3.getRejectReason());

        log.info("----- 申报3: 初审通过(系统仍记录了条件核验结果) -----");
        ApplicationDetailDTO result3r1 = applicationService.firstReviewPass(result3.getId(), "初审员-张审核", "材料已收");
        log.info("申报3初审: status={}", result3r1.getStatus());

        log.info("----- 申报3: 复核驳回 -----");
        ApplicationDetailDTO result3r2 = applicationService.reject(result3.getId(), "复核员-李复核", "平均在岗时长不满足12个月门槛，请补正");
        log.info("申报3驳回: status={}, rejectReason={}", result3r2.getStatus(), result3r2.getRejectReason());

        log.info("----- 申报3: 补正重新提交(增加在岗时长) -----");
        List<EmployeeInfoDTO> correctedEmployees = List.of(
                correctedEmp("周大锤", "320101198501011234", 3L, 13, 13, false),
                correctedEmp("冯焊工", "320101198602022345", 3L, 12, 12, false),
                correctedEmp("褚钳工", "320101198703033456", 3L, 12, 12, false),
                correctedEmp("卫新员", "320101199501014567", 3L, 11, 11, false)
        );
        ApplicationDetailDTO result3r3 = applicationService.correctAndResubmit(result3.getId(), correctedEmployees);
        log.info("申报3补正结果: status={}, totalAmount={}, rejectReason={}",
                result3r3.getStatus(), result3r3.getTotalAmount(), result3r3.getRejectReason());

        log.info("----- 申报4: 深水港物流有限公司 培训补贴(达标) -----");
        ApplicationSubmitDTO app4 = new ApplicationSubmitDTO();
        app4.setEmployerId(medium.getId());
        app4.setPolicyId(trainingPolicy.getId());
        app4.setPeriod("2025-H1");
        app4.setEmployees(List.of(
                emp("郑装卸", "440301199101011234", 2L, 15, 15, false),
                emp("王搬运", "440301199202022345", 2L, 12, 12, false),
                emp("李调度", "440301199303033456", 2L, 18, 18, false),
                emp("张理货", "440301199404044567", 2L, 10, 10, false),
                emp("刘安检", "440301199505055678", 2L, 8, 8, false)
        ));
        ApplicationDetailDTO result4 = applicationService.submit(app4);
        log.info("申报4提交结果: status={}, totalAmount={}, rejectReason={}",
                result4.getStatus(), result4.getTotalAmount(), result4.getRejectReason());

        log.info("----- 申报4: 初审->复核->审批->发放 全流程 -----");
        applicationService.firstReviewPass(result4.getId(), "初审员-张审核", "通过");
        applicationService.reReviewPass(result4.getId(), "复核员-李复核", "通过");
        applicationService.approve(result4.getId(), "审批人-王处长", "批准");
        ApplicationDetailDTO result4final = applicationService.disburse(result4.getId(), "财务-刘会计", "已发放");
        log.info("申报4发放完成: status={}, totalAmount={}", result4final.getStatus(), result4final.getTotalAmount());

        log.info("----- 申报5: 跨单位互斥拦截测试(深水港物流用申报1中部分员工身份证申报稳岗返还) -----");
        try {
            ApplicationSubmitDTO app5 = new ApplicationSubmitDTO();
            app5.setEmployerId(medium.getId());
            app5.setPolicyId(stabilityPolicy.getId());
            app5.setPeriod("2025-H1");
            app5.setEmployees(List.of(
                    emp("张志强", "310101199001011234", 2L, 15, 15, false),
                    emp("刘大海", "310101199202022345", 2L, 13, 13, false),
                    emp("新员工甲", "440301199801011111", 2L, 14, 14, false),
                    emp("新员工乙", "440301199902022222", 2L, 12, 12, false),
                    emp("新员工丙", "440301200003033333", 2L, 16, 16, false)
            ));
            applicationService.submit(app5);
            log.warn("申报5未被拦截，互斥校验可能存在漏洞！");
        } catch (RuntimeException e) {
            log.info("申报5跨单位互斥拦截成功: {}", e.getMessage());
        }
    }

    private EmployeeInfoDTO emp(String name, String idCard, Long categoryId, Integer insuredMonths, Integer onJobMonths, Boolean isNewHire) {
        EmployeeInfoDTO dto = new EmployeeInfoDTO();
        dto.setEmployeeName(name);
        dto.setIdCard(idCard);
        dto.setJobCategoryId(categoryId);
        dto.setInsuredMonths(insuredMonths);
        dto.setOnJobMonths(onJobMonths);
        dto.setIsNewHire(isNewHire);
        return dto;
    }

    private EmployeeInfoDTO correctedEmp(String name, String idCard, Long categoryId, Integer insuredMonths, Integer onJobMonths, Boolean isNewHire) {
        return emp(name, idCard, categoryId, insuredMonths, onJobMonths, isNewHire);
    }
}
