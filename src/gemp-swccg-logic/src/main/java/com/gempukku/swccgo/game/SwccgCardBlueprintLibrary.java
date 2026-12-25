package com.gempukku.swccgo.game;

import com.gempukku.swccgo.common.BlueprintModifiers;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;

// The class represents a library of all the Star Wars CCG cards
// available in Gemp-Swccg.
//
// One library is shared by every thread on the server, and blueprints are loaded lazily on first use,
// so the loaded blueprints are kept in concurrent maps and each id is built at most once. The alternate-id
// mappings are only written in the constructor and are final, so they are safely published.
//
public class SwccgCardBlueprintLibrary {
    private final String[] _packageNames =
            new String[]{
                    ".light", ".dark"
            };
    private final Map<String, SwccgCardBlueprint> _blueprintMap = new ConcurrentHashMap<String, SwccgCardBlueprint>();
    // Ids that have no card. ConcurrentHashMap can't hold null, so they are remembered here instead.
    private final Set<String> _unknownBlueprintIds = ConcurrentHashMap.newKeySet();
    // Reverse of _blueprintMap, so a save can refer to a blueprint by id instead of copying it. Keyed by
    // identity (each loaded blueprint is its own object) and synchronized, because it is filled from any
    // thread. It is only read when a game is saved, so the lock is off the hot lookup path.
    private final Map<SwccgCardBlueprint, String> _blueprintIds =
            Collections.synchronizedMap(new IdentityHashMap<SwccgCardBlueprint, String>());

    private final Map<String, String> _blueprintMapping = new HashMap<String, String>();
    private final Map<String, Set<String>> _fullBlueprintMapping = new HashMap<String, Set<String>>();

