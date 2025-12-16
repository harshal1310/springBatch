package com.springbatch.springbatch.Service;

import com.springbatch.springbatch.Listener.StepSkipListener;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service

public class BatchFileService {

    private final JobOperator jobOperator;
    private final Job job;

    public BatchFileService(JobOperator jobOperator, Job job) {
        this.jobOperator = jobOperator;
        this.job = job;
    }

    Logger logger = LoggerFactory.getLogger(BatchFileService.class);
    public String runJob() {
        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("startAt", System.currentTimeMillis(),true)
                    .addString("runId", UUID.randomUUID().toString(), true)
                    .toJobParameters();

            JobExecution jobExecution = jobOperator.start(job, jobParameters);
            while (jobExecution.isRunning()) {
                Thread.sleep(100);
            }

            logger.info("Job finished. x value = {}", StepSkipListener.x);
            return "Job Status: " + jobExecution.getStatus();
        } catch (Exception e) {
            e.printStackTrace();
            return "Job failed: " + e.getMessage();
        }
    }
}
