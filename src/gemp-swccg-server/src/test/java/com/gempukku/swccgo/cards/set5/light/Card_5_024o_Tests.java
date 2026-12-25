package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_024o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("haven", "5_24o");
                    put("yavin", "1_135");
                    put("hoth", "3_55");
                    put("alderaan", "1_121");
                    put("sullust", "9_60");
                    put("rendezvous", "7_123");
                    put("kessel", "1_126");
                    put("xwing", "1_146");
                    put("pilot", "2_23");
                    put("falcon", "1_143");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("alter", "1_234");
                    put("vader", "1_168");
                    put("tie", "1_304");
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
    public void HavenPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("haven").getBlueprint();

        assertEquals("Haven", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void HavenPrintedDeploysOnlyOnTheFiveNamedSystems() {
        var scn = GetScenario();
        var haven = scn.GetLSCard("haven");
        var yavin = scn.GetLSCard("yavin");
        var hoth = scn.GetLSCard("hoth");
        var alderaan = scn.GetLSCard("alderaan");
        var sullust = scn.GetLSCard("sullust");
        var rendezvous = scn.GetLSCard("rendezvous");
        var kessel = scn.GetLSCard("kessel");
        scn.StartGame();
        for (var system : new PhysicalCardImpl[] {yavin, hoth, alderaan, sullust, rendezvous, kessel})
            scn.MoveLocationToTable(system);
        scn.MoveCardsToLSHand(haven);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(haven);
        assertTrue(scn.LSHasCardChoicesAvailable(yavin, hoth, alderaan, sullust, rendezvous));
        assertFalse(scn.LSHasCardChoiceAvailable(kessel));
    }

    /** Force used to deploy the card to the system. */
    private int DeployCostTo(String name, String system, boolean haven) {
        var scn = GetScenario();
        var card = scn.GetLSCard(name);
        var to = scn.GetLSCard(system);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(to, scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("luke"));
        if (haven)
            scn.AttachCardsTo(scn.GetLSCard("yavin"), scn.GetLSCard("haven"));
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(card);
        scn.LSChooseCard(name.equals("xwing") ? to : scn.GetLSCard("falcon"));
        if (name.equals("pilot"))
            scn.LSChoose("Pilot");
        scn.PassAllResponses();
        assertFalse(scn.GetLSHand().contains(card));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void HavenPrintedYourStarshipsDeployForTwoLessAndPilotsForOneLessHere() {
        var scn = GetScenario();
        assertEquals(2, DeployCostTo("xwing", "yavin", false));
        assertEquals(0, DeployCostTo("xwing", "yavin", true));
        assertEquals(2, DeployCostTo("xwing", "kessel", true));
        assertEquals(2, DeployCostTo("pilot", "yavin", false));
        assertEquals(1, DeployCostTo("pilot", "yavin", true));
    }

    @Test
    public void HavenPrintedMayAddOneBattleDestinyWhenBattlingHere() {
        var scn = GetScenario();
        var haven = scn.GetLSCard("haven");
        var yavin = scn.GetLSCard("yavin");
        var falcon = scn.GetLSCard("falcon");
        var luke = scn.GetLSCard("luke");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.AttachCardsTo(yavin, haven);
        scn.MoveCardsToLocation(yavin, falcon, tie);
        scn.BoardAsPilot(falcon, luke);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(yavin);
        scn.PassAllResponses();
        assertTrue(scn.LSCardActionAvailable(haven));
        scn.LSUseCardAction(haven);
        scn.PassAllResponses();
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(haven));
        scn.LSPass();
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void HavenPrintedIsCanceledIfOpponentControlsThisSystem() {
        var scn = GetScenario();
        var haven = scn.GetLSCard("haven");
        var yavin = scn.GetLSCard("yavin");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.AttachCardsTo(yavin, haven);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(yavin, haven));
        scn.MoveCardsToLocation(yavin, tie);
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.LOST_PILE, haven);
    }

    @Test
    public void HavenPrintedIsImmuneToAlter() {
        var scn = GetScenario();
        var haven = scn.GetLSCard("haven");
        var yavin = scn.GetLSCard("yavin");
        var alter = scn.GetDSCard("alter");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.AttachCardsTo(yavin, haven);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(alter));
    }
}
