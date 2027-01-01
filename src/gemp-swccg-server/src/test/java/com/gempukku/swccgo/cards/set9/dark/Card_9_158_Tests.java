package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Judicator */
public class Card_9_158_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("corvette", "1_140"); // Corellian Corvette
                }},
                new HashMap<>() {{
                    put("card", "9_158"); // Judicator
                    put("system", "1_282"); // Dantooine
                    put("battery", "1_323"); // Turbolaser Battery
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JudicatorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Judicator", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getPower(), scn.epsilon);
        assertEquals(6, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.DEATH_STAR_II);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    @Test
    public void JudicatorHasPermanentPilotAndMayAddSixPilotsAndEightPassengers() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("card"));
        assertEquals(1, scn.GetDSAbilityAtLocation(scn.GetDSCard("system")));
        assertEquals(8, scn.GetPower(scn.GetDSCard("card")));
        assertEquals(8, scn.GetPassengerCapacity(scn.GetDSCard("card")));
    }

    /** Judicator fires Turbolaser Battery, which subtracts 5 against an X-wing with defense value 4 and draws two destiny. */
    private void FireAtXWing(VirtualTableScenario scn, int destiny1, int destiny2) {
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("card"), scn.GetLSCard("xwing"));
        scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetDSCard("battery"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("system"));
        scn.PrepareDSDestiny(destiny1);
        scn.PrepareDSDestiny(destiny2);
        scn.DSUseCardAction(scn.GetDSCard("battery"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
    }

    @Test
    public void JudicatorAddsTwoToEachWeaponDestinyDrawAndStarfighterItHitsHasNoPower() {
        var scn = GetScenario();
        scn.StartGame();
        FireAtXWing(scn, 3, 3);
        assertTrue(scn.GetLSCard("xwing").isHit());
        assertEquals(0, scn.GetPower(scn.GetLSCard("xwing")));
    }

    @Test
    public void JudicatorMissesStarfighterWhenTotalWithTwoAddedToEachDrawEqualsDefenseValue() {
        var scn = GetScenario();
        scn.StartGame();
        FireAtXWing(scn, 3, 2);
        assertFalse(scn.GetLSCard("xwing").isHit());
        assertEquals(3, scn.GetPower(scn.GetLSCard("xwing")));
    }
}