    public SwccgCardBlueprintLibrary() {
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(SwccgCardBlueprintLibrary.class.getResourceAsStream("/blueprintMapping.txt"), "UTF-8"));
            try {
                String line;

                while ((line = bufferedReader.readLine()) != null) {
                    if (!line.startsWith("#")) {
                        String[] split = line.split(",");
                        _blueprintMapping.put(split[0], split[1]);
                        addAlternatives(split[0], split[1]);
                    }
                }
            } finally {
                bufferedReader.close();
            }
        } catch (IOException exp) {
            throw new RuntimeException("Problem loading blueprint mapping", exp);
        }
    }

    public String getBaseBlueprintId(String blueprintId) {
        blueprintId = stripBlueprintModifiers(blueprintId);
        String base = _blueprintMapping.get(blueprintId);
        if (base != null)
            return base;
        return blueprintId;
    }

    private void addAlternatives(String newBlueprint, String existingBlueprint) {
        Set<String> existingAlternates = _fullBlueprintMapping.get(existingBlueprint);
        if (existingAlternates != null) {
            for (String existingAlternate : existingAlternates) {
                addAlternative(newBlueprint, existingAlternate);
                addAlternative(existingAlternate, newBlueprint);
            }
        }
        addAlternative(newBlueprint, existingBlueprint);
        addAlternative(existingBlueprint, newBlueprint);
    }

    private void addAlternative(String from, String to) {
        Set<String> list = _fullBlueprintMapping.get(from);
        if (list == null) {
            list = new HashSet<String>();
            _fullBlueprintMapping.put(from, list);
        }
        list.add(to);
    }

    public Set<String> getAllAlternates(String blueprintId) {
        return _fullBlueprintMapping.get(blueprintId);
    }

    public boolean hasAlternateInSet(String blueprintId, int setNo) {
        Set<String> alternatives = _fullBlueprintMapping.get(blueprintId);
        if (alternatives != null)
            for (String alternative : alternatives)
                if (alternative.startsWith(setNo + "_"))
                    return true;

        return false;
    }

    public SwccgCardBlueprint getSwccgoCardBlueprint(String blueprintId) {
        try {
            // fail if a marker is repeated
            if (BlueprintModifiers.hasRepeatedModifier(blueprintId))
                return null;

            boolean alternateImage = isAlternateImage(blueprintId);
            blueprintId = stripBlueprintModifiers(blueprintId);

            // An alternate-image (ALT, "^") printing whose current card image prints game text of its own has a class
            // of its own (CardSSS_NNNai, docs/legacy-versions.md "AI printings"); every other ALT printing plays as the
            // base card.
            if (alternateImage) {
                String alternateImageId = alternateImageClassId(blueprintId);
                if (alternateImageId != null && !_blueprintMapping.containsKey(alternateImageId)) {
                    SwccgCardBlueprint alternateImageBlueprint = getOrLoadBlueprint(alternateImageId);
                    if (alternateImageBlueprint != null)
                        return alternateImageBlueprint;
                }
            }

            return getOrLoadBlueprint(blueprintId);
        }
        catch (IllegalArgumentException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Gets the id of the class an alternate-image printing has of its own: 203_24 -> 203_24ai, 204_35_BACK -> 204_35ai_BACK.
     * @param blueprintId the blueprint id without modifiers
     * @return the id, or null if the id is not a plain card number
     */
    public static String alternateImageClassId(String blueprintId) {
        String[] parts = blueprintId.split("_");
        if (parts.length < 2 || parts.length > 3 || !parts[1].matches("\\d+"))
            return null;
        return parts[0] + "_" + parts[1] + ALTERNATE_IMAGE_SUFFIX + (parts.length == 3 ? "_" + parts[2] : "");
    }

    public SwccgCardBlueprint getSwccgoCardBlueprintBack(String blueprintId) {
        try {
            blueprintId = stripBlueprintModifiers(blueprintId);

            if (!blueprintId.contains("_BACK")) {
                blueprintId = blueprintId + "_BACK";
            }

            return getOrLoadBlueprint(blueprintId);
        }
        catch (IllegalArgumentException e) {
            e.printStackTrace();
        }
        return null;
    }

    private SwccgCardBlueprint getOrLoadBlueprint(String blueprintId) {
        SwccgCardBlueprint blueprint = _blueprintMap.get(blueprintId);
        if (blueprint != null)
            return blueprint;
        if (_unknownBlueprintIds.contains(blueprintId))
            return null;

        // Builds the blueprint once even if several threads ask for it at the same time.
        // getBlueprint never touches _blueprintMap, so this compute never recurses into the map.
        // The reverse id is recorded inside the same compute, before the blueprint is visible to anyone,
        // so every blueprint this library hands out can be named by getLoadedBlueprintId.
        blueprint = _blueprintMap.computeIfAbsent(blueprintId, this::loadAndRegister);
        if (blueprint == null)
            _unknownBlueprintIds.add(blueprintId);
        return blueprint;
    }

    private SwccgCardBlueprint loadAndRegister(String blueprintId) {
        SwccgCardBlueprint blueprint = getBlueprint(blueprintId);
        if (blueprint != null)
            _blueprintIds.put(blueprint, blueprintId);
        return blueprint;
    }

    /**
     * Gets the id a blueprint was loaded under.
     * @param blueprint a blueprint returned by this library
     * @return the blueprint id (ending in _BACK for a back side), or null if this library did not load it
     */
    public String getLoadedBlueprintId(SwccgCardBlueprint blueprint) {
        return _blueprintIds.get(blueprint);
    }

    public String stripBlueprintModifiers(String blueprintId) {
        return BlueprintModifiers.strip(blueprintId);
    }

    public boolean isFoil(String blueprintId) {
        return BlueprintModifiers.isFoil(blueprintId);
    }

    public boolean isAlternateImage(String blueprintId) {
        return BlueprintModifiers.isAlternateImage(blueprintId);
    }

    public boolean isLarge(String blueprintId) {
        return BlueprintModifiers.isLarge(blueprintId);
    }

    private SwccgCardBlueprint getBlueprint(String blueprintId) {
        if (_blueprintMapping.containsKey(blueprintId))
            return getBlueprint(_blueprintMapping.get(blueprintId));

        String[] blueprintParts = blueprintId.split("_");
        if (blueprintParts.length < 2) // no card number at all: an unknown card, as any other
            return null;

        String setNumber = blueprintParts[0];
        String cardNumber = stripBlueprintModifiers(blueprintParts[1]);
        String backIndicator = blueprintParts.length > 2 ? blueprintParts[2] : null;

        for (String packageName : _packageNames) {
            SwccgCardBlueprint blueprint = null;
            try {
                blueprint = tryLoadingFromPackage(packageName, setNumber, cardNumber, backIndicator);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            } catch (InstantiationException e) {
                e.printStackTrace();
            } catch (NumberFormatException e) {
                e.printStackTrace();
                throw new RuntimeException("Problem loading blueprint mapping for " + packageName + "," + setNumber + "," + cardNumber + "," + backIndicator);
            }
            if (blueprint != null)
                return blueprint;
        }

        return null;

        // TODO: throw new IllegalArgumentException("Didn't find card with blueprintId: " + blueprintId);
    }

    private SwccgCardBlueprint tryLoadingFromPackage(String packageName, String setNumber, String cardNumber, String backIndicator) throws IllegalAccessException, InstantiationException {
        try {
            String clazzName = "com.gempukku.swccgo.cards.set" + setNumber + packageName + ".Card" + setNumber + "_" + normalizeId(cardNumber);
            if (backIndicator != null && !backIndicator.isEmpty()) {
                clazzName = clazzName + "_" + backIndicator;
            }
            Class clazz = Class.forName(clazzName);
            return (SwccgCardBlueprint) clazz.newInstance();
        } catch (ClassNotFoundException e) {
            // Ignore
            return null;
        }
    }

    /** Suffix of a Legacy alternate-image (AI) printing that has a class of its own, e.g. 2250_45ai -> Card2250_045ai. */
    private static final String ALTERNATE_IMAGE_SUFFIX = "ai";

    private String normalizeId(String blueprintPart) {
        // Text state of one printing (docs/legacy-versions.md, "Text states"): 2_45d -> Card2_045d, 1250_45aio -> Card1250_045aio
        String textState = com.gempukku.swccgo.common.TextState.paddedCardNumber(blueprintPart);
        if (textState != null)
            return textState;
        if (blueprintPart.endsWith(ALTERNATE_IMAGE_SUFFIX) && blueprintPart.length() > ALTERNATE_IMAGE_SUFFIX.length())
            return normalizeId(blueprintPart.substring(0, blueprintPart.length() - ALTERNATE_IMAGE_SUFFIX.length())) + ALTERNATE_IMAGE_SUFFIX;
        int id = Integer.parseInt(blueprintPart);
        if (id < 10)
            return "00" + id;
        else if (id < 100)
            return "0" + id;
        else
            return String.valueOf(id);
    }
}
