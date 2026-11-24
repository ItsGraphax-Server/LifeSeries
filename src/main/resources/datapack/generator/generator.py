import json, os, re

# region CONFIG
CONFIG = {
    "root": ".",
    "defaults": {"data": f"{os.environ['HOME']}/dev/minecraft/defaults/data"},
    "ores": {
        "targets": {
            "ore_coal.*": 1 / 3,
            "ore_copper.*": 1 / 6,
            "ore_iron.*": 1 / 3.3,
            "ore_gold.*": 1 / 6,
            "ore_diamond.*": 1 / 2.5,
            "ore_ancient_debris.*": 1 / 3,
            "ore_lapis.*": 1 / 5,
            "ore_quartz.*": 1 / 5,
            "ore_redstone.*": 1 / 8,
        },
    },
    "disabled_structures": {
        "targets": ["villages", "trial_chambers", "nether_complexes"]
    },
    "misc": {"ore_veins_enabled": False},
}
# endregion


def ores():
    PLACED_FEATURE_SUFFIX = "data/minecraft/worldgen/placed_feature"

    def makeOreFeature(file: str, regex: str):
        with open(
            f"{CONFIG['defaults']['data']}/{PLACED_FEATURE_SUFFIX}/{file}"
        ) as ofile:
            obj = json.load(ofile)

        obj["placement"].insert(
            1,
            {
                "type": "minecraft:random_chance",
                "chance": CONFIG["ores"]["targets"][regex],
            },
        )

        with open(f"{CONFIG['root']}/{PLACED_FEATURE_SUFFIX}/{file}", "w") as ofile:
            json.dump(obj, ofile)

    os.makedirs(f"{CONFIG['root']}/{PLACED_FEATURE_SUFFIX}", exist_ok=True)

    for path in os.listdir(f"{CONFIG['defaults']['data']}/{PLACED_FEATURE_SUFFIX}"):
        for regex in CONFIG["ores"]["targets"]:

            if re.match(regex, path):
                makeOreFeature(path, regex)
                break


def disableStructures():
    STRUCTURE_SET_SUFFIX = "data/minecraft/worldgen/structure_set"
    os.makedirs(f"{CONFIG['root']}/{STRUCTURE_SET_SUFFIX}", exist_ok=True)
    EMPTY = {
        "structures": [],
        "placement": {
            "type": "random_spread",
            "salt": 0,
            "separation": 16,
            "spacing": 17,
        },
    }

    for structure in CONFIG["disabled_structures"]["targets"]:
        with open(
            f"{CONFIG['root']}/{STRUCTURE_SET_SUFFIX}/{structure}.json",
            "w",
        ) as ofile:
            json.dump(EMPTY, ofile)


def misc():
    # Disable ore veins
    MATERIAL_RULE_SUFFIX = "/data/minecraft/worldgen/material_rule"
    os.makedirs(f"{CONFIG['root']}/{MATERIAL_RULE_SUFFIX}", exist_ok=True)
    with open(f"{CONFIG['defaults']['data']}/{MATERIAL_RULE_SUFFIX}/overworld.json") as ofile:
        defaultOverworldMaterialRules = json.load(ofile)
    if not CONFIG["misc"]["ore_veins_enabled"]:
        defaultOverworldMaterialRules["sequence"].remove("minecraft:overworld/copper_ore_vein")
        defaultOverworldMaterialRules["sequence"].remove("minecraft:overworld/iron_ore_vein")
    with open(f"{CONFIG['root']}/{MATERIAL_RULE_SUFFIX}/overworld.json", "w") as ofile:
        json.dump(defaultOverworldMaterialRules, ofile)


# endregion

# region MAIN
if __name__ == "__main__":
    ores()
    disableStructures()
    misc()
# endregion
