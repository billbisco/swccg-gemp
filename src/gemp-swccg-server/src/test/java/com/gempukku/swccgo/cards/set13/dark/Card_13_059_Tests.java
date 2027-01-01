package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

public class Card_13_059_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("fett", "13_59");
                    put("trooper", "1_194");
                    put("bossk", "4_92");
                    put("wuher", "1_198");
                    put("vader", "1_168");
                    put("droid", "1_192");
                    put("slave", "5_177");
                    put("kessel", "1_288");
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
    public void BobaFettBountyHunterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("fett").getBlueprint();

        assertEquals("Boba Fett, Bounty Hunter", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals("Adds 3 to power of anything he pilots. Adds one battle destiny if with your alien or Imperial (or adds two battle destiny if with your bounty hunter or Vader). Immune to attrition < 5. End of your turn: Use 2 Force to maintain OR Lose 2 Force to place in Used Pile OR Place out of play.", card.getGameText());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.MAINTENANCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
        }});
    }

    private int battleDestinyWith(VirtualTableScenario scn, String companion) {
        var fett = scn.GetDSCard("fett");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, fett, scn.GetDSCard(companion), luke);
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void BobaFettBountyHunterAddsOneBattleDestinyWithYourAlienOrImperial() {
        var scn = GetScenario();
        //total ability of 4 already draws one
        assertEquals(1 + 1, battleDestinyWith(scn, "trooper"));
        assertEquals(1 + 1, battleDestinyWith(GetScenario(), "wuher"));
        assertEquals(0, battleDestinyWith(GetScenario(), "droid"));
    }

    @Test
    public void BobaFettBountyHunterAddsTwoBattleDestinyWithYourBountyHunterOrVader() {
        var scn = GetScenario();
        //total ability of 4 or more already draws one
        assertEquals(1 + 2, battleDestinyWith(scn, "bossk"));
        assertEquals(1 + 2, battleDestinyWith(GetScenario(), "vader"));
    }

    @Test
    public void BobaFettBountyHunterAddsThreeToPowerOfWhatHePilotsAndIsImmuneToAttritionLessThanFive() {
        var scn = GetScenario();
        var fett = scn.GetDSCard("fett");
        var slave = scn.GetDSCard("slave");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, slave);
        scn.BoardAsPilot(slave, fett);
        assertEquals(4 + 3, scn.GetPower(slave));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), fett), scn.epsilon);
    }

    private void reachMaintenance(VirtualTableScenario scn) {
        var fett = scn.GetDSCard("fett");

        scn.StartGame();
        scn.SkipToDSTurn(Phase.DRAW);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), fett);
        scn.PassDrawActions();
    }

    @Test
    public void BobaFettBountyHunterIsMaintainedForTwoForce() {
        var scn = GetScenario();
        var fett = scn.GetDSCard("fett");

        reachMaintenance(scn);
        int force = scn.GetDSForcePileCount();
        scn.DSChoose("to maintain");
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertAtLocation(scn.GetDSStartingLocation(), fett);
    }

    @Test
    public void BobaFettBountyHunterIsRecycledForTwoLostForce() {
        var scn = GetScenario();
        var fett = scn.GetDSCard("fett");

        reachMaintenance(scn);
        int lost = scn.GetDSLostPileCount();
        scn.DSChoose("to recycle");
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetDSLostPileCount());
        assertInZone(Zone.USED_PILE, fett);
    }
}
