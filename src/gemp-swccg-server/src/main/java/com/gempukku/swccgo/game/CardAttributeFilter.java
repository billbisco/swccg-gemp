package com.gempukku.swccgo.game;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * The deck builder filters on uniqueness, errata, system, characteristic, species, Force icons, politics, ferocity and parsec.
 * Parsed once per request from the filter params; a param that is absent does not filter, a value that is not known
 * matches no card.
 */
class CardAttributeFilter {
    private Predicate<SwccgCardBlueprint> _uniqueness = blueprint -> true;
    private final String _errata;
    private final List<Predicate<SwccgCardBlueprint>> _faceFilters = new ArrayList<>();

    CardAttributeFilter(String[] filterParams) {
        String uniqueness = getValue(filterParams, "uniqueness");
        if (uniqueness != null) {
            Set<Uniqueness> accepted = getUniquenesses(uniqueness);
            _uniqueness = blueprint -> accepted.contains(getPrintedUniqueness(blueprint));
        }

        _errata = getValue(filterParams, "errata");

        String system = getValue(filterParams, "system");
        if (system != null)
            _faceFilters.add(blueprint -> blueprint.getCardCategory() == CardCategory.LOCATION
                    && blueprint.getSystemName() != null && system.equals(getSystemCode(blueprint.getSystemName())));

        String keywordName = getValue(filterParams, "keyword");
        if (keywordName != null) {
            Keyword keyword = getEnum(Keyword.class, keywordName);
            _faceFilters.add(blueprint -> keyword != null && blueprint.hasKeyword(keyword));
        }

        String speciesName = getValue(filterParams, "species");
        if (speciesName != null) {
            Species species = getEnum(Species.class, speciesName);
            _faceFilters.add(blueprint -> species != null && blueprint.hasSpeciesAttribute() && blueprint.getSpecies() == species);
        }

        addNumberFilter(filterParams, "lightForce", blueprint -> getForceIcons(blueprint, Icon.LIGHT_FORCE));
        addNumberFilter(filterParams, "darkForce", blueprint -> getForceIcons(blueprint, Icon.DARK_FORCE));
        addNumberFilter(filterParams, "politics", blueprint -> blueprint.hasPoliticsAttribute() ? blueprint.getPolitics() : null);
        addNumberFilter(filterParams, "ferocity", blueprint -> blueprint.hasFerocityAttribute() ? blueprint.getFerocity() : null);
        addNumberFilter(filterParams, "parsec", blueprint -> blueprint.getCardCategory() == CardCategory.LOCATION
                && blueprint.getCardSubtype() == CardSubtype.SYSTEM ? Float.valueOf(blueprint.getParsec()) : null);
    }

    /**
     * Uniqueness and errata belong to the whole card, so they are checked once for a double-sided card.
     */
    boolean acceptsCard(String blueprintId, SwccgCardBlueprint front, SwccgCardBlueprintLibrary library) {
        return _uniqueness.test(front) && (_errata == null || ErrataCards.of(library).accepts(_errata, blueprintId, library));
    }

    /**
     * Checks everything that can differ between the two sides of a double-sided card.
     */
    boolean acceptsFace(SwccgCardBlueprint blueprint) {
        for (Predicate<SwccgCardBlueprint> filter : _faceFilters) {
            if (!filter.test(blueprint))
                return false;
        }
        return true;
    }

    /**
     * A system name as it is written in a filter param, which may not contain spaces: "Yavin 4" is "Yavin_4", "D'Qar" is
     * "D_Qar". The blown away side of a system goes with the system.
     */
    static String getSystemCode(String systemName) {
        return systemName.replace(" (Blown Away)", "").replaceAll("[^A-Za-z0-9]", "_");
    }

    static Uniqueness getPrintedUniqueness(SwccgCardBlueprint blueprint) {
        // Objectives have no uniqueness at all; they print no dot, like an unrestricted card
        return blueprint.getUniqueness() != null ? blueprint.getUniqueness() : Uniqueness.UNRESTRICTED;
    }

    private static Set<Uniqueness> getUniquenesses(String value) {
        Set<Uniqueness> result = EnumSet.noneOf(Uniqueness.class);
        for (Uniqueness uniqueness : Uniqueness.values()) {
            boolean accepted = switch (value) {
                case "DOTS_2_OR_MORE" -> !uniqueness.isPerSystem() && uniqueness != Uniqueness.UNRESTRICTED && uniqueness.getValue() >= 2;
                case "ANY_DIAMOND" -> uniqueness.isPerSystem();
                default -> uniqueness.name().equals(value);
            };
            if (accepted)
                result.add(uniqueness);
        }
        return result;
    }

    private static Float getForceIcons(SwccgCardBlueprint blueprint, Icon icon) {
        return blueprint.getCardCategory() == CardCategory.LOCATION ? Float.valueOf(blueprint.getIconCount(icon)) : null;
    }

    private void addNumberFilter(String[] filterParams, String name, Function<SwccgCardBlueprint, Float> attribute) {
        String compare = getValue(filterParams, name + "Compare");
        String value = getValue(filterParams, name);
        if (compare == null || value == null)
            return;

        Float number = getNumber(value);
        _faceFilters.add(blueprint -> {
            Float printed = attribute.apply(blueprint);
            return number != null && printed != null && SortAndFilterCards.isAttributeValueAccepted(compare, number, printed);
        });
    }

    private static Float getNumber(String value) {
        try {
            return Float.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static <T extends Enum<T>> T getEnum(Class<T> type, String name) {
        try {
            return Enum.valueOf(type, name);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static String getValue(String[] filterParams, String name) {
        String prefix = name + ":";
        for (String filterParam : filterParams) {
            if (filterParam.startsWith(prefix) && filterParam.length() > prefix.length())
                return filterParam.substring(prefix.length());
        }
        return null;
    }
}
