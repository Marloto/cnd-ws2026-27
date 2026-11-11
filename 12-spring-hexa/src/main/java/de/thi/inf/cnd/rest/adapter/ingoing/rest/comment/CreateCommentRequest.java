package de.thi.inf.cnd.rest.adapter.ingoing.rest.comment;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CreateCommentRequest {
    private String text;
}
