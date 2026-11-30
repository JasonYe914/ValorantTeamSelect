package com.example.Valorant_Team_picker.team;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class AgentRoles {
    private static final Map<String, Role> ROLE_BY_AGENT = buildRoleMap();

    private AgentRoles() {
    }

    public static Role roleOf(String agent) {
        if (agent == null) {
            return Role.UNKNOWN;
        }
        String key = agent.trim().toLowerCase(Locale.ROOT);
        return ROLE_BY_AGENT.getOrDefault(key, Role.UNKNOWN);
    }

    private static Map<String, Role> buildRoleMap() {
        Map<String, Role> roles = new HashMap<>();
        register(roles, Role.DUELIST,
                List.of("jett", "phoenix", "reyna", "raze", "yoru", "neon", "iso", "waylay"));
        register(roles, Role.INITIATOR,
                List.of("sova", "breach", "skye", "kay/o", "kayo", "fade", "gekko", "tejo"));
        register(roles, Role.CONTROLLER,
                List.of("brimstone", "viper", "omen", "astra", "harbor", "clove"));
        register(roles, Role.SENTINEL,
                List.of("sage", "cypher", "killjoy", "chamber", "deadlock", "vyse", "veto"));
        return roles;
    }

    private static void register(Map<String, Role> roles, Role role, List<String> agents) {
        for (String agent : agents) {
            roles.put(agent, role);
        }
    }
}
