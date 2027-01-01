package com.gempukku.swccgo.cards.set9.light;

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

/** Defiance */
public class Card_9_067_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_67"); // Defiance
                    put("battery", "9_89"); // Heavy Turbolaser Battery
                    put("system", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("devastator", "1_301"); // Devastator
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DefianceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Defiance", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getPower(), scn.epsilon);
        assertEquals(6, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(9, card.getDeployCost(), scn.epsilon);
        assertEquals(10, card.getForfeit(), scn.epsilon);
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
    public void DefianceHasPermanentPilotOfAbilityTwo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetLSCard("card"));
        assertEquals(2, scn.GetLSAbilityAtLocation(scn.GetLSCard("system")));
        assertEquals(8, scn.GetPower(scn.GetLSCard("card")));
    }

    /** Defiance fires Heavy Turbolaser Battery, which subtracts 1 against Devastator with armor 6 and draws two destiny. */
    private void FireAtDevastator(VirtualTableScenario scn, int destiny1, int destiny2) {
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetLSCard("card"), scn.GetDSCard("devastator"));
        scn.AttachCardsTo(scn.GetLSCard("card"), scn.GetLSCard("battery"));
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("system"));
        scn.PrepareLSDestiny(destiny1);
        scn.PrepareLSDestiny(destiny2);
        scn.LSUseCardAction(scn.GetLSCard("battery"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("devastator"));
        scn.PassAllResponses();
    }

    @Test
    public void DefianceAddsTwoToEachWeaponDestinyDrawAndCapitalStarshipItHitsLosesFivePower() {
        var scn = GetScenario();
        scn.StartGame();
        FireAtDevastator(scn, 2, 2);
        assertTrue(scn.GetDSCard("devastator").isHit());
        assertEquals(9 - 5, scn.GetPower(scn.GetDSCard("devastator")));
    }

    @Test
    public void DefianceMissesCapitalStarshipWhenTotalWithTwoAddedToEachDrawEqualsArmor() {
        var scn = GetScenario();
        scn.StartGame();
        FireAtDevastator(scn, 2, 1);
        assertFalse(scn.GetDSCard("devastator").isHit());
        assertEquals(9, scn.GetPower(scn.GetDSCard("devastator")));
    }
}
