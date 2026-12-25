package com.gempukku.swccgo.filters;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Interprets persona references in one Interrupt's modified game text. */
public final class InterruptPersonaReferences {
    private InterruptPersonaReferences() {
    }

    public static boolean mayTreatVaderAsMaulOrMara(SwccgGame game, PhysicalCard source) {
        return source.getBlueprint().getCardCategory() == CardCategory.INTERRUPT
                && game.getModifiersQuerying().hasGameTextModification(game.getGameState(), source,
                ModifyGameTextType.LEGACY__INTERRUPTS__VADER_MAY_BE_MAUL_OR_MARA_JADE);
    }

    /** 'Vader' on The Empire's Back may be treated as 'Galen' (Gift Of The Master). */
    private static boolean mayTreatVaderAsGalen(SwccgGame game, PhysicalCard source) {
        return game.getModifiersQuerying().hasGameTextModification(game.getGameState(), source,
                ModifyGameTextType.LEGACY__THE_EMPIRES_BACK__VADER_MAY_BE_TREATED_AS_GALEN);
    }

    /** Capture the interpretation when constructing the action/filter, including lasting results. */
    public static Filter vader(SwccgGame game, PhysicalCard source) {
        Filter vader = mayTreatVaderAsMaulOrMara(game, source)
                ? Filters.or(Filters.Vader, Filters.Maul, Filters.Mara_Jade) : Filters.Vader;
        return mayTreatVaderAsGalen(game, source) ? Filters.or(vader, Filters.Galen) : vader;
    }

    /** Personas whose uniqueness/deployment restrictions may satisfy a Vader reference. */
    public static Set<Persona> vaderPersonas(SwccgGame game, PhysicalCard source) {
        Set<Persona> personas = new HashSet<Persona>(mayTreatVaderAsMaulOrMara(game, source)
                ? Set.of(Persona.VADER, Persona.MAUL, Persona.MARA_JADE) : Set.of(Persona.VADER));
        if (mayTreatVaderAsGalen(game, source))
            personas.add(Persona.GALEN);
        return personas;
    }

    /** Separate optional interpretations for negated references, counts and lasting results. */
    public static List<Filter> vaderInterpretations(SwccgGame game, PhysicalCard source) {
        return mayTreatVaderAsMaulOrMara(game, source)
                ? List.of(Filters.Vader, Filters.or(Filters.Maul, Filters.Mara_Jade))
                : List.of(Filters.Vader);
    }

    public static boolean isVaderName(SwccgGame game, PhysicalCard source, String name) {
        return "Vader".equals(name) || (mayTreatVaderAsMaulOrMara(game, source)
                && ("Maul".equals(name) || "Mara Jade".equals(name)));
    }
}
