package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_133_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rieekan", "3_16");
                }},
                new HashMap<>() {{
                    put("command", "8_133");
                    put("veers", "3_87");
                    put("igar", "8_94");
                    put("trooper1", "1_194");
                    put("propaganda", "7_230");
                    put("holotable", "2_145");
                    put("tarkin", "1_179");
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
    public void WellEarnedCommandStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("command").getBlueprint();

        assertEquals("Well-earned Command", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void WellEarnedCommandDeploysOnlyOnYourGeneralOrCommander() {
        var scn = GetScenario();
        //test1: your general and your commander
        //test2: not another character of yours, not the opponent's general
        var rieekan = scn.GetLSCard("rieekan");
        var command = scn.GetDSCard("command");
        var veers = scn.GetDSCard("veers");
        var igar = scn.GetDSCard("igar");
        var trooper1 = scn.GetDSCard("trooper1");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), veers, igar, trooper1, rieekan);
        scn.MoveCardsToDSHand(command);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(command);
        assertTrue(scn.DSHasCardChoicesAvailable(veers, igar)); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(trooper1, rieekan)); //test2
        scn.DSChooseCard(veers);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(veers, command));
    }

    /** Dark Side draws a battle destiny of 3 in a battle against Luke. Returns the total battle destiny. */
    private int TotalBattleDestiny(VirtualTableScenario scn, String bearer, boolean inBattle) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper1"), scn.GetLSCard("luke"), scn.GetDSCard("tarkin"));
        scn.MoveCardsToLocation(inBattle ? site : scn.GetLSStartingLocation(), scn.GetDSCard(bearer));
        scn.AttachCardsTo(scn.GetDSCard(bearer), scn.GetDSCard("command"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void WellEarnedCommandAddsOneToYourTotalBattleDestinyWhenBattling() {
        var scn = GetScenario();

        assertEquals(4, TotalBattleDestiny(scn, "veers", true));
    }

    @Test
    public void WellEarnedCommandAddsTwoToYourTotalBattleDestinyWhenOnIgar() {
        var scn = GetScenario();

        assertEquals(5, TotalBattleDestiny(scn, "igar", true));
    }

    @Test
    public void WellEarnedCommandAddsNothingToTotalBattleDestinyWhenBearerIsNotInBattle() {
        var scn = GetScenario();

        assertEquals(3, TotalBattleDestiny(scn, "veers", false));
    }

    @Test
    public void WellEarnedCommandTakesImperialPropagandaIntoHandOnceDuringEachOfYourControlPhases() {
        var scn = GetScenario();
        //test1: taken into hand
        //test2: once per control phase
        var command = scn.GetDSCard("command");
        var veers = scn.GetDSCard("veers");
        var propaganda = scn.GetDSCard("propaganda");

        scn.StartGame();
        scn.MoveCardsToBottomOfDSReserveDeck(propaganda);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), veers);
        scn.AttachCardsTo(veers, command);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(command, "Take card into hand from Reserve Deck");
        scn.DSChooseCard(propaganda);
        scn.PassAllResponses();
        assertInHand(propaganda); //test1
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(command)); //test2
    }

    @Test
    public void WellEarnedCommandAddsOneToYourForceDrainsAtHolosites() {
        var scn = GetScenario();
        //test1: Imperial Holotable
        //test2: not at another site
        var command = scn.GetDSCard("command");
        var veers = scn.GetDSCard("veers");
        var trooper1 = scn.GetDSCard("trooper1");
        var holotable = scn.GetDSCard("holotable");

        scn.StartGame();
        scn.MoveLocationToTable(holotable);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), veers);
        scn.MoveCardsToLocation(holotable, trooper1);
        scn.AttachCardsTo(veers, command);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(holotable);
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal()); //test1
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(1, scn.GetForceDrainTotal()); //test2
    }
}
