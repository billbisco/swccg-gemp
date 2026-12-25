package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Boba Fett, Prepared Hunter */
public class Card_601_002_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("card", "601_2"); // Boba Fett, Prepared Hunter
                    put("slave", "5_177"); // Slave I
                    put("tatooine", "1_289"); // Tatooine
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BobaFettPreparedHunterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Boba Fett, Prepared Hunter", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.JABBAS_PALACE);
            add(Icon.LEGACY_BLOCK_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
            add(Keyword.ASSASSIN);
        }});
    }

    @Test
    public void BobaFettPreparedHunterDeploysSimultaneouslyWithSlaveIFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("slave"), scn.GetDSCard("vader"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Reveal to deploy with Slave I");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("slave"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("slave"));
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("slave"), scn.GetDSCard("card")));
        assertEquals(force - 5 - 4, scn.GetDSForcePileCount());
    }

    @Test
    public void BobaFettPreparedHunterAddsToSlaveIWhilePiloting() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("slave"));
        scn.BoardAsPilot(scn.GetDSCard("slave"), scn.GetDSCard("card"));
        assertEquals(4 + 3, scn.GetPower(scn.GetDSCard("slave")));
        assertEquals(4 + 3, scn.GetManeuver(scn.GetDSCard("slave")));
        assertEquals(4 + 1, scn.GetHyperspeed(scn.GetDSCard("slave")));
    }

    private VirtualTableScenario GetBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("leia"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void BobaFettPreparedHunterDrawsBattleDestinyWhenUnableToOtherwise() {
        assertEquals(1, GetBattle().GetDSBattleDestinyCount());
    }

    @Test
    public void BobaFettPreparedHunterMayAddDestinyToTotalPowerInsteadAtSite() {
        var scn = GetBattle();
        int power = scn.GetDSTotalPower();
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Add destiny to total power");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSBattleDestinyCount());
        scn.SkipToEndOfPowerSegment(false);
        scn.PassAllResponses();
        assertEquals(power + 5 - 3, scn.GetUnpaidLSBattleDamage());
    }
}
