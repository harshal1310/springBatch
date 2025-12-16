package com.springbatch.springbatch.Config;

import com.springbatch.springbatch.BatchPolicies.CustomRetryPolicy;
import com.springbatch.springbatch.BatchPolicies.CustomSkipPolicy;
import com.springbatch.springbatch.Entity.Customer;
import com.springbatch.springbatch.Listener.StepSkipListener;
import com.springbatch.springbatch.Partition.CustomerPartitioner;
import com.springbatch.springbatch.Repository.CustomerRepository;
import lombok.AllArgsConstructor;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.support.DefaultBatchConfiguration;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.RunIdIncrementer;
import org.springframework.batch.core.listener.StepListener;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.skip.SkipPolicy;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.LineMapper;
import org.springframework.batch.infrastructure.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.infrastructure.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.time.Duration;


@Configuration
@AllArgsConstructor
@EnableBatchProcessing
public class SpringBatchConfig  {

    private final JobRepository jobRepository;
    private CustomerRepository customerRepository;
    private PlatformTransactionManager transactionManager;
    private DataSource dataSource;

    @Bean
    public FlatFileItemReader<Customer> reader() {
        LineMapper<Customer> lineMapper = new DefaultLineMapper<>();
        FlatFileItemReader<Customer> reader = new FlatFileItemReader<>(lineMapper);
        reader.setResource(new ClassPathResource("customers.csv"));
        reader.setName("customerCsvReader");
        reader.setLinesToSkip(1);

        reader.setLineMapper(new DefaultLineMapper<>() {{
            setLineTokenizer(new DelimitedLineTokenizer() {{
                setDelimiter(",");
                setStrict(true);
                setNames("id", "firstName", "lastName", "email", "gender", "contactNo", "country", "dob");
            }});

            setFieldSetMapper(new BeanWrapperFieldSetMapper<>() {{
                setTargetType(Customer.class);
            }});
        }});

        return reader;
    }

    /** STEP 2 - Writer */
    @Bean
    public ItemWriter<Customer> writer() {
        /*RepositoryItemWriter<Customer> writer = new RepositoryItemWriter<>(customerRepository);
        writer.setMethodName("save");
        return writer;*/
        return items -> {
            for (Customer customer : items) {
                System.out.println(
                        "Thread: " + Thread.currentThread().getName() + " - Writing Customer: " + customer.getId()
                );
                customerRepository.save(customer);
            }
        };
    }

    /** STEP 3 - Step Definition */
    @Bean
    public Step step() {
        return new StepBuilder("csv-step", jobRepository)
                .<Customer, Customer>chunk(50)
                .reader(reader())
                .writer(writer())
                .taskExecutor(taskExecutor())   // ThreadPoolTaskExecutor
                .transactionManager(transactionManager)
                .faultTolerant()
                .skipPolicy(skipPolicy())
                .retryPolicy(customRetryPolicy())
                .listener(skipListener())
                .build();
    }

    /** STEP 4 - Job */
    @Bean
    public Job runJob() {
        return new JobBuilder("importCustomers", jobRepository)
                .start(masterStep())//master step used for multithreading
                .build();
    }

    @Bean
    public AsyncTaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("batch-thread-");
        executor.initialize();
        return executor;
    }

    @Bean
    public Step masterStep() {
        return new StepBuilder("masterStep", jobRepository)
                .partitioner("csvStep", new CustomerPartitioner(10))
                .step(step()) // your existing step
                .taskExecutor(taskExecutor())
                .build();
    }

    @Bean
    public SkipPolicy skipPolicy() {
        return new CustomSkipPolicy();
    }

    @Bean
    public RetryPolicy customRetryPolicy() {
        return RetryPolicy.builder()
                .maxRetries(5)                            // override default
                .delay(Duration.ofMillis(500))            // first backoff delay
                .multiplier(2.0)                          // exponential backoff
                .maxDelay(Duration.ofSeconds(5))          // upper limit
                .build();
    }

@Bean
    public StepListener skipListener() {
        return new StepSkipListener();
    }
}
