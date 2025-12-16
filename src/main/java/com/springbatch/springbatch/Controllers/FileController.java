package com.springbatch.springbatch.Controllers;

import com.springbatch.springbatch.Listener.StepSkipListener;
import com.springbatch.springbatch.Service.BatchFileService;
import com.springbatch.springbatch.Service.FileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/file")
public class FileController {
    @Autowired
    private FileService fileService;
    @Autowired
    private BatchFileService batchFileService;

    Logger logger = LoggerFactory.getLogger(FileController.class);


    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile() {
        try {
            long start = System.currentTimeMillis();
            fileService.readCsvAndSave();
            long end = System.currentTimeMillis();
            double executionTimeSec = (end-start) / 1000.0;

            System.out.println("Execution Time: " + (end-start) + " ms (" + executionTimeSec + " sec)");


            System.out.println("x value is : " + StepSkipListener.x);
            logger.info("x value is log : " + StepSkipListener.x);
            return new ResponseEntity<>("Done:" + StepSkipListener.x, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/batch-process")
    public ResponseEntity<String> batchProcess() {
        try{
            long start = System.currentTimeMillis();
            batchFileService.runJob();
            long end = System.currentTimeMillis();
            double executionTimeSec = (end-start) / 1000.0;

            System.out.println("Execution Time: " + (end-start) + " ms (" + executionTimeSec + " sec)");

            return new ResponseEntity<>("Done:", HttpStatus.OK);

        } catch (Exception e)  {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

}
