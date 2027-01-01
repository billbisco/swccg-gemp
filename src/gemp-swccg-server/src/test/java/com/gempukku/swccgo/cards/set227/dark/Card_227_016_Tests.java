package com.gempukku.swccgo.cards.set227.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Utapau: Pau City */
public class Card_227_016_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("blaster", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("card", "227_16"); // Utapau: Pau City
                    put("tyranus", "213_3"); // Darth Tyranus
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void UtapauPauCityStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Utapau: Pau City", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_27, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_27);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SEPARATIST);
            add(Icon.LIGHT_FORCE);
            add(Icon.EPISODE_I);
        }});
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void UtapauPauCityDarkSideActivatesOneForceDuringOpponentsTurnWhileControllingWithSeparatistLeader() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var tyranus = scn.GetDSCard("tyranus");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, tyranus);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(card, "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(card));
    }

    @Test
    public void UtapauPauCityDarkSideActivatesNothingWithLeaderWhoIsNotSeparatist() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, vader);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(card, "Activate"));
    }

    @Test
    public void UtapauPauCityLightSideUsesOneMoreForceToFireWeaponDuringBattleHere() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, luke, trooper);
        scn.AttachCardsTo(luke, blaster);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(card);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(blaster, "Fire");
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertEquals(force - (1 + 1), scn.GetLSForcePileCount());
    }
}
