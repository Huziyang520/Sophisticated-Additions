package com.huziyang.sophisticatedadditions.alchemy;

public enum AlchemyEntityMatch {
	PLAYERS("players"),
	ENTITIES("entities"),
	PLAYERS_AND_ENTITIES("players_and_entities");

	private final String key;

	AlchemyEntityMatch(String key) {
		this.key = key;
	}

	public String key() {
		return key;
	}

	public AlchemyEntityMatch next() {
		AlchemyEntityMatch[] values = values();
		return values[(ordinal() + 1) % values.length];
	}

	public static AlchemyEntityMatch fromName(String name) {
		for (AlchemyEntityMatch value : values()) {
			if (value.name().equalsIgnoreCase(name) || value.key.equalsIgnoreCase(name)) {
				return value;
			}
		}
		return PLAYERS_AND_ENTITIES;
	}
}
