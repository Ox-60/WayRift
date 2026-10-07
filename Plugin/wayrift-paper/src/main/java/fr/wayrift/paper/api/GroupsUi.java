package fr.wayrift.paper.api;

import fr.wayrift.groups.domain.Group;
import org.bukkit.entity.Player;

public interface GroupsUi {
    void open(Player viewer, Group group);
}
