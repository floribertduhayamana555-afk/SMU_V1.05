package com.smu.league.user.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.codec.multipart.FilePart;

import java.io.File;
import java.io.Serializable;

@Schema(name = "UserCreatedSecondCommand")
public record UserCreatedSecondCommand(
        String username,
        String fullname,
        String phoneNo,
        String email,
        String countryCode,
        String countryName,
        String pharmaName,
        String pharmaCode,
        String password,
        String password1,
        String roleCode,
        String roleName,
        FilePart image,
        String province,
        String commune,
        String zone,
        String quarter,
        String longitude,
        String latitude,
        String rayon,
        String addressName

) implements Serializable {
}