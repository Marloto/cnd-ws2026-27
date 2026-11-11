package de.thi.inf.cnd.rest.adapter.ingoing.rest.post;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CreatePostRequest {
    private String title;
    private String content;
}
