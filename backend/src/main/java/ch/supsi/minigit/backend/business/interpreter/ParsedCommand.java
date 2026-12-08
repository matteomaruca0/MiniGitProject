package ch.supsi.minigit.backend.business.interpreter;

import java.util.List;
import java.util.Map;

public record ParsedCommand(CommandSynopsis synopsis, Map<String, String> flags, List<String> arguments) {

    public ParsedCommand {
        flags = Map.copyOf(flags);
        arguments = List.copyOf(arguments);
    }

    public boolean hasFlag(String name) {
        return this.flags.containsKey(name);
    }

    public String getFlagValue(String name) {
        return this.flags.get(name);
    }
}
