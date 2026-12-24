package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_2_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("zutton", "2_24");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("tarkin", "1_179");
                    put("motti", "1_164");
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
    public void ZuttonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("zutton").getBlueprint();

        assertEquals("Zutton", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.SNIVVIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side battles Luke at the Marketplace; it is about to draw battle destiny. */
    private void SkipToBattleDestiny(VirtualTableScenario scn, PhysicalCardImpl zuttonsLocation, int destiny) {
        var zutton = scn.GetLSCard("zutton");
        var luke = scn.GetLSCard("luke");
        var tarkin = scn.GetDSCard("tarkin");
        var motti = scn.GetDSCard("motti");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(zuttonsLocation, zutton);
        scn.MoveCardsToLocation(dsLocation, luke, scn.GetDSFiller(1), tarkin, motti);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsLocation);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        scn.PassWeaponsSegmentActions();
    }

    @Test
    public void ZuttonMayUseOneForceToReduceOpponentsTotalBattleDestinyByOne() {
        var scn = GetScenario();
        var zutton = scn.GetLSCard("zutton");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        SkipToBattleDestiny(scn, dsLocation, 5);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(zutton);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.DSChooseYes();
        scn.PassDestinyDrawResponses();
        assertEquals(5 - 1, scn.GetDSTotalDestiny());
    }

    @Test
    public void ZuttonDoesNotReduceTotalBattleDestinyBelowZero() {
        var scn = GetScenario();
        var zutton = scn.GetLSCard("zutton");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        SkipToBattleDestiny(scn, dsLocation, 0);
        scn.LSUseCardAction(zutton);
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassDestinyDrawResponses();
        assertEquals(0, scn.GetDSTotalDestiny());
    }

    @Test
    public void ZuttonMayNotReduceBattleDestinyElsewhere() {
        var scn = GetScenario();
        var zutton = scn.GetLSCard("zutton");

        scn.StartGame();
        var lsLocation = scn.GetLSStartingLocation();
        SkipToBattleDestiny(scn, lsLocation, 5);
        assertFalse(scn.LSCardActionAvailable(zutton));
    }
}
