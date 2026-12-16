package com.example.gomoku.LobbyAndChats;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class GroupManager {
    private Map<String, Group> groups = new ConcurrentHashMap<>();

    public void registerGroup(Group group) {
        groups.put(group.getGroupId(), group);
    }

    public Group getGroup(String groupId) {
        return groups.get(groupId);
    }

    public void remove(String groupId) {
        groups.remove(groupId);
    }

}
