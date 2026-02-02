package net.krungsri.bootcamp.model;

public record Todo(
        int todoId,
        String todoTitle,
        boolean isCompleted
) {
}
