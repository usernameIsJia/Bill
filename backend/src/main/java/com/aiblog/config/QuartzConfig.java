package com.aiblog.config;

import com.aiblog.job.DailyExpenseStatsJob;
import com.aiblog.job.MonthlyExpenseStatsJob;
import com.aiblog.job.WeeklyExpenseStatsJob;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executor;

/**
 * Quartz 定时任务配置
 */
@Configuration
public class QuartzConfig {

    /**
     * 注入定时任务线程池
     */
    private final Executor scheduledExecutor;

    public QuartzConfig(@Qualifier("scheduledExecutor") Executor scheduledExecutor) {
        this.scheduledExecutor = scheduledExecutor;
    }

    /**
     * 每日支出统计任务触发器
     * 每天凌晨 1 点执行
     */
    @Bean
    public Trigger dailyExpenseStatsTrigger() {
        return TriggerBuilder.newTrigger()
                .forJob(dailyExpenseStatsJobDetail())
                .withIdentity("dailyExpenseStatsTrigger")
                .withSchedule(CronScheduleBuilder.dailyAtHourAndMinute(1, 0))
                .build();
    }

    @Bean
    public JobDetail dailyExpenseStatsJobDetail() {
        return JobBuilder.newJob(DailyExpenseStatsJob.class)
                .withIdentity("dailyExpenseStatsJob")
                .storeDurably()
                .build();
    }

    /**
     * 每周支出统计任务触发器
     * 每周一凌晨 1 点执行
     */
    @Bean
    public Trigger weeklyExpenseStatsTrigger() {
        return TriggerBuilder.newTrigger()
                .forJob(weeklyExpenseStatsJobDetail())
                .withIdentity("weeklyExpenseStatsTrigger")
                .withSchedule(CronScheduleBuilder.weeklyOnDayAndHourAndMinute(java.time.DayOfWeek.MONDAY.getValue(), 1, 0))
                .build();
    }

    @Bean
    public JobDetail weeklyExpenseStatsJobDetail() {
        return JobBuilder.newJob(WeeklyExpenseStatsJob.class)
                .withIdentity("weeklyExpenseStatsJob")
                .storeDurably()
                .build();
    }

    /**
     * 每月支出统计任务触发器
     * 每月 1 号凌晨 1 点执行
     */
    @Bean
    public Trigger monthlyExpenseStatsTrigger() {
        return TriggerBuilder.newTrigger()
                .forJob(monthlyExpenseStatsJobDetail())
                .withIdentity("monthlyExpenseStatsTrigger")
                .withSchedule(CronScheduleBuilder.monthlyOnDayAndHourAndMinute(1, 1, 0))
                .build();
    }

    @Bean
    public JobDetail monthlyExpenseStatsJobDetail() {
        return JobBuilder.newJob(MonthlyExpenseStatsJob.class)
                .withIdentity("monthlyExpenseStatsJob")
                .storeDurably()
                .build();
    }
}
