package com.harukiyu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class WelcomeSession {

    private final UUID newcomerUUID;
    private final String newcomerName;
    private final long joinTime;
    private final List<UUID> welcomers;

    public WelcomeSession(UUID newcomerUUID, String newcomerName, long joinTime) {
        this.newcomerUUID = newcomerUUID;
        this.newcomerName = newcomerName;
        this.joinTime = joinTime;
        this.welcomers = Collections.synchronizedList(new ArrayList<>());
    }

    public UUID getNewcomerUUID() {
        return newcomerUUID;
    }

    public String getNewcomerName() {
        return newcomerName;
    }

    public long getJoinTime() {
        return joinTime;
    }

    public List<UUID> getWelcomers() {
        return welcomers;
    }

    public boolean hasWelcomed(UUID playerUUID) {
        return welcomers.contains(playerUUID);
    }

    public int addWelcomer(UUID playerUUID) {
        synchronized (welcomers) {
            if (welcomers.contains(playerUUID)) {
                return -1;
            }
            welcomers.add(playerUUID);
            return welcomers.size();
        }
    }

    public int getWelcomerCount() {
        return welcomers.size();
    }
}