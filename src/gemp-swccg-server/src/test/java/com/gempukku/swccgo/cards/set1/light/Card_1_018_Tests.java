package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lin", "1_18");
                }},
                new HashMap<>() {{
                    put("mine", "1_322");
                    put("mine2", "1_322");
                    put("mos", "1_295");
                }},
                40, 40,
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
    public void LinV8kStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("lin").getBlueprint();

        assertEquals("LIN-V8K (Elleyein-Veeatekay)", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(0, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.C1, card.getRarity());
    }

    @Test
    public void LinV8kDefusesOneMineAtSameSiteForOneForceAnyTimeDuringYourTurn() {
        var scn = GetScenario();
        var lin = scn.GetLSCard("lin");
        var mine = scn.GetDSCard("mine");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, lin);
        scn.MoveCardsToLocation(site, mine);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(lin, "'Defuse' mine");
        scn.LSChooseCard(mine);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, mine);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void LinV8kCannotDefuseAMineAtAnotherSite() {
        var scn = GetScenario();
        var lin = scn.GetLSCard("lin");
        var mine = scn.GetDSCard("mine");
        var mos = scn.GetDSCard("mos");

        scn.StartGame();
        scn.MoveLocationToTable(mos);
        scn.MoveCardsToLocation(mos, lin);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), mine);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(lin));
    }

    @Test
    public void LinV8kCannotDefuseDuringOpponentsTurnOrWithoutForce() {
        var scn = GetScenario();
        var lin = scn.GetLSCard("lin");
        var mine = scn.GetDSCard("mine");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, lin);
        scn.MoveCardsToLocation(site, mine);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(lin));
    }

    @Test
    public void LinV8kDefusesOnlyOneMineEachTurn() {
        var scn = GetScenario();
        var lin = scn.GetLSCard("lin");
        var mine = scn.GetDSCard("mine");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, lin);
        scn.MoveCardsToLocation(site, mine, scn.GetDSCard("mine2"));
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(lin, "'Defuse' mine");
        scn.LSChooseCard(mine);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, mine);
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(lin, "'Defuse' mine"));
    }
}
