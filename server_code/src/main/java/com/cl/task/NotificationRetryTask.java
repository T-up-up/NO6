package com.cl.task;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.service.JiuzhentongzhiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * 通知重试任务
 * 定期检查发送失败的通知并重新发送
 */
@Component
public class NotificationRetryTask {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    /**
     * 每5分钟执行一次
     */
    @Scheduled(cron = "0 0/5 * * * ?")
    public void retryFailedNotifications() {
        // 查询发送失败的通知
        List<JiuzhentongzhiEntity> failedNotifications = jiuzhentongzhiService.selectList(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<JiuzhentongzhiEntity>()
                        .eq("send_status", "发送失败")
                        .lt("send_times", 3) // 最多重试3次
        );

        for (JiuzhentongzhiEntity notification : failedNotifications) {
            try {
                // 模拟发送通知的逻辑
                System.out.println("重试发送通知：" + notification.getTongzhibianhao() + " 给 " + notification.getZhanghao());

                // 更新通知状态
                notification.setSendStatus("已发送");
                notification.setSendTimes(notification.getSendTimes() + 1);
                notification.setLastSendTime(new Date());
                notification.setErrorMessage(null);
                jiuzhentongzhiService.updateById(notification);
            } catch (Exception e) {
                // 发送失败，更新错误信息
                notification.setSendStatus("发送失败");
                notification.setSendTimes(notification.getSendTimes() + 1);
                notification.setLastSendTime(new Date());
                notification.setErrorMessage(e.getMessage());
                jiuzhentongzhiService.updateById(notification);

                // 记录系统日志
                System.err.println("通知重试失败：" + e.getMessage());
            }
        }
    }
}
