package com.csit321g3._notfound.clutch.authentication;

import com.csit321g3._notfound.clutch.entity.UserEntity.AccountStatus;
import com.csit321g3._notfound.clutch.entity.UserEntity.Role;

public record LoginResponse(
    Long userId,
    String email,
    String firstName,
    String lastName,
    Role role,
    AccountStatus accountStatus
) {} 
