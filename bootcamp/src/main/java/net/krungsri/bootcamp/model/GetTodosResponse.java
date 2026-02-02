package net.krungsri.bootcamp.model;

import java.util.List;

public record GetTodosResponse(
        List<Todo> todos
) {
}