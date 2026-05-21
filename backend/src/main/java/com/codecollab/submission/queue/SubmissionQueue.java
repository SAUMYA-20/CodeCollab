package com.codecollab.submission.queue;

import org.springframework.stereotype.Component;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Component
public class SubmissionQueue {

    private final BlockingQueue<SubmissionTask> queue = new LinkedBlockingQueue<>(1000);

    public void enqueue(SubmissionTask task) throws InterruptedException {
        queue.put(task);
    }

    public SubmissionTask take() throws InterruptedException {
        return queue.take();
    }
}
