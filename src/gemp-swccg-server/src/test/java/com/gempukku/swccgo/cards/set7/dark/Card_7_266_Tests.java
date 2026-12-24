package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_266_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("falcon", "1_143");
                    put("luke", "1_19");
                    put("yavin", "1_135");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("reactor", "7_266");
                    put("isd", "1_302");
                    put("beam", "2_115");
                    put("turbo", "1_323");
                    put("tie", "1_304");
                    put("dantooine", "1_282");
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
    public void TheyveShutDownTheMainReactorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("reactor").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** A Star Destroyer with a tractor beam and the Falcon with Luke (ability 4) are at Yavin 4; Dark Side targets the Falcon. */
    private void DSTargetsFalcon(VirtualTableScenario scn) {
        var falcon = scn.GetLSCard("falcon");
        var luke = scn.GetLSCard("luke");
        var yavin = scn.GetLSCard("yavin");
        var reactor = scn.GetDSCard("reactor");
        var isd = scn.GetDSCard("isd");
        var beam = scn.GetDSCard("beam");
        var dantooine = scn.GetDSCard("dantooine");
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(yavin, isd, falcon);
        scn.BoardAsPilot(falcon, luke);
        scn.AttachCardsTo(isd, beam);
        scn.MoveCardsToDSHand(reactor);
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(reactor);
        scn.DSChooseCard(falcon);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertInZone(Zone.USED_PILE, reactor);
    }

    @Test
    public void TheyveShutDownTheMainReactorKeepsTargetFromMovingUntilEndOfYourNextTurn() {
        var scn = GetScenario();
        //test1: not in Light Side's turn; the X-wing may
        //test2: again after the end of Dark Side's next turn
        var xwing = scn.GetLSCard("xwing");
        var falcon = scn.GetLSCard("falcon");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        DSTargetsFalcon(scn);
        scn.MoveCardsToLocation(yavin, xwing);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(falcon)); //test1
        assertTrue(scn.LSCardActionAvailable(xwing));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.LSCardActionAvailable(falcon)); //test2
    }

    @Test
    public void TheyveShutDownTheMainReactorKeepsTargetsPilotsFromApplyingAbilityForBattleDestiny() {
        var scn = GetScenario();
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        DSTargetsFalcon(scn);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(yavin);
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void TheyveShutDownTheMainReactorPilotsApplyAbilityForBattleDestinyWithoutIt() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var luke = scn.GetLSCard("luke");
        var yavin = scn.GetLSCard("yavin");
        var isd = scn.GetDSCard("isd");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, isd, falcon);
        scn.BoardAsPilot(falcon, luke);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(yavin);
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void TheyveShutDownTheMainReactorTargetsStarshipPresentWithArmedCapitalStarship() {
        var scn = GetScenario();
        //test1: only the opponent's starships there
        var xwing = scn.GetLSCard("xwing");
        var falcon = scn.GetLSCard("falcon");
        var yavin = scn.GetLSCard("yavin");
        var corvette = scn.GetLSCard("corvette");
        var reactor = scn.GetDSCard("reactor");
        var isd = scn.GetDSCard("isd");
        var turbo = scn.GetDSCard("turbo");
        var tie = scn.GetDSCard("tie");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(yavin, isd, tie, falcon, xwing);
        scn.MoveCardsToLocation(dantooine, corvette);
        scn.AttachCardsTo(isd, turbo);
        scn.MoveCardsToDSHand(reactor);
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(reactor);
        assertTrue(scn.DSHasCardChoicesAvailable(falcon, xwing));
        assertTrue(scn.DSHasCardChoicesNotAvailable(tie, isd, corvette)); //test1
    }

    @Test
    public void TheyveShutDownTheMainReactorCannotBePlayedWithoutWeaponOrTractorBeam() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var yavin = scn.GetLSCard("yavin");
        var reactor = scn.GetDSCard("reactor");
        var isd = scn.GetDSCard("isd");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, isd, falcon);
        scn.MoveCardsToDSHand(reactor);
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(reactor));
    }
}
