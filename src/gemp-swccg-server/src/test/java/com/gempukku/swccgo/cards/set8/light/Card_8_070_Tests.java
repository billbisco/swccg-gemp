package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

/** Endor: Bunker */
public class Card_8_070_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_70"); // Bunker
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("shield", "9_124"); // Endor Shield
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BunkerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Endor: Bunker", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.ENDOR);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
        }});
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void BunkerAddsOneToLightSideForceDrainHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSCard("card"));
        scn.PassForceDrainStartResponses();
        assertEquals(1 + 1, scn.GetForceDrainTotal());
    }

    private int GetLightBattleDestinyCount(String initiator) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.StartBattleAndSkipToWeaponsSegment(initiator, scn.GetLSCard("card"));
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void BunkerAddsOneBattleDestinyOnlyIfLightSideInitiatesBattleHere() {
        assertEquals(1 + 1, GetLightBattleDestinyCount(VirtualTableScenario.LS));
        assertEquals(1, GetLightBattleDestinyCount(VirtualTableScenario.DS));
    }

    @Test
    public void BunkerDarkSideMayDeployEndorShieldFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("shield"));
        scn.DSUseCardAction(scn.GetLSCard("card"), "Deploy Endor Shield from Reserve Deck");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("shield"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("card"), scn.GetDSCard("shield")));
        scn.LSPass();
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("shield"));
        assertFalse(scn.DSCardActionAvailable(scn.GetLSCard("card")));
    }
}
