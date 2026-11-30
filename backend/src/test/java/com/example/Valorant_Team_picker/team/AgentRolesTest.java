package com.example.Valorant_Team_picker.team;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AgentRolesTest {

    @Test
    void mapsAgentsToRolesIgnoringCase() {
        assertThat(AgentRoles.roleOf("KAY/O")).isEqualTo(Role.INITIATOR);
        assertThat(AgentRoles.roleOf("kayo")).isEqualTo(Role.INITIATOR);
        assertThat(AgentRoles.roleOf("Skye")).isEqualTo(Role.INITIATOR);
        assertThat(AgentRoles.roleOf("jett")).isEqualTo(Role.DUELIST);
        assertThat(AgentRoles.roleOf("Veto")).isEqualTo(Role.SENTINEL);
        assertThat(AgentRoles.roleOf("Clove")).isEqualTo(Role.CONTROLLER);
    }

    @Test
    void unknownOrMissingAgentIsUnknown() {
        assertThat(AgentRoles.roleOf(null)).isEqualTo(Role.UNKNOWN);
        assertThat(AgentRoles.roleOf("Nobody")).isEqualTo(Role.UNKNOWN);
    }
}
