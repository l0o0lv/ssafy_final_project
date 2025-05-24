package com.ssafy.pjt.dto.shoppingcart;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuantityUpdateRequest {
    private int quantity;
}
