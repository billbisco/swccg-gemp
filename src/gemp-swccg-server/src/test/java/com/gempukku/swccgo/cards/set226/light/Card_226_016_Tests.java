package com.gempukku.swccgo.cards.set226.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_226_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hangar", "226_16");
                    put("survivor", "226_26");
                    put("speeder", "3_69");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("visage", "4_135");
                    put("trooper", "1_194");
                }},
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void JabiimStarshipHangarStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hangar").getBlueprint();
        assertEquals("Jabiim: Starship Hangar", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("hangar")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("hangar")));
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_26);
        }});
        assertEquals(ExpansionSet.SET_26, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private boolean LosesNoForceToVisage(String character, boolean aboardSpeeder) {
        var scn = GetScenario();
        var hangar = scn.GetLSCard("hangar");
        scn.StartGame();
        scn.MoveLocationToTable(hangar);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("visage"));
        scn.MoveCardsToLocation(hangar, scn.GetLSCard("speeder"), scn.GetLSCard(character));
        if (aboardSpeeder) scn.BoardAsPassenger(scn.GetLSCard("speeder"), scn.GetLSCard(character));
        return !scn.game().getModifiersQuerying().getModifiersAffectingCard(scn.gameState(),
                com.gempukku.swccgo.logic.modifiers.ModifierType.LIMIT_FORCE_LOSS_FROM_CARD, scn.GetDSCard("visage")).isEmpty();
    }

    @Test
    public void JabiimStarshipHangarPreventsForceLossToVisageOnlyWhileAJediSurvivorIsPresent() {
        assertTrue(LosesNoForceToVisage("survivor", false));
        assertFalse(LosesNoForceToVisage("survivor", true));
        assertFalse(LosesNoForceToVisage("luke", false));
    }
}
