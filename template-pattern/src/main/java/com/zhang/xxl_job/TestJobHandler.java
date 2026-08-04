package com.zhang.xxl_job;

import com.xxl.job.core.handler.annotation.XxlJob;
import org.springframework.stereotype.Component;


@Component
public class TestJobHandler {

    @XxlJob("demoJobHandler")
    public void demoJobHandler() throws Exception {
        for (int i = 0; i < 10; i++){
            System.out.println("定时任务正在执行     " + i);
        }
    }

}
