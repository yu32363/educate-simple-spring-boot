package net.krungsri.bootcamp.service.client;

import net.krungsri.bootcamp.model.client.TodoClientResponse;
import net.krungsri.common.spring.boot.annotation.CallHttpService;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@CallHttpService(
        name = "JsonPlaceholderClient",
        url = "https://jsonplaceholder.typicode.com"
)
public interface JsonPlaceholderClient {
    @GetMapping("/todos")
    List<TodoClientResponse> getTodos();
}