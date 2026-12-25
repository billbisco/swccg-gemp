package com.gempukku.swccgo.cards.set1.dark;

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

public class Card_1_186_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mine", "1_162");
                    put("mine2", "1_162");
                    put("mine2", "1_162");
                    put("mos", "1_133");
                }},
                new HashMap<>() {{
                    put("lin", "1_186");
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
    public void LinV8mStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("lin").getBlueprint();

        assertEquals("LIN-V8M (Elleyein-Veeateemm)", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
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
    public void LinV8mDefusesOneMineAtSameSiteForOneForceAnyTimeDuringYourTurn() {
        var scn = GetScenario();
        var lin = scn.GetDSCard("lin");
        var mine = scn.GetLSCard("mine");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, lin);
        scn.MoveCardsToLocation(site, mine);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(lin, "'Defuse' mine");
        scn.DSChooseCard(mine);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, mine);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void LinV8mCannotDefuseAMineAtAnotherSite() {
        var scn = GetScenario();
        var lin = scn.GetDSCard("lin");
        var mine = scn.GetLSCard("mine");
        var mos = scn.GetLSCard("mos");

        scn.StartGame();
        scn.MoveLocationToTable(mos);
        scn.MoveCardsToLocation(mos, lin);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), mine);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(lin));
    }

    @Test
    public void LinV8mCannotDefuseDuringOpponentsTurnOrWithoutForce() {
        var scn = GetScenario();
        var lin = scn.GetDSCard("lin");
        var mine = scn.GetLSCard("mine");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, lin);
        scn.MoveCardsToLocation(site, mine);
        scn.DSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(lin));
    }

    @Test
    public void LinV8mDefusesOnlyOneMineEachTurn() {
        var scn = GetScenario();
        var lin = scn.GetDSCard("lin");
        var mine = scn.GetLSCard("mine");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, lin);
        scn.MoveCardsToLocation(site, mine, scn.GetLSCard("mine2"));
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(lin, "'Defuse' mine");
        scn.DSChooseCard(mine);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, mine);
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(lin, "'Defuse' mine"));
    }
}
