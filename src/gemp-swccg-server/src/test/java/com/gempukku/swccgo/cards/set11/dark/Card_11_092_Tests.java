package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_11_092_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("amidala", "12_22");
                    put("senate", "12_75");
                    put("corridor", "1_134");
                }},
                new HashMap<>() {{
                    put("card", "11_92");
                    put("maul", "11_54");
                    put("trace", "11_80");
                    put("trooper", "1_194");
                }},
                60, 60,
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
    public void DesertLandingSiteStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tatooine: Desert Landing Site", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
            add(Icon.EPISODE_I);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DESERT);
        }});
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void DesertLandingSiteForceIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        assertEquals(0, scn.GetLSIconsOnLocation(card));
        assertEquals(2, scn.GetDSIconsOnLocation(card));
    }

    @Test
    public void DesertLandingSiteMaulDeploysFreeHere() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var maul = scn.GetDSCard("maul");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToDSHand(maul);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(maul, card);
        assertAtLocation(card, maul);
        assertEquals(force, scn.GetDSForcePileCount());
    }

    private void maulWithTrace(VirtualTableScenario scn) {
        var card = scn.GetDSCard("card");
        var senate = scn.GetLSCard("senate");
        var maul = scn.GetDSCard("maul");
        var trace = scn.GetDSCard("trace");
        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(card, maul);
        scn.MoveCardsToDSSideOfTable(trace);
    }

    @Test
    public void DesertLandingSiteForceDrainPlusTwoWithMaulHereAndIfTheTraceWasCorrectOnTable() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");

        maulWithTrace(scn);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(card);
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }

    @Test
    public void DesertLandingSiteOpponentMayNotForceDrainHereWithAmidalaAtABattlegroundSite() {
        var scn = GetScenario();
        var lsite = scn.GetLSStartingLocation();
        var amidala = scn.GetLSCard("amidala");
        var card = scn.GetDSCard("card");

        maulWithTrace(scn);
        scn.MoveCardsToLocation(lsite, amidala);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSForceDrainAvailable(card));
    }

    @Test
    public void DesertLandingSiteOpponentMayNotForceDrainHereWithAmidalaCaptive() {
        var scn = GetScenario();
        var dsite = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        var amidala = scn.GetLSCard("amidala");
        var card = scn.GetDSCard("card");

        maulWithTrace(scn);
        scn.MoveCardsToLocation(dsite, trooper);
        scn.CaptureCardWith(trooper, amidala);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSForceDrainAvailable(card));
    }

    @Test
    public void DesertLandingSiteAmidalaAtANonBattlegroundSiteDoesNotStopTheForceDrain() {
        var scn = GetScenario();
        var corridor = scn.GetLSCard("corridor");
        var amidala = scn.GetLSCard("amidala");
        var card = scn.GetDSCard("card");

        maulWithTrace(scn);
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, amidala);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSForceDrainAvailable(card));
    }
}
