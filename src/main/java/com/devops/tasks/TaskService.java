package com.devops.tasks;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Stockage en mémoire : les données sont perdues au redémarrage. */
@Service
public class TaskService {
    private final Map<Long, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    public List<Task> findAll() {
        return tasks.values().stream().sorted(Comparator.comparingLong(Task::id)).toList();
    }

    public Task find(long id) {
        Task task = tasks.get(id);
        if (task == null) {
            throw notFound(id);
        }
        return task;
    }

    public Task create(TaskRequest request) {
        long id = ids.incrementAndGet();
        Task task = new Task(id, request.title(), request.done());
        tasks.put(id, task);
        return task;
    }

    public Task update(long id, TaskRequest request) {
        Task updated = tasks.computeIfPresent(id,
                (key, old) -> new Task(key, request.title(), request.done()));
        if (updated == null) {
            throw notFound(id);
        }
        return updated;
    }

    public void delete(long id) {
        if (tasks.remove(id) == null) {
            throw notFound(id);
        }
    }

    private ResponseStatusException notFound(long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Task " + id + " not found");
    }
}
