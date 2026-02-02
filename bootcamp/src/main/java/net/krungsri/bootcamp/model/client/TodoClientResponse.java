package net.krungsri.bootcamp.model.client;

public record TodoClientResponse(
        int userId,
        int id,
        String title,
        boolean completed
) {
}
