package com.smu.league.feign.cmd;

import java.io.Serializable;

public record UpdateStatusCommand(
        String code,
        String username
) implements Serializable {
}
