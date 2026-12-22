package com.huziyang.sophisticatedadditions.alchemy;

public enum AlchemyTarget {
	PLAYERS_ONLY("players"),
	ENTITIES_ONLY("entities"),
	BOTH("both");

	private final String key;

	AlchemyTarget(String key) {
		this.key = key;
	}

	public String key() {
		return key;
	}

	public AlchemyTarget next() {
		AlchemyTarget[] values = values();
		return values[(ordinal() + 1) % values.length];
	}

	public static AlchemyTarget byKey(String key) {
		for (AlchemyTarget target : values()) {
			if (target.key.equals(key)) {
				return target;
			}
		}
		return PLAYERS_ONLY;
	}
}
