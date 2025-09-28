package dev.kai.ecomgeek.mapper;


//import dev.kai.ecom.dto.request.CreateUserRequest;
//import dev.kai.ecom.dto.response.UserResponse;
//import dev.kai.ecom.model.User;
import dev.kai.ecomgeek.dto.request.LoginRequest;
import dev.kai.ecomgeek.dto.request.RegisterRequest;
import dev.kai.ecomgeek.dto.response.UserInfo;
import dev.kai.ecomgeek.dto.response.UserResponse;
import dev.kai.ecomgeek.enums.RoleType;
import dev.kai.ecomgeek.exception.BusinessException;
import dev.kai.ecomgeek.exception.ErrorCode;
import dev.kai.ecomgeek.model.Role;
import dev.kai.ecomgeek.model.User;
import dev.kai.ecomgeek.repository.RoleRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserMapper {

    ModelMapper modelMapper;
    PasswordEncoder passwordEncoder;
    RoleRepository roleRepository;

    private List<String> mapPrivileges(User user) {
        if (user.getRole() != null && user.getRole().getPrivileges() != null) {
            return user.getRole().getPrivileges().stream()
                    .map(Enum::name)
                    .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    public User registerRequestToEntity(RegisterRequest request) {

        // Get default CUSTOMER role
        Role customerRole = roleRepository.findByRoleNameAndIsDeletedFalse(RoleType.CUSTOMER)
                .orElseThrow(() -> new BusinessException(ErrorCode.ROLE_NOT_FOUND, RoleType.CUSTOMER.toString()));

        User user = modelMapper.map(request, User.class);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(customerRole);
        user.setIsDeleted(false);
        return user;
    }

    public LoginRequest toLoginRequest(RegisterRequest request) {
        return modelMapper.map(request, LoginRequest.class);
    }

    public UserInfo toUserInfo(User user) {
        if (user == null) {
            return null;
        }

        UserInfo userInfo = modelMapper.map(user, UserInfo.class);

        // Custom mappings
        userInfo.setRole(mapRole(user));
        userInfo.setPrivileges(mapPrivileges(user));

        return userInfo;
    }

    private String mapRole(User user) {
        return user.getRole() != null ? user.getRole().getRoleName().name() : null;
    }


    public UserResponse ToUserResponse (User user) {

        UserResponse userRes = modelMapper.map(user, UserResponse.class);
        userRes.setUserId(user.getId());
        userRes.setGender(user.getGender() != null ? user.getGender().name() : null);

        return userRes;
    }


    public List<UserResponse> ToResponseList (List<User> users) {
        return users.stream()
                .map(this::ToUserResponse)
                .toList();
    }


    public Page<UserResponse> toResponsePage(Page<User> users) {
        return users.map(this::ToUserResponse);
    }



}