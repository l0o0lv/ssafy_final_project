package com.ssafy.pjt.dto.request;

import com.ssafy.pjt.dto.OrderDetailDto;
import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRequestDto {
    private Long userId;
    private List<OrderDetailDto> details;

}
