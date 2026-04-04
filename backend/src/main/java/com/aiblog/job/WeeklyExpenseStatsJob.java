package com.aiblog.job;

import com.aiblog.entity.User;
import com.aiblog.mapper.UserMapper;
import com.aiblog.service.ExpenseAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobExecutionContext;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * 每周支出统计定时任务
 * 每周一凌晨 1 点执行，统计前一周的支出情况
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class WeeklyExpenseStatsJob extends QuartzJobBean {

    private final ExpenseAnalysisService expenseAnalysisService;
    private final UserMapper userMapper;

    @Override
    protected void executeInternal(JobExecutionContext context) {
        log.info("========== 开始执行每周支出统计任务 ==========");

        try {
            // 获取所有用户
            List<User> users = userMapper.selectList(null);
            
            if (users == null || users.isEmpty()) {
                log.warn("没有用户，跳过统计");
                return;
            }

            // 统计前一周的数据（上周）
            LocalDate lastWeek = LocalDate.now().minusWeeks(1);
            log.info("统计周：{}", lastWeek);

            for (User user : users) {
                if (user.getDeleted() == 1) {
                    continue;
                }

                try {
                    expenseAnalysisService.analyzeWeeklyExpense(user.getId(), lastWeek);
                } catch (Exception e) {
                    log.error("统计用户 {} 的每周支出失败", user.getId(), e);
                }
            }

            log.info("========== 每周支出统计任务执行完成 ==========");
        } catch (Exception e) {
            log.error("每周支出统计任务执行异常", e);
        }
    }
}
