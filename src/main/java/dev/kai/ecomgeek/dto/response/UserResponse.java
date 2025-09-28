package dev.kai.ecomgeek.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserResponse {

    Long userId;

    String name;

    String email;

    String identityCard;

    String phone;

    String gender;

    String country;

}
