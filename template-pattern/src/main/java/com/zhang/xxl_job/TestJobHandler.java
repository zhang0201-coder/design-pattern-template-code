package com.zhang.xxl_job;

import com.xxl.job.core.handler.annotation.XxlJob;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;


@Component
public class TestJobHandler {

    private static final Logger logger = LoggerFactory.getLogger(TestJobHandler.class);

    @XxlJob("demoJobHandler")
    public void demoJobHandler() throws Exception {
        for (int i = 0; i < 10; i++){
            logger.info("定时任务正在执行     {}", i);
        }
    }

}
